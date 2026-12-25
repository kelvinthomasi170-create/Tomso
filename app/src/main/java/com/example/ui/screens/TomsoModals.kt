package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.theme.*

@Composable
fun OrderTrackingDialog(
    order: OrderEntity,
    lang: TomsoLang,
    onDismiss: () -> Unit
) {
    val activeIdx = OrderWorkflow.steps.indexOf(order.status)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(order.orderRef, fontWeight = FontWeight.Bold)
                Text(
                    "${order.region} • ${order.streetLocation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DemoNoticeBanner(
                    text = if (lang == TomsoLang.SW)
                        "Hakuna GPS bandia ya moja kwa moja. Ufuatiliaji huu unaonyesha hatua za mchakato wa oda."
                    else
                        "No fake live GPS tracking. This timeline shows verified order workflow steps."
                )
                OrderWorkflow.steps.forEachIndexed { idx, step ->
                    val done = idx <= activeIdx && order.status != OrderWorkflow.REJECTED
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (done) FreshGreen else SurfaceSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (done) Icons.Rounded.Check else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) TomsoWhite else TextTertiary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "${idx + 1}. ${orderStatusLabel(step, lang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (idx == activeIdx) FontWeight.Bold else FontWeight.Normal,
                            color = if (done) ForestGreen else TextSecondary
                        )
                    }
                }
                if (order.deliveryAgentName.isNotBlank()) {
                    HorizontalDivider()
                    Text(
                        "${if (lang == TomsoLang.SW) "Dereva" else "Delivery Agent"}: ${order.deliveryAgentName}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("OK", color = ForestGreen) }
        }
    )
}

@Composable
fun NewSubscriptionDialog(
    lang: TomsoLang,
    onDismiss: () -> Unit,
    onSubmit: (planName: String, items: String, freq: String, date: String, price: Long, method: String) -> Unit
) {
    var planName by remember { mutableStateOf(if (lang == TomsoLang.SW) "Kikapu cha Familia" else "Family Food Basket") }
    var items by remember { mutableStateOf("Mchele 5kg, Nyanya 3kg, Vitunguu 2kg, Mayai 1 trei") }
    var freq by remember { mutableStateOf("WEEKLY") }
    var date by remember { mutableStateOf("2027-01-05") }
    var priceText by remember { mutableStateOf("42000") }
    var method by remember { mutableStateOf(PaymentMethods.MPESA) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == TomsoLang.SW) "Mpango Mpya (DEMO)" else "New Subscription (DEMO)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(planName, { planName = it }, label = { Text(if (lang == TomsoLang.SW) "Jina la Mpango" else "Plan Name") }, singleLine = true)
                OutlinedTextField(items, { items = it }, label = { Text(if (lang == TomsoLang.SW) "Bidhaa" else "Products") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = freq == "WEEKLY", onClick = { freq = "WEEKLY" }, label = { Text(if (lang == TomsoLang.SW) "Kila Wiki" else "Weekly") })
                    FilterChip(selected = freq == "MONTHLY", onClick = { freq = "MONTHLY" }, label = { Text(if (lang == TomsoLang.SW) "Kila Mwezi" else "Monthly") })
                }
                OutlinedTextField(date, { date = it }, label = { Text(if (lang == TomsoLang.SW) "Tarehe ya Kuanza" else "Start Date") }, singleLine = true)
                OutlinedTextField(priceText, { priceText = it.filter(Char::isDigit) }, label = { Text("TZS") }, singleLine = true)
                Text(PaymentMethods.all.first(), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethods.MPESA, PaymentMethods.MIXX, PaymentMethods.AIRTEL).forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m, maxLines = 1) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 42000L
                    onSubmit(planName, items, freq, date, price, method)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("save_subscription_btn")
            ) { Text(if (lang == TomsoLang.SW) "Hifadhi" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (lang == TomsoLang.SW) "Funga" else "Cancel") }
        }
    )
}

@Composable
fun NewSeasonalDialog(
    crops: List<ProductEntity>,
    lang: TomsoLang,
    onDismiss: () -> Unit,
    onSubmit: (crop: ProductEntity, qtyLabel: String, multiplier: Int, date: String, payFull: Boolean) -> Unit
) {
    val available = crops.ifEmpty { return }
    var selectedCrop by remember { mutableStateOf(available.first()) }
    var multiplierText by remember { mutableStateOf("5") }
    var date by remember { mutableStateOf("2027-07-15") }
    var payFull by remember { mutableStateOf(false) }

    val mult = multiplierText.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val total = selectedCrop.priceTzs * mult
    val deposit = if (payFull) total else (total * 0.30).toLong()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == TomsoLang.SW) "Oda ya Msimu (DEMO)" else "Seasonal Pre-Order (DEMO)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                available.take(5).forEach { crop ->
                    FilterChip(
                        selected = selectedCrop.id == crop.id,
                        onClick = { selectedCrop = crop },
                        label = { Text("${crop.nameSw} (${formatTzs(crop.priceTzs)}/${crop.unit})") }
                    )
                }
                OutlinedTextField(
                    multiplierText,
                    { multiplierText = it.filter(Char::isDigit) },
                    label = { Text("${if (lang == TomsoLang.SW) "Kiasi" else "Qty"} (${selectedCrop.unit})") },
                    singleLine = true
                )
                OutlinedTextField(date, { date = it }, label = { Text(if (lang == TomsoLang.SW) "Tarehe ya Mavuno" else "Delivery Date") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !payFull, onClick = { payFull = false }, label = { Text("Amana 30%") })
                    FilterChip(selected = payFull, onClick = { payFull = true }, label = { Text(if (lang == TomsoLang.SW) "Malipo Kamili" else "Full Pay") })
                }
                Text(
                    "${if (lang == TomsoLang.SW) "Jumla" else "Total"}: ${formatTzs(total)} • ${if (lang == TomsoLang.SW) "Sasa (TEST)" else "Due Now (TEST)"}: ${formatTzs(deposit)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(selectedCrop, "$mult ${selectedCrop.unit}", mult, date, payFull)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("save_seasonal_btn")
            ) { Text(if (lang == TomsoLang.SW) "Tuma Mkataba" else "Create Contract") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (lang == TomsoLang.SW) "Funga" else "Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterDemoDialog(
    lang: TomsoLang,
    onDismiss: () -> Unit,
    onSubmit: (name: String, phone: String, email: String, role: String, region: String, business: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+255 7") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRoles.CUSTOMER) }
    var region by remember { mutableStateOf("Dar es Salaam") }
    var business by remember { mutableStateOf("") }
    var regionExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == TomsoLang.SW) "Usajili wa Akaunti (DEMO)" else "Account Registration (DEMO)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DemoNoticeBanner(
                    text = if (lang == TomsoLang.SW)
                        "Akaunti hii inahifadhiwa kwenye simu (DEMO). Wakulima/Wauzaji hupitia idhini ya Admin."
                    else
                        "Stored locally in Room DEMO database. Farmers/Suppliers start pending Admin approval."
                )
                OutlinedTextField(name, { name = it }, label = { Text(if (lang == TomsoLang.SW) "Jina Kamili" else "Full Name") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text(if (lang == TomsoLang.SW) "Simu" else "Phone") }, singleLine = true)
                OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(UserRoles.CUSTOMER, UserRoles.FARMER, UserRoles.SUPPLIER).forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(roleDisplayName(r, lang)) }
                        )
                    }
                }
                if (role == UserRoles.FARMER || role == UserRoles.SUPPLIER) {
                    OutlinedTextField(business, { business = it }, label = { Text(if (lang == TomsoLang.SW) "Jina la Shamba / Biashara" else "Farm / Business Name") }, singleLine = true)
                }
                ExposedDropdownMenuBox(expanded = regionExpanded, onExpandedChange = { regionExpanded = !regionExpanded }) {
                    OutlinedTextField(
                        value = region, onValueChange = {}, readOnly = true,
                        label = { Text(if (lang == TomsoLang.SW) "Mkoa" else "Region") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = regionExpanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = regionExpanded, onDismissRequest = { regionExpanded = false }) {
                        TanzaniaRegions.list.forEach { r ->
                            DropdownMenuItem(text = { Text(r) }, onClick = { region = r; regionExpanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSubmit(name.trim(), phone.trim(), email.trim(), role, region, business.trim())
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("confirm_register_btn")
            ) { Text(if (lang == TomsoLang.SW) "Jisajili" else "Register") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (lang == TomsoLang.SW) "Funga" else "Cancel") }
        }
    )
}

@Composable
fun SupportDialog(
    tickets: List<SupportTicketEntity>,
    lang: TomsoLang,
    onDismiss: () -> Unit,
    onCreateTicket: (String, String) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == TomsoLang.SW) "Huduma kwa Wateja" else "Customer Support") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(subject, { subject = it }, label = { Text(if (lang == TomsoLang.SW) "Kichwa" else "Subject") }, singleLine = true)
                OutlinedTextField(message, { message = it }, label = { Text(if (lang == TomsoLang.SW) "Ujumbe" else "Message") })
                Button(
                    onClick = {
                        if (subject.isNotBlank() && message.isNotBlank()) {
                            onCreateTicket(subject.trim(), message.trim())
                            subject = ""
                            message = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (lang == TomsoLang.SW) "Tuma Tiketi" else "Submit Ticket") }
                HorizontalDivider()
                tickets.take(5).forEach { t ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceSubtle,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(Modifier.padding(10.dp).fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(t.subject, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                StatusPill(t.status, t.status)
                            }
                            Text(t.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("OK", color = ForestGreen) } }
    )
}

@Composable
fun NotificationsDialog(
    notifications: List<NotificationEntity>,
    lang: TomsoLang,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == TomsoLang.SW) "Arifa" else "Notifications") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (notifications.isEmpty()) {
                    Text(if (lang == TomsoLang.SW) "Hakuna arifa." else "No notifications.")
                } else {
                    notifications.forEach { n ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (n.isRead) SurfaceSubtle else ForestGreenContainer
                        ) {
                            Column(Modifier.padding(10.dp).fillMaxWidth()) {
                                Text(if (lang == TomsoLang.SW) n.titleSw else n.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(if (lang == TomsoLang.SW) n.bodySw else n.bodyEn, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onMarkAllRead(); onDismiss() }) {
                Text(if (lang == TomsoLang.SW) "Soma Zote" else "Mark Read", color = ForestGreen)
            }
        }
    )
}

@Composable
fun BackendStatusDialog(lang: TomsoLang, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == TomsoLang.SW) "Hali ya Mfumo & API" else "Backend & API Status") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    if (lang == TomsoLang.SW)
                        "• Hifadhi ya Data: Room SQLite ya ndani (Firebase ilikataliwa na mtumiaji). Kiolesura cha TomsoRepository kimeandaliwa ili kuunganisha Supabase au Firestore baadaye.\n\n• Malipo ya Tanzania (M-Pesa, Mixx by Yas, Airtel Money, Tigo Pesa, Benki): Yako kwenye TEST PAYMENT MODE. Zinahitaji API keys na merchant credentials halisi.\n\n• Ufuatiliaji wa GPS: Hakuna GPS bandia. Itawashwa baada ya huduma halisi ya ramani kuunganishwa.\n\n• Akaunti & Miamala: Zote zimewekwa lebo ya DEMO."
                    else
                        "• Database: Local Room SQLite persistence (Firebase setup was declined). TomsoRepository abstracts data access so Supabase or Firestore can be wired later.\n\n• Tanzanian Payments (M-Pesa, Mixx by Yas, Airtel Money, Tigo Pesa, Bank): Operating in TEST PAYMENT MODE. Live payments require provider API credentials.\n\n• GPS Tracking: No fake live GPS is displayed. Real-time tracking requires a live location service.\n\n• Accounts & Transactions: All sample records are clearly labeled DEMO.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("OK", color = ForestGreen) } }
    )
}
