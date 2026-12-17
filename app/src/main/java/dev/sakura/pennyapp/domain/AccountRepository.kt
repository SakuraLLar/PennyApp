package dev.sakura.pennyapp.domain

import dev.sakura.pennyapp.core.model.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    suspend fun getById(id: Long): Account?
    fun observeActive(): Flow<List<Account>>
}
