import SwiftUI
import shared

struct FilterSortSheet: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.colorScheme) var colorScheme
    @State private var searchText = ""
    @State private var selectedSort: SortType
    @State private var selectedCryptoIds: Set<String>

    let exchangeRates: [ExchangeRateModel]
    let onApply: (SortType, [String]) -> Void

    init(sortType: SortType, filteredCryptoIds: [String], exchangeRates: [ExchangeRateModel], onApply: @escaping (SortType, [String]) -> Void) {
        self._selectedSort = State(initialValue: sortType)
        self._selectedCryptoIds = State(initialValue: Set(filteredCryptoIds))
        self.exchangeRates = exchangeRates
        self.onApply = onApply
    }

    var filteredRates: [ExchangeRateModel] {
        if searchText.isEmpty {
            return exchangeRates
        }
        return exchangeRates.filter {
            $0.name.localizedCaseInsensitiveContains(searchText) ||
            $0.unit.localizedCaseInsensitiveContains(searchText)
        }
    }

    var body: some View {
        NavigationView {
            VStack(spacing: 16) {
                // Sort Type Section
                VStack(alignment: .leading, spacing: 12) {
                    HStack(spacing: 8) {
                        Image(systemName: "arrow.up.arrow.down")
                            .font(.system(size: 16, weight: .medium))
                            .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.7))

                        Text("sort_by".localized)
                            .font(.system(size: 14, weight: .medium))
                            .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.7))

                        Spacer()
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)

                    HStack(spacing: 8) {
                        sortChip("name".localized, value: .nameAsc)
                        sortChip("exchange_rate".localized, value: .marketCapRankAsc)
                    }
                }
                .padding()

                // Selected Cryptos Pills
                if !selectedCryptoIds.isEmpty {
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(Array(selectedCryptoIds), id: \.self) { id in
                                if let rate = exchangeRates.first(where: { $0.currencyId == id }) {
                                    selectedCryptoPill(rate)
                                }
                            }
                        }
                        .padding(.horizontal)
                    }
                }

                // Search Bar
                HStack {
                    Image(systemName: "magnifyingglass")
                        .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.5))

                    TextField("search_to_filter".localized, text: $searchText)
                        .textFieldStyle(.plain)

                    if !searchText.isEmpty {
                        Button(action: { searchText = "" }) {
                            Image(systemName: "xmark.circle.fill")
                                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.5))
                        }
                    }
                }
                .padding()
                .background(Color.inputBackground(for: colorScheme))
                .cornerRadius(12)
                .padding(.horizontal)

                // Crypto List with Checkboxes
                ScrollView {
                    LazyVStack(spacing: 8) {
                        ForEach(filteredRates, id: \.currencyId) { rate in
                            cryptoCheckboxRow(rate)
                        }
                    }
                    .padding(.horizontal)
                }

                // Apply Button
                Button(action: {
                    onApply(selectedSort, Array(selectedCryptoIds))
                }) {
                    Text(String(format: "apply_filter".localized, selectedCryptoIds.count))
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.primary(for: colorScheme))
                        .cornerRadius(12)
                }
                .padding()
            }
            .background(Color.background(for: colorScheme))
            .navigationTitle("filter_cryptocurrencies".localized)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("cancel".localized) {
                        dismiss()
                    }
                }
            }
        }
    }

    private func sortChip(_ label: String, value: SortType) -> some View {
        Button(action: {
            selectedSort = value
        }) {
            Text(label)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(
                    (selectedSort == value || selectedSort == oppositeSortType(value)) ?
                    .white : Color.onSurface(for: colorScheme)
                )
                .padding(.horizontal, 16)
                .padding(.vertical, 8)
                .background(
                    (selectedSort == value || selectedSort == oppositeSortType(value)) ?
                    Color.primary(for: colorScheme) : Color.surface(for: colorScheme)
                )
                .cornerRadius(20)
        }
    }

    private func selectedCryptoPill(_ rate: ExchangeRateModel) -> some View {
        HStack(spacing: 6) {
            // Crypto Icon
            AsyncImage(url: URL(string: rate.icon ?? "")) { image in
                image.resizable()
            } placeholder: {
                Circle()
                    .fill(LinearGradient(
                        colors: [.gradientBlue, .gradientPurple],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    ))
                    .overlay(
                        Text(String(rate.unit.prefix(1)).uppercased())
                            .foregroundColor(.white)
                            .font(.system(size: 10, weight: .bold))
                    )
            }
            .frame(width: 20, height: 20)
            .clipShape(Circle())

            Text(rate.unit.uppercased())
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(.white)

            Button(action: {
                selectedCryptoIds.remove(rate.currencyId)
            }) {
                Image(systemName: "xmark")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundColor(.white.opacity(0.8))
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 6)
        .background(Color.primary(for: colorScheme))
        .cornerRadius(16)
    }

    private func cryptoCheckboxRow(_ rate: ExchangeRateModel) -> some View {
        let isSelected = selectedCryptoIds.contains(rate.currencyId)

        return Button(action: {
            if isSelected {
                selectedCryptoIds.remove(rate.currencyId)
            } else {
                selectedCryptoIds.insert(rate.currencyId)
            }
        }) {
            HStack(spacing: 12) {
                // Icon
                AsyncImage(url: URL(string: rate.icon ?? "")) { image in
                    image.resizable()
                } placeholder: {
                    Circle()
                        .fill(LinearGradient(
                            colors: [.gradientBlue, .gradientPurple],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        ))
                        .overlay(
                            Text(String(rate.name.prefix(1)).uppercased())
                                .foregroundColor(.white)
                                .font(.system(size: 14, weight: .bold))
                        )
                }
                .frame(width: 40, height: 40)
                .clipShape(Circle())

                VStack(alignment: .leading, spacing: 2) {
                    Text(rate.name)
                        .font(.system(size: 16, weight: .medium))
                        .foregroundColor(Color.onSurface(for: colorScheme))

                    Text(rate.unit.uppercased())
                        .font(.system(size: 14))
                        .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.6))
                }

                Spacer()

                // Checkbox
                Image(systemName: isSelected ? "checkmark.square.fill" : "square")
                    .font(.system(size: 24))
                    .foregroundColor(isSelected ?
                                   Color.primary(for: colorScheme) : Color.onSurface(for: colorScheme).opacity(0.3))
            }
            .padding()
            .background(isSelected ?
                       Color.primary(for: colorScheme).opacity(0.1) :
                       Color.surface(for: colorScheme))
            .cornerRadius(12)
        }
        .buttonStyle(.plain)
    }

    private func oppositeSortType(_ sort: SortType) -> SortType {
        switch sort {
        case .nameAsc: return .nameDesc
        case .nameDesc: return .nameAsc
        case .marketCapRankAsc: return .marketCapRankDesc
        case .marketCapRankDesc: return .marketCapRankAsc
        default: return sort
        }
    }
}
