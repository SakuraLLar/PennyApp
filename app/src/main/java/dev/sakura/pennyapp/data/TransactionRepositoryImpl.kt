package dev.sakura.pennyapp.data

import dev.sakura.pennyapp.core.database.TransactionDao
import dev.sakura.pennyapp.core.database.TransactionEntity
import dev.sakura.pennyapp.core.model.Transaction
import dev.sakura.pennyapp.domain.TransactionRepository
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao,
) : TransactionRepository {
    override suspend fun add(transaction: Transaction) {
        dao.insert(
            TransactionEntity(
                id = transaction.id,
                accountId = transaction.accountId,
                categoryId = transaction.categoryId,
                type = transaction.type.name,
                amountMinor = transaction.amountMinor,
                note = transaction.note,
                occurredAtEpochMillis = transaction.occurredAtEpochMillis,
            )
        )
    }
}
