package dev.sakura.pennyapp.core.model

data class Transaction(
    val id: Long = 0,
    val accountId: Long,
    val categoryId : Long?,
    val type: TransactionType,
    val amountMinor: Long,
    val note: String?,
    val occurredAtEpochMillis: Long,
)
