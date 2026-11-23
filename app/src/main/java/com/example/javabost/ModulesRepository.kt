package com.example.javabost

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CourseModule(
    val id: String,
    @SerialName("module_number") val moduleNumber: Int,
    @SerialName("title_es") val titleEs: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("description_es") val descriptionEs: String,
    @SerialName("description_en") val descriptionEn: String,
    @SerialName("icon_key") val iconKey: String = "code",
    @SerialName("is_published") val isPublished: Boolean = true
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleEs
    fun description(lang: String): String = if (lang == "en") descriptionEn else descriptionEs
}

@Serializable
data class ModuleSubtopic(
    val id: String,
    @SerialName("module_id") val moduleId: String,
    @SerialName("code_label") val codeLabel: String,
    @SerialName("sort_order") val sortOrder: Int,
    @SerialName("title_es") val titleEs: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("summary_es") val summaryEs: String,
    @SerialName("summary_en") val summaryEn: String,
    @SerialName("content_es") val contentEs: String,
    @SerialName("content_en") val contentEn: String,
    @SerialName("code_example") val codeExample: String? = null
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleEs
    fun summary(lang: String): String = if (lang == "en") summaryEn else summaryEs
    fun content(lang: String): String = if (lang == "en") contentEn else contentEs
}

object ModulesRepository {

    suspend fun fetchModules(): Result<List<CourseModule>> = withContext(Dispatchers.IO) {
        runCatching {
            SupabaseClient.client
                .from("modules")
                .select {
                    filter {
                        eq("is_published", true)
                    }
                    order("module_number", Order.ASCENDING)
                }
                .decodeList<CourseModule>()
        }
    }

    suspend fun fetchSubtopics(moduleId: String): Result<List<ModuleSubtopic>> = withContext(Dispatchers.IO) {
        runCatching {
            SupabaseClient.client
                .from("module_subtopics")
                .select {
                    filter {
                        eq("module_id", moduleId)
                    }
                    order("sort_order", Order.ASCENDING)
                }
                .decodeList<ModuleSubtopic>()
        }
    }
}