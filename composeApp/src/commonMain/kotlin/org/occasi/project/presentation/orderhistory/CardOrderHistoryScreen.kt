package org.occasi.project.presentation.orderhistory

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.domain.model.CardOrder
import org.occasi.project.domain.model.OrderStatus
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings

private val primary = Color(0xFF962D37)
private val background = Color(0xFFFFF8F7)
private val onSurfaceVariant = Color(0xFF524343)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardOrderHistoryScreen(viewModel: CardOrderHistoryViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = UiStrings.OrderHistory.TITLE,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { AppNavigator.goBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = UiStrings.Components.BACK_CONTENT_DESCRIPTION,
                            tint = primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> LoadingContent()
                state.error != null -> ErrorContent(
                    error = state.error!!,
                    onRetry = { viewModel.loadOrders() }
                )
                state.orders.isEmpty() -> EmptyContent()
                else -> OrderListContent(orders = state.orders)
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = primary)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = UiStrings.MyServices.LOADING_ORDERS,
                fontSize = 14.sp,
                color = onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorContent(error: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = error,
                fontSize = 14.sp,
                color = Color(0xFFF44336),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            PrimaryButton(
                text = "Retry",
                onClick = onRetry
            )
        }
    }
}

@Composable
private fun EmptyContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.ShoppingBag,
                contentDescription = null,
                tint = Color(0xFFCCBBBB),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = UiStrings.OrderHistory.NO_ORDERS_YET,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UiStrings.OrderHistory.ORDERS_WILL_APPEAR,
                fontSize = 13.sp,
                color = onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OrderListContent(orders: List<CardOrder>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }
        items(orders, key = { it.id }) { order ->
            OrderCard(order = order)
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun OrderCard(order: CardOrder) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                AppNavigator.navigateTo(Screen.CardOrderDetail(order.id))
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.cardName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Order type badge + quantity
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (order.isSample) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF0F0FF)
                        ) {
                            Text(
                                text = "Sample",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF3F51B5),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFFFF3E0)
                        ) {
                            Text(
                                text = "Bulk",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFE65100),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = "Qty: ${order.quantity}",
                        fontSize = 13.sp,
                        color = onSurfaceVariant
                    )
                }
                Text(
                    text = "₹${order.totalPrice}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = formatOrderDate(order.orderDate),
                fontSize = 12.sp,
                color = onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatusBadge(status: OrderStatus) {
    val (bgColor, textColor) = when (status) {
        OrderStatus.PENDING -> Color(0xFFFFF8E1) to Color(0xFFF9A825)
        OrderStatus.CONFIRMED -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        OrderStatus.PROCESSING -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        OrderStatus.SHIPPED -> Color(0xFFEDE7F6) to Color(0xFF6A1B9A)
        OrderStatus.DELIVERED -> Color(0xFFE8F5E9) to Color(0xFF1B5E20)
        OrderStatus.CANCELLED -> Color(0xFFFFEBEE) to Color(0xFFC62828)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor
    ) {
        Text(
            text = status.displayName,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

private fun formatOrderDate(dateStr: String): String {
    // orderDate comes as ISO string like "2024-01-15T10:30:00"
    return try {
        val parts = dateStr.split("T")
        if (parts.size >= 2) {
            val datePart = parts[0] // "2024-01-15"
            val timePart = parts[1].substringBefore(".").take(5) // "10:30"
            "$datePart at $timePart"
        } else {
            dateStr
        }
    } catch (_: Exception) {
        dateStr
    }
}
