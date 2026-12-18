package com.example.data

enum class GameLanguage(
    val code: String,
    val nativeName: String
) {
    ENGLISH("en", "English"),
    FRENCH("fr", "Français"),
    GERMAN("de", "Deutsch");

    companion object {
        fun fromCode(code: String): GameLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class TouchControlsMode {
    AUTO_DETECT,
    ALWAYS_ON,
    OFF
}
