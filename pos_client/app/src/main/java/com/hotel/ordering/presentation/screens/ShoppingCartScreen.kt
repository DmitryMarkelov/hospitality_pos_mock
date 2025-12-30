package com.hotel.ordering.presentation.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.hotel.ordering.data.MockDataProvider
import com.hotel.ordering.data.model.CartItem
import com.hotel.ordering.presentation.theme.Dimens
import com.hotel.ordering.presentation.theme.HotelOrderingTheme
import com.hotel.ordering.presentation.viewmodel.CartViewModel
import com.hotel.ordering.presentation.viewmodel.DeliveryTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingCartScreen(
    roomNumber: String = "1504",
    onBackClick: () -> Unit = {},
    onPlaceOrder: () -> Unit = {},
    onBrowseMenu: () -> Unit = {},
    viewModel: CartViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Order") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.Close, "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            if (uiState.cartItems.isNotEmpty()) {
                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = Dimens.CardElevation
                ) {
                    Button(
                        onClick = onPlaceOrder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.SpacingMedium)
                            .height(Dimens.MinTouchTarget)
                    ) {
                        Text("Place Order - $${String.format("%.2f", uiState.total)}")
                    }
                }
            }
        }
    ) { paddingValues ->
        if (uiState.cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(Dimens.SpacingExtraLarge)
                ) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    )
                    Spacer(Modifier.height(Dimens.SpacingMedium))
                    Text(
                        text = "Your cart is empty",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(Dimens.SpacingSmall))
                    Text(
                        text = "Add items to get started",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(Dimens.SpacingLarge))
                    Button(onClick = onBrowseMenu) {
                        Text("Browse Menu")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(Dimens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
            ) {
                item {
                    Text(
                        text = "Delivery to: Room $roomNumber",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = Dimens.SpacingSmall)
                    )
                }
                
                item {
                    Card {
                        Column(
                            modifier = Modifier.padding(Dimens.SpacingMedium)
                        ) {
                            Text(
                                text = "Delivery Time",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = Dimens.SpacingSmall)
                            )
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = uiState.deliveryTime == DeliveryTime.ASAP,
                                    onClick = { viewModel.setDeliveryTime(DeliveryTime.ASAP) }
                                )
                                Text("ASAP")
                                
                                Spacer(Modifier.width(Dimens.SpacingLarge))
                                
                                RadioButton(
                                    selected = uiState.deliveryTime == DeliveryTime.SCHEDULED,
                                    onClick = { viewModel.setDeliveryTime(DeliveryTime.SCHEDULED) }
                                )
                                Text("Schedule")
                            }
                        }
                    }
                }
                
                items(
                    items = uiState.cartItems,
                    key = { it.menuItem.id }
                ) { cartItem ->
                    AnimatedVisibility(
                        visible = true,
                        exit = slideOutHorizontally() + fadeOut()
                    ) {
                        CartItemCard(
                            cartItem = cartItem,
                            onQuantityChange = { newQuantity ->
                                viewModel.updateQuantity(cartItem, newQuantity)
                            },
                            onRemove = { viewModel.removeItem(cartItem) }
                        )
                    }
                }
                
                item {
                    OrderSummary(
                        subtotal = uiState.subtotal,
                        serviceFee = uiState.serviceFee,
                        tax = uiState.tax,
                        total = uiState.total
                    )
                }
            }
        }
    }
}

@Composable
fun CartItemCard(
    cartItem: CartItem,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.SpacingMedium)
        ) {
            AsyncImage(
                model = cartItem.menuItem.imageUrl,
                contentDescription = cartItem.menuItem.name,
                modifier = Modifier
                    .size(Dimens.CartItemImageSize)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
            
            Spacer(Modifier.width(Dimens.SpacingMedium))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = cartItem.menuItem.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(Dimens.IconSmall)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                
                if (cartItem.selectedCustomizations.isNotEmpty()) {
                    Text(
                        text = cartItem.selectedCustomizations.joinToString(", ") { it.name },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                if (cartItem.specialInstructions.isNotEmpty()) {
                    Text(
                        text = "Note: ${cartItem.specialInstructions}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(Modifier.height(Dimens.SpacingSmall))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${String.format("%.2f", cartItem.totalPrice)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledIconButton(
                            onClick = { onQuantityChange(cartItem.quantity - 1) },
                            modifier = Modifier.size(32.dp),
                            enabled = cartItem.quantity > 1
                        ) {
                            Icon(Icons.Default.Remove, "Decrease", modifier = Modifier.size(16.dp))
                        }
                        
                        Text(
                            text = cartItem.quantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = Dimens.SpacingMedium)
                        )
                        
                        FilledIconButton(
                            onClick = { onQuantityChange(cartItem.quantity + 1) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, "Increase", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderSummary(
    subtotal: Double,
    serviceFee: Double,
    tax: Double,
    total: Double
) {
    Card {
        Column(
            modifier = Modifier.padding(Dimens.SpacingMedium)
        ) {
            Text(
                text = "Order Summary",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = Dimens.SpacingSmall)
            )
            
            Divider(modifier = Modifier.padding(vertical = Dimens.SpacingSmall))
            
            SummaryRow("Subtotal", subtotal)
            SummaryRow("Service Fee", serviceFee)
            SummaryRow("Tax", tax)
            
            Divider(modifier = Modifier.padding(vertical = Dimens.SpacingSmall))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "$${String.format("%.2f", total)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, amount: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.SpacingExtraSmall),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "$${String.format("%.2f", amount)}",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ShoppingCartScreenPreview() {
    HotelOrderingTheme {
        ShoppingCartScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun CartItemCardPreview() {
    HotelOrderingTheme {
        CartItemCard(
            cartItem = CartItem(
                menuItem = MockDataProvider.roomServiceItems[0],
                quantity = 2
            ),
            onQuantityChange = {},
            onRemove = {}
        )
    }
}
