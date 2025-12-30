# Design & UI Guide

## Design Philosophy

The Hotel Room Service Ordering App follows a **premium luxury hotel aesthetic** with:
- Elegant serif typography for headlines
- Rich navy blue and gold color palette
- Clean, spacious layouts optimized for tablets
- Smooth animations for delightful interactions
- Professional Material3 design patterns

## Color System

### Light Theme
```kotlin
Primary: #1A237E (Deep Navy Blue)
Secondary: #D4AF37 (Gold Accent)
Background: #FAFAFA (Light Gray)
Surface: #FFFFFF (White)
Success: #4CAF50 (Green)
Error: #F44336 (Red)
```

### Dark Theme
```kotlin
Primary: #5C6BC0 (Light Blue)
Secondary: #FFD700 (Light Gold)
Background: #121212 (Dark Gray)
Surface: #1E1E1E (Darker Gray)
```

### Semantic Colors
- **Success**: Order confirmed, completed statuses
- **Error**: Warnings, item removal
- **Primary**: Prices, primary actions, active elements
- **Secondary**: Accents, highlights, FAB

## Typography Scale

### Display (Serif - Elegant)
- **Display Large**: 57sp, Bold - Hero headings
- **Display Medium**: 45sp, Bold - Major sections
- **Display Small**: 36sp, Bold - Screen titles

### Headline (Sans-serif - Modern)
- **Headline Large**: 32sp, SemiBold - Welcome messages
- **Headline Medium**: 28sp, SemiBold - Category titles
- **Headline Small**: 24sp, SemiBold - Section headers

### Title (Sans-serif)
- **Title Large**: 22sp, Medium - Card titles
- **Title Medium**: 20sp, Medium - Item names
- **Title Small**: 18sp, Medium - Subtitles

### Body & Label (Sans-serif)
- **Body Large**: 16sp - Primary text
- **Body Medium**: 14sp - Secondary text
- **Body Small**: 12sp - Captions
- **Label**: 12-14sp, Medium - Buttons

## Spacing System

```kotlin
ExtraSmall: 4dp   // Tight spacing, chip padding
Small: 8dp        // Icon padding, small gaps
Medium: 16dp      // Default padding, card spacing
Large: 24dp       // Section spacing
ExtraLarge: 32dp  // Screen margins, hero spacing
```

## Component Sizes

### Touch Targets
```kotlin
MinTouchTarget: 56dp  // Tablet-optimized
IconSmall: 24dp
IconMedium: 32dp
IconLarge: 48dp
```

### Cards & Images
```kotlin
CategoryCardSize: 160dp
MenuCardHeight: 280dp
ImageHeight: 200dp
CartItemImageSize: 80dp
```

### Other
```kotlin
BottomBarHeight: 72dp
CardElevation: 4dp
CornerRadius: 8dp (small), 12dp (medium), 16dp (large)
```

## Screen Patterns

### Home Screen
**Layout**: LazyVerticalGrid (2 columns)
- Top bar with room number
- Category grid with colorful cards
- Animated FAB with cart badge

**Category Cards**:
- 160x160dp minimum
- Circular icon background
- Category name + subtitle
- Ripple effect on tap
- Color-coded by service type

### Menu Browser
**Layout**: LazyVerticalGrid (2 columns)
- Search icon in top bar
- Filter chips (optional)
- Grid of menu item cards
- Sticky bottom bar (if cart has items)

**Menu Item Cards**:
- Hero image (200dp height)
- Badges (Popular, Chef's Special)
- Favorite heart icon
- Item name, description
- Price with "Add" button

### Item Detail
**Layout**: Vertical scroll
- Full-width hero image (300dp)
- Transparent top bar overlay
- Item details: name, rating, price
- Customizations with checkboxes
- Special instructions text field
- Quantity selector
- Sticky bottom bar with total + "Add to Cart"

### Shopping Cart
**Layout**: LazyColumn
- Delivery time selector card
- Cart item list
- Order summary card
- Sticky bottom "Place Order" button

**Cart Item Card**:
- 80x80dp thumbnail
- Item details with customizations
- Quantity +/- controls
- Remove (X) button
- Swipe-to-delete gesture

### Order Confirmation
**Layout**: Centered column
- Animated checkmark (120dp)
- Order number
- Details card (room, time, total)
- Animated status timeline
- Action buttons (Order More, Home)

## Animations

### Spring Physics
```kotlin
spring(dampingRatio = 0.5f)  // Bouncy
spring(dampingRatio = 0.7f)  // Balanced
spring(dampingRatio = 1.0f)  // Smooth
```

### Common Animations
- **FAB Badge**: `animateFloatAsState` with spring
- **Checkmark**: Scale from 0.8f to 1f, infinite repeat
- **Status Indicator**: Pulsing alpha 0.3f to 1f
- **Item Removal**: `slideOutHorizontally` + `fadeOut`
- **Progress**: `LinearProgressIndicator` with indeterminate

### Transition Durations
- Quick: 150-200ms (fade, scale)
- Standard: 300ms (slide, move)
- Slow: 500-1000ms (emphasis, celebration)

## Icon Usage

### Category Icons
- Room Service: `Restaurant`
- Spa: `Spa`
- Housekeeping: `CleaningServices`
- Concierge: `SupportAgent`
- Laundry: `LocalLaundryService`
- Tech Support: `Settings`

### Action Icons
- `ShoppingCart`: Cart/checkout
- `Add`: Add to cart/increase
- `Remove`: Decrease quantity
- `Close`: Remove item/dismiss
- `ArrowBack`: Navigate back
- `Search`: Search functionality
- `Star`: Rating display
- `CheckCircle`: Success state
- `Check`: Completed status

## Best Practices

### Images
- Use Coil for async loading
- Always provide content description
- Show placeholder during load
- Handle errors gracefully
- ContentScale.Crop for consistent sizing

### Cards
- Use `ElevatedCard` for depth
- `OutlinedCard` for less emphasis
- `Card` with custom colors for categories
- Always have `onClick` for interactive cards
- Minimum 56dp touch target

### States
- Show loading indicators
- Display empty states with illustration
- Handle errors with retry option
- Provide feedback for actions (snackbars)
- Disable buttons during processing

### Accessibility
- Minimum 48dp touch targets (we use 56dp)
- Sufficient color contrast (WCAG AA)
- Content descriptions for all images/icons
- Semantic properties for screen readers
- Support system font scaling

## Preview Functions

Always create previews for:
- Light theme: `@Preview(showBackground = true)`
- Dark theme: `@Preview(uiMode = UI_MODE_NIGHT_YES)`
- Individual components
- Different states (loading, error, empty)

Example:
```kotlin
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HotelOrderingTheme {
        HomeScreen()
    }
}

@Preview(uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenDarkPreview() {
    HotelOrderingTheme(darkTheme = true) {
        HomeScreen()
    }
}
```

## Responsive Design

### Tablet Optimization
- 2-column grids for better space usage
- Larger touch targets (56dp vs 48dp)
- More generous padding
- Full-width images for impact
- Consider landscape mode

### Phone Adaptation (Future)
- Switch to single column grids
- Adjust card sizes
- Reduce padding slightly
- Keep minimum touch targets

## Performance Tips

1. **LazyLayouts**: Use `key` parameter for stable IDs
2. **remember()**: Cache expensive computations
3. **derivedStateOf**: For computed state
4. **Images**: Enable disk/memory caching in Coil
5. **Recomposition**: Minimize by using stable types
6. **Navigation**: Save and restore state properly
