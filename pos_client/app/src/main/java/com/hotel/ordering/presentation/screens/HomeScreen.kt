package com.hotel.ordering.presentation.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import coil.compose.AsyncImage
import com.hotel.ordering.R
import com.hotel.ordering.data.model.ServiceCategory
import com.hotel.ordering.presentation.theme.*
import com.hotel.ordering.presentation.viewmodel.HomeViewModel

data class CategoryInfo(
    val category: ServiceCategory,
    val imageUrl: String,
    val topBarColor: Color
)


val categories = listOf(
    CategoryInfo(
        ServiceCategory.ROOM_SERVICE,
        "https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=800&q=80",
        Color(0xFFB87333)
    ),
    CategoryInfo(
        ServiceCategory.SPA,
        "https://images.unsplash.com/photo-1544161515-4ab6ce6db874?w=800&q=80",
        Color(0xFF8B7355) // earthy brown
    ),
    CategoryInfo(
        ServiceCategory.HOUSEKEEPING,
        "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=800&q=80",
        Color(0xFFD4AF37) // gold/beige tone
    ),
    CategoryInfo(
        ServiceCategory.CONCIERGE,
        "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800&q=80",
        Color(0xFF8B4513) // saddle brown
    ),
    CategoryInfo(
        ServiceCategory.LAUNDRY,
        "https://images.unsplash.com/photo-1582735689369-4fe89db7114c?w=800&q=80",
        Color(0xFF6B8E23) // olive/green tone
    ),
    CategoryInfo(
        ServiceCategory.TECH_SUPPORT,
        "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=800&q=80",
        Color(0xFF4682B4) // steel blue
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCategoryClick: (ServiceCategory) -> Unit = {},
    onCartClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Welcome",
                                style = MaterialTheme.typography.titleSmall
                            )
                            uiState.guestName?.let { name ->
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                        }
                    },
                    actions = {
                        Row(
                            modifier = Modifier.padding(end = Dimens.SpacingMedium),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Room ${uiState.roomNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(end = Dimens.SpacingSmall)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF9E9E9E), // Gray color
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            floatingActionButton = {
                if (uiState.cartItemCount > 0) {
                    val scale by animateFloatAsState(
                        targetValue = if (uiState.cartItemCount > 0) 1f else 0f,
                        animationSpec = spring(dampingRatio = 0.5f),
                        label = "cart_fab_scale"
                    )
                    
                    ExtendedFloatingActionButton(
                        onClick = onCartClick,
                        modifier = Modifier.scale(scale),
                        containerColor = MaterialTheme.colorScheme.secondary,
                        icon = {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.error
                                    ) {
                                        Text(text = uiState.cartItemCount.toString())
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.ShoppingCart,
                                    contentDescription = "View Cart"
                                )
                            }
                        },
                        text = {
                            Text(
                                text = "$${String.format("%.2f", uiState.cartTotal)}",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Grid takes needed space (approx 620dp for 3 rows) but doesn't force expansion
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(2.dp),
                    modifier = Modifier.heightIn(min = 200.dp, max = 650.dp), 
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(categories.size) { index ->
                        CategoryCard(
                            categoryInfo = categories[index],
                            onClick = { onCategoryClick(categories[index].category) }
                        )
                    }
                }

                // Active Items List (Footer)
                if (uiState.activeItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp)) // Exactly 3x2dp = 6dp spacing
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f) // Takes remaining space
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "Live Order Updates",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = Dimens.SpacingLarge, start = Dimens.SpacingMedium, end = Dimens.SpacingMedium, bottom = Dimens.SpacingMedium)
                        )

                        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
                        
                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Custom Scrollbar (Left Side)
                            val totalItems = uiState.activeItems.size
                            // Basic estimation: If we have many items, show bar.
                            // We use a simple layout-based approximation for the indicator.
                            
                            val showScrollbar = totalItems > 3 // Show if likely to scroll (approx > 3 items)
                            
                            if (showScrollbar) {
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .fillMaxHeight()
                                        .background(Color.LightGray.copy(alpha = 0.3f))
                                ) {
                                    val firstVisible = listState.firstVisibleItemIndex
                                    val visibleCount = listState.layoutInfo.visibleItemsInfo.size
                                    
                                    if (totalItems > 0) {
                                       val weightTop = firstVisible.toFloat()
                                       val weightThumb = visibleCount.toFloat().coerceAtLeast(1f)
                                       val weightBottom = (totalItems - firstVisible - visibleCount).toFloat().coerceAtLeast(0f)
                                       
                                       Column(Modifier.fillMaxHeight()) {
                                           if (weightTop > 0) Spacer(Modifier.weight(weightTop))
                                           Box(
                                                modifier = Modifier
                                                    .weight(weightThumb)
                                                    .fillMaxWidth()
                                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                                           )
                                           if (weightBottom > 0) Spacer(Modifier.weight(weightBottom))
                                       }
                                    }
                                }
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                itemsIndexed(
                                    items = uiState.activeItems,
                                    key = { _, item -> item.posRowId } 
                                ) { index, item ->
                                    val displayNumber = index + 1 // Sequential Numbering
                                    
                                    Column(modifier = Modifier.padding(horizontal = Dimens.SpacingMedium)) {
                                        val statusColor = when(item.status) {
                                            com.hotel.ordering.data.model.OrderStatus.RECEIVED -> Color(0xFF2196F3) 
                                            com.hotel.ordering.data.model.OrderStatus.PREPARING -> Color(0xFFFF9800)
                                            com.hotel.ordering.data.model.OrderStatus.ON_THE_WAY -> Color(0xFFCDDC39)
                                            com.hotel.ordering.data.model.OrderStatus.DELIVERED -> Color(0xFF4CAF50)
                                        }
                                        
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Sequential Index
                                            Text(
                                                text = "#$displayNumber", 
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.width(60.dp)
                                            )
                                            
                                            // Item Name
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.headlineSmall,
                                                modifier = Modifier.weight(1f)
                                            )
                                            
                                            // Status
                                            Surface(
                                                color = statusColor,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = item.status.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                        
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                            thickness = 1.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Evacuation Overlay (Now outside Scaffold, inside Box)
        EvacuationOverlay(isVisible = uiState.isEvacuationMode)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryCard(
    categoryInfo: CategoryInfo,
    onClick: () -> Unit
) {
    // Press interaction
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    // Press scale
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = 0.6f,
            stiffness = Spring.StiffnessLow
        ),
        label = "press_scale"
    )
    
    // Brightness animation
    val brightness by animateFloatAsState(
        targetValue = if (isPressed) 1.2f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "brightness"
    )
    
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .zIndex(if (isPressed) 1f else 0f)
            .scale(scale),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        border = BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        ),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Photo background
            AsyncImage(
                model = categoryInfo.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(
                    ColorMatrix().apply { setToScale(brightness, brightness, brightness, 1f) }
                )
            )
            
            // Dark gradient overlay for text readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.3f),
                                    Color.Black.copy(alpha = 0.7f)
                                )
                            )
                        )
                        drawContent()
                    }
            )
            

            
            // Text content (centered)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.SpacingMedium)
            ) {
                Text(
                    text = categoryInfo.category.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(Dimens.SpacingExtraSmall))
                
                Text(
                    text = categoryInfo.category.description,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HotelOrderingTheme {
        HomeScreen()
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenDarkPreview() {
    HotelOrderingTheme(darkTheme = true) {
        HomeScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun CategoryCardPreview() {
    HotelOrderingTheme {
        CategoryCard(
            categoryInfo = categories[0],
            onClick = {}
        )
    }
}

@Composable
fun EvacuationOverlay(isVisible: Boolean) {
    if (!isVisible) return

    var showMap by remember { mutableStateOf(false) }
    
    // Toggle view loop
    LaunchedEffect(isVisible) {
        while(isVisible) {
            showMap = false
            kotlinx.coroutines.delay(10000)
            showMap = true
            kotlinx.coroutines.delay(10000)
        }
    }
    
    // Flashing Animation for Alarm
    val infiniteTransition = rememberInfiniteTransition(label = "alarm_flash")
    val color by infiniteTransition.animateColor(
        initialValue = Color.Red,
        targetValue = Color.White,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "color"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(100f) // Ensure it covers everything
    ) {
        if (showMap) {
            Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
                // Map Image - Stretched to fill screen
                AsyncImage(
                    model = R.drawable.evacuation_map,
                    contentDescription = "Evacuation Map",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
            }
        } else {
            // Flashing Alarm Screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ATTENTION!\nGO TO THE EXIT!",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = MaterialTheme.typography.displayLarge.fontSize * 2
                    ),
                    fontWeight = FontWeight.Bold,
                    color = if (color == Color.Red) Color.White else Color.Red,
                    textAlign = TextAlign.Center,
                    lineHeight = MaterialTheme.typography.displayLarge.lineHeight * 1.5,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
