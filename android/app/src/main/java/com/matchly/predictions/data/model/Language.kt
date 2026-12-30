package com.matchly.predictions.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class Language(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    TURKISH("tr", "Türkçe"),
    FRENCH("fr", "Français"),
    SPANISH("es", "Español"),
    GERMAN("de", "Deutsch"),
    ITALIAN("it", "Italiano"),
    PORTUGUESE("pt", "Português"),
    CHINESE("zh", "中文"),
    RUSSIAN("ru", "Русский"),
    ARABIC("ar", "العربية")
}
