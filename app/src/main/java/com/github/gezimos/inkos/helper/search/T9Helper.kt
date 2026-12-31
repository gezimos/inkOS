package com.github.gezimos.inkos.helper.search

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

    // Case-insensitive on purpose: SearchHelper.normalizeString returns UPPERCASE, so a
    // lowercase-keyed lookup would miss every letter and produce an empty digit string.
    fun toDigits(label: String): String {
        val sb = StringBuilder(label.length)
        for (c in label) {
            when {
                c.isDigit() -> sb.append(c)
                c.isWhitespace() -> sb.append('0')
                else -> LETTER_TO_DIGIT[c.lowercaseChar()]?.let { sb.append(it) }
            }
        }
        return sb.toString()
    }

    // normalizeString also strips spaces, which would collapse "Margarita Osmani" into one word and
    // make surname matching impossible. Normalize per word and keep the boundaries.
    fun normalizeName(rawName: String): String =
        rawName.trim().split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .joinToString(" ") { SearchHelper.normalizeString(it) }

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

        return 0
    }

    // Digits only, for comparing a typed number against a stored phone number.
    fun stripNumber(raw: String): String = raw.filter { it.isDigit() }

    // Prefix only. Matching anywhere inside the number means two digits pull in half the
    // phonebook, and the minimum length keeps very short queries from doing the same.
    const val MIN_NUMBER_MATCH = 3

    fun canonicalNumber(raw: String): String {
        val trimmed = raw.trim()
        val digits = stripNumber(trimmed)
        return if (trimmed.startsWith("+")) "00$digits" else digits
    }

    fun matchesNumberPrefix(phoneNumber: String?, query: String): Boolean {
        if (phoneNumber.isNullOrEmpty()) return false
        val q = canonicalNumber(query)
        return q.isNotEmpty() && canonicalNumber(phoneNumber).startsWith(q)
    }

    fun matchesNumber(phoneNumber: String?, query: String): Boolean {
        if (phoneNumber.isNullOrEmpty()) return false
        val q = canonicalNumber(query)
        if (q.length < MIN_NUMBER_MATCH) return false
        val stored = canonicalNumber(phoneNumber)
        if (stored.isEmpty()) return false
        if (stored.startsWith(q)) return true
        if (stored.startsWith("00") && !q.startsWith("00")) {
            for (skip in 2..6) {
                if (stored.length > skip && stored.startsWith(q, skip)) return true
            }
        }
        return false
    }
}
