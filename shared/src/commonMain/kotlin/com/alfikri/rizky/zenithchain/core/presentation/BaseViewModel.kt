package com.alfikri.rizky.zenithchain.core.presentation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Base ViewModel for shared presentation logic across Android and iOS platforms.
 *
 * This class provides common functionality for all ViewModels including:
 * - Coroutine scope management with proper lifecycle handling
 * - StateFlow utilities for reactive state management
 * - Cleanup mechanism for resource management
 *
 * Platform-specific ViewModels can extend this class to share business logic
 * while maintaining platform-specific UI integration patterns.
 */
expect open class BaseViewModel() {
    val scope: CoroutineScope
}
