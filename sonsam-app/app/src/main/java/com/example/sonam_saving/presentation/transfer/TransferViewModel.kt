package com.example.sonam_saving.presentation.transfer

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.model.TransferHistoryItem
import com.example.sonam_saving.domain.repository.FinanceRepository
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class TransferState(
    val accountNumber: String = "",
    val amount: String = "",
    val note: String = "",
    val isSending: Boolean = false,
    val error: String? = null,
    val history: List<TransferHistoryItem> = emptyList()
)

sealed interface TransferIntent {
    data class SetAccount(val value: String) : TransferIntent
    data class SetAmount(val value: String) : TransferIntent
    data class SetNote(val value: String) : TransferIntent
    data object Send : TransferIntent
}

sealed interface TransferEffect {
    data class Sent(val receiverName: String, val amount: BigDecimal) : TransferEffect
}

class TransferViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<TransferState, TransferIntent, TransferEffect>(TransferState()) {

    private val accountRegex = Regex("ACC-\\d{8}-\\d{5}")

    init {
        loadHistory()
    }

    override fun handleIntent(intent: TransferIntent) {
        when (intent) {
            is TransferIntent.SetAccount -> setState { copy(accountNumber = intent.value, error = null) }
            is TransferIntent.SetAmount -> setState { copy(amount = intent.value.filter { c -> c.isDigit() || c == '.' }, error = null) }
            is TransferIntent.SetNote -> setState { copy(note = intent.value) }
            TransferIntent.Send -> send()
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            when (val r = repository.getTransferHistory()) {
                is Result.Success -> setState { copy(history = r.data) }
                else -> Unit
            }
        }
    }

    private fun send() {
        val s = state.value
        if (!accountRegex.matches(s.accountNumber.trim())) {
            setState { copy(error = "Enter a valid account number (ACC-XXXXXXXX-XXXXX)") }
            return
        }
        val amount = s.amount.toBigDecimalOrNull()
        if (amount == null || amount <= BigDecimal.ZERO) {
            setState { copy(error = "Enter a valid amount") }
            return
        }
        viewModelScope.launch {
            setState { copy(isSending = true, error = null) }
            when (val r = repository.createTransfer(s.accountNumber.trim(), amount, s.note.ifBlank { null })) {
                is Result.Success -> {
                    setState { copy(isSending = false, amount = "", note = "", accountNumber = "") }
                    sendEffect(TransferEffect.Sent(r.data.receiverName, r.data.amount))
                    loadHistory()
                }
                is Result.Error -> setState { copy(isSending = false, error = r.message) }
                is Result.Unauthorized -> setState { copy(isSending = false, error = "Session expired") }
                else -> setState { copy(isSending = false) }
            }
        }
    }
}
