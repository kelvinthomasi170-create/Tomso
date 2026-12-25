package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.OrderEntity
import com.example.data.OrderWorkflow
import com.example.ui.screens.*
import com.example.ui.state.*
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.TomsoTheme
import com.example.ui.theme.TomsoWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TomsoApplication
        setContent {
            TomsoTheme {
                val viewModel: TomsoViewModel = viewModel(
                    factory = TomsoViewModel.Factory(app.repository)
                )
                TomsoApp(viewModel)
            }
        }
    }
}

@Composable
fun TomsoApp(viewModel: TomsoViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var trackingOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var showNewSub by remember { mutableStateOf(false) }
    var showNewSeasonal by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }
    var showSupport by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showBackendInfo by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    if (state.subScreen != SubScreen.NONE) {
        BackHandler { viewModel.navigateBack() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (state.subScreen == SubScreen.NONE) {
                TomsoBottomBar(
                    activeTab = state.activeTab,
                    strings = state.strings,
                    onSelectTab = viewModel::selectTab
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (state.subScreen) {
                SubScreen.PRODUCT_DETAIL -> {
                    val product = state.selectedProduct
                    if (product != null) {
                        ProductDetailScreen(
                            product = product,
                            reviews = state.reviews.filter { it.productId == product.id },
                            lang = state.lang,
                            strings = state.strings,
                            isFavorite = state.favorites.contains(product.id),
                            cartCount = state.cartCount,
                            onBack = viewModel::navigateBack,
                            onOpenCart = viewModel::openCart,
                            onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                            onAddToCart = { qty -> viewModel.addToCart(product, qty, false) },
                            onBuyNow = { qty -> viewModel.addToCart(product, qty, true) },
                            onAddReview = { rating, comment -> viewModel.addReview(product.id, rating, comment) }
                        )
                    } else {
                        viewModel.navigateBack()
                    }
                }

                SubScreen.CART_CHECKOUT -> {
                    CartCheckoutScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onBrowseProducts = { viewModel.openCatalog() },
                        onUpdateQty = viewModel::updateCartQty,
                        onPlaceOrder = viewModel::placeOrder
                    )
                }

                SubScreen.SELLER_DASHBOARD -> {
                    SellerDashboardScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onUploadProduct = viewModel::uploadProduct,
                        onAdvanceOrder = viewModel::advanceOrder,
                        onRejectOrder = viewModel::rejectOrder,
                        onRequestWithdrawal = viewModel::requestWithdrawal
                    )
                }

                SubScreen.DELIVERY_DASHBOARD -> {
                    DeliveryDashboardScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onAdvanceOrder = viewModel::advanceOrder
                    )
                }

                SubScreen.ADMIN_DASHBOARD -> {
                    AdminDashboardScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onApproveUser = viewModel::updateUserStatus,
                        onApproveProduct = viewModel::updateProductApproval,
                        onAddCategory = viewModel::addCategory,
                        onAdvanceOrder = viewModel::advanceOrder,
                        onRefundOrder = viewModel::refundOrder,
                        onAssignDelivery = viewModel::assignDeliveryAgent,
                        onUpdateSeasonalStatus = viewModel::updateSeasonalStatus,
                        onUpdateWithdrawal = viewModel::updateWithdrawalStatus,
                        onResolveTicket = viewModel::resolveTicket,
                        onUpdateCommissionRate = viewModel::updateCommissionRate,
                        onToggleLanguage = viewModel::toggleLanguage
                    )
                }

                SubScreen.NONE -> {
                    when (state.activeTab) {
                        BottomTab.HOME -> CustomerHomeScreen(
                            state = state,
                            onSearchChange = viewModel::setSearchQuery,
                            onSearchSubmit = { viewModel.openCatalog(mode = CatalogMode.ALL) },
                            onToggleLanguage = viewModel::toggleLanguage,
                            onOpenCart = viewModel::openCart,
                            onOpenNotifications = { showNotifications = true },
                            onSelectCategory = { catId -> viewModel.openCatalog(categoryId = catId) },
                            onOpenCatalogMode = { mode -> viewModel.openCatalog(mode = mode) },
                            onOpenOrdersFilter = viewModel::openOrders,
                            onProductClick = { viewModel.openProductDetail(it.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(it.id) },
                            onAddToCart = { viewModel.addToCart(it, 1) }
                        )

                        BottomTab.PRODUCTS -> CatalogScreen(
                            state = state,
                            onSearchChange = viewModel::setSearchQuery,
                            onCategorySelect = viewModel::setCategoryFilter,
                            onModeSelect = viewModel::setCatalogMode,
                            onOpenCart = viewModel::openCart,
                            onProductClick = { viewModel.openProductDetail(it.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(it.id) },
                            onAddToCart = { viewModel.addToCart(it, 1) }
                        )

                        BottomTab.ORDERS -> OrdersScreen(
                            state = state,
                            onFilterChange = viewModel::setOrdersFilter,
                            onConfirmReceipt = { viewModel.advanceOrder(it) },
                            onSetSubStatus = viewModel::setSubscriptionStatus,
                            onOpenNewSubscription = { showNewSub = true },
                            onOpenNewSeasonal = { showNewSeasonal = true },
                            onPaySeasonalDeposit = { viewModel.updateSeasonalStatus(it.id, "DEPOSIT_TEST_PAID") },
                            onTrackOrder = { trackingOrder = it },
                            onOpenCart = viewModel::openCart
                        )

                        BottomTab.FAVORITES -> FavoritesScreen(
                            state = state,
                            onOpenCart = viewModel::openCart,
                            onBrowseProducts = { viewModel.openCatalog() },
                            onProductClick = { viewModel.openProductDetail(it.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(it.id) },
                            onAddToCart = { viewModel.addToCart(it, 1) }
                        )

                        BottomTab.ACCOUNT -> AccountScreen(
                            state = state,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onSwitchUser = viewModel::switchDemoUser,
                            onOpenRoleDashboard = viewModel::openRoleDashboard,
                            onOpenRegister = { showRegister = true },
                            onOpenSupport = { showSupport = true },
                            onOpenNotifications = { showNotifications = true },
                            onOpenBackendInfo = { showBackendInfo = true }
                        )
                    }
                }
            }
        }
    }

    trackingOrder?.let { order ->
        OrderTrackingDialog(order = order, lang = state.lang, onDismiss = { trackingOrder = null })
    }
    if (showNewSub) {
        NewSubscriptionDialog(
            lang = state.lang,
            onDismiss = { showNewSub = false },
            onSubmit = viewModel::createSubscription
        )
    }
    if (showNewSeasonal) {
        NewSeasonalDialog(
            crops = state.approvedProducts.filter { it.isSeasonal },
            lang = state.lang,
            onDismiss = { showNewSeasonal = false },
            onSubmit = viewModel::createSeasonalOrder
        )
    }
    if (showRegister) {
        RegisterDemoDialog(
            lang = state.lang,
            onDismiss = { showRegister = false },
            onSubmit = viewModel::registerDemoAccount
        )
    }
    if (showSupport) {
        SupportDialog(
            tickets = state.tickets,
            lang = state.lang,
            onDismiss = { showSupport = false },
            onCreateTicket = viewModel::createTicket
        )
    }
    if (showNotifications) {
        NotificationsDialog(
            notifications = state.notifications,
            lang = state.lang,
            onMarkAllRead = viewModel::markNotificationsRead,
            onDismiss = { showNotifications = false }
        )
    }
    if (showBackendInfo) {
        BackendStatusDialog(lang = state.lang, onDismiss = { showBackendInfo = false })
    }
}

@Composable
private fun TomsoBottomBar(
    activeTab: BottomTab,
    strings: com.example.ui.i18n.TomsoStrings,
    onSelectTab: (BottomTab) -> Unit
) {
    val items = listOf(
        Triple(BottomTab.HOME, strings.navHome, Icons.Filled.Home to Icons.Outlined.Home),
        Triple(BottomTab.PRODUCTS, strings.navProducts, Icons.Filled.Storefront to Icons.Outlined.Storefront),
        Triple(BottomTab.ORDERS, strings.navOrders, Icons.Filled.ReceiptLong to Icons.Outlined.ReceiptLong),
        Triple(BottomTab.FAVORITES, strings.navFavorites, Icons.Filled.Favorite to Icons.Outlined.FavoriteBorder),
        Triple(BottomTab.ACCOUNT, strings.navAccount, Icons.Filled.Person to Icons.Outlined.Person)
    )
    NavigationBar(
        containerColor = TomsoWhite,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { (tab, label, icons) ->
            val selected = activeTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = { Text(label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ForestGreen,
                    selectedTextColor = ForestGreen,
                    indicatorColor = ForestGreenContainer
                ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
            )
        }
    }
}
