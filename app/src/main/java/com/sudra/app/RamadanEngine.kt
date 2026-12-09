package com.sudra.app

import java.util.Calendar

/**
 * Offline Ramadan utilities: tabular Hijri conversion (Kuwaiti rule, arithmetic only,
 * no network), next-Ramadan countdown, and a 30-day imsak/iftar table computed from
 * PrayerEngine for the user's selected city and calculation method.
 */
object RamadanEngine {
    val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private fun jdn(y: Int, m: Int, d: Int): Int {
        val a = (14 - m) / 12
        val yy = y + 4800 - a
        val mm = m + 12 * a - 3
        return d + (153 * mm + 2) / 5 + 365 * yy + yy / 4 - yy / 100 + yy / 400 - 32045
    }

    fun toHijri(y: Int, m: Int, d: Int): IntArray {
        var l = jdn(y, m, d) - 1948440 + 10632
        val n = Math.floorDiv(l - 1, 10631)
        l = l - 10631 * n + 354
        val j = Math.floorDiv(10985 - l, 5316) * Math.floorDiv(50 * l, 17719) +
                Math.floorDiv(l, 5670) * Math.floorDiv(43 * l, 15238)
        l = l - Math.floorDiv(30 - j, 15) * Math.floorDiv(17719 * j, 50) -
                Math.floorDiv(j, 16) * Math.floorDiv(15238 * j, 43) + 29
        val month = Math.floorDiv(24 * l, 709)
        val day = l - Math.floorDiv(709 * month, 24)
        val year = 30 * n + j - 30
        return intArrayOf(year, month, day)
    }

    fun hijriToday(): IntArray {
        val c = Calendar.getInstance()
        return toHijri(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
    }

    fun gregorianToday(): IntArray {
        val c = Calendar.getInstance()
        return intArrayOf(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
    }

    fun addDays(y: Int, m: Int, d: Int, days: Int): IntArray {
        val c = Calendar.getInstance()
        c.set(y, m - 1, d, 12, 0, 0)
        c.add(Calendar.DAY_OF_MONTH, days)
        return intArrayOf(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
    }

    data class Plan(
        val hijriYear: Int,
        val start: IntArray,
        val inRamadan: Boolean,
        val currentDay: Int,
        val daysLeft: Int
    )

    fun plan(): Plan {
        val g = gregorianToday()
        val h = toHijri(g[0], g[1], g[2])
        if (h[1] == 9) {
            var start = g
            var k = 0
            while (k <= 30) {
                val hh = toHijri(start[0], start[1], start[2])
                if (hh[1] == 9 && hh[2] == 1) break
                start = addDays(start[0], start[1], start[2], -1)
                k++
            }
            return Plan(h[0], start, true, h[2], 0)
        }
        var start = g
        var k = 0
        while (k <= 400) {
            val hh = toHijri(start[0], start[1], start[2])
            if (hh[1] == 9 && hh[2] == 1) return Plan(hh[0], start, false, 0, k)
            start = addDays(start[0], start[1], start[2], 1)
            k++
        }
        return Plan(h[0] + 1, g, false, 0, -1)
    }

    data class FastRow(val gregorian: IntArray, val imsak: String, val iftar: String)

    fun fastingRows(start: IntArray, cityIdx: Int, method: Int): List<FastRow> {
        val city = PrayerEngine.cities[cityIdx.coerceIn(0, PrayerEngine.cities.size - 1)]
        val fajrA = if (method == 0) 19.5 else 18.0
        val ishaA = if (method == 0) 17.5 else 17.0
        val rows = mutableListOf<FastRow>()
        for (i in 0 until 30) {
            val g = addDays(start[0], start[1], start[2], i)
            val tz = PrayerEngine.zoneOffsetHours(city.zone, g[0], g[1], g[2])
            val t = PrayerEngine.times(g[0], g[1], g[2], city.lat, city.lon, tz, fajrA, ishaA)
            rows.add(FastRow(g, PrayerEngine.fmt(t[0]), PrayerEngine.fmt(t[4])))
        }
        return rows
    }
}
