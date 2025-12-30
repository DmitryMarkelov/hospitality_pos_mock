package com.hotel.ordering.data.model

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class Order(
    val id: String,
    val roomNumber: String,
    val items: List<OrderItem>,
    val totalPrice: Double,
    val estimatedDelivery: String,
    val timestamp: String, // Changed to String for easy JSON serialization
    val serviceFee: Double = 0.0,
    val tax: Double = 0.0
) {
    val dateTime: LocalDateTime
        get() = try { LocalDateTime.parse(timestamp) } catch (e: Exception) { LocalDateTime.now() }

    val status: OrderStatus
        get() = when {
            items.all { it.status == OrderStatus.DELIVERED } -> OrderStatus.DELIVERED
            items.any { it.status == OrderStatus.ON_THE_WAY } -> OrderStatus.ON_THE_WAY
            items.any { it.status == OrderStatus.PREPARING } -> OrderStatus.PREPARING
            else -> OrderStatus.RECEIVED
        }
}
