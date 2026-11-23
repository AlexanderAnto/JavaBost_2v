package com.example.javabost

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel // <-- Importante

@Composable
fun PersistentCodeEditorScreen(
    isDarkMode: Boolean,
    language: String = "java",
    onBack: () -> Unit,
    viewModel: CodeEditorViewModel = viewModel()
) {
    val codeState by viewModel.codeState.collectAsState()

    CodeEditorWithExecutionScreen(
        initialCode = codeState.text,
        isDarkMode = isDarkMode,
        language = language,
        onBack = onBack,
        onCodeChange = { newTextValue ->
            viewModel.updateCode(newTextValue)
        },
        onExecutionSuccess = {
            viewModel.notifyPracticeExecutedSuccessfully()
        }
    )
}