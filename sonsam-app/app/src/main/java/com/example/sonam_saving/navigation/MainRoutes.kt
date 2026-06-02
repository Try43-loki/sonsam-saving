package com.example.sonam_saving.navigation

/**
 * Route names for the logged-in part of the app (bottom tabs + detail screens).
 */
object MainRoutes {
    const val MAIN = "main"
    const val DASHBOARD = "dashboard"
    const val TRANSACTIONS = "transactions"
    const val TRANSACTION_DETAIL = "transaction_detail/{transactionId}"
    const val TRANSACTION_ADD = "transaction_add?type={type}"
    const val TRANSACTION_EDIT = "transaction_edit/{transactionId}"
    const val ANALYTICS = "analytics"
    const val SETTINGS = "settings"
    const val CATEGORIES = "categories"
    const val TRANSFER = "transfer"
    const val NOTIFICATIONS = "notifications"

    fun transactionDetail(id: String) = "transaction_detail/$id"
    fun transactionAdd(type: String) = "transaction_add?type=$type"
    fun transactionEdit(id: String) = "transaction_edit/$id"
}
