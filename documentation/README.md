# Hotel Room Service Ordering App

A modern Android application built with Jetpack Compose for hotel room service ordering, spa bookings, housekeeping requests, and concierge services.

## Features

### 🏠 Home Screen
- Category grid with 6 service types
- Animated floating cart button with badge
- Room number display
- Guest name greeting

### 🍽️ Room Service & Services
- **Room Service**: 15 food & beverage items with customization options
- **Spa & Wellness**: 5 spa treatments and massage services
- **Housekeeping**: Room cleaning and amenity requests
- **Concierge**: Restaurant reservations, transportation, and tours
- **Laundry**: Dry cleaning and laundry services
- **Tech Support**: WiFi, TV setup, and device charging

### 📱 Menu Browsing
- Grid layout of menu items with high-quality images
- Popular and Chef's Special badges
- Favorite toggling
- Search and filter functionality
- Quick add to cart

### 📝 Item Details
- Hero image with ratings
- Customization options with checkboxes
- Special instructions text field
- Quantity selector
- Nutritional information
- Dynamic pricing with customizations

### 🛒 Shopping Cart
- Cart item cards with thumbnails
- Quantity controls
- Item removal with animations
- Delivery time selection (ASAP or Scheduled)
- Order summary with pricing breakdown (subtotal, service fee, tax)
- Empty cart state with browse menu option

### ✅ Order Confirmation
- Animated success checkmark
- Order details card
- Animated real-time status timeline:
  - Received ✓
  - Preparing (with progress indicator)
  - On the Way
  - Delivered
- Auto-updating status simulation (every 5 seconds)
- Order more and back to home actions

## Architecture

### MVVM + Clean Architecture
- **Data Layer**: Models, MockDataProvider, Repositories
- **Domain Layer**: Use cases (future implementation)
- **Presentation Layer**: ViewModels, Screens, Components, Theme

### State Management
- Kotlin Coroutines for async operations
- StateFlow for reactive UI state
- Shared repository instances across navigation

### Navigation
- Jetpack Navigation Compose
- Type-safe routing with sealed classes
- Proper back stack management

## Tech Stack

- **UI**: Jetpack Compose with Material3
- **Language**: Kotlin
- **Architecture**: MVVM + Clean Architecture
- **State Management**: Kotlin Coroutines + StateFlow
- **Navigation**: Navigation Compose
- **Image Loading**: Coil
- **Dependency Injection**: Manual (ViewModelFactory)

## Design System

### Color Scheme
**Light Theme**:
- Primary: Deep Navy Blue (#1A237E)
- Secondary: Gold Accent (#D4AF37)
- Background: Light Gray (#FAFAFA)

**Dark Theme**:
- Primary: Light Blue (#5C6BC0)
- Secondary: Light Gold (#FFD700)
- Background: Dark Gray (#121212)

### Typography
- Display: Serif fonts for elegance
- Body: Sans-serif for readability
- Material3 type scale

### Spacing & Components
- Consistent 4dp spacing scale
- 56dp minimum touch targets (tablet optimized)
- 8/12/16dp corner radius system

## Project Structure

```
com.hotel.ordering/
├── data/
│   ├── model/              # Data models
│   │   ├── ServiceCategory.kt
│   │   ├── MenuItem.kt
│   │   ├── CartItem.kt
│   │   ├── Order.kt
│   │   ├── OrderStatus.kt
│   │   └── Customization.kt
│   ├── repository/         # Data repositories
│   │   ├── MenuRepository.kt
│   │   ├── CartRepository.kt
│   │   └── OrderRepository.kt
│   └── MockDataProvider.kt
├── presentation/
│   ├── theme/             # Design system
│   │   ├── Color.kt
│   │   ├── Type.kt
│   │   ├── Theme.kt
│   │   └── Dimens.kt
│   ├── screens/           # UI screens
│   │   ├── HomeScreen.kt
│   │   ├── MenuBrowserScreen.kt
│   │   ├── ItemDetailScreen.kt
│   │   ├── ShoppingCartScreen.kt
│   │   └── OrderConfirmationScreen.kt
│   ├── viewmodel/         # ViewModels
│   │   ├── HomeViewModel.kt
│   │   ├── MenuViewModel.kt
│   │   ├── ItemDetailViewModel.kt
│   │   ├── CartViewModel.kt
│   │   └── OrderViewModel.kt
│   └── navigation/        # Navigation
│       ├── Screen.kt
│       └── NavGraph.kt
└── MainActivity.kt
```

## Data Models

### MenuItem
- 40+ realistic hotel service items
- Images from Unsplash
- Real pricing and descriptions
- Customization options
- Ratings and reviews

### Mock Data Categories
- 15 Room Service items (breakfast, lunch, dinner, drinks, desserts)
- 5 Spa services (massages, facials, treatments)
- 3 Housekeeping services
- 3 Concierge services
- 3 Laundry services
- 3 Tech support items

## Key Features

### Animations
- Spring physics for natural feel
- Animated checkmark on order confirmation
- Pulsing status indicators
- Cart badge scale animation
- Item removal animations
- Progress indicators

### UX Enhancements
- Loading skeletons
- Empty states
- Error handling
- Haptic feedback ready
- Accessibility support
- Light/Dark theme support

## Building the Project

1. Open project in Android Studio
2. Sync Gradle files
3. Run on emulator or device (API 24+)

## Requirements

- Android Studio Hedgehog or newer
- Minimum SDK: 24 (Android 7.0)
- Target SDK: 34 (Android 14)
- Kotlin 1.9.22
- Gradle 8.2.0

## Note

This is a UI-only demo application with mock data. No backend integration is included. All data is stored locally in memory and will reset when the app is closed.

## Future Enhancements

- Real backend integration
- User authentication
- Order history persistence
- Payment integration
- Push notifications for order updates
- Multi-language support
- Accessibility improvements
- Unit and UI tests
