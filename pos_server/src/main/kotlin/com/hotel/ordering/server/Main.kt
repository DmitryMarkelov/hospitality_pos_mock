package com.hotel.ordering.server

import com.hotel.ordering.server.model.Order
import com.hotel.ordering.server.model.OrderStatus
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.html.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.html.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import java.time.Duration
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

fun main(args: Array<String>) {
    val port = args.firstOrNull { it.startsWith("--port=") }
        ?.substringAfter("=")?.toIntOrNull() 
        ?: 9081

    val repository = OrderRepository()
    val roomSessions = ConcurrentHashMap<String, MutableSet<DefaultWebSocketSession>>()

    println("Starting POS Server on port $port...")

    embeddedServer(CIO, port = port) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        install(CORS) {
            anyHost()
            allowMethod(io.ktor.http.HttpMethod.Get)
            allowMethod(io.ktor.http.HttpMethod.Post)
            allowHeader(io.ktor.http.HttpHeaders.ContentType)
        }
        install(WebSockets) {
            pingPeriod = Duration.ofSeconds(15)
            timeout = Duration.ofSeconds(15)
            maxFrameSize = Long.MAX_VALUE
            masking = false
        }

        routing {
            webSocket("/ws/room/{roomNumber}") {
                val roomNumber = call.parameters["roomNumber"] ?: return@webSocket close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "No room number"))
                val sessions = roomSessions.getOrPut(roomNumber) { Collections.newSetFromMap(ConcurrentHashMap()) }
                sessions.add(this)
                println("Client connected to room $roomNumber")

                try {
                    // Sync State
                    val orders = repository.getOrdersForRoom(roomNumber)
                    val ordersJson = Json.encodeToString(orders)
                    send("""{"type":"orders","payload":$ordersJson}""")
                    
                    // Sync Evac Status
                    val isEvac = repository.isEvacuationMode.value
                    send("""{"type":"evacuation","payload":$isEvac}""")

                    for (frame in incoming) { }
                } finally {
                    sessions.remove(this)
                    println("Client disconnected from room $roomNumber")
                }
            }

            post("/api/orders") {
                try {
                    val order = call.receive<Order>()
                    println("Received order: ${order.id} for room ${order.roomNumber}")
                    repository.addOrder(order)
                    
                    // Broadcast update
                    val roomOrders = repository.getOrdersForRoom(order.roomNumber)
                    val json = Json.encodeToString(roomOrders)
                    val message = """{"type":"orders","payload":$json}"""
                    
                    roomSessions[order.roomNumber]?.forEach { session ->
                        launch { session.send(message) }
                    }
                    
                    call.respond(io.ktor.http.HttpStatusCode.Created)
                } catch (e: Exception) {
                    println("Error receiving order: ${e.message}")
                    call.respond(io.ktor.http.HttpStatusCode.BadRequest)
                }
            }
            
            post("/api/evacuate") {
                try {
                    val params = call.receive<Map<String, Boolean>>()
                    val enabled = params["enabled"] ?: false
                    repository.setEvacuationMode(enabled)
                    
                    // Global Broadcast
                    val message = """{"type":"evacuation","payload":$enabled}"""
                    roomSessions.values.forEach { sessions ->
                        sessions.forEach { session -> launch { session.send(message) } }
                    }
                    call.respond(io.ktor.http.HttpStatusCode.OK)
                } catch (e: Exception) {
                     call.respond(io.ktor.http.HttpStatusCode.BadRequest)
                }
            }

            post("/api/orders/{orderId}/items/{itemRowId}/status") {
                val orderId = call.parameters["orderId"] ?: return@post call.respond(io.ktor.http.HttpStatusCode.BadRequest)
                val itemRowId = call.parameters["itemRowId"]?.toIntOrNull() ?: return@post call.respond(io.ktor.http.HttpStatusCode.BadRequest)
                val statusReq = call.receive<Map<String, String>>()
                val statusStr = statusReq["status"] ?: return@post call.respond(io.ktor.http.HttpStatusCode.BadRequest)
                
                try {
                    val status = OrderStatus.valueOf(statusStr)
                    repository.updateOrderItemStatus(orderId, itemRowId, status)
                    
                    // Notify room clients
                    val targetOrder = repository.allOrders.value.find { it.id == orderId }
                    if (targetOrder != null) {
                        val roomOrders = repository.getOrdersForRoom(targetOrder.roomNumber)
                        val json = Json.encodeToString(roomOrders)
                        val message = """{"type":"orders","payload":$json}"""
                        
                        roomSessions[targetOrder.roomNumber]?.forEach { session ->
                            launch { session.send(message) }
                        }
                    }
                    
                    call.respond(io.ktor.http.HttpStatusCode.OK)
                } catch (e: Exception) {
                    call.respond(io.ktor.http.HttpStatusCode.BadRequest)
                }
            }

            get("/admin") {
                val currentOrders = repository.allOrders.value
                val allItems = currentOrders.flatMap { order ->
                    order.items.map { item -> Triple(order, item, item.status) }
                }.sortedBy { it.first.timestamp }
                
                val isEvac = repository.isEvacuationMode.value

                call.respondHtml {
                    head {
                        title("POS Admin (Production)")
                        style {
                            unsafe {
                                raw("""
                                    body { font-family: sans-serif; padding: 20px; background: #f0f0f0; }
                                    .container { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
                                    table { width: 100%; border-collapse: collapse; margin-top: 20px; }
                                    th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
                                    th { background-color: #2c3e50; color: white; }
                                    tr:nth-child(even) { background-color: #f9f9f9; }
                                    .btn { padding: 6px 12px; border: none; border-radius: 4px; cursor: pointer; color: white; margin-right: 4px; font-weight: bold; }
                                    .btn-accept { background-color: #2196F3; } 
                                    .btn-prepare { background-color: #FF9800; }
                                    .btn-shipping { background-color: #9C27B0; }
                                    .btn-complete { background-color: #4CAF50; }
                                    .btn-evac { background-color: ${if(isEvac) "#4CAF50" else "#F44336"}; font-size: 16px; padding: 10px 20px; margin-bottom: 20px; }
                                """)
                            }
                        }
                        script {
                            unsafe {
                                raw("""
                                    function updateItemStatus(orderId, itemRowId, status) {
                                        fetch('/api/orders/' + orderId + '/items/' + itemRowId + '/status', {
                                            method: 'POST',
                                            headers: { 'Content-Type': 'application/json' },
                                            body: JSON.stringify({ status: status })
                                        }).then(res => {
                                            if (res.ok) location.reload();
                                        });
                                    }
                                    function toggleEvac() {
                                        fetch('/api/evacuate', {
                                            method: 'POST',
                                            headers: { 'Content-Type': 'application/json' },
                                            body: JSON.stringify({ enabled: ${!isEvac} })
                                        }).then(res => {
                                            if (res.ok) location.reload();
                                        });
                                    }
                                    setTimeout(() => location.reload(), 30000); 
                                """)
                            }
                        }
                    }
                    body {
                        div("container") {
                            h1 { +"Hotel POS Admin" }
                            p { +"Node: Ubuntu VM | Port: $port" }
                            
                            button(classes = "btn btn-evac") {
                                onClick = "toggleEvac()"
                                + if(isEvac) "STOP EVACUATION" else "START EVACUATION"
                            }
                            
                            table {
                                thead {
                                    tr {
                                        th { +"Row #" }
                                        th { +"Room" }
                                        th { +"Order ID" }
                                        th { +"Item" }
                                        th { +"Status" }
                                        th { +"Actions" }
                                    }
                                }
                                tbody {
                                    for ((order, item, status) in allItems) {
                                        tr {
                                            td { +"#${item.posRowId}" }
                                            td { b { +order.roomNumber } }
                                            td { +order.id }
                                            td { +"${item.quantity}x ${item.menuItem.name}" }
                                            td { +status.name }
                                            td {
                                                button(classes = "btn btn-accept") {
                                                    onClick = "updateItemStatus('${order.id}', ${item.posRowId}, 'PREPARING')"
                                                    +"PREPARE"
                                                }
                                                button(classes = "btn btn-shipping") {
                                                    onClick = "updateItemStatus('${order.id}', ${item.posRowId}, 'ON_THE_WAY')"
                                                    +"SEND"
                                                }
                                                button(classes = "btn btn-complete") {
                                                    onClick = "updateItemStatus('${order.id}', ${item.posRowId}, 'DELIVERED')"
                                                    +"DONE"
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }.start(wait = true)
}
