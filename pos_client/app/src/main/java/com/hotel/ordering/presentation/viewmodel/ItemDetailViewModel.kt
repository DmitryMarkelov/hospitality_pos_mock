package com.hotel.ordering.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hotel.ordering.data.model.CartItem
import com.hotel.ordering.data.model.Customization
import com.hotel.ordering.data.model.MenuItem
import com.hotel.ordering.data.repository.CartRepository
import com.hotel.ordering.data.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ItemDetailUiState(
    val selectedItem: MenuItem? = null,
    val selectedCustomizations: List<Customization> = emptyList(),
    val specialInstructions: String = "",
    val quantity: Int = 1,
    val isLoading: Boolean = false
)

class ItemDetailViewModel(
    private val menuRepository: MenuRepository = MenuRepository(),
    private val cartRepository: CartRepository = CartRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ItemDetailUiState())
    val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()
    
    fun loadItem(itemId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            menuRepository.getMenuItem(itemId).collect { item ->
                _uiState.value = _uiState.value.copy(
                    selectedItem = item,
                    isLoading = false
                )
            }
        }
    }
    
    fun toggleCustomization(customization: Customization) {
        val current = _uiState.value.selectedCustomizations.toMutableList()
        
        if (current.any { it.name == customization.name }) {
            current.removeAll { it.name == customization.name }
        } else {
            current.add(customization.copy(isSelected = true))
        }
        
        _uiState.value = _uiState.value.copy(selectedCustomizations = current)
    }
    
    fun updateQuantity(newQuantity: Int) {
        if (newQuantity > 0) {
            _uiState.value = _uiState.value.copy(quantity = newQuantity)
        }
    }
    
    fun updateSpecialInstructions(instructions: String) {
        _uiState.value = _uiState.value.copy(specialInstructions = instructions)
    }
    
    fun addToCart(): Boolean {
        val item = _uiState.value.selectedItem ?: return false
        
        val cartItem = CartItem(
            menuItem = item,
            selectedCustomizations = _uiState.value.selectedCustomizations,
            quantity = _uiState.value.quantity,
            specialInstructions = _uiState.value.specialInstructions
        )
        
        cartRepository.addItem(cartItem)
        
        // Reset state
        _uiState.value = ItemDetailUiState()
        
        return true
    }
    
    fun reset() {
        _uiState.value = ItemDetailUiState()
    }
}
