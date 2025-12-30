# API Documentation

## Data Models

### ServiceCategory (Enum)
```kotlin
enum class ServiceCategory {
    ROOM_SERVICE,      // Food & beverages
    SPA,               // Spa & wellness treatments
    HOUSEKEEPING,      // Cleaning & amenities
    CONCIERGE,         // Assistance & bookings
    LAUNDRY,           // Laundry & dry cleaning
    TECH_SUPPORT       // Technical assistance
}
```

### MenuItem
```kotlin
data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: ServiceCategory,
    val availableCustomizations: List<Customization>,
    val isPopular: Boolean,
    val isChefSpecial: Boolean,
    val rating: Float,
    val reviewCount: Int,
    val nutritionalInfo: String?
)
```

### Customization
```kotlin
data class Customization(
    val name: String,
    val price: Double,
    val isSelected: Boolean
)
```

### CartItem
```kotlin
data class CartItem(
    val menuItem: MenuItem,
    val selectedCustomizations: List<Customization>,
    val quantity: Int,
    val specialInstructions: String
) {
    val totalPrice: Double  // Computed property
}
```

### Order
```kotlin
data class Order(
    val id: String,
    val roomNumber: String,
    val items: List<CartItem>,
    val totalPrice: Double,
    val status: OrderStatus,
    val estimatedDelivery: String,
    val timestamp: LocalDateTime,
    val serviceFee: Double,
    val tax: Double
) {
    val subtotal: Double  // Computed property
}
```

### OrderStatus (Enum)
```kotlin
enum class OrderStatus {
    RECEIVED,
    PREPARING,
    ON_THE_WAY,
    DELIVERED
}
```

## Repositories

### MenuRepository
**Purpose**: Manages menu items and search functionality

**Methods**:
- `getMenuItems(category: ServiceCategory): Flow<List<MenuItem>>` - Get items by category
- `getAllMenuItems(): Flow<List<MenuItem>>` - Get all menu items
- `getMenuItem(id: String): Flow<MenuItem?>` - Get single item by ID
- `searchItems(query: String): Flow<List<MenuItem>>` - Search items by name/description

### CartRepository
**Purpose**: Manages shopping cart state

**Properties**:
- `cartItems: StateFlow<List<CartItem>>` - Observable cart items

**Methods**:
- `addItem(cartItem: CartItem)` - Add item to cart (merges if duplicate)
- `removeItem(cartItem: CartItem)` - Remove item from cart
- `updateItemQuantity(cartItem: CartItem, newQuantity: Int)` - Update quantity
- `clearCart()` - Empty the cart
- `getCartItemCount(): Int` - Get total item count
- `getSubtotal(): Double` - Calculate subtotal

### OrderRepository
**Purpose**: Manages orders

**Methods**:
- `createOrder(roomNumber, items, serviceFee, tax): Flow<Order>` - Create new order
- `getOrder(orderId: String): Flow<Order?>` - Get order by ID
- `getAllOrders(): Flow<List<Order>>` - Get all orders
- `updateOrderStatus(orderId, newStatus): Flow<Order?>` - Update order status

## ViewModels

### HomeViewModel
**UI State**:
```kotlin
data class HomeUiState(
    val roomNumber: String,
    val guestName: String?,
    val cartItemCount: Int,
    val isLoading: Boolean
)
```

**Methods**:
- `setLoading(isLoading: Boolean)`

### MenuViewModel
**UI State**:
```kotlin
data class MenuUiState(
    val selectedCategory: ServiceCategory,
    val menuItems: List<MenuItem>,
    val searchQuery: String,
    val filterQuery: String,
    val isLoading: Boolean,
    val error: String?
)
```

**Methods**:
- `loadMenuItems(category: ServiceCategory)`
- `search(query: String)`
- `filter(filterQuery: String)`
- `addToCart(cartItem: CartItem)`

### ItemDetailViewModel
**UI State**:
```kotlin
data class ItemDetailUiState(
    val selectedItem: MenuItem?,
    val selectedCustomizations: List<Customization>,
    val specialInstructions: String,
    val quantity: Int,
    val isLoading: Boolean
)
```

**Methods**:
- `loadItem(itemId: String)`
- `toggleCustomization(customization: Customization)`
- `updateQuantity(newQuantity: Int)`
- `updateSpecialInstructions(instructions: String)`
- `addToCart(): Boolean`
- `reset()`

### CartViewModel
**UI State**:
```kotlin
data class CartUiState(
    val cartItems: List<CartItem>,
    val deliveryTime: DeliveryTime,
    val scheduledTime: String,
    val subtotal: Double,
    val serviceFee: Double,
    val tax: Double,
    val total: Double,
    val promoCode: String,
    val tip: Double
)
```

**Methods**:
- `updateQuantity(cartItem: CartItem, newQuantity: Int)`
- `removeItem(cartItem: CartItem)`
- `setDeliveryTime(deliveryTime: DeliveryTime)`
- `setScheduledTime(time: String)`
- `setPromoCode(code: String)`
- `setTip(tipAmount: Double)`
- `clearCart()`

### OrderViewModel
**UI State**:
```kotlin
data class OrderUiState(
    val currentOrder: Order?,
    val orderStatus: OrderStatus,
    val estimatedTime: String,
    val isLoading: Boolean,
    val orderPlaced: Boolean
)
```

**Methods**:
- `placeOrder(roomNumber, items, serviceFee, tax)`
- `simulateOrderProgress(orderId: String)` - Auto-updates status every 5s
- `loadOrder(orderId: String)`
- `reset()`

## Navigation Routes

### Screen (Sealed Class)
```kotlin
sealed class Screen(val route: String) {
    object Home : Screen("home")
    
    object MenuBrowser : Screen("menu/{category}") {
        fun createRoute(category: String): String
    }
    
    object ItemDetail : Screen("item/{itemId}") {
        fun createRoute(itemId: String): String
    }
    
    object ShoppingCart : Screen("cart")
    
    object OrderConfirmation : Screen("order/{orderId}") {
        fun createRoute(orderId: String): String
    }
}
```

## Pricing Calculations

### Cart Item Total
```kotlin
itemPrice + customizationsTotal * quantity
```

### Order Total
```kotlin
subtotal = sum of all cart item totals
serviceFee = subtotal * 0.10  // 10%
tax = subtotal * 0.08  // 8%
total = subtotal + serviceFee + tax + tip
```

## Mock Data

### Categories & Counts
- Room Service: 15 items
- Spa & Wellness: 5 items
- Housekeeping: 3 items
- Concierge: 3 items
- Laundry: 3 items
- Tech Support: 3 items

**Total**: 32 service items

### Image Sources
- All images from Unsplash
- High-quality food, spa, and service photos
- Placeholder support for offline mode

## State Management

### Flow Types
- `Flow`: Cold stream for one-time operations (repository methods)
- `StateFlow`: Hot stream for reactive UI state (ViewModels)
- `MutableStateFlow`: Writable state in repositories/ViewModels

### Coroutine Scopes
- `viewModelScope`: Automatic cancellation when ViewModel cleared
- Repository delays simulate network latency (300-1000ms)
