
package com.example.tradingwindow.ui.screens.marketdetail

import com.example.tradingwindow.R
import com.example.tradingwindow.domain.model.MarketDetail

// separated class because the mMarketDetailUiState can be loaded before the chart points, so we can show the market detail info while the chart is loading
/**
 * Immutable UI state for the Market Detail screen. Detail and chart load independently so the
 * header/stats can render while the chart is still loading or has failed.
 *
 * @property isLoading True while the market detail payload is being fetched.
 * @property isChartLoading True while the chart points are being fetched.
 * @property detail Loaded market detail, or null until it arrives.
 * @property chartPoints Price points backing the chart for the selected range.
 * @property selectedRange Time range currently selected for the chart.
 * @property error Error message for the detail load, or null.
 * @property chartError Error message for the chart load, or null.
 */
data class MarketDetailUiState(
    val isLoading: Boolean = true,
    val isChartLoading: Boolean = true,
    val detail: MarketDetail? = null,
    val chartPoints: List<Float> = emptyList(),
    val selectedRange: TimeRange = TimeRange.ONE_DAY,
    val error: String? = null,
    val chartError: String? = null
)

/**
 * Selectable chart time range. Each entry carries its display label and the number of days of
 * history to request.
 *
 * @property labelRes String resource for the range's button label.
 * @property days Number of days of price history the range covers.
 */
enum class TimeRange(val labelRes: Int, val days: Int) {
    ONE_DAY(R.string.time_range_one_day, 1),
    ONE_WEEK(R.string.time_range_one_week, 7),
    ONE_MONTH(R.string.time_range_one_month, 30),
    ONE_YEAR(R.string.time_range_one_year, 365)
}
