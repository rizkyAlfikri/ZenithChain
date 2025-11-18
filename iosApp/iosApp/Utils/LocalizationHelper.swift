import Foundation
import SwiftUI

class LocalizationHelper {
    static let shared = LocalizationHelper()

    private var bundle: Bundle?

    init() {
        updateBundle()
    }

    func updateBundle() {
        let selectedLanguage = UserDefaults.standard.string(forKey: "selectedLanguage") ?? "en"

        if let path = Bundle.main.path(forResource: selectedLanguage, ofType: "lproj"),
           let bundle = Bundle(path: path) {
            self.bundle = bundle
        } else {
            self.bundle = Bundle.main
        }
    }

    func localizedString(_ key: String, comment: String = "") -> String {
        return bundle?.localizedString(forKey: key, value: nil, table: nil) ?? key
    }
}

// String extension for easy localization
extension String {
    var localized: String {
        return LocalizationHelper.shared.localizedString(self)
    }

    func localized(comment: String = "") -> String {
        return LocalizationHelper.shared.localizedString(self, comment: comment)
    }
}

// Environment key for triggering UI updates when language changes
struct AppLocaleKey: EnvironmentKey {
    static let defaultValue: String = Locale.current.identifier
}

extension EnvironmentValues {
    var appLocale: String {
        get { self[AppLocaleKey.self] }
        set { self[AppLocaleKey.self] = newValue }
    }
}
