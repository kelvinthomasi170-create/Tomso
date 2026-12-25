package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ProductEntity
import com.example.ui.components.CartIconButton
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.ProductCard
import com.example.ui.state.TomsoUiState
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.TomsoWhite

@Composable
fun FavoritesScreen(
    state: TomsoUiState,
    onOpenCart: () -> Unit,
    onBrowseProducts: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onToggleFavorite: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = state.strings
    val favProducts = state.products.filter { state.favorites.contains(it.id) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = ForestGreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.navFavorites,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TomsoWhite
                )
                CartIconButton(count = state.cartCount, onClick = onOpenCart)
            }
        }

        if (favProducts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyStateBox(
                    icon = Icons.Rounded.FavoriteBorder,
                    title = s.noFavorites,
                    subtitle = s.noFavoritesTip,
                    actionLabel = s.navProducts,
                    onAction = onBrowseProducts
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favProducts.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            ProductCard(
                                product = product,
                                lang = state.lang,
                                strings = s,
                                isFavorite = true,
                                onClick = { onProductClick(product) },
                                onToggleFavorite = { onToggleFavorite(product) },
                                onAddToCart = { onAddToCart(product) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
