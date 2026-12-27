package com.voyago.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.voyago.app.domain.model.VoyagoRoute
import com.voyago.app.presentation.screens.AiPlannerScreen
import com.voyago.app.presentation.screens.CheckoutScreen
import com.voyago.app.presentation.screens.DetailScreen
import com.voyago.app.presentation.screens.HomeExploreScreen
import com.voyago.app.presentation.screens.ProfileRewardsScreen
import com.voyago.app.presentation.screens.SavedScreen
import com.voyago.app.presentation.screens.SearchResultsScreen
import com.voyago.app.presentation.screens.TripsScreen
import com.voyago.app.presentation.state.VoyagoViewModel
import com.voyago.app.presentation.theme.VoyagoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoyagoTheme {
                VoyagoApp()
            }
        }
    }
}

@Composable
private fun VoyagoApp(viewModel: VoyagoViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val topLevelRoutes = setOf(
        VoyagoRoute.Home.route,
        VoyagoRoute.Saved.route,
        VoyagoRoute.Trips.route,
        VoyagoRoute.Profile.route
    )

    LaunchedEffect(uiState.message) {
        val msg = uiState.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentRoute in topLevelRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == VoyagoRoute.Home.route,
                        onClick = { navController.navigate(VoyagoRoute.Home.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Rounded.Explore, contentDescription = "Explore") },
                        label = { Text("Explore") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == VoyagoRoute.Saved.route,
                        onClick = { navController.navigate(VoyagoRoute.Saved.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Rounded.Favorite, contentDescription = "Saved") },
                        label = { Text("Saved") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == VoyagoRoute.Trips.route,
                        onClick = { navController.navigate(VoyagoRoute.Trips.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Rounded.Luggage, contentDescription = "Trips") },
                        label = { Text("Trips") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == VoyagoRoute.Profile.route,
                        onClick = { navController.navigate(VoyagoRoute.Profile.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Rounded.Person, contentDescription = "Rewards") },
                        label = { Text("Rewards") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = VoyagoRoute.Home.route,
            modifier = Modifier.padding(bottom = if (currentRoute in topLevelRoutes) padding.calculateBottomPadding() else 0.dp)
        ) {
            composable(VoyagoRoute.Home.route) {
                HomeExploreScreen(
                    state = uiState,
                    wishlistIds = wishlistIds,
                    onSelectCategory = viewModel::selectCategory,
                    onQueryChange = viewModel::updateSearchQuery,
                    onOpenSearch = { navController.navigate(VoyagoRoute.SearchResults.route) },
                    onOpenDestination = { city ->
                        viewModel.updateSearchQuery(city)
                        navController.navigate(VoyagoRoute.SearchResults.route)
                    },
                    onOpenListing = { listing ->
                        viewModel.openListing(listing)
                        navController.navigate(VoyagoRoute.Detail.route)
                    },
                    onToggleWishlist = viewModel::toggleWishlist,
                    onOpenAiPlanner = { navController.navigate(VoyagoRoute.AiPlanner.route) }
                )
            }

            composable(VoyagoRoute.SearchResults.route) {
                SearchResultsScreen(
                    state = uiState,
                    results = viewModel.filteredListings(),
                    wishlistIds = wishlistIds,
                    onQueryChange = viewModel::updateSearchQuery,
                    onUpdateFilters = viewModel::updateFilters,
                    onOpenListing = { listing ->
                        viewModel.openListing(listing)
                        navController.navigate(VoyagoRoute.Detail.route)
                    },
                    onToggleWishlist = viewModel::toggleWishlist,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(VoyagoRoute.Detail.route) {
                val listing = uiState.selectedListing ?: return@composable
                DetailScreen(
                    listing = listing,
                    selectedOption = uiState.selectedOption,
                    currency = uiState.currency,
                    isSaved = listing.id in wishlistIds,
                    onSelectOption = viewModel::selectOption,
                    onToggleWishlist = { viewModel.toggleWishlist(listing.id) },
                    onReserve = { navController.navigate(VoyagoRoute.Checkout.route) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(VoyagoRoute.Checkout.route) {
                CheckoutScreen(
                    state = uiState,
                    onApplyPromo = viewModel::applyPromoCode,
                    onUpdateUnits = { n -> viewModel.updateFilters { it.copy(nightsOrUnits = n) } },
                    onConfirm = { guest, dates ->
                        viewModel.confirmBooking(guest, dates) {
                            navController.navigate(VoyagoRoute.Trips.route) {
                                popUpTo(VoyagoRoute.Home.route)
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(VoyagoRoute.Trips.route) {
                TripsScreen(
                    bookings = bookings,
                    currency = uiState.currency,
                    onCancelBooking = viewModel::cancelBooking,
                    onExplore = { navController.navigate(VoyagoRoute.Home.route) },
                    modifier = Modifier.padding(top = padding.calculateTopPadding())
                )
            }

            composable(VoyagoRoute.Saved.route) {
                SavedScreen(
                    wishlistIds = wishlistIds,
                    currency = uiState.currency,
                    onOpenListing = { listing ->
                        viewModel.openListing(listing)
                        navController.navigate(VoyagoRoute.Detail.route)
                    },
                    onToggleWishlist = viewModel::toggleWishlist,
                    modifier = Modifier.padding(top = padding.calculateTopPadding())
                )
            }

            composable(VoyagoRoute.AiPlanner.route) {
                AiPlannerScreen(
                    plans = uiState.aiPlans,
                    isGenerating = uiState.isGeneratingPlan,
                    currency = uiState.currency,
                    onGeneratePlan = viewModel::generateAiPlan,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(VoyagoRoute.Profile.route) {
                ProfileRewardsScreen(
                    state = uiState,
                    session = session,
                    bookingCount = bookings.size,
                    onSelectCurrency = viewModel::selectCurrency,
                    onSaveApiUrl = viewModel::saveApiUrl,
                    onLogin = viewModel::login,
                    onRegister = viewModel::register,
                    onLogout = viewModel::logout,
                    onSync = viewModel::syncWithServer,
                    modifier = Modifier.padding(top = padding.calculateTopPadding())
                )
            }
        }
    }
}
