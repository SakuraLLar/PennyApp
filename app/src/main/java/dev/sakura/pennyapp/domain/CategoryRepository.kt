package dev.sakura.pennyapp.domain

import dev.sakura.pennyapp.core.model.Category
import dev.sakura.pennyapp.core.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    suspend fun getById(id: Long): Category?
    fun observeActiveByType(type: TransactionType): Flow<List<Category>>
}
