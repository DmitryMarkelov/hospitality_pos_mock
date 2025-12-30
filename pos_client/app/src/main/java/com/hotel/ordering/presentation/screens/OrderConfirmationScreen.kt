package com.hotel.ordering.presentation.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hotel.ordering.data.model.OrderStatus
import com.hotel.ordering.presentation.theme.Dimens
import com.hotel.ordering.presentation.theme.HotelOrderingTheme
import com.hotel.ordering.presentation.viewmodel.OrderViewModel

@Composable
fun OrderConfirmationScreen(
    orderId: String? = null,
    onTrackOrder: () -> Unit = {},
    onOrderMore: () -> Unit = {},
    onBackToHome: () -> Unit = {},
    viewModel: OrderViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(Unit) {
        // Wait a moment to show the success animation
kotlinx.coroutines.delay(300)
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.SpacingLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(Dimens.SpacingExtraLarge))
        
        AnimatedCheckmark()
        
        Spacer(Modifier.height(Dimens.SpacingLarge))
        
        Text(
            text = "Order Confirmed!",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(Modifier.height(Dimens.SpacingSmall))
        
        uiState.currentOrder?.let { order ->
            Text(
                text = "Order #${order.id}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(Modifier.height(Dimens.SpacingLarge))
            
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.SpacingMedium)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Delivery to",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Room ${order.roomNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    Spacer(Modifier.height(Dimens.SpacingSmall))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Estimated Time",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = order.estimatedDelivery,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    
                    Spacer(Modifier.height(Dimens.SpacingSmall))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total Amount",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "$${String.format("%.2f", order.totalPrice)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            Spacer(Modifier.height(Dimens.SpacingLarge))
            
            OrderStatusTimeline(currentStatus = uiState.orderStatus)
        }
        
        Spacer(Modifier.weight(1f))
        
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
        ) {
            Button(
                onClick = onOrderMore,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.MinTouchTarget)
            ) {
                Text("Order More")
            }
            
            OutlinedButton(
                onClick = onBackToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.MinTouchTarget)
            ) {
                Text("Back to Home")
            }
        }
    }
}

@Composable
fun AnimatedCheckmark() {
    val infiniteTransition = rememberInfiniteTransition(label = "checkmark")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Order Confirmed",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.SpacingLarge),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun OrderStatusTimeline(currentStatus: OrderStatus) {
    val statuses = listOf(
        OrderStatus.RECEIVED to "Received",
        OrderStatus.PREPARING to "Preparing",
        OrderStatus.ON_THE_WAY to "On the Way",
        OrderStatus.DELIVERED to "Delivered"
    )
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(Dimens.SpacingMedium)
        ) {
            Text(
                text = "Order Status",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = Dimens.SpacingMedium)
            )
            
            statuses.forEachIndexed { index, (status, label) ->
                val isCompleted = status.ordinal <= currentStatus.ordinal
                val isCurrent = status == currentStatus
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusIndicator(
                        isCompleted = isCompleted,
                        isCurrent = isCurrent
                    )
                    
                    Spacer(Modifier.width(Dimens.SpacingMedium))
                    
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            style = if (isCurrent) {
                                MaterialTheme.typography.titleMedium
                            } else {
                                MaterialTheme.typography.bodyLarge
                            },
                            color = if (isCompleted) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            }
                        )
                        
                        if (isCurrent) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = Dimens.SpacingExtraSmall)
                            )
                        }
                    }
                    
                    if (isCompleted && !isCurrent) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                if (index < statuses.size - 1) {
                    Divider(
                        modifier = Modifier.padding(
                            start = 24.dp,
                            top = Dimens.SpacingSmall,
                            bottom = Dimens.SpacingSmall
                        ),
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StatusIndicator(
    isCompleted: Boolean,
    isCurrent: Boolean
) {
    val color = when {
        isCompleted -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
    }
    
    if (isCurrent) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
        
        Canvas(modifier = Modifier.size(24.dp)) {
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = size.minDimension / 2,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    } else {
        Surface(
            modifier = Modifier.size(24.dp),
            shape = MaterialTheme.shapes.small,
            color = if (isCompleted) color else Color.Transparent,
            border = if (!isCompleted) {
                androidx.compose.foundation.BorderStroke(2.dp, color)
            } else null
        ) {
            if (isCompleted) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderConfirmationScreenPreview() {
    HotelOrderingTheme {
        OrderConfirmationScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun OrderStatusTimelinePreview() {
    HotelOrderingTheme {
        OrderStatusTimeline(currentStatus = OrderStatus.PREPARING)
    }
}
