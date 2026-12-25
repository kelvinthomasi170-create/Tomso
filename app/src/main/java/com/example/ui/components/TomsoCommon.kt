package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OrderWorkflow
import com.example.data.UserRoles
import com.example.ui.i18n.TomsoLang
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

fun formatTzs(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    return "TZS ${nf.format(amount)}"
}

fun productImageRes(imageKey: String): Int = when (imageKey) {
    "produce" -> R.drawable.img_produce_fresh
    "grains" -> R.drawable.img_grains_harvest
    "dairy" -> R.drawable.img_dairy_pantry
    "hero" -> R.drawable.img_hero_market
    else -> R.drawable.img_produce_fresh
}

fun categoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "fruits" -> Icons.Rounded.Eco
    "vegetables" -> Icons.Rounded.Grass
    "grains" -> Icons.Rounded.Grain
    "maize" -> Icons.Rounded.Agriculture
    "rice" -> Icons.Rounded.RiceBowl
    "beans" -> Icons.Rounded.Spa
    "potatoes" -> Icons.Rounded.Inventory2
    "onions" -> Icons.Rounded.LocalFlorist
    "tomatoes" -> Icons.Rounded.BreakfastDining
    "livestock" -> Icons.Rounded.Egg
    "processed" -> Icons.Rounded.LocalDrink
    else -> Icons.Rounded.Storefront
}

fun roleDisplayName(role: String, lang: TomsoLang): String = when (role) {
    UserRoles.CUSTOMER -> if (lang == TomsoLang.SW) "Mteja" else "Customer"
    UserRoles.FARMER -> if (lang == TomsoLang.SW) "Mkulima" else "Farmer"
    UserRoles.SUPPLIER -> if (lang == TomsoLang.SW) "Muuzaji / Jumla" else "Supplier"
    UserRoles.DELIVERY_AGENT -> if (lang == TomsoLang.SW) "Dereva / Msafirishaji" else "Delivery Agent"
    UserRoles.ADMIN -> if (lang == TomsoLang.SW) "Msimamizi TOMSO" else "TOMSO Admin"
    else -> role
}

fun orderStatusLabel(status: String, lang: TomsoLang): String = when (status) {
    OrderWorkflow.RECEIVED -> if (lang == TomsoLang.SW) "Imepokelewa" else "Received"
    OrderWorkflow.PAYMENT_VERIFIED -> if (lang == TomsoLang.SW) "Malipo Yamethibitishwa" else "Payment Verified"
    OrderWorkflow.SELLER_CONFIRMED -> if (lang == TomsoLang.SW) "Muuzaji Amekubali" else "Seller Confirmed"
    OrderWorkflow.PREPARED -> if (lang == TomsoLang.SW) "Imeandaliwa" else "Prepared"
    OrderWorkflow.ASSIGNED -> if (lang == TomsoLang.SW) "Amepangiwa Dereva" else "Assigned to Agent"
    OrderWorkflow.IN_TRANSIT -> if (lang == TomsoLang.SW) "Iko Njiani" else "In Transit"
    OrderWorkflow.DELIVERED -> if (lang == TomsoLang.SW) "Imefikishwa" else "Delivered"
    OrderWorkflow.COMPLETED -> if (lang == TomsoLang.SW) "Imekamilika" else "Completed"
    OrderWorkflow.REJECTED -> if (lang == TomsoLang.SW) "Imekataliwa / Rejeshwa" else "Rejected / Refunded"
    else -> status
}

fun statusColors(status: String): Pair<Color, Color> = when (status) {
    OrderWorkflow.COMPLETED, OrderWorkflow.DELIVERED, "VERIFIED", "APPROVED", "ACTIVE", "RESOLVED", "TEST_VERIFIED", "HARVESTING" ->
        StatusSuccess to StatusSuccessBg
    OrderWorkflow.IN_TRANSIT, OrderWorkflow.ASSIGNED, OrderWorkflow.PREPARED, OrderWorkflow.SELLER_CONFIRMED, "DEPOSIT_TEST_PAID" ->
        StatusInfo to StatusInfoBg
    OrderWorkflow.RECEIVED, OrderWorkflow.PAYMENT_VERIFIED, "PENDING", "PAUSED", "TEST_PENDING", "CONTRACT_PENDING", "OPEN" ->
        StatusWarning to StatusWarningBg
    OrderWorkflow.REJECTED, "REJECTED", "SUSPENDED", "CANCELLED", "REFUNDED" ->
        StatusDanger to StatusDangerBg
    else -> ForestGreen to ForestGreenContainer
}

@Composable
fun TomsoAsyncImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun DemoNoticeBanner(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = GoldenYellowContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = OnGoldenYellowContainer,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = OnGoldenYellowContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusPill(label: String, statusKey: String, modifier: Modifier = Modifier) {
    val (fg, bg) = statusColors(statusKey)
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            TextButton(
                onClick = onAction,
                modifier = Modifier.testTag("section_action_${title.lowercase().take(12).replace(' ', '_')}")
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = FreshGreen
                )
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color = ForestGreen,
    containerTint: Color = ForestGreenContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(containerTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyStateBox(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(SurfaceSubtle),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(32.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("empty_state_action")
            ) {
                Text(actionLabel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TomsoSubScreenTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ForestGreen,
            titleContentColor = TomsoWhite,
            navigationIconContentColor = TomsoWhite,
            actionIconContentColor = TomsoWhite
        )
    )
}

@Composable
fun CartIconButton(count: Int, onClick: () -> Unit, tint: Color = TomsoWhite) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag("open_cart_button")
    ) {
        BadgedBox(
            badge = {
                if (count > 0) {
                    Badge(containerColor = GoldenYellow, contentColor = OnGoldenYellowContainer) {
                        Text(count.toString())
                    }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = "Cart",
                tint = tint
            )
        }
    }
}

@Composable
fun LanguageChip(lang: TomsoLang, onToggle: () -> Unit, onDarkBg: Boolean = true) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onToggle)
            .testTag("language_toggle"),
        color = if (onDarkBg) TomsoWhite.copy(alpha = 0.16f) else SurfaceSubtle,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Rounded.Language,
                contentDescription = "Language",
                tint = if (onDarkBg) GoldenYellow else ForestGreen,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (lang == TomsoLang.SW) "SW" else "EN",
                style = MaterialTheme.typography.labelLarge,
                color = if (onDarkBg) TomsoWhite else ForestGreen
            )
        }
    }
}
