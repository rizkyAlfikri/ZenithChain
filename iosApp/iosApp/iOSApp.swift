import SwiftUI
import shared

@main
struct iOSApp: App {
    init() {
        // Initialize Koin for dependency injection
        KoinInitializerKt.doInitKoin(appDeclaration: { _ in })
    }

    var body: some Scene {
        WindowGroup {
            RootView()
        }
    }
}

struct RootView: View {
    @AppStorage("selectedTheme") private var selectedTheme = "system"
    @AppStorage("selectedLanguage") private var selectedLanguage = "en"
    @State private var localeIdentifier: String = ""

    var body: some View {
        SplashScreen()
            .preferredColorScheme(colorScheme)
            .environment(\.appLocale, localeIdentifier)
            .onAppear {
                updateLocale()
            }
            .onChange(of: selectedLanguage) { _ in
                updateLocale()
            }
    }

    private var colorScheme: ColorScheme? {
        switch selectedTheme {
        case "light": return .light
        case "dark": return .dark
        default: return nil // System default
        }
    }

    private func updateLocale() {
        LocalizationHelper.shared.updateBundle()
        localeIdentifier = selectedLanguage
    }
}
