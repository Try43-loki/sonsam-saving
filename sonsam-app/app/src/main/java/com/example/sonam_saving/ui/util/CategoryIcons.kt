package com.example.sonam_saving.ui.util

/**
 * Maps category names to emoji because the API does not send icons.
 * Unknown categories fall back to a generic wallet emoji.
 */
object CategoryIcons {

    private val emojiByName = mapOf(
        "Salary" to "💼",
        "Freelance" to "💻",
        "Gift" to "🎁",
        "Transfer In" to "📥",
        "Transfer Out" to "📤",
        "Food" to "🍔",
        "Transport" to "🚗",
        "Shopping" to "🛍️",
        "Bills" to "⚡",
        "Entertainment" to "🎬",
        "Health" to "🏥",
        "Education" to "📚"
    )

    fun emojiFor(categoryName: String): String = emojiByName[categoryName] ?: "💰"
}
