package com.alfikri.rizky.zenithchain.features.home.presentation

import com.alfikri.rizky.zenithchain.core.presentation.BaseViewModel
import com.alfikri.rizky.zenithchain.core.util.Closeable
import com.alfikri.rizky.zenithchain.core.util.DataFreshness
import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.core.util.wrap
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.usecase.GetExchangeRatesUseCase
import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket
import com.alfikri.rizky.zenithchain.features.markets.domain.usecase.GetCryptoMarketsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

enum class SortType {
    NAME_ASC,
    NAME_DESC,
    MARKET_CAP_RANK_ASC,
    MARKET_CAP_RANK_DESC,
}

enum class CryptoViewMode {
    LIST, GRID
}

data class ExchangeRateUiState(
    val exchangeRates: List<ExchangeRateModel> = emptyList(),
    val selectedAsset: SelectedCrypto = SelectedCrypto("btc", 1.0, 1),
    val sortType: SortType = SortType.MARKET_CAP_RANK_ASC,
    val viewMode: CryptoViewMode = CryptoViewMode.LIST,
    val filteredCryptoIds: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastUpdateTimestamp: Long = 0L,
    val dataFreshnessMessage: String = "No data available",
) {
    companion object {
        fun empty(): ExchangeRateUiState = ExchangeRateUiState()
    }
}

data class ExchangeRateModel(
    val currencyId: String,
    val name: String,
    val unit: String,
    val value: Double,
    val displayValue: Double,
    val type: String,
    val icon: String?,
    val marketCapRank: Int,
    val priceChangePercentage24h: Double?,
    val currentPrice: Double?,
)

data class SelectedCrypto(
    val currencyId: String,
    val value: Double,
    val amount: Int,
)

class MainViewModel(
    private val getCryptoMarketsUseCase: GetCryptoMarketsUseCase,
    private val getExchangeRatesUseCase: GetExchangeRatesUseCase
) : BaseViewModel() {

    private val _uiExchangeRateState = MutableStateFlow(ExchangeRateUiState())
    val uiExchangeRateState: StateFlow<ExchangeRateUiState> get() = _uiExchangeRateState

    // Store raw exchange rate models (without display value calculation)
    private var rawExchangeRateModels: List<ExchangeRateModel> = emptyList()

    init {
        loadData()
    }

    fun updateExchangeRate(currencyId: String, value: Double, amount: Int) {
        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(selectedAsset = SelectedCrypto(currencyId, value, amount))
        updateDisplayValues()
    }

    fun updateAmount(amount: Int) {
        val currentAsset = _uiExchangeRateState.value.selectedAsset
        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(
            selectedAsset = currentAsset.copy(amount = amount)
        )
        updateDisplayValues()
    }

    fun updateSortType(sortType: SortType) {
        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(sortType = sortType)
        applySorting()
    }

    fun updateViewMode(viewMode: CryptoViewMode) {
        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(viewMode = viewMode)
    }

    fun updateFilteredCryptoIds(cryptoIds: List<String>) {
        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(filteredCryptoIds = cryptoIds)
    }

    private fun loadData() {
        scope.launch {
            getCryptoMarketsUseCase().combine(getExchangeRatesUseCase()) { cryptoMarket, exchangeRate ->
                when {
                    cryptoMarket is Resource.Loading || exchangeRate is Resource.Loading -> {
                       _uiExchangeRateState.value = _uiExchangeRateState.value.copy(isLoading = true, error = null)
                    }

                    cryptoMarket is Resource.Success<Map<String, CryptoMarket>> && exchangeRate is Resource.Success<List<ExchangeRate>> -> {
                        // Track update timestamp
                        val currentTimestamp = Clock.System.now().toEpochMilliseconds()

                        // Calculate data freshness
                        val freshness = DataFreshness.fromTimestamp(currentTimestamp)
                        val freshnessMessage = DataFreshness.getDisplayMessage(freshness)

                        // Create raw models with basic data
                        rawExchangeRateModels = exchangeRate.data.map {
                            ExchangeRateModel(
                                currencyId = it.currencyId,
                                name = it.name,
                                unit = it.unit,
                                value = it.value,
                                displayValue = it.value, // Initial value, will be recalculated
                                type = it.type,
                                icon = cryptoMarket.data[it.currencyId]?.imageUrl,
                                marketCapRank = cryptoMarket.data[it.currencyId]?.marketCapRank ?: Int.MAX_VALUE,
                                priceChangePercentage24h = cryptoMarket.data[it.currencyId]?.priceChangePercentage24h,
                                currentPrice = cryptoMarket.data[it.currencyId]?.currentPrice
                            )
                        }

                        // Calculate display values and apply sorting
                        val processedModels = calculateDisplayValues(rawExchangeRateModels, _uiExchangeRateState.value.selectedAsset)
                        val sortedModels = sortExchangeRates(processedModels, _uiExchangeRateState.value.sortType)

                        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(
                            exchangeRates = sortedModels,
                            isLoading = false,
                            error = null,
                            lastUpdateTimestamp = currentTimestamp,
                            dataFreshnessMessage = freshnessMessage,
                        )
                    }

                    cryptoMarket is Resource.Error || exchangeRate is Resource.Error -> {
                        // Get error message from Resource.Error
                        val errorMessage = when {
                            cryptoMarket is Resource.Error -> cryptoMarket.message
                            exchangeRate is Resource.Error -> exchangeRate.message
                            else -> "Unable to load data"
                        }

                        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(
                            isLoading = false,
                            error = errorMessage
                        )
                    }
                }
            }.collect{}
        }
    }

    /**
     * Calculate display values for all exchange rate models based on selected asset.
     * Formula: displayValue = amount * (selectedValue / rateValue)
     */
    private fun calculateDisplayValues(
        models: List<ExchangeRateModel>,
        selectedAsset: SelectedCrypto
    ): List<ExchangeRateModel> {
        return models.map { model ->
            val displayValue = if (model.value != 0.0) {
                selectedAsset.amount * (selectedAsset.value / model.value)
            } else {
                0.0
            }
            model.copy(displayValue = displayValue)
        }
    }

    /**
     * Sort exchange rate models based on the selected sort type.
     */
    private fun sortExchangeRates(
        models: List<ExchangeRateModel>,
        sortType: SortType
    ): List<ExchangeRateModel> {
        return when (sortType) {
            SortType.NAME_ASC -> models.sortedBy { it.name.lowercase() }
            SortType.NAME_DESC -> models.sortedByDescending { it.name.lowercase() }
            SortType.MARKET_CAP_RANK_ASC -> models.sortedBy { it.marketCapRank }
            SortType.MARKET_CAP_RANK_DESC -> models.sortedByDescending { it.marketCapRank }
        }
    }

    /**
     * Update display values when amount or selected currency changes.
     */
    private fun updateDisplayValues() {
        if (rawExchangeRateModels.isEmpty()) return

        val selectedAsset = _uiExchangeRateState.value.selectedAsset
        val processedModels = calculateDisplayValues(rawExchangeRateModels, selectedAsset)

        // TODO check this line, if the line is removed then will it impact to UI?
        val sortedModels = sortExchangeRates(processedModels, _uiExchangeRateState.value.sortType)

        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(
            exchangeRates = sortedModels
        )
    }

    /**
     * Apply sorting to current exchange rates.
     */
    private fun applySorting() {
        val currentRates = _uiExchangeRateState.value.exchangeRates
        val sortedModels = sortExchangeRates(currentRates, _uiExchangeRateState.value.sortType)

        _uiExchangeRateState.value = _uiExchangeRateState.value.copy(
            exchangeRates = sortedModels
        )
    }

    fun refresh() {
        loadData()
    }

    // iOS helper methods
    fun observeUiState(onEach: (ExchangeRateUiState) -> Unit): Closeable {
        return _uiExchangeRateState.wrap().subscribe(onEach = onEach)
    }
}
