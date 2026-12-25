package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ProductEntity
import com.example.data.ReviewEntity
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.i18n.TomsoStrings
import com.example.ui.theme.*

@Composable
fun ProductDetailScreen(
    product: ProductEntity,
    reviews: List<ReviewEntity>,
    lang: TomsoLang,
    strings: TomsoStrings,
    isFavorite: Boolean,
    cartCount: Int,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (Int) -> Unit,
    onBuyNow: (Int) -> Unit,
    onAddReview: (Int, String) -> Unit
) {
    var qty by remember(product.id) { mutableIntStateOf(1) }
    var reviewText by remember { mutableStateOf("") }
    var reviewRating by remember { mutableIntStateOf(5) }
    val name = if (lang == TomsoLang.SW) product.nameSw else product.nameEn
    val desc = if (lang == TomsoLang.SW) product.descriptionSw else product.descriptionEn

    Scaffold(
        topBar = {
            TomsoSubScreenTopBar(
                title = name,
                onBack = onBack,
                actions = {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("detail_fav_button")) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) GoldenYellow else TomsoWhite
                        )
                    }
                    CartIconButton(count = cartCount, onClick = onOpenCart)
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                tonalElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onAddToCart(qty) },
                        enabled = product.stockQty > 0,
                        border = BorderStroke(1.5.dp, ForestGreen),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("detail_add_cart_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addToCart, color = ForestGreen)
                    }
                    Button(
                        onClick = { onBuyNow(qty) },
                        enabled = product.stockQty > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("detail_buy_now_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.buyNow, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                TomsoAsyncImage(
                    resId = productImageRes(product.imageKey),
                    contentDescription = name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = if (product.stockQty > 0) "${strings.inStock}: ${product.stockQty} ${product.unit}" else strings.outOfStock,
                            statusKey = if (product.stockQty > 0) "APPROVED" else "REJECTED"
                        )
                        if (product.isSeasonal) {
                            StatusPill(
                                label = "${strings.harvestSeason}: ${product.harvestSeason.ifBlank { "2027" }}",
                                statusKey = "IN_TRANSIT"
                            )
                        }
                    }

                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatTzs(product.priceTzs),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        Text(
                            text = "/ ${product.unit}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Quantity selector
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.quantity, style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (qty > 1) qty-- },
                                    modifier = Modifier.testTag("qty_minus")
                                ) {
                                    Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Decrease", tint = ForestGreen)
                                }
                                Text(
                                    text = "$qty",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                )
                                IconButton(
                                    onClick = { if (qty < product.stockQty.coerceAtLeast(1)) qty++ },
                                    modifier = Modifier.testTag("qty_plus")
                                ) {
                                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Increase", tint = ForestGreen)
                                }
                            }
                        }
                    }

                    // Seller Card
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ForestGreenContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ForestGreen)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.sellerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${strings.region}: ${product.sellerRegion} • ${strings.deliveryEstimate}: ${product.deliveryEstimate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = GoldenYellow, modifier = Modifier.size(16.dp))
                                Text("${product.rating}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    // Description
                    Text(strings.description, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(desc, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    HorizontalDivider()

                    // Reviews
                    Text("${strings.reviews} (${reviews.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    // Add review form
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = SurfaceSubtle
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                (1..5).forEach { star ->
                                    IconButton(
                                        onClick = { reviewRating = star },
                                        modifier = Modifier.testTag("star_$star")
                                    ) {
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = "$star",
                                            tint = if (star <= reviewRating) GoldenYellow else OutlineSubtle
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = reviewText,
                                onValueChange = { reviewText = it },
                                placeholder = {
                                    Text(if (lang == TomsoLang.SW) "Andika maoni yako..." else "Write your review...")
                                },
                                modifier = Modifier.fillMaxWidth().testTag("review_input"),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = TomsoWhite,
                                    unfocusedContainerColor = TomsoWhite
                                )
                            )
                            Button(
                                onClick = {
                                    if (reviewText.isNotBlank()) {
                                        onAddReview(reviewRating, reviewText.trim())
                                        reviewText = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                                modifier = Modifier.testTag("submit_review_btn")
                            ) {
                                Text(strings.submit)
                            }
                        }
                    }
                }
            }

            items(reviews, key = { it.id }) { rev ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rev.authorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("★ ${rev.rating}.0", style = MaterialTheme.typography.labelMedium, color = GoldenYellowDark)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
