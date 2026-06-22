package com.example.tradingwindow.data.repository

import com.example.tradingwindow.data.remote.CoinGeckoApiService
import com.example.tradingwindow.data.remote.RetrofitClient
import com.example.tradingwindow.data.remote.dto.CoinGeckoDetailDto
import com.example.tradingwindow.data.remote.dto.CoinGeckoMarketDto
import com.example.tradingwindow.domain.model.Market
import com.example.tradingwindow.domain.model.MarketDetail
import com.example.tradingwindow.domain.model.MarketType
import retrofit2.HttpException
import java.io.IOException

/**
 * Repository for live market data fetched from the CoinGecko API via [CoinGeckoApiService].
 * Maps DTOs to domain models, applies a short-lived in-memory cache (with stale fallback on
 * network errors) and supplies mock data for ETFs and unknown symbols not covered by the free API.
 *
 * @property apiService Retrofit service used for remote calls; overridable for testing.
 */
class MarketRepository(
    private val apiService: CoinGeckoApiService = RetrofitClient.apiService
) {
    // remembers the fetched markets data
    companion object {
        private const val CACHE_TTL_MS = 60_000L

        private val cacheLock = Any()
        private var marketsCache: CacheEntry<List<Market>>? = null
        private val detailCache = mutableMapOf<String, CacheEntry<MarketDetail>>()
        private val chartCache = mutableMapOf<ChartCacheKey, CacheEntry<List<Float>>>()

        internal fun clearCacheForTests() {
            synchronized(cacheLock) {
                marketsCache = null
                detailCache.clear()
                chartCache.clear()
            }
        }
    }

    private data class CacheEntry<T>(
        val value: T,
        val storedAtMs: Long = System.currentTimeMillis()
    )

    private data class ChartCacheKey(
        val symbol: String,
        val days: Int
    )

    // ETF data are faked since coingecko does not provide it in FREE API
    private val mockEtfs = listOf(
        Market("VOO",   "Vanguard S&P 500", 484.20,  0.42, MarketType.ETF),
        Market("IMSCI", "iShares MSCI",     102.34,  0.67, MarketType.ETF)
    )

    private val mockEtfDetails = mapOf(
        "VOO" to MarketDetail(
            symbol = "VOO", name = "Vanguard S&P 500",
            currentPrice = 484.20, priceChange24h = 2.03, priceChangePercent24h = 0.42,
            high24h = 486.10, low24h = 481.50, volume24h = 3_200_000_000.0, marketCap = 450_000_000_000.0,
            type = MarketType.ETF
        ),
        "IMSCI" to MarketDetail(
            symbol = "IMSCI", name = "iShares MSCI",
            currentPrice = 102.34, priceChange24h = 0.68, priceChangePercent24h = 0.67,
            high24h = 103.10, low24h = 101.80, volume24h = 890_000_000.0, marketCap = 85_000_000_000.0,
            type = MarketType.ETF
        )
    )

    /**
     * Maps a supported ticker symbol to its CoinGecko coin id.
     *
     * @param symbol ticker symbol (case-insensitive).
     * @return the CoinGecko id, or null if the symbol is not a supported crypto.
     */
    fun symbolToGeckoId(symbol: String): String? = when (symbol.uppercase()) {
        "BTC" -> "bitcoin"
        "ETH" -> "ethereum"
        "SOL" -> "solana"
        else  -> null
    }

    /**
     * Returns the full market list (remote cryptos plus mock ETFs), served from cache when fresh
     * and otherwise fetched remotely; falls back to stale cache if the request fails.
     *
     * @return the combined list of markets.
     */
    // returns cached markets if it's fresh, otherwise tries to fetch from remote
    suspend fun getMarkets(): List<Market> {
        freshMarketsCache()?.let { return it }

        return loadWithCache(
            cachedValue = staleMarketsCache(),
            requestLabel = "markets",
            remote = {
                apiService.getMarkets()
                    .map { dto -> dto.toMarket() }
                    .plus(mockEtfs)
            },
            onSuccess = { fetchedMarkets ->
                synchronized(cacheLock) {
                    marketsCache = CacheEntry(fetchedMarkets)
                }
            }
        )
    }

    /**
     * Returns detailed data for a single market, served from cache when fresh and otherwise fetched
     * remotely; returns mock detail for ETFs and falls back to stale cache if the request fails.
     *
     * @param symbol ticker symbol of the market (case-insensitive).
     * @return the market detail.
     * @throws IllegalStateException if the symbol is unknown or data is unavailable.
     */
    // returns cached market detail if it's fresh, otherwise tries to fetch from remote
    suspend fun getMarketDetail(symbol: String): MarketDetail {
        val normalizedSymbol = symbol.uppercase()
        val geckoId = symbolToGeckoId(normalizedSymbol)
            ?: return mockEtfDetails[normalizedSymbol]
            ?: throw IllegalStateException("Unknown symbol: $symbol")

        freshDetailCache(normalizedSymbol)?.let { return it }

        return loadWithCache(
            cachedValue = staleDetailCache(normalizedSymbol),
            requestLabel = "market data",
            remote = {
                val dto = apiService.getMarketDetail(id = geckoId).firstOrNull()
                    ?: throw IllegalStateException("Market data is currently unavailable.")
                dto.toMarketDetail()
            },
            onSuccess = { detail ->
                synchronized(cacheLock) {
                    detailCache[normalizedSymbol] = CacheEntry(detail)
                }
            }
        )
    }

    /**
     * Returns the price chart series for a market over the given period, served from cache when
     * fresh and otherwise fetched remotely; generates mock data for unsupported symbols and falls
     * back to stale cache if the request fails.
     *
     * @param symbol ticker symbol of the market (case-insensitive).
     * @param days number of days of history requested.
     * @return the list of chart price points.
     */
    // returns cached chart points if they're fresh, otherwise tries to fetch from remote
    suspend fun getChartPoints(symbol: String, days: Int): List<Float> {
        val normalizedSymbol = symbol.uppercase()
        val chartKey = ChartCacheKey(normalizedSymbol, days)

        freshChartCache(chartKey)?.let { return it }

        val geckoId = symbolToGeckoId(normalizedSymbol)
        if (geckoId == null) {
            return staleChartCache(chartKey) ?: generateMockChartData(days).also { points ->
                synchronized(cacheLock) {
                    chartCache[chartKey] = CacheEntry(points)
                }
            }
        }

        return loadWithCache(
            cachedValue = staleChartCache(chartKey),
            requestLabel = "chart data",
            remote = {
                val points = apiService.getMarketChart(id = geckoId, days = days)
                    .prices
                    .mapNotNull { point -> point.getOrNull(1)?.toFloat() }
                    .filter { point -> point.isFinite() }

                if (points.size < 2) {
                    throw IllegalStateException("Chart data is currently unavailable.")
                }

                points
            },
            onSuccess = { points ->
                synchronized(cacheLock) {
                    chartCache[chartKey] = CacheEntry(points)
                }
            }
        )
    }

    private fun generateMockChartData(days: Int): List<Float> {
        val points = (days * 24).coerceIn(24, 365)
        var price = 484.20f
        return List(points) {
            price += (Math.random() * 4 - 2).toFloat()
            price.coerceAtLeast(1f)
        }
    }

    //
    private suspend inline fun <T> loadWithCache(
        cachedValue: T?,
        requestLabel: String,
        crossinline remote: suspend () -> T,
        crossinline onSuccess: (T) -> Unit
    ): T {
        return try {
            remote().also(onSuccess) // returns the fetched value if successful
        } catch (error: Exception) {
            cachedValue?.let { return it }
            throw error.toUserFacingException(requestLabel)
        }
    }


    private fun freshMarketsCache(): List<Market>? = synchronized(cacheLock) {
        freshCacheValue(marketsCache)
    }

    private fun staleMarketsCache(): List<Market>? = synchronized(cacheLock) {
        marketsCache?.value
    }


    private fun freshDetailCache(symbol: String): MarketDetail? = synchronized(cacheLock) {
        freshCacheValue(detailCache[symbol])
    }

    private fun staleDetailCache(symbol: String): MarketDetail? = synchronized(cacheLock) {
        detailCache[symbol]?.value
    }

    private fun freshChartCache(key: ChartCacheKey): List<Float>? = synchronized(cacheLock) {
        freshCacheValue(chartCache[key])
    }

    private fun staleChartCache(key: ChartCacheKey): List<Float>? = synchronized(cacheLock) {
        chartCache[key]?.value
    }

    // calculates if the cached value is still fresh
    private fun <T> freshCacheValue(entry: CacheEntry<T>?): T? {
        val nowMs = System.currentTimeMillis()
        return entry?.takeIf { nowMs - it.storedAtMs <= CACHE_TTL_MS }?.value
    }

    // handles different types of exceptions and converts them into user messages
    private fun Throwable.toUserFacingException(requestLabel: String): IllegalStateException = when (this) {
        is IllegalStateException -> this
        is HttpException -> when (code()) {
            429 -> IllegalStateException(
                "CoinGecko is rate limiting requests right now. Please wait a moment and try again.",
                this
            )
            else -> IllegalStateException("Could not load $requestLabel from the server.", this)
        }
        is IOException -> IllegalStateException(
            "Please check your internet connection and try again.",
            this
        )
        else -> IllegalStateException("Could not load $requestLabel.", this)
    }

    // converts the API response into working model
    private fun CoinGeckoMarketDto.toMarket(): Market = Market(
        symbol = symbol.uppercase(),
        name = name,
        currentPrice = currentPrice,
        changePercent24h = priceChangePercentage24h,
        type = MarketType.CRYPTO
    )

    // converts the API response into working model
    private fun CoinGeckoDetailDto.toMarketDetail(): MarketDetail = MarketDetail(
        symbol = symbol.uppercase(),
        name = name,
        currentPrice = currentPrice,
        priceChange24h = priceChange24h,
        priceChangePercent24h = priceChangePercentage24h,
        high24h = high24h,
        low24h = low24h,
        volume24h = totalVolume,
        marketCap = marketCap,
        type = MarketType.CRYPTO
    )
}
