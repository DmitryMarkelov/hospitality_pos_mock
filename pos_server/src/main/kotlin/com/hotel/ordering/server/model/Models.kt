package com.hotel.ordering.server.model

import kotlinx.serialization.Serializable

@Serializable
enum class OrderStatus {
    RECEIVED,
    PREPARING,
    ON_THE_WAY,
    DELIVERED
}

@Serializable
enum class ServiceCategory {
    ROOM_SERVICE,
    SPA,
    HOUSEKEEPING,
    CONCIERGE,
    LAUNDRY,
    TECH_SUPPORT
}

@Serializable
data class Customization(
    val name: String,
    val price: Double = 0.0,
    val isSelected: Boolean = false
)

@Serializable
data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: ServiceCategory,
    val availableCustomizations: List<Customization> = emptyList(),
    val isPopular: Boolean = false,
    val isChefSpecial: Boolean = false,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val nutritionalInfo: String? = null
)

@Serializable
data class OrderItem(
    val id: String,
    val posRowId: Int,
    val menuItem: MenuItem,
    val quantity: Int,
    val totalPrice: Double,
    val specialInstructions: String,
    val status: OrderStatus = OrderStatus.RECEIVED,
    val selectedCustomizations: List<Customization> = emptyList()
)

@Serializable
data class Order(
    val id: String,
    val roomNumber: String,
    val items: List<OrderItem>,
    val totalPrice: Double,
    val estimatedDelivery: String,
    val timestamp: String, // String for simplicity (ISO format)
    val serviceFee: Double = 0.0,
    val tax: Double = 0.0
)
