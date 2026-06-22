package com.example.tradingwindow.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.tradingwindow.R

// Bottom nav bar with 4 tabs: Markets, Watchlist, Alerts, Archive
// MarketDetail is NOT a tab — it opens on top of MarketList

private data class BottomNavItem(
    val labelRes: Int,
    val screen: Screen,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(R.string.bottom_nav_markets, Screen.MarketList, Icons.Default.Home),
    BottomNavItem(R.string.bottom_nav_watchlist, Screen.Watchlist, Icons.Default.Star),
    BottomNavItem(R.string.bottom_nav_alerts, Screen.Alerts, Icons.Default.Notifications),
    BottomNavItem(R.string.bottom_nav_archive, Screen.Archive, Icons.AutoMirrored.Filled.List),
)

/**
 * Renders the persistent bottom navigation bar with the four main tabs (Markets, Watchlist,
 * Alerts, Archive), highlighting the active destination and navigating on tap.
 *
 * @param navController Controller used to read the current route and switch tabs; the
 * MarketDetail route is treated as part of the Markets tab for selection purposes.
 */
@Composable
fun BottomNavBar(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Surface(color = Color.White) {
        Column {
            HorizontalDivider(color = TradingWindowCardBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 36.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomNavItems.forEach { item ->
                    val label = stringResource(item.labelRes)
                    val selected = currentRoute == item.screen.route ||
                        (item.screen == Screen.MarketList && currentRoute == Screen.MarketDetail.route)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(width = 32.dp, height = 3.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(TradingWindowAccentOrange)
                            )
                        } else {
                            Spacer(Modifier.height(3.dp))
                        }

                        Spacer(Modifier.height(5.dp))

                        Box(
                            modifier = Modifier
                                .size(width = 40.dp, height = 32.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(TradingWindowChipBackground)
                                .clickable {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(Screen.MarketList.route) {
                                            inclusive = item.screen == Screen.MarketList
                                        }
                                        launchSingleTop = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = label,
                                tint = if (selected) TradingWindowAccentBlue else TradingWindowTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private val TradingWindowAccentBlue = Color(0xFF102D96)
private val TradingWindowAccentOrange = Color(0xFFF5A021)
private val TradingWindowCardBorder = Color(0xFFE5E7EB)
private val TradingWindowChipBackground = Color(0xFFF3F4F6)
private val TradingWindowTextSecondary = Color(0xFF667085)
