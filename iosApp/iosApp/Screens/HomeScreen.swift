import SwiftUI
import shared
import Combine

// extension HomeScreen {

    // @MainActor
    // class MainViewModelWrapper: ObservableObject {
//        let mainViewModel: MainViewModel
//        @Published var uiState: ExchangeRateUiState
//        private var stateObserver: StateFlowObserver<ExchangeRateUiState>?
//        private var cancellable: AnyCancellable?
//
//        init() {
//            mainViewModel = MainViewModelInjector().mainViewModel
//            uiState = mainViewModel.uiExchangeRateState.value as! ExchangeRateUiState
//
//            // Use StateFlowObserver to observe state changes with SKIE
//            stateObserver = StateFlowObserver(stateFlow: mainViewModel.uiExchangeRateState)
//
//            // Subscribe to observer's published value
//            cancellable = stateObserver?.$value.sink { [weak self] newState in
//                self?.uiState = newState
//            }
//        }
//
//        deinit {
//            cancellable?.cancel()
//        }
//    }
// }


struct HomeScreen: View {
    @Environment(\.colorScheme) var colorScheme
    @StateObject private var mainViewModel = MainViewModelObserver()
    @State private var showingSettings = false
    @State private var showingCryptoSelection = false
    @State private var showingFilterSort = false
    @State private var amountText = "1"

    // init() {
    //     // Initialize ViewModel from Koin
    //     let viewModel = MainViewModelInjector().mainViewModel
    //     _viewModelObserver = StateObject(wrappedValue: MainViewModelObserver(viewModel: viewModel))
    // }

    var body: some View {
        // let mainViewModel: MainViewModel = viewModelStoreOwner.viewModel(
        //     factory: MainViewModelInjector().mainViewModel
        // )

        NavigationView {
            ZStack {
                Color.background(for: colorScheme)
                    .ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        // Header
                        header
                            .padding(.top, 8)

                        // Amount Input Section
                        amountInputCard

                        // View Controls
                        viewControls

                        // Crypto List/Grid
                        if mainViewModel.uiState.isLoading {
                            loadingView
                        } else if let error = mainViewModel.uiState.error {
                            errorView(message: error)
                        } else if displayedCryptos.isEmpty {
                            emptyView
                        } else {
                            cryptoListView
                        }
                    }
                    .padding(.horizontal)
                    .padding(.bottom)
                }
                .refreshable {
                    mainViewModel.refresh()
                }
            }
            .navigationBarHidden(true)
            .sheet(isPresented: $showingSettings) {
                SettingsScreen()
            }
            .sheet(isPresented: $showingCryptoSelection) {
                CryptoSelectionSheet(
                    selectedCurrencyId: mainViewModel.uiState.selectedAsset.currencyId,
                    exchangeRates: Array(mainViewModel.uiState.exchangeRates),
                    onSelect: { rate in
                        let amount = Int32(truncating: NSNumber(value: Double(amountText) ?? 1))
                        mainViewModel.updateExchangeRate(
                            currencyId: rate.currencyId,
                            value: rate.value,
                            amount: amount
                        )
                        showingCryptoSelection = false
                    }
                )
            }
            .sheet(isPresented: $showingFilterSort) {
                FilterSortSheet(
                    sortType: mainViewModel.uiState.sortType,
                    filteredCryptoIds: Array(mainViewModel.uiState.filteredCryptoIds),
                    exchangeRates: Array(mainViewModel.uiState.exchangeRates),
                    onApply: { sortType, filteredIds in
                        mainViewModel.updateSortType(sortType)
                        mainViewModel.updateFilteredCryptoIds(filteredIds)
                        showingFilterSort = false
                    }
                )
            }
        }
    }

    // MARK: - Header
    private var header: some View {
        HStack {
            // ZenithChain Logo
            ZenithChainLogo(size: 40)

            Spacer()

            // Settings Button
            Button(action: { showingSettings = true }) {
                Image(systemName: "gearshape.fill")
                    .foregroundColor(Color.onSurface(for: colorScheme))
                    .font(.system(size: 24))
            }
        }
    }

    // MARK: - Amount Input Card
    private var amountInputCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("home_amount".localized)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.7))

            HStack(spacing: 12) {
                // Crypto Icon
                AsyncImage(url: URL(string: selectedCryptoIcon)) { image in
                    image.resizable()
                } placeholder: {
                    cryptoIconPlaceholder
                }
                .frame(width: 40, height: 40)
                .clipShape(Circle())

                // Amount Input
                TextField("home_amount_placeholder".localized, text: $amountText)
                    .keyboardType(.decimalPad)
                    .textFieldStyle(.plain)
                    .font(.system(size: 16))
                    .foregroundColor(Color.onSurface(for: colorScheme))
                    .onChange(of: amountText) { newValue in
                        if let amount = Int32(newValue) {
                            mainViewModel.updateAmount(amount)
                        }
                    }

                Spacer()

                // Currency Selector
                Button(action: { showingCryptoSelection = true }) {
                    HStack(spacing: 4) {
                        Text(mainViewModel.uiState.selectedAsset.currencyId.uppercased())
                            .font(.system(size: 16, weight: .medium))
                            .foregroundColor(Color.onSurface(for: colorScheme))
                        Image(systemName: "chevron.down")
                            .font(.system(size: 12))
                            .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.5))
                    }
                }
            }
            .padding()
            .background(Color.surface(for: colorScheme))
            .cornerRadius(12)
        }
        .padding()
        .background(Color.surface(for: colorScheme))
        .cornerRadius(16)
        .shadow(color: Color.black.opacity(0.02), radius: 4, x: 0, y: 1)
    }

    // MARK: - View Controls
    private var viewControls: some View {
        HStack {
            // List/Grid Toggle - Circular buttons like Android
            HStack(spacing: 8) {
                Button(action: {
                    mainViewModel.updateViewMode(CryptoViewMode.list)
                }) {
                    Image(systemName: "list.bullet")
                        .font(.system(size: 18))
                        .foregroundColor(mainViewModel.uiState.viewMode == CryptoViewMode.list ? .white : Color.onSurface(for: colorScheme).opacity(0.6))
                        .frame(width: 48, height: 48)
                        .background(mainViewModel.uiState.viewMode == CryptoViewMode.list ? Color.primary(for: colorScheme) : Color.surface(for: colorScheme))
                        .clipShape(Circle())
                }

                Button(action: {
                    mainViewModel.updateViewMode(.grid)
                }) {
                    Image(systemName: "square.grid.2x2")
                        .font(.system(size: 18))
                        .foregroundColor(mainViewModel.uiState.viewMode == CryptoViewMode.grid ? .white : Color.onSurface(for: colorScheme).opacity(0.6))
                        .frame(width: 48, height: 48)
                        .background(mainViewModel.uiState.viewMode == CryptoViewMode.grid ? Color.primary(for: colorScheme) : Color.surface(for: colorScheme))
                        .clipShape(Circle())
                }
            }

            Spacer()

            // Filter Button
            Button(action: { showingFilterSort = true }) {
                Image(systemName: "line.3.horizontal.decrease.circle")
                    .font(.system(size: 20))
                    .foregroundColor(hasFilters ? Color.primary(for: colorScheme) : Color.onSurface(for: colorScheme).opacity(0.6))
                    .frame(width: 48, height: 48)
                    .background(Color.surface(for: colorScheme))
                    .clipShape(Circle())
            }

            // Sort Order Toggle
            Button(action: toggleSortOrder) {
                Image(systemName: isSortAscending ? "arrow.up" : "arrow.down")
                    .font(.system(size: 18))
                    .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.6))
                    .frame(width: 48, height: 48)
                    .background(Color.surface(for: colorScheme))
                    .clipShape(Circle())
            }
        }
    }

    // MARK: - Crypto List View
    private var cryptoListView: some View {
        Group {
            if mainViewModel.uiState.viewMode == CryptoViewMode.list {
                LazyVStack(spacing: 12) {
                    ForEach(Array(displayedCryptos), id: \.currencyId) { rate in
                        CryptoListItem(rate: rate, colorScheme: colorScheme)
                    }
                }
            } else {
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    ForEach(Array(displayedCryptos), id: \.currencyId) { rate in
                        CryptoGridItem(rate: rate, colorScheme: colorScheme)
                    }
                }
            }
        }
    }

    // MARK: - Loading/Error/Empty Views
    private var loadingView: some View {
        ProgressView()
            .scaleEffect(1.5)
            .padding(.top, 100)
    }

    private func errorView(message: String) -> some View {
        VStack(spacing: 16) {
            Image(systemName: "exclamationmark.triangle")
                .font(.system(size: 48))
                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.3))

            Text(message)
                .font(.system(size: 16))
                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.7))
                .multilineTextAlignment(.center)

            Button("home_retry".localized) {
                mainViewModel.refresh()
            }
            .padding(.horizontal, 24)
            .padding(.vertical, 12)
            .background(Color.primary(for: colorScheme))
            .foregroundColor(.white)
            .cornerRadius(8)
        }
        .padding(.top, 100)
    }

    private var emptyView: some View {
        VStack(spacing: 16) {
            Image(systemName: "tray")
                .font(.system(size: 48))
                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.3))

            Text("home_no_cryptocurrencies".localized)
                .font(.system(size: 16))
                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.7))
        }
        .padding(.top, 100)
    }

    // MARK: - Helper Properties
    private var displayedCryptos: [ExchangeRateModel] {
        if mainViewModel.uiState.filteredCryptoIds.isEmpty {
            return Array(mainViewModel.uiState.exchangeRates)
        } else {
            return mainViewModel.uiState.exchangeRates.filter { rate in
                mainViewModel.uiState.filteredCryptoIds.contains(rate.currencyId)
            }
        }
    }

    private var selectedCryptoIcon: String {
        if let rate = mainViewModel.uiState.exchangeRates.first(where: { $0.currencyId == mainViewModel.uiState.selectedAsset.currencyId }) {
            return rate.icon ?? ""
        }
        return ""
    }

    private var cryptoIconPlaceholder: some View {
        Circle()
            .fill(
                LinearGradient(
                    colors: [.gradientBlue, .gradientPurple],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )
            )
            .overlay(
                Text(String(mainViewModel.uiState.selectedAsset.currencyId.prefix(1)).uppercased())
                    .foregroundColor(.white)
                    .font(.system(size: 18, weight: .bold))
            )
    }

    private var hasFilters: Bool {
        !mainViewModel.uiState.filteredCryptoIds.isEmpty
    }

    private var isSortAscending: Bool {
        mainViewModel.uiState.sortType == .nameAsc || mainViewModel.uiState.sortType == .marketCapRankAsc
    }

    private func toggleSortOrder() {
        let currentSort = mainViewModel.uiState.sortType
        switch currentSort {
        case .nameAsc:
            mainViewModel.updateSortType(SortType.nameDesc)
        case .nameDesc:
            mainViewModel.updateSortType(SortType.nameAsc)
        case .marketCapRankAsc:
            mainViewModel.updateSortType(SortType.marketCapRankDesc)
        case .marketCapRankDesc:
            mainViewModel.updateSortType(SortType.marketCapRankAsc)
        default:
            break
        }
    }
}

// #Preview {
//     HomeScreen()
// }
