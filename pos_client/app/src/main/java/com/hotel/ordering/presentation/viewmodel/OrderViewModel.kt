package com.hotel.ordering.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hotel.ordering.data.model.CartItem
import com.hotel.ordering.data.model.Order
import com.hotel.ordering.data.model.OrderStatus
import com.hotel.ordering.data.repository.OrderRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrderUiState(
    val currentOrder: Order? = null,
    val orderStatus: OrderStatus = OrderStatus.RECEIVED,
    val estimatedTime: String = "25-30 minutes",
    val isLoading: Boolean = false,
    val orderPlaced: Boolean = false
)

class OrderViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()
    
    fun placeOrder(
        roomNumber: String,
        items: List<CartItem>,
        serviceFee: Double,
        tax: Double
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            orderRepository.createOrder(roomNumber, items, serviceFee, tax).collect { order ->
                _uiState.value = _uiState.value.copy(
                    currentOrder = order,
                    orderStatus = order.status,
                    estimatedTime = order.estimatedDelivery,
                    isLoading = false,
                    orderPlaced = true
                )
                
                // Start simulating order progress
                simulateOrderProgress(order.id)
            }
        }
    }
    
    fun simulateOrderProgress(orderId: String) {
        viewModelScope.launch {
            // After 5 seconds, move to PREPARING
            delay(5000)
            updateOrderStatus(orderId, OrderStatus.PREPARING)
            
            // After another 5 seconds, move to ON_THE_WAY
            delay(5000)
            updateOrderStatus(orderId, OrderStatus.ON_THE_WAY)
            
            // After another 5 seconds, move to DELIVERED
            delay(5000)
            updateOrderStatus(orderId, OrderStatus.DELIVERED)
        }
    }
    
    private fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        viewModelScope.launch {
            // Find the order first to get its items
            // Note: In a real app we'd likely have a specific use case for this
            orderRepository.getOrder(orderId).collect { order ->
                order?.items?.forEach { item ->
                    orderRepository.updateOrderItemStatus(orderId, item.posRowId, newStatus).collect {
                        // Status updated for item
                    }
                }
                
                // Refresh local state after updates
                orderRepository.getOrder(orderId).collect { updatedOrder ->
                    updatedOrder?.let {
                        _uiState.value = _uiState.value.copy(
                            currentOrder = it,
                            orderStatus = it.status
                        )
                    }
                }
            }
        }
    }
    
    fun loadOrder(orderId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            orderRepository.getOrder(orderId).collect { order ->
                order?.let {
                    _uiState.value = _uiState.value.copy(
                        currentOrder = it,
                        orderStatus = it.status,
                        estimatedTime = it.estimatedDelivery,
                        isLoading = false
                    )
                }
            }
        }
    }
    
    fun reset() {
        _uiState.value = OrderUiState()
    }
}
