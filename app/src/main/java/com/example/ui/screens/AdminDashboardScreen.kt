package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.*

private enum class AdminSection(val labelSw: String, val labelEn: String) {
    OVERVIEW("Muhtasari", "Overview"),
    CUSTOMERS("Wateja", "Customers"),
    SELLERS("Wakulima & Wauzaji", "Farmers & Suppliers"),
    PRODUCTS("Bidhaa", "Products"),
    CATEGORIES("Makundi", "Categories"),
    ORDERS("Oda", "Orders"),
    SUBSCRIPTIONS("Mipango", "Subscriptions"),
    SEASONAL("Msimu", "Seasonal"),
    PAYMENTS("Malipo", "Payments"),
    DELIVERY("Usafirishaji", "Delivery"),
    COMMISSIONS("Kamisheni", "Commissions"),
    REPORTS("Ripoti", "Reports"),
    SUPPORT("Msaada", "Support"),
    SETTINGS("Mipangilio", "Settings")
}

@Composable
fun AdminDashboardScreen(
    state: TomsoUiState,
    onBack: () -> Unit,
    onApproveUser: (String, String) -> Unit,
    onApproveProduct: (String, String) -> Unit,
    onAddCategory: (String, String) -> Unit,
    onAdvanceOrder: (OrderEntity) -> Unit,
    onRefundOrder: (String) -> Unit,
    onAssignDelivery: (String, UserEntity) -> Unit,
    onUpdateSeasonalStatus: (String, String) -> Unit,
    onUpdateWithdrawal: (String, String) -> Unit,
    onResolveTicket: (String) -> Unit,
    onUpdateCommissionRate: (Double) -> Unit,
    onToggleLanguage: () -> Unit
) {
    var activeSection by remember { mutableStateOf(AdminSection.OVERVIEW) }
    var newCatSw by remember { mutableStateOf("") }
    var newCatEn by remember { mutableStateOf("") }
    var commissionSlider by remember(state.settings.commissionRatePercent) {
        mutableFloatStateOf(state.settings.commissionRatePercent.toFloat())
    }

    val customers = state.users.filter { it.role == UserRoles.CUSTOMER }
    val farmers = state.users.filter { it.role == UserRoles.FARMER }
    val suppliers = state.users.filter { it.role == UserRoles.SUPPLIER }
    val sellers = farmers + suppliers
    val validOrders = state.orders.filter { it.status != OrderWorkflow.REJECTED }
    val pendingOrders = state.orders.count { it.status == OrderWorkflow.RECEIVED || it.status == OrderWorkflow.PAYMENT_VERIFIED }
    val completedOrders = state.orders.count { it.status == OrderWorkflow.COMPLETED || it.status == OrderWorkflow.DELIVERED }
    val totalSales = validOrders.sumOf { it.totalTzs }
    val totalCommissions = validOrders.sumOf { it.commissionTzs }
    val deliveryRevenue = validOrders.sumOf { it.deliveryFeeTzs }

    Scaffold(
        topBar = { TomsoSubScreenTopBar(title = state.strings.adminDashboard, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // 14-section Admin Navigation Menu
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AdminSection.entries) { section ->
                    FilterChip(
                        selected = activeSection == section,
                        onClick = { activeSection = section },
                        label = {
                            Text(
                                if (state.lang == TomsoLang.SW) section.labelSw else section.labelEn,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = TomsoWhite
                        ),
                        modifier = Modifier.testTag("admin_sec_${section.name.lowercase()}")
                    )
                }
            }
            HorizontalDivider()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { DemoNoticeBanner(text = state.strings.demoBanner) }

                when (activeSection) {
                    AdminSection.OVERVIEW -> {
                        // All 10 KPI cards
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiCard("Wateja / Customers", "${customers.size}", Icons.Rounded.People, modifier = Modifier.weight(1f))
                                    KpiCard("Wakulima / Farmers", "${farmers.size}", Icons.Rounded.Agriculture, FreshGreen, FreshGreenContainer, Modifier.weight(1f))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiCard("Wauzaji / Suppliers", "${suppliers.size}", Icons.Rounded.Storefront, modifier = Modifier.weight(1f))
                                    KpiCard("Bidhaa / Products", "${state.products.size}", Icons.Rounded.Inventory2, StatusInfo, StatusInfoBg, Modifier.weight(1f))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiCard("Jumla ya Oda", "${state.orders.size}", Icons.Rounded.ReceiptLong, modifier = Modifier.weight(1f))
                                    KpiCard("Zinazosubiri", "$pendingOrders", Icons.Rounded.PendingActions, StatusWarning, StatusWarningBg, Modifier.weight(1f))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiCard("Zilizokamilika", "$completedOrders", Icons.Rounded.CheckCircle, StatusSuccess, StatusSuccessBg, Modifier.weight(1f))
                                    KpiCard("Mauzo / Total Sales", formatTzs(totalSales), Icons.Rounded.TrendingUp, ForestGreen, ForestGreenContainer, Modifier.weight(1f))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiCard("Kamisheni TOMSO", formatTzs(totalCommissions), Icons.Rounded.Percent, GoldenYellowDark, GoldenYellowContainer, Modifier.weight(1f))
                                    KpiCard("Mapato Usafiri", formatTzs(deliveryRevenue), Icons.Rounded.LocalShipping, StatusInfo, StatusInfoBg, Modifier.weight(1f))
                                }
                            }
                        }
                        item { SalesBarChartCard(orders = validOrders, lang = state.lang) }
                        item { RegionalPerformanceCard(orders = validOrders, lang = state.lang) }
                    }

                    AdminSection.CUSTOMERS -> {
                        items(customers, key = { it.id }) { c ->
                            AdminUserRow(c, state.lang, onApproveUser)
                        }
                    }

                    AdminSection.SELLERS -> {
                        items(sellers, key = { it.id }) { sel ->
                            AdminUserRow(sel, state.lang, onApproveUser)
                        }
                    }

                    AdminSection.PRODUCTS -> {
                        items(state.products, key = { it.id }) { p ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(p.nameSw, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("${p.sellerName} • ${formatTzs(p.priceTzs)}/${p.unit} • Stock ${p.stockQty}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                        StatusPill(p.approvalStatus, p.approvalStatus)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onApproveProduct(p.id, "APPROVED") },
                                            colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) { Text(state.strings.approve) }
                                        OutlinedButton(
                                            onClick = { onApproveProduct(p.id, "REJECTED") },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) { Text(state.strings.reject, color = StatusDanger) }
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.CATEGORIES -> {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(newCatSw, { newCatSw = it }, label = { Text("Jina la Kundi (SW)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(newCatEn, { newCatEn = it }, label = { Text("Category Name (EN)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                    Button(
                                        onClick = {
                                            if (newCatSw.isNotBlank()) {
                                                onAddCategory(newCatSw.trim(), newCatEn.trim())
                                                newCatSw = ""
                                                newCatEn = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) { Text("Ongeza Kundi / Add Category") }
                                }
                            }
                        }
                        items(state.categories, key = { it.id }) { cat ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(cat.nameSw, fontWeight = FontWeight.SemiBold)
                                    Text(cat.nameEn, color = TextSecondary)
                                }
                            }
                        }
                    }

                    AdminSection.ORDERS, AdminSection.DELIVERY -> {
                        items(state.orders, key = { it.id }) { order ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${order.orderRef} • ${order.customerName}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        StatusPill(orderStatusLabel(order.status, state.lang), order.status)
                                    }
                                    Text("${order.itemsSummary} • ${order.region}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text("${formatTzs(order.totalTzs)} • ${order.deliveryAgentName.ifBlank { "No agent" }}", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (order.status != OrderWorkflow.COMPLETED && order.status != OrderWorkflow.REJECTED) {
                                            Button(
                                                onClick = { onAdvanceOrder(order) },
                                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) { Text("Advance") }
                                        }
                                        state.deliveryAgents.firstOrNull()?.let { agent ->
                                            if (order.deliveryAgentId.isBlank() && order.status != OrderWorkflow.REJECTED) {
                                                OutlinedButton(
                                                    onClick = { onAssignDelivery(order.id, agent) },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) { Text("Assign ${agent.fullName.substringBefore(" ")}") }
                                            }
                                        }
                                        if (order.paymentStatus != "REFUNDED") {
                                            TextButton(onClick = { onRefundOrder(order.id) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Text("Refund", color = StatusDanger)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.SUBSCRIPTIONS -> {
                        items(state.subscriptions, key = { it.id }) { sub ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${sub.planName} (${sub.customerName})", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        StatusPill(sub.status, sub.status)
                                    }
                                    Text("${sub.frequency} • ${formatTzs(sub.pricePerCycleTzs)} • ${sub.nextDeliveryDate}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }

                    AdminSection.SEASONAL -> {
                        items(state.seasonalOrders, key = { it.id }) { sea ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${sea.contractRef} • ${sea.cropName}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        StatusPill(sea.status, sea.status)
                                    }
                                    Text("${sea.customerName} • ${sea.quantityLabel} • ${formatTzs(sea.totalAmountTzs)}", style = MaterialTheme.typography.bodySmall)
                                    Button(
                                        onClick = { onUpdateSeasonalStatus(sea.id, if (sea.status == "HARVESTING") "DELIVERED" else "HARVESTING") },
                                        colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) { Text(if (sea.status == "HARVESTING") "Mark Delivered" else "Mark Harvesting") }
                                }
                            }
                        }
                    }

                    AdminSection.PAYMENTS -> {
                        items(state.orders, key = { "pay_${it.id}" }) { o ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${o.transactionRef} • ${o.paymentMethod}", fontWeight = FontWeight.Bold)
                                        Text("${o.orderRef} • ${o.customerName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(formatTzs(o.totalTzs), fontWeight = FontWeight.Bold, color = ForestGreen)
                                        StatusPill(o.paymentStatus, o.paymentStatus)
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.COMMISSIONS -> {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("TOMSO Commission Rate: ${"%.1f".format(commissionSlider)}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Slider(
                                        value = commissionSlider,
                                        onValueChange = { commissionSlider = it },
                                        valueRange = 2f..20f,
                                        steps = 35
                                    )
                                    Button(
                                        onClick = { onUpdateCommissionRate(commissionSlider.toDouble()) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) { Text(state.strings.save) }
                                }
                            }
                        }
                        items(state.withdrawals, key = { it.id }) { wd ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${wd.sellerName} • ${formatTzs(wd.amountTzs)}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        StatusPill(wd.status, wd.status)
                                    }
                                    Text("${wd.payoutMethod} • ${wd.accountNumber}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    if (wd.status == "PENDING") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = { onUpdateWithdrawal(wd.id, "APPROVED") }, colors = ButtonDefaults.buttonColors(containerColor = FreshGreen), modifier = Modifier.heightIn(min = 48.dp)) { Text(state.strings.approve) }
                                            OutlinedButton(onClick = { onUpdateWithdrawal(wd.id, "REJECTED") }, modifier = Modifier.heightIn(min = 48.dp)) { Text(state.strings.reject, color = StatusDanger) }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.REPORTS -> {
                        item { SalesBarChartCard(orders = validOrders, lang = state.lang) }
                        item { RegionalPerformanceCard(orders = validOrders, lang = state.lang) }
                        item {
                            Text(if (state.lang == TomsoLang.SW) "Bidhaa Zinazouzwa Zaidi" else "Top-Selling Products", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(state.products.sortedByDescending { it.soldCount }.take(5), key = { "top_${it.id}" }) { p ->
                            Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(p.nameSw, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Text("${p.soldCount} sold", color = ForestGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    AdminSection.SUPPORT -> {
                        items(state.tickets, key = { it.id }) { t ->
                            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(t.subject, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        StatusPill(t.status, t.status)
                                    }
                                    Text("${t.userName}: ${t.message}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    if (t.status == "OPEN") {
                                        Button(onClick = { onResolveTicket(t.id) }, colors = ButtonDefaults.buttonColors(containerColor = FreshGreen), modifier = Modifier.heightIn(min = 48.dp)) {
                                            Text("Resolve")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.SETTINGS -> {
                        item {
                            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("TOMSO Platform Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Commission: ${state.settings.commissionRatePercent}% • Test Payment Mode: ON")
                                    Button(onClick = onToggleLanguage, colors = ButtonDefaults.buttonColors(containerColor = ForestGreen), modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text("${state.strings.language}: ${state.lang.label}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUserRow(user: UserEntity, lang: TomsoLang, onUpdateStatus: (String, String) -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(user.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${roleDisplayName(user.role, lang)} • ${user.region} • ${user.phone}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                StatusPill(user.verificationStatus, user.verificationStatus)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (user.verificationStatus != "VERIFIED") {
                    Button(
                        onClick = { onUpdateStatus(user.id, "VERIFIED") },
                        colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Approve") }
                }
                if (user.verificationStatus != "SUSPENDED") {
                    OutlinedButton(
                        onClick = { onUpdateStatus(user.id, "SUSPENDED") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Suspend", color = StatusDanger) }
                }
            }
        }
    }
}

@Composable
private fun SalesBarChartCard(orders: List<OrderEntity>, lang: TomsoLang) {
    val buckets = listOf("W1", "W2", "W3", "W4")
    val totals = buckets.mapIndexed { idx, _ ->
        orders.filterIndexed { i, _ -> i % 4 == idx }.sumOf { it.totalTzs }.toFloat()
    }
    val maxVal = (totals.maxOrNull() ?: 1f).coerceAtLeast(1f)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                if (lang == TomsoLang.SW) "Takwimu za Mauzo (TZS - DEMO)" else "Sales Analytics (TZS - DEMO)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val barCount = totals.size
                val slotWidth = size.width / barCount
                val barWidth = slotWidth * 0.5f
                totals.forEachIndexed { idx, value ->
                    val ratio = (value / maxVal).coerceIn(0.08f, 1f)
                    val barHeight = size.height * ratio
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    drawRoundRect(
                        color = if (idx == totals.indexOf(maxVal)) GoldenYellow else ForestGreen,
                        topLeft = Offset(x, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                buckets.forEachIndexed { idx, label ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text("${(totals[idx] / 1000).toInt()}k", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RegionalPerformanceCard(orders: List<OrderEntity>, lang: TomsoLang) {
    val byRegion = orders.groupBy { it.region }
        .mapValues { (_, list) -> list.sumOf { it.totalTzs } }
        .entries.sortedByDescending { it.value }.take(5)
    val maxVal = (byRegion.maxOfOrNull { it.value } ?: 1L).coerceAtLeast(1L)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (lang == TomsoLang.SW) "Mauzo kwa Mikoa" else "Regional Sales Performance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            byRegion.forEach { (region, amount) ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(region, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(formatTzs(amount), style = MaterialTheme.typography.bodySmall, color = ForestGreen, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { (amount.toFloat() / maxVal.toFloat()).coerceIn(0.05f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = FreshGreen,
                        trackColor = ForestGreenContainer
                    )
                }
            }
        }
    }
}
