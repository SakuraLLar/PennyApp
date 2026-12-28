package dev.sakura.pennyapp.core.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.sakura.pennyapp.core.database.AccountDao
import dev.sakura.pennyapp.core.database.CategoryDao
import dev.sakura.pennyapp.core.database.PennyDatabase
import dev.sakura.pennyapp.core.database.TransactionDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): PennyDatabase =
        Room.databaseBuilder(
            context,
            PennyDatabase::class.java,
            "penny_database",
        ).build()

    @Provides
    fun provideAccountDao(database: PennyDatabase): AccountDao =
        database.accountDao()

    @Provides
    fun provideCategoryDao(database: PennyDatabase): CategoryDao =
        database.categoryDao()

    @Provides
    fun provideTransactionDao(database: PennyDatabase): TransactionDao =
        database.transactionDao()
}
