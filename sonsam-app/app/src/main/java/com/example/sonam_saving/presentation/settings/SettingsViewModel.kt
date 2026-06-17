package com.example.sonam_saving.presentation.settings

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.repository.FinanceRepository
import com.example.sonam_saving.domain.model.AccountQr
import com.example.sonam_saving.domain.model.NotificationSettings
import com.example.sonam_saving.domain.model.UserProfile
import kotlinx.coroutines.launch

data class SettingsState(
    val isLoading: Boolean = true,
    val user: UserProfile? = null,
    val qr: AccountQr? = null,
    val notificationSettings: NotificationSettings? = null
)

sealed interface SettingsIntent {
    data object Load : SettingsIntent
}

class SettingsViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<SettingsState, SettingsIntent, Nothing>(SettingsState()) {

    init {
        handleIntent(SettingsIntent.Load)
    }

    override fun handleIntent(intent: SettingsIntent) {
        if (intent is SettingsIntent.Load) {
            viewModelScope.launch {
                setState { copy(isLoading = true) }
                val user = repository.getUserProfile()
                val qr = repository.getAccountQr()
                val settings = repository.getNotificationSettings()
                if (user is Result.Success && qr is Result.Success && settings is Result.Success) {
                    setState {
                        copy(isLoading = false, user = user.data, qr = qr.data, notificationSettings = settings.data)
                    }
                } else {
                    setState { copy(isLoading = false) }
                }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { ServiceLocator.pushRepository.unregisterCurrentToken() }
            runCatching { ServiceLocator.authRepository.logout() }
            ServiceLocator.tokenStore.clearAll()
            onDone()
        }
    }
}
