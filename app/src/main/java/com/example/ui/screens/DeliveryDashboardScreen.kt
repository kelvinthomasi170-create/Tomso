package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.OrderWorkflow
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.*

@Composable
fun DeliveryDashboardScreen(
    state: TomsoUiState,
    onBack: () -> Unit,
    onAdvanceOrder: (OrderEntity) -> Unit
) {
    val s = state.strings
    val agent = state.activeUser
    val assignedOrders = state.orders.filter {
        it.deliveryAgentId == agent?.id || it.deliveryAgentId.isBlank()
    }
    val inTransit = assignedOrders.count { it.status == OrderWorkflow.IN_TRANSIT }
    val completed = assignedOrders.count { it.status == OrderWorkflow.DELIVERED || it.status == OrderWorkflow.COMPLETED }
    val fees = assignedOrders.sumOf { it.deliveryFeeTzs }

    Scaffold(
        topBar = { TomsoSubScreenTopBar(title = s.deliveryDashboard, onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { DemoNoticeBanner(text = s.noLiveGpsNote) }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        title = if (state.lang == TomsoLang.SW) "Oda Zilizopangwa" else "Assigned Jobs",
                        value = "${assignedOrders.size}",
                        icon = Icons.Rounded.LocalShipping,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = if (state.lang == TomsoLang.SW) "Njiani" else "In Transit",
                        value = "$inTransit",
                        icon = Icons.Rounded.DirectionsCar,
                        tint = StatusInfo,
                        containerTint = StatusInfoBg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        title = if (state.lang == TomsoLang.SW) "Zilizofika" else "Delivered",
                        value = "$completed",
                        icon = Icons.Rounded.TaskAlt,
                        tint = StatusSuccess,
                        containerTint = StatusSuccessBg,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = s.deliveryFee,
                        value = formatTzs(fees),
                        icon = Icons.Rounded.Payments,
                        tint = GoldenYellowDark,
                        containerTint = GoldenYellowContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            items(assignedOrders, key = { it.id }) { order ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(order.orderRef, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            StatusPill(orderStatusLabel(order.status, state.lang), order.status)
                        }
                        Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("${order.region}, ${order.district} — ${order.streetLocation}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${s.deliveryFee}: ${formatTzs(order.deliveryFeeTzs)}", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                            val next = OrderWorkflow.nextStep(order.status)
                            if (next != null && order.status != OrderWorkflow.COMPLETED && order.status != OrderWorkflow.REJECTED) {
                                Button(
                                    onClick = { onAdvanceOrder(order) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("del_advance_${order.id}")
                                ) {
                                    Text(orderStatusLabel(next, state.lang))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
