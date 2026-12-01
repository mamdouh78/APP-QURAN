package com.rafiq.quran.data.model

data class AdhkarCategory(
    val id: String,
    val titleAr: String
)

data class DhikrItem(
    val id: String,
    val categoryId: String,
    val textAr: String,
    val referenceAr: String,
    val targetCount: Int
)

data class TasbihState(
    val selectedPhrase: String = "سبحان الله",
    val currentCount: Int = 0,
    val targetCount: Int = 33,
    val totalLifetimeCount: Long = 0L
)

object AdhkarCatalog {
    val categories = listOf(
        AdhkarCategory("morning", "أذكار الصباح"),
        AdhkarCategory("evening", "أذكار المساء"),
        AdhkarCategory("after_prayer", "أذكار بعد الصلاة"),
        AdhkarCategory("sleep", "أذكار النوم"),
        AdhkarCategory("waking", "أذكار الاستيقاظ"),
        AdhkarCategory("mosque", "أذكار المسجد"),
        AdhkarCategory("home", "أذكار المنزل والسفر"),
        AdhkarCategory("praise", "التسبيح والتحميد والاستغفار"),
        AdhkarCategory("duas", "الأدعية النبوية الجامعة"),
        AdhkarCategory("quran_duas", "أدعية قرآنية مباركة"),
        AdhkarCategory("distress", "دعاء الكرب والهم"),
        AdhkarCategory("rizq", "دعاء الرزق وقضاء الدين"),
        AdhkarCategory("ruqyah", "الرقية والشفاء والحفظ")
    )

    val items = listOf(
        // أذكار الصباح
        DhikrItem(
            id = "m1",
            categoryId = "morning",
            textAr = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            referenceAr = "حصن المسلم — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "m2",
            categoryId = "morning",
            textAr = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.",
            referenceAr = "رواه الترمذي — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "m3",
            categoryId = "morning",
            textAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.",
            referenceAr = "رواه مسلم — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "m4",
            categoryId = "morning",
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            referenceAr = "رواه أبو داود والترمذي — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "m5",
            categoryId = "morning",
            textAr = "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ.",
            referenceAr = "رواه أبو داود — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "m6",
            categoryId = "morning",
            textAr = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            referenceAr = "رواه مسلم — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "m7",
            categoryId = "morning",
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ.",
            referenceAr = "رواه ابن ماجه — مرة واحدة",
            targetCount = 1
        ),

        // أذكار المساء
        DhikrItem(
            id = "e1",
            categoryId = "evening",
            textAr = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            referenceAr = "حصن المسلم — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "e2",
            categoryId = "evening",
            textAr = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            referenceAr = "رواه الترمذي — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "e3",
            categoryId = "evening",
            textAr = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            referenceAr = "رواه مسلم — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "e4",
            categoryId = "evening",
            textAr = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            referenceAr = "رواه أبو داود — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "e5",
            categoryId = "evening",
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            referenceAr = "رواه أبو داود — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "e6",
            categoryId = "evening",
            textAr = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ.",
            referenceAr = "سيد الاستغفار (رواه البخاري) — مرة واحدة",
            targetCount = 1
        ),

        // أذكار بعد الصلاة
        DhikrItem(
            id = "p1",
            categoryId = "after_prayer",
            textAr = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            referenceAr = "رواه مسلم — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "p2",
            categoryId = "after_prayer",
            textAr = "سُبْحَانَ اللَّهِ (٣٣) · الْحَمْدُ لِلَّهِ (٣٣) · اللَّهُ أَكْبَرُ (٣٣) · لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ...",
            referenceAr = "رواه مسلم — تمام المائة",
            targetCount = 33
        ),
        DhikrItem(
            id = "p3",
            categoryId = "after_prayer",
            textAr = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.",
            referenceAr = "رواه أبو داود وصححه الألباني — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "p4",
            categoryId = "after_prayer",
            textAr = "قُلْ هُوَ اللَّهُ أَحَدٌ، وَالْمُعَوِّذَتَيْنِ دبر كل صلاة.",
            referenceAr = "رواه أبو داود والترمذي — مرة واحدة",
            targetCount = 1
        ),

        // أذكار النوم
        DhikrItem(
            id = "s1",
            categoryId = "sleep",
            textAr = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            referenceAr = "رواه البخاري — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "s2",
            categoryId = "sleep",
            textAr = "جمع كفيه ثم نفث فيهما وقرأ: قل هو الله أحد، والمعوذتين، ومسح بهما ما استطاع من جسده.",
            referenceAr = "رواه البخاري — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "s3",
            categoryId = "sleep",
            textAr = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            referenceAr = "رواه أبو داود — مرة واحدة",
            targetCount = 1
        ),

        // أذكار الاستيقاظ
        DhikrItem(
            id = "w1",
            categoryId = "waking",
            textAr = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.",
            referenceAr = "رواه البخاري — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "w2",
            categoryId = "waking",
            textAr = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ...",
            referenceAr = "رواه البخاري — مرة واحدة",
            targetCount = 1
        ),

        // أذكار المسجد
        DhikrItem(
            id = "ms1",
            categoryId = "mosque",
            textAr = "بِسْمِ اللَّهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ (عند الدخول).",
            referenceAr = "رواه مسلم — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "ms2",
            categoryId = "mosque",
            textAr = "بِسْمِ اللَّهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ (عند الخروج).",
            referenceAr = "رواه مسلم — مرة واحدة",
            targetCount = 1
        ),

        // أذكار المنزل والسفر
        DhikrItem(
            id = "h1",
            categoryId = "home",
            textAr = "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى رَبِّنَا تَوَكَّلْنَا (عند دخول المنزل).",
            referenceAr = "رواه أبو داود — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "h2",
            categoryId = "home",
            textAr = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ (دعاء السفر).",
            referenceAr = "رواه مسلم — مرة واحدة",
            targetCount = 1
        ),

        // التسبيح والتحميد والاستغفار
        DhikrItem(
            id = "pr1",
            categoryId = "praise",
            textAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            referenceAr = "متفق عليه (خفيفتان على اللسان ثقيلتان في الميزان) — 100 مرة",
            targetCount = 100
        ),
        DhikrItem(
            id = "pr2",
            categoryId = "praise",
            textAr = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.",
            referenceAr = "كنز من كنوز الجنة — 100 مرة",
            targetCount = 100
        ),
        DhikrItem(
            id = "pr3",
            categoryId = "praise",
            textAr = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ.",
            referenceAr = "تغفر الذنوب ولو كانت مثل زبد البحر — 100 مرة",
            targetCount = 100
        ),

        // الأدعية النبوية الجامعة
        DhikrItem(
            id = "d1",
            categoryId = "duas",
            textAr = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.",
            referenceAr = "متفق عليه — أدعية القرآن الكريم",
            targetCount = 3
        ),
        DhikrItem(
            id = "d2",
            categoryId = "duas",
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى.",
            referenceAr = "رواه مسلم — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "d3",
            categoryId = "duas",
            textAr = "اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي.",
            referenceAr = "رواه مسلم — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "d4",
            categoryId = "duas",
            textAr = "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِنْ ذُرِّيَّتِي رَبَّنَا وَتَقَبَّلْ دُعَاءِ.",
            referenceAr = "سورة إبراهيم — مرة واحدة",
            targetCount = 1
        ),

        // دعاء الكرب والهم
        DhikrItem(
            id = "dis1",
            categoryId = "distress",
            textAr = "لَا إِلَهَ إِلَّا اللَّه العَظِيمُ الحَلِيمُ، لَا إِلَهَ إِلَّا اللَّه رَبُّ العَرْشِ العَظِيمِ، لَا إِلَهَ إِلَّا اللَّه رَبُّ السَّمَاوَاتِ وَرَبُّ الأَرْضِ وَرَبُّ العَرْشِ الكَرِيمِ.",
            referenceAr = "دعاء الكرب (رواه البخاري ومسلم)",
            targetCount = 3
        ),
        DhikrItem(
            id = "dis2",
            categoryId = "distress",
            textAr = "اللَّهُمَّ رَحْمَتَكَ أَرْجُو فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْني كُلَّهُ.",
            referenceAr = "رواه أبو داود — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "dis3",
            categoryId = "distress",
            textAr = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ.",
            referenceAr = "دعاء ذي النون — يونس عليه السلام",
            targetCount = 10
        ),

        // دعاء الرزق وقضاء الدين
        DhikrItem(
            id = "rz1",
            categoryId = "rizq",
            textAr = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ.",
            referenceAr = "رواه الترمذي — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "rz2",
            categoryId = "rizq",
            textAr = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَأَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ، وَأَعُوذُ بِكَ مِنَ الْبُخْلِ وَالْجُبْنِ، وَأَعُوذُ بِكَ مِنْ غَلَبَةِ الدَّيْنِ وَقَهْرِ الرِّجَالِ.",
            referenceAr = "رواه البخاري — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "rz3",
            categoryId = "rizq",
            textAr = "اللَّهُمَّ اغْفِرْ لِي، وَارْحَمْنِي، وَاهْدِنِي، وَعَافِنِي، وَارْزُقْنِي.",
            referenceAr = "رواه مسلم — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "d5",
            categoryId = "duas",
            textAr = "اللَّهُمَّ يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ.",
            referenceAr = "رواه الترمذي — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "d6",
            categoryId = "duas",
            textAr = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي.",
            referenceAr = "رواه الترمذي وابن ماجه — 10 مرات",
            targetCount = 10
        ),
        DhikrItem(
            id = "d7",
            categoryId = "duas",
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْماً نَافِعاً، وَرِزْقاً طَيِّباً، وَعَمَلاً مُتَقَبَّلاً.",
            referenceAr = "رواه ابن ماجه — بعد الفجر",
            targetCount = 1
        ),

        // أدعية قرآنية مباركة
        DhikrItem(
            id = "qd1",
            categoryId = "quran_duas",
            textAr = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً إِنَّكَ أَنتَ الْوَهَّابُ.",
            referenceAr = "سورة آل عمران (٨) — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "qd2",
            categoryId = "quran_duas",
            textAr = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَاماً.",
            referenceAr = "سورة الفرقان (٧٤) — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "qd3",
            categoryId = "quran_duas",
            textAr = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي يَفْقَهُوا قَوْلِي.",
            referenceAr = "سورة طه (٢٥-٢٨) — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "qd4",
            categoryId = "quran_duas",
            textAr = "رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ.",
            referenceAr = "سورة الأعراف (٢٣) — مرة واحدة",
            targetCount = 1
        ),
        DhikrItem(
            id = "qd5",
            categoryId = "quran_duas",
            textAr = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيراً.",
            referenceAr = "الدعاء للوالدين — سورة الإسراء (٢٤)",
            targetCount = 3
        ),

        // الرقية والشفاء والحفظ
        DhikrItem(
            id = "rq1",
            categoryId = "ruqyah",
            textAr = "أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، وَاشْفِ أَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَماً.",
            referenceAr = "متفق عليه — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "rq2",
            categoryId = "ruqyah",
            textAr = "بِسْمِ اللَّهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ اللَّهُ يَشْفِيكَ.",
            referenceAr = "رواه مسلم — 3 مرات",
            targetCount = 3
        ),
        DhikrItem(
            id = "rq3",
            categoryId = "ruqyah",
            textAr = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ.",
            referenceAr = "رواه البخاري — 3 مرات",
            targetCount = 3
        )
    )

    val tasbihPhrases = listOf(
        "سبحان الله",
        "الحمد لله",
        "الله أكبر",
        "لا إله إلا الله",
        "أستغفر الله العظيم",
        "اللهم صلِّ على محمد"
    )
}
