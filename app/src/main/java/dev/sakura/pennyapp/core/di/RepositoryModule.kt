package dev.sakura.pennyapp.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sakura.pennyapp.data.AccountRepositoryImpl
import dev.sakura.pennyapp.data.CategoryRepositoryImpl
import dev.sakura.pennyapp.data.TransactionRepositoryImpl
import dev.sakura.pennyapp.domain.AccountRepository
import dev.sakura.pennyapp.domain.CategoryRepository
import dev.sakura.pennyapp.domain.TransactionRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindAccountRepository(
        implementation: AccountRepositoryImpl,
    ): AccountRepository

    @Binds
    abstract fun bindCategoryRepository(
        implementation: CategoryRepositoryImpl,
    ): CategoryRepository

    @Binds
    abstract fun bindTransactionRepository(
        implementation: TransactionRepositoryImpl,
    ): TransactionRepository
}
