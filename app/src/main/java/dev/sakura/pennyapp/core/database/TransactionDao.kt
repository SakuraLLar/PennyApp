package dev.sakura.pennyapp.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Query("""
        SELECT * FROM transactions
        WHERE accountId = :accountId
        ORDER BY occurredAtEpochMillis DESC
    """)
    fun observeByAccount(accountId: Long): Flow<List<TransactionEntity>>
}

data class AccountBalanceRow(
    val accountId: Long,
    val balanceMinor: Long,
)
