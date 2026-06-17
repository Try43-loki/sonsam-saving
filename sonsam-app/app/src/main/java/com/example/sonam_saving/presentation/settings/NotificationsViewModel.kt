package com.example.sonam_saving.presentation.settings

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.model.AppNotification
import com.example.sonam_saving.domain.repository.FinanceRepository
import kotlinx.coroutines.launch

data class NotificationsState(
    val isLoading: Boolean = true,
    val items: List<AppNotification> = emptyList(),
    val error: String? = null
) {
    val unreadCount: Int get() = items.count { !it.isRead }
}

sealed interface NotificationsIntent {
    data object Load : NotificationsIntent
    data class MarkRead(val id: String) : NotificationsIntent
    data object MarkAllRead : NotificationsIntent
}

class NotificationsViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<NotificationsState, NotificationsIntent, Nothing>(NotificationsState()) {

    init {
        handleIntent(NotificationsIntent.Load)
    }

    override fun handleIntent(intent: NotificationsIntent) {
        when (intent) {
            NotificationsIntent.Load -> load()
            is NotificationsIntent.MarkRead -> markRead(intent.id)
            NotificationsIntent.MarkAllRead -> markAllRead()
        }
    }

    private fun load() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            when (val r = repository.getNotifications()) {
                is Result.Success -> setState { copy(isLoading = false, items = r.data) }
                is Result.Error -> setState { copy(isLoading = false, error = r.message) }
                else -> setState { copy(isLoading = false) }
            }
        }
    }

    private fun markRead(id: String) {
        // Optimistic update, then call API.
        setState { copy(items = items.map { if (it.id == id) it.copy(isRead = true) else it }) }
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    private fun markAllRead() {
        setState { copy(items = items.map { it.copy(isRead = true) }) }
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }
}
