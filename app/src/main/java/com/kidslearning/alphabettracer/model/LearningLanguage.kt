package com.kidslearning.alphabettracer.model

import androidx.compose.ui.graphics.Color
import com.kidslearning.alphabettracer.ui.theme.ArabicTeal
import com.kidslearning.alphabettracer.ui.theme.EnglishIndigo
import com.kidslearning.alphabettracer.ui.theme.UrduEmerald
import java.util.Locale

enum class LearningLanguage(
    val id: String,
    val title: String,
    val nativeTitle: String,
    val sampleLetters: String,
    val subtitle: String,
    val isRtl: Boolean,
    val accentColor: Color,
    val cardBackground: Color,
    val primaryLocale: Locale,
    val fallbackLocale: Locale
) {
    ENGLISH(
        id = "english",
        title = "English",
        nativeTitle = "English",
        sampleLetters = "A  B  C",
        subtitle = "Trace & Learn A–Z",
        isRtl = false,
        accentColor = EnglishIndigo,
        cardBackground = Color(0xFFE8EEFF),
        primaryLocale = Locale.US,
        fallbackLocale = Locale.ENGLISH
    ),
    URDU(
        id = "urdu",
        title = "Urdu",
        nativeTitle = "اردو",
        sampleLetters = "ا  ب  پ",
        subtitle = "حروفِ تہجی لکھیں اور سنیں",
        isRtl = true,
        accentColor = UrduEmerald,
        cardBackground = Color(0xFFE6F7EE),
        primaryLocale = Locale("ur", "PK"),
        fallbackLocale = Locale("ur")
    ),
    ARABIC(
        id = "arabic",
        title = "Arabic",
        nativeTitle = "العربية",
        sampleLetters = "أ  ب  ت",
        subtitle = "تعلّم وكتابة الحروف العربية",
        isRtl = true,
        accentColor = ArabicTeal,
        cardBackground = Color(0xFFE3F5F3),
        primaryLocale = Locale("ar", "SA"),
        fallbackLocale = Locale("ar")
    );

    companion object {
        fun fromId(id: String?): LearningLanguage =
            entries.firstOrNull { it.id == id } ?: ENGLISH
    }
}
