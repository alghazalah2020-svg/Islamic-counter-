package com.example.util

import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.*

class PrayerTimeCalculator {

    enum class CalculationMethod(val fajrAngle: Double, val ishaAngle: Double, val ishaInterval: Int) {
        MWL(18.0, 17.0, 0),             // Muslim World League
        ISNA(15.0, 15.0, 0),            // Islamic Society of North America
        EGYPT(19.5, 17.5, 0),           // Egyptian General Authority of Survey
        KARACHI(18.0, 18.0, 0),         // University of Islamic Sciences, Karachi
        UMM_AL_QURA(18.5, 0.0, 90)     // Umm al-Qura University, Makkah (90 min after Maghrib)
    }

    enum class AsrJuristic(val shadowFactor: Int) {
        SHAFI_MALIKI_HANBALI(1),  // Shafi'i, Maliki, Hanbali (Shadow = 1x)
        HANAFI(2)                 // Hanafi (Shadow = 2x)
    }

    data class PrayerTimes(
        val fajr: String,
        val sunrise: String,
        val dhuhr: String,
        val asr: String,
        val maghrib: String,
        val isha: String
    )

    // Calculate prayer times for a given day, coordinates, method and juristic school
    fun calculateTimes(
        latitude: Double,
        longitude: Double,
        timezone: Double,
        method: CalculationMethod,
        asrJuristic: AsrJuristic,
        year: Int,
        month: Int,
        day: Int
    ): PrayerTimes {
        // Julian Day
        val jd = getJulianDay(year, month, day) - longitude / 360.0

        // 1) Dhuhr Time (Solar Noon)
        val equationOfTime = getEquationOfTime(jd)
        val noon = 12.0 + timezone - longitude / 15.0 - equationOfTime / 60.0

        // 2) Asr Time
        val declination = getSunDeclination(jd)
        val absLatitudeDiff = abs(latitude - declination)
        val asrAlt = atan(1.0 / (asrJuristic.shadowFactor + tan(absLatitudeDiff * PI / 180.0))) * 180.0 / PI
        val asrHourAngle = getHourAngle(latitude, declination, asrAlt)
        val asr = noon + asrHourAngle / 15.0

        // 3) Sunrise and Maghrib times (Angle = -0.833 due to atmospheric refraction)
        val sunAlt = -0.833
        val sunriseHourAngle = getHourAngle(latitude, declination, sunAlt)
        val sunrise = noon - sunriseHourAngle / 15.0
        val maghrib = noon + sunriseHourAngle / 15.0

        // 4) Fajr Time
        val fajrHourAngle = getHourAngle(latitude, declination, -method.fajrAngle)
        val fajr = noon - fajrHourAngle / 15.0

        // 5) Isha Time
        val isha: Double
        if (method == CalculationMethod.UMM_AL_QURA) {
            // Isha is exactly 90 mins (1.5 hours) after Maghrib
            isha = maghrib + 1.5
        } else {
            val ishaHourAngle = getHourAngle(latitude, declination, -method.ishaAngle)
            isha = noon + ishaHourAngle / 15.0
        }

        return PrayerTimes(
            fajr = formatTime(fajr),
            sunrise = formatTime(sunrise),
            dhuhr = formatTime(noon),
            asr = formatTime(asr),
            maghrib = formatTime(maghrib),
            isha = formatTime(isha)
        )
    }

    private fun getJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun getSunDeclination(jd: Double): Double {
        val d = jd - 2451545.0
        val g = (357.529 + 0.98560028 * d) % 360.0
        val q = (280.459 + 0.98564736 * d) % 360.0
        val l = (q + 1.915 * sin(g * PI / 180.0) + 0.020 * sin(2.0 * g * PI / 180.0)) % 360.0
        val e = 23.439 - 0.00000036 * d
        return asin(sin(e * PI / 180.0) * sin(l * PI / 180.0)) * 180.0 / PI
    }

    private fun getEquationOfTime(jd: Double): Double {
        val d = jd - 2451545.0
        val g = (357.529 + 0.98560028 * d) % 360.0
        val q = (280.459 + 0.98564736 * d) % 360.0
        val l = (q + 1.915 * sin(g * PI / 180.0) + 0.020 * sin(2.0 * g * PI / 180.0)) % 360.0
        val e = 23.439 - 0.00000036 * d
        val ra = atan2(cos(e * PI / 180.0) * sin(l * PI / 180.0), cos(l * PI / 180.0)) * 180.0 / PI
        val raAdjusted = (ra + 360.0) % 360.0
        val raDiff = q - raAdjusted
        return raDiff * 4.0 // 4 minutes per degree
    }

    private fun getHourAngle(latitude: Double, declination: Double, angle: Double): Double {
        val latRad = latitude * PI / 180.0
        val decRad = declination * PI / 180.0
        val angleRad = angle * PI / 180.0
        val num = sin(angleRad) - sin(latRad) * sin(decRad)
        val den = cos(latRad) * cos(decRad)
        val cosH = num / den
        if (cosH > 1.0) return 0.0 // Sun never rises
        if (cosH < -1.0) return 180.0 // Sun never sets
        return acos(cosH) * 180.0 / PI
    }

    private fun formatTime(hour: Double): String {
        var h = hour
        if (h.isNaN()) return "--:--"
        h = (h + 24.0) % 24.0
        val hrs = floor(h).toInt()
        val mins = round((h - hrs) * 60).toInt()
        val finalHrs = if (mins == 60) hrs + 1 else hrs
        val finalMins = if (mins == 60) 0 else mins
        return String.format("%02d:%02d", finalHrs % 24, finalMins)
    }

    // Mathematical formula to calculate Qibla heading from current coordinate
    fun calculateQiblaDirection(latitude: Double, longitude: Double): Double {
        // Kaaba coordinates
        val latK = 21.4225 * PI / 180.0
        val lonK = 39.8262 * PI / 180.0
        val latU = latitude * PI / 180.0
        val lonU = longitude * PI / 180.0

        val dLon = lonK - lonU
        val num = sin(dLon)
        val den = cos(latU) * tan(latK) - sin(latU) * cos(dLon)
        var qibla = atan2(num, den) * 180.0 / PI
        qibla = (qibla + 360.0) % 360.0
        return qibla
    }
}
