package com.example.javabost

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

    // Estado global de la pantalla actual para forzar el redibujado inmediato
    var currentScreen by mutableStateOf("loading") // "loading", "login", "register", "forgot_password", "reset_password", "home"
        private set

    // Estado auxiliar para mantener el correo en el flujo si es necesario
    var recoveryEmail by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Procesar el enlace o verificar sesión al arrancar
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
                            onNavigateBack = { currentScreen = "login" },
                            onPasswordChangedSuccessfully = {
                                currentScreen = "login"
                                lifecycleScope.launch {
                                    try { SupabaseClient.client.auth.signOut() } catch (e: Exception) {}
                                }
                            }
                        )
                    }
                    "home" -> {
                        HomeScreen(
                            onSignOut = {
                                lifecycleScope.launch {
                                    try { SupabaseClient.client.auth.signOut() } catch (e: Exception) {}
                                    currentScreen = "login"
                                }
                            }
                        )
                    }
                    else -> {
                        // Pantallas de autenticación estándar
                        var authScreen by remember { mutableStateOf("login") }

                        // Si el usuario navegó manualmente a recuperación
                        when (authScreen) {
                            "login" -> LoginScreen(
                                onNavigateToRegister = { authScreen = "register" },
                                onNavigateToForgotPassword = { authScreen = "forgot_password" },
                                onNavigateToHome = { currentScreen = "home" }
                            )
                            "register" -> RegisterScreen(
                                onNavigateToLogin = { authScreen = "login" },
                                onNavigateToHome = { currentScreen = "home" }
                            )
                            "forgot_password" -> ForgotPasswordScreen(
                                onNavigateToLogin = { authScreen = "login" },
                                onNavigateToVerifyCode = { email ->
                                    recoveryEmail = email
                                    authScreen = "login" // o tu pantalla de código si aplica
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

                // 1. Verificación inmediata si el enlace entrante es de recuperación
                if (data != null) {
                    val urlString = data.toString()
                    val isRecovery = urlString.contains("recovery", ignoreCase = true) ||
                            data.getQueryParameter("type") == "recovery" ||
                            data.getQueryParameter("code") != null

                    if (isRecovery) {
                        // Forzamos el cambio inmediato a la pantalla de cambio de contraseña
                        currentScreen = "reset_password"
                        SupabaseClient.client.handleDeeplinks(intent)
                        return@launch
                    }
                }

                // 2. Comportamiento normal para otros enlaces u OAuth
                SupabaseClient.client.handleDeeplinks(intent)
                val session = SupabaseClient.client.auth.currentSessionOrNull()
                currentScreen = if (session != null) "home" else "login"
            } catch (e: Exception) {
                currentScreen = "login"
            }
        }
    }
}