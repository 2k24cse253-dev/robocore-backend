package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.catalog.HardwareCatalog
import com.example.ui.components.EditShippingAddressDialog
import com.example.ui.components.WishlistOrdersSheet
import com.example.ui.screens.CartCheckoutPanel
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.viewmodel.StoreViewModel

const val ROUTE_STOREFRONT = "storefront"
const val ROUTE_PRODUCT_DETAIL = "product_detail/{productId}?pinout={pinout}"
const val ROUTE_CART_CHECKOUT = "cart_checkout"
const val ROUTE_ORDER_CONFIRMATION = "order_confirmation/{orderId}"

private fun productDetailRoute(productId: String, showPinout: Boolean = false): String =
    "product_detail/$productId?pinout=$showPinout"

private fun orderConfirmationRoute(orderId: String): String =
    "order_confirmation/$orderId"

@Composable
fun RoboCoreApp(
    viewModel: StoreViewModel = viewModel(factory = StoreViewModel.factory(LocalContext.current))
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showWishlistSheet by rememberSaveable { mutableStateOf(false) }
    var showEditAddressDialog by rememberSaveable { mutableStateOf(false) }
    var showExpandedCartDrawer by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isMedium = maxWidth >= 600.dp
        val isExpanded = maxWidth >= 900.dp

        val openCart: () -> Unit = {
            if (isExpanded) {
                showExpandedCartDrawer = true
            } else {
                navController.navigate(ROUTE_CART_CHECKOUT) {
                    launchSingleTop = true
                }
            }
        }

        val navigateHome: () -> Unit = {
            showExpandedCartDrawer = false
            navController.popBackStack(ROUTE_STOREFRONT, inclusive = false)
        }

        val navigateToProduct: (String, Boolean) -> Unit = { productId, pinout ->
            showExpandedCartDrawer = false
            navController.navigate(productDetailRoute(productId, pinout)) {
                launchSingleTop = true
            }
        }

        val handlePlaceOrder: () -> Unit = {
            viewModel.onPlaceOrder { orderId ->
                showExpandedCartDrawer = false
                navController.navigate(orderConfirmationRoute(orderId)) {
                    popUpTo(ROUTE_STOREFRONT) { inclusive = false }
                    launchSingleTop = true
                }
            }
        }

        NavHost(
            navController = navController,
            startDestination = ROUTE_STOREFRONT,
            enterTransition = { fadeIn(tween(200)) },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(200)) },
            popExitTransition = { fadeOut(tween(180)) }
        ) {
            composable(ROUTE_STOREFRONT) {
                StorefrontScreen(
                    uiState = uiState,
                    isMedium = isMedium,
                    isExpanded = isExpanded,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onCategoryToggle = viewModel::onCategorySelect,
                    onResetFilters = viewModel::onResetFilters,
                    onSortOptionSelect = viewModel::onSortOptionSelect,
                    onOpenProduct = { id -> navigateToProduct(id, false) },
                    onPreviewFeatured3D = { navigateToProduct(HardwareCatalog.FEATURED_PRODUCT_ID, false) },
                    onOpenDatasheetDocs = { navigateToProduct(HardwareCatalog.FEATURED_PRODUCT_ID, true) },
                    onQuickAdd = { id -> viewModel.onAddToCart(id, 1) },
                    onToggleWishlist = viewModel::onToggleWishlist,
                    onOpenWishlistSheet = { showWishlistSheet = true },
                    onOpenCart = openCart,
                    onSubscribeNewsletter = viewModel::onSubscribeNewsletter,
                    onResetNewsletterError = viewModel::onResetNewsletterError
                )
            }

            composable(
                route = ROUTE_PRODUCT_DETAIL,
                arguments = listOf(
                    navArgument("productId") { type = NavType.StringType },
                    navArgument("pinout") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId")
                    ?: HardwareCatalog.FEATURED_PRODUCT_ID
                val initialPinout = backStackEntry.arguments?.getBoolean("pinout") ?: false
                val product = viewModel.getProduct(productId) ?: HardwareCatalog.products.first()

                ProductDetailScreen(
                    product = product,
                    isWishlisted = product.id in uiState.wishlistIds,
                    wishlistCount = uiState.wishlistIds.size,
                    cartItemCount = uiState.cartItemCount,
                    isExpanded = isExpanded,
                    initialTabPinout = initialPinout,
                    newsletterState = uiState.newsletterState,
                    onBack = { navController.popBackStack() },
                    onGoHome = navigateHome,
                    onOpenCategory = {
                        viewModel.onCategorySet(product.category)
                        navigateHome()
                    },
                    onToggleWishlist = { viewModel.onToggleWishlist(product.id) },
                    onOpenWishlistSheet = { showWishlistSheet = true },
                    onOpenCart = openCart,
                    onAddToCart = { qty -> viewModel.onAddToCart(product.id, qty) },
                    onSubscribeNewsletter = viewModel::onSubscribeNewsletter,
                    onResetNewsletterError = viewModel::onResetNewsletterError
                )
            }

            composable(ROUTE_CART_CHECKOUT) {
                CartCheckoutScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenProduct = { id -> navigateToProduct(id, false) },
                    onIncrementItem = viewModel::onIncrementCartItem,
                    onDecrementItem = viewModel::onDecrementCartItem,
                    onRemoveItem = viewModel::onRemoveCartItem,
                    onEditAddress = { showEditAddressDialog = true },
                    onGstinChange = viewModel::onGstinChange,
                    onSelectPayment = viewModel::onSelectPaymentMethod,
                    onPlaceOrder = handlePlaceOrder
                )
            }

            composable(
                route = ROUTE_ORDER_CONFIRMATION,
                arguments = listOf(
                    navArgument("orderId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId").orEmpty()
                val orderFlow = remember(orderId) { viewModel.observeOrder(orderId) }
                val order by orderFlow.collectAsStateWithLifecycle(initialValue = null)

                OrderConfirmationScreen(
                    order = order,
                    wishlistCount = uiState.wishlistIds.size,
                    cartItemCount = uiState.cartItemCount,
                    isMedium = isMedium,
                    isExpanded = isExpanded,
                    newsletterState = uiState.newsletterState,
                    onContinueExploring = navigateHome,
                    onOpenProduct = { id -> navigateToProduct(id, false) },
                    onOpenWishlistSheet = { showWishlistSheet = true },
                    onOpenCart = openCart,
                    onOpenDatasheetDocs = { navigateToProduct(HardwareCatalog.FEATURED_PRODUCT_ID, true) },
                    onSubscribeNewsletter = viewModel::onSubscribeNewsletter,
                    onResetNewsletterError = viewModel::onResetNewsletterError
                )
            }
        }

        // Expanded-screen right slide-over Cart & Checkout drawer matching Shopping_Cart___Checkout_Drawer.html
        if (isExpanded) {
            BackHandler(enabled = showExpandedCartDrawer) {
                showExpandedCartDrawer = false
            }
            AnimatedVisibility(
                visible = showExpandedCartDrawer,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(180))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.68f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showExpandedCartDrawer = false }
                )
            }
            AnimatedVisibility(
                visible = showExpandedCartDrawer,
                enter = slideInHorizontally(tween(280)) { it },
                exit = slideOutHorizontally(tween(220)) { it },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                CartCheckoutPanel(
                    uiState = uiState,
                    isDrawerMode = true,
                    onDismiss = { showExpandedCartDrawer = false },
                    onOpenProduct = { id -> navigateToProduct(id, false) },
                    onIncrementItem = viewModel::onIncrementCartItem,
                    onDecrementItem = viewModel::onDecrementCartItem,
                    onRemoveItem = viewModel::onRemoveCartItem,
                    onEditAddress = { showEditAddressDialog = true },
                    onGstinChange = viewModel::onGstinChange,
                    onSelectPayment = viewModel::onSelectPaymentMethod,
                    onPlaceOrder = handlePlaceOrder,
                    modifier = Modifier
                        .width(480.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f))
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                )
            }
        }
    }

    if (showWishlistSheet) {
        WishlistOrdersSheet(
            wishlistedProducts = uiState.wishlistedProducts,
            orders = uiState.orders,
            onDismiss = { showWishlistSheet = false },
            onOpenProduct = { id ->
                navController.navigate(productDetailRoute(id, false)) { launchSingleTop = true }
            },
            onAddToCart = { id -> viewModel.onAddToCart(id, 1) },
            onRemoveWishlist = viewModel::onToggleWishlist,
            onOpenOrder = { orderId ->
                navController.navigate(orderConfirmationRoute(orderId)) { launchSingleTop = true }
            }
        )
    }

    if (showEditAddressDialog) {
        EditShippingAddressDialog(
            initialAddress = uiState.shippingAddress,
            onDismiss = { showEditAddressDialog = false },
            onSave = { updated ->
                viewModel.onUpdateShippingAddress(updated)
                showEditAddressDialog = false
            }
        )
    }
}
