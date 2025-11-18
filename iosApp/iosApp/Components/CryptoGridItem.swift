import SwiftUI
import shared

struct CryptoGridItem: View {
    let rate: ExchangeRateModel
    let colorScheme: ColorScheme

    var body: some View {
        VStack(spacing: 12) {
            // Crypto Icon
            AsyncImage(url: URL(string: rate.icon ?? "")) { image in
                image.resizable()
            } placeholder: {
                Circle()
                    .fill(
                        LinearGradient(
                            colors: [.gradientBlue, .gradientPurple],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .overlay(
                        Text(String(rate.name.prefix(1)).uppercased())
                            .foregroundColor(.white)
                            .font(.system(size: 24, weight: .bold))
                    )
            }
            .frame(width: 56, height: 56)
            .clipShape(Circle())

            // Name
            Text(rate.name)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(Color.onSurface(for: colorScheme))
                .lineLimit(1)

            // Symbol
            Text(rate.unit.uppercased())
                .font(.system(size: 12))
                .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.6))

            // Display Value
            Text(formatDisplayValue(rate.displayValue))
                .font(.system(size: 16, weight: .semibold))
                .foregroundColor(Color.onSurface(for: colorScheme))

            // 24h Change
            if let change = rate.priceChangePercentage24h as? Double {
                Text(formatPercentage(change))
                    .font(.system(size: 12))
                    .foregroundColor(change >= 0 ? .greenPositive : .redNegative)
            }
        }
        .frame(maxWidth: .infinity)
        .padding()
        .background(Color.surface(for: colorScheme))
        .cornerRadius(16)
        .shadow(color: Color.black.opacity(0.02), radius: 2, x: 0, y: 1)
    }

    private func formatDisplayValue(_ value: Double) -> String {
        if value >= 1_000_000 {
            return String(format: "%.2fM", value / 1_000_000)
        } else if value >= 1_000 {
            return String(format: "%.2fK", value / 1_000)
        } else {
            return String(format: "%.2f", value)
        }
    }

    private func formatPercentage(_ value: Double) -> String {
        return String(format: "%+.2f%%", value)
    }
}
