package com.hotel.ordering.data.repository

import com.hotel.ordering.data.MockDataProvider
import com.hotel.ordering.data.model.MenuItem
import com.hotel.ordering.data.model.ServiceCategory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MenuRepository {
    
    fun getMenuItems(category: ServiceCategory): Flow<List<MenuItem>> = flow {
        delay(500) // Simulate network delay
        emit(MockDataProvider.getItemsByCategory(category))
    }
    
    fun getAllMenuItems(): Flow<List<MenuItem>> = flow {
        delay(500)
        emit(MockDataProvider.getAllItems())
    }
    
    fun getMenuItem(id: String): Flow<MenuItem?> = flow {
        delay(300)
        emit(MockDataProvider.getItemById(id))
    }
    
    fun searchItems(query: String): Flow<List<MenuItem>> = flow {
        delay(300)
        val allItems = MockDataProvider.getAllItems()
        val filtered = allItems.filter { 
            it.name.contains(query, ignoreCase = true) ||
            it.description.contains(query, ignoreCase = true)
        }
        emit(filtered)
    }
}
