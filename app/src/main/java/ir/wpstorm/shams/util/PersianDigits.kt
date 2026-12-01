package ir.wpstorm.shams.util

fun String.toPersianDigits(): String = map { char ->
    if (char in '0'..'9') {
        ('۰'.code + (char - '0')).toChar()
    } else {
        char
    }
}.joinToString("")
