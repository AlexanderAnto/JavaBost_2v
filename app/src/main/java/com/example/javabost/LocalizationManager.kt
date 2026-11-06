package com.example.javabost

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject

class LocalizationManager(context: Context) {
    var currentLang by mutableStateOf("es")
        private set

    private var jsonMap = mutableMapOf<String, String>()

    // Estado para forzar la recomposición en todas las pantallas al cambiar de idioma
    private var translationVersion by mutableStateOf(0)

    init {
        val prefs = context.getSharedPreferences("JavaBoostPrefs", Context.MODE_PRIVATE)
        currentLang = prefs.getString("SELECTED_LANG", "es") ?: "es"
        loadTranslations(context, currentLang)
    }

    fun changeLanguage(context: Context, lang: String) {
        currentLang = lang
        val prefs = context.getSharedPreferences("JavaBoostPrefs", Context.MODE_PRIVATE)
        prefs.edit().putString("SELECTED_LANG", lang).apply()
        loadTranslations(context, lang)
        translationVersion++ // Incrementa para actualizar la UI de inmediato
    }

    private fun loadTranslations(context: Context, lang: String) {
        try {
            val fileName = "locales/$lang.json"
            val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            jsonMap.clear()
            val keys = jsonObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                jsonMap[key] = jsonObject.getString(key)
            }
        } catch (e: Exception) {
            Log.e("LocalizationManager", "Error cargando archivo de traducción: ${e.localizedMessage}")
        }
    }

    fun getString(key: String): String {
        // Al leer 'translationVersion' aquí, Compose sabe que debe recomponer cuando cambie el idioma
        @Suppress("UNUSED_VARIABLE")
        val v = translationVersion
        return jsonMap[key] ?: key
    }
}