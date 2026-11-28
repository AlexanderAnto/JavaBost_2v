package com.example.javabost

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun DailyChallengeScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    onOpenInEditor: (String) -> Unit
) {
    val context = LocalContext.current
    val lang = localizationManager.currentLang
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("JavaBoostPrefs", Context.MODE_PRIVATE) }

    var selectedDifficulty by remember { mutableStateOf(ChallengeDifficulty.BASIC) }
    var challenges by remember { mutableStateOf<List<RemoteChallengeWithTests>>(emptyList()) }
    var isLoadingChallenges by remember { mutableStateOf(true) }
    var activeChallenge by remember { mutableStateOf<RemoteChallengeWithTests?>(null) }

    var completedChallengeIds by remember {
        mutableStateOf(prefs.getStringSet("COMPLETED_CHALLENGE_IDS", emptySet())?.toSet() ?: emptySet())
    }
    var pendingChallengeIds by remember {
        mutableStateOf(prefs.getStringSet("PENDING_CHALLENGE_IDS", emptySet())?.toSet() ?: emptySet())
    }

    var streakCount by remember { mutableIntStateOf(DailyStreakManager.getCurrentStreak(context)) }
    var completedToday by remember { mutableStateOf(DailyStreakManager.isCompletedToday(context)) }

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardColor = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val codeBgColor = if (isDarkMode) Color(0xFF020617) else Color(0xFFF1F5F9)
    val tagBgColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    LaunchedEffect(selectedDifficulty) {
        isLoadingChallenges = true
        DailyChallengesRepository.fetchChallengesByDifficulty(selectedDifficulty)
            .onSuccess { challenges = it }
            .onFailure { challenges = emptyList() }
        isLoadingChallenges = false
    }

    fun statusFor(challengeId: String): ChallengeStatus = when {
        completedChallengeIds.contains(challengeId) -> ChallengeStatus.COMPLETED
        pendingChallengeIds.contains(challengeId) -> ChallengeStatus.PENDING
        else -> ChallengeStatus.NOT_STARTED
    }

    fun markPending(challengeId: String) {
        if (completedChallengeIds.contains(challengeId)) return
        val updatedPending = pendingChallengeIds + challengeId
        pendingChallengeIds = updatedPending
        prefs.edit().putStringSet("PENDING_CHALLENGE_IDS", updatedPending).apply()
    }

    fun markCompleted(challengeId: String) {
        val updatedCompleted = completedChallengeIds + challengeId
        val updatedPending = pendingChallengeIds - challengeId
        completedChallengeIds = updatedCompleted
        pendingChallengeIds = updatedPending
        prefs.edit()
            .putStringSet("COMPLETED_CHALLENGE_IDS", updatedCompleted)
            .putStringSet("PENDING_CHALLENGE_IDS", updatedPending)
            .apply()
    }

    val detail = activeChallenge
    if (detail != null) {
        var codeText by remember(detail.challenge.id) { mutableStateOf(detail.challenge.starterCode) }
        var isEvaluating by remember { mutableStateOf(false) }
        var evalResult by remember(detail.challenge.id) { mutableStateOf<DbChallengeEvaluationResult?>(null) }

        LaunchedEffect(detail.challenge.id) {
            markPending(detail.challenge.id)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { activeChallenge = null }
                    .padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == "en") "Back to challenges" else "Volver a los retos",
                    color = Color(0xFF38BDF8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DifficultyBadge(difficulty = detail.difficultyEnum(), lang = lang)
                ChallengeStatusChip(status = statusFor(detail.challenge.id), lang = lang)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = detail.title(lang),
                color = textColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (lang == "en") "DESCRIPTION:" else "DESCRIPCIÓN:",
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = detail.description(lang),
                        color = textColor.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )

                    val examples = detail.examples()
                    if (examples.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (lang == "en") "Examples (input -> output)" else "Ejemplos (entrada -> salida)",
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(codeBgColor)
                                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                examples.forEach { ex ->
                                    Text(
                                        text = "${ex.input}  ->  ${ex.output}",
                                        color = textColor,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }

                    if (detail.closingNote(lang).isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = detail.closingNote(lang),
                            color = secondaryColor,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (lang == "en") "Solution Code (Java)" else "Código de Solución (Java)",
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = codeText,
                onValueChange = { codeText = it },
                textStyle = LocalTextStyle.current.copy(
                    color = textColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = codeBgColor,
                    unfocusedContainerColor = codeBgColor,
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = borderColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isEvaluating = true
                            val result = DbChallengeTestRunner.runTests(
                                userSourceCode = codeText,
                                testCases = detail.testCases,
                                lang = lang
                            )
                            evalResult = result
                            if (result.allPassed) {
                                markCompleted(detail.challenge.id)
                                streakCount = DailyStreakManager.recordChallengeCompletedToday(context)
                                completedToday = true
                                AchievementsRepository.unlockAchievement("first_practice")
                                Toast.makeText(
                                    context,
                                    if (lang == "en") {
                                        "All DB tests passed! Streak: $streakCount day(s)"
                                    } else {
                                        "¡Pruebas de la BD aprobadas! Racha: $streakCount día(s)"
                                    },
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            isEvaluating = false
                        }
                    },
                    enabled = !isEvaluating,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    if (isEvaluating) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == "en") "Run DB Tests" else "Probar Reto",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onOpenInEditor(codeText) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(46.dp)
                ) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = Color(0xFF38BDF8))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Editor",
                        color = Color(0xFF38BDF8),
                        fontSize = 13.sp
                    )
                }
            }

            val currentEval = evalResult
            if (currentEval != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (currentEval.allPassed) Color(0xFF22C55E) else Color(0xFFEF4444),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (currentEval.allPassed) {
                                if (lang == "en") "All test cases passed" else "Todas las pruebas superadas"
                            } else {
                                if (lang == "en") "Test suite failed" else "Pruebas no superadas"
                            },
                            color = if (currentEval.allPassed) Color(0xFF22C55E) else Color(0xFFEF4444),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        currentEval.outcomes.forEach { outcome ->
                            val caseTitle = if (lang == "en") outcome.testCase.nameEn else outcome.testCase.nameEs
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (outcome.passed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                    contentDescription = null,
                                    tint = if (outcome.passed) Color(0xFF22C55E) else Color(0xFFEF4444),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "[$caseTitle]",
                                        color = textColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = outcome.detail,
                                        color = secondaryColor,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = if (lang == "en") {
                                            "Expected: ${outcome.testCase.expectedOutput} | Got: ${outcome.actualOutput}"
                                        } else {
                                            "Esperado: ${outcome.testCase.expectedOutput} | Obtenido: ${outcome.actualOutput}"
                                        },
                                        color = secondaryColor,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        return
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
                    text = if (lang == "en") "Daily Challenges" else "Retos Diarios",
                    color = textColor,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFF97316),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (lang == "en") {
                            "Streak: $streakCount day(s)"
                        } else {
                            "Racha: $streakCount día(s)"
                        },
                        color = Color(0xFFF97316),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (completedToday) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == "en") "• Active today" else "• Racha al día",
                            color = Color(0xFF22C55E),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            DifficultyIconSelector(
                selected = selectedDifficulty,
                cardColor = cardColor,
                borderColor = borderColor,
                secondaryColor = secondaryColor,
                onSelect = { selectedDifficulty = it }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoadingChallenges) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF38BDF8))
            }
        } else {
            challenges.forEach { item ->
                val status = statusFor(item.challenge.id)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                        .clickable { activeChallenge = item }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DifficultyBadge(difficulty = item.difficultyEnum(), lang = lang)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = item.title(lang),
                                color = textColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ChallengeStatusChip(status = status, lang = lang)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = secondaryColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (lang == "en") {
                                    "${item.challenge.completionRatePercent}% completed by users"
                                } else {
                                    "${item.challenge.completionRatePercent}% completado por usuarios"
                                },
                                color = secondaryColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        val tagList = item.tags()
                        if (tagList.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                tagList.forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(tagBgColor)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = tag,
                                            color = secondaryColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DifficultyBadge(difficulty: ChallengeDifficulty, lang: String) {
    val color = when (difficulty) {
        ChallengeDifficulty.BASIC -> Color(0xFF22C55E)
        ChallengeDifficulty.NORMAL -> Color(0xFF38BDF8)
        ChallengeDifficulty.HARD -> Color(0xFFEF4444)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = difficulty.badge(lang),
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ChallengeStatusChip(status: ChallengeStatus, lang: String) {
    val (label, color) = when (status) {
        ChallengeStatus.COMPLETED -> (if (lang == "en") "Completed" else "Completado") to Color(0xFF22C55E)
        ChallengeStatus.PENDING -> (if (lang == "en") "Pending" else "Pendiente") to Color(0xFFF59E0B)
        ChallengeStatus.NOT_STARTED -> (if (lang == "en") "Not started" else "No realizado") to Color(0xFF94A3B8)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DifficultyIconSelector(
    selected: ChallengeDifficulty,
    cardColor: Color,
    borderColor: Color,
    secondaryColor: Color,
    onSelect: (ChallengeDifficulty) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(cardColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChallengeDifficulty.entries.forEach { diff ->
            val isSelected = diff == selected
            val activeTint = when (diff) {
                ChallengeDifficulty.BASIC -> Color(0xFF22C55E)
                ChallengeDifficulty.NORMAL -> Color(0xFF38BDF8)
                ChallengeDifficulty.HARD -> Color(0xFFEF4444)
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) activeTint.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable { onSelect(diff) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = diff.icon,
                    contentDescription = diff.badgeEs,
                    tint = if (isSelected) activeTint else secondaryColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}