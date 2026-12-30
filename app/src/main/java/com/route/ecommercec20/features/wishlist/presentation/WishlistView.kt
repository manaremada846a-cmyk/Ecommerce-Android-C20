package com.route.ecommercec20.features.wishlist.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.ProductCard
import com.route.ecommercec20.core.composobles.TabTemplatePlaceholder
import com.route.ecommercec20.features.commerce.domain.enitites.Product

@Composable
fun WishlistView(
    searchQuery: String,
    state: WishlistState,
    onRetry: () -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onProductClick: (String) -> Unit,
    cartQuantities: Map<String, Int>,
    onAddToCart: (String, Double) -> Unit,
    onUpdateCartQuantity: (String, Int) -> Unit,
    onRemoveFromCart: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val screen = modifier.fillMaxSize().testTag("screen_wishlist_tab")
    val visible = state.products.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
    when {
        state.products.isEmpty() && state.isLoading -> Column(
            screen, Arrangement.Center, Alignment.CenterHorizontally,
        ) { CircularProgressIndicator() }

        state.products.isEmpty() && state.error != null -> Column(
            screen, Arrangement.Center, Alignment.CenterHorizontally,
        ) {
            Text(state.error.message)
            Button(onClick = onRetry) { Text(stringResource(R.string.wishlist_retry)) }
        }

        visible.isEmpty() -> TabTemplatePlaceholder(
            icon = Icons.Outlined.FavoriteBorder,
            title = stringResource(R.string.tab_wishlist),
            subtitle = stringResource(R.string.tab_wishlist_placeholder_subtitle),
            searchQuery = searchQuery,
            modifier = screen,
        )

        else -> LazyVerticalGrid(
            columns = GridCells.Adaptive(160.dp),
            modifier = screen,
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(visible, key = { it.id }) { product ->
                val quantity = cartQuantities[product.id] ?: 0
                ProductCard(
                    title = product.name,
                    imageUrl = product.image,
                    price = product.price,
                    priceAfterDiscount = product.priceAfterDiscount,
                    rating = product.rating,
                    isFavorite = true,
                    cartQuantity = quantity,
                    onClick = { onProductClick(product.id) },
                    onFavoriteClick = { onToggleFavorite(product) },
                    onAddToCartClick = { onAddToCart(product.id, product.effectivePrice) },
                    onIncrementCartClick = { onUpdateCartQuantity(product.id, quantity + 1) },
                    onDecrementCartClick = { onUpdateCartQuantity(product.id, quantity - 1) },
                    onRemoveFromCartClick = { onRemoveFromCart(product.id) },
                    testTag = "wishlist_product_${product.id}",
                )
            }
        }
    }
}