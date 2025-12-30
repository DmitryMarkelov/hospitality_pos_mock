package com.hotel.ordering.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hotel.ordering.data.model.Order
import com.hotel.ordering.data.model.OrderStatus
import com.hotel.ordering.data.repository.CartRepository
import com.hotel.ordering.data.repository.OrderRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class DisplayItem(
    val posRowId: Int,
    val name: String,
    val status: OrderStatus,
    val completedAt: LocalDateTime? = null
)

data class HomeUiState(
    val roomNumber: String = "1504",
    val guestName: String? = "Dmitry",
    val notificationCount: Int = 2,
    val cartItemCount: Int = 0,
    val cartTotal: Double = 0.0,
    val isLoading: Boolean = false,
    val activeItems: List<DisplayItem> = emptyList(),
    val isEvacuationMode: Boolean = false
)

class HomeViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState(
        roomNumber = orderRepository.roomNumber,
        guestName = orderRepository.guestName
    ))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    // Track completion times locally to avoid flickering
    private val completionTimes = mutableMapOf<Int, LocalDateTime>()
    // Permanently hidden IDs (client-side persistence for session)
    private val hiddenIds = mutableSetOf<Int>()
    
    init {
        observeCart()
        startOrderTracking()
        observeEvacuationMode()
    }
    
    private fun observeEvacuationMode() {
        viewModelScope.launch {
            orderRepository.isEvacuationMode.collect { isEvacuation ->
                _uiState.value = _uiState.value.copy(isEvacuationMode = isEvacuation)
            }
        }
    }
    
    private fun observeCart() {
        viewModelScope.launch {
            cartRepository.cartItems.collect { items ->
                _uiState.value = _uiState.value.copy(
                    cartItemCount = items.sumOf { it.quantity },
                    cartTotal = cartRepository.getSubtotal()
                )
            }
        }
    }
    
    private fun startOrderTracking() {
        // Collect orders
        viewModelScope.launch {
            orderRepository.getAllOrders().collect { orders ->
                processOrders(orders)
            }
        }
        
        // Timer to cleanup old completed items
        viewModelScope.launch {
            while(true) {
                delay(1000)
                // Filter out items that completed > 30s ago
                val currentItems = _uiState.value.activeItems
                val now = LocalDateTime.now()
                val validItems = currentItems.filter { item ->
                    if (item.status == OrderStatus.DELIVERED && item.completedAt != null) {
                        val valid = ChronoUnit.SECONDS.between(item.completedAt, now) < 15 // 15 seconds
                        if (!valid) hiddenIds.add(item.posRowId) // Mark as permanently hidden
                        valid
                    } else {
                        true
                    }
                }
                
                if (validItems.size != currentItems.size) {
                    _uiState.value = _uiState.value.copy(activeItems = validItems)
                }
            }
        }
    }
    
    private fun processOrders(orders: List<Order>) {
        val allItems = mutableListOf<DisplayItem>()
        
        orders.forEach { order ->
            order.items.forEach { item ->
                // Track completion time for auto-removal logic
                if (item.status == OrderStatus.DELIVERED && !completionTimes.containsKey(item.posRowId)) {
                    // Start tracking time. If order is very old (> 12h), mark as long expired
                    // Relaxed threshold to avoid timezone issues causing immediate hide
                    val now = LocalDateTime.now()
                    val orderAge = try {
                        ChronoUnit.HOURS.between(order.dateTime, now)
                    } catch (e: Exception) { 0L }
                    
                    if (orderAge > 12) {
                         completionTimes[item.posRowId] = now.minusMinutes(5) // Expired
                    } else {
                         completionTimes[item.posRowId] = now
                    }
                }
                
                val completedAt = completionTimes[item.posRowId]
                
                // Show item if it's active OR if it was delivered less than 30 seconds ago
                // AND it is not in the hidden blocklist
                val shouldShow = when {
                    hiddenIds.contains(item.posRowId) -> false // Permanently hidden
                    item.status != OrderStatus.DELIVERED -> true
                    completedAt != null -> ChronoUnit.SECONDS.between(completedAt, LocalDateTime.now()) < 15
                    else -> true
                }
                
                if (shouldShow) {
                    allItems.add(
                        DisplayItem(
                            posRowId = item.posRowId,
                            name = "${item.quantity}x ${item.menuItem.name}",
                            status = item.status,
                            completedAt = completedAt
                        )
                    )
                }
            }
        }
        
        // Sort items: Active first, then Delivered. Within groups, by ID.
        allItems.sortWith(compareBy<DisplayItem> { 
            if (it.status == OrderStatus.DELIVERED) 1 else 0 
        }.thenBy { it.posRowId })
        
        _uiState.value = _uiState.value.copy(activeItems = allItems)
    }
    
    fun setLoading(isLoading: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = isLoading)
    }
}
