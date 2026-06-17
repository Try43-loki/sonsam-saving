package com.example.sonam_saving.presentation.settings

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.model.NotificationSettings
import com.example.sonam_saving.domain.repository.FinanceRepository
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class NotificationSettingsState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val transferAlert: Boolean = true,
    val lowBalanceAlert: Boolean = false,
    val monthlyReport: Boolean = true,
    val threshold: String = "0",
    val error: String? = null
)

sealed interface NotificationSettingsIntent {
    data class SetTransferAlert(val value: Boolean) : NotificationSettingsIntent
    data class SetLowBalanceAlert(val value: Boolean) : NotificationSettingsIntent
    data class SetMonthlyReport(val value: Boolean) : NotificationSettingsIntent
    data class SetThreshold(val value: String) : NotificationSettingsIntent
    data object Save : NotificationSettingsIntent
}

sealed interface NotificationSettingsEffect {
    data object Saved : NotificationSettingsEffect
    data class ShowError(val message: String) : NotificationSettingsEffect
}

class NotificationSettingsViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<NotificationSettingsState, NotificationSettingsIntent, NotificationSettingsEffect>(
    NotificationSettingsState()
) {

    init {
        viewModelScope.launch {
            when (val r = repository.getNotificationSettings()) {
                is Result.Success -> setState {
                    copy(
                        isLoading = false,
                        transferAlert = r.data.transferAlert,
                        lowBalanceAlert = r.data.lowBalanceAlert,
                        monthlyReport = r.data.monthlyReport,
                        threshold = r.data.lowBalanceThreshold.toPlainString()
                    )
                }
                else -> setState { copy(isLoading = false) }
            }
        }
    }

    override fun handleIntent(intent: NotificationSettingsIntent) {
        when (intent) {
            is NotificationSettingsIntent.SetTransferAlert -> setState { copy(transferAlert = intent.value) }
            is NotificationSettingsIntent.SetLowBalanceAlert -> setState { copy(lowBalanceAlert = intent.value) }
            is NotificationSettingsIntent.SetMonthlyReport -> setState { copy(monthlyReport = intent.value) }
            is NotificationSettingsIntent.SetThreshold ->
                setState { copy(threshold = intent.value.filter { c -> c.isDigit() || c == '.' }) }
            NotificationSettingsIntent.Save -> save()
        }
    }

    private fun save() {
        val s = state.value
        val threshold = if (s.lowBalanceAlert) (s.threshold.toBigDecimalOrNull() ?: BigDecimal.ZERO) else BigDecimal.ZERO
        viewModelScope.launch {
            setState { copy(isSaving = true, error = null) }
            val settings = NotificationSettings(
                transferAlert = s.transferAlert,
                monthlyReport = s.monthlyReport,
                lowBalanceAlert = s.lowBalanceAlert,
                lowBalanceThreshold = threshold
            )
            when (val r = repository.saveNotificationSettings(settings)) {
                is Result.Success -> {
                    setState { copy(isSaving = false) }
                    sendEffect(NotificationSettingsEffect.Saved)
                }
                is Result.Error -> {
                    setState { copy(isSaving = false, error = r.message) }
                    sendEffect(NotificationSettingsEffect.ShowError(r.message))
                }
                else -> setState { copy(isSaving = false) }
            }
        }
    }
}
