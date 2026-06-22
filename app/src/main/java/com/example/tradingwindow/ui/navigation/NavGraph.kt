package com.example.tradingwindow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.tradingwindow.data.repository.ArchiveRepository
import com.example.tradingwindow.data.repository.WatchlistRepository
import com.example.tradingwindow.ui.screens.alerts.AlertsRoute
import com.example.tradingwindow.ui.screens.archive.ArchiveRoute
import com.example.tradingwindow.ui.screens.marketdetail.MarketDetailRoute
import com.example.tradingwindow.ui.screens.marketlist.MarketListRoute
import com.example.tradingwindow.ui.screens.watchlist.WatchlistRoute

// NavHost is the container that swaps screens in and out.
// Every screen the app can ever show must be registered here.
/**
 * Declares the app's navigation graph, registering every screen destination on a [NavHost]
 * starting at the Markets list. Wires per-route callbacks, passes the market symbol as a
 * navigation argument to the detail screen, and hands alert pre-fill data to the Alerts screen
 * via the saved-state handle.
 *
 * @param navController Host controller that drives screen transitions.
 */
@Composable
fun TradingWindowNavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val watchlistRepository = remember(context) { WatchlistRepository(context) }
    val archiveRepository = remember(context) { ArchiveRepository(context) }

    NavHost(
        navController = navController,
        startDestination = Screen.MarketList.route
    ) {
        composable(Screen.MarketList.route) {
            MarketListRoute.Content(
                onMarketClick = { symbol: String ->
                    navController.navigate(Screen.MarketDetail.createRoute(symbol))
                }
            )
        }


        composable(
            route = Screen.MarketDetail.route,
            arguments = listOf(navArgument("symbol") { type = NavType.StringType })
        ) { backStackEntry ->
            val symbol = backStackEntry.arguments?.getString("symbol") ?: ""
            MarketDetailRoute.Content(
                symbol = symbol,
                onBack = { navController.popBackStack() },
                onAddToWatchlist = { watchlistRepository.addMarket(it) },
                onSetAlert = { detail ->
                    navController.currentBackStackEntry?.savedStateHandle?.apply {
                        set("alert_symbol", detail.symbol)
                        set("alert_name", detail.name)
                        set("alert_price", detail.currentPrice)
                        set("alert_type", detail.type.name)
                    }
                    navController.navigate(Screen.Alerts.route)
                },
                onArchiveMarket = { archivedMarket ->
                    archiveRepository.upsertMarket(archivedMarket)
                }
            )
        }

        composable(Screen.Watchlist.route) {
            WatchlistRoute.Content(
                onMarketClick = { symbol: String ->
                    navController.navigate(Screen.MarketDetail.createRoute(symbol))
                }
            )
        }

        composable(Screen.Alerts.route) {
            val previousState = navController.previousBackStackEntry?.savedStateHandle
            AlertsRoute.Content(
                preselectedSymbol = previousState?.remove<String>("alert_symbol"),
                preselectedName = previousState?.remove<String>("alert_name"),
                preselectedPrice = previousState?.remove<Double>("alert_price"),
                preselectedType = previousState?.remove<String>("alert_type")
            )
        }

        composable(Screen.Archive.route) {
            ArchiveRoute.Content(
                onMarketClick = { symbol: String ->
                    navController.navigate(Screen.MarketDetail.createRoute(symbol))
                }
            )
        }
    }
}
