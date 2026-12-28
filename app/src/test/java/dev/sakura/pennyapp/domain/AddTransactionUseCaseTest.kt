package dev.sakura.pennyapp.domain

import dev.sakura.pennyapp.core.model.Account
import dev.sakura.pennyapp.core.model.Category
import dev.sakura.pennyapp.core.model.Transaction
import dev.sakura.pennyapp.core.model.TransactionType
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class AddTransactionUseCaseTest {

    private val savedTransactions = mutableListOf<Transaction>()

    private var account: Account? =
        Account(id = 1, name = "Основной", currencyCode = "EUR")

    private var category: Category? =
        Category(id = 1, name = "Покупки", type = TransactionType.EXPENSE)

    private val transactionRepository = object : TransactionRepository {
        override suspend fun add(transaction: Transaction) {
            savedTransactions += transaction
        }
    }

    private val accountRepository = object : AccountRepository {
        override suspend fun getById(id: Long): Account? =
            account?.takeIf { it.id == id }

        override fun observeActive(): Flow<List<Account>> =
            flowOf(listOfNotNull(account))
    }

    private val categoryRepository = object : CategoryRepository {
        override suspend fun getById(id: Long): Category? =
            category?.takeIf { it.id == id }

        override fun observeActiveByType(type: TransactionType): Flow<List<Category>> =
            flowOf(listOfNotNull(category?.takeIf { it.type == type }))
    }

    private lateinit var useCase: AddTransactionUseCase

    @Before
    fun setUp() {
        savedTransactions.clear()
        account = Account(id = 1, name = "Основной", currencyCode = "EUR")
        category = Category(id = 1, name = "Покупки", type = TransactionType.EXPENSE)

        useCase = AddTransactionUseCase(
            repository = transactionRepository,
            accountRepository = accountRepository,
            categoryRepository = categoryRepository
        )
    }

    @Test
    fun `сохраняет расход без категории и обрезает заметку`() = runTest {
        useCase(input(categoryId = null, note = "  Обед  "))

        val saved = savedTransactions.single()
        assertEquals(TransactionType.EXPENSE, saved.type)
        assertEquals(1250L, saved.amountMinor)
        assertNull(saved.categoryId)
        assertEquals("Обед", saved.note)
    }

    @Test
    fun `сохраняет доход с категорией`() = runTest {
        category = Category(id = 2, name = "Зарплата", type = TransactionType.INCOME)

        useCase(
            input(
                categoryId = 2,
                type = TransactionType.INCOME,
            )
        )

        val saved = savedTransactions.single()
        assertEquals(TransactionType.INCOME, saved.type)
        assertEquals(2L, saved.categoryId)
    }

    @Test
    fun `отклоняет нулевую сумму`() = runTest {
        val error = try {
            useCase(input(amountMinor = 0))
            null
        } catch (exception: IllegalArgumentException) {
            exception
        }

        assertNotNull(error)
        assertTrue(savedTransactions.isEmpty())
    }

    @Test
    fun `отклоняет отрицательную сумму`() = runTest {
        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                useCase(input(amountMinor = -1))
            }
        }
        assertEquals(0, savedTransactions.size)
    }

    @Test
    fun `отклоняет отсутствующий счёт`() = runTest {
        account = null

        assertThrows(IllegalStateException::class.java) {
            runTest {
                useCase(input())
            }
        }
        assertEquals(0, savedTransactions.size)
    }

    @Test
    fun `отклоняет неактивный счёт`() = runTest {
        account = account?.copy(isActive = false)

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                useCase(input())
            }
        }
        assertEquals(0, savedTransactions.size)
    }

    @Test
    fun `отклоняет категорию другого типа`() = runTest {
        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                useCase(input(categoryId = 1, type = TransactionType.INCOME))
            }
        }
        assertEquals(0, savedTransactions.size)
    }

    private fun input(
        accountId: Long = 1,
        categoryId: Long? = 1,
        type: TransactionType = TransactionType.EXPENSE,
        amountMinor: Long = 1250,
        note: String? = "Проверка",
    ) = AddTransactionInput(
        accountId = accountId,
        categoryId = categoryId,
        type = type,
        amountMinor = amountMinor,
        note = note,
        occurredAtEpochMillis = 1000,
    )
}
