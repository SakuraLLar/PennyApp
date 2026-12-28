package dev.sakura.pennyapp.feature.transaction.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sakura.pennyapp.core.model.Account
import dev.sakura.pennyapp.core.model.Category
import dev.sakura.pennyapp.core.model.TransactionType
import dev.sakura.pennyapp.domain.AccountRepository
import dev.sakura.pennyapp.domain.AddTransactionInput
import dev.sakura.pennyapp.domain.AddTransactionUseCase
import dev.sakura.pennyapp.domain.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddTransactionUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val amount: String = "",
    val note: String = "",
    val error: String? = null,
    val saved: Boolean = false,
    val isSaving: Boolean = false,
)

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val addTransaction: AddTransactionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            accountRepository.observeActive().collect { accounts ->
                _uiState.update { state ->
                    state.copy(
                        accounts = accounts,
                        selectedAccountId = state.selectedAccountId
                            ?: accounts.firstOrNull()?.id,
                    )
                }
            }
        }

        observeCategories(TransactionType.EXPENSE)
    }

    fun setType(type: TransactionType) {
        _uiState.update {
            it.copy(type = type, selectedCategoryId = null, saved = false)
        }
        observeCategories(type)
    }

    fun setAccount(id: Long) {
        _uiState.update { it.copy(selectedAccountId = id, error = null) }
    }

    fun setCategory(id: Long?) {
        _uiState.update { it.copy(selectedCategoryId = id) }
    }

    fun setAmount(value: String) {
        _uiState.update { it.copy(amount = value, error = null, saved = false) }
    }

    fun setNote(value: String) {
        _uiState.update { it.copy(note = value) }
    }

    fun save() {
        val state = uiState.value
        val accountId = state.selectedAccountId
        val account = state.accounts.firstOrNull { it.id == accountId }
        val amountMinor = state.amount
            .trim()
            .replace(',', '.')
            .toBigDecimalOrNull()
            ?.movePointRight(2)
            ?.let { runCatching { it.longValueExact() }.getOrNull() }

        if (account == null || amountMinor == null || amountMinor <= 0) {
            _uiState.update {
                it.copy(error = "Выберете счёт и введите положительную сумму")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }

            runCatching {
                addTransaction(
                    AddTransactionInput(
                        accountId = account.id,
                        categoryId = state.selectedCategoryId,
                        type = state.type,
                        amountMinor = amountMinor,
                        note = state.note,
                        occurredAtEpochMillis = System.currentTimeMillis(),
                    )
                )
            }.onSuccess {
                _uiState.update {
                    it.copy(isSaving = false, saved = true, amount = "", note = "")
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = error.message ?: "Не удалось сохранить операцию",
                    )
                }
            }
        }

    }

    private fun observeCategories(type: TransactionType) {
        viewModelScope.launch {
            categoryRepository.observeActiveByType(type).collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
    }
}
