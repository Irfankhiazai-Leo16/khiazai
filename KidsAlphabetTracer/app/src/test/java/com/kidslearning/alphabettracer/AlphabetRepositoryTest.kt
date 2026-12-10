package com.kidslearning.alphabettracer

import com.kidslearning.alphabettracer.data.AlphabetRepository
import com.kidslearning.alphabettracer.model.LearningLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlphabetRepositoryTest {

    @Test
    fun allLanguagesHaveExpectedCountsAndSpokenForms() {
        val english = AlphabetRepository.getLetters(LearningLanguage.ENGLISH)
        val urdu = AlphabetRepository.getLetters(LearningLanguage.URDU)
        val arabic = AlphabetRepository.getLetters(LearningLanguage.ARABIC)

        assertEquals(26, english.size)
        assertEquals(37, urdu.size)
        assertEquals(28, arabic.size)

        (english + urdu + arabic).forEach { letter ->
            assertTrue(letter.symbol.isNotBlank())
            assertTrue(letter.nameInLanguage.isNotBlank())
            assertTrue(letter.spokenText.isNotBlank())
            assertTrue(letter.phoneticHint.isNotBlank())
        }
    }

    @Test
    fun fromIdResolvesAllLanguagesWithEnglishFallback() {
        assertEquals(LearningLanguage.ENGLISH, LearningLanguage.fromId("english"))
        assertEquals(LearningLanguage.URDU, LearningLanguage.fromId("urdu"))
        assertEquals(LearningLanguage.ARABIC, LearningLanguage.fromId("arabic"))
        assertEquals(LearningLanguage.ENGLISH, LearningLanguage.fromId(null))
        assertEquals(LearningLanguage.ENGLISH, LearningLanguage.fromId("unknown"))
    }
}
