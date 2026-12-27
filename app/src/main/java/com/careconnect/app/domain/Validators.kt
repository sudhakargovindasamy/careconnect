package com.careconnect.app.domain

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeParseException

object Validators {
    const val MIN_ADULT_AGE = 18

    fun calculateAge(isoDob: String, today: LocalDate = LocalDate.now()): Int? {
        return try {
            val dob = LocalDate.parse(isoDob.trim())
            if (dob.isAfter(today)) return null
            Period.between(dob, today).years
        } catch (_: DateTimeParseException) {
            null
        }
    }

    fun isAdultDob(isoDob: String, today: LocalDate = LocalDate.now()): Boolean {
        val age = calculateAge(isoDob, today) ?: return false
        return age >= MIN_ADULT_AGE
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.length < 6 || trimmed.any { it.isWhitespace() }) return false
        val parts = trimmed.split("@")
        if (parts.size != 2) return false
        val (local, domain) = parts
        return local.isNotEmpty() && domain.contains(".") &&
            !domain.startsWith(".") && !domain.endsWith(".")
    }

    fun isValidPhone(phone: String): Boolean {
        val trimmed = phone.trim()
        if (trimmed.any { !it.isDigit() && it !in "+-() " }) return false
        val digits = trimmed.filter { it.isDigit() }
        return digits.length in 10..13
    }

    fun isValidOtp(otp: String): Boolean = otp.trim().length == 6 && otp.trim().all { it.isDigit() }
}
