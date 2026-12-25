package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(
    state: TomsoUiState,
    onBack: () -> Unit,
    onBrowseProducts: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onPlaceOrder: (
        customerName: String,
        phone: String,
        region: String,
        district: String,
        ward: String,
        street: String,
        instructions: String,
        deliveryOption: String,
        paymentMethod: String
    ) -> Unit
) {
    val s = state.strings
    val user = state.activeUser
    var name by remember(user?.id) { mutableStateOf(user?.fullName?.replace(" (DEMO)", "") ?: "") }
    var phone by remember(user?.id) { mutableStateOf(user?.phone ?: "+255 7") }
    var region by remember(user?.id) { mutableStateOf(user?.region ?: "Dar es Salaam") }
    var regionExpanded by remember { mutableStateOf(false) }
    var district by remember { mutableStateOf("Kinondoni") }
    var ward by remember { mutableStateOf("Msasani") }
    var street by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var deliveryOption by remember { mutableStateOf(DeliveryOptions.HOME) }
    var paymentMethod by remember { mutableStateOf(PaymentMethods.MPESA) }

    val deliveryFee = DeliveryOptions.feeTzs(deliveryOption)
    val productTotal = state.cartSubtotalTzs
    val grandTotal = productTotal + deliveryFee

    Scaffold(
        topBar = { TomsoSubScreenTopBar(title = s.cart, onBack = onBack) }
    ) { padding ->
        if (state.cartLines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateBox(
                    icon = Icons.Rounded.ShoppingCart,
                    title = s.emptyCart,
                    subtitle = if (state.lang == TomsoLang.SW)
                        "Chagua chakula freshi kutoka sokoni na ongeza kikapuni."
                    else
                        "Pick fresh food from the marketplace to start your order.",
                    actionLabel = s.navProducts,
                    onAction = onBrowseProducts
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cart items
                items(state.cartLines, key = { it.first.id }) { (product, qty) ->
                    val pName = if (state.lang == TomsoLang.SW) product.nameSw else product.nameEn
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TomsoAsyncImage(
                                resId = productImageRes(product.imageKey),
                                contentDescription = pName,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pName, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                Text(
                                    "${formatTzs(product.priceTzs)} / ${product.unit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onUpdateQty(product.id, qty - 1) },
                                    modifier = Modifier.testTag("cart_minus_${product.id}")
                                ) {
                                    Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Decrease", tint = ForestGreen)
                                }
                                Text("$qty", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                IconButton(
                                    onClick = { onUpdateQty(product.id, qty + 1) },
                                    modifier = Modifier.testTag("cart_plus_${product.id}")
                                ) {
                                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Increase", tint = ForestGreen)
                                }
                            }
                        }
                    }
                }

                // Checkout Details
                item {
                    Text(
                        text = s.checkout,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = name, onValueChange = { name = it },
                                label = { Text(s.customerName) }, singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("checkout_name")
                            )
                            OutlinedTextField(
                                value = phone, onValueChange = { phone = it },
                                label = { Text(s.phoneNumber) }, singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("checkout_phone")
                            )
                            ExposedDropdownMenuBox(
                                expanded = regionExpanded,
                                onExpandedChange = { regionExpanded = !regionExpanded }
                            ) {
                                OutlinedTextField(
                                    value = region,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(s.region) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = regionExpanded) },
                                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = regionExpanded,
                                    onDismissRequest = { regionExpanded = false }
                                ) {
                                    TanzaniaRegions.list.forEach { r ->
                                        DropdownMenuItem(
                                            text = { Text(r) },
                                            onClick = { region = r; regionExpanded = false }
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = district, onValueChange = { district = it },
                                    label = { Text(s.district) }, singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = ward, onValueChange = { ward = it },
                                    label = { Text(s.ward) }, singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = street, onValueChange = { street = it },
                                label = { Text(s.streetLocation) }, singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("checkout_street")
                            )
                            OutlinedTextField(
                                value = instructions, onValueChange = { instructions = it },
                                label = { Text(s.deliveryInstructions) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Delivery options
                item {
                    Text(s.deliveryOption, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DeliveryOptions.all.forEach { opt ->
                            val label = when (opt) {
                                DeliveryOptions.HOME -> if (state.lang == TomsoLang.SW) "Kufikishiwa Nyumbani" else "Home delivery"
                                DeliveryOptions.OFFICE -> if (state.lang == TomsoLang.SW) "Kufikishiwa Ofisini" else "Office delivery"
                                DeliveryOptions.PICKUP -> if (state.lang == TomsoLang.SW) "Kituo cha Kuchukulia" else "Pickup station"
                                DeliveryOptions.WHOLESALE -> if (state.lang == TomsoLang.SW) "Usafiri wa Jumla" else "Wholesale delivery"
                                else -> if (state.lang == TomsoLang.SW) "Usafiri wa Mavuno" else "Harvest delivery"
                            }
                            val selected = deliveryOption == opt
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { deliveryOption = opt }
                                    .testTag("delivery_opt_$opt"),
                                shape = MaterialTheme.shapes.small,
                                color = if (selected) ForestGreenContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) ForestGreen else MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = selected, onClick = { deliveryOption = opt })
                                        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                    }
                                    Text(
                                        if (DeliveryOptions.feeTzs(opt) == 0L) "Bure" else formatTzs(DeliveryOptions.feeTzs(opt)),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ForestGreen
                                    )
                                }
                            }
                        }
                    }
                }

                // Payment methods (TEST MODE)
                item {
                    Text(s.paymentMethod, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    DemoNoticeBanner(text = s.testPaymentNotice)
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMethods.all.forEach { method ->
                            val selected = paymentMethod == method
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { paymentMethod = method }
                                    .testTag("pay_method_${method.replace(' ', '_').lowercase()}"),
                                shape = MaterialTheme.shapes.small,
                                color = if (selected) GoldenYellowContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) GoldenYellowDark else MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = selected, onClick = { paymentMethod = method })
                                        Text(method, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                    StatusPill(label = "TEST", statusKey = "PENDING")
                                }
                            }
                        }
                    }
                }

                // Summary & Place Order
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(s.productTotal, style = MaterialTheme.typography.bodyMedium)
                                Text(formatTzs(productTotal), style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(s.deliveryFee, style = MaterialTheme.typography.bodyMedium)
                                Text(formatTzs(deliveryFee), style = MaterialTheme.typography.bodyMedium)
                            }
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(s.totalPayable, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(formatTzs(grandTotal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)
                            }
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    onPlaceOrder(
                                        name,
                                        phone,
                                        region,
                                        district,
                                        ward,
                                        street.ifBlank { "$ward, $district" },
                                        instructions,
                                        deliveryOption,
                                        paymentMethod
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("place_order_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(s.placeOrder, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
