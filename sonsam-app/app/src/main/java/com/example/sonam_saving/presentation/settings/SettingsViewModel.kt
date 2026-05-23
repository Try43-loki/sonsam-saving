package com.example.sonam_saving.presentation.settings

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import kotlinx.coroutines.launch

class SettingsViewModel : BaseViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState()) {

    init {
        handleIntent(SettingsIntent.LoadSettings)
    }

    override fun handleIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.LoadSettings -> loadSettings()
        }
    }

    private fun loadSettings() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            // TODO: Load settings
            setState { copy(isLoading = false) }
        }
    }
}
