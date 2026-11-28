package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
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
import kotlinx.coroutines.launch

@Composable
fun ModuleSyllabusScreen(
    module: CourseModule,
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    onBack: () -> Unit,
    onOpenPracticeInCompiler: (String) -> Unit,
    onOpenExamScreen: (String) -> Unit
) {
    val context = LocalContext.current
    val lang = localizationManager.currentLang
    val scope = rememberCoroutineScope()

    var dbItems by remember { mutableStateOf<List<ModuleItem>>(emptyList()) }
    var theorySubtopics by remember { mutableStateOf<List<TheorySubtopicJson>>(emptyList()) }
    var completedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var readingSubtopic by remember { mutableStateOf<TheorySubtopicJson?>(null) }
    var instructionsItem by remember { mutableStateOf<ModuleItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val headerBg = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val cardColor = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    val practiceAndExamItems = remember(dbItems) {
        dbItems.filter { it.itemType.lowercase() != "theory" }
    }

    val totalEntriesCount = (theorySubtopics.size + practiceAndExamItems.size).coerceAtLeast(1)

    fun theoryProgressKey(subtopic: TheorySubtopicJson): String =
        "theory_${module.moduleNumber}_${subtopic.codeLabel}"

    fun persistDbItemCompleted(itemId: String) {
        completedIds = completedIds + itemId
        scope.launch {
            ProgressAndExamsRepository.markItemCompletedAndSyncProgress(
                moduleId = module.id,
                itemId = itemId,
                totalItemsInModule = totalEntriesCount
            ).onSuccess { updatedIds ->
                completedIds = updatedIds + completedIds.filter { it.startsWith("theory_") }
            }
        }
    }

    fun persistTheoryCompleted(subtopic: TheorySubtopicJson) {
        completedIds = completedIds + theoryProgressKey(subtopic)
    }

    LaunchedEffect(module.id, module.moduleNumber) {
        isLoading = true
        val itemsResult = ModuleItemsRepository.fetchItems(module.id)
        val theoryResult = TheoryJsonRepository.getSubtopicsForModule(context, module.moduleNumber)
        val completedResult = ProgressAndExamsRepository.fetchCompletedItemIds(module.id)

        itemsResult.onSuccess { dbItems = it }
        theoryResult.onSuccess { theorySubtopics = it }
        completedResult.onSuccess { completedIds = it }
        isLoading = false
    }

    val currentInstructions = instructionsItem
    if (currentInstructions != null) {
        PracticeInstructionsScreen(
            item = currentInstructions,
            lang = lang,
            isDarkMode = isDarkMode,
            onBack = { instructionsItem = null },
            onStartCoding = { code ->
                persistDbItemCompleted(currentInstructions.id)
                scope.launch {
                    AchievementsRepository.unlockAchievement("first_practice")
                }
                instructionsItem = null
                onOpenPracticeInCompiler(code)
            }
        )
        return
    }

    val currentReading = readingSubtopic
    if (currentReading != null) {
        JsonTheoryReaderScreen(
            subtopic = currentReading,
            lang = lang,
            isDarkMode = isDarkMode,
            onBack = { readingSubtopic = null },
            onMarkCompleted = {
                persistTheoryCompleted(currentReading)
                readingSubtopic = null
            },
            onTryExampleInCompiler = { snippet ->
                persistTheoryCompleted(currentReading)
                readingSubtopic = null
                onOpenPracticeInCompiler(snippet)
            }
        )
        return
    }

    val progressFraction = (completedIds.size.toFloat() / totalEntriesCount.toFloat()).coerceIn(0f, 1f)
    val progressPercent = (progressFraction * 100).toInt()

    fun handleDbItemClick(item: ModuleItem) {
        when (item.itemType.lowercase()) {
            "practice" -> instructionsItem = item
            "exam" -> {
                persistDbItemCompleted(item.id)
                onOpenExamScreen(item.examRefId ?: item.id)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBg)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onBack() }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = Color(0xFF22C55E),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == "en") "All modules" else "Todos los módulos",
                    color = Color(0xFF22C55E),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${module.moduleNumber}. ${module.title(lang)}",
                color = textColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = Color(0xFF22C55E),
                    trackColor = borderColor,
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "$progressPercent%",
                    color = secondaryColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(color = borderColor)

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF22C55E))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "header_theory") {
                    Text(
                        text = if (lang == "en") "Theory (JSON)" else "Teoría (JSON)",
                        color = Color(0xFF22C55E),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(theorySubtopics, key = { "theory_${it.codeLabel}_${it.sortOrder}" }) { subtopic ->
                    val isDone = completedIds.contains(theoryProgressKey(subtopic))
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable { readingSubtopic = subtopic }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusCircleBadge(isDone = isDone, itemType = "theory")
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${subtopic.codeLabel} ${subtopic.title(lang)}",
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                ItemTypeTag(type = "theory", lang = lang)
                            }
                            if (subtopic.summary(lang).isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = subtopic.summary(lang),
                                    color = secondaryColor,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    modifier = Modifier.padding(start = 32.dp)
                                )
                            }
                        }
                    }
                }

                item(key = "header_practice") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (lang == "en") "Exercises & Exams (Database)" else "Ejercicios y Exámenes (Base de datos)",
                        color = Color(0xFF38BDF8),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (practiceAndExamItems.isEmpty()) {
                    item(key = "empty_practice") {
                        Text(
                            text = if (lang == "en")
                                "No exercises or exams found in database for this module."
                            else
                                "No hay ejercicios o exámenes registrados en la base de datos para este módulo.",
                            color = secondaryColor,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    items(practiceAndExamItems, key = { it.id }) { item ->
                        val isDone = completedIds.contains(item.id)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable { handleDbItemClick(item) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusCircleBadge(isDone = isDone, itemType = item.itemType)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${item.codeLabel} ${item.title(lang)}",
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                ItemTypeTag(type = item.itemType, lang = lang)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusCircleBadge(isDone: Boolean, itemType: String, small: Boolean = false) {
    val size = if (small) 18.dp else 22.dp
    val color = when (itemType.lowercase()) {
        "exam" -> Color(0xFFF59E0B)
        "practice" -> Color(0xFF38BDF8)
        else -> Color(0xFF22C55E)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (isDone) color else Color.Transparent)
            .border(1.5.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isDone) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.65f)
            )
        }
    }
}

@Composable
private fun ItemTypeTag(type: String, lang: String) {
    val (label, icon, tint) = when (type.lowercase()) {
        "practice" -> Triple(
            if (lang == "en") "Practice" else "Práctica",
            Icons.Default.Code,
            Color(0xFF38BDF8)
        )
        "exam" -> Triple(
            if (lang == "en") "Exam" else "Examen",
            Icons.Default.Quiz,
            Color(0xFFF59E0B)
        )
        else -> Triple(
            if (lang == "en") "Theory" else "Teoría",
            Icons.Default.MenuBook,
            Color(0xFF22C55E)
        )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun JsonTheoryReaderScreen(
    subtopic: TheorySubtopicJson,
    lang: String,
    isDarkMode: Boolean,
    onBack: () -> Unit,
    onMarkCompleted: () -> Unit,
    onTryExampleInCompiler: (String) -> Unit
) {
    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardColor = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    val section = subtopic.sections(lang)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onBack() }
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFF22C55E))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (lang == "en") "Back to module" else "Volver al módulo",
                color = Color(0xFF22C55E),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "${subtopic.codeLabel} ${subtopic.title(lang)}",
            color = textColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        if (subtopic.summary(lang).isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = subtopic.summary(lang), color = secondaryColor, fontSize = 13.sp)
        }

        if (section.fromScratch.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (lang == "en") "1. From scratch" else "1. Desde cero",
                color = Color(0xFF22C55E),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = section.fromScratch, color = textColor, fontSize = 14.sp, lineHeight = 22.sp)
        }

        if (section.deeperDive.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (lang == "en") "2. Deeper dive" else "2. En profundidad",
                color = Color(0xFF38BDF8),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = section.deeperDive, color = textColor, fontSize = 14.sp, lineHeight = 22.sp)
        }

        if (subtopic.codeExample.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (lang == "en") "Code example" else "Ejemplo de código",
                color = textColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = subtopic.codeExample,
                    color = textColor,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onTryExampleInCompiler(subtopic.codeExample) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lang == "en") "Open example in compiler" else "Abrir ejemplo en el compilador")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onMarkCompleted,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (lang == "en") "Mark theory as read" else "Marcar teoría como leída")
        }
    }
}
