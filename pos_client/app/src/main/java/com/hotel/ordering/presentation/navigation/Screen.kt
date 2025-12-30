package com.hotel.ordering.presentation.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object MenuBrowser : Screen("menu/{category}") {
        fun createRoute(category: String) = "menu/$category"
    }
    object ItemDetail : Screen("item/{itemId}") {
        fun createRoute(itemId: String) = "item/$itemId"
    }
    object ShoppingCart : Screen("cart")
    object OrderConfirmation : Screen("order/{orderId}") {
        fun createRoute(orderId: String) = "order/$orderId"
    }
}
