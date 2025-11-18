package com.alfikri.rizky.zenithchain.core.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

actual open class BaseViewModel: ViewModel()  {

    actual val scope = viewModelScope
}