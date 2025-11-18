# Product Requirements Document (PRD)
## ZenithChain - Cryptocurrency Exchange Rate Application

**Version:** 1.0  
**Date:** October 27, 2025  
**Platform:** iOS & Android (Kotlin Multiplatform)

---

## 1. Executive Summary

ZenithChain is a cross-platform mobile application that enables users to check real-time cryptocurrency exchange rates. Users can input amounts and select cryptocurrencies to view current exchange rates across multiple fiat and crypto currencies. The application leverages Kotlin Multiplatform technology to provide a unified codebase for both Android and iOS platforms.

---

## 2. Product Overview

### 2.1 Product Vision
To provide users with a fast, reliable, and user-friendly mobile application for checking cryptocurrency exchange rates with offline caching capabilities.

### 2.2 Target Audience
- Cryptocurrency investors and traders
- Financial enthusiasts
- Users who need quick access to crypto exchange rates
- Both iOS and Android mobile users

### 2.3 Key Features
- Real-time cryptocurrency exchange rate lookup
- Visual cryptocurrency icons
- Offline caching with 24-hour refresh mechanism
- Support for multiple cryptocurrencies
- Cross-platform compatibility (iOS & Android)

---

## 3. Functional Requirements

### 3.1 Use Case 1: Cryptocurrency Icons Retrieval

**Feature:** Fetch and cache cryptocurrency market data including icons

**User Story:** As a user, when I open the app, I want to see visual icons for different cryptocurrencies along with their current market information so that I can quickly identify them and view key metrics.

**Acceptance Criteria:**
- The app calls the CoinGecko markets API on startup
- API endpoint: `https://api.coingecko.com/api/v3/coins/markets`
- Query parameters: `vs_currency=usd&order=market_cap_desc&per_page=100&page=1`
- Market data (including icons) is stored in local SQL database
- Cached data is valid for 24 hours
- Cache timestamp is stored in SharedPreferences
- Data is refreshed automatically if cache is older than 24 hours
- User sees cached icons and data immediately while fresh data loads in background (if needed)

**API Specification:**
- **Method:** GET
- **Endpoint:** `https://api.coingecko.com/api/v3/coins/markets`
- **Query Parameters:**
  - `vs_currency`: `usd` (required)
  - `order`: `market_cap_desc` (sort by market cap descending)
  - `per_page`: `100` (number of results per page)
  - `page`: `1` (page number)
  - `sparkline`: `false` (exclude sparkline data)
  - `price_change_percentage`: `1h` (include 1-hour price change)
- **Headers:**
  - `x-cg-demo-api-key`: API_KEY from Firebase Remote Config
  - `Accept`: `application/json`
- **Response Format:**
```json
[
  {
    "id": "bitcoin",
    "symbol": "btc",
    "name": "Bitcoin",
    "image": "https://coin-images.coingecko.com/coins/images/1/large/bitcoin.png?1696501400",
    "price_change_percentage_24h": 0.85,
    "last_updated": "2025-10-31T12:34:56.789Z"
  },
  {
    "id": "ethereum",
    "symbol": "eth",
    "name": "Ethereum",
    "image": "https://coin-images.coingecko.com/coins/images/279/large/ethereum.png?1696501628",
    "price_change_percentage_24h": 0.79,
    "last_updated": "2025-10-31T12:34:56.789Z"
  }
]
```

**Data Persistence:**
- Store in SQL database with columns: `coin_id`, `symbol`, `name`, `image_url`,  `price_change_percentage_24h`, `last_updated`, `cached_at`
- Cache invalidation after 24 hours
- Timestamp stored in SharedPreferences: `last_icons_fetch_timestamp`

---

### 3.2 Use Case 2: Exchange Rate Retrieval

**Feature:** Fetch and cache cryptocurrency exchange rates (crypto only)

**User Story:** As a user, I want to view exchange rates for cryptocurrencies relative to Bitcoin so that I can compare crypto prices against BTC.

**Acceptance Criteria:**
- The app calls the CoinGecko exchange rates API on startup
- API endpoint: `https://api.coingecko.com/api/v3/exchange_rates`
- Default base currency: Bitcoin (BTC)
- Response includes rates for all supported currencies relative to BTC
- **Filter and store only crypto type currencies** (exclude fiat currencies)
- Exchange rates are stored in local SQL database
- Cached data is valid for 24 hours
- Cache timestamp is stored in SharedPreferences
- Data is refreshed automatically if cache is older than 24 hours
- Users can view cryptocurrency exchange rates only

**API Specification:**
- **Method:** GET
- **Endpoint:** `https://api.coingecko.com/api/v3/exchange_rates`
- **Query Parameters:** None required
- **Headers:**
  - `x-cg-demo-api-key`: API_KEY from Firebase Remote Config
  - `Accept`: `application/json`
- **Response Format:**
```json
{
  "rates": {
    "btc": {
      "name": "Bitcoin",
      "unit": "BTC",
      "value": 1,
      "type": "crypto"
    },
    "eth": {
      "name": "Ether",
      "unit": "ETH",
      "value": 20.656,
      "type": "crypto"
    },
    "ltc": {
      "name": "Litecoin",
      "unit": "LTC",
      "value": 684.945,
      "type": "crypto"
    },
    "bch": {
      "name": "Bitcoin Cash",
      "unit": "BCH",
      "value": 102.254,
      "type": "crypto"
    },
    "bnb": {
      "name": "Binance Coin",
      "unit": "BNB",
      "value": 119.846,
      "type": "crypto"
    },
    "usd": {
      "name": "US Dollar",
      "unit": "$",
      "value": 67234.56,
      "type": "fiat"
    },
    "eur": {
      "name": "Euro",
      "unit": "€",
      "value": 62789.34,
      "type": "fiat"
    }
  }
}
```

**Note:** The API returns both `crypto` and `fiat` types. **Only filter and store entries where `type == "crypto"`**.

**Data Persistence:**
- Store in SQL database with columns: `currency_id`, `name`, `unit`, `value`, `type`, `cached_at`
- **Filter condition:** Only store records where `type == "crypto"`
- Cache invalidation after 24 hours
- Timestamp stored in SharedPreferences: `last_exchange_rates_fetch_timestamp`
- All rates are relative to Bitcoin (BTC = 1)

---

### 3.3 Use Case 3: API Key Management via Firebase Remote Config

**Feature:** Securely retrieve and store API authentication key

**User Story:** As the system, I need to securely fetch the API key from Firebase Remote Config so that API requests can be authenticated without hardcoding sensitive credentials.

**Acceptance Criteria:**
- Firebase Remote Config is called on app startup
- Retrieved API key is stored in SharedPreferences
- API key is used in Authorization header for all API requests
- LocalConfig class provides methods to save and retrieve API key
- API key is refreshed according to Firebase Remote Config fetch policies

**Implementation Details:**
- **Firebase Remote Config Parameter:** `API_KEY`
- **Local Storage:** SharedPreferences key: `api_key`
- **Utility Class:** `LocalConfig.kt` with methods:
  - `saveApiKey(key: String)`
  - `getApiKey(): String?`
  - `clearApiKey()`

**Authorization Header Format:**
```
Authorization: <API_KEY_VALUE>
```

---

## 4. Technical Requirements

### 4.1 Architecture

**Architecture Pattern:** Clean Architecture with MVVM (Model-View-ViewModel)

**Layer Structure:**
- **Presentation Layer:**
  - **Shared:** ViewModels, UI state models (commonMain)
  - **Platform-specific:** UI components - Jetpack Compose (Android), SwiftUI (iOS)
- **Domain Layer:** Use cases, business logic, domain models (shared - commonMain)
- **Data Layer:** Repositories, data sources, API clients (shared with platform-specific implementations)

**Key Principles:**
- Each layer communicates through interfaces (abstractions)
- No direct dependencies between layers
- Dependency injection using Koin
- Business logic and ViewModels reside in shared module (commonMain)
- ViewModels are shared across platforms for consistent business logic
- Platform-specific code only for UI rendering and platform APIs

**Shared ViewModel Architecture:**
- ViewModels implemented in `commonMain` using common Kotlin
- StateFlow/SharedFlow for reactive state management
- Coroutines for asynchronous operations
- Use cases injected via Koin
- UI state represented as sealed classes/data classes
- Platform-specific UI observes ViewModel state:
  - Android: Compose observes StateFlow via `collectAsState()`
  - iOS: SwiftUI observes via wrapper classes or Combine integration

---

### 4.2 Project Structure

```
shared/
├── commonMain/
│   ├── features/
│   │   ├── markets/                  # Cryptocurrency markets feature (formerly icons)
│   │   │   ├── domain/
│   │   │   │   ├── model/            # CryptoMarket domain entities
│   │   │   │   ├── repository/       # Repository interfaces
│   │   │   │   └── usecase/          # Business logic use cases
│   │   │   ├── data/
│   │   │   │   ├── repository/       # Repository implementations
│   │   │   │   ├── remote/           # API data sources
│   │   │   │   └── local/            # Database data sources
│   │   │   ├── presentation/         # Shared ViewModels
│   │   │   │   ├── viewmodel/        # MarketsViewModel
│   │   │   │   └── state/            # UI state models
│   │   │   └── di/                   # Koin DI modules
│   │   ├── exchangerate/             # Exchange rate feature
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   ├── repository/
│   │   │   │   └── usecase/
│   │   │   ├── data/
│   │   │   │   ├── repository/
│   │   │   │   ├── remote/
│   │   │   │   └── local/
│   │   │   ├── presentation/         # Shared ViewModels
│   │   │   │   ├── viewmodel/        # ExchangeRateViewModel
│   │   │   │   └── state/            # UI state models
│   │   │   └── di/
│   │   └── config/                   # Firebase Remote Config feature
│   │       ├── domain/
│   │       ├── data/
│   │       └── di/
│   └── core/
│       ├── network/                  # Ktor HTTP client
│       ├── database/                 # SQLDelight/Room setup
│       ├── presentation/             # Base ViewModel classes
│       └── util/                     # Shared utilities
├── androidMain/
│   ├── database/                     # Platform-specific database implementation
│   └── presentation/                 # Android-specific ViewModel factories (if needed)
└── iosMain/
    ├── database/                     # Platform-specific database implementation
    └── presentation/                 # iOS-specific ViewModel helpers (if needed)
```

---

### 4.3 Technology Stack

**Core Technologies:**
- **Language:** Kotlin Multiplatform
- **Dependency Injection:** Koin
- **Architecture:** Clean Architecture with MVVM pattern
- **Networking:** Ktor Client (recommended for KMP)
- **Database:** SQLDelight or Room (platform-specific implementations)
- **Configuration:** Firebase Remote Config
- **Serialization:** Kotlinx Serialization
- **Local Storage:** SharedPreferences (Android) / UserDefaults (iOS)

**Platform-Specific:**
- **Android:** Jetpack Compose (recommended)
- **iOS:** SwiftUI integration with Kotlin Multiplatform

---

### 4.4 Shared Presentation Layer (ViewModels)

**Overview:**
The presentation layer is implemented in the shared `commonMain` module, allowing ViewModels and UI state logic to be shared between Android and iOS. This ensures consistent business logic and reduces code duplication.

**ViewModel Implementation:**

**1. Markets ViewModel**
- **Location:** `shared/commonMain/features/markets/presentation/viewmodel/MarketsViewModel.kt`
- **Purpose:** Manage cryptocurrency market data and UI state
- **Responsibilities:**
  - Fetch market data on initialization
  - Handle refresh actions
  - Manage loading, success, and error states
  - Cache invalidation logic
- **State Management:** Uses `StateFlow<MarketsUiState>`
- **Use Cases:** Injects `GetCryptoMarketsUseCase`

**2. Exchange Rate ViewModel**
- **Location:** `shared/commonMain/features/exchangerate/presentation/viewmodel/ExchangeRateViewModel.kt`
- **Purpose:** Manage exchange rate data and UI state
- **Responsibilities:**
  - Fetch exchange rates on initialization
  - Handle currency selection
  - Manage loading, success, and error states
  - Cache invalidation logic
- **State Management:** Uses `StateFlow<ExchangeRateUiState>`
- **Use Cases:** Injects `GetExchangeRatesUseCase`

**UI State Models:**

**MarketsUiState** (sealed class):
```kotlin
sealed class MarketsUiState {
    object Loading : MarketsUiState()
    data class Success(val markets: List<CryptoMarket>) : MarketsUiState()
    data class Error(val message: String) : MarketsUiState()
}
```

**ExchangeRateUiState** (sealed class):
```kotlin
sealed class ExchangeRateUiState {
    object Loading : ExchangeRateUiState()
    data class Success(val rates: List<ExchangeRate>) : ExchangeRateUiState()
    data class Error(val message: String) : ExchangeRateUiState()
}
```

**Base ViewModel:**
- **Location:** `shared/commonMain/core/presentation/BaseViewModel.kt`
- **Purpose:** Provide common ViewModel functionality
- **Features:**
  - Coroutine scope management
  - Lifecycle handling
  - Common error handling
  - Base state flow utilities

**Platform Integration:**

**Android (Jetpack Compose):**
```kotlin
@Composable
fun MarketsScreen(viewModel: MarketsViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        is MarketsUiState.Loading -> LoadingIndicator()
        is MarketsUiState.Success -> MarketsList(markets = uiState.markets)
        is MarketsUiState.Error -> ErrorMessage(message = uiState.message)
    }
}
```

**iOS (SwiftUI):**
```swift
struct MarketsView: View {
    @StateObject private var viewModel = MarketsViewModel()

    var body: some View {
        // Observe ViewModel state using wrapper
        // Render UI based on state
    }
}
```

**Key Benefits:**
- Consistent business logic across platforms
- Reduced code duplication
- Easier testing (test once, works on both platforms)
- Centralized state management
- Type-safe state handling with sealed classes

---

### 4.5 Database Schema

**Table: CryptoMarkets**
```sql
CREATE TABLE CryptoMarkets (
    coin_id TEXT PRIMARY KEY,
    symbol TEXT NOT NULL,
    name TEXT NOT NULL,
    image_url TEXT NOT NULL,
    current_price REAL NOT NULL,
    market_cap REAL NOT NULL,
    market_cap_rank INTEGER NOT NULL,
    total_volume REAL NOT NULL,
    high_24h REAL NOT NULL,
    low_24h REAL NOT NULL,
    price_change_24h REAL NOT NULL,
    price_change_percentage_24h REAL NOT NULL,
    price_change_percentage_1h REAL,
    last_updated TEXT NOT NULL,
    cached_at INTEGER NOT NULL
);
```

**Table: ExchangeRates**
```sql
CREATE TABLE ExchangeRates (
    currency_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    unit TEXT NOT NULL,
    value REAL NOT NULL,
    type TEXT NOT NULL,
    cached_at INTEGER NOT NULL
);
```

**SharedPreferences Keys:**
- `api_key`: String - API authentication key
- `last_markets_fetch_timestamp`: Long - Last fetch time for cryptocurrency market data
- `last_exchange_rates_fetch_timestamp`: Long - Last fetch time for exchange rates

---

### 4.5 Caching Strategy

**Cache Duration:** 24 hours for all cached data

**Cache Invalidation Logic:**
1. On app startup, check cache timestamp
2. Calculate time difference: `current_time - cached_timestamp`
3. If difference > 24 hours, fetch fresh data from API
4. If difference <= 24 hours, use cached data
5. Update cache and timestamp after successful API fetch

**Implementation Notes:**
- Cache checks happen before API calls
- Failed API calls should retain cached data
- Users should be notified if using stale cached data during offline mode

---

### 4.6 Dependency Injection Setup (Koin)

**Module Organization:**
- `networkModule`: HTTP client, API services (shared - commonMain)
- `databaseModule`: Database instances, DAOs (shared with platform-specific drivers)
- `repositoryModule`: Repository implementations (shared - commonMain)
- `useCaseModule`: Business logic use cases (shared - commonMain)
- `viewModelModule`: ViewModels (shared - commonMain)
- `configModule`: LocalConfig, SharedPreferences/UserDefaults wrapper (shared - commonMain)

**Shared Module Structure (commonMain):**

**1. Network Module:**
```kotlin
val networkModule = module {
    single { createHttpClient(get()) } // HTTP client with API key
    single { MarketsApiService(get()) }
    single { ExchangeRateApiService(get()) }
    single { RemoteConfigService() }
}
```

**2. Database Module:**
```kotlin
val databaseModule = module {
    single { createDatabase() } // Platform-specific implementation
    single { get<AppDatabase>().cryptoMarketsDao() }
    single { get<AppDatabase>().exchangeRatesDao() }
}
```

**3. Repository Module:**
```kotlin
val repositoryModule = module {
    single<MarketsRepository> {
        MarketsRepositoryImpl(
            remoteDataSource = get(),
            localDataSource = get(),
            localConfig = get()
        )
    }
    single<ExchangeRateRepository> {
        ExchangeRateRepositoryImpl(
            remoteDataSource = get(),
            localDataSource = get(),
            localConfig = get()
        )
    }
    single<ConfigRepository> {
        ConfigRepositoryImpl(get(), get())
    }
}
```

**4. Use Case Module:**
```kotlin
val useCaseModule = module {
    factory { GetCryptoMarketsUseCase(get()) }
    factory { RefreshMarketsUseCase(get()) }
    factory { GetExchangeRatesUseCase(get()) }
    factory { RefreshExchangeRatesUseCase(get()) }
    factory { FetchApiKeyUseCase(get()) }
}
```

**5. ViewModel Module (Shared):**
```kotlin
val viewModelModule = module {
    factory {
        MarketsViewModel(
            getCryptoMarketsUseCase = get(),
            refreshMarketsUseCase = get()
        )
    }
    factory {
        ExchangeRateViewModel(
            getExchangeRatesUseCase = get(),
            refreshExchangeRatesUseCase = get()
        )
    }
}
```

**6. Config Module:**
```kotlin
val configModule = module {
    single { LocalConfig(get()) } // SharedPreferences/UserDefaults wrapper
}
```

**Complete Module Setup:**
```kotlin
val sharedModules = listOf(
    networkModule,
    databaseModule,
    repositoryModule,
    useCaseModule,
    viewModelModule,
    configModule
)

// Initialize Koin in shared module
fun initKoin() {
    startKoin {
        modules(sharedModules)
    }
}
```

**Platform Integration:**

**Android:**
```kotlin
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin() // Initialize shared Koin modules
    }
}
```

**iOS:**
```swift
// In AppDelegate or @main App
init() {
    KoinKt.initKoin()
}
```

**Key Principles:**
- All modules defined in `commonMain`
- Platform-specific implementations provided via `expect`/`actual`
- ViewModels are shared and injected via Koin
- Single source of truth for dependency graph
- Easy to test with mock implementations

---

## 5. Non-Functional Requirements

### 5.1 Performance
- App startup time: < 3 seconds
- API response handling: < 2 seconds
- Smooth UI rendering: 60fps minimum
- Database queries: < 100ms

### 5.2 Security
- API keys stored securely in SharedPreferences/UserDefaults
- HTTPS for all network communications
- No sensitive data logged
- Firebase Remote Config for secure key distribution

### 5.3 Reliability
- Graceful error handling for API failures
- Offline functionality using cached data
- Retry mechanism for failed network requests
- Data integrity checks for cached information

### 5.4 Usability
- Intuitive user interface
- Clear error messages
- Loading indicators during data fetch
- Responsive design for various screen sizes

### 5.5 Compatibility
- **Android:** API Level 24+ (Android 7.0+)
- **iOS:** iOS 14.0+
- Support for both portrait and landscape orientations
- Dark mode support (recommended)

---

## 6. API Requirements Summary

### 6.1 Authentication
All API requests require:
- **Header:** `Authorization: <API_KEY_VALUE>`
- **Header:** `Accept: application/json`

### 6.2 API Endpoints

| Endpoint | Method | Purpose | Cache Duration |
|----------|--------|---------|----------------|
| `/v1/assets/icons/:size` | GET | Fetch crypto icons | 24 hours |
| `/v1/exchangerate/:asset_id_base` | GET | Fetch exchange rates | 24 hours per base asset |

### 6.3 Rate Limiting
- Implement appropriate rate limiting handling
- Cache data to minimize API calls
- Show user-friendly messages if rate limits are exceeded

---

## 7. User Interface Requirements

### 7.1 Main Screen
- Display selected cryptocurrency icon
- Input field for amount
- Dropdown/selector for base cryptocurrency (default: BTC)
- List of exchange rates for various quote currencies
- Last updated timestamp
- Refresh button

### 7.2 Loading States
- Shimmer/skeleton loading for icons
- Progress indicators during API calls
- Pull-to-refresh functionality

### 7.3 Error States
- Network error messages
- Cache status indicators
- Retry action buttons
- Offline mode indicator

---

## 8. Development Phases

### Phase 1: Foundation (Week 1-2)
- Set up Kotlin Multiplatform project structure
- Configure Koin dependency injection
- Implement Clean Architecture layers
- Set up Firebase Remote Config integration
- Create LocalConfig utility class

### Phase 2: Core Features (Week 3-4)
- Implement Use Case 1: Icons API integration
- Implement Use Case 2: Exchange Rates API integration
- Database schema and caching mechanism
- SharedPreferences/UserDefaults integration

### Phase 3: UI Development (Week 5-6)
- Android UI implementation (Jetpack Compose)
- iOS UI implementation (SwiftUI)
- Loading and error states
- User interaction flows

### Phase 4: Testing & Polish (Week 7-8)
- Unit testing for business logic
- Integration testing for API and database
- UI/UX testing
- Performance optimization
- Bug fixes and refinements

---

## 9. Testing Requirements

### 9.1 Unit Tests
- Use case logic testing
- Repository implementation testing
- Cache invalidation logic testing
- Data transformation testing

### 9.2 Integration Tests
- API integration testing (mocked responses)
- Database operations testing
- Firebase Remote Config integration
- End-to-end feature flows

### 9.3 Platform-Specific Tests
- Android instrumentation tests
- iOS XCTest implementation
- UI component testing

---

## 10. Success Metrics

### 10.1 Technical Metrics
- Code coverage: > 80%
- Crash-free rate: > 99.5%
- API success rate: > 95%
- App size: < 20MB

### 10.2 User Metrics
- App load time: < 3 seconds
- User retention rate
- Daily active users
- Session duration

---

## 11. Future Enhancements (Out of Scope for v1.0)

- Price alerts and notifications
- Historical price charts
- Multiple base currency simultaneous tracking
- Favorites/watchlist functionality
- Widget support (Android/iOS)
- Price conversion calculator
- Multi-language support
- Biometric authentication
- Export data functionality

---

## 12. Dependencies and Risks

### 12.1 Dependencies
- CoinAPI service availability and reliability
- Firebase Remote Config service
- Kotlin Multiplatform ecosystem maturity
- Platform-specific SDK updates

### 12.2 Risks
- **API Rate Limiting:** Mitigate with aggressive caching strategy
- **API Cost:** Monitor usage and implement cost controls
- **KMP Compatibility:** Stay updated with KMP releases
- **Platform Fragmentation:** Extensive testing on multiple devices

### 12.3 Mitigation Strategies
- Implement comprehensive error handling
- Maintain offline-first architecture with caching
- Regular dependency updates
- Continuous integration and testing pipeline

---

## 13. Appendix

### 13.1 Glossary
- **Asset ID:** Unique identifier for a cryptocurrency (e.g., BTC, ETH)
- **Base Currency:** The cryptocurrency being queried for exchange rates
- **Quote Currency:** The currency in which the exchange rate is expressed
- **Cache Invalidation:** Process of determining when cached data is stale

### 13.2 References
- [CoinAPI Documentation](https://docs.coinapi.io/)
- [Kotlin Multiplatform Documentation](https://kotlinlang.org/docs/multiplatform.html)
- [Clean Architecture Principles](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Koin Documentation](https://insert-koin.io/)

---

## Document Approval

| Role | Name | Signature | Date |
|------|------|-----------|------|
| Product Owner | | | |
| Technical Lead | | | |
| Lead Developer | | | |
| QA Lead | | | |

---

**Document Version History**

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | October 27, 2025 | - | Initial PRD creation |

---

*End of Document*
