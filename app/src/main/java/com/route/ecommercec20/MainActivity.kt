package com.route.ecommercec20

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.route.ecommercec20.core.routes.HomeRoute
import com.route.ecommercec20.core.routes.LoginRoute
import com.route.ecommercec20.core.routes.ProductDetailsRoute
import com.route.ecommercec20.core.routes.ProductListRoute
import com.route.ecommercec20.core.routes.RegisterRoute
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.features.auth.presentation.login.LoginView
import com.route.ecommercec20.features.auth.presentation.register.RegisterView
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.commerce.presentation.categories.CategoriesView
import com.route.ecommercec20.features.commerce.presentation.home.HomeView
import com.route.ecommercec20.features.commerce.presentation.main.MainShellView
import com.route.ecommercec20.features.commerce.presentation.product_details.ProductDetailsView
import com.route.ecommercec20.features.commerce.presentation.product_list.ProductListView
import com.route.ecommercec20.features.order.presentation.cart.CartActions
import com.route.ecommercec20.features.order.presentation.cart.CartUIEvents
import com.route.ecommercec20.features.order.presentation.cart.CartViewModel
import com.route.ecommercec20.features.profile.presentation.ProfileView
import com.route.ecommercec20.features.wishlist.presentation.WishlistActions
import com.route.ecommercec20.features.wishlist.presentation.WishlistEvents
import com.route.ecommercec20.features.wishlist.presentation.WishlistView
import com.route.ecommercec20.features.wishlist.presentation.WishlistViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var cartViewModel: CartViewModel

    @Inject
    lateinit var wishlistViewModel: WishlistViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation(cartViewModel, wishlistViewModel)
        }
    }
}

@Composable
fun AppNavigation(cartViewModel: CartViewModel, wishlistViewModel: WishlistViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val cartState by cartViewModel.stateFlow.collectAsStateWithLifecycle()
    val cartQuantities = remember(cartState.cart) {
        cartState.cart.mapValues { it.value.count }
    }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isAuthScreen = currentDestination?.hasRoute<LoginRoute>() == true ||
        currentDestination?.hasRoute<RegisterRoute>() == true

    val onAddToCart: (String, Double) -> Unit = remember(cartViewModel) {
        { productId, unitPrice ->
            cartViewModel.doAction(CartActions.AddToCartAction(id = productId, unitPrice = unitPrice))
        }
    }
    val onUpdateCartQuantity: (String, Int) -> Unit = remember(cartViewModel) {
        { productId, count ->
            cartViewModel.doAction(CartActions.UpdateCartAction(id = productId, count = count))
        }
    }
    val onRemoveFromCart: (String) -> Unit = remember(cartViewModel) {
        { productId ->
            cartViewModel.doAction(CartActions.RemoveFromCartAction(id = productId))
        }
    }

    LaunchedEffect(cartViewModel, isAuthScreen) {
        cartViewModel.uiEvents.collect { event ->
            when (event) {
                is CartUIEvents.ShowErrorMessage -> {
                    if (!isAuthScreen) {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(message = event.error.message)
                    }
                }

                CartUIEvents.SessionExpiredEvent -> {
                    // Handled silently on auth screens; future work can route to LoginRoute.
                }
            }
        }
    }

    val wishlistState by wishlistViewModel.stateFlow.collectAsStateWithLifecycle()
    val favoriteIds = wishlistState.ids
    val onToggleFavorite: (Product) -> Unit = {
        wishlistViewModel.doAction(WishlistActions.Toggle(it))
    }

    LaunchedEffect(wishlistViewModel, isAuthScreen) {
        wishlistViewModel.uiEvents.collect { event ->
            if (isAuthScreen) return@collect
            when (event) {
                is WishlistEvents.ShowError ->
                    snackbarHostState.showSnackbar(event.error.message)
                WishlistEvents.SessionExpired -> navController.navigate(LoginRoute) {
                    popUpTo<HomeRoute> { inclusive = true }
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = LoginRoute,
            ) {
                composable<LoginRoute> {
                    LoginView(
                        onRegisterNav = { navController.navigate(RegisterRoute) },
                        onHomeNav = {
                            cartViewModel.doAction(CartActions.GetCartAction)
                            wishlistViewModel.doAction(WishlistActions.NewSession)
                            navController.navigate(HomeRoute) {
                                popUpTo<LoginRoute> { inclusive = true }
                            }
                        },
                    )
                }
                composable<RegisterRoute> {
                    RegisterView(
                        onLoginNav = { navController.popBackStack() },
                    )
                }
                composable<HomeRoute> {
                    MainShellView(
                        cartItemCount = cartState.totalItemCount,
                        homeContent = { searchQuery, onViewAllCategories ->
                            HomeView(
                                favoriteIds = favoriteIds,
                                onToggleFavorite = onToggleFavorite,
                                searchQuery = searchQuery,
                                onViewAllCategories = onViewAllCategories,
                                onCategoryClick = { category ->
                                    navController.navigate(
                                        ProductListRoute(
                                            categoryId = category.id,
                                            title = category.name,
                                        ),
                                    )
                                },
                                onProductClick = { productId ->
                                    navController.navigate(ProductDetailsRoute(productId))
                                },
                                cartQuantities = cartQuantities,
                                onAddToCart = onAddToCart,
                                onUpdateCartQuantity = onUpdateCartQuantity,
                                onRemoveFromCart = onRemoveFromCart,
                            )
                        },
                        categoriesContent = { searchQuery ->
                            CategoriesView(
                                searchQuery = searchQuery,
                                onCategoryShopNow = { category ->
                                    navController.navigate(
                                        ProductListRoute(
                                            categoryId = category.id,
                                            title = category.name,
                                        ),
                                    )
                                },
                                onSubCategoryClick = { subCategory ->
                                    navController.navigate(
                                        ProductListRoute(
                                            categoryId = subCategory.categoryId,
                                            subCategoryId = subCategory.id,
                                            title = subCategory.name,
                                        ),
                                    )
                                },
                            )
                        },
                        wishlistContent = { searchQuery ->
                            // Refresh whenever the tab is opened
                            LaunchedEffect(Unit) {
                                wishlistViewModel.doAction(WishlistActions.Load)
                            }
                            WishlistView(
                                searchQuery = searchQuery,
                                state = wishlistState,
                                onRetry = { wishlistViewModel.doAction(WishlistActions.Load) },
                                onToggleFavorite = onToggleFavorite,
                                onProductClick = { navController.navigate(ProductDetailsRoute(it)) },
                                cartQuantities = cartQuantities,
                                onAddToCart = onAddToCart,
                                onUpdateCartQuantity = onUpdateCartQuantity,
                                onRemoveFromCart = onRemoveFromCart,
                            )
                        },
                        profileContent = { ProfileView() },
                    )
                }
                composable<ProductListRoute> {
                    ProductListView(
                        favoriteIds = favoriteIds,
                        onToggleFavorite = onToggleFavorite,
                        onBackClick = { navController.popBackStack() },
                        onProductClick = { productId ->
                            navController.navigate(ProductDetailsRoute(productId))
                        },
                        cartItemCount = cartState.totalItemCount,
                        cartQuantities = cartQuantities,
                        onAddToCart = onAddToCart,
                        onUpdateCartQuantity = onUpdateCartQuantity,
                        onRemoveFromCart = onRemoveFromCart,
                    )
                }
                composable<ProductDetailsRoute> {
                    ProductDetailsView(
                        favoriteIds = favoriteIds,
                        onToggleFavorite = onToggleFavorite,
                        onBackClick = { navController.navigateUp() },
                        cartItemCount = cartState.totalItemCount,
                        cartQuantities = cartQuantities,
                        onAddToCart = onAddToCart,
                        onUpdateCartQuantity = onUpdateCartQuantity,
                        onRemoveFromCart = onRemoveFromCart,
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}