package dev.sakura.pennyapp.data

import dev.sakura.pennyapp.core.database.AccountDao
import dev.sakura.pennyapp.core.database.AccountEntity
import dev.sakura.pennyapp.core.model.Account
import dev.sakura.pennyapp.domain.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AccountRepositoryImpl @Inject constructor(
    private val dao: AccountDao,
) : AccountRepository {
    override suspend fun getById(id: Long): Account? =
        dao.getById(id)?.toDomain()

    override fun observeActive(): Flow<List<Account>> =
        dao.observeActive().map { accounts ->
            accounts.map(AccountEntity::toDomain)
        }
}

private fun AccountEntity.toDomain() = Account(
    id = id,
    name = name,
    currencyCode = currencyCode,
    isActive = isActive,
)
