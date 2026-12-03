package com.example

import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.JalaliDate
import com.example.model.PersianCalendarHelper
import com.example.model.PlayerGender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersianCalendarAndDemographicsTest {

    @Test
    fun gregorianToJalaliConvertsReferenceDatesAccurately() {
        assertEquals(
            JalaliDate(1357, 11, 22),
            PersianCalendarHelper.gregorianToJalali(1979, 2, 11),
        )
        assertEquals(
            JalaliDate(1378, 10, 11),
            PersianCalendarHelper.gregorianToJalali(2000, 1, 1),
        )
        assertEquals(
            JalaliDate(1403, 12, 30),
            PersianCalendarHelper.gregorianToJalali(2025, 3, 20),
        )
        assertEquals(
            JalaliDate(1404, 1, 1),
            PersianCalendarHelper.gregorianToJalali(2025, 3, 21),
        )
        assertEquals(
            JalaliDate(1405, 9, 12),
            PersianCalendarHelper.gregorianToJalali(2026, 12, 3),
        )
    }

    @Test
    fun jalaliRoundTripMatchesAcrossYearsAndLeapDays() {
        val sampleDates = listOf(
            JalaliDate(1345, 1, 1),
            JalaliDate(1369, 6, 31),
            JalaliDate(1375, 12, 30), // leap year 1375
            JalaliDate(1388, 7, 15),
            JalaliDate(1403, 12, 30), // leap year 1403
            JalaliDate(1405, 9, 12),
        )
        sampleDates.forEach { jalali ->
            val (gy, gm, gd) = PersianCalendarHelper.jalaliToGregorian(
                jalali.year,
                jalali.month,
                jalali.day,
            )
            assertEquals(jalali, PersianCalendarHelper.gregorianToJalali(gy, gm, gd))
        }
    }

    @Test
    fun calculateAgeYearsHandlesBeforeAndAfterBirthdayInCurrentYear() {
        val today = JalaliDate(1405, 9, 12)
        // Birthday already passed this year -> 1405 - 1375 = 30
        assertEquals(30, PersianCalendarHelper.calculateAgeYears(JalaliDate(1375, 5, 20), today))
        // Exact birthday today -> 1405 - 1375 = 30
        assertEquals(30, PersianCalendarHelper.calculateAgeYears(JalaliDate(1375, 9, 12), today))
        // Birthday tomorrow -> 29
        assertEquals(29, PersianCalendarHelper.calculateAgeYears(JalaliDate(1375, 9, 13), today))
        // Birthday later month -> 29
        assertEquals(29, PersianCalendarHelper.calculateAgeYears(JalaliDate(1375, 11, 1), today))
    }

    @Test
    fun parseJalaliDateAcceptsPersianDigitsAndRejectsInvalidLeapDay() {
        assertEquals(
            JalaliDate(1374, 4, 9),
            PersianCalendarHelper.parseJalaliDate("۱۳۷۴/۰۴/۰۹"),
        )
        assertEquals(
            JalaliDate(1403, 12, 30),
            PersianCalendarHelper.parseJalaliDate("1403-12-30"),
        )
        // 1402 is not a Jalali leap year -> Esfand only has 29 days
        assertNull(PersianCalendarHelper.parseJalaliDate("1402/12/30"))
        assertNull(PersianCalendarHelper.parseJalaliDate("1399/07/31"))
    }

    @Test
    fun formatForDisplayAndGenderParsingWorkInBothLanguages() {
        val date = JalaliDate(1378, 10, 11)
        assertEquals("۱۳۷۸/۱۰/۱۱", date.formatForDisplay(AppLanguage.PERSIAN))
        assertEquals("1378/10/11", date.formatForDisplay(AppLanguage.ENGLISH))

        assertEquals(PlayerGender.MALE, PlayerGender.fromId("male"))
        assertEquals(PlayerGender.MALE, PlayerGender.fromId("آقا"))
        assertEquals(PlayerGender.FEMALE, PlayerGender.fromId("female"))
        assertEquals(PlayerGender.FEMALE, PlayerGender.fromId("خانم"))
        assertEquals(PlayerGender.UNSPECIFIED, PlayerGender.fromId("other"))
    }

    @Test
    fun appStatsEffectiveAgeFallsBackToJalaliBirthDateComputation() {
        val statsFromDateOnly = AppStats(
            birthDateJalali = "1375/01/01",
            ageYears = null,
        )
        val computed = statsFromDateOnly.effectiveAgeYears
        assertTrue(computed != null && computed >= 29)

        val explicitStats = AppStats(
            birthDateJalali = "",
            ageYears = 27,
        )
        assertEquals(27, explicitStats.effectiveAgeYears)
    }
}
