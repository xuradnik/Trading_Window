package com.example.tradingwindow.data.local

import androidx.room.TypeConverter
import com.example.tradingwindow.domain.model.AlertDirection
import com.example.tradingwindow.domain.model.AlertStatus
import com.example.tradingwindow.domain.model.MarketType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room [androidx.room.TypeConverter] holder for the TradingWindow database.
 * Bridges types Room cannot persist natively: serializes `List<Float>` chart points to JSON
 * and maps the domain enums ([MarketType], [AlertStatus], [AlertDirection]) to and from their names.
 */
class DatabaseConverters {
    private val gson = Gson()

    // Convert List<Float> to JSON string and vice versa for Room database storage from imports com.google.gson.Gson
    @TypeConverter
    fun fromFloatList(value: List<Float>): String = gson.toJson(value)

    // Convert JSON string back to List<Float>, handling potential parsing errors gracefully, from imports com.google.gson.reflect.TypeToken
    @TypeConverter
    fun toFloatList(value: String): List<Float> {
        return try {
            val type = object : TypeToken<List<Float>>() {}.type
            gson.fromJson<List<Float>>(value, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Convert MarketType enum to its name string for database storage
    @TypeConverter
    fun fromMarketType(value: MarketType): String = value.name

    // Convert string back to MarketType enum, defaulting to crypto if parsing fails
    @TypeConverter
    fun toMarketType(value: String): MarketType =
        runCatching { MarketType.valueOf(value) }.getOrDefault(MarketType.CRYPTO)

    // Convert AlertStatus enum to its name string for database storage
    @TypeConverter
    fun fromAlertStatus(value: AlertStatus): String = value.name

    // Convert string back to AlertStatus enum, defaulting to active if parsing fails
    @TypeConverter
    fun toAlertStatus(value: String): AlertStatus =
        runCatching { AlertStatus.valueOf(value) }.getOrDefault(AlertStatus.ACTIVE)

    // Convert AlertDirection enum to its name string for database storage
    @TypeConverter
    fun fromAlertDirection(value: AlertDirection): String = value.name

    // Convert string back to AlertDirection enum, defaulting to ABOVE_OR_EQUAL if parsing fails
    @TypeConverter
    fun toAlertDirection(value: String): AlertDirection =
        runCatching { AlertDirection.valueOf(value) }.getOrDefault(AlertDirection.ABOVE_OR_EQUAL)
}
