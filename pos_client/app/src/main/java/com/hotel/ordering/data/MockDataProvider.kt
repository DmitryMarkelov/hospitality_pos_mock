package com.hotel.ordering.data

import com.hotel.ordering.data.model.Customization
import com.hotel.ordering.data.model.MenuItem
import com.hotel.ordering.data.model.ServiceCategory

object MockDataProvider {
    
    private val foodCustomizations = listOf(
        Customization("Extra Cheese", 2.5),
        Customization("No Onions", 0.0),
        Customization("Grilled Chicken", 4.0),
        Customization("Extra Bacon", 3.0),
        Customization("Gluten Free", 2.0),
        Customization("Extra Sauce", 1.0),
        Customization("Less Salt", 0.0),
        Customization("Extra Spicy", 0.0)
    )
    
    private val beverageCustomizations = listOf(
        Customization("Extra Ice", 0.0),
        Customization("No Ice", 0.0),
        Customization("Extra Sugar", 0.0),
        Customization("Sugar Free", 0.5),
        Customization("With Lemon", 0.5)
    )
    
    val roomServiceItems = listOf(
        MenuItem(
            id = "rs001",
            name = "Classic Breakfast",
            description = "Two eggs any style, bacon, sausage, hash browns, toast and fresh juice",
            price = 18.99,
            imageUrl = "https://images.unsplash.com/photo-1533089860892-a7c6f0a88666",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = foodCustomizations.take(4),
            isPopular = true,
            rating = 4.8f,
            reviewCount = 156,
            nutritionalInfo = "Calories: 650, Protein: 28g, Carbs: 45g, Fat: 38g"
        ),
        MenuItem(
            id = "rs002",
            name = "Continental Breakfast",
            description = "Fresh pastries, croissants, fruit, yogurt, and coffee",
            price = 14.99,
            imageUrl = "https://images.unsplash.com/photo-1525351484163-7529414344d8",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Gluten Free", 2.0),
                Customization("Extra Fruit", 3.0)
            ),
            rating = 4.6f,
            reviewCount = 89
        ),
        MenuItem(
            id = "rs003",
            name = "Eggs Benedict",
            description = "Poached eggs, Canadian bacon, hollandaise sauce on English muffin",
            price = 16.99,
            imageUrl = "https://images.unsplash.com/photo-1608039755401-742074f0548d",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = foodCustomizations,
            isChefSpecial = true,
            rating = 4.9f,
            reviewCount = 234,
            nutritionalInfo = "Calories: 520, Protein: 24g, Carbs: 32g, Fat: 32g"
        ),
        MenuItem(
            id = "rs004",
            name = "Pancake Stack",
            description = "Fluffy buttermilk pancakes with maple syrup, butter, and berries",
            price = 12.99,
            imageUrl = "https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Chocolate Chips", 2.0),
                Customization("Extra Berries", 3.0),
                Customization("Whipped Cream", 1.5)
            ),
            isPopular = true,
            rating = 4.7f,
            reviewCount = 178
        ),
        MenuItem(
            id = "rs005",
            name = "Caesar Salad",
            description = "Crisp romaine, parmesan, croutons, classic Caesar dressing",
            price = 11.99,
            imageUrl = "https://images.unsplash.com/photo-1546793665-c74683f339c1",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Grilled Chicken", 4.0),
                Customization("Grilled Shrimp", 6.0),
                Customization("Extra Parmesan", 2.0),
                Customization("No Croutons", 0.0)
            ),
            rating = 4.5f,
            reviewCount = 92
        ),
        MenuItem(
            id = "rs006",
            name = "Club Sandwich",
            description = "Triple-decker with turkey, bacon, lettuce, tomato, mayo, served with fries",
            price = 15.99,
            imageUrl = "https://images.unsplash.com/photo-1528735602780-2552fd46c7af",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = foodCustomizations.take(5),
            isPopular = true,
            rating = 4.6f,
            reviewCount = 145
        ),
        MenuItem(
            id = "rs007",
            name = "Beef Burger Deluxe",
            description = "Angus beef patty, lettuce, tomato, pickles, special sauce, brioche bun",
            price = 17.99,
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = foodCustomizations,
            isChefSpecial = true,
            rating = 4.9f,
            reviewCount = 267,
            nutritionalInfo = "Calories: 780, Protein: 42g, Carbs: 58g, Fat: 45g"
        ),
        MenuItem(
            id = "rs008",
            name = "Grilled Salmon",
            description = "Atlantic salmon, lemon butter sauce, seasonal vegetables, rice pilaf",
            price = 26.99,
            imageUrl = "https://images.unsplash.com/photo-1467003909585-2f8a72700288",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Extra Sauce", 1.0),
                Customization("Gluten Free", 2.0),
                Customization("Extra Vegetables", 3.0)
            ),
            isChefSpecial = true,
            rating = 4.8f,
            reviewCount = 198,
            nutritionalInfo = "Calories: 450, Protein: 38g, Carbs: 34g, Fat: 18g"
        ),
        MenuItem(
            id = "rs009",
            name = "Pasta Carbonara",
            description = "Creamy pasta with bacon, parmesan, egg yolk, black pepper",
            price = 19.99,
            imageUrl = "https://images.unsplash.com/photo-1612874742237-6526221588e3",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Extra Bacon", 3.0),
                Customization("Extra Parmesan", 2.0),
                Customization("Gluten Free Pasta", 3.0)
            ),
            rating = 4.7f,
            reviewCount = 134
        ),
        MenuItem(
            id = "rs010",
            name = "NY Strip Steak",
            description = "12oz premium steak, garlic butter, mashed potatoes, grilled asparagus",
            price = 34.99,
            imageUrl = "https://images.unsplash.com/photo-1600891964092-4316c288032e",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Medium Rare", 0.0),
                Customization("Medium", 0.0),
                Customization("Well Done", 0.0),
                Customization("Extra Sauce", 2.0)
            ),
            isChefSpecial = true,
            rating = 4.9f,
            reviewCount = 312
        ),
        MenuItem(
            id = "rs011",
            name = "Fresh Orange Juice",
            description = "Freshly squeezed orange juice",
            price = 5.99,
            imageUrl = "https://images.unsplash.com/photo-1600271886742-f049cd451bba",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = beverageCustomizations.take(2),
            isPopular = true,
            rating = 4.7f,
            reviewCount = 89
        ),
        MenuItem(
            id = "rs012",
            name = "Cappuccino",
            description = "Espresso with steamed milk and foam",
            price = 4.99,
            imageUrl = "https://images.unsplash.com/photo-1572442388796-11668a67e53d",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Extra Shot", 1.5),
                Customization("Almond Milk", 0.5),
                Customization("Oat Milk", 0.5),
                Customization("Sugar Free Syrup", 0.5)
            ),
            rating = 4.6f,
            reviewCount = 156
        ),
        MenuItem(
            id = "rs013",
            name = "Smoothie Bowl",
            description = "Acai berry smoothie with granola, fresh fruits, honey drizzle",
            price = 13.99,
            imageUrl = "https://images.unsplash.com/photo-1590301157890-4810ed352733",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Extra Fruits", 3.0),
                Customization("Protein Powder", 2.0),
                Customization("Chia Seeds", 1.5)
            ),
            isPopular = true,
            rating = 4.8f,
            reviewCount = 112
        ),
        MenuItem(
            id = "rs014",
            name = "Chocolate Lava Cake",
            description = "Warm chocolate cake with molten center, vanilla ice cream",
            price = 9.99,
            imageUrl = "https://images.unsplash.com/photo-1624353365286-3f8d62daad51",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Extra Ice Cream", 2.0),
                Customization("Whipped Cream", 1.0)
            ),
            rating = 4.9f,
            reviewCount = 223
        ),
        MenuItem(
            id = "rs015",
            name = "Chicken Tikka Masala",
            description = "Tender chicken in creamy tomato sauce, basmati rice, naan bread",
            price = 21.99,
            imageUrl = "https://images.unsplash.com/photo-1565557623262-b51c2513a641",
            category = ServiceCategory.ROOM_SERVICE,
            availableCustomizations = listOf(
                Customization("Extra Spicy", 0.0),
                Customization("Mild", 0.0),
                Customization("Extra Naan", 2.0),
                Customization("Extra Rice", 2.0)
            ),
            rating = 4.8f,
            reviewCount = 167
        )
    )
    
    val spaServices = listOf(
        MenuItem(
            id = "spa001",
            name = "Swedish Massage",
            description = "60 minutes of relaxing full-body massage",
            price = 120.0,
            imageUrl = "https://images.unsplash.com/photo-1544161515-4ab6ce6db874",
            category = ServiceCategory.SPA,
            availableCustomizations = listOf(
                Customization("90 Minutes", 50.0),
                Customization("Hot Stones", 25.0),
                Customization("Aromatherapy", 15.0)
            ),
            isPopular = true,
            rating = 4.9f,
            reviewCount = 342
        ),
        MenuItem(
            id = "spa002",
            name = "Deep Tissue Massage",
            description = "Therapeutic massage targeting muscle tension",
            price = 140.0,
            imageUrl = "https://images.unsplash.com/photo-1519823551278-64ac92734fb1",
            category = ServiceCategory.SPA,
            availableCustomizations = listOf(
                Customization("90 Minutes", 50.0),
                Customization("Focus on Back", 0.0)
            ),
            rating = 4.8f,
            reviewCount = 198
        ),
        MenuItem(
            id = "spa003",
            name = "Facial Treatment",
            description = "Rejuvenating facial with deep cleansing and hydration",
            price = 95.0,
            imageUrl = "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881",
            category = ServiceCategory.SPA,
            availableCustomizations = listOf(
                Customization("Anti-Aging", 30.0),
                Customization("Hydrating Mask", 20.0)
            ),
            isPopular = true,
            rating = 4.7f,
            reviewCount = 156
        ),
        MenuItem(
            id = "spa004",
            name = "Manicure & Pedicure",
            description = "Complete nail care with polish",
            price = 75.0,
            imageUrl = "https://images.unsplash.com/photo-1604654894610-df63bc536371",
            category = ServiceCategory.SPA,
            availableCustomizations = listOf(
                Customization("Gel Polish", 15.0),
                Customization("Nail Art", 10.0)
            ),
            rating = 4.6f,
            reviewCount = 124
        ),
        MenuItem(
            id = "spa005",
            name = "Body Scrub",
            description = "Exfoliating treatment with essential oils",
            price = 85.0,
            imageUrl = "https://images.unsplash.com/photo-1600334129128-685c5582fd35?w=800&q=80",
            category = ServiceCategory.SPA,
            availableCustomizations = listOf(
                Customization("Sugar Scrub", 0.0),
                Customization("Salt Scrub", 0.0)
            ),
            rating = 4.7f,
            reviewCount = 89
        )
    )
    
    val housekeepingServices = listOf(
        MenuItem(
            id = "hk001",
            name = "Room Cleaning",
            description = "Complete room cleaning service",
            price = 0.0,
            imageUrl = "https://images.unsplash.com/photo-1631049552057-403cdb8f0658?w=800&q=80",
            category = ServiceCategory.HOUSEKEEPING,
            availableCustomizations = listOf(
                Customization("Deep Clean", 25.0),
                Customization("Change Linens", 0.0)
            ),
            isPopular = true,
            rating = 4.8f,
            reviewCount = 567
        ),
        MenuItem(
            id = "hk002",
            name = "Extra Towels",
            description = "Delivery of additional towels",
            price = 0.0,
            imageUrl = "android.resource://com.hotel.ordering/drawable/img_towels",
            category = ServiceCategory.HOUSEKEEPING,
            rating = 4.9f,
            reviewCount = 234
        ),
        MenuItem(
            id = "hk003",
            name = "Minibar Refill",
            description = "Minibar restocking service",
            price = 0.0,
            imageUrl = "android.resource://com.hotel.ordering/drawable/img_minibar",
            category = ServiceCategory.HOUSEKEEPING,
            rating = 4.7f,
            reviewCount = 145
        )
    )
    
    val conciergeServices = listOf(
        MenuItem(
            id = "con001",
            name = "Restaurant Reservation",
            description = "Book a table at local restaurants",
            price = 0.0,
            imageUrl = "https://images.unsplash.com/photo-1414235077428-338989a2e8c0",
            category = ServiceCategory.CONCIERGE,
            availableCustomizations = listOf(
                Customization("Premium Dining", 0.0),
                Customization("Special Occasion", 0.0)
            ),
            isPopular = true,
            rating = 4.9f,
            reviewCount = 423
        ),
        MenuItem(
            id = "con002",
            name = "Transportation Service",
            description = "Airport or city transportation arrangement",
            price = 0.0,
            imageUrl = "https://images.unsplash.com/photo-1449965408869-eaa3f722e40d",
            category = ServiceCategory.CONCIERGE,
            availableCustomizations = listOf(
                Customization("Luxury Vehicle", 50.0),
                Customization("Airport Transfer", 0.0)
            ),
            rating = 4.8f,
            reviewCount = 312
        ),
        MenuItem(
            id = "con003",
            name = "Tour Booking",
            description = "Local tours and attractions booking",
            price = 0.0,
            imageUrl = "https://images.unsplash.com/photo-1488646953014-85cb44e25828",
            category = ServiceCategory.CONCIERGE,
            rating = 4.7f,
            reviewCount = 198
        )
    )
    
    val laundryServices = listOf(
        MenuItem(
            id = "lau001",
            name = "Standard Laundry",
            description = "Washing and folding service",
            price = 15.0,
            imageUrl = "https://images.unsplash.com/photo-1517677208171-0bc6725a3e60",
            category = ServiceCategory.LAUNDRY,
            availableCustomizations = listOf(
                Customization("Express Service (4hrs)", 10.0),
                Customization("Ironing", 5.0)
            ),
            isPopular = true,
            rating = 4.7f,
            reviewCount = 234
        ),
        MenuItem(
            id = "lau002",
            name = "Dry Cleaning",
            description = "Professional dry cleaning service",
            price = 25.0,
            imageUrl = "https://images.unsplash.com/photo-1582735689369-4fe89db7114c",
            category = ServiceCategory.LAUNDRY,
            availableCustomizations = listOf(
                Customization("Express (24hrs)", 15.0),
                Customization("Delicate Items", 10.0)
            ),
            rating = 4.8f,
            reviewCount = 178
        ),
        MenuItem(
            id = "lau003",
            name = "Shoe Shine",
            description = "Professional shoe polishing",
            price = 8.0,
            imageUrl = "https://images.unsplash.com/photo-1543163521-1bf539c55dd2",
            category = ServiceCategory.LAUNDRY,
            rating = 4.6f,
            reviewCount = 89
        )
    )
    
    val techSupportServices = listOf(
        MenuItem(
            id = "tech001",
            name = "WiFi Setup",
            description = "Assistance with WiFi connection",
            price = 0.0,
            imageUrl = "https://images.unsplash.com/photo-1606904825846-647eb07f5be2",
            category = ServiceCategory.TECH_SUPPORT,
            isPopular = true,
            rating = 4.8f,
            reviewCount = 267
        ),
        MenuItem(
            id = "tech002",
            name = "TV Setup",
            description = "Help with TV and streaming services",
            price = 0.0,
            imageUrl = "https://images.unsplash.com/photo-1593784991095-a205069470b6",
            category = ServiceCategory.TECH_SUPPORT,
            rating = 4.6f,
            reviewCount = 156
        ),
        MenuItem(
            id = "tech003",
            name = "Device Charging",
            description = "Charger delivery for various devices",
            price = 5.0,
            imageUrl = "https://images.unsplash.com/photo-1583863788434-e58a36330cf0",
            category = ServiceCategory.TECH_SUPPORT,
            rating = 4.7f,
            reviewCount = 134
        )
    )
    
    fun getItemsByCategory(category: ServiceCategory): List<MenuItem> {
        return when (category) {
            ServiceCategory.ROOM_SERVICE -> roomServiceItems
            ServiceCategory.SPA -> spaServices
            ServiceCategory.HOUSEKEEPING -> housekeepingServices
            ServiceCategory.CONCIERGE -> conciergeServices
            ServiceCategory.LAUNDRY -> laundryServices
            ServiceCategory.TECH_SUPPORT -> techSupportServices
        }
    }
    
    fun getAllItems(): List<MenuItem> {
        return roomServiceItems + spaServices + housekeepingServices + 
                conciergeServices + laundryServices + techSupportServices
    }
    
    fun getItemById(id: String): MenuItem? {
        return getAllItems().find { it.id == id }
    }
}
