package com.hotel.ordering.data.repository

import com.hotel.ordering.data.model.CartItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CartRepository {
    
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()
    
    fun addItem(cartItem: CartItem) {
        val currentItems = _cartItems.value.toMutableList()
        val existingItemIndex = currentItems.indexOfFirst { 
            it.menuItem.id == cartItem.menuItem.id &&
            it.selectedCustomizations == cartItem.selectedCustomizations &&
            it.specialInstructions == cartItem.specialInstructions
        }
        
        if (existingItemIndex != -1) {
            val existingItem = currentItems[existingItemIndex]
            currentItems[existingItemIndex] = existingItem.copy(
                quantity = existingItem.quantity + cartItem.quantity
            )
        } else {
            currentItems.add(cartItem)
        }
        
        _cartItems.value = currentItems
    }
    
    fun removeItem(cartItem: CartItem) {
        _cartItems.value = _cartItems.value.filter { it != cartItem }
    }
    
    fun updateItemQuantity(cartItem: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItem(cartItem)
            return
        }
        
        _cartItems.value = _cartItems.value.map {
            if (it == cartItem) it.copy(quantity = newQuantity) else it
        }
    }
    
    fun clearCart() {
        _cartItems.value = emptyList()
    }
    
    fun getCartItemCount(): Int {
        return _cartItems.value.sumOf { it.quantity }
    }
    
    fun getSubtotal(): Double {
        return _cartItems.value.sumOf { it.totalPrice }
    }
}
