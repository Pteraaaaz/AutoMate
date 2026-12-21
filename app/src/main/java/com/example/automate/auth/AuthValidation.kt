package com.example.automate.auth

object AuthValidation {
    /** Accept common Indonesian national/international notation, reject arbitrary symbols. */
    fun phone(raw: String): String? {
        if (!raw.matches(Regex("[+0-9 ()-]+"))) return null
        val compact = raw.replace(Regex("[ ()-]"), "")
        val national = when {
            compact.startsWith("+62") -> compact.drop(3)
            compact.startsWith("62") -> compact.drop(2)
            compact.startsWith("0") -> compact.drop(1)
            else -> compact
        }
        return if (national.matches(Regex("8[0-9]{8,11}"))) "+62$national" else null
    }

    fun email(value: String) = value.trim().matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$"))
    fun password(value: String) = value.length >= 8
    fun strength(value: String): Int {
        if (value.isEmpty()) return 0
        if (value.length < 8) return 1
        return 2 + (if (value.any(Char::isLetter) && value.any(Char::isDigit)) 1 else 0) +
            (if (value.length >= 12 && value.any { !it.isLetterOrDigit() }) 1 else 0)
    }
    fun mask(phone: String) = phone.take(3) + " •••• ••• " + phone.takeLast(3)
}
