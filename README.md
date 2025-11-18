# ZenithChain - Cryptocurrency Exchange Rate App

A production-ready Kotlin Multiplatform Mobile (KMM) application demonstrating modern mobile architecture patterns and cross-platform development best practices.

## Overview

ZenithChain is a cryptocurrency exchange rate application that provides real-time market data with robust offline capabilities. The project showcases **code sharing between Android and iOS platforms** while maintaining native UI experiences, demonstrating advanced mobile development techniques suitable for enterprise applications.

<img width="301" height="649" alt="Screenshot 2025-11-18 at 7 18 54 PM" src="https://github.com/user-attachments/assets/43ca51b2-8002-4a58-bbbf-1ea88ca52da7" />
<img width="301" height="649" alt="Screenshot 2025-11-18 at 7 18 49 PM" src="https://github.com/user-attachments/assets/9bcef24f-360b-4e07-90d7-5862bfc5c439" />
<img width="301" height="649" alt="Screenshot 2025-11-18 at 7 20 13 PM" src="https://github.com/user-attachments/assets/f5e60ae6-db46-4e6c-aad9-c7ee4afd7ce7" />
<img width="301" height="649" alt="Screenshot 2025-11-18 at 7 19 10 PM" src="https://github.com/user-attachments/assets/a6ee5fb5-db3e-4289-9ae7-03ef2246779e" />
<img width="301" height="649" alt="Screenshot 2025-11-18 at 7 21 38 PM" src="https://github.com/user-attachments/assets/739614e0-0d58-4971-b891-fc77c8b3b772" />


## Why This Project Stands Out

### 1. **Modern Architecture**
- **Clean Architecture** with clear separation of concerns (Domain, Data, Presentation layers)
- **MVVM pattern** with shared ViewModels across platforms
- **Feature-based modularization** for scalability and maintainability
- **Dependency Inversion** - all layers communicate through abstractions

### 2. **Cross-Platform Excellence**
- **Kotlin Multiplatform Mobile (KMM)** - Share business logic, reduce code duplication
- **Native UI**: Jetpack Compose (Android) + SwiftUI (iOS)
- **Shared ViewModels** in common code with platform-specific UI bindings
- **expect/actual pattern** for platform-specific implementations

### 3. **Production-Ready Features**
- **Offline-First Architecture** with 24-hour intelligent caching
- **Firebase Remote Config** for secure API key management
- **Reactive UI** using Kotlin Flows (StateFlow/SharedFlow)
- **Graceful error handling** and network resilience

### 4. **Industry Best Practices**
- **Dependency Injection** with Koin
- **Repository Pattern** with clean data layer abstraction
- **Use Cases** for business logic encapsulation
- **Type-safe navigation** and configuration
- **Comprehensive caching strategy** with timestamp-based invalidation

## Technology Stack

### Core Technologies
| Category | Technology |
|----------|------------|
| **Language** | Kotlin Multiplatform |
| **Architecture** | Clean Architecture + MVVM |
| **Dependency Injection** | Koin |
| **Networking** | Ktor Client |
| **Database** | SQLDelight / Room |
| **Serialization** | Kotlinx Serialization |
| **Async** | Kotlin Coroutines + Flow |
| **Configuration** | Firebase Remote Config |

### Platform-Specific
| Platform | UI Framework | Version |
|----------|--------------|---------|
| **Android** | Jetpack Compose + Material 3 | Android 8+ (API 24+) |
| **iOS** | SwiftUI | iOS 14+ |

### Key Libraries
- **Ktor Client** - Type-safe HTTP client for API integration
- **SQLDelight** - Type-safe SQL for multiplatform persistence
- **Koin** - Lightweight dependency injection
- **Kotlinx Serialization** - Multiplatform JSON parsing
- **Kotlin Coroutines** - Asynchronous programming

## Architecture

### Layer Structure

```
┌─────────────────────────────────────────────────┐
│         Presentation Layer (Shared VM)          │
│  ┌──────────────────────────────────────────┐   │
│  │   ViewModels (StateFlow/SharedFlow)      │   │
│  │   UI State Models                        │   │
│  └──────────────────────────────────────────┘   │
└─────────────────────────────────────────────────┘
         ▲                           ▲
         │                           │
┌─────────────────┐         ┌─────────────────┐
│  Android UI     │         │    iOS UI       │
│  Jetpack        │         │    SwiftUI      │
│  Compose        │         │                 │
└─────────────────┘         └─────────────────┘

┌─────────────────────────────────────────────────┐
│           Domain Layer (Shared)                 │
│  ┌──────────────────────────────────────────┐   │
│  │   Use Cases (Business Logic)             │   │
│  │   Domain Models                          │   │
│  │   Repository Interfaces                  │   │
│  └──────────────────────────────────────────┘   │
└─────────────────────────────────────────────────┘
                     ▲
                     │
┌─────────────────────────────────────────────────┐
│              Data Layer (Shared)                │
│  ┌──────────────────────────────────────────┐   │
│  │   Repository Implementations             │   │
│  │   Remote Data Sources (API)              │   │
│  │   Local Data Sources (DB)                │   │
│  │   Cache Management                       │   │
│  └──────────────────────────────────────────┘   │
└─────────────────────────────────────────────────┘
```

### Project Structure

```
ZenithChain/
├── shared/                     # Kotlin Multiplatform Module
│   └── src/
│       ├── commonMain/         # Shared business logic
│       │   ├── features/       # Feature modules
│       │   │   ├── markets/    # Crypto markets feature
│       │   │   │   ├── domain/
│       │   │   │   ├── data/
│       │   │   │   ├── presentation/
│       │   │   │   └── di/
│       │   │   ├── exchangerate/
│       │   │   └── config/
│       │   └── core/           # Shared utilities
│       ├── androidMain/        # Android-specific code
│       └── iosMain/            # iOS-specific code
├── androidApp/                 # Android UI (Compose)
└── iosApp/                     # iOS UI (SwiftUI)
```

## Key Features

### 1. Real-Time Cryptocurrency Data
- Live market data from CoinGecko API
- Support for 100+ cryptocurrencies
- Price changes, market cap, volume, and 24h statistics

### 2. Intelligent Caching System
- **24-hour cache duration** for optimal data freshness
- **Timestamp-based invalidation** with SharedPreferences/UserDefaults
- **Offline-first approach** - display cached data instantly
- **Background refresh** for stale data
- **Graceful degradation** during network failures

### 3. Secure Configuration Management
- API keys managed via **Firebase Remote Config**
- No hardcoded secrets in codebase
- Runtime configuration updates

### 4. Cross-Platform Shared Logic
- **Single codebase** for business logic
- **Shared ViewModels** with reactive state management
- Platform-specific UI implementations
- ~70% code sharing between platforms

## API Integration

### Endpoints Used
1. **Cryptocurrency Markets** - `/api/v3/coins/markets`
   - Market data, prices, rankings

2. **Exchange Rates** - `/api/v3/exchange_rates`
   - Cryptocurrency-to-cryptocurrency rates
   - Filtered to crypto-only (excluding fiat)

### Caching Strategy
- Cache validity: **24 hours**
- Cache check on every data request
- Automatic background refresh
- Persistent storage with SQLDelight

## Setup Instructions

### Prerequisites
- **Android Studio** Arctic Fox or later
- **Xcode** 13+ (for iOS development)
- **JDK** 17+
- **CocoaPods** (for iOS dependencies)
- **Firebase** account with Remote Config enabled

### Android Setup
```bash
# Clone the repository
git clone <repository-url>

# Build the project
./gradlew build

# Run Android app
./gradlew :androidApp:installDebug

# Or open in Android Studio and run
```

### iOS Setup
```bash
# Build shared framework first
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64

# Open iOS project in Xcode
open iosApp/iosApp.xcodeproj

# Build and run in Xcode
```

### Configuration
1. Create a Firebase project
2. Add Firebase configuration files:
   - `google-services.json` (Android) → `androidApp/`
   - `GoogleService-Info.plist` (iOS) → `iosApp/iosApp/`
3. Add `API_KEY` parameter in Firebase Remote Config
4. Set the CoinGecko API key value

## Build Commands

```bash
# Clean build
./gradlew clean

# Build all modules
./gradlew build

# Android-specific
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:testDebugUnitTest

# Shared module tests
./gradlew :shared:test

# iOS frameworks
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
./gradlew :shared:linkDebugFrameworkIosArm64
```

## Testing Strategy

- **Unit Tests** for use cases and business logic
- **Repository Tests** with mocked data sources
- **Integration Tests** for API clients
- **Platform-specific tests** for database implementations
- Target: **>80% code coverage**

## What I Learned / Demonstrated

### Technical Skills
- Cross-platform mobile development with KMM
- Clean Architecture implementation at scale
- Reactive programming with Kotlin Flows
- Offline-first mobile architecture
- Type-safe database operations
- Network layer design and error handling
- Dependency injection patterns
- Platform-specific API bridging (expect/actual)

### Software Engineering Practices
- SOLID principles in mobile development
- Feature-based modularization
- Separation of concerns
- Repository pattern
- Use case pattern
- Cache invalidation strategies
- Configuration management
- Code reusability across platforms

## Performance Highlights

- **Fast Startup**: Cached data displayed immediately
- **Reduced API Calls**: 24-hour cache minimizes network usage
- **Native Performance**: Platform-specific UI with shared logic
- **Memory Efficient**: Proper lifecycle management with ViewModels
- **Reactive Updates**: Flow-based state management

## Future Enhancements

- [ ] Add price alerts and notifications
- [ ] Implement charts for historical price data
- [ ] Add portfolio tracking functionality
- [ ] Support for multiple fiat currencies
- [ ] Dark mode theme support
- [ ] Widget support (Android/iOS)
- [ ] Pull-to-refresh functionality
- [ ] Advanced filtering and sorting

## Contact

**Rizky Rachmat Alfikri**

For questions or collaboration opportunities, please reach out via [your contact method].

---

## License

[Specify your license here]

---

**Note for Recruiters**: This project demonstrates production-ready mobile development skills including cross-platform architecture, clean code principles, modern Android/iOS development, and enterprise-level application design patterns.
