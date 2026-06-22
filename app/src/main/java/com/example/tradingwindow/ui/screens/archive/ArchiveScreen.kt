// Vizuálny dizajn bol vytvorený s pomocou umelej inteligencie
package com.example.tradingwindow.ui.screens.archive

import android.app.Application
import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tradingwindow.R
import com.example.tradingwindow.domain.model.ArchivedMarket
import com.example.tradingwindow.ui.theme.TradingWindowAccentBlue
import com.example.tradingwindow.ui.theme.TradingWindowBrandBlue
import com.example.tradingwindow.ui.theme.TradingWindowHeaderSubtitle
import com.example.tradingwindow.ui.theme.TradingWindowNegative
import com.example.tradingwindow.ui.theme.TradingWindowNegativeContainer
import com.example.tradingwindow.ui.theme.TradingWindowPositive
import com.example.tradingwindow.ui.theme.TradingWindowScreenBackground
import com.example.tradingwindow.ui.theme.TradingWindowTextPrimary
import com.example.tradingwindow.ui.theme.TradingWindowTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Navigation entry point for the Archive tab; bridges the NavGraph to the archive screen composable. */
object ArchiveRoute {
    /**
     * Composable destination for the Archive route.
     *
     * @param onMarketClick Invoked with a market symbol when an archived row is tapped.
     */
    @Composable
    fun Content(onMarketClick: (String) -> Unit = {}) {
        ArchiveScreen(onMarketClick = onMarketClick)
    }
}

/**
 * Full-page composable for the Archive screen; lists markets saved for offline viewing with a
 * count, an empty state, and a clear-all action.
 *
 * @param onMarketClick Invoked with a market symbol when an archived row is tapped.
 */
@Composable
fun ArchiveScreen(onMarketClick: (String) -> Unit = {}) {
    val context = LocalContext.current
    val viewModel: ArchiveViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ArchiveViewModel(context.applicationContext as Application) as T
            }
        }
    )
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TradingWindowScreenBackground)
    ) {
        ArchiveHeader()

        ArchiveInfoBanner(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.archive_saved_markets),
                        color = TradingWindowTextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.archive_items_count, uiState.markets.size),
                        color = TradingWindowTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (uiState.markets.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.archive_empty),
                            color = TradingWindowTextSecondary,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                items(uiState.markets, key = { it.symbol }) { market ->
                    ArchiveRow(
                        market = market,
                        onClick = { onMarketClick(market.symbol) }
                    )
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.clearAll() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TradingWindowNegativeContainer,
                            contentColor = TradingWindowNegative
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.archive_clear_all),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TradingWindowNegative
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchiveHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .background(TradingWindowBrandBlue)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = stringResource(R.string.archive_title),
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.archive_header_subtitle),
                    color = TradingWindowHeaderSubtitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF0D3320)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(TradingWindowPositive)
                    )
                    Text(
                        text = stringResource(R.string.archive_offline_ok),
                        color = TradingWindowPositive,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchiveInfoBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFEEF2FF)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.archive_info_badge),
                color = TradingWindowAccentBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.archive_info_banner),
                color = TradingWindowAccentBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ArchiveRow(market: ArchivedMarket, onClick: () -> Unit) {
    val context = LocalContext.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(TradingWindowAccentBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = market.symbol.take(2).uppercase(Locale.getDefault()),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = market.name,
                    color = TradingWindowTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = market.symbol,
                    color = TradingWindowTextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${"%,.2f".format(market.price)}",
                    color = TradingWindowTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatArchiveDate(market.archivedAt, context),
                    color = TradingWindowTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private fun formatArchiveDate(timestamp: Long, context: Context): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val dayMs = 24 * 60 * 60 * 1000L
    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    return when {
        diff < dayMs -> context.getString(R.string.archive_date_today, timeStr)
        diff < 2 * dayMs -> context.getString(R.string.archive_date_yesterday, timeStr)
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}
