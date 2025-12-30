package com.hotel.ordering.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Customization(
    val name: String,
    val price: Double = 0.0,
    val isSelected: Boolean = false
)
