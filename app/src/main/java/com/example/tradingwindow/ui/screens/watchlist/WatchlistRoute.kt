// Vizuálny dizajn bol vytvorený s pomocou umelej inteligencie

package com.example.tradingwindow.ui.screens.watchlist

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tradingwindow.R
import com.example.tradingwindow.domain.model.Market
import com.example.tradingwindow.domain.model.MarketType

/** Navigation entry point for the Watchlist tab; bridges the NavGraph to the watchlist screen composable. */
object WatchlistRoute {
    /**
     * Full-page composable for the Watchlist screen; renders a title bar with the item count and,
     * depending on state, a loading indicator, an error message, an empty state, or the list of
     * watchlisted markets.
     *
     * @param onMarketClick Invoked with a market symbol when a watchlist row is tapped.
     */
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Content(onMarketClick: (String) -> Unit) {
        val context = LocalContext.current
        val viewModel: WatchlistViewModel = viewModel(
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WatchlistViewModel(context.applicationContext as Application) as T
                }
            }
        )
        val uiState by viewModel.uiState.collectAsState()

        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.watchlist_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.watchlist_subtitle, uiState.markets.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
            )

            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.error != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.watchlist_error_title))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = uiState.error ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                uiState.markets.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            stringResource(R.string.watchlist_empty),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        items(uiState.markets) { market ->
                            WatchlistRow(
                                market = market,
                                onRemove = { viewModel.removeFromWatchlist(market.symbol) },
                                onClick = { onMarketClick(market.symbol) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchlistRow(
    market: Market,
    onRemove: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val changeColor = if (market.changePercent24h >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
    val prefix = if (market.changePercent24h >= 0) "+" else ""

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = market.symbol.take(2),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column {
                Text(
                    text = "${market.symbol} — ${market.name}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(
                        if (market.type == MarketType.ETF) {
                            R.string.market_type_etf
                        } else {
                            R.string.market_type_crypto
                        }
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$${"%,.2f".format(market.currentPrice)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "$prefix${"%.2f".format(market.changePercent24h)}%",
                style = MaterialTheme.typography.labelSmall,
                color = changeColor
            )
        }

        Spacer(Modifier.width(4.dp))

        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .padding(end = 4.dp)
                .size(36.dp)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = stringResource(R.string.watchlist_remove),
                modifier = Modifier.size(20.dp)
            )
        }
    }

    HorizontalDivider()
}
