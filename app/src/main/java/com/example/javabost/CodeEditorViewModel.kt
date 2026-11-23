package com.example.javabost

import android.app.Application
import android.content.Context
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CodeEditorViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("JavaBoostPrefs", Context.MODE_PRIVATE)

    private val _codeState = MutableStateFlow(TextFieldValue(loadSavedCode()))
    val codeState: StateFlow<TextFieldValue> = _codeState.asStateFlow()

    fun updateCode(newValue: TextFieldValue) {
        _codeState.value = newValue
        saveCodeLocally(newValue.text)
    }

    fun loadPracticeSnippet(code: String) {
        updateCode(TextFieldValue(code))
    }

    fun notifyPracticeExecutedSuccessfully() {
        // Hook disponible si deseas registrar métricas adicionales de ejecución
    }

    private fun loadSavedCode(): String {
        val defaultCode = """
            public class Main {
                public static void main(String[] args) {
                    System.out.println("¡Hola desde JavaBoost!");
                }
            }
        """.trimIndent()

        return prefs.getString("SAVED_USER_CODE", defaultCode) ?: defaultCode
    }

    private fun saveCodeLocally(code: String) {
        viewModelScope.launch {
            prefs.edit().putString("SAVED_USER_CODE", code).apply()
        }
    }
}