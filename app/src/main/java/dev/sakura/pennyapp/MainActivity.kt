package dev.sakura.pennyapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.sakura.pennyapp.feature.transaction.add.AddTransactionScreen
import dev.sakura.pennyapp.feature.transaction.add.AddTransactionViewModel
import dev.sakura.pennyapp.ui.theme.PennyAppTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: AddTransactionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PennyAppTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                AddTransactionScreen(
                    state = state,
                    onTypeChange = viewModel::setType,
                    onAccountChange = viewModel::setAccount,
                    onCategoryChange = viewModel::setCategory,
                    onAmountChange = viewModel::setAmount,
                    onNoteChange = viewModel::setNote,
                    onSave = viewModel::save,
                )
            }
        }
    }
}
