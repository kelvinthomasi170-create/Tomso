package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ProductEntity
import com.example.ui.components.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.state.CatalogMode
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.*

@Composable
fun CatalogScreen(
    state: TomsoUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onModeSelect: (CatalogMode) -> Unit,
    onOpenCart: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onToggleFavorite: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = state.strings
    val items = state.filteredProducts

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(color = ForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.navProducts,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TomsoWhite
                    )
                    CartIconButton(count = state.cartCount, onClick = onOpenCart)
                }
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(s.searchHint, color = TextTertiary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = TomsoWhite,
                        unfocusedContainerColor = TomsoWhite,
                        focusedBorderColor = GoldenYellow,
                        unfocusedBorderColor = TomsoWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input")
                )
            }
        }

        // Mode filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val modes = listOf(
                CatalogMode.ALL to s.all,
                CatalogMode.INSTANT to s.instantTitle,
                CatalogMode.SEASONAL to s.seasonalTitle,
                CatalogMode.OFFERS to s.specialOffers
            )
            items(modes) { (mode, label) ->
                FilterChip(
                    selected = state.catalogMode == mode,
                    onClick = { onModeSelect(mode) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ForestGreen,
                        selectedLabelColor = TomsoWhite
                    ),
                    modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}")
                )
            }
        }

        // Category chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedCategoryId == null,
                    onClick = { onCategorySelect(null) },
                    label = { Text(s.all) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FreshGreenContainer,
                        selectedLabelColor = OnFreshGreenContainer
                    ),
                    modifier = Modifier.testTag("cat_chip_all")
                )
            }
            items(state.categories, key = { it.id }) { cat ->
                val label = if (state.lang == TomsoLang.SW) cat.nameSw else cat.nameEn
                FilterChip(
                    selected = state.selectedCategoryId == cat.id,
                    onClick = { onCategorySelect(cat.id) },
                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FreshGreenContainer,
                        selectedLabelColor = OnFreshGreenContainer
                    ),
                    modifier = Modifier.testTag("cat_chip_${cat.id}")
                )
            }
        }

        Text(
            text = "${items.size} ${if (state.lang == TomsoLang.SW) "bidhaa zimepatikana" else "products found"}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        if (items.isEmpty()) {
            EmptyStateBox(
                icon = Icons.Rounded.SearchOff,
                title = s.noResults,
                actionLabel = s.all,
                onAction = {
                    onSearchChange("")
                    onCategorySelect(null)
                    onModeSelect(CatalogMode.ALL)
                }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val cols = if (maxWidth >= 600.dp) 3 else 2
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items.chunked(cols)) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { product ->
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
                            repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
