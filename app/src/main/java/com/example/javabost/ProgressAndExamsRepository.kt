package com.example.javabost

import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserModuleProgress(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("module_id") val moduleId: String,
    @SerialName("completed_subtopics") val completedSubtopics: Int = 0,
    @SerialName("total_subtopics") val totalSubtopics: Int = 0,
    @SerialName("progress_percent") val progressPercent: Int = 0,
    @SerialName("is_completed") val isCompleted: Boolean = false,
    @SerialName("last_studied_at") val lastStudiedAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class UserModuleItemProgress(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("module_id") val moduleId: String,
    @SerialName("item_id") val itemId: String,
    @SerialName("completed_at") val completedAt: String? = null
)

@Serializable
data class UserExamResult(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("exam_id") val examId: String,
    @SerialName("module_id") val moduleId: String? = null,
    val score: Double,
    val passed: Boolean,
    @SerialName("attempt_number") val attemptNumber: Int = 1,
    @SerialName("submitted_code") val submittedCode: String? = null,
    @SerialName("compiler_output") val compilerOutput: String? = null,
    @SerialName("completed_at") val completedAt: String? = null
)

object ProgressAndExamsRepository {

    private fun currentUserId(): String? =
        SupabaseClient.client.auth.currentUserOrNull()?.id

    // --- PROGRESO GENERAL POR MÓDULO ---

    suspend fun fetchAllModuleProgress(): Result<List<UserModuleProgress>> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = currentUserId() ?: error("Usuario no autenticado")
            SupabaseClient.client
                .from("user_module_progress")
                .select {
                    filter {
                        eq("user_id", uid)
                    }
                }
                .decodeList<UserModuleProgress>()
        }
    }

    suspend fun upsertModuleProgress(
        moduleId: String,
        completedSubtopics: Int,
        totalSubtopics: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = currentUserId() ?: error("Usuario no autenticado")
            val safeTotal = totalSubtopics.coerceAtLeast(1)
            val safeCompleted = completedSubtopics.coerceIn(0, safeTotal)
            val percent = ((safeCompleted.toFloat() / safeTotal.toFloat()) * 100)
                .toInt()
                .coerceIn(0, 100)
            val completed = percent == 100

            val payload = UserModuleProgress(
                userId = uid,
                moduleId = moduleId,
                completedSubtopics = safeCompleted,
                totalSubtopics = safeTotal,
                progressPercent = percent,
                isCompleted = completed
            )

            SupabaseClient.client
                .from("user_module_progress")
                .upsert(payload, onConflict = "user_id,module_id")

            if (completed) {
                AchievementsRepository.evaluateModuleCompletionAchievements(moduleId)
            }
            Unit
        }
    }

    // --- PROGRESO POR ELEMENTO (TEORÍA, PRÁCTICA, EXAMEN) ---

    suspend fun fetchCompletedItemIds(moduleId: String): Result<Set<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = currentUserId() ?: error("Usuario no autenticado")
            SupabaseClient.client
                .from("user_module_item_progress")
                .select {
                    filter {
                        eq("user_id", uid)
                        eq("module_id", moduleId)
                    }
                }
                .decodeList<UserModuleItemProgress>()
                .map { it.itemId }
                .toSet()
        }
    }

    suspend fun markItemCompletedAndSyncProgress(
        moduleId: String,
        itemId: String,
        totalItemsInModule: Int
    ): Result<Set<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = currentUserId() ?: error("Usuario no autenticado")

            SupabaseClient.client
                .from("user_module_item_progress")
                .upsert(
                    UserModuleItemProgress(
                        userId = uid,
                        moduleId = moduleId,
                        itemId = itemId
                    ),
                    onConflict = "user_id,item_id"
                )

            val updatedIds = SupabaseClient.client
                .from("user_module_item_progress")
                .select {
                    filter {
                        eq("user_id", uid)
                        eq("module_id", moduleId)
                    }
                }
                .decodeList<UserModuleItemProgress>()
                .map { it.itemId }
                .toSet()

            upsertModuleProgress(
                moduleId = moduleId,
                completedSubtopics = updatedIds.size,
                totalSubtopics = totalItemsInModule.coerceAtLeast(1)
            ).getOrThrow()

            updatedIds
        }
    }

    // --- RESULTADOS DE EXÁMENES ---

    suspend fun fetchExamResults(examId: String? = null): Result<List<UserExamResult>> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = currentUserId() ?: error("Usuario no autenticado")
            SupabaseClient.client
                .from("user_exam_results")
                .select {
                    filter {
                        eq("user_id", uid)
                        if (examId != null) {
                            eq("exam_id", examId)
                        }
                    }
                    order("completed_at", Order.DESCENDING)
                }
                .decodeList<UserExamResult>()
        }
    }

    suspend fun recordExamAttempt(
        examId: String,
        moduleId: String? = null,
        score: Double,
        passingScore: Double = 70.0,
        submittedCode: String? = null,
        compilerOutput: String? = null
    ): Result<UserExamResult> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = currentUserId() ?: error("Usuario no autenticado")

            val previousAttempts = SupabaseClient.client
                .from("user_exam_results")
                .select {
                    filter {
                        eq("user_id", uid)
                        eq("exam_id", examId)
                    }
                }
                .decodeList<UserExamResult>()

            val nextAttempt = (previousAttempts.maxOfOrNull { it.attemptNumber } ?: 0) + 1
            val passed = score >= passingScore

            val attempt = UserExamResult(
                userId = uid,
                examId = examId,
                moduleId = moduleId,
                score = score,
                passed = passed,
                attemptNumber = nextAttempt,
                submittedCode = submittedCode,
                compilerOutput = compilerOutput
            )

            SupabaseClient.client
                .from("user_exam_results")
                .insert(attempt) {
                    select()
                }
                .decodeSingle<UserExamResult>()
        }
    }
}