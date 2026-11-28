package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private data class HomeModuleSummary(
    val moduleId: String,
    val moduleNumber: Int,
    val titleEs: String,
    val titleEn: String,
    val completedItems: Int,
    val totalItems: Int,
    val progressPercent: Int,
    val isCompleted: Boolean
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleEs
}

@Serializable
private data class HomeExamAttemptRow(
    val id: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("exam_id") val examId: String? = null,
    @SerialName("score_percent") val scorePercent: Int = 0,
    val passed: Boolean = false
)

@Composable
fun HomeScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    onNavigateToModules: () -> Unit = {},
    onNavigateToExams: () -> Unit = {},
    onNavigateToChallenges: () -> Unit = {}
) {
    val context = LocalContext.current
    val lang = localizationManager.currentLang

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardBg = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    val currentUser = remember { SupabaseClient.client.auth.currentUserOrNull() }
    val userName = remember(currentUser) {
        val metaUsername = currentUser?.userMetadata?.get("username")?.toString()?.replace("\"", "")
        val metaFullName = currentUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
        when {
            !metaUsername.isNullOrBlank() -> metaUsername
            !metaFullName.isNullOrBlank() -> metaFullName
            else -> currentUser?.email?.substringBefore("@") ?: if (lang == "en") "Student" else "Estudiante"
        }
    }

    val streakCount = remember { DailyStreakManager.getCurrentStreak(context) }
    val completedToday = remember { DailyStreakManager.isCompletedToday(context) }

    var isLoading by remember { mutableStateOf(true) }
    var moduleSummaries by remember { mutableStateOf<List<HomeModuleSummary>>(emptyList()) }
    var recentExams by remember { mutableStateOf<List<HomeExamAttemptRow>>(emptyList()) }

    LaunchedEffect(Unit) {
        isLoading = true

        val modules = ModulesRepository.fetchModules().getOrDefault(emptyList())
        val progressByModuleId = ProgressAndExamsRepository.fetchAllModuleProgress()
            .getOrDefault(emptyList())
            .associateBy { it.moduleId }

        moduleSummaries = modules.map { mod ->
            val saved = progressByModuleId[mod.id]
            val completedCount = ProgressAndExamsRepository.fetchCompletedItemIds(mod.id)
                .getOrNull()?.size
                ?: saved?.completedSubtopics
                ?: 0

            val totalCount = ModuleItemsRepository.fetchItems(mod.id)
                .getOrNull()?.size
                ?: saved?.totalSubtopics
                ?: 0

            val percent = if (totalCount > 0) {
                ((completedCount.toFloat() / totalCount.toFloat()) * 100)
                    .toInt()
                    .coerceIn(0, 100)
            } else {
                (saved?.progressPercent ?: 0).coerceIn(0, 100)
            }

            HomeModuleSummary(
                moduleId = mod.id,
                moduleNumber = mod.moduleNumber,
                titleEs = mod.titleEs,
                titleEn = mod.titleEn,
                completedItems = completedCount,
                totalItems = totalCount,
                progressPercent = percent,
                isCompleted = percent >= 100 || (saved?.isCompleted == true)
            )
        }

        val uid = currentUser?.id
        if (uid != null) {
            recentExams = withContext(Dispatchers.IO) {
                runCatching {
                    SupabaseClient.client
                        .from("user_exam_attempts")
                        .select {
                            filter { eq("user_id", uid) }
                            order("id", Order.DESCENDING)
                        }
                        .decodeList<HomeExamAttemptRow>()
                        .take(3)
                }.getOrDefault(emptyList())
            }
        }

        isLoading = false
    }

    val overallPercent = remember(moduleSummaries) {
        if (moduleSummaries.isEmpty()) 0
        else (moduleSummaries.sumOf { it.progressPercent }.toFloat() / moduleSummaries.size.toFloat())
            .toInt()
            .coerceIn(0, 100)
    }

    val completedModulesCount = remember(moduleSummaries) {
        moduleSummaries.count { it.isCompleted }
    }

    val completionFraction = remember(completedModulesCount, moduleSummaries) {
        if (moduleSummaries.isEmpty()) 0f
        else (completedModulesCount.toFloat() / moduleSummaries.size.toFloat()).coerceIn(0f, 1f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = String.format(localizationManager.getString("home_greeting"), userName),
                    color = textColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = localizationManager.getString("home_subtitle"),
                    color = secondaryTextColor,
                    fontSize = 12.sp
                )
            }
            Text(text = "💻", fontSize = 36.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFF97316).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .clickable { onNavigateToChallenges() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF97316).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFF97316),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (lang == "en") {
                                "Daily Challenge • $streakCount day(s) streak"
                            } else {
                                "Reto Diario • Racha de $streakCount día(s)"
                            },
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                completedToday && lang == "en" -> "Today's challenge completed. Streak protected."
                                completedToday -> "Reto de hoy completado. Tu racha está a salvo."
                                lang == "en" -> "Complete a challenge today to keep your streak."
                                else -> "Completa un reto hoy para no perder tu racha."
                            },
                            color = if (completedToday) Color(0xFF22C55E) else secondaryTextColor,
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFFF97316)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF3B82F6))
            }
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = localizationManager.getString("general_progress"),
                        color = textColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                            CircularProgressIndicator(
                                progress = { overallPercent / 100f },
                                modifier = Modifier.fillMaxSize(),
                                color = Color(0xFF3B82F6),
                                trackColor = borderColor,
                                strokeWidth = 6.dp
                            )
                            Text(
                                text = "$overallPercent%",
                                color = textColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == "en") {
                                    "Completed modules: $completedModulesCount / ${moduleSummaries.size}"
                                } else {
                                    "Módulos completados: $completedModulesCount / ${moduleSummaries.size}"
                                },
                                color = textColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { completionFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = Color(0xFF3B82F6),
                                trackColor = borderColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (lang == "en") {
                                    "Average progress across ${moduleSummaries.size} modules"
                                } else {
                                    "Avance promedio en ${moduleSummaries.size} módulos"
                                },
                                color = secondaryTextColor,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = localizationManager.getString("learning_modules"),
                    color = textColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToModules) {
                    Text(
                        text = localizationManager.getString("see_all"),
                        color = Color(0xFF6366F1),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            moduleSummaries.forEach { mod ->
                val (statusText, statusColor) = when {
                    mod.isCompleted -> {
                        (if (lang == "en") "Completed (${mod.progressPercent}%)" else "Completado (${mod.progressPercent}%)") to Color(0xFF10B981)
                    }
                    mod.progressPercent > 0 -> {
                        (if (lang == "en") "In progress (${mod.progressPercent}%)" else "En progreso (${mod.progressPercent}%)") to Color(0xFF3B82F6)
                    }
                    else -> {
                        (if (lang == "en") "Not started (0%)" else "Sin iniciar (0%)") to secondaryTextColor
                    }
                }

                HomeModuleItem(
                    num = mod.moduleNumber.toString(),
                    title = mod.title(lang),
                    status = statusText,
                    statusColor = statusColor,
                    isDarkMode = isDarkMode,
                    cardBg = cardBg,
                    borderColor = borderColor,
                    textColor = textColor,
                    onClick = onNavigateToModules
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = localizationManager.getString("recent_exams"),
                    color = textColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToExams) {
                    Text(
                        text = localizationManager.getString("see_all"),
                        color = Color(0xFF6366F1),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (recentExams.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = if (lang == "en") {
                            "No exam attempts recorded yet."
                        } else {
                            "Aún no has realizado exámenes."
                        },
                        color = secondaryTextColor,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                recentExams.forEachIndexed { idx, attempt ->
                    val isPassed = attempt.passed || attempt.scorePercent >= 70
                    val badgeColor = if (isPassed) Color(0xFF10B981) else Color(0xFFF59E0B)

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable { onNavigateToExams() }
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(badgeColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (idx + 1).toString(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (lang == "en") {
                                            "Exam #${idx + 1}"
                                        } else {
                                            "Examen #${idx + 1}"
                                        },
                                        color = textColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = String.format(
                                            localizationManager.getString("grade"),
                                            "${attempt.scorePercent}%"
                                        ),
                                        color = badgeColor,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (isPassed) Icons.Default.CheckCircle else Icons.Default.Schedule,
                                contentDescription = null,
                                tint = badgeColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🏆", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = localizationManager.getString("motivation_quote"),
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun HomeModuleItem(
    num: String,
    title: String,
    status: String,
    statusColor: Color,
    isDarkMode: Boolean,
    cardBg: Color,
    borderColor: Color,
    textColor: Color,
    onClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(num, color = statusColor, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = status, color = statusColor, fontSize = 11.sp)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
        }
    }
}