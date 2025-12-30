package com.hotel.ordering.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.hotel.ordering.data.MockDataProvider
import com.hotel.ordering.data.model.Customization
import com.hotel.ordering.data.model.MenuItem
import com.hotel.ordering.presentation.theme.Dimens
import com.hotel.ordering.presentation.theme.HotelOrderingTheme
import com.hotel.ordering.presentation.viewmodel.ItemDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    itemId: String,
    onBackClick: () -> Unit = {},
    onCartClick: () -> Unit = {},
    onAddedToCart: () -> Unit = {},
    viewModel: ItemDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    
    LaunchedEffect(itemId) {
        viewModel.loadItem(itemId)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onCartClick) {
                        Icon(Icons.Default.ShoppingCart, "Cart")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF9E9E9E), // Gray color
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            uiState.selectedItem?.let { item ->
                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = Dimens.CardElevation
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.SpacingMedium),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val customizationPrice = uiState.selectedCustomizations.sumOf { it.price }
                        val totalPrice = (item.price + customizationPrice) * uiState.quantity
                        
                        Text(
                            text = if (totalPrice == 0.0) "Free" else "$${String.format("%.2f", totalPrice)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Button(
                            onClick = {
                                if (viewModel.addToCart()) {
                                    onAddedToCart()
                                }
                            },
                            modifier = Modifier.height(Dimens.MinTouchTarget)
                        ) {
                            Icon(Icons.Default.ShoppingCart, null)
                            Spacer(Modifier.width(Dimens.SpacingSmall))
                            Text("Add to Cart")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            uiState.selectedItem?.let { item ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(paddingValues)
                ) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentScale = ContentScale.Crop
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.SpacingMedium)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        
                        Text(
                            text = if (item.price == 0.0) "Free" else "$${String.format("%.2f", item.price)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = Dimens.SpacingSmall)
                        )
                        
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(vertical = Dimens.SpacingMedium)
                        )
                        
                        if (item.availableCustomizations.isNotEmpty()) {
                            Divider(modifier = Modifier.padding(vertical = Dimens.SpacingMedium))
                            
                            Text(
                                text = "Customizations",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(bottom = Dimens.SpacingSmall)
                            )
                            
                            item.availableCustomizations.forEach { customization ->
                                CustomizationCheckbox(
                                    customization = customization,
                                    isSelected = uiState.selectedCustomizations.any { it.name == customization.name },
                                    onToggle = { viewModel.toggleCustomization(customization) }
                                )
                            }
                        }
                        
                        Divider(modifier = Modifier.padding(vertical = Dimens.SpacingMedium))
                        
                        Text(
                            text = "Special Instructions",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(bottom = Dimens.SpacingSmall)
                        )
                        
                        OutlinedTextField(
                            value = uiState.specialInstructions,
                            onValueChange = { viewModel.updateSpecialInstructions(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Add any special requests...") },
                            minLines = 3,
                            maxLines = 5
                        )
                        
                        Divider(modifier = Modifier.padding(vertical = Dimens.SpacingMedium))
                        
                        if (item.price > 0.0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Quantity",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { viewModel.updateQuantity(uiState.quantity - 1) },
                                        enabled = uiState.quantity > 1
                                    ) {
                                        Icon(Icons.Default.Remove, "Decrease")
                                    }
                                    
                                    Text(
                                        text = uiState.quantity.toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        modifier = Modifier.padding(horizontal = Dimens.SpacingMedium)
                                    )
                                    
                                    IconButton(
                                        onClick = { viewModel.updateQuantity(uiState.quantity + 1) }
                                    ) {
                                        Icon(Icons.Default.Add, "Increase")
                                    }
                                }
                            }
                        } else {
                            // Free items - no quantity control, always 1
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Quantity",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "1",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                        }
                        
                        if (item.nutritionalInfo != null) {
                            Divider(modifier = Modifier.padding(vertical = Dimens.SpacingMedium))
                            
                            Text(
                                text = "Nutritional Information",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(bottom = Dimens.SpacingSmall)
                            )
                            
                            Text(
                                text = item.nutritionalInfo,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                        
                        Spacer(Modifier.height(Dimens.SpacingExtraLarge))
                    }
                }
            }
        }
    }
}

@Composable
fun CustomizationCheckbox(
    customization: Customization,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.SpacingSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() }
        )
        
        Spacer(Modifier.width(Dimens.SpacingSmall))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = customization.name,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        
        if (customization.price > 0) {
            Text(
                text = "+$${String.format("%.2f", customization.price)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ItemDetailScreenPreview() {
    HotelOrderingTheme {
        ItemDetailScreen(itemId = "rs001")
    }
}

@Preview(showBackground = true)
@Composable
fun CustomizationCheckboxPreview() {
    HotelOrderingTheme {
        CustomizationCheckbox(
            customization = Customization("Extra Cheese", 2.5),
            isSelected = false,
            onToggle = {}
        )
    }
}
