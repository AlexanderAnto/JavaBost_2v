package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AchievementsScreen(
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
        Text(text = localizationManager.getString("achievements_title"), color = textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(text = localizationManager.getString("achievements_subtitle"), color = secondaryTextColor, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Contadores superiores
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBox("🏆", "12", localizationManager.getString("total_achievements"), Modifier.weight(1f), cardBg, borderColor, textColor)
            StatBox("✅", "3", localizationManager.getString("completed_achievements"), Modifier.weight(1f), cardBg, borderColor, textColor)
            StatBox("🎯", "9", localizationManager.getString("pending_achievements"), Modifier.weight(1f), cardBg, borderColor, textColor)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = localizationManager.getString("recent_achievements"), color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        AchievementItem("🏆", localizationManager.getString("ach_1_title"), localizationManager.getString("ach_1_desc"), "+50 pts", cardBg, borderColor, textColor)
        AchievementItem("🥇", localizationManager.getString("ach_2_title"), localizationManager.getString("ach_2_desc"), "+100 pts", cardBg, borderColor, textColor)
        AchievementItem("🔥", localizationManager.getString("ach_3_title"), localizationManager.getString("ach_3_desc"), "+75 pts", cardBg, borderColor, textColor)

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = localizationManager.getString("achievements_to_unlock"), color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LockAchievementBox(localizationManager.getString("unlock_ach_1_title"), localizationManager.getString("unlock_ach_1_desc"), Modifier.weight(1f), cardBg, borderColor, textColor)
            LockAchievementBox(localizationManager.getString("unlock_ach_2_title"), localizationManager.getString("unlock_ach_2_desc"), Modifier.weight(1f), cardBg, borderColor, textColor)
        }
    }
}

@Composable
fun StatBox(icon: String, count: String, label: String, modifier: Modifier, cardBg: Color, borderColor: Color, textColor: Color) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = cardBg), modifier = modifier.border(1.dp, borderColor, RoundedCornerShape(12.dp))) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 20.sp)
            Text(count, color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Color(0xFF94A3B8), fontSize = 10.sp)
        }
    }
}

@Composable
fun AchievementItem(icon: String, title: String, desc: String, pts: String, cardBg: Color, borderColor: Color, textColor: Color) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = cardBg), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).border(1.dp, borderColor, RoundedCornerShape(12.dp))) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(desc, color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
            }
            Text(pts, color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LockAchievementBox(title: String, desc: String, modifier: Modifier, cardBg: Color, borderColor: Color, textColor: Color) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = cardBg), modifier = modifier.border(1.dp, borderColor, RoundedCornerShape(12.dp))) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔒", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = Color(0xFF94A3B8), fontSize = 10.sp)
        }
    }
}