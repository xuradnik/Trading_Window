package com.example.tradingwindow.ui.navigation


// App needs to know what screen to show
/**
 * Sealed class enumerating the app's navigation destinations, each carrying its [route] string
 * used to register and navigate within the [NavHost].
 *
 * @property route Unique route identifier for this destination.
 */
sealed class Screen(val route: String) {
    /** Markets list (route "market_list"); the app's start destination. */
    object MarketList   : Screen("market_list")
    /** Watchlist tab (route "watchlist"). */
    object Watchlist    : Screen("watchlist")
    /** Alerts tab (route "alerts"). */
    object Alerts       : Screen("alerts")
    /** Archive tab (route "archive"). */
    object Archive      : Screen("archive")

    // MarketDetail needs the symbol passed in the URL, e.g. "market_detail/BTC"
    /**
     * Market detail screen (route "market_detail/{symbol}"); opens on top of the Markets tab
     * and receives the market symbol as a path argument.
     */
    object MarketDetail : Screen("market_detail/{symbol}") {
        /**
         * Builds a concrete route to this screen for the given [symbol].
         *
         * @param symbol Ticker symbol to embed in the route (e.g. "BTC").
         * @return The navigable route string, e.g. "market_detail/BTC".
         */
        fun createRoute(symbol: String) = "market_detail/$symbol"
    }
}