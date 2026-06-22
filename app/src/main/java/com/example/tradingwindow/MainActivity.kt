package com.example.tradingwindow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.tradingwindow.data.work.PriceAlertWorkScheduler
import com.example.tradingwindow.ui.navigation.BottomNavBar
import com.example.tradingwindow.ui.navigation.TradingWindowNavGraph
import com.example.tradingwindow.ui.theme.TradingWindowTheme

/**
 * App entry-point Activity. Triggers the price-alert sync, enables edge-to-edge display,
 * and hosts the Compose UI tree under [TradingWindowTheme].
 */
class MainActivity : ComponentActivity() {
    /**
     * Kicks off the price-alert background sync, enables edge-to-edge rendering, and sets
     * the themed [TradingWindowApp] composable as the activity content.
     *
     * @param savedInstanceState Previously saved instance state, or null on first creation.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PriceAlertWorkScheduler.sync(applicationContext)        // db sync for price alerts
        enableEdgeToEdge()
        setContent {
            TradingWindowTheme {
                TradingWindowApp()
            }
        }
    }
}

/**
 * Root composable that wires up the navigation controller and a [Scaffold] with a persistent
 * [BottomNavBar], embedding the [TradingWindowNavGraph] as the screen host.
 */
@Composable
fun TradingWindowApp() {
    val navController = rememberNavController()                 // Track current screen so we can backtrace

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // The bottom bar is always visible across the 4 main tabs
        bottomBar = { BottomNavBar(navController) }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            TradingWindowNavGraph(navController)
        }
    }
}