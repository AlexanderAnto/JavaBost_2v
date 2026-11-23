package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun StatsScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    refreshTrigger: Int = 0
) {
    val lang = localizationManager.currentLang
    val scope = rememberCoroutineScope()

    var progressItems by remember { mutableStateOf<List<ModuleProgressUiItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardColor = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    fun loadStats() {
        scope.launch {
            isLoading = true
            errorMessage = null

            val modulesResult = ModulesRepository.fetchModules()
            val moduleProgressResult = ProgressAndExamsRepository.fetchAllModuleProgress()

            if (modulesResult.isSuccess) {
                val modules = modulesResult.getOrDefault(emptyList())
                val progressByModuleId = moduleProgressResult.getOrDefault(emptyList())
                    .associateBy { it.moduleId }

                progressItems = modules.map { mod ->
                    val saved = progressByModuleId[mod.id]
                    val completedIdsResult = ProgressAndExamsRepository.fetchCompletedItemIds(mod.id)
                    val itemsResult = ModuleItemsRepository.fetchItems(mod.id)

                    val completedCount = completedIdsResult.getOrNull()?.size
                        ?: saved?.completedSubtopics
                        ?: 0

                    val totalCount = itemsResult.getOrNull()?.size
                        ?: saved?.totalSubtopics
                        ?: 0

                    val calculatedPercent = if (totalCount > 0) {
                        ((completedCount.toFloat() / totalCount.toFloat()) * 100)
                            .toInt()
                            .coerceIn(0, 100)
                    } else {
                        (saved?.progressPercent ?: 0).coerceIn(0, 100)
                    }

                    ModuleProgressUiItem(
                        moduleId = mod.id,
                        moduleNumber = mod.moduleNumber,
                        titleEs = mod.titleEs,
                        titleEn = mod.titleEn,
                        completedItems = completedCount,
                        totalItems = totalCount,
                        progressPercent = calculatedPercent,
                        isCompleted = calculatedPercent >= 100 || (saved?.isCompleted == true)
                    )
                }
            } else {
                errorMessage = modulesResult.exceptionOrNull()?.localizedMessage
                    ?: if (lang == "en") {
                        "Could not load module statistics."
                    } else {
                        "No se pudieron cargar las estadísticas de los módulos."
                    }
            }

            isLoading = false
        }
    }

    LaunchedEffect(refreshTrigger) {
        loadStats()
    }

    val overallPercent = remember(progressItems) {
        if (progressItems.isEmpty()) 0
        else (progressItems.sumOf { it.progressPercent }.toFloat() / progressItems.size.toFloat())
            .toInt()
            .coerceIn(0, 100)
    }

    val completedModulesCount = remember(progressItems) {
        progressItems.count { it.isCompleted }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizationManager.getString("nav_statistics"),
                    color = textColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (lang == "en") {
                        "Progress across all Java OOP modules"
                    } else {
                        "Progreso de avance en los módulos de POO en Java"
                    },
                    color = secondaryTextColor,
                    fontSize = 12.sp
                )
            }

            IconButton(onClick = { loadStats() }) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = textColor)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF3B82F6))
            }
        } else if (errorMessage != null) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = errorMessage!!, color = textColor, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(onClick = { loadStats() }) {
                        Text(if (lang == "en") "Retry" else "Reintentar")
                    }
                }
            }
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == "en") "Overall Module Progress" else "Progreso General de Módulos",
                            color = textColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$overallPercent%",
                            color = Color(0xFF22C55E),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { overallPercent / 100f },
                        color = Color(0xFF22C55E),
                        trackColor = borderColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (lang == "en") {
                            "Completed modules: $completedModulesCount / ${progressItems.size}"
                        } else {
                            "Módulos completados: $completedModulesCount / ${progressItems.size}"
                        },
                        color = secondaryTextColor,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (lang == "en") "Progress by Module" else "Avance por Módulo",
                color = textColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(progressItems, key = { it.moduleId }) { item ->
                    val barColor = when {
                        item.progressPercent >= 100 -> Color(0xFF22C55E)
                        item.progressPercent > 0 -> Color(0xFF3B82F6)
                        else -> Color(0xFF64748B)
                    }

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.moduleNumber}. ${item.title(lang)}",
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${item.progressPercent}%",
                                    color = barColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            LinearProgressIndicator(
                                progress = { item.progressPercent / 100f },
                                color = barColor,
                                trackColor = borderColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (lang == "en") {
                                    "${item.completedItems} / ${item.totalItems} items completed"
                                } else {
                                    "${item.completedItems} / ${item.totalItems} elementos completados"
                                },
                                color = secondaryTextColor,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}