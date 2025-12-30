package com.hotel.ordering.data.model

import kotlinx.serialization.Serializable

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
