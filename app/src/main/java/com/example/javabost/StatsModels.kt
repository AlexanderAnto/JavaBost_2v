package com.example.javabost

data class ModuleProgressUiItem(
    val moduleId: String,
    val moduleNumber: Int,
    val titleEs: String,
    val titleEn: String,
    val completedItems: Int,
    val totalItems: Int,
    val progressPercent: Int,
    val isCompleted: Boolean
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleEs
}