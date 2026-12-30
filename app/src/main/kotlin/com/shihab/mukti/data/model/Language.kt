package com.shihab.mukti.data.model

/** Languages the app can show its own text in. */
enum class Language(val label: String) {
    ENGLISH("English"),
    BENGALI("বাংলা"),
}

/** What the Language setting stores: an explicit language or follow the phone's locale. */
enum class LanguageSetting {
    SYSTEM,
    ENGLISH,
    BENGALI,
}
