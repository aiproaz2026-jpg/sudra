package com.sudra.app

/**
 * البحث الدلالي في القرآن: توسيع الكلمة بأسر علاقتها الدلالية (الرزق وطعامه،
 * العلم والصبر والشكر…) ثم ترتيب الآيات بالنقاط، كل ذلك أوفلاين داخل التطبيق.
 */
object SemanticSearch {

    private val groups: List<List<String>> = listOf(
        listOf("رزق", "يرزق", "ارزق", "رازق", "اطعم", "طعام", "جزاك", "زكاه"),
        listOf("ماء", "ماءه", "مياه", "ماءات", "سقاك", "يسقي", "شراب"),
        listOf("مال", "اموال", "ماليه", "ثروه", "زكاه", "تجاره"),
        listOf("علم", "يعلم", "علماء", "عالم", "تعليم", "علوم", "يعلمون", "علموا", "يذكرون"),
        listOf("حكمه", "حكيم", "احكم", "حكماء", "علم"),
        listOf("صبر", "صبروا", "اصبر", "صابرين", "صبرا", "اصبروا"),
        listOf("شكر", "شكروا", "شاكر", "شاكرين", "اشكروا", "شكرا"),
        listOf("خوف", "خاف", "يخافون", "خشيه", "خشوا", "مخوف"),
        listOf("رحمه", "رحمن", "رحيم", "يرحم", "ارحم", "رؤف", "رحم"),
        listOf("عذاب", "يعذب", "عذابا", "عذابهم", "عقاب"),
        listOf("جنه", "جنات", "جنت", "جنتي", "جنه عدن"),
        listOf("نار", "ناري", "نارها", "جحيم", "سعير", "نارا"),
        listOf("موت", "مات", "يموت", "ميت", "توفي", "توفاه", "موتى"),
        listOf("قيامه", "بعث", "بعثت", "حسد"),
        listOf("صلاه", "صلوا", "صلي", "صلاتهم", "مصلون", "صلواه"),
        listOf("زكاه", "زكاتهم", "يتزكون", "تزكيه"),
        listOf("صوم", "صيام", "صائم", "صياما"),
        listOf("حج", "حجوا", "حاج", "عمه", "عمرة"),
        listOf("جهد", "جاهد", "مجاهد", "جهاد", "جاهدين", "اجتهدوا"),
        listOf("كفر", "كفروا", "كافر", "كافرون", "كفار", "كفران"),
        listOf("ذنب", "ذنوب", "ذنبهم", "مغفور", "سيئات"),
        listOf("توبه", "توبوا", "تواب", "يبوا", "ابوا"),
        listOf("نعمه", "نعم", "انعم", "نعماء", "امنعوا"),
        listOf("نور", "نورا", "نورهم", "نيران"),
        listOf("ظلم", "ظلموا", "ظالم", "مظلومين", "ظلما", "مظلوم"),
        listOf("عدل", "عدلوا", "عدلين", "قسط", "مقسطين", "الوفاء"),
        listOf("شر", "شرور", "سء", "سيئا", "شرا"),
        listOf("قلب", "قلوب", "قلوبهم", "قلبي", "قلبك"),
        listOf("نفس", "انفس", "نفسها", "انفسهم", "نفسي"),
        listOf("امر", "امروا", "امرهم", "امرنا", "تأمرون"),
        listOf("ملك", "ملكوت", "مالكون", "ملكه", "ملائكه"),
        listOf("كتب", "كتاب", "كتبنا", "كتبوا", "كتابا", "سطور"),
        listOf("وحي", "وحينا", "اوحي", "وحيا", "وحياها"),
        listOf("نبي", "رسول", "انبيا", "رسل", "مبعوث", "مرسل"),
        listOf("صلح", "صالح", "صالحين", "صلحه", "مصلحين"),
        listOf("فساد", "افساد", "مفسدون", "فسدوا"),
        listOf("جهنم", "جهنما", "سقر", "هويه"),
        listOf("ايمان", "امنوا", "مؤمن", "يامنوا", "ايمانهم", "مومنون"),
        listOf("دعاء", "ادعوا", "دعوه", "دعاءكم", "نداء", "يعزرون"),
        listOf("حساب", "حسابا", "حسبنا", "يوسبون", "محاسبه"),
        listOf("شفاء", "يشفي", "شفي", "شفاءا", "داوا"),
        listOf("قتل", "قتال", "قاتلوا", "مقتول", "قاتل"),
        listOf("مكر", "مكروا", "ماكروا", "مكرا"),
        listOf("عز", "عزت", "عزيز", "عزها", "مزت"),
        listOf("سبح", "سبحوا", "تسبيح", "سبحان", "يسبحون"),
        listOf("وعد", "وعدكم", "موعود", "وعدا", "يعدهم"),
        listOf("صدق", "صدقوا", "صادق", "صدقين", "صديق"),
        listOf("فرعون", "فرعون", "هامان", "قارون"),
        listOf("اسرائيل", "بن اسرائيل", "اسرائيلين"),
        listOf("يقين", "يقينا", "موقنون", "تيقن"),
        listOf("شفا", "شفاء", "يشفي", "داوا"),
        listOf("حياء", "حياء", "يحيي", "يحيي الموتي", "حياتنا", "حياه"),
        listOf("علم الغيب", "غيب", "الغيب", "خائنات"),
        listOf("امن", "امن", "امنه", "امنوا", "امنٌ"),
        listOf("ركوع", "ركوع", "سجود", "سجده", "يسجدون"),
        listOf("هجره", "هجر", "هاجروا", "مهاجر", "هجرهم"),
        listOf("صدقه", "صدقه", "ينفقون", "نفقه", "انفقوا", "انفاق")
    )

    fun stem(w: String): String {
        var s = w
        for (p in listOf("وال", "بال", "كال", "فال", "ال")) {
            if (s.length > p.length + 2 && s.startsWith(p)) { s = s.substring(p.length); break }
        }
        for (p in listOf("و", "ف", "ب", "ل", "ك", "ي")) {
            if (s.length > 3 && s.startsWith(p)) { s = s.substring(1); break }
        }
        return s
    }

    private fun related(a: String, b: String): Boolean {
        val sa = stem(a); val sb = stem(b)
        if (sa == sb) return true
        if (sa.length >= 3 && sb.contains(sa)) return true
        if (sb.length >= 3 && sa.contains(sb)) return true
        return false
    }

    fun tokens(s: String): List<String> =
        s.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 2 }

    /** كلمات الاستعلام ممددة بأسرها الدلالية، بدون تكرار. */
    fun expandAll(query: String): List<String> {
        val out = LinkedHashSet<String>()
        tokens(normalizeAr(query)).forEach { t ->
            out.add(t)
            groups.forEach { g -> g.forEach { w -> if (related(t, w)) out.add(w) } }
        }
        return out.toList()
    }

    fun rank(query: String, normTexts: List<String>): List<Pair<Int, Int>> {
        val qTokens = tokens(normalizeAr(query))
        if (qTokens.isEmpty()) return emptyList()
        val expansions = qTokens.map { q ->
            val e = LinkedHashSet<String>()
            groups.forEach { g -> g.forEach { w -> if (related(q, w)) e.add(w) } }
            q to e
        }
        val scores = HashMap<Int, Int>()
        for (i in normTexts.indices) {
            val text = normTexts[i]
            var score = 0
            var allExact = true
            for ((q, syn) in expansions) {
                val exact = text.contains(q)
                if (exact) score += 6 else allExact = false
                for (w in syn) if (w != q && text.contains(w)) score += 1
            }
            if (allExact && qTokens.size > 1) score += 8
            if (text.contains(normalizeAr(query))) score += 15
            if (score > 0) scores[i] = score
        }
        return scores.entries.sortedByDescending { it.value }.take(200).map { it.key to it.value }
    }

    /** يحوّل فهرس آية مسطّح إلى (رقم سورة، رقم آية). */
    fun indexToPos(i: Int): Pair<Int, Int> {
        var offset = 0
        for (s in QuranData.surahs) {
            if (i < offset + s.ayahs.size) return s.num to (i - offset + 1)
            offset += s.ayahs.size
        }
        return 1 to 1
    }
}
