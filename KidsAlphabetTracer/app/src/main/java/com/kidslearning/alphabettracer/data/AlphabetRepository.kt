package com.kidslearning.alphabettracer.data

import com.kidslearning.alphabettracer.model.AlphabetLetter
import com.kidslearning.alphabettracer.model.LearningLanguage

object AlphabetRepository {

    private val englishLetters: List<AlphabetLetter> = listOf(
        AlphabetLetter("A", "A", "A", "Ay", LearningLanguage.ENGLISH),
        AlphabetLetter("B", "B", "B", "Bee", LearningLanguage.ENGLISH),
        AlphabetLetter("C", "C", "C", "See", LearningLanguage.ENGLISH),
        AlphabetLetter("D", "D", "D", "Dee", LearningLanguage.ENGLISH),
        AlphabetLetter("E", "E", "E", "Ee", LearningLanguage.ENGLISH),
        AlphabetLetter("F", "F", "F", "Eff", LearningLanguage.ENGLISH),
        AlphabetLetter("G", "G", "G", "Jee", LearningLanguage.ENGLISH),
        AlphabetLetter("H", "H", "H", "Aitch", LearningLanguage.ENGLISH),
        AlphabetLetter("I", "I", "I", "Eye", LearningLanguage.ENGLISH),
        AlphabetLetter("J", "J", "J", "Jay", LearningLanguage.ENGLISH),
        AlphabetLetter("K", "K", "K", "Kay", LearningLanguage.ENGLISH),
        AlphabetLetter("L", "L", "L", "Ell", LearningLanguage.ENGLISH),
        AlphabetLetter("M", "M", "M", "Emm", LearningLanguage.ENGLISH),
        AlphabetLetter("N", "N", "N", "Enn", LearningLanguage.ENGLISH),
        AlphabetLetter("O", "O", "O", "Oh", LearningLanguage.ENGLISH),
        AlphabetLetter("P", "P", "P", "Pee", LearningLanguage.ENGLISH),
        AlphabetLetter("Q", "Q", "Q", "Kyoo", LearningLanguage.ENGLISH),
        AlphabetLetter("R", "R", "R", "Arr", LearningLanguage.ENGLISH),
        AlphabetLetter("S", "S", "S", "Ess", LearningLanguage.ENGLISH),
        AlphabetLetter("T", "T", "T", "Tee", LearningLanguage.ENGLISH),
        AlphabetLetter("U", "U", "U", "Yoo", LearningLanguage.ENGLISH),
        AlphabetLetter("V", "V", "V", "Vee", LearningLanguage.ENGLISH),
        AlphabetLetter("W", "W", "W", "Double-yoo", LearningLanguage.ENGLISH),
        AlphabetLetter("X", "X", "X", "Ex", LearningLanguage.ENGLISH),
        AlphabetLetter("Y", "Y", "Y", "Why", LearningLanguage.ENGLISH),
        AlphabetLetter("Z", "Z", "Z", "Zee", LearningLanguage.ENGLISH)
    )

    private val urduLetters: List<AlphabetLetter> = listOf(
        AlphabetLetter("ا", "الف", "الف", "Alif", LearningLanguage.URDU),
        AlphabetLetter("ب", "بے", "بے", "Bay", LearningLanguage.URDU),
        AlphabetLetter("پ", "پے", "پے", "Pay", LearningLanguage.URDU),
        AlphabetLetter("ت", "تے", "تے", "Tay", LearningLanguage.URDU),
        AlphabetLetter("ٹ", "ٹے", "ٹے", "Ttay", LearningLanguage.URDU),
        AlphabetLetter("ث", "ثے", "ثے", "Say", LearningLanguage.URDU),
        AlphabetLetter("ج", "جیم", "جیم", "Jeem", LearningLanguage.URDU),
        AlphabetLetter("چ", "چے", "چے", "Chay", LearningLanguage.URDU),
        AlphabetLetter("ح", "حے", "حے", "Hay", LearningLanguage.URDU),
        AlphabetLetter("خ", "خے", "خے", "Khay", LearningLanguage.URDU),
        AlphabetLetter("د", "دال", "دال", "Daal", LearningLanguage.URDU),
        AlphabetLetter("ڈ", "ڈال", "ڈال", "Ddaal", LearningLanguage.URDU),
        AlphabetLetter("ذ", "ذال", "ذال", "Zaal", LearningLanguage.URDU),
        AlphabetLetter("ر", "رے", "رے", "Ray", LearningLanguage.URDU),
        AlphabetLetter("ڑ", "ڑے", "ڑے", "Rray", LearningLanguage.URDU),
        AlphabetLetter("ز", "زے", "زے", "Zay", LearningLanguage.URDU),
        AlphabetLetter("ژ", "ژے", "ژے", "Zhay", LearningLanguage.URDU),
        AlphabetLetter("س", "سین", "سین", "Seen", LearningLanguage.URDU),
        AlphabetLetter("ش", "شین", "شین", "Sheen", LearningLanguage.URDU),
        AlphabetLetter("ص", "صاد", "صاد", "Suaad", LearningLanguage.URDU),
        AlphabetLetter("ض", "ضاد", "ضاد", "Zuaad", LearningLanguage.URDU),
        AlphabetLetter("ط", "طوئے", "طوئے", "Toy", LearningLanguage.URDU),
        AlphabetLetter("ظ", "ظوئے", "ظوئے", "Zoy", LearningLanguage.URDU),
        AlphabetLetter("ع", "عین", "عین", "Ain", LearningLanguage.URDU),
        AlphabetLetter("غ", "غین", "غین", "Ghain", LearningLanguage.URDU),
        AlphabetLetter("ف", "فے", "فے", "Fay", LearningLanguage.URDU),
        AlphabetLetter("ق", "قاف", "قاف", "Qaaf", LearningLanguage.URDU),
        AlphabetLetter("ک", "کاف", "کاف", "Kaaf", LearningLanguage.URDU),
        AlphabetLetter("گ", "گاف", "گاف", "Gaaf", LearningLanguage.URDU),
        AlphabetLetter("ل", "لام", "لام", "Laam", LearningLanguage.URDU),
        AlphabetLetter("م", "میم", "میم", "Meem", LearningLanguage.URDU),
        AlphabetLetter("ن", "نون", "نون", "Noon", LearningLanguage.URDU),
        AlphabetLetter("و", "واؤ", "واؤ", "Wao", LearningLanguage.URDU),
        AlphabetLetter("ہ", "ہے", "ہے", "Chhoti Hay", LearningLanguage.URDU),
        AlphabetLetter("ء", "ہمزہ", "ہمزہ", "Hamza", LearningLanguage.URDU),
        AlphabetLetter("ی", "چھوٹی یے", "چھوٹی یے", "Chhoti Yay", LearningLanguage.URDU),
        AlphabetLetter("ے", "بڑی یے", "بڑی یے", "Bari Yay", LearningLanguage.URDU)
    )

    private val arabicLetters: List<AlphabetLetter> = listOf(
        AlphabetLetter("أ", "ألف", "ألف", "Alif", LearningLanguage.ARABIC),
        AlphabetLetter("ب", "باء", "باء", "Baa", LearningLanguage.ARABIC),
        AlphabetLetter("ت", "تاء", "تاء", "Taa", LearningLanguage.ARABIC),
        AlphabetLetter("ث", "ثاء", "ثاء", "Thaa", LearningLanguage.ARABIC),
        AlphabetLetter("ج", "جيم", "جيم", "Jeem", LearningLanguage.ARABIC),
        AlphabetLetter("ح", "حاء", "حاء", "Haa", LearningLanguage.ARABIC),
        AlphabetLetter("خ", "خاء", "خاء", "Khaa", LearningLanguage.ARABIC),
        AlphabetLetter("د", "دال", "دال", "Daal", LearningLanguage.ARABIC),
        AlphabetLetter("ذ", "ذال", "ذال", "Dhaal", LearningLanguage.ARABIC),
        AlphabetLetter("ر", "راء", "راء", "Raa", LearningLanguage.ARABIC),
        AlphabetLetter("ز", "زاي", "زاي", "Zaay", LearningLanguage.ARABIC),
        AlphabetLetter("س", "سين", "سين", "Seen", LearningLanguage.ARABIC),
        AlphabetLetter("ش", "شين", "شين", "Sheen", LearningLanguage.ARABIC),
        AlphabetLetter("ص", "صاد", "صاد", "Saad", LearningLanguage.ARABIC),
        AlphabetLetter("ض", "ضاد", "ضاد", "Daad", LearningLanguage.ARABIC),
        AlphabetLetter("ط", "طاء", "طاء", "Taa (heavy)", LearningLanguage.ARABIC),
        AlphabetLetter("ظ", "ظاء", "ظاء", "Dhaa", LearningLanguage.ARABIC),
        AlphabetLetter("ع", "عين", "عين", "Ayn", LearningLanguage.ARABIC),
        AlphabetLetter("غ", "غين", "غين", "Ghayn", LearningLanguage.ARABIC),
        AlphabetLetter("ف", "فاء", "فاء", "Faa", LearningLanguage.ARABIC),
        AlphabetLetter("ق", "قاف", "قاف", "Qaaf", LearningLanguage.ARABIC),
        AlphabetLetter("ك", "كاف", "كاف", "Kaaf", LearningLanguage.ARABIC),
        AlphabetLetter("ل", "لام", "لام", "Laam", LearningLanguage.ARABIC),
        AlphabetLetter("م", "ميم", "ميم", "Meem", LearningLanguage.ARABIC),
        AlphabetLetter("ن", "نون", "نون", "Noon", LearningLanguage.ARABIC),
        AlphabetLetter("ه", "هاء", "هاء", "Haa", LearningLanguage.ARABIC),
        AlphabetLetter("و", "واو", "واو", "Waaw", LearningLanguage.ARABIC),
        AlphabetLetter("ي", "ياء", "ياء", "Yaa", LearningLanguage.ARABIC)
    )

    fun getLetters(language: LearningLanguage): List<AlphabetLetter> = when (language) {
        LearningLanguage.ENGLISH -> englishLetters
        LearningLanguage.URDU -> urduLetters
        LearningLanguage.ARABIC -> arabicLetters
    }
}
