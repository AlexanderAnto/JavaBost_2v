package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.gotrue.auth

@Composable
fun HomeScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    onNavigateToModules: () -> Unit = {},
    onNavigateToExams: () -> Unit = {}
) {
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
            else -> currentUser?.email?.substringBefore("@") ?: "Diego"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Saludo y Bienvenida
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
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

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta: Progreso General
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = localizationManager.getString("general_progress"), color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                        CircularProgressIndicator(
                            progress = { 0.35f },
                            modifier = Modifier.fillMaxSize(),
                            color = Color(0xFF3B82F6),
                            trackColor = borderColor,
                            strokeWidth = 6.dp
                        )
                        Text(text = "35%", color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = localizationManager.getString("level_2_title"), color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { 0.375f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = Color(0xFF3B82F6),
                            trackColor = borderColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = localizationManager.getString("modules_completed_count"), color = secondaryTextColor, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Módulos de aprendizaje Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = localizationManager.getString("learning_modules"), color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onNavigateToModules) {
                Text(text = localizationManager.getString("see_all"), color = Color(0xFF6366F1), fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Lista de Módulos (Items)
        HomeModuleItem("1", localizationManager.getString("mod_1_title"), localizationManager.getString("status_completed"), Color(0xFF10B981), isDarkMode, cardBg, borderColor, textColor)
        HomeModuleItem("2", localizationManager.getString("mod_2_title"), localizationManager.getString("status_in_progress"), Color(0xFF3B82F6), isDarkMode, cardBg, borderColor, textColor)
        HomeModuleItem("3", localizationManager.getString("mod_3_title"), localizationManager.getString("status_locked"), secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)
        HomeModuleItem("4", localizationManager.getString("mod_4_title"), localizationManager.getString("status_locked"), secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)
        HomeModuleItem("5", localizationManager.getString("mod_5_title"), localizationManager.getString("status_locked"), secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)
        HomeModuleItem("6", localizationManager.getString("mod_6_title"), localizationManager.getString("status_locked"), secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)

        Spacer(modifier = Modifier.height(20.dp))

        // Exámenes Recientes Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = localizationManager.getString("recent_exams"), color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onNavigateToExams) {
                Text(text = localizationManager.getString("see_all"), color = Color(0xFF6366F1), fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF10B981)), contentAlignment = Alignment.Center) {
                        Text("1", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = localizationManager.getString("eval_mod_1"), color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = String.format(localizationManager.getString("grade"), "100%"), color = Color(0xFF10B981), fontSize = 11.sp)
                    }
                }
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFF59E0B)), contentAlignment = Alignment.Center) {
                        Text("2", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = localizationManager.getString("eval_mod_2"), color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = String.format(localizationManager.getString("grade"), "80%"), color = Color(0xFFF59E0B), fontSize = 11.sp)
                    }
                }
                Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFFF59E0B))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card Motivacional
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🏆", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = localizationManager.getString("motivation_quote"), color = Color.White, fontSize = 12.sp)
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
    textColor: Color
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).border(1.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(statusColor.copy(alpha = 0.2f)),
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