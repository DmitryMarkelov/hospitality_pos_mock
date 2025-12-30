package com.hotel.ordering.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hotel.ordering.data.model.CartItem
import com.hotel.ordering.data.model.ServiceCategory
import com.hotel.ordering.data.repository.CartRepository
import com.hotel.ordering.data.repository.MenuRepository
import com.hotel.ordering.data.repository.OrderRepository
import com.hotel.ordering.presentation.screens.*
import com.hotel.ordering.presentation.viewmodel.*

import androidx.compose.ui.platform.LocalContext

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Home.route
) {
    val context = LocalContext.current
    val menuRepository = remember { MenuRepository() }
    val cartRepository = remember { CartRepository() }
    val orderRepository = remember { OrderRepository(context) }
    

    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return HomeViewModel(cartRepository, orderRepository) as T
                    }
                }
            )
            
            HomeScreen(
                viewModel = viewModel,
                onCategoryClick = { category ->
                    navController.navigate(Screen.MenuBrowser.createRoute(category.name))
                },
                onCartClick = {
                    navController.navigate(Screen.ShoppingCart.route)
                }
            )
        }
        
        composable(
            route = Screen.MenuBrowser.route,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("category") ?: ""
            val category = ServiceCategory.valueOf(categoryName)
            
            val viewModel: MenuViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return MenuViewModel(menuRepository, cartRepository) as T
                    }
                }
            )
            
            MenuBrowserScreen(
                category = category,
                viewModel = viewModel,
                onBackClick = { navController.navigateUp() },
                onItemClick = { item ->
                    navController.navigate(Screen.ItemDetail.createRoute(item.id))
                },
                onCartClick = {
                    navController.navigate(Screen.ShoppingCart.route)
                }
            )
        }
        
        composable(
            route = Screen.ItemDetail.route,
            arguments = listOf(
                navArgument("itemId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
            
            val viewModel: ItemDetailViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return ItemDetailViewModel(menuRepository, cartRepository) as T
                    }
                }
            )
            
            ItemDetailScreen(
                itemId = itemId,
                viewModel = viewModel,
                onBackClick = { navController.navigateUp() },
                onCartClick = {
                    navController.navigate(Screen.ShoppingCart.route)
                },
                onAddedToCart = {
                    navController.navigateUp()
                }
            )
        }
        
        composable(Screen.ShoppingCart.route) {
            val viewModel: CartViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return CartViewModel(cartRepository) as T
                    }
                }
            )
            
            val orderViewModel: OrderViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return OrderViewModel(orderRepository) as T
                    }
                }
            )
            
            ShoppingCartScreen(
                viewModel = viewModel,
                onBackClick = { navController.navigateUp() },
                onPlaceOrder = {
                    val cartState = viewModel.uiState.value
                    orderViewModel.placeOrder(
                        roomNumber = "1504",
                        items = cartState.cartItems,
                        serviceFee = cartState.serviceFee,
                        tax = cartState.tax
                    )
                    viewModel.clearCart()
                    
                    orderViewModel.uiState.value.currentOrder?.let { order ->
                        navController.navigate(Screen.OrderConfirmation.createRoute(order.id)) {
                            popUpTo(Screen.ShoppingCart.route) { inclusive = true }
                        }
                    }
                },
                onBrowseMenu = {
                    navController.navigateUp()
                }
            )
        }
        
        composable(
            route = Screen.OrderConfirmation.route,
            arguments = listOf(
                navArgument("orderId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            
            val viewModel: OrderViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return OrderViewModel(orderRepository) as T
                    }
                }
            )
            
            OrderConfirmationScreen(
                orderId = orderId,
                viewModel = viewModel,
                onOrderMore = {
                    navController.popBackStack()
                },
                onBackToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
