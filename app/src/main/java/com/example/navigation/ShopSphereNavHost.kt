package com.example.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.AppContainer
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutGoogle
import com.example.ui.components.BottomNavTab
import com.example.ui.components.ShopSphereBottomBar
import com.example.ui.screens.auth.AuthGateScreen
import com.example.ui.screens.cart.CartScreen
import com.example.ui.screens.catalog.ProductListingScreen
import com.example.ui.screens.checkout.CheckoutScreen
import com.example.ui.screens.detail.ProductDetailScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.profile.AboutScreen
import com.example.ui.screens.profile.EditProfileScreen
import com.example.ui.screens.profile.HelpSupportScreen
import com.example.ui.screens.profile.OrderDetailScreen
import com.example.ui.screens.profile.OrdersScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.profile.SavedAddressesScreen
import com.example.ui.screens.search.SearchScreen
import com.example.ui.screens.wishlist.WishlistScreen
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.CartViewModel
import com.example.viewmodel.CatalogViewModel
import com.example.viewmodel.CheckoutViewModel
import com.example.viewmodel.HomeViewModel
import com.example.viewmodel.ProductDetailViewModel
import com.example.viewmodel.ProfileOrdersViewModel
import com.example.viewmodel.SearchViewModel
import com.example.viewmodel.ShopSphereViewModelFactory
import com.example.viewmodel.WishlistViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun ShopSphereNavHost(
  container: AppContainer,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  var isCheckingSession by remember { mutableStateOf(false) }
  var authError by remember { mutableStateOf<String?>(null) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (currentUser == null) {
      // Wait for the initial frame to commit so SurfaceSyncGroup never times out behind
      // Credential Manager IPC or Google Play Services warm-up.
      androidx.compose.runtime.withFrameNanos { }
      kotlinx.coroutines.delay(150L)
      if (Firebase.auth.currentUser == null) {
        attemptAutoSignIn(
          context = context,
          credentialManager = credentialManager,
          onAuthSuccess = {
            currentUser = Firebase.auth.currentUser
            authError = null
          },
          onUnauthenticated = {},
          scope = scope,
        )
      }
    }
  }

  val signedInUser = currentUser
  if (signedInUser == null) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
      AuthGateScreen(
        isCheckingSession = isCheckingSession,
        errorMessage = authError,
        onAuthSuccess = {
          authError = null
          currentUser = Firebase.auth.currentUser
        },
        onAuthError = { msg -> authError = msg },
        modifier = Modifier.padding(innerPadding),
      )
    }
  } else {
    val uid = signedInUser.uid
    key(uid) {
      AuthenticatedShopSphereApp(
        container = container,
        currentUserId = uid,
        credentialManager = credentialManager,
        onSignedOut = {
          authError = null
          isCheckingSession = false
          currentUser = Firebase.auth.currentUser
        },
      )
    }
  }
}

@Composable
private fun AuthenticatedShopSphereApp(
  container: AppContainer,
  currentUserId: String,
  credentialManager: CredentialManager,
  onSignedOut: () -> Unit,
  navController: NavHostController = rememberNavController(),
) {
  val factory = remember(container) { ShopSphereViewModelFactory(container) }
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  val homeViewModel: HomeViewModel = viewModel(key = "home_$currentUserId", factory = factory)
  val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()

  val authViewModel: AuthViewModel = viewModel(key = "auth_$currentUserId", factory = factory)
  val authFormState by authViewModel.formState.collectAsStateWithLifecycle()

  val checkoutViewModel: CheckoutViewModel =
    viewModel(key = "checkout_$currentUserId", factory = factory)
  val profileOrdersViewModel: ProfileOrdersViewModel =
    viewModel(key = "profile_$currentUserId", factory = factory)

  LaunchedEffect(currentUserId) {
    profileOrdersViewModel.bootstrapUserData()
  }

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val showBottomBar =
    currentRoute == ShopSphereRoutes.HOME ||
      currentRoute?.startsWith("catalog") == true ||
      currentRoute == ShopSphereRoutes.WISHLIST ||
      currentRoute == ShopSphereRoutes.CART ||
      currentRoute == ShopSphereRoutes.PROFILE

  fun navigateBottomTab(tab: BottomNavTab) {
    val target =
      when (tab) {
        BottomNavTab.HOME -> ShopSphereRoutes.HOME
        BottomNavTab.SHOP -> ShopSphereRoutes.catalog()
        BottomNavTab.WISHLIST -> ShopSphereRoutes.WISHLIST
        BottomNavTab.CART -> ShopSphereRoutes.CART
        BottomNavTab.PROFILE -> ShopSphereRoutes.PROFILE
      }
    navController.navigate(target) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    bottomBar = {
      if (showBottomBar) {
        ShopSphereBottomBar(
          currentRoute = currentRoute,
          cartItemCount = homeState.cartItemCount,
          wishlistCount = homeState.wishlistIds.size,
          onNavigateTab = ::navigateBottomTab,
        )
      }
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      NavHost(
        navController = navController,
        startDestination = ShopSphereRoutes.HOME,
        enterTransition = {
          slideIntoContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Left,
            animationSpec = tween(250),
          ) + fadeIn(tween(200))
        },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(200)) },
        popExitTransition = {
          slideOutOfContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Right,
            animationSpec = tween(240),
          ) + fadeOut(tween(180))
        },
      ) {
        composable(ShopSphereRoutes.HOME) {
          HomeScreen(
            uiState = homeState,
            onOpenSearch = { navController.navigate(ShopSphereRoutes.SEARCH) },
            onOpenCart = { navigateBottomTab(BottomNavTab.CART) },
            onSelectLocation = homeViewModel::updateLocation,
            onOpenCategory = { category ->
              navController.navigate(ShopSphereRoutes.catalog(category = category))
            },
            onOpenSection = { section ->
              navController.navigate(ShopSphereRoutes.catalog(section = section))
            },
            onOpenProduct = { productId ->
              navController.navigate(ShopSphereRoutes.productDetail(productId))
            },
            onToggleWishlist = homeViewModel::toggleWishlist,
            onAddToCart = { product ->
              homeViewModel.addToCart(product)
              scope.launch { snackbarHostState.showSnackbar("${product.name} added to cart") }
            },
          )
        }

        composable(
          route = ShopSphereRoutes.CATALOG,
          arguments =
            listOf(
              navArgument("category") {
                type = NavType.StringType
                nullable = true
                defaultValue = ""
              },
              navArgument("section") {
                type = NavType.StringType
                nullable = true
                defaultValue = ""
              },
            ),
        ) { entry ->
          val catalogViewModel: CatalogViewModel =
            viewModel(key = "catalog_$currentUserId", factory = factory)
          val categoryArg = entry.arguments?.getString("category")
          val sectionArg = entry.arguments?.getString("section")
          LaunchedEffect(categoryArg, sectionArg) {
            catalogViewModel.applyInitialContext(categoryArg, sectionArg)
          }
          val catalogState by catalogViewModel.uiState.collectAsStateWithLifecycle()
          ProductListingScreen(
            uiState = catalogState,
            showBackButton = navController.previousBackStackEntry != null,
            onBack = { navController.popBackStack() },
            onOpenSearch = { navController.navigate(ShopSphereRoutes.SEARCH) },
            onSelectCategory = catalogViewModel::setCategory,
            onSelectSort = catalogViewModel::setSortOption,
            onToggleLayout = catalogViewModel::toggleLayoutMode,
            onApplyFilter = catalogViewModel::updateFilter,
            onClearFilters = catalogViewModel::clearFilters,
            onOpenProduct = { productId ->
              navController.navigate(ShopSphereRoutes.productDetail(productId))
            },
            onToggleWishlist = catalogViewModel::toggleWishlist,
            onAddToCart = { product ->
              catalogViewModel.addToCart(product)
              scope.launch { snackbarHostState.showSnackbar("${product.name} added to cart") }
            },
          )
        }

        composable(ShopSphereRoutes.SEARCH) {
          val searchViewModel: SearchViewModel =
            viewModel(key = "search_$currentUserId", factory = factory)
          val searchState by searchViewModel.uiState.collectAsStateWithLifecycle()
          SearchScreen(
            uiState = searchState,
            onBack = { navController.popBackStack() },
            onQueryChange = searchViewModel::onQueryChange,
            onSelectCategory = searchViewModel::onSelectCategory,
            onSubmitSearch = searchViewModel::submitSearch,
            onRemoveRecentSearch = searchViewModel::removeRecentSearch,
            onClearRecentSearches = searchViewModel::clearRecentSearches,
            onOpenProduct = { productId ->
              navController.navigate(ShopSphereRoutes.productDetail(productId))
            },
            onToggleWishlist = searchViewModel::toggleWishlist,
            onAddToCart = { product ->
              searchViewModel.addToCart(product)
              scope.launch { snackbarHostState.showSnackbar("${product.name} added to cart") }
            },
          )
        }

        composable(
          route = ShopSphereRoutes.PRODUCT_DETAIL,
          arguments = listOf(navArgument("productId") { type = NavType.StringType }),
        ) { entry ->
          val detailViewModel: ProductDetailViewModel =
            viewModel(key = "detail_$currentUserId", factory = factory)
          val productId = entry.arguments?.getString("productId").orEmpty()
          LaunchedEffect(productId) { detailViewModel.loadProduct(productId) }
          val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
          ProductDetailScreen(
            uiState = detailState,
            onBack = { navController.popBackStack() },
            onOpenCart = { navigateBottomTab(BottomNavTab.CART) },
            onSelectColor = detailViewModel::selectColor,
            onSelectSize = detailViewModel::selectSize,
            onIncrementQty = detailViewModel::incrementQuantity,
            onDecrementQty = detailViewModel::decrementQuantity,
            onToggleWishlist = detailViewModel::toggleWishlist,
            onAddToCart = {
              detailViewModel.addToCart {
                scope.launch { snackbarHostState.showSnackbar("Added to shopping cart") }
              }
            },
            onBuyNow = {
              detailViewModel.addToCart {
                checkoutViewModel.resetCheckout()
                navController.navigate(ShopSphereRoutes.CHECKOUT)
              }
            },
            onResetFeedback = detailViewModel::resetFeedback,
            onOpenProduct = { similarId ->
              navController.navigate(ShopSphereRoutes.productDetail(similarId))
            },
            onAddSimilarToCart = { product ->
              detailViewModel.addSimilarToCart(product)
              scope.launch { snackbarHostState.showSnackbar("${product.name} added to cart") }
            },
          )
        }

        composable(ShopSphereRoutes.CART) {
          val cartViewModel: CartViewModel =
            viewModel(key = "cart_$currentUserId", factory = factory)
          val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()
          CartScreen(
            uiState = cartState,
            showBackButton = false,
            onBack = { navController.popBackStack() },
            onContinueShopping = { navigateBottomTab(BottomNavTab.SHOP) },
            onOpenProduct = { productId ->
              navController.navigate(ShopSphereRoutes.productDetail(productId))
            },
            onIncrementItem = cartViewModel::incrementQuantity,
            onDecrementItem = cartViewModel::decrementQuantity,
            onRemoveItem = cartViewModel::removeItem,
            onClearCart = cartViewModel::clearCart,
            onProceedToCheckout = {
              checkoutViewModel.resetCheckout()
              navController.navigate(ShopSphereRoutes.CHECKOUT)
            },
          )
        }

        composable(ShopSphereRoutes.WISHLIST) {
          val wishlistViewModel: WishlistViewModel =
            viewModel(key = "wishlist_$currentUserId", factory = factory)
          val wishlistState by wishlistViewModel.uiState.collectAsStateWithLifecycle()
          WishlistScreen(
            uiState = wishlistState,
            showBackButton = false,
            onBack = { navController.popBackStack() },
            onExploreProducts = { navigateBottomTab(BottomNavTab.SHOP) },
            onOpenProduct = { productId ->
              navController.navigate(ShopSphereRoutes.productDetail(productId))
            },
            onRemoveFromWishlist = wishlistViewModel::removeFromWishlist,
            onMoveToCart = { product ->
              wishlistViewModel.moveToCart(product)
              scope.launch { snackbarHostState.showSnackbar("${product.name} moved to cart") }
            },
          )
        }

        composable(ShopSphereRoutes.CHECKOUT) {
          val checkoutState by checkoutViewModel.uiState.collectAsStateWithLifecycle()
          LaunchedEffect(checkoutState.errorMessage) {
            checkoutState.errorMessage?.let { msg ->
              snackbarHostState.showSnackbar(msg)
            }
          }
          CheckoutScreen(
            uiState = checkoutState,
            onBack = { navController.popBackStack() },
            onSelectAddress = checkoutViewModel::selectAddress,
            onAddAddress = checkoutViewModel::addAddress,
            onSelectPayment = checkoutViewModel::selectPaymentMethod,
            onUpdateUpiDemo = checkoutViewModel::updateUpiDemo,
            onGoToStep = checkoutViewModel::goToStep,
            onPlaceOrder = checkoutViewModel::placeOrder,
            onTrackOrder = { orderId ->
              navController.navigate(ShopSphereRoutes.orderDetail(orderId)) {
                popUpTo(ShopSphereRoutes.HOME)
              }
            },
            onContinueShopping = {
              navController.navigate(ShopSphereRoutes.HOME) {
                popUpTo(ShopSphereRoutes.HOME) { inclusive = true }
              }
            },
          )
        }

        composable(ShopSphereRoutes.PROFILE) {
          val profileState by profileOrdersViewModel.uiState.collectAsStateWithLifecycle()
          ProfileScreen(
            uiState = profileState,
            onOpenLogin = {},
            onOpenEditProfile = {
              authViewModel.clearMessages()
              navController.navigate(ShopSphereRoutes.EDIT_PROFILE)
            },
            onOpenSavedAddresses = { navController.navigate(ShopSphereRoutes.SAVED_ADDRESSES) },
            onOpenOrders = { navController.navigate(ShopSphereRoutes.ORDERS) },
            onOpenWishlist = { navigateBottomTab(BottomNavTab.WISHLIST) },
            onToggleNotifications = profileOrdersViewModel::toggleNotifications,
            onSelectPaymentPreference = profileOrdersViewModel::setPreferredPaymentMethod,
            onOpenHelpSupport = { navController.navigate(ShopSphereRoutes.HELP_SUPPORT) },
            onOpenAbout = { navController.navigate(ShopSphereRoutes.ABOUT) },
            onLogout = {
              signOutGoogle(
                credentialManager = credentialManager,
                scope = scope,
                onSignOutComplete = onSignedOut,
              )
            },
          )
        }

        composable(ShopSphereRoutes.EDIT_PROFILE) {
          val profileState by profileOrdersViewModel.uiState.collectAsStateWithLifecycle()
          EditProfileScreen(
            currentName = profileState.user?.name.orEmpty(),
            currentPhone = profileState.user?.phone.orEmpty(),
            currentEmail = profileState.user?.email.orEmpty(),
            formState = authFormState,
            onBack = { navController.popBackStack() },
            onSave = { name, phone ->
              authViewModel.updateProfile(name, phone) {
                scope.launch { snackbarHostState.showSnackbar("Profile updated") }
                navController.popBackStack()
              }
            },
          )
        }

        composable(ShopSphereRoutes.SAVED_ADDRESSES) {
          val profileState by profileOrdersViewModel.uiState.collectAsStateWithLifecycle()
          SavedAddressesScreen(
            addresses = profileState.addresses,
            onBack = { navController.popBackStack() },
            onAddAddress = profileOrdersViewModel::saveAddress,
            onSetDefault = profileOrdersViewModel::setDefaultAddress,
            onDeleteAddress = profileOrdersViewModel::deleteAddress,
          )
        }

        composable(ShopSphereRoutes.ORDERS) {
          val profileState by profileOrdersViewModel.uiState.collectAsStateWithLifecycle()
          OrdersScreen(
            orders = profileState.orders,
            onBack = { navController.popBackStack() },
            onOpenOrder = { orderId ->
              navController.navigate(ShopSphereRoutes.orderDetail(orderId))
            },
            onStartShopping = { navigateBottomTab(BottomNavTab.SHOP) },
          )
        }

        composable(
          route = ShopSphereRoutes.ORDER_DETAIL,
          arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
        ) { entry ->
          val orderId = entry.arguments?.getString("orderId").orEmpty()
          LaunchedEffect(orderId) { profileOrdersViewModel.loadOrder(orderId) }
          val selectedOrder by profileOrdersViewModel.selectedOrder.collectAsStateWithLifecycle()
          OrderDetailScreen(
            order = selectedOrder,
            onBack = { navController.popBackStack() },
          )
        }

        composable(ShopSphereRoutes.HELP_SUPPORT) {
          HelpSupportScreen(onBack = { navController.popBackStack() })
        }

        composable(ShopSphereRoutes.ABOUT) {
          AboutScreen(onBack = { navController.popBackStack() })
        }
      }
    }
  }
}
