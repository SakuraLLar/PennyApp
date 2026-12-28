package dev.sakura.pennyapp.feature.transaction.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.sakura.pennyapp.core.model.TransactionType

@Composable
fun AddTransactionScreen(
    state: AddTransactionUiState,
    onTypeChange: (TransactionType) -> Unit,
    onAccountChange: (Long) -> Unit,
    onCategoryChange: (Long?) -> Unit,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Новая операция",
            style = MaterialTheme.typography.headlineSmall,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.type == TransactionType.EXPENSE,
                onClick = { onTypeChange(TransactionType.EXPENSE) },
                label = { Text("Расход") }
            )
            FilterChip(
                selected = state.type == TransactionType.INCOME,
                onClick = { onTypeChange(TransactionType.INCOME) },
                label = { Text("Доход") }
            )
        }

        Text("Счёт")
        state.accounts.forEach { account ->
            FilterChip(
                selected = state.selectedAccountId == account.id,
                onClick = { onAccountChange(account.id) },
                label = { Text("${account.name} * ${account.currencyCode}") },
            )
        }

        OutlinedTextField(
            value = state.amount,
            onValueChange = onAmountChange,
            label = { Text("Сумма") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
        )

        Text("Категория необязательна")
        state.categories.forEach { category ->
            FilterChip(
                selected = state.selectedCategoryId == category.id,
                onClick = {
                    onCategoryChange(
                        if (state.selectedCategoryId == category.id) null else category.id
                    )
                },
                label = { Text(category.name) },
            )
        }

        OutlinedTextField(
            value = state.note,
            onValueChange = onNoteChange,
            label = { Text("Заметка") },
            singleLine = true,
        )

        state.error?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = onSave,
            enabled = !state.isSaving,
        ) {
            Text(if (state.isSaving) "Сохраняю..." else "Сохранить")
        }

        if (state.saved) {
            Text("Операция сохранена")
        }
    }
}
