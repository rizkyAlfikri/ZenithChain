package com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.dto

import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for exchange rate data from CoinGecko API.
 *
 * Maps to response from: GET /exchange_rates
 * Example: https://api.coingecko.com/api/v3/exchange_rates
 *
 * The API returns rates for both cryptocurrencies and fiat currencies.
 * This DTO captures all data, but filtering for crypto-only happens at the repository layer.
 */
@Serializable
data class ExchangeRatesResponseDto(
    @SerialName("rates")
    val rates: Map<String, RateInfoDto>
)

/**
 * Individual rate information for a single currency.
 *
 * @property name Full name of the currency
 * @property unit Currency symbol or unit
 * @property value Exchange rate value relative to Bitcoin (BTC = 1)
 * @property type Type of currency: "crypto" or "fiat"
 */

@Serializable
data class RateInfoDto(
    @SerialName("name")
    val name: String,

    @SerialName("unit")
    val unit: String,

    @SerialName("value")
    val value: Double,

    @SerialName("type")
    val type: String
)

/**
 * Extension function to convert DTO to domain model.
 *
 * @param currencyId The currency identifier from the map key
 * @return ExchangeRate domain model
 */
fun RateInfoDto.toDomain(currencyId: String): ExchangeRate {
    return ExchangeRate(
        currencyId = currencyId,
        name = name,
        unit = unit,
        value = value,
        type = type
    )
}

/**
 * Extension function to convert response DTO to list of domain models.
 * Automatically filters out non-crypto currencies (type != "crypto").
 *
 * @return List of ExchangeRate domain models (crypto only)
 */
fun ExchangeRatesResponseDto.toDomain(): List<ExchangeRate> {
    return rates
        .filter { (_, rateInfo) -> rateInfo.type == "crypto" } // Filter crypto only
        .map { (currencyId, rateInfo) ->
            rateInfo.toDomain(currencyId)
        }
}
