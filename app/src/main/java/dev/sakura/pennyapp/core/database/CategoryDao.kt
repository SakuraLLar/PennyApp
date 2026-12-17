package dev.sakura.pennyapp.core.database

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getByID(id: Long): CategoryEntity?

    @Query(
        """
        SELECT * FROM categories
        WHERE isActive = 1 AND type = :type
        ORDER BY name
    """
    )
    fun observeActiveByType(type: String): Flow<List<CategoryEntity>>
}
