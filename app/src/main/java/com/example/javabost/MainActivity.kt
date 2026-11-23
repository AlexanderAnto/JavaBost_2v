package com.example.javabost

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    var currentScreen by mutableStateOf("loading")
        private set

    var recoveryEmail by mutableStateOf("")
    var isDarkMode by mutableStateOf(true)
    lateinit var localizationManager: LocalizationManager
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        localizationManager = LocalizationManager(this)

        val prefs = getSharedPreferences("JavaBoostPrefs", Context.MODE_PRIVATE)
        isDarkMode = prefs.getBoolean("IS_DARK_MODE", true)

        handleDeepLinkIntent(intent)

        setContent {
            Surface(modifier = Modifier.fillMaxSize()) {
                when (currentScreen) {
                    "loading" -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF6366F1))
                        }
                    }
                    "reset_password" -> {
                        ResetPasswordScreen(
                            isDarkMode = isDarkMode,
                            localizationManager = localizationManager,
                            onNavigateBack = { currentScreen = "login" },
                            onPasswordChangedSuccessfully = {
                                currentScreen = "login"
                                lifecycleScope.launch {
                                    try { SupabaseClient.client.auth.signOut() } catch (e: Exception) {}
                                }
                            }
                        )
                    }
                    "settings" -> {
                        SettingsScreen(
                            isDarkMode = isDarkMode,
                            localizationManager = localizationManager,
                            onThemeChanged = { darkMode ->
                                isDarkMode = darkMode
                                prefs.edit().putBoolean("IS_DARK_MODE", darkMode).apply()
                            },
                            onLanguageChanged = { lang ->
                                localizationManager.changeLanguage(this, lang)
                            },
                            onNavigateToResetPassword = { currentScreen = "change_password" },
                            onAccountDeletedOrSignedOut = {
                                lifecycleScope.launch {
                                    try { SupabaseClient.client.auth.signOut() } catch (e: Exception) {}
                                    currentScreen = "login"
                                }
                            },
                            onNavigateToEditProfile = { currentScreen = "edit_profile" }
                        )
                    }
                    "edit_profile" -> {
                        EditProfileScreen(
                            isDarkMode = isDarkMode,
                            localizationManager = localizationManager,
                            onBack = { currentScreen = "settings" },
                            onProfileUpdated = { currentScreen = "settings" }
                        )
                    }
                    "change_password" -> {
                        ChangePasswordScreen(
                            isDarkMode = isDarkMode,
                            localizationManager = localizationManager,
                            onBack = { currentScreen = "settings" },
                            onForgotPasswordClick = { currentScreen = "forgot_password" }
                        )
                    }
                    "forgot_password" -> {
                        ForgotPasswordScreen(
                            isDarkMode = isDarkMode,
                            localizationManager = localizationManager,
                            onNavigateToLogin = {
                                val session = SupabaseClient.client.auth.currentSessionOrNull()
                                currentScreen = if (session != null) "change_password" else "login"
                            },
                            onNavigateToVerifyCode = { email ->
                                recoveryEmail = email
                                val session = SupabaseClient.client.auth.currentSessionOrNull()
                                currentScreen = if (session != null) "change_password" else "login"
                            }
                        )
                    }
                    "code_editor" -> {
                        val editorViewModel: CodeEditorViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                        PersistentCodeEditorScreen(
                            isDarkMode = isDarkMode,
                            language = "java",
                            onBack = { currentScreen = "home" },
                            viewModel = editorViewModel
                        )
                    }
                    "home" -> {
                        MainContainer(
                            isDarkMode = isDarkMode,
                            localizationManager = localizationManager,
                            onThemeChanged = { darkMode ->
                                isDarkMode = darkMode
                                prefs.edit().putBoolean("IS_DARK_MODE", darkMode).apply()
                            },
                            onLanguageChanged = { lang ->
                                localizationManager.changeLanguage(this, lang)
                            },
                            onSignOut = {
                                lifecycleScope.launch {
                                    try { SupabaseClient.client.auth.signOut() } catch (e: Exception) {}
                                    currentScreen = "login"
                                }
                            },
                            onNavigateToEditProfile = { currentScreen = "edit_profile" },
                            onNavigateToChangePassword = { currentScreen = "change_password" },
                            onNavigateToCodeEditor = { currentScreen = "code_editor" }
                        )
                    }
                    else -> {
                        var authScreen by remember { mutableStateOf("login") }

                        when (authScreen) {
                            "login" -> LoginScreen(
                                isDarkMode = isDarkMode,
                                localizationManager = localizationManager,
                                onNavigateToRegister = { authScreen = "register" },
                                onNavigateToForgotPassword = { authScreen = "forgot_password" },
                                onNavigateToHome = { currentScreen = "home" }
                            )
                            "register" -> RegisterScreen(
                                isDarkMode = isDarkMode,
                                localizationManager = localizationManager,
                                onNavigateToLogin = { authScreen = "login" },
                                onNavigateToHome = { currentScreen = "home" }
                            )
                            "forgot_password" -> ForgotPasswordScreen(
                                isDarkMode = isDarkMode,
                                localizationManager = localizationManager,
                                onNavigateToLogin = { authScreen = "login" },
                                onNavigateToVerifyCode = { email ->
                                    recoveryEmail = email
                                    authScreen = "login"
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent) {
        lifecycleScope.launch {
            try {
                val data = intent.data

                if (data != null) {
                    val urlString = data.toString()
                    val isRecovery = urlString.contains("recovery", ignoreCase = true) ||
                            data.getQueryParameter("type") == "recovery" ||
                            data.getQueryParameter("code") != null

                    if (isRecovery) {
                        currentScreen = "reset_password"
                        SupabaseClient.client.handleDeeplinks(intent)
                        return@launch
                    }
                }

                SupabaseClient.client.handleDeeplinks(intent)
                val session = SupabaseClient.client.auth.currentSessionOrNull()
                currentScreen = if (session != null) "home" else "login"
            } catch (e: Exception) {
                currentScreen = "login"
            }
        }
    }
}