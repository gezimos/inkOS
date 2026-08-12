package com.github.gezimos.inkos.helper

object T9Helper {

    // Standard phone keypad layout. 0 stands in for a space so multi-word labels stay matchable.
    private val LETTER_TO_DIGIT: Map<Char, Char> = buildMap {
        fun map(digit: Char, letters: String) = letters.forEach { put(it, digit) }
        map('2', "abc")
        map('3', "def")
        map('4', "ghi")
        map('5', "jkl")
        map('6', "mno")
        map('7', "pqrs")
        map('8', "tuv")
        map('9', "wxyz")
        put(' ', '0')
    }

    fun isT9Query(query: String): Boolean =
        query.isNotEmpty() && query.all { it.isDigit() }

    // Expects an already normalized (lowercase, accent-stripped) label.
    fun toDigits(normalizedLabel: String): String {
        val sb = StringBuilder(normalizedLabel.length)
        for (c in normalizedLabel) {
            when {
                c.isDigit() -> sb.append(c)
                else -> LETTER_TO_DIGIT[c]?.let { sb.append(it) }
            }
        }
        return sb.toString()
    }

    // Mirrors SearchHelper.scorePreNormalized: full prefix beats word start beats contains.
    fun score(normalizedLabel: String, digits: String, topScore: Int): Int {
        if (digits.isEmpty()) return 0
        val labelDigits = toDigits(normalizedLabel)
        if (labelDigits.isEmpty()) return 0

        if (labelDigits.startsWith(digits)) return topScore

        var wordStart = 0
        while (wordStart < labelDigits.length) {
            val next = labelDigits.indexOf('0', wordStart)
            if (next < 0) break
            val candidate = next + 1
            if (candidate < labelDigits.length &&
                labelDigits.startsWith(digits, candidate)
            ) {
                return topScore - 10
            }
            wordStart = candidate
        }

        if (labelDigits.contains(digits)) return topScore - 25
        return 0
    }

    // Digits only, for comparing a typed number against a stored phone number.
    fun stripNumber(raw: String): String = raw.filter { it.isDigit() }

    fun matchesNumber(phoneNumber: String?, digits: String): Boolean {
        if (phoneNumber.isNullOrEmpty() || digits.isEmpty()) return false
        val stripped = stripNumber(phoneNumber)
        if (stripped.isEmpty()) return false
        return stripped.startsWith(digits) || stripped.contains(digits)
    }
}
