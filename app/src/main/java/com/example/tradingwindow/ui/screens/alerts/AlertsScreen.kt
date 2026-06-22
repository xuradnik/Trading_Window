// Vizuálny dizajn bol vytvorený s pomocou umelej inteligencie

package com.example.tradingwindow.ui.screens.alerts

import android.annotation.SuppressLint
import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tradingwindow.R
import com.example.tradingwindow.domain.model.AlertStatus
import com.example.tradingwindow.domain.model.Market
import com.example.tradingwindow.domain.model.PriceAlert
import com.example.tradingwindow.ui.theme.TradingWindowAccentBlue
import com.example.tradingwindow.ui.theme.TradingWindowAccentOrange
import com.example.tradingwindow.ui.theme.TradingWindowBrandBlue
import com.example.tradingwindow.ui.theme.TradingWindowCardBorder
import com.example.tradingwindow.ui.theme.TradingWindowChipBackground
import com.example.tradingwindow.ui.theme.TradingWindowHeaderSubtitle
import com.example.tradingwindow.ui.theme.TradingWindowNegative
import com.example.tradingwindow.ui.theme.TradingWindowPositive
import com.example.tradingwindow.ui.theme.TradingWindowPositiveContainer
import com.example.tradingwindow.ui.theme.TradingWindowScreenBackground
import com.example.tradingwindow.ui.theme.TradingWindowTextPrimary
import com.example.tradingwindow.ui.theme.TradingWindowTextSecondary
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.floor

@SuppressLint("InlinedApi")
private const val NotificationsPermission = Manifest.permission.POST_NOTIFICATIONS

/** Navigation entry point for the Alerts tab; bridges the NavGraph to the alerts screen composable. */
object AlertsRoute {
    @Composable
    fun Content(
        preselectedSymbol: String? = null,
        preselectedName: String? = null,
        preselectedPrice: Double? = null,
        preselectedType: String? = null
    ) {
        AlertsScreen(
            preselectedSymbol = preselectedSymbol,
            preselectedName = preselectedName,
            preselectedPrice = preselectedPrice,
            preselectedType = preselectedType
        )
    }
}

/**
 * Full-page composable for the Alerts screen; shows a form to create new price alerts
 * and a list of existing ones, handling notification permission requests inline.
 */
@Composable
fun AlertsScreen(
    preselectedSymbol: String? = null,
    preselectedName: String? = null,
    preselectedPrice: Double? = null,
    preselectedType: String? = null
) {
    val context = LocalContext.current
    val viewModel: AlertsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AlertsViewModel(context.applicationContext as Application) as T
            }
        }
    )
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendingAlertSave by rememberSaveable { mutableStateOf(false) }
    var permissionPromptShown by rememberSaveable { mutableStateOf(false) }
    val permissionDisabledMessage = stringResource(R.string.alerts_permission_disabled)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionPromptShown = true
        val shouldSaveAlert = pendingAlertSave
        pendingAlertSave = false
        if (shouldSaveAlert) viewModel.saveAlert()
        if (!granted) {
            scope.launch { snackbarHostState.showSnackbar(permissionDisabledMessage) }
        }
    }

    LaunchedEffect(preselectedSymbol, preselectedName, preselectedPrice, preselectedType) {
        viewModel.prefillSelection(
            symbol = preselectedSymbol,
            name = preselectedName,
            currentPrice = preselectedPrice,
            typeName = preselectedType
        )
    }

    LaunchedEffect(uiState.message) {
        val message = uiState.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    LaunchedEffect(uiState.alerts.size, permissionPromptShown) {
        if (uiState.alerts.isNotEmpty() &&
            !context.hasNotificationPermission() &&
            !permissionPromptShown
        ) {
            notificationPermissionLauncher.launch(NotificationsPermission)
        }
    }

    val selectableMarkets = buildList {
        uiState.selectedMarket?.let { add(it) }
        addAll(uiState.availableMarkets.filterNot { it.symbol == uiState.selectedMarket?.symbol })
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TradingWindowScreenBackground)
    ) {
        Column(Modifier.fillMaxSize()) {
            AlertsHeader()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    NewAlertCard(
                        uiState = uiState,
                        selectableMarkets = selectableMarkets,
                        onMarketSelected = viewModel::onMarketSelected,
                        onTargetPriceChange = viewModel::onTargetPriceChange,
                        onSave = {
                            if (context.hasNotificationPermission()) {
                                viewModel.saveAlert()
                            } else {
                                pendingAlertSave = true
                                notificationPermissionLauncher.launch(NotificationsPermission)
                            }
                        }
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.alerts_active_heading),
                        modifier = Modifier.padding(
                            start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp
                        ),
                        color = TradingWindowTextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (uiState.alerts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.alerts_empty),
                                color = TradingWindowTextSecondary,
                                fontSize = 15.sp
                            )
                        }
                    }
                } else {
                    items(uiState.alerts, key = { it.id }) { alert ->
                        AlertListItem(
                            alert = alert,
                            onDelete = { viewModel.deleteAlert(alert.id) }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun AlertsHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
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
                text = stringResource(R.string.alerts_title),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.alerts_header_subtitle),
                color = TradingWindowHeaderSubtitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun NewAlertCard(
    uiState: AlertsUiState,
    selectableMarkets: List<Market>,
    onMarketSelected: (String) -> Unit,
    onTargetPriceChange: (String) -> Unit,
    onSave: () -> Unit
) {
    var dropdownExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TradingWindowCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.alerts_new_alert_title),
                color = TradingWindowTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            // Asset selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.alerts_select_asset),
                    color = TradingWindowTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                if (uiState.isLoadingMarkets && selectableMarkets.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = TradingWindowAccentBlue
                        )
                        Text(
                            text = stringResource(R.string.alerts_loading_markets),
                            color = TradingWindowTextSecondary,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    Box(Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { dropdownExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            color = TradingWindowChipBackground,
                            border = BorderStroke(1.dp, TradingWindowCardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.selectedMarket
                                        ?.let { "${it.name} (${it.symbol})" }
                                        ?: stringResource(R.string.alerts_select_asset_placeholder),
                                    color = if (uiState.selectedMarket != null) {
                                        TradingWindowTextPrimary
                                    } else {
                                        TradingWindowTextSecondary
                                    },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = TradingWindowTextSecondary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            selectableMarkets.forEach { market ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${market.name} (${market.symbol})",
                                            color = TradingWindowTextPrimary,
                                            fontSize = 15.sp
                                        )
                                    },
                                    onClick = {
                                        onMarketSelected(market.symbol)
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Target price input
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.alerts_target_price_label),
                    color = TradingWindowTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = TradingWindowChipBackground,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.formError != null) TradingWindowNegative
                        else TradingWindowCardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.alerts_currency_prefix),
                            color = TradingWindowTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        BasicTextField(
                            value = uiState.targetPriceInput,
                            onValueChange = onTargetPriceChange,
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            cursorBrush = SolidColor(TradingWindowAccentBlue),
                            textStyle = TextStyle(
                                color = TradingWindowTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            decorationBox = { innerTextField ->
                                if (uiState.targetPriceInput.isBlank()) {
                                    Text(
                                        text = stringResource(R.string.alerts_target_price_placeholder),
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

                val hint = buildPriceHint(uiState.selectedMarket, uiState.targetPriceInput)
                when {
                    uiState.formError != null -> Text(
                        text = uiState.formError,
                        color = TradingWindowNegative,
                        fontSize = 13.sp
                    )
                    hint != null -> Text(
                        text = hint,
                        color = TradingWindowTextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            uiState.error?.let {
                Text(text = it, color = TradingWindowNegative, fontSize = 13.sp)
            }

            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !uiState.isSaving && uiState.selectedMarket != null,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TradingWindowAccentBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (uiState.isSaving) {
                        stringResource(R.string.alerts_saving_button)
                    } else {
                        stringResource(R.string.alerts_set_alert_button)
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AlertListItem(
    alert: PriceAlert,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(TradingWindowAccentBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = alert.symbol.take(2).uppercase(Locale.getDefault()),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(Modifier.weight(1f)) {
                Text(
                    text = "${alert.name} ${alert.symbol}",
                    color = TradingWindowTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(
                        R.string.alerts_item_target,
                        formatAlertPrice(alert.targetPrice)
                    ),
                    color = TradingWindowTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            AlertStatusBadge(status = alert.status)

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.alerts_delete),
                    tint = TradingWindowTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AlertStatusBadge(status: AlertStatus) {
    val (label, textColor, bgColor) = when (status) {
        AlertStatus.ACTIVE -> Triple(
            stringResource(R.string.alerts_status_active),
            TradingWindowPositive,
            TradingWindowPositiveContainer
        )
        AlertStatus.TRIGGERED -> Triple(
            stringResource(R.string.alerts_status_triggered),
            TradingWindowAccentOrange,
            Color(0xFFFEF3C7)
        )
        AlertStatus.DISMISSED -> Triple(
            stringResource(R.string.alerts_status_dismissed),
            TradingWindowTextSecondary,
            TradingWindowChipBackground
        )
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun buildPriceHint(market: Market?, targetInput: String): String? {
    market ?: return null
    val currentStr = "%,.2f".format(market.currentPrice)
    val target = targetInput.toDoubleOrNull()
    if (target == null || market.currentPrice == 0.0) {
        return stringResource(R.string.alerts_hint_current, currentStr)
    }
    val pct = (target - market.currentPrice) / market.currentPrice * 100.0
    val sign = if (pct >= 0) "+" else ""
    val pctStr = "$sign${"%.1f".format(pct)}%"
    return stringResource(R.string.alerts_hint_away, currentStr, pctStr)
}

private fun formatAlertPrice(price: Double): String =
    if (price == floor(price)) "%,.0f".format(price) else "%,.2f".format(price)

private fun Context.hasNotificationPermission(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
        this, Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
}
