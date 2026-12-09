package com.sudra.app

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan

data class City(val name: String, val lat: Double, val lon: Double, val zone: String)

object PrayerEngine {
    val cities = listOf(
        City("القاهرة", 30.0444, 31.2357, "Africa/Cairo"),
        City("الجيزة", 30.0131, 31.2089, "Africa/Cairo"),
        City("الإسكندرية", 31.2001, 29.9187, "Africa/Cairo"),
        City("المنصورة", 31.0409, 31.3785, "Africa/Cairo"),
        City("طنطا", 30.7865, 30.9982, "Africa/Cairo"),
        City("أسيوط", 27.1810, 31.1837, "Africa/Cairo"),
        City("الأقصر", 25.6872, 32.6396, "Africa/Cairo"),
        City("أسوان", 24.0889, 32.8998, "Africa/Cairo"),
        City("العريش", 31.1301, 33.7984, "Africa/Cairo"),
        City("مكة المكرمة", 21.4225, 39.8262, "Asia/Riyadh"),
        City("المدينة المنورة", 24.4686, 39.6142, "Asia/Riyadh"),
        City("الرياض", 24.7136, 46.6753, "Asia/Riyadh"),
        City("جدة", 21.4858, 39.1925, "Asia/Riyadh"),
        City("القدس", 31.7683, 35.2137, "Asia/Jerusalem"),
        City("غزة", 31.5017, 34.4668, "Asia/Gaza"),
        City("عمّان", 31.9539, 35.9106, "Asia/Amman"),
        City("دمشق", 33.5138, 36.2765, "Asia/Damascus"),
        City("بيروت", 33.8938, 35.5018, "Asia/Beirut"),
        City("الخرطوم", 15.5007, 32.5599, "Africa/Khartoum"),
        City("طرابلس", 32.8872, 13.1913, "Africa/Tripoli"),
        City("تونس", 36.8065, 10.1815, "Africa/Tunis"),
        City("الجزائر", 36.7538, 3.0588, "Africa/Algiers"),
        City("الدار البيضاء", 33.5731, -7.5898, "Africa/Casablanca"),
        City("إسطنبول", 41.0082, 28.9784, "Europe/Istanbul"),
        City("بغداد", 33.3152, 44.3661, "Asia/Baghdad"),
        City("الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
        City("الدوحة", 25.2854, 51.5310, "Asia/Qatar"),
        City("دبي", 25.2048, 55.2708, "Asia/Dubai"),
        City("المنامة", 26.2285, 50.5860, "Asia/Bahrain"),
        City("مسقط", 23.5880, 58.3829, "Asia/Muscat"),
        City("صنعاء", 15.3694, 44.1910, "Asia/Aden")
    )

    private fun d2r(x: Double): Double = x * Math.PI / 180.0
    private fun r2d(x: Double): Double = x * 180.0 / Math.PI

    fun julianDay(y: Int, m: Int, d: Int): Double {
        var yy = y
        var mm = m
        if (mm <= 2) {
            yy -= 1
            mm += 12
        }
        val a = yy / 100
        val b = 2 - a + a / 4
        return Math.floor(365.25 * (yy + 4716)) + Math.floor(30.6001 * (mm + 1)) + d + b - 1524.5
    }

    fun sunPosition(jd: Double): Pair<Double, Double> {
        val dd = jd - 2451545.0
        val g = (357.529 + 0.98560028 * dd) % 360.0
        val q = (280.459 + 0.98564736 * dd) % 360.0
        val l = q + 1.915 * sin(d2r(g)) + 0.020 * sin(d2r(2 * g))
        val e = 23.439 - 0.00000036 * dd
        val ra = r2d(atan2(cos(d2r(e)) * sin(d2r(l)), cos(d2r(l))))
        val decl = r2d(asin(sin(d2r(e)) * sin(d2r(l))))
        var eqt = q / 15.0 - (ra % 360.0) / 15.0
        if (eqt > 12) eqt -= 24
        if (eqt < -12) eqt += 24
        return Pair(decl, eqt)
    }

    private fun tAngle(angle: Double, decl: Double, lat: Double): Double? {
        val v = (-sin(d2r(angle)) - sin(d2r(decl)) * sin(d2r(lat))) / (cos(d2r(decl)) * cos(d2r(lat)))
        if (v > 1.0 || v < -1.0) return null
        return r2d(acos(v)) / 15.0
    }

    /** Returns 6 prayer times in hours (fractional) local: fajr, sunrise, dhuhr, asr, maghrib, isha. */
    fun times(year: Int, month: Int, day: Int, lat: Double, lon: Double, tzHours: Double, fajrAngle: Double, ishaAngle: Double): DoubleArray {
        val jd = julianDay(year, month, day) - lon / (15.0 * 24.0)
        val pos = sunPosition(jd)
        val decl = pos.first
        val eqt = pos.second
        val midDay = 12.0 - eqt - lon / 15.0
        val fajrT = tAngle(fajrAngle, decl, lat)
        val riseT = tAngle(0.833, decl, lat)
        val setT = tAngle(0.833, decl, lat)
        val asrAngle = -r2d(atan(1.0 / (1.0 + tan(d2r(abs(lat - decl))))))
        val asrT = tAngle(asrAngle, decl, lat)
        val ishaT = tAngle(ishaAngle, decl, lat)
        fun t(base: Double?, minus: Boolean, def: Double): Double {
            val off = (base ?: def)
            return midDay + tzHours + (if (minus) -off else off)
        }
        return doubleArrayOf(
            t(fajrT, true, 5.0 / 24.0),
            t(riseT, true, 6.0 / 24.0),
            midDay + tzHours,
            t(asrT, false, 15.0 / 24.0),
            t(setT, false, 18.0 / 24.0),
            t(ishaT, false, 18.0 / 24.0)
        )
    }

    fun zoneOffsetHours(zone: String, year: Int, month: Int, day: Int): Double {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(zone))
        cal.clear()
        cal.set(year, month - 1, day, 12, 0, 0)
        return (cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET)).toDouble() / 3600000.0
    }

    fun qiblaBearing(lat: Double, lon: Double): Double {
        val kLat = d2r(21.4225)
        val kLon = d2r(39.8262)
        val la = d2r(lat)
        val lo = d2r(lon)
        val dLon = kLon - lo
        val y = sin(dLon)
        val x = cos(la) * tan(kLat) - sin(la) * cos(dLon)
        return (r2d(atan2(y, x)) + 360.0) % 360.0
    }

    fun fmt(hours: Double): String {
        var h = Math.floor(hours).toInt()
        var m = Math.round((hours - h) * 60.0).toInt()
        if (m >= 60) {
            m -= 60
            h += 1
        }
        h %= 24
        val suffix = if (h < 12) "ص" else "م"
        var h12 = h % 12
        if (h12 == 0) h12 = 12
        return String.format("%d:%02d %s", h12, m, suffix)
    }
}
