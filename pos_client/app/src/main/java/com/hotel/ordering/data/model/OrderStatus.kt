package com.hotel.ordering.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class OrderStatus {
    RECEIVED,
    PREPARING,
    ON_THE_WAY,
    DELIVERED
}
