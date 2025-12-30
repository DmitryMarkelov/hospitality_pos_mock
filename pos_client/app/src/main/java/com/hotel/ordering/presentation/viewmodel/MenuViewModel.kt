package com.hotel.ordering.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hotel.ordering.data.model.CartItem
import com.hotel.ordering.data.model.MenuItem
import com.hotel.ordering.data.model.ServiceCategory
import com.hotel.ordering.data.repository.CartRepository
import com.hotel.ordering.data.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MenuUiState(
    val selectedCategory: ServiceCategory = ServiceCategory.ROOM_SERVICE,
    val menuItems: List<MenuItem> = emptyList(),
    val searchQuery: String = "",
    val filterQuery: String = "All",
    val isLoading: Boolean = false,
    val error: String? = null
)

class MenuViewModel(
    private val menuRepository: MenuRepository = MenuRepository(),
    private val cartRepository: CartRepository = CartRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()
    
    fun loadMenuItems(category: ServiceCategory) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                selectedCategory = category,
                error = null
            )
            
            try {
                menuRepository.getMenuItems(category).collect { items ->
                    _uiState.value = _uiState.value.copy(
                        menuItems = items,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    fun search(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                searchQuery = query,
                isLoading = true
            )
            
            if (query.isEmpty()) {
                loadMenuItems(_uiState.value.selectedCategory)
            } else {
                try {
                    menuRepository.searchItems(query).collect { items ->
                        _uiState.value = _uiState.value.copy(
                            menuItems = items,
                            isLoading = false
                        )
                    }
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
    
    fun filter(filterQuery: String) {
        _uiState.value = _uiState.value.copy(filterQuery = filterQuery)
    }
    
    fun addToCart(cartItem: CartItem) {
        cartRepository.addItem(cartItem)
    }
}
