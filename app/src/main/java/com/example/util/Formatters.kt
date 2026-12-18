package com.example.util

import java.text.NumberFormat
import java.util.Locale

private val indianLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()
private val gstinRegex = Regex("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$")
private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getIntegerInstance(indianLocale)
    return "₹${formatter.format(amount)}"
}

fun isValidOptionalGstin(input: String): Boolean {
    val trimmed = input.trim().uppercase(Locale.US)
    if (trimmed.isEmpty()) return true
    return gstinRegex.matches(trimmed)
}

fun isValidEmail(input: String): Boolean {
    return emailRegex.matches(input.trim())
}
