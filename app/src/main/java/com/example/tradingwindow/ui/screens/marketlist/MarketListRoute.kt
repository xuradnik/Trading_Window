// Vizuálny dizajn bol vytvorený s pomocou umelej inteligencie
package com.example.tradingwindow.ui.screens.marketlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tradingwindow.R
import com.example.tradingwindow.domain.model.Market
import java.util.Locale

/** Navigation entry point for the Market List tab; bridges the NavGraph to the market list screen composable. */
object MarketListRoute {
    /**
     * Full-page composable for the Market List screen; renders the header, search field, type
     * filter pills, and the markets list with loading, error, and empty states.
     *
     * @param onMarketClick Invoked with a market symbol when a market row is tapped.
     * @param viewModel ViewModel backing the screen; defaults to a Compose-scoped instance.
     */
    @Composable
    fun Content(
        onMarketClick: (String) -> Unit,
        viewModel: MarketListViewModel = viewModel()
    ) {

        val uiState by viewModel.uiState.collectAsState()


        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(TradingWindowScreenBackground),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                MarketListHeader()
            }

            item {
                MarketSearchField(
                    value = viewModel.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MarketFilter.entries.forEach { filter ->
                        FilterPill(
                            text = stringResource(filter.labelRes()),
                            selected = viewModel.selectedFilter == filter,
                            onClick = { viewModel.onFilterChange(filter) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.market_list_heading),
                        color = TradingWindowTextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.market_list_change_heading),
                        color = TradingWindowTextSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            when (val state = uiState) {
                is MarketListUiState.Loading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TradingWindowAccentBlue)
                    }
                }

                is MarketListUiState.Error -> item {
                    MarketListMessageCard(
                        title = stringResource(R.string.market_list_error_title),
                        message = state.message,
                        actionLabel = stringResource(R.string.common_retry),
                        onAction = viewModel::loadMarkets
                    )
                }

                is MarketListUiState.Success -> {
                    if (state.markets.isEmpty()) {
                        item {
                            MarketListMessageCard(
                                title = stringResource(R.string.market_list_empty),
                                message = null,
                                actionLabel = null,
                                onAction = null
                            )
                        }
                    } else {
                        items(state.markets, key = { it.symbol }) { market ->
                            MarketListRow(
                                market = market,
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
private fun MarketListHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .background(TradingWindowBrandBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = stringResource(R.string.market_list_title),
                color = Color.White,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.market_list_subtitle),
                color = TradingWindowHeaderSubtitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun MarketSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TradingWindowCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = TradingWindowTextSecondary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(14.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                cursorBrush = SolidColor(TradingWindowAccentBlue),
                textStyle = TextStyle(
                    color = TradingWindowTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                ),
                decorationBox = { innerTextField ->
                    if (value.isBlank()) {
                        Text(
                            text = stringResource(R.string.market_list_search_placeholder),
                            color = TradingWindowTextSecondary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

//Filter button
@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = if (selected) TradingWindowAccentBlue else TradingWindowChipBackground,
        shape = RoundedCornerShape(18.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp),
            color = if (selected) Color.White else TradingWindowTextSecondary,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}


@Composable
private fun MarketListRow(market: Market, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MarketAvatar(symbol = market.symbol)

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = market.name,
                    color = TradingWindowTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = market.symbol,
                    color = TradingWindowTextSecondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = formatMarketPrice(market.currentPrice),
                    color = TradingWindowTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                MarketChangeBadge(changePercent = market.changePercent24h)
            }
        }
    }
}

@Composable
private fun MarketAvatar(symbol: String) {
    val letters = symbol.take(2).uppercase(Locale.getDefault())

    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(TradingWindowAccentBlue),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letters,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MarketChangeBadge(changePercent: Double) {
    val positive = changePercent >= 0
    Surface(
        color = if (positive) TradingWindowPositiveContainer else TradingWindowNegativeContainer,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = formatMarketChange(changePercent),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            color = if (positive) TradingWindowPositive else TradingWindowNegative,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MarketListMessageCard(
    title: String,
    message: String?,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = TradingWindowTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            if (!message.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = message,
                    color = TradingWindowTextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = TradingWindowAccentBlue)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(actionLabel)
                }
            }
        }
    }
}

private fun MarketFilter.labelRes(): Int = when (this) {
    MarketFilter.ALL -> R.string.market_filter_all
    MarketFilter.ETF -> R.string.market_filter_etf
    MarketFilter.CRYPTO -> R.string.market_filter_crypto
}

private fun formatMarketPrice(value: Double): String =
    String.format(Locale.US, "$%,.2f", value)

private fun formatMarketChange(value: Double): String =
    String.format(Locale.US, "%+.2f%%", value)

private val TradingWindowScreenBackground = Color(0xFFF9FAFC)
private val TradingWindowBrandBlue = Color(0xFF031A6E)
private val TradingWindowAccentBlue = Color(0xFF102D96)
private val TradingWindowHeaderSubtitle = Color(0xFFC7D2FE)
private val TradingWindowTextPrimary = Color(0xFF111827)
private val TradingWindowTextSecondary = Color(0xFF667085)
private val TradingWindowChipBackground = Color(0xFFF3F4F6)
private val TradingWindowCardBorder = Color(0xFFE5E7EB)
private val TradingWindowPositive = Color(0xFF22C55E)
private val TradingWindowPositiveContainer = Color(0xFFDFF7E7)
private val TradingWindowNegative = Color(0xFFEF4444)
private val TradingWindowNegativeContainer = Color(0xFFFEE2E2)
