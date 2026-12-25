package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.state.CatalogMode
import com.example.ui.state.OrdersFilter
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.*

@Composable
fun CustomerHomeScreen(
    state: TomsoUiState,
    onSearchChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenCatalogMode: (CatalogMode) -> Unit,
    onOpenOrdersFilter: (OrdersFilter) -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onToggleFavorite: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = state.strings
    val approved = state.approvedProducts
    val featured = approved.filter { it.isFeatured }
    val offers = approved.filter { it.isSpecialOffer }
    val popular = approved.filter { it.isPopular }
    val recommended = approved.filter { it.isRecommended }
    val recentlyViewed = state.recentlyViewedIds.mapNotNull { id -> approved.find { it.id == id } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Branded Forest Green Header with search bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ForestGreenDark, ForestGreen)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "TOMSO",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TomsoWhite
                                )
                                Surface(
                                    color = GoldenYellow,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "TZ",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnGoldenYellowContainer,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = s.slogan,
                                style = MaterialTheme.typography.bodySmall,
                                color = TomsoWhite.copy(alpha = 0.85f)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LanguageChip(lang = state.lang, onToggle = onToggleLanguage, onDarkBg = true)
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (state.unreadNotificationsCount > 0) {
                                            Badge(containerColor = GoldenYellow, contentColor = OnGoldenYellowContainer) {
                                                Text(state.unreadNotificationsCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Outlined.Notifications,
                                        contentDescription = s.notifications,
                                        tint = TomsoWhite
                                    )
                                }
                            }
                            CartIconButton(count = state.cartCount, onClick = onOpenCart)
                        }
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = s.searchHint,
                                color = TextTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen)
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextSecondary)
                                }
                            } else {
                                IconButton(
                                    onClick = onSearchSubmit,
                                    modifier = Modifier.testTag("home_search_go")
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = "Filter", tint = ForestGreen)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = TomsoWhite,
                            unfocusedContainerColor = TomsoWhite,
                            focusedBorderColor = GoldenYellow,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )
                }
            }
        }

        // Demo notice banner
        item {
            DemoNoticeBanner(
                text = s.demoBanner,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.large)
                    .clickable { onOpenCatalogMode(CatalogMode.OFFERS) }
                    .testTag("hero_banner")
            ) {
                TomsoAsyncImage(
                    resId = R.drawable.img_hero_market,
                    contentDescription = "TOMSO Marketplace Banner",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ForestGreenDark.copy(alpha = 0.88f),
                                    ForestGreen.copy(alpha = 0.50f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                        .fillMaxWidth(0.72f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = GoldenYellow,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (state.lang == TomsoLang.SW) "OFA YA SOKONI" else "MARKET SPECIAL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnGoldenYellowContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = if (state.lang == TomsoLang.SW)
                            "Chakula Bora Kutoka Shambani"
                        else
                            "Fresh Harvest Direct From Farms",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TomsoWhite,
                        maxLines = 2
                    )
                    Text(
                        text = if (state.lang == TomsoLang.SW)
                            "Mikoa yote ya Tanzania • Bei ya TZS"
                        else
                            "All Tanzanian regions • Priced in TZS",
                        style = MaterialTheme.typography.bodySmall,
                        color = TomsoWhite.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = { onOpenCatalogMode(CatalogMode.ALL) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldenYellow,
                            contentColor = OnGoldenYellowContainer
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("hero_shop_now_button")
                    ) {
                        Text(
                            text = if (state.lang == TomsoLang.SW) "Anza Kununua" else "Shop Now",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Welcome & 3 Distinct Purchasing Systems
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${s.welcomeBack}, ${state.activeUser?.fullName?.substringBefore(" ") ?: ""}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (state.lang == TomsoLang.SW) "Chagua Aina ya Ununuzi" else "Choose How You Buy",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PurchaseModeCard(
                        title = s.instantTitle,
                        subtitle = s.instantSub,
                        icon = Icons.Rounded.Bolt,
                        bg = FreshGreen,
                        fg = TomsoWhite,
                        onClick = { onOpenCatalogMode(CatalogMode.INSTANT) },
                        tag = "mode_instant_card",
                        modifier = Modifier.weight(1f)
                    )
                    PurchaseModeCard(
                        title = s.subscriptionTitle,
                        subtitle = s.subscriptionSub,
                        icon = Icons.Rounded.Autorenew,
                        bg = GoldenYellow,
                        fg = OnGoldenYellowContainer,
                        onClick = { onOpenOrdersFilter(OrdersFilter.SUBSCRIPTIONS) },
                        tag = "mode_subscription_card",
                        modifier = Modifier.weight(1f)
                    )
                    PurchaseModeCard(
                        title = s.seasonalTitle,
                        subtitle = s.seasonalSub,
                        icon = Icons.Rounded.Agriculture,
                        bg = ForestGreen,
                        fg = TomsoWhite,
                        onClick = { onOpenOrdersFilter(OrdersFilter.SEASONAL) },
                        tag = "mode_seasonal_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 12 Categories Horizontal Strip
        item {
            SectionHeader(
                title = s.categories,
                actionLabel = s.viewAll,
                onAction = { onOpenCatalogMode(CatalogMode.ALL) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.categories, key = { it.id }) { cat ->
                    CategoryChipCard(
                        category = cat,
                        lang = state.lang,
                        onClick = { onSelectCategory(cat.id) }
                    )
                }
            }
        }

        // Featured Products
        item {
            Spacer(Modifier.height(8.dp))
            SectionHeader(
                title = s.featured,
                actionLabel = s.viewAll,
                onAction = { onOpenCatalogMode(CatalogMode.ALL) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featured, key = { "feat_${it.id}" }) { product ->
                    ProductCard(
                        product = product,
                        lang = state.lang,
                        strings = s,
                        isFavorite = state.favorites.contains(product.id),
                        onClick = { onProductClick(product) },
                        onToggleFavorite = { onToggleFavorite(product) },
                        onAddToCart = { onAddToCart(product) },
                        modifier = Modifier.width(188.dp)
                    )
                }
            }
        }

        // Special Offers
        if (offers.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader(
                    title = s.specialOffers,
                    actionLabel = s.viewAll,
                    onAction = { onOpenCatalogMode(CatalogMode.OFFERS) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(offers, key = { "offer_${it.id}" }) { product ->
                        ProductCard(
                            product = product,
                            lang = state.lang,
                            strings = s,
                            isFavorite = state.favorites.contains(product.id),
                            onClick = { onProductClick(product) },
                            onToggleFavorite = { onToggleFavorite(product) },
                            onAddToCart = { onAddToCart(product) },
                            modifier = Modifier.width(188.dp)
                        )
                    }
                }
            }
        }

        // Popular Products 2-column grid
        item {
            Spacer(Modifier.height(8.dp))
            SectionHeader(
                title = s.popular,
                actionLabel = s.viewAll,
                onAction = { onOpenCatalogMode(CatalogMode.ALL) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(6.dp))
        }
        items(popular.chunked(2)) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { product ->
                    ProductCard(
                        product = product,
                        lang = state.lang,
                        strings = s,
                        isFavorite = state.favorites.contains(product.id),
                        onClick = { onProductClick(product) },
                        onToggleFavorite = { onToggleFavorite(product) },
                        onAddToCart = { onAddToCart(product) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Recommended
        if (recommended.isNotEmpty()) {
            item {
                Spacer(Modifier.height(10.dp))
                SectionHeader(
                    title = s.recommended,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recommended, key = { "rec_${it.id}" }) { product ->
                        ProductCard(
                            product = product,
                            lang = state.lang,
                            strings = s,
                            isFavorite = state.favorites.contains(product.id),
                            onClick = { onProductClick(product) },
                            onToggleFavorite = { onToggleFavorite(product) },
                            onAddToCart = { onAddToCart(product) },
                            modifier = Modifier.width(188.dp)
                        )
                    }
                }
            }
        }

        // Recently Viewed
        if (recentlyViewed.isNotEmpty()) {
            item {
                Spacer(Modifier.height(10.dp))
                SectionHeader(
                    title = s.recentlyViewed,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentlyViewed, key = { "rv_${it.id}" }) { product ->
                        ProductCard(
                            product = product,
                            lang = state.lang,
                            strings = s,
                            isFavorite = state.favorites.contains(product.id),
                            onClick = { onProductClick(product) },
                            onToggleFavorite = { onToggleFavorite(product) },
                            onAddToCart = { onAddToCart(product) },
                            modifier = Modifier.width(180.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PurchaseModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(tag),
        color = bg,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(fg.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.86f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CategoryChipCard(
    category: CategoryEntity,
    lang: TomsoLang,
    onClick: () -> Unit
) {
    val label = if (lang == TomsoLang.SW) category.nameSw else category.nameEn
    Surface(
        modifier = Modifier
            .width(86.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("cat_${category.id}"),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ForestGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(category.iconKey),
                    contentDescription = label,
                    tint = ForestGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
