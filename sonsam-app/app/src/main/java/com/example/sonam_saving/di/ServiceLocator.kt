package com.example.sonam_saving.di

import android.content.Context
import com.example.sonam_saving.core.session.SessionManager
import com.example.sonam_saving.data.local.TokenStore
import com.example.sonam_saving.data.mock.MockFinanceRepository
import com.example.sonam_saving.data.mock.MockUiConfig
import com.example.sonam_saving.data.remote.RetrofitClient
import com.example.sonam_saving.data.repository.ApiFinanceRepository
import com.example.sonam_saving.data.repository.AuthRepository
import com.example.sonam_saving.data.repository.PushRepository
import com.example.sonam_saving.domain.repository.FinanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object ServiceLocator {

    private lateinit var appContext: Context
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val tokenStore: TokenStore by lazy { TokenStore(appContext) }

    private val retrofitClient: RetrofitClient by lazy {
        RetrofitClient(appContext) {
            scope.launch { SessionManager.emitUnauthorized() }
        }
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(retrofitClient.getAuthApiService(), tokenStore)
    }

    val pushRepository: PushRepository by lazy {
        PushRepository(retrofitClient.getDeviceApiService())
    }

    val finance: FinanceRepository by lazy {
        if (MockUiConfig.USE_MOCK_DATA) {
            MockFinanceRepository()
        } else {
            ApiFinanceRepository(
                userApi = retrofitClient.getUserApiService(),
                accountApi = retrofitClient.getAccountApiService(),
                categoryApi = retrofitClient.getCategoryApiService(),
                transactionApi = retrofitClient.getTransactionApiService(),
                transferApi = retrofitClient.getTransferApiService(),
                notificationApi = retrofitClient.getNotificationApiService(),
                dashboardApi = retrofitClient.getDashboardApiService(),
                reportApi = retrofitClient.getReportApiService()
            )
        }
    }
}
