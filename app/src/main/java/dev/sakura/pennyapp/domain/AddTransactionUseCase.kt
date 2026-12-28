package dev.sakura.pennyapp.domain

import dev.sakura.pennyapp.core.model.Transaction
import dev.sakura.pennyapp.core.model.TransactionType
import javax.inject.Inject

class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(input: AddTransactionInput) {
        require(input.amountMinor > 0) { "Сумма должна быть больше нуля" }

        val account = accountRepository.getById(input.accountId)
            ?: error("Счёт не найден")
        require(account.isActive) { "Счёт не активен" }

        input.categoryId?.let { categoryId ->
            val category = categoryRepository.getById(categoryId)
                ?: error("Категория не найдена")
            require(category.isActive) { "Категория не активна" }
            require(category.type == input.type) {
                "Тип категории не совпадает с типом операции"
            }
        }

        repository.add(
            Transaction(
                accountId = account.id,
                categoryId = input.categoryId,
                type = input.type,
                amountMinor = input.amountMinor,
                note = input.note?.trim()?.takeIf(String::isNotEmpty),
                occurredAtEpochMillis = input.occurredAtEpochMillis,
            )
        )
    }
}

data class AddTransactionInput(
    val accountId: Long,
    val categoryId: Long?,
    val type: TransactionType,
    val amountMinor: Long,
    val note: String?,
    val occurredAtEpochMillis: Long,
)
