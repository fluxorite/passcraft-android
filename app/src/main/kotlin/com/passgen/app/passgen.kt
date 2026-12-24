package com.passgen.app

import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val APP_NAME = "Passcraft 🔐"
const val AUTHOR_NAME = "HANSRAJ"
const val MAX_COUNT = 100
const val MIN_LENGTH = 4
const val MAX_LENGTH = 128

const val HELP_TEXT = """How to use:
1. Enter how many passwords you want (1 - 100; above 100 uses 100).
2. Enter password length (4 - 128; above 128 uses 128).
3. Tap Generate to view passwords on screen.
4. Tap Copy on any password to copy it.
5. Tap Save to store directly inside Documents/ with date & time (never overwrites old files)."""

const val MIT_LICENSE_TEXT = """MIT License

Copyright (c) 2026 HANSRAJ

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE."""

fun generateMixPassword(length: Int): String {
    val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val lower = "abcdefghijklmnopqrstuvwxyz"
    val digits = "0123456789"
    val symbols = "!@#\$%^&*()-_=+[]{}?"
    val pool = upper + lower + digits + symbols

    val random = SecureRandom()
    return buildString(length) {
        for (i in 0 until length) {
            val idx = random.nextInt(pool.length)
            append(pool[idx])
        }
    }
}

fun buildTimestampedTxtFileName(rawName: String): String {
    val trimmed = rawName.trim()
    val baseRaw = if (trimmed.isEmpty()) "passwords" else trimmed
    val cleanBase = if (baseRaw.endsWith(".txt", ignoreCase = true)) {
        baseRaw.dropLast(4)
    } else {
        baseRaw
    }.ifEmpty { "passwords" }

    val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date())
    return "${cleanBase}_${stamp}.txt"
}

fun formatPasswordsText(passwords: List<String>): String {
    return buildString {
        appendLine("App     : $APP_NAME")
        appendLine("Author  : $AUTHOR_NAME")
        appendLine("License : MIT")
        appendLine("======================================")
        passwords.forEachIndexed { idx, pwd ->
            appendLine("${idx + 1}. $pwd")
        }
    }
}
