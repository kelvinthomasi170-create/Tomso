package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserRoles
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.*

@Composable
fun AccountScreen(
    state: TomsoUiState,
    onToggleLanguage: () -> Unit,
    onSwitchUser: (String) -> Unit,
    onOpenRoleDashboard: (String) -> Unit,
    onOpenRegister: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenBackendInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = state.strings
    val user = state.activeUser
    val roleChoices = listOf(
        Triple(UserRoles.CUSTOMER, "cust_1", Icons.Rounded.Person),
        Triple(UserRoles.FARMER, "sell_1", Icons.Rounded.Agriculture),
        Triple(UserRoles.SUPPLIER, "sell_4", Icons.Rounded.Storefront),
        Triple(UserRoles.DELIVERY_AGENT, "del_1", Icons.Rounded.LocalShipping),
        Triple(UserRoles.ADMIN, "admin_1", Icons.Rounded.AdminPanelSettings)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Profile Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ForestGreen)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(GoldenYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user?.fullName?.take(1)?.uppercase() ?: "T",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnGoldenYellowContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = user?.fullName ?: "TOMSO User",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TomsoWhite
                        )
                        Text(
                            text = "${user?.phone ?: ""} • ${user?.region ?: "Tanzania"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TomsoWhite.copy(alpha = 0.85f)
                        )
                        if (user != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(label = roleDisplayName(user.role, state.lang), statusKey = "APPROVED")
                                StatusPill(label = user.verificationStatus, statusKey = user.verificationStatus)
                            }
                        }
                    }
                }
            }
        }

        // Open Active Role Dashboard Button
        if (user != null && user.role != UserRoles.CUSTOMER) {
            item {
                Button(
                    onClick = { onOpenRoleDashboard(user.role) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldenYellow,
                        contentColor = OnGoldenYellowContainer
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .heightIn(min = 52.dp)
                        .testTag("open_active_dashboard_btn")
                ) {
                    Icon(Icons.Rounded.Dashboard, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    val dashLabel = when (user.role) {
                        UserRoles.FARMER, UserRoles.SUPPLIER -> s.sellerDashboard
                        UserRoles.DELIVERY_AGENT -> s.deliveryDashboard
                        else -> s.adminDashboard
                    }
                    Text(dashLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Switch Demo Role Section
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(s.switchRoleDemo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                DemoNoticeBanner(
                    text = if (state.lang == TomsoLang.SW)
                        "Chagua akaunti ya DEMO ili kujaribu dashibodi ya Mteja, Mkulima, Muuzaji, Dereva au Admin."
                    else
                        "Pick a DEMO role below to test Customer, Farmer, Supplier, Delivery Agent, or Admin dashboards."
                )
            }
        }

        items(roleChoices) { (role, defaultId, icon) ->
            val selected = user?.role == role
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable {
                        onSwitchUser(defaultId)
                        if (role != UserRoles.CUSTOMER) onOpenRoleDashboard(role)
                    }
                    .testTag("switch_role_${role.lowercase()}"),
                color = if (selected) ForestGreenContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) ForestGreen else MaterialTheme.colorScheme.outlineVariant),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = if (selected) ForestGreen else TextSecondary)
                    Text(
                        text = roleDisplayName(role, state.lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) StatusPill(label = "ACTIVE", statusKey = "APPROVED")
                    else Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextTertiary)
                }
            }
        }

        // Settings & Services
        item {
            Spacer(Modifier.height(14.dp))
            Text(
                text = s.settings,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccountMenuRow(
                    icon = Icons.Rounded.PersonAdd,
                    title = s.registerDemo,
                    subtitle = if (state.lang == TomsoLang.SW) "Sajili akaunti ya mteja au muuzaji" else "Register a customer or seller account",
                    onClick = onOpenRegister,
                    tag = "menu_register_demo"
                )
                AccountMenuRow(
                    icon = Icons.Rounded.Language,
                    title = "${s.language}: ${state.lang.label}",
                    subtitle = if (state.lang == TomsoLang.SW) "Bonyeza kubadili kwenda English" else "Tap to switch to Kiswahili",
                    onClick = onToggleLanguage,
                    tag = "menu_language"
                )
                AccountMenuRow(
                    icon = Icons.Rounded.Notifications,
                    title = "${s.notifications} (${state.unreadNotificationsCount})",
                    subtitle = if (state.lang == TomsoLang.SW) "Taarifa za oda na ofa" else "Order updates and offers",
                    onClick = onOpenNotifications,
                    tag = "menu_notifications"
                )
                AccountMenuRow(
                    icon = Icons.Rounded.SupportAgent,
                    title = "${s.support} (${state.tickets.size})",
                    subtitle = if (state.lang == TomsoLang.SW) "Fungua tiketi au angalia majibu" else "Open a ticket or check replies",
                    onClick = onOpenSupport,
                    tag = "menu_support"
                )
                AccountMenuRow(
                    icon = Icons.Rounded.CloudOff,
                    title = s.backendStatus,
                    subtitle = "Room SQLite • Supabase / Payments / GPS info",
                    onClick = onOpenBackendInfo,
                    tag = "menu_backend_info",
                    accentColor = StatusWarning
                )
            }
        }
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String,
    accentColor: Color = ForestGreen
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(tag),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextTertiary)
        }
    }
}
