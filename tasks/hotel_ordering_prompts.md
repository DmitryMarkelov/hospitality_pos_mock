# AI Prompts для Hotel Room Service Ordering App (Jetpack Compose)

## 🎯 Стратегия промптинга

Разбейте разработку на **5 основных промптов** для лучших результатов. Каждый промпт создает отдельный модуль приложения.

---

## 📋 Промпт 1: Структура проекта и Data Models

```
Создай структуру Android приложения на Kotlin с Jetpack Compose для системы заказа room service в отеле. Нужна архитектура MVVM с Clean Architecture принципами.

Требования:

1. Data Models:
- MenuItem (id, name, description, price, imageUrl, category, availableCustomizations)
- Customization (name, price, isSelected)
- ServiceCategory enum (ROOM_SERVICE, SPA, HOUSEKEEPING, CONCIERGE, LAUNDRY, TECH_SUPPORT)
- CartItem (menuItem, selectedCustomizations, quantity, specialInstructions)
- Order (id, roomNumber, items, totalPrice, status, estimatedDelivery, timestamp)

2. Структура пакетов:
com.hotel.ordering/
├── data/
│   ├── model/
│   └── repository/
├── domain/
│   └── usecase/
├── presentation/
│   ├── theme/
│   ├── components/
│   ├── screens/
│   └── viewmodel/
└── utils/

3. Mock данные:
- Создай MockDataProvider с реалистичными данными для:
  * 15-20 позиций room service меню (завтраки, обеды, ужины, напитки)
  * 5-7 spa услуг
  * 3-5 housekeeping услуг
  * 2-3 concierge услуги
- Каждая позиция должна иметь описание, цену и категорию
- Добавь варианты кастомизации для еды (Extra cheese, No onions, Grilled chicken, etc.)

4. Repository pattern с mock имплементацией:
- MenuRepository (возвращает mock данные)
- CartRepository (local state management)
- OrderRepository (создает mock orders)

5. ViewModels:
- HomeViewModel
- MenuViewModel
- CartViewModel
- OrderViewModel

Используй Kotlin Coroutines и StateFlow для state management.
Все должно работать локально без backend (UI-only demo).
```

---

## 🎨 Промпт 2: Theme и Design System

```
Создай премиальную дизайн-систему для hotel room service приложения на Jetpack Compose с Material3.

Требования:

1. Цветовая схема (luxury hotel theme):
Light Theme:
- Primary: Deep Navy Blue (#1A237E)
- Secondary: Gold Accent (#D4AF37)
- Background: Light Gray (#FAFAFA)
- Surface: White (#FFFFFF)
- Success: Green (#4CAF50)
- Error: Red (#F44336)

Dark Theme:
- Primary: Light Blue (#5C6BC0)
- Secondary: Light Gold (#FFD700)
- Background: Dark Gray (#121212)
- Surface: Darker Gray (#1E1E1E)

2. Typography (элегантный, читаемый):
- Display: Serif font, 32sp, Bold
- Headline: Sans-serif, 24sp, SemiBold
- Title: Sans-serif, 20sp, Medium
- Body: Sans-serif, 16sp, Regular
- Label: Sans-serif, 14sp, Medium

3. Shapes:
- Small: 8.dp rounded corners
- Medium: 12.dp rounded corners
- Large: 16.dp rounded corners

4. Spacing system:
- ExtraSmall: 4.dp
- Small: 8.dp
- Medium: 16.dp
- Large: 24.dp
- ExtraLarge: 32.dp

5. Компоненты:
- MinTouchTarget: 56.dp (для tablet touch optimization)
- CardElevation: 4.dp
- ImageHeight: 200.dp для product cards
- BottomBarHeight: 72.dp

6. Создай файлы:
- Color.kt
- Type.kt
- Theme.kt
- Dimens.kt

Добавь preview функции для демонстрации темы.
```

---

## 🏠 Промпт 3: Home Screen и Category Selection

```
Создай Home Screen для hotel ordering приложения на Jetpack Compose с premium дизайном.

Требования:

1. UI Layout:
- Top bar с hotel logo и room number (например "Room 1504")
- Welcome message с именем гостя (если есть)
- Grid из 6 больших карточек категорий (2 колонки, 3 ряда)
- Floating Action Button для корзины с badge (количество items)
- Bottom Navigation Bar (опционально)

2. CategoryCard компонент:
- Размер: 160.dp x 160.dp минимум (tablet optimized)
- Большая иконка категории (48.dp)
- Название категории
- Краткое описание (optional)
- Цветной фон или gradient
- Ripple effect при нажатии
- Smooth elevation animation на hover

3. Категории с иконками:
- 🍔 Room Service: "Order food & beverages"
- 💆 Spa & Wellness: "Book spa treatments"
- 🧹 Housekeeping: "Request cleaning services"
- 🔔 Concierge: "Ask for assistance"
- 👔 Laundry: "Laundry & dry cleaning"
- 📱 Tech Support: "Technical assistance"

4. Функциональность:
- Navigation к соответствующему menu экрану
- Animated cart badge (scale animation когда добавляется item)
- Pull-to-refresh functionality
- Skeleton loading state при инициализации

5. ViewModel:
- HomeViewModel с StateFlow для:
  * roomNumber: String
  * guestName: String?
  * cartItemCount: Int
  * isLoading: Boolean

Создай HomeScreen.kt с preview функциями для light/dark themes.
Используй LazyVerticalGrid для категорий.
Все анимации должны быть smooth с spring physics.
```

---

## 🍽️ Промпт 4: Menu Browser и Item Detail Screens

```
Создай Menu Browser Screen и Item Detail Screen для hotel ordering приложения на Jetpack Compose.

Требования:

1. MENU BROWSER SCREEN:

Layout:
- Top App Bar с back button, название категории, search icon
- Horizontal scrollable filter chips (All, Breakfast, Lunch, Dinner, Drinks, etc.)
- LazyVerticalGrid из product cards (2 колонки для tablet)
- Sticky bottom bar с total price и "View Cart" button

MenuItemCard компонент:
- AsyncImage с placeholder и error handling
- Размер карточки: заполнить ширину колонки, height ~280.dp
- High-quality image (200.dp height)
- Item name (1-2 строки, ellipsize)
- Brief description (2 строки, gray color)
- Price (bold, prominent)
- "Add" button с иконкой +
- Favorite icon (heart, в правом верхнем углу image)
- Badge "Popular" или "Chef's Special" если применимо
- Smooth scale animation при нажатии

Функциональность:
- Search functionality
- Filter по sub-categories
- Sort options (Price, Rating, Popular)
- Quick add to cart animation
- Empty state UI если нет результатов

2. ITEM DETAIL SCREEN:

Layout:
- Full-screen hero image с gradient overlay (300.dp)
- Back button и cart button в top bar
- Scrollable content:
  * Item name (large, bold)
  * Rating stars и review count
  * Price (prominent)
  * Detailed description (paragraph)
  * "Customizations" section с checkboxes
  * "Special Instructions" text field (multiline)
  * Quantity selector (+/- buttons)
  * Nutritional info (expandable)
  * "Add to Cart" button (sticky bottom)

Customization Item:
- Checkbox
- Customization name
- Additional price (if any)
- Selection state visual feedback

Special Features:
- Image zoom на tap
- Smooth scroll animations
- Animated quantity changes
- Bottom sheet для additional options
- Hero image parallax effect при scroll

3. ViewModels:
- MenuViewModel:
  * selectedCategory: StateFlow<ServiceCategory>
  * menuItems: StateFlow<List<MenuItem>>
  * searchQuery: StateFlow<String>
  * filterQuery: StateFlow<String>
  * функции: search, filter, addToCart

- ItemDetailViewModel:
  * selectedItem: StateFlow<MenuItem?>
  * selectedCustomizations: StateFlow<List<Customization>>
  * specialInstructions: StateFlow<String>
  * quantity: StateFlow<Int>
  * функции: toggleCustomization, updateQuantity, addToCart

Создай MenuBrowserScreen.kt и ItemDetailScreen.kt
Используй Coil для image loading
Все transitions должны быть smooth
Добавь haptic feedback при действиях
```

---

## 🛒 Промпт 5: Shopping Cart и Order Confirmation

```
Создай Shopping Cart Screen и Order Confirmation Screen для hotel ordering приложения на Jetpack Compose.

Требования:

1. SHOPPING CART SCREEN:

Layout:
- Top bar: "Your Order" title и close button
- Room number display: "Delivery to: Room 1504"
- Delivery time selector:
  * Radio buttons: "ASAP" (selected by default) и "Schedule"
  * Time picker для scheduled delivery
- Scrollable list of cart items
- Order summary section:
  * Subtotal
  * Service fee
  * Tax
  * Total (bold, large)
- Sticky bottom button: "Place Order" (full width)

CartItemCard компонент:
- Small thumbnail image (80.dp x 80.dp)
- Item details:
  * Name
  * Selected customizations (chips или bullets)
  * Special instructions (if any)
- Quantity controls (-, quantity, +)
- Price per item
- Remove button (X icon)
- Swipe-to-delete gesture

Features:
- Edit item (navigate back to detail screen)
- Quantity +/- с animations
- Item removal animation (slide out + fade)
- Empty cart state с illustration и "Browse Menu" button
- Promo code input field (optional)
- Tip selector (10%, 15%, 20%, Custom)

2. ORDER CONFIRMATION SCREEN:

Animated Success State:
- Large animated checkmark (scale + fade in animation)
- "Order Confirmed!" headline
- Order number: "Order #4521"
- Confetti animation (optional but impressive)

Order Details:
- Items summary (collapsed list)
- Total amount
- Estimated delivery time: "25-30 minutes"
- Room number

Order Status Timeline:
- Animated progress bar или stepper:
  * Received ✓
  * Preparing (current, animated)
  * On the way
  * Delivered
- Use different colors для completed/current/pending stages

Call-to-Actions:
- "Track Order" button
- "Order More" button
- "Back to Home" button

Real-time Updates Simulation:
- Автоматически обновлять статус каждые 5 секунд для demo
- Progress bar animation
- Trigger haptic feedback на status changes

3. ViewModels:
- CartViewModel:
  * cartItems: StateFlow<List<CartItem>>
  * deliveryTime: StateFlow<DeliveryTime>
  * subtotal: StateFlow<Double>
  * serviceFee: StateFlow<Double>
  * tax: StateFlow<Double>
  * total: StateFlow<Double>
  * функции: updateQuantity, removeItem, placeOrder

- OrderViewModel:
  * currentOrder: StateFlow<Order?>
  * orderStatus: StateFlow<OrderStatus>
  * estimatedTime: StateFlow<String>
  * функции: simulateOrderProgress

4. Animations:
- Checkmark: scale(0f to 1f) + fadeIn
- Confetti particles (optional, using Canvas)
- Status timeline progress animation
- Cart item removal animation
- Quantity change animation (scale effect)

Создай ShoppingCartScreen.kt и OrderConfirmationScreen.kt
Используй AnimatedVisibility и animateFloatAsState
Добавь LocalHapticFeedback для tactile feedback
Все animations должны use spring physics для natural feel
```

---

## 🔗 Промпт 6: Navigation и Final Integration

```
Создай navigation graph и интегрируй все screens для hotel ordering приложения на Jetpack Compose.

Требования:

1. Navigation Setup:
- Используй Jetpack Navigation Compose
- Создай sealed class Screen для всех destinations
- Setup NavHost в MainActivity

Screens:
- Home (start destination)
- MenuBrowser (argument: category)
- ItemDetail (argument: itemId)
- ShoppingCart
- OrderConfirmation (argument: orderId)

2. Navigation Bar:
- Bottom navigation с иконками:
  * Home
  * Orders (history)
  * Profile
  * Settings
- Show на home screen, hide на detail screens

3. Shared Transitions:
- Hero image transition (item card → detail screen)
- Shared element transitions для smooth navigation
- Fade transitions для screens без shared elements

4. Back Stack Management:
- Proper pop behavior
- Save and restore state
- Handle system back button

5. MainActivity.kt:
- Setup Compose
- Apply HotelTheme
- Initialize ViewModels
- Setup NavHost
- Handle deep links (optional)

6. Splash Screen:
- Hotel logo animation
- Fade to home screen после 2 секунд

7. Gradle dependencies:
```kotlin
dependencies {
    // Compose BOM
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    
    // Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.8.2")
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.6")
    
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    
    // Coil for image loading
    implementation("io.coil-kt:coil-compose:2.5.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Debug
    debugImplementation("androidx.compose.ui:ui-tooling")
}
```

Создай:
- Navigation.kt (routes и NavGraph setup)
- MainActivity.kt
- SplashScreen.kt
- build.gradle.kts с всеми dependencies

Убедись что все экраны properly connected и navigation работает smooth.
```

---

## 🎁 BONUS Промпт: Polish и Advanced Features

```
Добавь advanced features и polish для hotel ordering приложения на Jetpack Compose.

1. Animations Enhancement:
- Лучшие page transitions
- Micro-interactions (button presses, card taps)
- Loading skeletons для всех screens
- Shimmer effect во время загрузки
- Parallax effects на scroll

2. Accessibility:
- Content descriptions для всех images
- Semantic properties для screen readers
- Proper touch targets (minimum 48.dp)
- High contrast mode support
- Font scaling support

3. Error Handling:
- Network error state UI (для демо - simulate offline mode)
- Empty states для всех lists
- Retry mechanisms
- Error snackbars с actions

4. Performance:
- LazyLayout best practices
- Image caching optimization
- Remember() правильное использование
- Avoid recomposition issues

5. Extra Features:
- Search history
- Favorites system (local storage)
- Order history screen
- Reorder previous orders
- Voice ordering (UI mockup)
- Multi-language support setup

6. Testing:
- Compose test examples для main screens
- ViewModel unit tests
- UI tests для critical flows

Создай:
- AnimationExtensions.kt (reusable animation modifiers)
- AccessibilityUtils.kt
- ErrorHandling.kt
- TestExamples.kt (sample tests)
```

---

## 💡 Советы по использованию промптов

### Последовательность:
1. Начните с Промпта 1 (структура и models)
2. Промпт 2 (theme и design system)
3. Промпты 3-5 (экраны) - можно параллельно или по очереди
4. Промпт 6 (navigation и integration)
5. BONUS промпт для финальной доработки

### Для каждого промпта:
- Запускайте в отдельной сессии или четко указывайте контекст
- Просите AI показать preview функции
- Тестируйте каждый модуль перед следующим
- Просите AI объяснить архитектурные решения

### Дополнительные подпромпты при необходимости:
```
"Создай preview функции для всех компонентов"
"Добавь комментарии к коду"
"Оптимизируй performance этого экрана"
"Исправь эту ошибку: [описание]"
"Сделай этот компонент более reusable"
```

---

## 🎯 Expected Timeline

- Промпт 1: ~2-3 итерации с AI, 1-2 часа
- Промпт 2: ~1-2 итерации, 30-60 минут
- Промпт 3: ~2-3 итерации, 1-2 часа
- Промпт 4: ~3-4 итерации, 2-3 часа
- Промпт 5: ~2-3 итерации, 1-2 часа
- Промпт 6: ~2 итерации, 1 час
- BONUS: ~2-3 итерации, 1-2 часа

**Total: ~10-15 часов работы с AI для полного приложения**

---

## 📝 Checklist после завершения

- [ ] Все экраны работают и навигация smooth
- [ ] Mock данные реалистичные и разнообразные
- [ ] Animations выглядят professional
- [ ] Dark/Light themes работают везде
- [ ] Tablet layout выглядит хорошо
- [ ] Touch targets достаточно большие (56.dp+)
- [ ] Нет критических bagов
- [ ] Код чистый и комментированный
- [ ] Preview функции работают для всех компонентов
- [ ] Приложение готово для demo презентации
