package com.example.sonam_saving.data.mock

/**
 * Switches the app into "UI preview" mode while we design screens before hooking up the real API.
 *
 * - [USE_MOCK_DATA]: ViewModels read from [MockFinanceRepository] instead of Retrofit.
 * - [SKIP_AUTH_FOR_PREVIEW]: App opens straight on the main tabs (Home) so you can review UI faster.
 *   Set to false when you want to test the login flow again.
 */
object MockUiConfig {
    const val USE_MOCK_DATA = true
    const val SKIP_AUTH_FOR_PREVIEW = true
}
