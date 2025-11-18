import Foundation
import shared
import Combine

@MainActor
class MainViewModelObserver: ObservableObject {

    private var mainViewModel: MainViewModel;
    @Published var uiState: ExchangeRateUiState
    private var uiStateObserver: Closeable?
    
    init() {
        self.uiState = ExchangeRateUiState.companion.empty()
        mainViewModel = MainViewModelInjector().mainViewModel
        uiStateObserver = mainViewModel.observeUiState { [weak self] state in
            DispatchQueue.main.async {
                self?.uiState = state
            }
        }
    }

    func updateAmount(_ amount: Int32) {
        mainViewModel.updateAmount(amount: amount)
    }

    func updateExchangeRate(currencyId: String, value: Double, amount: Int32) {
        mainViewModel.updateExchangeRate(currencyId: currencyId, value: value, amount: amount)
    }

    func updateSortType(_ sortType: SortType) {
        mainViewModel.updateSortType(sortType: sortType)
    }

    func updateViewMode(_ viewMode: CryptoViewMode) {
        mainViewModel.updateViewMode(viewMode: viewMode)
    }

    func updateFilteredCryptoIds(_ cryptoIds: [String]) {
        mainViewModel.updateFilteredCryptoIds(cryptoIds: cryptoIds)
    }

    func refresh() {
        mainViewModel.refresh()
    }

    deinit {
        uiStateObserver?.close()
        mainViewModel.clear()
    }
}
