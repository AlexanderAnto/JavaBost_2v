package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun ModulesScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    onOpenCodePractice: (String) -> Unit,
    onOpenModuleExam: (String) -> Unit
) {
    val lang = localizationManager.currentLang
    val scope = rememberCoroutineScope()

    var modules by remember { mutableStateOf<List<CourseModule>>(emptyList()) }
    var selectedModule by remember { mutableStateOf<CourseModule?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardColor = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    LaunchedEffect(Unit) {
        scope.launch {
            isLoading = true
            ModulesRepository.fetchModules().onSuccess { modules = it }
            isLoading = false
        }
    }

    val activeModule = selectedModule
    if (activeModule != null) {
        ModuleSyllabusScreen(
            module = activeModule,
            isDarkMode = isDarkMode,
            localizationManager = localizationManager,
            onBack = { selectedModule = null },
            onOpenPracticeInCompiler = { code -> onOpenCodePractice(code) },
            onOpenExamScreen = { examId -> onOpenModuleExam(examId) }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
    ) {
        Text(
            text = localizationManager.getString("nav_modules"),
            color = textColor,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF3B82F6))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(modules, key = { it.id }) { module ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable { selectedModule = module }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${module.moduleNumber}. ${module.title(lang)}",
                                color = textColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = textColor
                            )
                        }
                    }
                }
            }
        }
    }
}