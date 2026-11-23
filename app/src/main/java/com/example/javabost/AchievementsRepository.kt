package com.example.javabost

import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AchievementDefinition(
    val id: String,
    val code: String,
    @SerialName("title_es") val titleEs: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("description_es") val descriptionEs: String,
    @SerialName("description_en") val descriptionEn: String,
    val points: Int = 50,
    @SerialName("icon_emoji") val iconEmoji: String = "🏆",
    @SerialName("sort_order") val sortOrder: Int = 1
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleEs
    fun description(lang: String): String = if (lang == "en") descriptionEn else descriptionEs
}

@Serializable
data class UserAchievementRecord(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("achievement_code") val achievementCode: String,
    @SerialName("unlocked_at") val unlockedAt: String? = null
)

data class AchievementUiItem(
    val definition: AchievementDefinition,
    val isUnlocked: Boolean,
    val unlockedAt: String? = null
)

object AchievementsRepository {

    private fun currentUserId(): String? =
        SupabaseClient.client.auth.currentUserOrNull()?.id

    suspend fun unlockAchievement(code: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = currentUserId() ?: error("Usuario no autenticado")
            SupabaseClient.client
                .from("user_achievements")
                .upsert(
                    UserAchievementRecord(
                        userId = uid,
                        achievementCode = code
                    ),
                    onConflict = "user_id,achievement_code"
                )
            Unit
        }
    }

    suspend fun fetchUserAchievements(): Result<List<AchievementUiItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = currentUserId() ?: error("Usuario no autenticado")

            // Asegurar logro de registro/primer acceso
            unlockAchievement("first_register")

            val catalog = SupabaseClient.client
                .from("achievements")
                .select {
                    order("sort_order", Order.ASCENDING)
                }
                .decodeList<AchievementDefinition>()

            val unlockedList = SupabaseClient.client
                .from("user_achievements")
                .select {
                    filter {
                        eq("user_id", uid)
                    }
                    order("unlocked_at", Order.DESCENDING)
                }
                .decodeList<UserAchievementRecord>()

            val unlockedByCode = unlockedList.associateBy { it.achievementCode }

            catalog.map { def ->
                val record = unlockedByCode[def.code]
                AchievementUiItem(
                    definition = def,
                    isUnlocked = record != null,
                    unlockedAt = record?.unlockedAt
                )
            }
        }
    }

    suspend fun evaluateModuleCompletionAchievements(moduleId: String) {
        runCatching {
            val modules = ModulesRepository.fetchModules().getOrDefault(emptyList())
            val allProgress = ProgressAndExamsRepository.fetchAllModuleProgress().getOrDefault(emptyList())
            val progressByModuleId = allProgress.associateBy { it.moduleId }

            val targetModule = modules.find { it.id == moduleId }
            val targetProgress = progressByModuleId[moduleId]

            if (targetModule != null && (targetProgress?.isCompleted == true || (targetProgress?.progressPercent ?: 0) >= 100)) {
                unlockAchievement("module_${targetModule.moduleNumber}_done")
            }

            if (modules.isNotEmpty() && modules.all { mod ->
                    val p = progressByModuleId[mod.id]
                    p?.isCompleted == true || (p?.progressPercent ?: 0) >= 100
                }
            ) {
                unlockAchievement("all_modules_done")
            }
        }
    }
}