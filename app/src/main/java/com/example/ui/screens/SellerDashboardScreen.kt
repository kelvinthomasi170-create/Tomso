package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.*

@Composable
fun SellerDashboardScreen(
    state: TomsoUiState,
    onBack: () -> Unit,
    onUploadProduct: (
        nameSw: String, nameEn: String, desc: String, categoryId: String,
        priceTzs: Long, unit: String, stockQty: Int, imageKey: String,
        harvestSeason: String, isSeasonal: Boolean
    ) -> Unit,
    onAdvanceOrder: (OrderEntity) -> Unit,
    onRejectOrder: (String) -> Unit,
    onRequestWithdrawal: (Long, String, String) -> Unit
) {
    val s = state.strings
    val seller = state.activeUser
    var selectedTab by remember { mutableIntStateOf(0) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    val myProducts = state.products.filter { it.sellerId == seller?.id }
    val myOrders = state.orders.filter { it.sellerId == seller?.id }
    val myWithdrawals = state.withdrawals.filter { it.sellerId == seller?.id }
    val totalSales = myOrders.filter { it.status != OrderWorkflow.REJECTED }.sumOf { it.productTotalTzs }
    val totalCommission = myOrders.filter { it.status != OrderWorkflow.REJECTED }.sumOf { it.commissionTzs }
    val netEarnings = (totalSales - totalCommission).coerceAtLeast(0L)

    Scaffold(
        topBar = {
            TomsoSubScreenTopBar(
                title = s.sellerDashboard,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showUploadDialog = true }, modifier = Modifier.testTag("seller_add_product_top")) {
                        Icon(Icons.Rounded.AddBox, contentDescription = s.uploadProduct)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showUploadDialog = true },
                containerColor = ForestGreen,
                contentColor = TomsoWhite,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(s.uploadProduct) },
                modifier = Modifier.testTag("seller_fab_upload")
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Seller Header Summary
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(seller?.businessName?.ifBlank { seller.fullName } ?: "Seller", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("${seller?.region ?: ""} • ★ ${seller?.rating ?: 4.8}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusPill(seller?.verificationStatus ?: "PENDING", seller?.verificationStatus ?: "PENDING")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiCard(s.earnings, formatTzs(netEarnings), Icons.Rounded.AccountBalanceWallet, ForestGreen, ForestGreenContainer, Modifier.weight(1f))
                        KpiCard(s.commissions, formatTzs(totalCommission), Icons.Rounded.Percent, GoldenYellowDark, GoldenYellowContainer, Modifier.weight(1f))
                    }
                }
            }

            PrimaryTabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface, contentColor = ForestGreen) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("${s.incomingOrders} (${myOrders.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("${s.navProducts} (${myProducts.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(s.withdrawals) })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (myOrders.isEmpty()) {
                            item { EmptyStateBox(Icons.Rounded.Inventory, s.noOrders) }
                        } else {
                            items(myOrders, key = { it.id }) { order ->
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(order.orderRef, fontWeight = FontWeight.Bold)
                                            StatusPill(orderStatusLabel(order.status, state.lang), order.status)
                                        }
                                        Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodySmall)
                                        Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                        Text(
                                            "${formatTzs(order.productTotalTzs)} (Fee: ${formatTzs(order.commissionTzs)})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ForestGreen
                                        )
                                        if (order.status != OrderWorkflow.COMPLETED && order.status != OrderWorkflow.REJECTED) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onAdvanceOrder(order) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Text(if (state.lang == TomsoLang.SW) "Endeleza Hatua" else "Advance Step")
                                                }
                                                OutlinedButton(
                                                    onClick = { onRejectOrder(order.id) },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Text(s.reject, color = StatusDanger)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        items(myProducts, key = { it.id }) { p ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TomsoAsyncImage(
                                        resId = productImageRes(p.imageKey),
                                        contentDescription = p.nameSw,
                                        modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(if (state.lang == TomsoLang.SW) p.nameSw else p.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${formatTzs(p.priceTzs)} / ${p.unit} • Stock: ${p.stockQty}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    StatusPill(p.approvalStatus, p.approvalStatus)
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            Button(
                                onClick = { showWithdrawDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Payments, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(s.requestWithdrawal)
                            }
                        }
                        items(myWithdrawals, key = { it.id }) { wd ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(formatTzs(wd.amountTzs), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                                        Text("${wd.payoutMethod} • ${wd.accountNumber}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    StatusPill(wd.status, wd.status)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        UploadProductDialog(
            categories = state.categories,
            lang = state.lang,
            onDismiss = { showUploadDialog = false },
            onSubmit = { nameSw, nameEn, desc, catId, price, unit, stock, imgKey, season, isSeasonal ->
                onUploadProduct(nameSw, nameEn, desc, catId, price, unit, stock, imgKey, season, isSeasonal)
                showUploadDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        var amount by remember { mutableStateOf("100000") }
        var method by remember { mutableStateOf(PaymentMethods.MPESA) }
        var acct by remember { mutableStateOf(seller?.phone ?: "+255 7") }
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("${s.requestWithdrawal} (DEMO)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, label = { Text("TZS") }, singleLine = true)
                    OutlinedTextField(acct, { acct = it }, label = { Text("Account / Phone") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(PaymentMethods.MPESA, PaymentMethods.MIXX, PaymentMethods.BANK).forEach { m ->
                            FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = amount.toLongOrNull() ?: 0L
                        if (v > 0L) onRequestWithdrawal(v, method, acct)
                        showWithdrawDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) { Text(s.submit) }
            },
            dismissButton = { TextButton(onClick = { showWithdrawDialog = false }) { Text(s.cancel) } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UploadProductDialog(
    categories: List<CategoryEntity>,
    lang: TomsoLang,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, Long, String, Int, String, String, Boolean) -> Unit
) {
    var nameSw by remember { mutableStateOf("") }
    var nameEn by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("5000") }
    var unit by remember { mutableStateOf("kg") }
    var stock by remember { mutableStateOf("50") }
    var season by remember { mutableStateOf("") }
    var isSeasonal by remember { mutableStateOf(false) }
    var imageKey by remember { mutableStateOf("produce") }
    var catId by remember { mutableStateOf(categories.firstOrNull()?.id ?: "cat_mboga") }
    var catExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == TomsoLang.SW) "Pakia Bidhaa Mpya" else "Upload New Product") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(nameSw, { nameSw = it }, label = { Text("Jina (Kiswahili)") }, singleLine = true)
                OutlinedTextField(nameEn, { nameEn = it }, label = { Text("Name (English)") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("Maelezo / Description") })
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                    val selCat = categories.find { it.id == catId }
                    OutlinedTextField(
                        value = selCat?.let { if (lang == TomsoLang.SW) it.nameSw else it.nameEn } ?: "",
                        onValueChange = {}, readOnly = true, label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { c ->
                            DropdownMenuItem(text = { Text(if (lang == TomsoLang.SW) c.nameSw else c.nameEn) }, onClick = { catId = c.id; catExpanded = false })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(price, { price = it.filter(Char::isDigit) }, label = { Text("TZS") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(stock, { stock = it.filter(Char::isDigit) }, label = { Text("Stock") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit (kg, gunia, kreti, fungu, tani)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("produce", "grains", "dairy").forEach { key ->
                        FilterChip(selected = imageKey == key, onClick = { imageKey = key }, label = { Text(key) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isSeasonal, onCheckedChange = { isSeasonal = it })
                    Text(if (lang == TomsoLang.SW) "Bidhaa ya Msimu (Pre-order)" else "Seasonal Pre-Order Item")
                }
                if (isSeasonal) {
                    OutlinedTextField(season, { season = it }, label = { Text("Msimu (mf. Mei - Julai)") }, singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameSw.isNotBlank()) {
                        onSubmit(
                            nameSw.trim(), nameEn.trim(), desc.trim(), catId,
                            price.toLongOrNull() ?: 5000L, unit.ifBlank { "kg" },
                            stock.toIntOrNull() ?: 10, imageKey, season, isSeasonal
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("submit_new_product_btn")
            ) { Text(if (lang == TomsoLang.SW) "Pakia" else "Upload") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (lang == TomsoLang.SW) "Funga" else "Cancel") } }
    )
}
