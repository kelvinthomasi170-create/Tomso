package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.state.OrdersFilter
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.*

@Composable
fun OrdersScreen(
    state: TomsoUiState,
    onFilterChange: (OrdersFilter) -> Unit,
    onConfirmReceipt: (OrderEntity) -> Unit,
    onSetSubStatus: (String, String) -> Unit,
    onOpenNewSubscription: () -> Unit,
    onOpenNewSeasonal: () -> Unit,
    onPaySeasonalDeposit: (SeasonalOrderEntity) -> Unit,
    onTrackOrder: (OrderEntity) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = state.strings
    val activeUser = state.activeUser
    val showAll = activeUser?.role == UserRoles.ADMIN
    val instantList = if (showAll) state.orders else state.orders.filter {
        it.customerId == activeUser?.id || it.sellerId == activeUser?.id
    }
    val subList = if (showAll) state.subscriptions else state.subscriptions.filter {
        it.customerId == activeUser?.id
    }
    val seasonalList = if (showAll) state.seasonalOrders else state.seasonalOrders.filter {
        it.customerId == activeUser?.id || it.sellerId == activeUser?.id
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = ForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.navOrders,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TomsoWhite
                    )
                    CartIconButton(count = state.cartCount, onClick = onOpenCart)
                }
            }
        }

        // 3 Purchasing System Tabs
        val tabs = listOf(
            OrdersFilter.INSTANT to s.instantOrders,
            OrdersFilter.SUBSCRIPTIONS to s.subscriptions,
            OrdersFilter.SEASONAL to s.seasonalOrders
        )
        PrimaryTabRow(
            selectedTabIndex = tabs.indexOfFirst { it.first == state.ordersFilter }.coerceAtLeast(0),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = ForestGreen
        ) {
            tabs.forEach { (filter, label) ->
                Tab(
                    selected = state.ordersFilter == filter,
                    onClick = { onFilterChange(filter) },
                    text = {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("orders_tab_${filter.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state.ordersFilter) {
                OrdersFilter.INSTANT -> {
                    item { DemoNoticeBanner(text = s.testPaymentNotice) }
                    if (instantList.isEmpty()) {
                        item { EmptyStateBox(Icons.Rounded.ReceiptLong, s.noOrders) }
                    } else {
                        items(instantList, key = { it.id }) { order ->
                            InstantOrderCard(
                                order = order,
                                lang = state.lang,
                                s = s,
                                onTrack = { onTrackOrder(order) },
                                onConfirmReceipt = { onConfirmReceipt(order) }
                            )
                        }
                    }
                }

                OrdersFilter.SUBSCRIPTIONS -> {
                    item {
                        Button(
                            onClick = onOpenNewSubscription,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldenYellow,
                                contentColor = OnGoldenYellowContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("new_subscription_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(s.newSubscription, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (subList.isEmpty()) {
                        item { EmptyStateBox(Icons.Rounded.Autorenew, s.noOrders) }
                    } else {
                        items(subList, key = { it.id }) { sub ->
                            SubscriptionCard(
                                sub = sub,
                                lang = state.lang,
                                s = s,
                                onSetStatus = { onSetSubStatus(sub.id, it) }
                            )
                        }
                    }
                }

                OrdersFilter.SEASONAL -> {
                    item {
                        Button(
                            onClick = onOpenNewSeasonal,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("new_seasonal_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Agriculture, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(s.newSeasonalOrder, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (seasonalList.isEmpty()) {
                        item { EmptyStateBox(Icons.Rounded.Agriculture, s.noOrders) }
                    } else {
                        items(seasonalList, key = { it.id }) { order ->
                            SeasonalOrderCard(
                                order = order,
                                lang = state.lang,
                                s = s,
                                onPayDeposit = { onPaySeasonalDeposit(order) }
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun InstantOrderCard(
    order: OrderEntity,
    lang: TomsoLang,
    s: com.example.ui.i18n.TomsoStrings,
    onTrack: () -> Unit,
    onConfirmReceipt: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.orderRef, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusPill(label = orderStatusLabel(order.status, lang), statusKey = order.status)
            }
            Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "${order.sellerName} • ${order.region} • ${order.paymentMethod} (${order.paymentStatus})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(formatTzs(order.totalTzs), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                    Text("Ref: ${order.transactionRef}", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onTrack,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("track_${order.id}")
                    ) {
                        Text(s.trackOrder, color = ForestGreen)
                    }
                    if (order.status == OrderWorkflow.DELIVERED) {
                        Button(
                            onClick = onConfirmReceipt,
                            colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("confirm_${order.id}")
                        ) {
                            Text(s.confirmReceipt)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionCard(
    sub: SubscriptionEntity,
    lang: TomsoLang,
    s: com.example.ui.i18n.TomsoStrings,
    onSetStatus: (String) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(sub.planName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                StatusPill(label = sub.status, statusKey = sub.status)
            }
            Text(sub.productSummary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "${if (sub.frequency == "WEEKLY") (if (lang == TomsoLang.SW) "Kila Wiki" else "Weekly") else (if (lang == TomsoLang.SW) "Kila Mwezi" else "Monthly")} • ${if (lang == TomsoLang.SW) "Ifuatayo" else "Next"}: ${sub.nextDeliveryDate}",
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreen,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(formatTzs(sub.pricePerCycleTzs), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                    Text("${sub.paymentMethod} • ${sub.lastPaymentRef}", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
                if (sub.status != "CANCELLED") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onSetStatus(if (sub.status == "ACTIVE") "PAUSED" else "ACTIVE") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (sub.status == "ACTIVE") s.pause else s.resume, color = ForestGreen)
                        }
                        TextButton(
                            onClick = { onSetStatus("CANCELLED") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(s.cancel, color = StatusDanger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonalOrderCard(
    order: SeasonalOrderEntity,
    lang: TomsoLang,
    s: com.example.ui.i18n.TomsoStrings,
    onPayDeposit: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${order.contractRef} • ${order.cropName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                StatusPill(label = order.status, statusKey = order.status)
            }
            Text(
                text = "${order.quantityLabel} • ${order.sellerName} (${order.region})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${if (lang == TomsoLang.SW) "Tarehe ya mavuno" else "Expected delivery"}: ${order.expectedDeliveryDate}",
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreen
            )
            val progress = (order.depositPaidTzs.toFloat() / order.totalAmountTzs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = FreshGreen,
                trackColor = ForestGreenContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "${if (lang == TomsoLang.SW) "Jumla" else "Total"}: ${formatTzs(order.totalAmountTzs)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                    Text(
                        "${if (lang == TomsoLang.SW) "Amana (TEST)" else "Deposit (TEST)"}: ${formatTzs(order.depositPaidTzs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                if (order.status == "CONTRACT_PENDING") {
                    Button(
                        onClick = onPayDeposit,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(s.payDeposit)
                    }
                }
            }
        }
    }
}
