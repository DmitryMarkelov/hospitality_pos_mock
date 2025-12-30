package com.hotel.ordering.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class ServiceCategory(val displayName: String, val description: String) {
    ROOM_SERVICE("Room Service", "Order food & beverages"),
    SPA("Spa & Wellness", "Book spa treatments"),
    HOUSEKEEPING("Housekeeping", "Request cleaning services"),
    CONCIERGE("Concierge", "Ask for assistance"),
    LAUNDRY("Laundry", "Laundry & dry cleaning"),
    TECH_SUPPORT("Tech Support", "Technical assistance")
}
