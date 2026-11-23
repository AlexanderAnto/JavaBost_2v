package com.example.javabost

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ModuleItem(
    val id: String,
    @SerialName("module_id") val moduleId: String,
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("code_label") val codeLabel: String,
    @SerialName("item_type") val itemType: String, // "theory" | "practice" | "exam"
    @SerialName("sort_order") val sortOrder: Int = 1,
    @SerialName("title_es") val titleEs: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("description_es") val descriptionEs: String = "",
    @SerialName("description_en") val descriptionEn: String = "",
    @SerialName("content_es") val contentEs: String = "",
    @SerialName("content_en") val contentEn: String = "",
    @SerialName("starter_code") val starterCode: String? = null,
    @SerialName("exam_ref_id") val examRefId: String? = null
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleEs
    fun description(lang: String): String = if (lang == "en") descriptionEn else descriptionEs
    fun content(lang: String): String = if (lang == "en") contentEn else contentEs
}

object ModuleItemsRepository {
    suspend fun fetchItems(moduleId: String): Result<List<ModuleItem>> = withContext(Dispatchers.IO) {
        runCatching {
            SupabaseClient.client
                .from("module_items")
                .select {
                    filter {
                        eq("module_id", moduleId)
                        eq("is_published", true)
                    }
                    order("sort_order", Order.ASCENDING)
                }
                .decodeList<ModuleItem>()
        }
    }
}