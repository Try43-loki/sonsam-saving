package com.example.sonam_saving.presentation.qr

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.di.ServiceLocator
import com.example.sonam_saving.domain.model.AccountQr
import com.example.sonam_saving.domain.repository.FinanceRepository
import kotlinx.coroutines.launch

data class MyQrState(
    val isLoading: Boolean = true,
    val qr: AccountQr? = null,
    val error: String? = null
)

sealed interface MyQrIntent {
    data object Load : MyQrIntent
}

class MyQrViewModel(
    private val repository: FinanceRepository = ServiceLocator.finance
) : BaseViewModel<MyQrState, MyQrIntent, Nothing>(MyQrState()) {

    init {
        handleIntent(MyQrIntent.Load)
    }

    override fun handleIntent(intent: MyQrIntent) {
        if (intent !is MyQrIntent.Load) return
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            when (val r = repository.getAccountQr()) {
                is Result.Success -> setState { copy(isLoading = false, qr = r.data) }
                is Result.Error -> setState { copy(isLoading = false, error = r.message) }
                else -> setState { copy(isLoading = false) }
            }
        }
    }
}
