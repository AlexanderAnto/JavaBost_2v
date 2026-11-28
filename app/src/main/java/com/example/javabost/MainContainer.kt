package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.launch

@Composable
fun MainContainer(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    onThemeChanged: (Boolean) -> Unit,
    onLanguageChanged: (String) -> Unit,
    onSignOut: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToCodeEditor: () -> Unit,
    onStartActivity: (
        activityId: String,
        activityType: String,
        starterCode: String?,
        activityTitle: String?,
        activityInstructions: String?,
        expectedOutput: String?
    ) -> Unit = { _, _, _, _, _, _ -> }
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedMenu by remember { mutableStateOf("Inicio") }
    var statsRefreshCount by remember { mutableIntStateOf(0) }

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val drawerContainerColor = if (isDarkMode) Color(0xFF0A0F1D) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val cardColor = if (isDarkMode) Color(0xFF10162B) else Color(0xFFF1F5F9)

    val currentUser = remember { SupabaseClient.client.auth.currentUserOrNull() }
    val userEmail = currentUser?.email ?: "usuario@email.com"
    var selectedExamModuleId by remember { mutableStateOf<String?>(null) }
    val userName = remember(currentUser) {
        val metaUsername = currentUser?.userMetadata?.get("username")?.toString()?.replace("\"", "")
        val metaFullName = currentUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
        when {
            !metaUsername.isNullOrBlank() -> metaUsername
            !metaFullName.isNullOrBlank() -> metaFullName
            else -> userEmail.substringBefore("@")
        }
    }
    val userInitials = remember(userName) {
        val parts = userName.trim().split(" ")
        if (parts.size >= 2) "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
        else userName.take(2).uppercase()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = drawerContainerColor,
                modifier = Modifier.width(220.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "☕", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = localizationManager.getString("app_name"),
                                color = textColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        DrawerItem(
                            icon = Icons.Default.Home,
                            label = localizationManager.getString("nav_home"),
                            textColor = textColor,
                            isSelected = selectedMenu == "Inicio"
                        ) {
                            selectedMenu = "Inicio"
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem(
                            icon = Icons.Default.Widgets,
                            label = localizationManager.getString("nav_modules"),
                            textColor = textColor,
                            isSelected = selectedMenu == "Módulos"
                        ) {
                            selectedMenu = "Módulos"
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem(
                            icon = Icons.Default.LocalFireDepartment,
                            label = if (localizationManager.currentLang == "en") "Daily Challenges" else "Retos diarios",
                            textColor = textColor,
                            isSelected = selectedMenu == "Retos"
                        ) {
                            selectedMenu = "Retos"
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem(
                            icon = Icons.Default.Terminal,
                            label = localizationManager.getString("nav_code_editor") ?: "Editor de código",
                            textColor = textColor,
                            isSelected = false
                        ) {
                            scope.launch { drawerState.close() }
                            onNavigateToCodeEditor()
                        }
                        DrawerItem(
                            icon = Icons.Default.Assignment,
                            label = localizationManager.getString("nav_exams"),
                            textColor = textColor,
                            isSelected = selectedMenu == "Exámenes"
                        ) {
                            selectedMenu = "Exámenes"
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem(
                            icon = Icons.Default.EmojiEvents,
                            label = localizationManager.getString("nav_achievements"),
                            textColor = textColor,
                            isSelected = selectedMenu == "Logros"
                        ) {
                            selectedMenu = "Logros"
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem(
                            icon = Icons.Default.BarChart,
                            label = localizationManager.getString("nav_statistics"),
                            textColor = textColor,
                            isSelected = selectedMenu == "Estadísticas"
                        ) {
                            selectedMenu = "Estadísticas"
                            statsRefreshCount++
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem(
                            icon = Icons.Default.Settings,
                            label = localizationManager.getString("nav_settings"),
                            textColor = textColor,
                            isSelected = selectedMenu == "Configuración"
                        ) {
                            selectedMenu = "Configuración"
                            scope.launch { drawerState.close() }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cardColor)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = localizationManager.getString("nav_quote"), color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B), fontSize = 10.sp)
                            Text(text = "☕ Java", color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgColor)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú", tint = textColor)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            selectedMenu = "Retos"
                        }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = textColor)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3B82F6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = userInitials, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            containerColor = bgColor
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (selectedMenu) {
                    "Inicio" -> HomeScreen(
                        isDarkMode = isDarkMode,
                        localizationManager = localizationManager,
                        onNavigateToModules = { selectedMenu = "Módulos" },
                        onNavigateToExams = { selectedMenu = "Exámenes" },
                        onNavigateToChallenges = { selectedMenu = "Retos" }
                    )
                    "Módulos" -> ModulesScreen(
                        isDarkMode = isDarkMode,
                        localizationManager = localizationManager,
                        onOpenCodePractice = { code ->
                            onStartActivity(
                                "practice_module",
                                "practice",
                                code,
                                "Práctica de Programación en Java",
                                "Realiza un programa en el que se genere una clase Animal y una clase de tipo Perro que herede de Animal, y comprueba su funcionamiento en main.",
                                null
                            )
                        },
                        onOpenModuleExam = { moduleId ->
                            selectedExamModuleId = moduleId
                            selectedMenu = "Exámenes"
                        }

                    )
                    "Retos" -> DailyChallengeScreen(
                        isDarkMode = isDarkMode,
                        localizationManager = localizationManager,
                        onOpenInEditor = { code ->
                            onStartActivity(
                                "daily_challenge",
                                "streak",
                                code,
                                "Reto Diario de Java",
                                "Completa el reto diario en Java y comprueba la salida antes de enviar.",
                                null
                            )
                        }
                    )
                    "Exámenes" -> ExamsScreen(
                        isDarkMode = isDarkMode,
                        localizationManager = localizationManager,
                        focusModuleId = selectedExamModuleId,
                        onStartPracticalExam = { examId, starterCode, title, instructions, expectedOutput ->
                            onStartActivity(examId, "exam", starterCode, title, instructions, expectedOutput)
                        }
                    )
                    "Logros" -> AchievementsScreen(
                        isDarkMode = isDarkMode,
                        localizationManager = localizationManager
                    )
                    "Estadísticas" -> StatsScreen(
                        isDarkMode = isDarkMode,
                        localizationManager = localizationManager,
                        refreshTrigger = statsRefreshCount
                    )
                    "Configuración" -> SettingsScreen(
                        isDarkMode = isDarkMode,
                        localizationManager = localizationManager,
                        onThemeChanged = onThemeChanged,
                        onLanguageChanged = onLanguageChanged,
                        onNavigateToResetPassword = {
                            onNavigateToChangePassword()
                        },
                        onAccountDeletedOrSignedOut = onSignOut,
                        onNavigateToEditProfile = { onNavigateToEditProfile() }
                    )
                }
            }
        }
    }
}

@Composable
fun DrawerItem(
    icon: ImageVector,
    label: String,
    textColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) Color(0xFF1D4ED8) else Color.Transparent
    val contentColor = if (isSelected) Color.White else textColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, color = contentColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}