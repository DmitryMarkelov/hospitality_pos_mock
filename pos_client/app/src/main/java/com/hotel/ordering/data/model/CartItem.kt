package com.hotel.ordering.data.model

data class CartItem(
    val menuItem: MenuItem,
    val selectedCustomizations: List<Customization> = emptyList(),
    val quantity: Int = 1,
    val specialInstructions: String = ""
) {
    val totalPrice: Double
        get() {
            val customizationPrice = selectedCustomizations.sumOf { it.price }
            return (menuItem.price + customizationPrice) * quantity
        }
}
