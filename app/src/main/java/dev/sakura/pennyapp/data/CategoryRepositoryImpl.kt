package dev.sakura.pennyapp.data

import dev.sakura.pennyapp.core.database.CategoryDao
import dev.sakura.pennyapp.core.database.CategoryEntity
import dev.sakura.pennyapp.core.model.Category
import dev.sakura.pennyapp.core.model.TransactionType
import dev.sakura.pennyapp.domain.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao,
) : CategoryRepository {
    override suspend fun getById(id: Long): Category? =
        dao.getById(id)?.toDomain()

    override fun observeActiveByType(type: TransactionType): Flow<List<Category>> =
        dao.observeActiveByType(type.name).map { categories ->
            categories.map(CategoryEntity::toDomain)
        }
}

private fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name,
    type = TransactionType.valueOf(type),
    isActive = isActive,
)
