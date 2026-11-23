package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun AchievementsScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager
) {
    val lang = localizationManager.currentLang
    val scope = rememberCoroutineScope()

    var achievements by remember { mutableStateOf<List<AchievementUiItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardBg = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    fun loadAchievements() {
        scope.launch {
            isLoading = true
            AchievementsRepository.fetchUserAchievements()
                .onSuccess { achievements = it }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadAchievements()
    }

    val unlockedList = remember(achievements) { achievements.filter { it.isUnlocked } }
    val lockedList = remember(achievements) { achievements.filter { !it.isUnlocked } }
    val totalPoints = remember(unlockedList) { unlockedList.sumOf { it.definition.points } }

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
                    text = localizationManager.getString("achievements_title"),
                    color = textColor,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = localizationManager.getString("achievements_subtitle"),
                    color = secondaryTextColor,
                    fontSize = 12.sp
                )
            }

            IconButton(onClick = { loadAchievements() }) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = textColor)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF3B82F6))
            }
        } else {
            // Contadores superiores dinámicos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatBox(
                    icon = "🏆",
                    count = achievements.size.toString(),
                    label = localizationManager.getString("total_achievements"),
                    modifier = Modifier.weight(1f),
                    cardBg = cardBg,
                    borderColor = borderColor,
                    textColor = textColor
                )
                StatBox(
                    icon = "✅",
                    count = unlockedList.size.toString(),
                    label = localizationManager.getString("completed_achievements"),
                    modifier = Modifier.weight(1f),
                    cardBg = cardBg,
                    borderColor = borderColor,
                    textColor = textColor
                )
                StatBox(
                    icon = "⭐",
                    count = "$totalPoints pts",
                    label = if (lang == "en") "Points" else "Puntos",
                    modifier = Modifier.weight(1f),
                    cardBg = cardBg,
                    borderColor = borderColor,
                    textColor = textColor
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = localizationManager.getString("recent_achievements"),
                color = textColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (unlockedList.isEmpty()) {
                Text(
                    text = if (lang == "en") {
                        "Complete your first module or practice to unlock achievements."
                    } else {
                        "Completa tu primer módulo o práctica para desbloquear logros."
                    },
                    color = secondaryTextColor,
                    fontSize = 12.sp
                )
            } else {
                unlockedList.forEach { item ->
                    AchievementItem(
                        icon = item.definition.iconEmoji,
                        title = item.definition.title(lang),
                        desc = item.definition.description(lang),
                        pts = "+${item.definition.points} pts",
                        cardBg = cardBg,
                        borderColor = Color(0xFF10B981).copy(alpha = 0.45f),
                        textColor = textColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "${localizationManager.getString("achievements_to_unlock")} (${lockedList.size})",
                color = textColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            lockedList.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { locked ->
                        LockAchievementBox(
                            title = locked.definition.title(lang),
                            desc = locked.definition.description(lang),
                            pts = "+${locked.definition.points} pts",
                            modifier = Modifier.weight(1f),
                            cardBg = cardBg,
                            borderColor = borderColor,
                            textColor = textColor
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun StatBox(
    icon: String,
    count: String,
    label: String,
    modifier: Modifier,
    cardBg: Color,
    borderColor: Color,
    textColor: Color
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = modifier.border(1.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 20.sp)
            Text(count, color = textColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Color(0xFF94A3B8), fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun AchievementItem(
    icon: String,
    title: String,
    desc: String,
    pts: String,
    cardBg: Color,
    borderColor: Color,
    textColor: Color
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(desc, color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(pts, color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LockAchievementBox(
    title: String,
    desc: String,
    pts: String,
    modifier: Modifier,
    cardBg: Color,
    borderColor: Color,
    textColor: Color
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = modifier.border(1.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🔒", fontSize = 22.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = pts,
                color = Color(0xFF64748B),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}