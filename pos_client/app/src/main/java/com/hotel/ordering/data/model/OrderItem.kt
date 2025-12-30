package com.hotel.ordering.data.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class OrderItem(
    val id: String = UUID.randomUUID().toString(),
    val posRowId: Int, // Global sequential ID for POS display
    val menuItem: MenuItem,
    val quantity: Int,
    val totalPrice: Double,
    val specialInstructions: String,
    val status: OrderStatus = OrderStatus.RECEIVED,
    val selectedCustomizations: List<Customization> = emptyList()
)
