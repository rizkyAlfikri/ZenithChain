# ZenithChain ProGuard Rules
# Keep this file up to date with your dependencies

# ===== General Android Rules =====
-keepattributes *Annotation*, InnerClasses
-keepattributes Signature, Exception, SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# ===== Kotlin =====
# Keep Kotlin metadata for reflection
-keep class kotlin.Metadata { *; }
-keep class kotlin.reflect.** { *; }

# Keep Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# ===== Kotlinx Serialization =====
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep Serializers
-keep,includedescriptorclasses class com.alfikri.rizky.zenithchain.**$$serializer { *; }
-keepclassmembers class com.alfikri.rizky.zenithchain.** {
    *** Companion;
}
-keepclasseswithmembers class com.alfikri.rizky.zenithchain.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep data classes for serialization
-keep @kotlinx.serialization.Serializable class ** { *; }

# ===== Ktor Client =====
-keep class io.ktor.** { *; }
-keep class kotlinx.coroutines.** { *; }
-dontwarn io.ktor.**
-dontwarn kotlinx.atomicfu.**
-dontwarn org.slf4j.**

# Keep HTTP client engine
-keep class io.ktor.client.engine.** { *; }
-keep class io.ktor.client.plugins.** { *; }

# ===== Koin Dependency Injection =====
-keep class org.koin.** { *; }
-keep class org.koin.core.** { *; }
-keep class org.koin.dsl.** { *; }

# Keep all Koin modules
-keep class * extends org.koin.core.module.Module { *; }

# Keep classes with Koin annotations
-keep @org.koin.core.annotation.* class * { *; }

# ===== SQLDelight =====
-keep class app.cash.sqldelight.** { *; }
-keep class com.alfikri.rizky.zenithchain.database.** { *; }
-keepclassmembers class * extends com.squareup.sqldelight.db.SqlDriver { *; }

# ===== Firebase =====
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Keep Firebase Remote Config
-keep class com.google.firebase.remoteconfig.** { *; }

# Keep Firebase Crashlytics
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception
-keep class com.google.firebase.crashlytics.** { *; }

# ===== Jetpack Compose =====
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }

# Keep Composable functions
-keep @androidx.compose.runtime.Composable class * { *; }
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}

# ===== ViewModel & Lifecycle =====
-keep class androidx.lifecycle.** { *; }
-keep class androidx.savedstate.** { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# ===== App-specific Rules =====
# Keep all domain models
-keep class com.alfikri.rizky.zenithchain.**.domain.model.** { *; }

# Keep all DTOs
-keep class com.alfikri.rizky.zenithchain.**.dto.** { *; }

# Keep all API services
-keep class com.alfikri.rizky.zenithchain.**.remote.** { *; }

# Keep all ViewModels
-keep class com.alfikri.rizky.zenithchain.**.presentation.** { *; }

# Keep all use cases
-keep class com.alfikri.rizky.zenithchain.**.usecase.** { *; }

# Keep all repositories
-keep class com.alfikri.rizky.zenithchain.**.repository.** { *; }

# ===== Debugging (Remove in production) =====
# Uncomment for debugging ProGuard issues
# -printconfiguration proguard-config.txt
# -printmapping proguard-mapping.txt
# -printseeds proguard-seeds.txt
# -printusage proguard-usage.txt

# ===== Optimization =====
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-verbose

# Don't optimize away null checks
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkNotNull(java.lang.Object);
    static void checkNotNull(java.lang.Object, java.lang.String);
    static void checkNotNullParameter(java.lang.Object, java.lang.String);
}

# Remove logging in release builds (optional - uncomment if desired)
# -assumenosideeffects class android.util.Log {
#     public static *** d(...);
#     public static *** v(...);
#     public static *** i(...);
# }
