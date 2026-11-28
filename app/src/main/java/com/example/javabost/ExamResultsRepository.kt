package com.example.javabost

import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserExamResultInsert(
    @SerialName("user_id") val userId: String,
    @SerialName("exam_id") val examId: String,
    @SerialName("module_id") val moduleId: String? = null,
    val score: Double,
    val passed: Boolean,
    @SerialName("attempt_number") val attemptNumber: Int,
    @SerialName("submitted_code") val submittedCode: String? = null,
    @SerialName("compiler_output") val compilerOutput: String? = null
)

@Serializable
data class UserExamResultRow(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("exam_id") val examId: String = "",
    @SerialName("module_id") val moduleId: String? = null,
    val score: Double = 0.0,
    val passed: Boolean = false,
    @SerialName("attempt_number") val attemptNumber: Int = 1,
    @SerialName("submitted_code") val submittedCode: String? = null,
    @SerialName("compiler_output") val compilerOutput: String? = null,
    @SerialName("completed_at") val completedAt: String = ""
)

object ExamResultsRepository {

    suspend fun saveExamResult(
        examId: String,
        moduleId: String? = null,
        score: Double,
        passingThreshold: Double = 70.0,
        submittedCode: String? = null,
        compilerOutput: String? = null
    ): Result<UserExamResultRow> = withContext(Dispatchers.IO) {
        try {
            val currentUser = SupabaseClient.client.auth.currentUserOrNull()
                ?: return@withContext Result.failure(IllegalStateException("Usuario no autenticado"))

            val userId = currentUser.id

            // Obtener el último intento para incrementar attempt_number
            val previousAttempts = SupabaseClient.client
                .from("user_exam_results")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("exam_id", examId)
                    }
                    order("attempt_number", Order.DESCENDING)
                    limit(1)
                }
                .decodeList<UserExamResultRow>()

            val nextAttempt = (previousAttempts.firstOrNull()?.attemptNumber ?: 0) + 1
            val boundedScore = score.coerceIn(0.0, 100.0)
            val isPassed = boundedScore >= passingThreshold

            val payload = UserExamResultInsert(
                userId = userId,
                examId = examId,
                moduleId = moduleId,
                score = boundedScore,
                passed = isPassed,
                attemptNumber = nextAttempt,
                submittedCode = submittedCode,
                compilerOutput = compilerOutput
            )

            val inserted = SupabaseClient.client
                .from("user_exam_results")
                .insert(payload) {
                    select()
                }
                .decodeSingle<UserExamResultRow>()

            Result.success(inserted)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserExamResults(): Map<String, UserExamResultRow> = withContext(Dispatchers.IO) {
        try {
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return@withContext emptyMap()
            val rows = SupabaseClient.client
                .from("user_exam_results")
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                    order("attempt_number", Order.DESCENDING)
                }
                .decodeList<UserExamResultRow>()

            // Devuelve el intento más reciente por cada exam_id
            rows.groupBy { it.examId }.mapValues { (_, list) -> list.first() }
        } catch (_: Exception) {
            emptyMap()
        }
    }
}