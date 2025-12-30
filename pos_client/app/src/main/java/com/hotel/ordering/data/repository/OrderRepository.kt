package com.hotel.ordering.data.repository

import android.content.Context
import android.util.Log
import com.hotel.ordering.data.model.CartItem
import com.hotel.ordering.data.model.Order
import com.hotel.ordering.data.model.OrderItem
import com.hotel.ordering.data.model.OrderStatus
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.*
import java.time.LocalDateTime
import java.util.Properties
import java.util.concurrent.ConcurrentLinkedQueue

sealed class ConnectionState {
    object Connected : ConnectionState()
    object Connecting : ConnectionState()
    object Disconnected : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

class OrderRepository(private val context: Context) {
    
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    // Connection settings
    var serverUrl = "http://172.236.234.162:9081" // Default
        private set
    var roomNumber = "101"
        private set
    var guestName = "Guest"
        private set

    // State
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()
    
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _isEvacuationMode = MutableStateFlow(false)
    val isEvacuationMode: StateFlow<Boolean> = _isEvacuationMode.asStateFlow()

    // Pending writes
    private val pendingOrders = ConcurrentLinkedQueue<Order>()

    // Client
    private val client = HttpClient(CIO) {
        install(WebSockets)
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    init {
        loadConfig()
        startConnectionLoop()
    }

    private fun loadConfig() {
        try {
            val props = Properties()
            context.assets.open("config.properties").use { props.load(it) }
            val host = props.getProperty("server.host", "172.236.234.162")
            val port = props.getProperty("server.port", "9081")
            serverUrl = "http://$host:$port"
            roomNumber = props.getProperty("room.number", "101")
            guestName = props.getProperty("guest.name", "Guest")
        } catch (e: Exception) {
            Log.e("OrderRepo", "Failed to load config", e)
        }
    }

    private fun startConnectionLoop() {
        scope.launch {
            while (isActive) {
                try {
                    _connectionState.value = ConnectionState.Connecting
                    connectAndListen()
                } catch (e: Exception) {
                    Log.e("OrderRepo", "Connection error", e)
                    _connectionState.value = ConnectionState.Error(e.message ?: "Unknown error")
                    delay(5000) // Retry delay
                }
            }
        }
    }

    private val jsonInterpreter = Json { ignoreUnknownKeys = true; isLenient = true }

    private suspend fun connectAndListen() {
        val wsUrl = serverUrl.replace("http", "ws") + "/ws/room/$roomNumber"
        Log.d("OrderRepo", "Connecting to $wsUrl")
        
        client.webSocket(wsUrl) {
            _connectionState.value = ConnectionState.Connected
            Log.d("OrderRepo", "Connected!")
            
            // Process backlog
            flushPendingOrders()

            // Receive loop
            while (isActive) {
                try {
                    val frame = incoming.receive()
                    val text = (frame as? io.ktor.websocket.Frame.Text)?.readText() ?: continue
                    
                    try {
                        // Protocol: {"type":"...", "payload": ...}
                        val root = jsonInterpreter.parseToJsonElement(text).jsonObject
                        val type = root["type"]?.jsonPrimitive?.content
                        val payload = root["payload"] ?: continue
                        
                        when(type) {
                            "orders" -> {
                                val newOrders = jsonInterpreter.decodeFromJsonElement<List<Order>>(payload)
                                _orders.value = newOrders.sortedByDescending { it.timestamp }
                            }
                            "evacuation" -> {
                                val enabled = payload.jsonPrimitive.booleanOrNull ?: false
                                _isEvacuationMode.value = enabled
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("OrderRepo", "Protocol parse error: $text", e)
                        try {
                            val legacyOrders = jsonInterpreter.decodeFromString<List<Order>>(text)
                            _orders.value = legacyOrders.sortedByDescending { it.timestamp }
                        } catch (e2: Exception) {}
                    }
                } catch (e: Exception) {
                     Log.e("OrderRepo", "WS Error", e)
                }
            }
        }
        _connectionState.value = ConnectionState.Disconnected
    }

    private fun flushPendingOrders() {
        scope.launch {
            while (pendingOrders.isNotEmpty()) {
                val order = pendingOrders.peek() ?: break
                try {
                     client.post("$serverUrl/api/orders") {
                        contentType(ContentType.Application.Json)
                        setBody(order)
                    }
                    pendingOrders.poll() // Remove only on success
                } catch (e: Exception) {
                    Log.e("OrderRepo", "Failed to flush order", e)
                    break // Stop flushing, retry later
                }
            }
        }
    }

    suspend fun createOrder(
        roomNumber: String, // from args, but we use config roomNumber usually. 
        items: List<CartItem>,
        serviceFee: Double = 0.0,
        tax: Double = 0.0
    ): Flow<Order> = flow {
        // Prepare Order
        val total = items.sumOf { it.totalPrice } + serviceFee + tax
        
        val orderItems = items.map { cartItem ->
            OrderItem(
                id = java.util.UUID.randomUUID().toString(),
                posRowId = 0, // Server assigns this
                menuItem = cartItem.menuItem,
                quantity = cartItem.quantity,
                totalPrice = cartItem.totalPrice,
                specialInstructions = cartItem.specialInstructions,
                selectedCustomizations = cartItem.selectedCustomizations,
                status = OrderStatus.RECEIVED
            )
        }

        val order = Order(
            id = generateOrderId(),
            roomNumber = this@OrderRepository.roomNumber, // Use configured room
            items = orderItems,
            totalPrice = total,
            estimatedDelivery = "25-30 mins",
            timestamp = LocalDateTime.now().toString(), // ISO String
            serviceFee = serviceFee,
            tax = tax
        )


        // Let's add to pending and emit.
        pendingOrders.add(order)
        
        // Try send immediately
        scope.launch {
            try {
                if (_connectionState.value is ConnectionState.Connected) {
                    client.post("$serverUrl/api/orders") {
                        contentType(ContentType.Application.Json)
                        setBody(order)
                    }
                    pendingOrders.remove(order)
                }
            } catch (e: Exception) {
                Log.e("OrderRepo", "Send failed, kept in pending", e)
            }
        }
        
        emit(order)
    }

    private fun generateOrderId(): String {
        val part1 = (100..999).random()
        val part2 = (100..999).random()
        val part3 = (1000..9999).random()
        return "$part1-$part2-$part3"
    }

    // Compatibility layer
    fun getAllOrders(): Flow<List<Order>> = orders

    suspend fun setEvacuationMode(enabled: Boolean) {
        _isEvacuationMode.value = enabled
        // TODO: Send to server?
    }
    
    // Ignored in client connected mode (server logic prevails)
    fun updateOrderItemStatus(orderId: String, itemRowId: Int, status: OrderStatus): Flow<Boolean> = flow { emit(true) }
    
    fun getOrder(orderId: String): Flow<Order?> = _orders.map { list -> list.find { it.id == orderId } }
}
