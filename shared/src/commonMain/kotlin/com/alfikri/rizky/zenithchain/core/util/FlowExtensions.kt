package com.alfikri.rizky.zenithchain.core.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FlowWrapper<T>(private val stateFlow: StateFlow<T>) {
    fun subscribe(
        onEach: (T) -> Unit,
        onComplete: () -> Unit = {},
        onThrow: (Throwable) -> Unit = {}
    ): Closeable {
        val job = CoroutineScope(Dispatchers.Main).launch {
            try {
                stateFlow.collect { value ->
                    onEach(value)
                }
                onComplete()
            } catch (e: Throwable) {
                onThrow(e)
            }
        }
        return object : Closeable {
            override fun close() {
                job.cancel()
            }
        }
    }
}

interface Closeable {
    fun close()
}

fun <T> StateFlow<T>.wrap() = FlowWrapper(this)