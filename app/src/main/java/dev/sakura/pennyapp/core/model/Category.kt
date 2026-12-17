package dev.sakura.pennyapp.core.model

enum class TransactionType {
    INCOME,
    EXPENSE,
}

data class Category(
    val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val isActive: Boolean = true,
)
