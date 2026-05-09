package com.example.logosquest.ui

data class DifficultyUi(
    val key: String,
    val label: String
)

val DifficultyOptions = listOf(
    DifficultyUi("easy", "Starter"),
    DifficultyUi("medium", "Explorer"),
    DifficultyUi("hard", "Scholar"),
    DifficultyUi("very_hard", "Oracle")
)

fun getDifficultyLabel(key: String): String {
    return DifficultyOptions.firstOrNull { it.key == key.lowercase() }?.label ?: key.replaceFirstChar { it.uppercase() }
}
