import SwiftUI

extension Color {
    // MARK: - Light Theme Colors
    static let lightPrimary = Color(hex: "3B82F6") // Blue-500
    static let lightBackground = Color(hex: "F8FAFC") // Slate-50
    static let lightSurface = Color.white
    static let lightOnSurface = Color(hex: "0F172A") // Slate-900
    static let lightBorder = Color(hex: "E2E8F0") // Slate-200
    static let lightInputBackground = Color(hex: "F8FAFC") // Slate-50

    // MARK: - Dark Theme Colors
    static let darkPrimary = Color(hex: "60A5FA") // Blue-400
    static let darkBackground = Color(hex: "0F172A") // Slate-900
    static let darkSurface = Color(hex: "1E293B") // Slate-800
    static let darkOnSurface = Color(hex: "F8FAFC") // Slate-50
    static let darkBorder = Color(hex: "334155") // Slate-700
    static let darkInputBackground = Color(hex: "1E293B") // Slate-800

    // MARK: - Accent Colors
    static let greenPositive = Color(hex: "10B981") // Emerald-500
    static let redNegative = Color(hex: "EF4444") // Red-500

    // MARK: - Gradient Colors
    static let gradientBlue = Color(hex: "3B82F6")
    static let gradientPurple = Color(hex: "A855F7")
    static let gradientCyan = Color(hex: "06B6D4")

    // MARK: - Adaptive Colors (Light/Dark aware)
    static func primary(for colorScheme: ColorScheme) -> Color {
        colorScheme == .dark ? darkPrimary : lightPrimary
    }

    static func background(for colorScheme: ColorScheme) -> Color {
        colorScheme == .dark ? darkBackground : lightBackground
    }

    static func surface(for colorScheme: ColorScheme) -> Color {
        colorScheme == .dark ? darkSurface : lightSurface
    }

    static func onSurface(for colorScheme: ColorScheme) -> Color {
        colorScheme == .dark ? darkOnSurface : lightOnSurface
    }

    static func border(for colorScheme: ColorScheme) -> Color {
        colorScheme == .dark ? darkBorder : lightBorder
    }

    static func inputBackground(for colorScheme: ColorScheme) -> Color {
        colorScheme == .dark ? darkInputBackground : lightInputBackground
    }

    // MARK: - Hex Color Initializer
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3: // RGB (12-bit)
            (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6: // RGB (24-bit)
            (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8: // ARGB (32-bit)
            (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default:
            (a, r, g, b) = (1, 1, 1, 0)
        }

        self.init(
            .sRGB,
            red: Double(r) / 255,
            green: Double(g) / 255,
            blue:  Double(b) / 255,
            opacity: Double(a) / 255
        )
    }
}
