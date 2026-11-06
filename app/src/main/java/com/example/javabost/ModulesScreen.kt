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

@Composable
fun ModulesScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager
) {
    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardBg = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = localizationManager.getString("modules_title"), color = textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(text = localizationManager.getString("modules_subtitle"), color = secondaryTextColor, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Banner Motivacional Superior
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "👋", fontSize = 32.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = localizationManager.getString("banner_quote"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Nivel 2 - Principiante", color = Color(0xFF818CF8), fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Módulos del Curso Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = localizationManager.getString("course_modules_title"), color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = localizationManager.getString("order_by") + " Progreso", color = secondaryTextColor, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Lista Módulos con botón de acción
        ModuleCardItem("1", localizationManager.getString("mod_1_title"), localizationManager.getString("mod_1_desc"), 1.0f, localizationManager.getString("review_button"), Color(0xFF10B981), isDarkMode, cardBg, borderColor, textColor)
        ModuleCardItem("2", localizationManager.getString("mod_2_title"), localizationManager.getString("mod_2_desc"), 0.6f, localizationManager.getString("continue_button"), Color(0xFF3B82F6), isDarkMode, cardBg, borderColor, textColor)
        ModuleCardItem("3", localizationManager.getString("mod_3_title"), localizationManager.getString("mod_3_desc"), 0.0f, localizationManager.getString("status_locked"), secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)
        ModuleCardItem("4", localizationManager.getString("mod_4_title"), localizationManager.getString("mod_4_desc"), 0.0f, localizationManager.getString("status_locked"), secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)
        ModuleCardItem("5", localizationManager.getString("mod_5_title"), localizationManager.getString("mod_5_desc"), 0.0f, localizationManager.getString("status_locked"), secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)
        ModuleCardItem("6", localizationManager.getString("mod_6_title"), localizationManager.getString("mod_6_desc"), 0.0f, localizationManager.getString("status_locked"), secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)

        Spacer(modifier = Modifier.height(20.dp))

        // Resumen
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = localizationManager.getString("course_summary"), color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "• " + localizationManager.getString("total_modules"), color = secondaryTextColor, fontSize = 12.sp)
                Text(text = "• " + localizationManager.getString("lessons_in_progress"), color = secondaryTextColor, fontSize = 12.sp)
                Text(text = "• " + localizationManager.getString("exams_to_complete"), color = secondaryTextColor, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ModuleCardItem(
    num: String,
    title: String,
    desc: String,
    progress: Float,
    btnText: String,
    statusColor: Color,
    isDarkMode: Boolean,
    cardBg: Color,
    borderColor: Color,
    textColor: Color
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).border(1.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(statusColor.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                        Text(num, color = statusColor, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = title, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = desc, color = Color(0xFF94A3B8), fontSize = 11.sp, maxLines = 2)
                    }
                }
            }
            if (progress > 0f) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                    color = statusColor,
                    trackColor = borderColor
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = if (progress == 0f) Color(0xFF1E293B) else statusColor),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(text = btnText, fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}