package com.kidslearning.alphabettracer.model

data class AlphabetLetter(
    val symbol: String,
    val nameInLanguage: String,
    val spokenText: String,
    val phoneticHint: String,
    val language: LearningLanguage
)
