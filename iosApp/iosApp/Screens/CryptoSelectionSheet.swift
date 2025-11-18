import SwiftUI
import shared

struct CryptoSelectionSheet: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.colorScheme) var colorScheme
    @State private var searchText = ""

    let selectedCurrencyId: String
    let exchangeRates: [ExchangeRateModel]
    let onSelect: (ExchangeRateModel) -> Void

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
            VStack(spacing: 0) {
                // Drag Handle
                RoundedRectangle(cornerRadius: 2.5)
                    .fill(Color.onSurface(for: colorScheme).opacity(0.3))
                    .frame(width: 40, height: 4)
                    .padding(.top, 8)
                    .padding(.bottom, 4)

                // Search Bar
                HStack {
                    Image(systemName: "magnifyingglass")
                        .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.5))

                    TextField("search_crypto".localized, text: $searchText)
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
                .padding()

                // Crypto List
                if filteredRates.isEmpty {
                    emptyView
                } else {
                    ScrollView {
                        LazyVStack(spacing: 8) {
                            ForEach(filteredRates, id: \.currencyId) { rate in
                                cryptoRow(rate)
                            }
                        }
                        .padding(.horizontal)
                    }
                }
            }
            .background(Color.background(for: colorScheme))
            .navigationTitle("select_cryptocurrency".localized)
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

    private func cryptoRow(_ rate: ExchangeRateModel) -> some View {
        Button(action: {
            onSelect(rate)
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
                                .font(.system(size: 18, weight: .bold))
                        )
                }
                .frame(width: 40, height: 40)
                .clipShape(Circle())

                VStack(alignment: .leading, spacing: 4) {
                    Text(rate.name)
                        .font(.system(size: 16, weight: .medium))
                        .foregroundColor(Color.onSurface(for: colorScheme))

                    Text(rate.unit.uppercased())
                        .font(.system(size: 14))
                        .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.6))
                }

                Spacer()

                if let currentPrice = rate.currentPrice {
                    Text(formatPrice(Double(truncating: currentPrice)))
                        .font(.system(size: 14))
                        .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.7))
                }

                if selectedCurrencyId == rate.currencyId {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundColor(Color.primary(for: colorScheme))
                }
            }
            .padding()
            .background(
                selectedCurrencyId == rate.currencyId ?
                Color.primary(for: colorScheme).opacity(0.1) :
                Color.surface(for: colorScheme)
            )
            .cornerRadius(12)
        }
        .buttonStyle(.plain)
    }

    private var emptyView: some View {
        VStack(spacing: 16) {
            Image(systemName: "magnifyingglass")
                .font(.system(size: 48))
                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.3))

            Text("no_results".localized)
                .font(.system(size: 18, weight: .medium))
                .foregroundColor(Color.onSurface(for: colorScheme))

            Text("try_different_search".localized)
                .font(.system(size: 14))
                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.6))
        }
        .padding(.top, 100)
    }

    private func formatPrice(_ price: Double) -> String {
        if price >= 1_000_000 {
            return String(format: "$%.2fM", price / 1_000_000)
        } else if price >= 1_000 {
            return String(format: "$%.2fK", price / 1_000)
        } else if price >= 1 {
            return String(format: "$%.2f", price)
        } else {
            return String(format: "$%.6f", price)
        }
    }
}
