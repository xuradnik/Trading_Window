// Vizuálny dizajn bol vytvorený s pomocou umelej inteligencie
package com.example.tradingwindow.ui.screens.marketdetail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tradingwindow.R
import com.example.tradingwindow.domain.model.ArchivedMarket
import com.example.tradingwindow.domain.model.Market
import com.example.tradingwindow.domain.model.MarketDetail
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/** Navigation entry point for the Market Detail destination; bridges the NavGraph to the detail screen composable. */
object MarketDetailRoute {
    /**
     * Composable destination for the Market Detail route.
     *
     * @param symbol Symbol of the market to display.
     * @param onBack Invoked when the back button is pressed.
     * @param onAddToWatchlist Invoked with the [Market] when the user adds it to the watchlist.
     * @param onSetAlert Invoked with the [MarketDetail] when the user opens alert creation.
     * @param onArchiveMarket Invoked with the [ArchivedMarket] when the user archives it.
     */
    @Composable
    fun Content(
        symbol: String,
        onBack: () -> Unit,
        onAddToWatchlist: (Market) -> Unit = {},
        onSetAlert: (MarketDetail) -> Unit = {},
        onArchiveMarket: (ArchivedMarket) -> Unit = {}
    ) {
        MarketDetailScreen(
            symbol = symbol,
            onBack = onBack,
            onAddToWatchlist = onAddToWatchlist,
            onSetAlert = onSetAlert,
            onArchiveMarket = onArchiveMarket
        )
    }
}

/**
 * Full-page composable for the Market Detail screen; renders the hero header, price chart with a
 * time-range selector, a stats grid, and action buttons (watchlist / alert / archive), with loading
 * and error states. Shows confirmation snackbars for watchlist and archive actions.
 *
 * @param symbol Symbol of the market to display.
 * @param onBack Invoked when the back button is pressed.
 * @param onAddToWatchlist Invoked with the [Market] when the user adds it to the watchlist.
 * @param onSetAlert Invoked with the [MarketDetail] when the user opens alert creation.
 * @param onArchiveMarket Invoked with the [ArchivedMarket] when the user archives it.
 */
@Composable
fun MarketDetailScreen(
    symbol: String,
    onBack: () -> Unit,
    onAddToWatchlist: (Market) -> Unit = {},
    onSetAlert: (MarketDetail) -> Unit = {},
    onArchiveMarket: (ArchivedMarket) -> Unit = {}
) {
    val viewModel: MarketDetailViewModel = viewModel(
        key = symbol,
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MarketDetailViewModel(symbol = symbol) as T
            }
        }
    )
    val state by viewModel.uiState.collectAsState()
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val watchlistSnackbarMessage = stringResource(R.string.market_detail_watchlist_message, symbol)
    val archiveSnackbarMessage = stringResource(R.string.market_detail_archive_message, symbol)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TradingWindowScreenBackground)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                DetailHeroHeader(
                    detail = state.detail,
                    fallbackSymbol = symbol,
                    onBack = onBack
                )
            }

            when {
                state.isLoading && state.detail == null -> item {
                    LoadingBlock()
                }

                state.error != null && state.detail == null -> item {
                    MessageCard(
                        title = stringResource(R.string.market_detail_load_error),
                        message = state.error.orEmpty()
                    )
                }

                else -> {
                    item {
                        PriceChartCard(
                            points = state.chartPoints,
                            isLoading = state.isChartLoading,
                            errorMessage = state.chartError,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                        )
                    }

                    item {
                        TimeRangeSelector(
                            selectedRange = state.selectedRange,
                            onRangeSelected = viewModel::onRangeSelected,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }

                    state.detail?.let { detail ->
                        item {
                            StatsGrid(
                                detail = detail,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }

                        item {
                            ActionButtonsSection(
                                detail = detail,
                                chartPoints = state.chartPoints,
                                onAddToWatchlist = {
                                    onAddToWatchlist(
                                        Market(
                                            detail.symbol,
                                            detail.name,
                                            detail.currentPrice,
                                            detail.priceChangePercent24h,
                                            detail.type
                                        )
                                    )
                                    scope.launch {
                                        snackbarHost.showSnackbar(watchlistSnackbarMessage)
                                    }
                                },
                                onSetAlert = { onSetAlert(detail) },
                                onArchive = {
                                    onArchiveMarket(
                                        ArchivedMarket(
                                            symbol = detail.symbol,
                                            name = detail.name,
                                            price = detail.currentPrice,
                                            changePercent24h = detail.priceChangePercent24h,
                                            high24h = detail.high24h,
                                            low24h = detail.low24h,
                                            volume24h = detail.volume24h,
                                            marketCap = detail.marketCap,
                                            chartPoints = state.chartPoints,
                                            type = detail.type,
                                            archivedAt = System.currentTimeMillis()
                                        )
                                    )
                                    scope.launch {
                                        snackbarHost.showSnackbar(archiveSnackbarMessage)
                                    }
                                },
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun DetailHeroHeader(
    detail: MarketDetail?,
    fallbackSymbol: String,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(TradingWindowBrandBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.common_back),
                    tint = Color.White
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = detail?.name ?: fallbackSymbol,
                        color = Color.White,
                        fontSize = 32.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(
                            R.string.market_detail_symbol_pair,
                            detail?.symbol ?: fallbackSymbol.uppercase(Locale.getDefault())
                        ),
                        color = Color(0xFFB3C7F2),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = detail?.let { formatCurrency(it.currentPrice) } ?: "--",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(12.dp))
                    detail?.let {
                        PriceChangeBadge(
                            amountChange = it.priceChange24h,
                            percentChange = it.priceChangePercent24h
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceChangeBadge(
    amountChange: Double,
    percentChange: Double
) {
    Surface(
        color = TradingWindowBadgeBlue,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = "${formatSignedCurrency(amountChange)}  ${formatSignedPercent(percentChange)}",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = TradingWindowPositive,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PriceChartCard(
    points: List<Float>,
    isLoading: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Text(
                text = stringResource(R.string.market_detail_chart_title),
                color = TradingWindowTextSecondary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(18.dp))

            when {
                isLoading && points.size < 2 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TradingWindowAccentBlue)
                    }
                }

                points.size < 2 -> {
                    MessageCard(
                        title = stringResource(R.string.market_detail_chart_unavailable),
                        message = errorMessage,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                else -> {
                    BarPriceChart(
                        points = points,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                }
            }
        }
    }
}

/**
 * Custom bar chart for the price history. Downsamples [points] into at most ~20 bars, scales them
 * to the available height, and draws a highlighted horizontal marker line plus a dot at the latest
 * value. Renders nothing when fewer than two bars are available.
 *
 * @param points Price points to plot, oldest to newest.
 * @param modifier Modifier applied to the drawing [androidx.compose.foundation.Canvas].
 */
@Composable
private fun BarPriceChart(
    points: List<Float>,
    modifier: Modifier = Modifier
) {
    val bars = remember(points) { collapsePoints(points) }

    Canvas(modifier = modifier) {
        if (bars.size < 2) return@Canvas

        val min = bars.minOrNull() ?: return@Canvas
        val max = bars.maxOrNull() ?: return@Canvas
        val range = (max - min).takeIf { it > 0f } ?: 1f
        val chartHeight = size.height
        val barCount = bars.size
        val spacing = size.width * 0.018f
        val barWidth = ((size.width - spacing * (barCount - 1)) / barCount).coerceAtLeast(8.dp.toPx())

        fun yOf(value: Float): Float {
            val normalized = (value - min) / range
            return chartHeight - normalized * (chartHeight * 0.78f)
        }

        bars.forEachIndexed { index, value ->
            val left = index * (barWidth + spacing) // x position
            val top = yOf(value)                    // y position
            drawRoundRect(
                color = TradingWindowChartBar,
                topLeft = Offset(left, top),
                size = Size(barWidth, chartHeight - top),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }

        val markerY = yOf(bars.last())
        val markerX = (barCount - 1) * (barWidth + spacing) + barWidth / 2f

        drawLine(
            color = TradingWindowAccentOrange,
            start = Offset(0f, markerY),
            end = Offset(size.width, markerY),
            strokeWidth = 4.dp.toPx()
        )
        drawCircle(
            color = TradingWindowAccentOrange,
            radius = 9.dp.toPx(),
            center = Offset(markerX, markerY)
        )
    }
}

@Composable
private fun TimeRangeSelector(
    selectedRange: TimeRange,
    onRangeSelected: (TimeRange) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TimeRange.entries.forEach { range ->
            val selected = range == selectedRange
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onRangeSelected(range) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) TradingWindowAccentBlue else TradingWindowChipBackground
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(range.labelRes),
                        color = if (selected) Color.White else TradingWindowTextSecondary,
                        fontSize = 18.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsGrid(
    detail: MarketDetail,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                label = stringResource(R.string.market_detail_high),
                value = formatCurrency(detail.high24h),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = stringResource(R.string.market_detail_low),
                value = formatCurrency(detail.low24h),
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                label = stringResource(R.string.market_detail_volume),
                value = formatLargeNumber(detail.volume24h),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = stringResource(R.string.market_detail_market_cap),
                value = formatLargeNumber(detail.marketCap),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = label,
                color = TradingWindowTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                color = TradingWindowTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ActionButtonsSection(
    detail: MarketDetail,
    chartPoints: List<Float>,
    onAddToWatchlist: () -> Unit,
    onSetAlert: () -> Unit,
    onArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onAddToWatchlist,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TradingWindowAccentBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = stringResource(R.string.market_detail_watchlist_button),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = onSetAlert,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TradingWindowAccentOrange,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = stringResource(R.string.market_detail_set_alert_button),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = onArchive,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TradingWindowChipBackground,
                contentColor = TradingWindowTextSecondary
            )
        ) {
            Text(
                text = stringResource(R.string.market_detail_archive_button),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LoadingBlock() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = TradingWindowAccentBlue)
    }
}

@Composable
private fun MessageCard(
    title: String,
    message: String?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, TradingWindowCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = TradingWindowTextPrimary,
                fontSize = 17.sp,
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
        }
    }
}

// Collapses a list of price points into at most 20
private fun collapsePoints(points: List<Float>, targetBars: Int = 20): List<Float> {
    if (points.size <= targetBars) return points    // no need to colapse
    val step = points.size.toFloat() / targetBars // how many points for one bar
    return List(targetBars) { index ->
        val start = (index * step).toInt().coerceAtMost(points.lastIndex)
        val rawEnd = ((index + 1) * step).toInt().coerceAtMost(points.size)
        val endExclusive = rawEnd.coerceAtLeast(start + 1)
        val slice = points.subList(start, endExclusive)
        slice.average().toFloat()
    }
}

private fun formatCurrency(value: Double): String =
    String.format(Locale.US, "$%,.2f", value)

private fun formatSignedCurrency(value: Double): String {
    val amount = String.format(Locale.US, "$%,.2f", abs(value))
    return if (value >= 0) "+$amount" else "-$amount"
}

private fun formatSignedPercent(value: Double): String =
    String.format(Locale.US, "%+.2f%%", value)

private fun formatLargeNumber(value: Double): String = when {
    abs(value) >= 1_000_000_000_000.0 -> String.format(Locale.US, "%.2fT", value / 1_000_000_000_000.0)
    abs(value) >= 1_000_000_000.0 -> String.format(Locale.US, "%.2fB", value / 1_000_000_000.0)
    abs(value) >= 1_000_000.0 -> String.format(Locale.US, "%.2fM", value / 1_000_000.0)
    else -> String.format(Locale.US, "%,.0f", value)
}.let { "$$it" }

private val TradingWindowScreenBackground = Color(0xFFF9FAFC)
private val TradingWindowBrandBlue = Color(0xFF031A6E)
private val TradingWindowAccentBlue = Color(0xFF102D96)
private val TradingWindowAccentOrange = Color(0xFFF5A021)
private val TradingWindowBadgeBlue = Color(0xFF0E4C78)
private val TradingWindowCardBorder = Color(0xFFE5E7EB)
private val TradingWindowChartBar = Color(0xFF8293CA)
private val TradingWindowChipBackground = Color(0xFFF3F4F6)
private val TradingWindowPositive = Color(0xFF22C55E)
private val TradingWindowTextPrimary = Color(0xFF111827)
private val TradingWindowTextSecondary = Color(0xFF667085)
