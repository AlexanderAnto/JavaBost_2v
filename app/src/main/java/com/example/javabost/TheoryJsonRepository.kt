package com.example.javabost

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class TheoryCurriculumFile(
    val curriculum: String = "",
    @SerialName("total_modules") val totalModules: Int = 0,
    @SerialName("total_subtopics") val totalSubtopics: Int = 0,
    val modules: List<TheoryModuleJson> = emptyList()
)

@Serializable
data class TheoryModuleJson(
    @SerialName("module_number") val moduleNumber: Int,
    @SerialName("title_es") val titleEs: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("description_es") val descriptionEs: String = "",
    @SerialName("description_en") val descriptionEn: String = "",
    @SerialName("icon_key") val iconKey: String = "book-open",
    @SerialName("is_published") val isPublished: Boolean = true,
    val subtopics: List<TheorySubtopicJson> = emptyList()
)

@Serializable
data class TheorySubtopicJson(
    @SerialName("code_label") val codeLabel: String,
    @SerialName("sort_order") val sortOrder: Int = 1,
    @SerialName("title_es") val titleEs: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("summary_es") val summaryEs: String = "",
    @SerialName("summary_en") val summaryEn: String = "",
    val theory: TheoryLocalizedPair = TheoryLocalizedPair(),
    @SerialName("code_example") val codeExample: String = ""
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleEs
    fun summary(lang: String): String = if (lang == "en") summaryEn else summaryEs
    fun sections(lang: String): TheoryLocalizedSection = if (lang == "en") theory.en else theory.es
}

@Serializable
data class TheoryLocalizedPair(
    val es: TheoryLocalizedSection = TheoryLocalizedSection(),
    val en: TheoryLocalizedSection = TheoryLocalizedSection()
)

@Serializable
data class TheoryLocalizedSection(
    @SerialName("from_scratch") val fromScratch: String = "",
    @SerialName("deeper_dive") val deeperDive: String = "",
    @SerialName("full_text") val fullText: String = ""
)

object TheoryJsonRepository {
    private const val ASSET_FILE_NAME = "teoria_java_poo_por_modulo-v1.json"

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Volatile
    private var cachedFile: TheoryCurriculumFile? = null

    suspend fun loadCurriculum(context: Context): Result<TheoryCurriculumFile> =
        withContext(Dispatchers.IO) {
            runCatching {
                cachedFile?.let { return@runCatching it }
                val rawJson = context.assets.open(ASSET_FILE_NAME).bufferedReader().use { it.readText() }
                val parsed = jsonParser.decodeFromString<TheoryCurriculumFile>(rawJson)
                cachedFile = parsed
                parsed
            }
        }

    suspend fun getSubtopicsForModule(
        context: Context,
        moduleNumber: Int
    ): Result<List<TheorySubtopicJson>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val curriculum = loadCurriculum(context).getOrThrow()
                curriculum.modules
                    .firstOrNull { it.moduleNumber == moduleNumber }
                    ?.subtopics
                    ?.sortedBy { it.sortOrder }
                    ?: emptyList()
            }
        }
}
