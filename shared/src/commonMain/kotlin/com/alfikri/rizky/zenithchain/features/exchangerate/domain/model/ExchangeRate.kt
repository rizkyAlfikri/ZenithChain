package com.alfikri.rizky.zenithchain.features.exchangerate.domain.model

/**
 * Domain model representing a cryptocurrency exchange rate.
 *
 * This model represents the exchange rate of a cryptocurrency relative to Bitcoin (BTC).
 * For example, if currencyId is "ETH", the value represents how many BTC equals 1 ETH.
 *
 * Data sourced from CoinGecko /exchange_rates API endpoint.
 * Only cryptocurrency rates are included (type == "crypto"), fiat currencies are filtered out.
 *
 * @property currencyId Unique identifier for the currency (e.g., "btc", "eth", "usdt")
 * @property name Full name of the currency (e.g., "Bitcoin", "Ethereum")
 * @property unit Currency symbol or unit (e.g., "BTC", "ETH")
 * @property value Exchange rate value relative to Bitcoin (BTC = 1)
 * @property type Type of currency, always "crypto" for this domain model
 */
data class ExchangeRate(
    val currencyId: String,
    val name: String,
    val unit: String,
    val value: Double,
    val type: String
)
