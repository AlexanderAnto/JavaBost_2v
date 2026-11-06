package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
fun StatsScreen(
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
        Text(text = localizationManager.getString("stats_title"), color = textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(text = localizationManager.getString("stats_subtitle"), color = secondaryTextColor, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Métricas
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricBox("⌛", localizationManager.getString("study_time_val"), localizationManager.getString("study_time"), localizationManager.getString("study_time_sub"), Modifier.weight(1f), cardBg, borderColor, textColor)
            MetricBox("📦", "3 / 8", localizationManager.getString("completed_modules_stat"), "Progreso: 37%", Modifier.weight(1f), cardBg, borderColor, textColor)
            MetricBox("📋", "1 / 4", localizationManager.getString("approved_exams_stat"), "Éxito: 25%", Modifier.weight(1f), cardBg, borderColor, textColor)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Gráfica de Progreso de Aprendizaje
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = localizationManager.getString("learning_progress_chart"), color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                // Simulación visual gráfica
                Box(modifier = Modifier.fillMaxWidth().height(100.dp).background(borderColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                    Text("📈 Gráfica de Rendimiento", color = secondaryTextColor, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Rendimiento por Tema
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = localizationManager.getString("performance_by_topic"), color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                TopicBar("Fundamentos de Java", 0.85f, "85%", textColor, borderColor)
                TopicBar("Estructuras de Control", 0.60f, "60%", textColor, borderColor)
                TopicBar("Funciones y Métodos", 0.40f, "40%", textColor, borderColor)
                TopicBar("POO", 0.20f, "20%", textColor, borderColor)
            }
        }
    }
}

@Composable
fun MetricBox(icon: String, value: String, label: String, sub: String, modifier: Modifier, cardBg: Color, borderColor: Color, textColor: Color) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = cardBg), modifier = modifier.border(1.dp, borderColor, RoundedCornerShape(12.dp))) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(icon, fontSize = 18.sp)
            Text(value, color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Color(0xFF94A3B8), fontSize = 10.sp)
            Text(sub, color = Color(0xFF10B981), fontSize = 9.sp)
        }
    }
}

@Composable
fun TopicBar(title: String, progress: Float, percent: String, textColor: Color, borderColor: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = textColor, fontSize = 12.sp)
            Text(percent, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = Color(0xFF3B82F6),
            trackColor = borderColor
        )
    }
}