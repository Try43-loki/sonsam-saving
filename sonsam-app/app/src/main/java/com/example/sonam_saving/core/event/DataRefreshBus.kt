package com.example.sonam_saving.core.event

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object DataRefreshBus {
    private val _version = MutableStateFlow(0L)
    val version: StateFlow<Long> = _version

    fun notifyChanged() {
        _version.value += 1
    }
}
