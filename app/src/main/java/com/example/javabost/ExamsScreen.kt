package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ExamsScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager
) {
    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardBg = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    var filter by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = localizationManager.getString("exams_certifications_title"), color = textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(text = localizationManager.getString("exams_certifications_subtitle"), color = secondaryTextColor, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Buscador
        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it },
            placeholder = { Text(localizationManager.getString("search_exams_hint"), color = secondaryTextColor, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = secondaryTextColor) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = cardBg,
                unfocusedContainerColor = cardBg,
                focusedBorderColor = Color(0xFF6366F1),
                unfocusedBorderColor = borderColor,
                focusedTextColor = textColor,
                unfocusedTextColor = textColor
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tarjetas de Exámenes
        ExamCard(localizationManager.getString("exam_1_title"), localizationManager.getString("exam_1_meta"), "Puntuación: 92%", localizationManager.getString("view_results"), Color(0xFF10B981), isDarkMode, cardBg, borderColor, textColor)
        ExamCard(localizationManager.getString("exam_2_title"), localizationManager.getString("exam_2_meta"), "En Progreso", localizationManager.getString("continue_button"), Color(0xFF3B82F6), isDarkMode, cardBg, borderColor, textColor)
        ExamCard(localizationManager.getString("exam_3_title"), localizationManager.getString("exam_3_meta"), "No iniciado", localizationManager.getString("start_exam"), Color(0xFF6366F1), isDarkMode, cardBg, borderColor, textColor)
        ExamCard(localizationManager.getString("exam_4_title"), localizationManager.getString("exam_4_meta"), "No iniciado", localizationManager.getString("start_exam"), Color(0xFF6366F1), isDarkMode, cardBg, borderColor, textColor)
        ExamCard(localizationManager.getString("exam_5_title"), localizationManager.getString("exam_5_meta"), "Bloqueado", "Bloqueado", secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)
        ExamCard(localizationManager.getString("exam_7_title"), localizationManager.getString("exam_7_meta"), "Bloqueado", "Bloqueado", secondaryTextColor, isDarkMode, cardBg, borderColor, textColor)
    }
}

@Composable
fun ExamCard(
    title: String,
    meta: String,
    status: String,
    btnText: String,
    accentColor: Color,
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
            Text(text = title, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = meta, color = Color(0xFF94A3B8), fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = status, color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = btnText, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}