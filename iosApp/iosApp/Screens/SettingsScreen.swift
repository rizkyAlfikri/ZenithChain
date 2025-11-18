import SwiftUI

struct SettingsScreen: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.locale) var locale
    @AppStorage("selectedTheme") private var selectedTheme = "system"
    @AppStorage("selectedLanguage") private var selectedLanguage = "en"
    @State private var showingThemeDialog = false
    @State private var showingLanguageDialog = false

    var body: some View {
        NavigationView {
            ZStack {
                Color.background(for: colorScheme)
                    .ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 24) {
                        // Appearance Section
                        VStack(alignment: .leading, spacing: 12) {
                            Text("settings_appearance".localized)
                                .font(.system(size: 20, weight: .semibold))
                                .foregroundColor(Color.onSurface(for: colorScheme))
                                .padding(.horizontal)

                            settingItem(
                                icon: "paintbrush.fill",
                                title: "settings_theme".localized,
                                subtitle: "settings_theme_description".localized,
                                value: themeDisplayName,
                                action: { showingThemeDialog = true }
                            )
                        }

                        // Language Section
                        VStack(alignment: .leading, spacing: 12) {
                            Text("settings_language".localized)
                                .font(.system(size: 20, weight: .semibold))
                                .foregroundColor(Color.onSurface(for: colorScheme))
                                .padding(.horizontal)

                            settingItem(
                                icon: "globe",
                                title: "settings_language".localized,
                                subtitle: "settings_language_description".localized,
                                value: languageDisplayName,
                                action: { showingLanguageDialog = true }
                            )
                        }

                        Spacer()
                    }
                    .padding(.vertical)
                }
            }
            .navigationTitle("settings".localized)
            .navigationBarTitleDisplayMode(.large)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { dismiss() }) {
                        Image(systemName: "chevron.left")
                            .foregroundColor(Color.onSurface(for: colorScheme))
                    }
                }
            }
            .confirmationDialog("settings_theme".localized, isPresented: $showingThemeDialog) {
                Button("theme_light".localized) {
                    selectedTheme = "light"
                    dismiss()
                }
                Button("theme_dark".localized) {
                    selectedTheme = "dark"
                    dismiss()
                }
                Button("theme_system".localized) {
                    selectedTheme = "system"
                    dismiss()
                }
                Button("cancel".localized, role: .cancel) {}
            }
            .confirmationDialog("settings_language".localized, isPresented: $showingLanguageDialog) {
                Button("language_english".localized) {
                    selectedLanguage = "en"
                    LocalizationHelper.shared.updateBundle()
                }
                Button("language_indonesian".localized) {
                    selectedLanguage = "in"
                    LocalizationHelper.shared.updateBundle()
                }
                Button("language_japanese".localized) {
                    selectedLanguage = "ja"
                    LocalizationHelper.shared.updateBundle()
                }
                Button("cancel".localized, role: .cancel) {}
            }
        }
    }

    private func settingItem(icon: String, title: String, subtitle: String, value: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 16) {
                Image(systemName: icon)
                    .font(.system(size: 24))
                    .foregroundColor(Color.primary(for: colorScheme))
                    .frame(width: 40)

                VStack(alignment: .leading, spacing: 4) {
                    Text(title)
                        .font(.system(size: 16, weight: .medium))
                        .foregroundColor(Color.onSurface(for: colorScheme))

                    Text(subtitle)
                        .font(.system(size: 14))
                        .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.6))
                }

                Spacer()

                Text(value)
                    .font(.system(size: 14))
                    .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.5))

                Image(systemName: "chevron.right")
                    .font(.system(size: 14))
                    .foregroundColor(Color.onSurface(for: colorScheme).opacity(0.3))
            }
            .padding()
            .background(Color.surface(for: colorScheme))
            .cornerRadius(12)
            .shadow(color: Color.black.opacity(0.05), radius: 4, x: 0, y: 2)
            .padding(.horizontal)
        }
        .buttonStyle(.plain)
    }

    private var themeDisplayName: String {
        switch selectedTheme {
        case "light": return "theme_light".localized
        case "dark": return "theme_dark".localized
        default: return "theme_system".localized
        }
    }

    private var languageDisplayName: String {
        switch selectedLanguage {
        case "in": return "language_indonesian".localized
        case "ja": return "language_japanese".localized
        default: return "language_english".localized
        }
    }
}

#Preview {
    SettingsScreen()
}
