package com.sudra.app

/** مواضع القرآن: فهرس موضوعي، كل موضوع آياته المضمنة في المصحف نفسه. */
object TopicsData {
    data class TopicRef(val surah: Int, val ayah: Int, val span: Int = 1)
    data class Topic(val title: String, val sub: String, val refs: List<TopicRef>)

    val all: List<Topic> = listOf(
        Topic("التوحيد وإخلاص الله", "التوحيد وتنزيه الله عن الشريك", listOf(TopicRef(112,1,1), TopicRef(2,255,1), TopicRef(57,3,1), TopicRef(2,163,1), TopicRef(39,4,1), TopicRef(42,11,1), TopicRef(20,14,1), TopicRef(59,22,1))),
        Topic("الصلاة", "آيات الأمر بالصلاة وقيامها", listOf(TopicRef(2,43,1), TopicRef(4,103,1), TopicRef(11,114,1), TopicRef(29,45,1), TopicRef(20,132,1), TopicRef(74,42,3))),
        Topic("الزكاة والإنفاق", "في باب العطاء وحقوق المال", listOf(TopicRef(2,177,1), TopicRef(2,274,1), TopicRef(9,60,1), TopicRef(2,267,1), TopicRef(3,92,1), TopicRef(2,261,1), TopicRef(70,24,2))),
        Topic("الصبر", "بين الشدة والجزاء الحسن", listOf(TopicRef(2,153,1), TopicRef(3,200,1), TopicRef(39,10,1), TopicRef(2,155,3), TopicRef(12,86,1), TopicRef(70,5,1), TopicRef(2,157,1))),
        Topic("التوكل", "إسناد الأمور إلى الله وحده", listOf(TopicRef(65,3,1), TopicRef(33,3,1), TopicRef(3,159,1), TopicRef(11,88,1), TopicRef(26,217,1), TopicRef(5,23,1))),
        Topic("الذكر والدعاء", "المناجاة والطلب من رب العالمين", listOf(TopicRef(13,28,1), TopicRef(2,186,1), TopicRef(40,60,1), TopicRef(3,8,1), TopicRef(2,286,1), TopicRef(7,23,1), TopicRef(17,80,1))),
        Topic("قول الحق والصدق", "مقام القول السديد والكلمة الطيبة", listOf(TopicRef(33,70,1), TopicRef(14,24,1), TopicRef(9,119,1), TopicRef(17,53,1), TopicRef(50,18,1), TopicRef(103,3,1))),
        Topic("بر الوالدين", "حق الوالدين في القرآن", listOf(TopicRef(17,23,1), TopicRef(31,14,1), TopicRef(46,15,1), TopicRef(4,36,1), TopicRef(2,83,1))),
        Topic("الرحمة والعفو", "آيات التراحم والمسامحة بين المؤمنين", listOf(TopicRef(90,17,1), TopicRef(13,24,1), TopicRef(59,10,1), TopicRef(24,22,1), TopicRef(3,159,1))),
        Topic("التوبة والاستغفار", "باب الرجوع إلى الله", listOf(TopicRef(39,53,1), TopicRef(66,8,1), TopicRef(2,222,1), TopicRef(25,70,1), TopicRef(11,52,1), TopicRef(110,3,1))),
        Topic("اليوم الآخر والحساب", "الميزان والجزاء والعقاب", listOf(TopicRef(99,7,2), TopicRef(2,281,1), TopicRef(18,49,1), TopicRef(101,6,4), TopicRef(7,8,2), TopicRef(23,102,2))),
        Topic("الجنة", "وعد المؤمنين في الآخرة", listOf(TopicRef(2,25,1), TopicRef(3,15,1), TopicRef(41,30,1), TopicRef(55,46,1), TopicRef(56,10,3), TopicRef(9,72,1))),
        Topic("النار", "ما نزل في العذاب والوعيد", listOf(TopicRef(3,10,1), TopicRef(102,6,2), TopicRef(104,6,4), TopicRef(14,16,2), TopicRef(25,11,3), TopicRef(78,21,1))),
        Topic("الصيام", "كتاب الله الصيام وآدابه", listOf(TopicRef(2,183,1), TopicRef(2,184,1), TopicRef(2,185,1), TopicRef(2,187,1), TopicRef(97,3,1))),
        Topic("الرزق", "الله هو الرزاق ذو القوة المتين", listOf(TopicRef(11,6,1), TopicRef(51,58,1), TopicRef(65,2,2), TopicRef(29,60,1), TopicRef(2,3,1), TopicRef(67,21,1))),
        Topic("العلم", "آيات دعوة العلم وطلبه", listOf(TopicRef(96,1,5), TopicRef(35,28,1), TopicRef(58,11,1), TopicRef(20,114,1), TopicRef(39,9,1))),
        Topic("التقوى", "مقام التقوى وحفظ النفس", listOf(TopicRef(49,13,1), TopicRef(3,102,1), TopicRef(91,7,4), TopicRef(79,40,2), TopicRef(16,128,1))),
        Topic("زوال الدنيا", "حقيقة الدنيا وفناؤها", listOf(TopicRef(3,185,1), TopicRef(57,20,1), TopicRef(67,2,1), TopicRef(29,57,1), TopicRef(100,6,1))),
        Topic("آداب المسجد", "آداب بيت الله وحضور الصلاة", listOf(TopicRef(7,31,1), TopicRef(2,125,1), TopicRef(33,56,1), TopicRef(24,36,1), TopicRef(62,9,2))),
        Topic("الشكر", "شكر الله وفضل المؤمن الشاكر", listOf(TopicRef(2,152), TopicRef(14,7), TopicRef(4,147), TopicRef(54,35), TopicRef(27,40), TopicRef(16,114), TopicRef(34,13))),
        Topic("الجهاد في سبيل الله", "الجهاد الحقيقي بنفس ومال ولسان", listOf(TopicRef(2,218), TopicRef(4,95), TopicRef(9,41), TopicRef(25,52), TopicRef(66,9), TopicRef(29,6), TopicRef(49,15), TopicRef(9,24))),
        Topic("العهد والأمانة", "وفاء العهود وأداء الأمانات", listOf(TopicRef(5,1), TopicRef(23,8), TopicRef(70,32), TopicRef(3,76), TopicRef(17,34), TopicRef(33,72), TopicRef(4,58), TopicRef(8,27), TopicRef(13,20))),
        Topic("العدل والقسط", "ميزان العدل بين الناس", listOf(TopicRef(16,90), TopicRef(4,58), TopicRef(5,8), TopicRef(57,25), TopicRef(4,135), TopicRef(6,152), TopicRef(55,9))),
        Topic("الإحسان", "بذل الجمال في العبادة والمعاملة", listOf(TopicRef(2,195), TopicRef(9,91), TopicRef(16,128), TopicRef(2,112), TopicRef(55,60), TopicRef(16,96), TopicRef(41,33), TopicRef(12,56), TopicRef(39,10))),
        Topic("النفاق", "بين الظاهر والباطن", listOf(TopicRef(63,1), TopicRef(9,67), TopicRef(4,145), TopicRef(66,9), TopicRef(9,101), TopicRef(63,8), TopicRef(3,167))),
        Topic("اليتامى والمساكين", "رعاية الضعفاء في المجتمع", listOf(TopicRef(4,2), TopicRef(4,10), TopicRef(93,9), TopicRef(89,17), TopicRef(2,83), TopicRef(4,36), TopicRef(2,271), TopicRef(107,3))),
        Topic("صلة الرحم", "بر الأرحام ووصلهم", listOf(TopicRef(47,22), TopicRef(13,21), TopicRef(2,27), TopicRef(2,177), TopicRef(17,26), TopicRef(4,36))),
        Topic("الاستقامة", "الثبات على الصراط المستقيم", listOf(TopicRef(41,30), TopicRef(11,112), TopicRef(72,16), TopicRef(6,161), TopicRef(1,6), TopicRef(16,121))),
        Topic("العفو عند الغضب", "كظم الغيظ والعفو عن الناس", listOf(TopicRef(3,134), TopicRef(42,40), TopicRef(42,43), TopicRef(24,22), TopicRef(3,159), TopicRef(5,13))),
        Topic("الأخوة والإصلاح", "التكافل والإصلاح بين المؤمنين", listOf(TopicRef(49,10), TopicRef(49,11), TopicRef(49,12), TopicRef(3,103), TopicRef(8,63))),
    )
    val refCount: Int = all.sumOf { it.refs.size }
}
