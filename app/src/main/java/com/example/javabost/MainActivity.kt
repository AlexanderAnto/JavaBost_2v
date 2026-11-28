package com.example.javabost

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.handleDeeplinks
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : ComponentActivity() {

    var currentScreen by mutableStateOf("loading")
        private set

    // Estado exclusivo para actividades (prácticas, exámenes, retos de racha)
    var activeActivityId by mutableStateOf<String?>(null)
        private set
    var activeActivityType by mutableStateOf<String?>(null) // "practice" | "exam" | "streak"
        private set
    var activeStarterCode by mutableStateOf<String?>(null)
        private set
    var activeActivityTitle by mutableStateOf<String?>(null)
        private set
    var activeActivityInstructions by mutableStateOf<String?>(null)
        private set
    var activeExpectedOutput by mutableStateOf<String?>(null)
        private set

    // Código y nombre de archivo .java cargados desde el dispositivo para el editor libre
    var externalLoadedCode by mutableStateOf<String?>(null)
        private set
    var loadedFileName by mutableStateOf<String?>(null)
        private set

    private var pendingSaveCode: String = ""

    var recoveryEmail by mutableStateOf("")
    var isDarkMode by mutableStateOf(true)

    lateinit var localizationManager: LocalizationManager
        private set

    private val createJavaFileLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/x-java")
    ) { uri: Uri? ->
        uri ?: return@registerForActivityResult
        try {
            contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(pendingSaveCode.toByteArray(Charsets.UTF_8))
                outputStream.flush()
            }
            Toast.makeText(this, "Archivo .java guardado correctamente", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al guardar: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private val openJavaFileLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri ?: return@registerForActivityResult
        try {
            val content = contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).readText()
            } ?: ""

            externalLoadedCode = content
            loadedFileName = uri.lastPathSegment?.substringAfterLast("/") ?: "Archivo.java"
            Toast.makeText(this, "Cargado: $loadedFileName", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al cargar archivo: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun launchActivityRunner(
        activityId: String,
        activityType: String,
        starterCode: String? = null,
        activityTitle: String? = null,
        activityInstructions: String? = null,
        expectedOutput: String? = null
    ) {
        activeActivityId = activityId
        activeActivityType = activityType
        activeStarterCode = starterCode
        activeActivityTitle = activityTitle
        activeActivityInstructions = activityInstructions
        activeExpectedOutput = expectedOutput
        currentScreen = "activity_runner"
    }

    fun exitActivityRunner() {
        activeActivityId = null
        activeActivityType = null
        activeStarterCode = null
        activeActivityTitle = null
        activeActivityInstructions = null
        activeExpectedOutput = null
        currentScreen = "home"
    }

    fun requestSaveJavaFile(currentCode: String, suggestedName: String = "Main.java") {
        pendingSaveCode = currentCode
        val cleanName = if (suggestedName.endsWith(".java")) suggestedName else "$suggestedName.java"
        createJavaFileLauncher.launch(cleanName)
    }

    fun requestOpenJavaFile() {
        openJavaFileLauncher.launch(arrayOf("text/x-java", "text/plain", "*/*"))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        localizationManager = LocalizationManager(this)

        val prefs = getSharedPreferences("JavaBoostPrefs", Context.MODE_PRIVATE)
        isDarkMode = prefs.getBoolean("IS_DARK_MODE", true)

        if (PracticeReminderScheduler.isNotificationsEnabled(this)) {
            PracticeReminderScheduler.scheduleDailyReminder(this)
        }

        handleDeepLinkIntent(intent)

        lifecycleScope.launch {
            SupabaseClient.client.auth.sessionStatus.collectLatest { status ->
                if (currentScreen == "reset_password") return@collectLatest

                when (status) {
                    is SessionStatus.Authenticated -> {
                        if (currentScreen == "loading" || currentScreen == "login") {
                            currentScreen = "home"
                        }
                    }
                    is SessionStatus.LoadingFromStorage -> Unit
                    is SessionStatus.NotAuthenticated -> {
                        activeActivityId = null
                        activeActivityType = null
                        activeStarterCode = null
                        activeActivityTitle = null
                        activeActivityInstructions = null
                        activeExpectedOutput = null
                        currentScreen = "login"
                    }
                    is SessionStatus.NetworkError -> {
                        val hasCachedSession = SupabaseClient.client.auth.currentSessionOrNull() != null
                        if (currentScreen == "loading") {
                            currentScreen = if (hasCachedSession) "home" else "login"
                        }
                    }
                }
            }
        }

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
                                    try { SupabaseClient.client.auth.signOut() } catch (_: Exception) {}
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
                                    try { SupabaseClient.client.auth.signOut() } catch (_: Exception) {}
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
                        val editorViewModel: CodeEditorViewModel = viewModel()
                        FreeCodeEditorScreen(
                            isDarkMode = isDarkMode,
                            loadedFileName = loadedFileName,
                            externalLoadedCode = externalLoadedCode,
                            onExternalCodeConsumed = { externalLoadedCode = null },
                            onSaveJavaFile = { currentCode: String, fileName: String ->
                                requestSaveJavaFile(currentCode, fileName)
                            },
                            onOpenJavaFile = {
                                requestOpenJavaFile()
                            },
                            onBack = { currentScreen = "home" },
                            viewModel = editorViewModel
                        )
                    }
                    "activity_runner" -> {
                        val id = activeActivityId
                        val type = activeActivityType
                        if (id != null && type != null) {
                            ActivityExecutionScreen(
                                isDarkMode = isDarkMode,
                                activityId = id,
                                activityType = type,
                                activityTitle = activeActivityTitle ?: when (type) {
                                    "exam" -> "Examen Práctico de Java"
                                    "streak" -> "Reto Diario de Java"
                                    else -> "Práctica de Java"
                                },
                                activityInstructions = activeActivityInstructions ?: when (type) {
                                    "exam" -> "Resuelve el reto de programación en Java siguiendo las indicaciones y verifica la salida."
                                    "streak" -> "Completa el reto diario en Java y comprueba el resultado."
                                    else -> "Realiza un programa en el que se genere una clase Animal y una clase de tipo Perro que herede de Animal, y prueba su funcionamiento en main."
                                },
                                expectedOutput = activeExpectedOutput ?: "",
                                starterCode = activeStarterCode ?: """
                                    public class Main {
                                        public static void main(String[] args) {
                                            // TODO: Escribe aquí tu solución en Java
                                        }
                                    }
                                """.trimIndent(),
                                onExitActivity = { exitActivityRunner() }
                            )
                        } else {
                            currentScreen = "home"
                        }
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
                                    try { SupabaseClient.client.auth.signOut() } catch (_: Exception) {}
                                    currentScreen = "login"
                                }
                            },
                            onNavigateToEditProfile = { currentScreen = "edit_profile" },
                            onNavigateToChangePassword = { currentScreen = "change_password" },
                            onNavigateToCodeEditor = { currentScreen = "code_editor" },
                            onStartActivity = { activityId, activityType, starterCode, title, instructions, expectedOutput ->
                                launchActivityRunner(
                                    activityId = activityId,
                                    activityType = activityType,
                                    starterCode = starterCode,
                                    activityTitle = title,
                                    activityInstructions = instructions,
                                    expectedOutput = expectedOutput
                                )
                            }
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
        val data = intent.data ?: return

        lifecycleScope.launch {
            try {
                val urlString = data.toString()
                val isRecovery = urlString.contains("recovery", ignoreCase = true) ||
                        data.getQueryParameter("type") == "recovery" ||
                        data.getQueryParameter("code") != null

                if (isRecovery) {
                    currentScreen = "reset_password"
                }

                SupabaseClient.client.handleDeeplinks(intent)
            } catch (e: Exception) {
                if (currentScreen == "loading") {
                    currentScreen = "login"
                }
            }
        }
    }
}