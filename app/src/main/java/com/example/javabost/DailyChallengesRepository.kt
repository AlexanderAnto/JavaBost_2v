package com.example.javabost

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.json.JSONArray

@Serializable
data class DbDailyChallenge(
    val id: String,
    val slug: String,
    val difficulty: String, // "basic" | "normal" | "hard"
    @SerialName("title_es") val titleEs: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("description_es") val descriptionEs: String,
    @SerialName("description_en") val descriptionEn: String,
    @SerialName("examples_json") val examplesJson: String = "[]",
    @SerialName("closing_note_es") val closingNoteEs: String = "",
    @SerialName("closing_note_en") val closingNoteEn: String = "",
    @SerialName("starter_code") val starterCode: String,
    @SerialName("completion_rate_percent") val completionRatePercent: Int = 75,
    @SerialName("tags_json") val tagsJson: String = "[]",
    @SerialName("sort_order") val sortOrder: Int = 1
)

@Serializable
data class DbChallengeTestCase(
    val id: String,
    @SerialName("challenge_id") val challengeId: String,
    @SerialName("case_type") val caseType: String, // "valid" | "null_case" | "error_case"
    @SerialName("name_es") val nameEs: String,
    @SerialName("name_en") val nameEn: String,
    @SerialName("invocation_code") val invocationCode: String,
    @SerialName("expected_output") val expectedOutput: String,
    @SerialName("sort_order") val sortOrder: Int = 1
)

data class RemoteChallengeWithTests(
    val challenge: DbDailyChallenge,
    val testCases: List<DbChallengeTestCase>
) {
    fun title(lang: String): String = if (lang == "en") challenge.titleEn else challenge.titleEs
    fun description(lang: String): String = if (lang == "en") challenge.descriptionEn else challenge.descriptionEs
    fun closingNote(lang: String): String = if (lang == "en") challenge.closingNoteEn else challenge.closingNoteEs

    fun difficultyEnum(): ChallengeDifficulty = when (challenge.difficulty.lowercase()) {
        "normal" -> ChallengeDifficulty.NORMAL
        "hard" -> ChallengeDifficulty.HARD
        else -> ChallengeDifficulty.BASIC
    }

    fun examples(): List<ChallengeExample> = runCatching {
        val arr = JSONArray(challenge.examplesJson)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    ChallengeExample(
                        input = obj.optString("input", ""),
                        output = obj.optString("output", "")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun tags(): List<String> = runCatching {
        val arr = JSONArray(challenge.tagsJson)
        buildList {
            for (i in 0 until arr.length()) {
                add(arr.getString(i))
            }
        }
    }.getOrDefault(emptyList())
}

object DailyChallengesRepository {

    suspend fun fetchChallengesByDifficulty(difficulty: ChallengeDifficulty): Result<List<RemoteChallengeWithTests>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val challenges = SupabaseClient.client
                    .from("daily_challenges")
                    .select {
                        filter {
                            eq("is_published", true)
                            eq("difficulty", difficulty.key)
                        }
                        order("sort_order", Order.ASCENDING)
                    }
                    .decodeList<DbDailyChallenge>()

                challenges.map { ch ->
                    val cases = SupabaseClient.client
                        .from("challenge_test_cases")
                        .select {
                            filter {
                                eq("challenge_id", ch.id)
                            }
                            order("sort_order", Order.ASCENDING)
                        }
                        .decodeList<DbChallengeTestCase>()

                    RemoteChallengeWithTests(challenge = ch, testCases = cases)
                }
            }
        }
}