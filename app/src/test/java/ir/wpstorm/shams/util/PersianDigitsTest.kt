package ir.wpstorm.shams.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianDigitsTest {
    @Test
    fun convertsAsciiDigitsAndPreservesOtherCharacters() {
        assertEquals("درس ۱۲۳ - ۴.۵", "درس 123 - 4.5".toPersianDigits())
    }
}
