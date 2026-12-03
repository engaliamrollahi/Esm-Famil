package com.example.model

import java.util.Calendar

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int,
) {
    fun toCanonicalString(): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year/$m/$d"
    }

    fun formatForDisplay(language: AppLanguage): String {
        val raw = toCanonicalString()
        return if (language == AppLanguage.PERSIAN) toPersianDigits(raw) else raw
    }

    companion object {
        private fun toPersianDigits(input: String): String {
            val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
            return buildString(input.length) {
                input.forEach { ch ->
                    if (ch in '0'..'9') append(persian[ch - '0']) else append(ch)
                }
            }
        }
    }
}

object PersianCalendarHelper {

    val MONTH_NAMES_FA = listOf(
        "فروردین",
        "اردیبهشت",
        "خرداد",
        "تیر",
        "مرداد",
        "شهریور",
        "مهر",
        "آبان",
        "آذر",
        "دی",
        "بهمن",
        "اسفند",
    )

    val MONTH_NAMES_EN = listOf(
        "Farvardin",
        "Ordibehesht",
        "Khordad",
        "Tir",
        "Mordad",
        "Shahrivar",
        "Mehr",
        "Aban",
        "Azar",
        "Dey",
        "Bahman",
        "Esfand",
    )

    fun monthName(month: Int, language: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return if (language == AppLanguage.PERSIAN) MONTH_NAMES_FA[idx] else MONTH_NAMES_EN[idx]
    }

    fun todayJalali(nowMs: Long = System.currentTimeMillis()): JalaliDate {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return gregorianToJalali(
            gYear = cal.get(Calendar.YEAR),
            gMonth = cal.get(Calendar.MONTH) + 1,
            gDay = cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun isJalaliLeapYear(jYear: Int): Boolean {
        val rem = ((jYear % 33) + 33) % 33
        return rem == 1 || rem == 5 || rem == 9 || rem == 13 || rem == 17 || rem == 22 || rem == 26 || rem == 30
    }

    fun daysInJalaliMonth(jYear: Int, jMonth: Int): Int = when {
        jMonth in 1..6 -> 31
        jMonth in 7..11 -> 30
        jMonth == 12 -> if (isJalaliLeapYear(jYear)) 30 else 29
        else -> 30
    }

    fun gregorianToJalali(gYear: Int, gMonth: Int, gDay: Int): JalaliDate {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val safeMonth = gMonth.coerceIn(1, 12)
        val safeDay = gDay.coerceIn(1, 31)
        val gy2 = if (safeMonth > 2) gYear + 1 else gYear
        var days = 355666 +
            (365 * gYear) +
            ((gy2 + 3) / 4) -
            ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) +
            safeDay +
            gDaysInMonth[safeMonth - 1]

        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(year = jy, month = jm, day = jd)
    }

    fun jalaliToGregorian(jYear: Int, jMonth: Int, jDay: Int): Triple<Int, Int, Int> {
        val jy = jYear + 1595
        var days = -355668 +
            (365 * jy) +
            ((jy / 33) * 8) +
            (((jy % 33) + 3) / 4) +
            jDay +
            if (jMonth < 7) (jMonth - 1) * 31 else ((jMonth - 7) * 30) + 186

        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val salA = intArrayOf(
            0, 31,
            if ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31,
        )
        var gm = 0
        while (gm < 13 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }

    fun calculateAgeYears(
        birthDate: JalaliDate,
        today: JalaliDate = todayJalali(),
    ): Int {
        var age = today.year - birthDate.year
        if (today.month < birthDate.month || (today.month == birthDate.month && today.day < birthDate.day)) {
            age--
        }
        return age.coerceIn(0, 120)
    }

    fun calculateAgeFromJalaliString(
        rawJalali: String,
        today: JalaliDate = todayJalali(),
    ): Int? {
        val parsed = parseJalaliDate(rawJalali) ?: return null
        return calculateAgeYears(parsed, today)
    }

    fun parseJalaliDate(raw: String): JalaliDate? {
        val ascii = normalizeDigitsToLatin(raw).trim()
        if (ascii.isBlank()) return null
        val parts = ascii.split('/', '-', '.', ' ').filter { it.isNotBlank() }
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (y !in 1280..1500 || m !in 1..12) return null
        val maxDay = daysInJalaliMonth(y, m)
        if (d !in 1..maxDay) return null
        return JalaliDate(year = y, month = m, day = d)
    }

    fun parseGregorianDate(raw: String): Triple<Int, Int, Int>? {
        val ascii = normalizeDigitsToLatin(raw).trim()
        if (ascii.isBlank()) return null
        val parts = ascii.split('/', '-', '.').filter { it.isNotBlank() }
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (y !in 1900..2100 || m !in 1..12 || d !in 1..31) return null
        return Triple(y, m, d)
    }

    fun normalizeDigitsToLatin(input: String): String {
        return buildString(input.length) {
            input.forEach { ch ->
                when (ch) {
                    in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                    in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                    else -> append(ch)
                }
            }
        }
    }
}
