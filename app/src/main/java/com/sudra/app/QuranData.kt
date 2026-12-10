package com.sudra.app

import java.util.zip.GZIPInputStream
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class Ayah(
    val nInSurah: Int,
    val nInQuran: Int,
    val juz: Int,
    val page: Int,
    val sajda: Boolean,
    val text: String
)

data class Surah(
    val num: Int,
    val name: String,
    val ename: String,
    val meccan: Boolean,
    val ayahs: List<Ayah>
)

object QuranData {
    @Volatile
    var ready: Boolean = false
        private set

    var surahs: List<Surah> = emptyList()
        private set

    var surahByNum: Map<Int, Surah> = emptyMap()
        private set

    var muyassar: List<List<String>> = emptyList()
        private set

    var jalalayn: List<List<String>> = emptyList()
        private set

    private var hizbQ: IntArray = IntArray(0)

    suspend fun load(context: Context) {
        if (ready) return
        withContext(Dispatchers.IO) {
            if (ready) return@withContext
            val root = JSONObject(readAsset(context, "quran_hafs.json"))
            val arr = root.getJSONArray("surahs")
            val list = ArrayList<Surah>(114)
            for (i in 0 until arr.length()) {
                val s = arr.getJSONObject(i)
                val aArr = s.getJSONArray("ayahs")
                val ayahs = ArrayList<Ayah>(aArr.length())
                for (j in 0 until aArr.length()) {
                    val a = aArr.getJSONArray(j)
                    ayahs.add(
                        Ayah(
                            nInSurah = a.getInt(0),
                            nInQuran = a.getInt(1),
                            juz = a.getInt(2),
                            page = a.getInt(3),
                            sajda = a.getInt(4) == 1,
                            text = a.getString(5)
                        )
                    )
                }
                list.add(
                    Surah(
                        num = s.getInt("n"),
                        name = s.getString("name"),
                        ename = s.getString("ename"),
                        meccan = s.getString("rev") == "M",
                        ayahs = ayahs
                    )
                )
            }
            surahs = list
            surahByNum = list.associateBy { it.num }
            muyassar = parseTafsir(readAsset(context, "tafsir_muyassar.json"))
            jalalayn = parseTafsir(readAsset(context, "tafsir_jalalayn.json"))
            runCatching {
                val raw = GZIPInputStream(context.assets.open("hizb/hizb.json.gz")).readBytes().toString(Charsets.UTF_8)
                val arr = JSONArray(raw)
                val h = IntArray(arr.length())
                for (i in 0 until arr.length()) h[i] = arr.getInt(i)
                hizbQ = h
            }
            ready = true
        }
    }

    fun hq(surahNum: Int, ayahNum: Int): Int {
        val n = surahByNum[surahNum]?.ayahs?.getOrNull(ayahNum - 1)?.nInQuran ?: return 0
        return hizbQ.getOrNull(n - 1) ?: 0
    }

    fun tafsirFor(which: Int, surahNum: Int, ayahNum: Int): String {
        val table = if (which == 0) muyassar else jalalayn
        val row = table.getOrNull(surahNum - 1) ?: return ""
        return row.getOrNull(ayahNum - 1) ?: ""
    }

    private fun parseTafsir(raw: String): List<List<String>> {
        val root = JSONArray(raw)
        val out = ArrayList<List<String>>(root.length())
        for (i in 0 until root.length()) {
            val row = root.getJSONArray(i)
            val list = ArrayList<String>(row.length())
            for (j in 0 until row.length()) list.add(row.getString(j))
            out.add(list)
        }
        return out
    }

    private fun readAsset(context: Context, name: String): String {
        context.assets.open(name).use { stream ->
            return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
    }
}
