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
    val lang = localizationManager.currentLang
    val scope = rememberCoroutineScope()

    var allItems by remember { mutableStateOf<List<ModuleItem>>(emptyList()) }
    var completedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var readingItem by remember { mutableStateOf<ModuleItem?>(null) }
    var instructionsItem by remember { mutableStateOf<ModuleItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val headerBg = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val groupTint = Color(0xFF22C55E).copy(alpha = 0.14f)

    fun persistCompleted(itemId: String) {
        val total = allItems.size.coerceAtLeast(1)
        completedIds = completedIds + itemId
        scope.launch {
            ProgressAndExamsRepository.markItemCompletedAndSyncProgress(
                moduleId = module.id,
                itemId = itemId,
                totalItemsInModule = total
            ).onSuccess { updatedIds ->
                completedIds = updatedIds
            }
        }
    }

    LaunchedEffect(module.id) {
        isLoading = true
        val itemsResult = ModuleItemsRepository.fetchItems(module.id)
        val completedResult = ProgressAndExamsRepository.fetchCompletedItemIds(module.id)
        itemsResult.onSuccess { allItems = it }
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
                persistCompleted(currentInstructions.id)
                scope.launch {
                    AchievementsRepository.unlockAchievement("first_practice")
                }
                instructionsItem = null
                onOpenPracticeInCompiler(code)
            }
        )
        return
    }

    val currentReading = readingItem
    if (currentReading != null) {
        TheoryReaderScreen(
            item = currentReading,
            lang = lang,
            isDarkMode = isDarkMode,
            onBack = { readingItem = null },
            onMarkCompleted = {
                persistCompleted(currentReading.id)
                readingItem = null
            },
            onTryStarterCode = { snippet ->
                persistCompleted(currentReading.id)
                readingItem = null
                onOpenPracticeInCompiler(snippet)
            }
        )
        return
    }

    val topLevelItems = remember(allItems) { allItems.filter { it.parentId == null } }
    val childrenByParent = remember(allItems) { allItems.filter { it.parentId != null }.groupBy { it.parentId!! } }

    val totalCount = allItems.size.coerceAtLeast(1)
    val progressFraction = (completedIds.size.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    val progressPercent = (progressFraction * 100).toInt()

    fun handleItemClick(item: ModuleItem) {
        when (item.itemType.lowercase()) {
            "practice" -> {
                instructionsItem = item
            }
            "exam" -> {
                persistCompleted(item.id)
                onOpenExamScreen(item.examRefId ?: item.id)
            }
            else -> { // "theory"
                readingItem = item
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
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                topLevelItems.forEach { parent ->
                    val children = childrenByParent[parent.id].orEmpty()
                    val isGroup = children.isNotEmpty()

                    item(key = parent.id) {
                        val isDone = completedIds.contains(parent.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isGroup) groupTint else Color.Transparent)
                                .clickable { handleItemClick(parent) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusCircleBadge(isDone = isDone, itemType = parent.itemType)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${parent.codeLabel} ${parent.title(lang)}",
                                color = textColor,
                                fontSize = 14.sp,
                                fontWeight = if (isGroup) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            ItemTypeTag(type = parent.itemType, lang = lang)
                        }
                        HorizontalDivider(color = borderColor.copy(alpha = 0.5f), thickness = 0.5.dp)
                    }

                    items(children, key = { it.id }) { child ->
                        val isChildDone = completedIds.contains(child.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(groupTint.copy(alpha = 0.55f))
                                .clickable { handleItemClick(child) }
                                .padding(start = 36.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusCircleBadge(isDone = isChildDone, itemType = child.itemType, small = true)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${child.codeLabel} ${child.title(lang)}",
                                color = textColor,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            ItemTypeTag(type = child.itemType, lang = lang)
                        }
                        HorizontalDivider(color = borderColor.copy(alpha = 0.4f), thickness = 0.5.dp)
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
private fun TheoryReaderScreen(
    item: ModuleItem,
    lang: String,
    isDarkMode: Boolean,
    onBack: () -> Unit,
    onMarkCompleted: () -> Unit,
    onTryStarterCode: (String) -> Unit
) {
    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)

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
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFF3B82F6))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (lang == "en") "Back to module" else "Volver al módulo",
                color = Color(0xFF3B82F6),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "${item.codeLabel} ${item.title(lang)}",
            color = textColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        if (item.description(lang).isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = item.description(lang), color = secondaryColor, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = item.content(lang),
            color = textColor,
            fontSize = 14.sp,
            lineHeight = 22.sp
        )

        val snippet = item.starterCode
        if (!snippet.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { onTryStarterCode(snippet) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lang == "en") "Open example in compiler" else "Abrir ejemplo en el compilador")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onMarkCompleted,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (lang == "en") "Mark as completed" else "Marcar como completado")
        }
    }
}