package com.hotel.ordering.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hotel.ordering.data.model.CartItem
import com.hotel.ordering.data.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class DeliveryTime {
    ASAP,
    SCHEDULED
}

data class CartUiState(
    val cartItems: List<CartItem> = emptyList(),
    val deliveryTime: DeliveryTime = DeliveryTime.ASAP,
    val scheduledTime: String = "",
    val subtotal: Double = 0.0,
    val serviceFee: Double = 0.0,
    val tax: Double = 0.0,
    val total: Double = 0.0,
    val promoCode: String = "",
    val tip: Double = 0.0
)

class CartViewModel(
    private val cartRepository: CartRepository = CartRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()
    
    init {
        observeCart()
    }
    
    private fun observeCart() {
        viewModelScope.launch {
            cartRepository.cartItems.collect { items ->
                val subtotal = items.sumOf { it.totalPrice }
                val serviceFee = subtotal * 0.1 // 10% service fee
                val tax = subtotal * 0.08 // 8% tax
                val total = subtotal + serviceFee + tax + _uiState.value.tip
                
                _uiState.value = _uiState.value.copy(
                    cartItems = items,
                    subtotal = subtotal,
                    serviceFee = serviceFee,
                    tax = tax,
                    total = total
                )
            }
        }
    }
    
    fun updateQuantity(cartItem: CartItem, newQuantity: Int) {
        cartRepository.updateItemQuantity(cartItem, newQuantity)
    }
    
    fun removeItem(cartItem: CartItem) {
        cartRepository.removeItem(cartItem)
    }
    
    fun setDeliveryTime(deliveryTime: DeliveryTime) {
        _uiState.value = _uiState.value.copy(deliveryTime = deliveryTime)
    }
    
    fun setScheduledTime(time: String) {
        _uiState.value = _uiState.value.copy(scheduledTime = time)
    }
    
    fun setPromoCode(code: String) {
        _uiState.value = _uiState.value.copy(promoCode = code)
    }
    
    fun setTip(tipAmount: Double) {
        val total = _uiState.value.subtotal + _uiState.value.serviceFee + _uiState.value.tax + tipAmount
        _uiState.value = _uiState.value.copy(
            tip = tipAmount,
            total = total
        )
    }
    
    fun clearCart() {
        cartRepository.clearCart()
    }
}
