package dev.sakura.pennyapp.domain

import dev.sakura.pennyapp.core.model.Transaction

interface TransactionRepository {
    suspend fun add(transaction: Transaction)
}
