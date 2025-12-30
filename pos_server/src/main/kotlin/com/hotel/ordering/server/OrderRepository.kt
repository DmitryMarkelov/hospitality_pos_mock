package com.hotel.ordering.server

import com.hotel.ordering.server.model.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentHashMap

class OrderRepository {
    // Global storage: Room Number -> List of Orders
    private val ordersByRoom = ConcurrentHashMap<String, MutableList<Order>>()
    
    // Admin stream
    private val _allOrders = MutableStateFlow<List<Order>>(emptyList())
    val allOrders: StateFlow<List<Order>> = _allOrders.asStateFlow()

    fun getOrdersForRoom(roomNumber: String): List<Order> {
        return ordersByRoom[roomNumber] ?: emptyList()
    }

    private val globalRowCounter = java.util.concurrent.atomic.AtomicInteger(1)
    
    private val _isEvacuationMode = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isEvacuationMode = _isEvacuationMode

    fun setEvacuationMode(enabled: Boolean) {
        _isEvacuationMode.value = enabled
    }

    fun addOrder(order: Order) {
        // Assign Unique Row IDs
        val enrichedItems = order.items.map { 
            it.copy(posRowId = globalRowCounter.getAndIncrement()) 
        }
        val enrichedOrder = order.copy(items = enrichedItems)

        ordersByRoom.compute(enrichedOrder.roomNumber) { _, currentList ->
            val list = currentList ?: mutableListOf()
            list.add(enrichedOrder)
            list
        }
        updateGlobalFlow()
    }

    fun updateOrderItemStatus(orderId: String, itemRowId: Int, status: com.hotel.ordering.server.model.OrderStatus) {
        // Locate and update order
        for ((room, orders) in ordersByRoom) {
            val orderIndex = orders.indexOfFirst { it.id == orderId }
            if (orderIndex != -1) {
                val order = orders[orderIndex]
                val updatedItems = order.items.map { item ->
                    if (item.posRowId == itemRowId) item.copy(status = status) else item
                }
                

                orders[orderIndex] = order.copy(items = updatedItems)
                updateGlobalFlow()
                return 
            }
        }
    }
    
    private fun updateGlobalFlow() {
        val all = ordersByRoom.values.flatten().sortedBy { it.timestamp }
        _allOrders.update { all }
    }
}
