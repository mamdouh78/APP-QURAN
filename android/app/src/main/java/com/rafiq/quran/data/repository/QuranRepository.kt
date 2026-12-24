package com.rafiq.quran.data.repository

import com.rafiq.quran.data.model.Ayah
import com.rafiq.quran.data.model.AyahTafsir
import com.rafiq.quran.data.model.Qari
import com.rafiq.quran.data.model.Riwayah
import com.rafiq.quran.data.model.Surah
import com.rafiq.quran.data.model.SurahDirectoryItem
import com.rafiq.quran.data.model.TafsirBook
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuranRepository @Inject constructor() {

    fun getQaris(): List<Qari> = listOf(
        Qari("alafasy_hafs", "مشاري راشد العفاسي", Riwayah.HAFS, "https://server8.mp3quran.net/afs", "الكويت"),
        Qari("husary_hafs", "محمود خليل الحصري", Riwayah.HAFS, "https://server13.mp3quran.net/husr", "مصر"),
        Qari("husary_muallim", "الحصري — المصحف المعلم", Riwayah.HAFS, "https://server13.mp3quran.net/husr/Almusshaf-Al-Mo-lim", "مصر"),
        Qari("minshawi_hafs", "محمد صديق المنشاوي (مرتل)", Riwayah.HAFS, "https://server10.mp3quran.net/minsh", "مصر"),
        Qari("minshawi_mojawwad", "محمد صديق المنشاوي (مجود)", Riwayah.HAFS, "https://server10.mp3quran.net/minsh/Almusshaf-Al-Mojawwad", "مصر"),
        Qari("minshawi_muallim", "المنشاوي — المصحف المعلم", Riwayah.HAFS, "https://server10.mp3quran.net/minsh/Almusshaf-Al-Mo-lim", "مصر"),
        Qari("abdulbasit_murattal", "عبد الباسط عبد الصمد (مرتل)", Riwayah.HAFS, "https://server7.mp3quran.net/basit", "مصر"),
        Qari("abdulbasit_mojawwad", "عبد الباسط عبد الصمد (مجود)", Riwayah.HAFS, "https://server7.mp3quran.net/basit/Almusshaf-Al-Mojawwad", "مصر"),
        Qari("mustafa_ismail", "مصطفى إسماعيل", Riwayah.HAFS, "https://server8.mp3quran.net/mustafa", "مصر"),
        Qari("ahmed_neana", "أحمد نعينع", Riwayah.HAFS, "https://server11.mp3quran.net/ahmad_nu", "مصر"),
        Qari("muhammad_jibreel", "محمد جبريل", Riwayah.HAFS, "https://server8.mp3quran.net/jbrl", "مصر"),
        Qari("sudais_hafs", "عبد الرحمن السديس", Riwayah.HAFS, "https://server11.mp3quran.net/sds", "السعودية"),
        Qari("shuraim_hafs", "سعود الشريم", Riwayah.HAFS, "https://server7.mp3quran.net/shur", "السعودية"),
        Qari("maher_hafs", "ماهر المعيقلي", Riwayah.HAFS, "https://server12.mp3quran.net/maher", "السعودية"),
        Qari("hudhaify_hafs", "علي عبدالرحمن الحذيفي", Riwayah.HAFS, "https://server9.mp3quran.net/hthfi", "السعودية"),
        Qari("ali_jaber", "علي جابر", Riwayah.HAFS, "https://server11.mp3quran.net/a_jbr", "السعودية"),
        Qari("ghamdi_hafs", "سعد الغامدي", Riwayah.HAFS, "https://server7.mp3quran.net/s_gmd", "السعودية"),
        Qari("dosari_hafs", "ياسر الدوسري", Riwayah.HAFS, "https://server11.mp3quran.net/yasser", "السعودية"),
        Qari("qatami_hafs", "ناصر القطامي", Riwayah.HAFS, "https://server6.mp3quran.net/qtm", "السعودية"),
        Qari("ajmi_hafs", "أحمد بن علي العجمي", Riwayah.HAFS, "https://server10.mp3quran.net/ajm", "السعودية"),
        Qari("fares_hafs", "فارس عباد", Riwayah.HAFS, "https://server8.mp3quran.net/frs_a", "اليمن"),
        Qari("shatri_hafs", "أبو بكر الشاطري", Riwayah.HAFS, "https://server11.mp3quran.net/shatri", "السعودية"),
        Qari("ayyub_hafs", "محمد أيوب", Riwayah.HAFS, "https://server8.mp3quran.net/ayyub", "السعودية"),
        Qari("banna_hafs", "محمود علي البنا", Riwayah.HAFS, "https://server8.mp3quran.net/bna", "مصر"),
        Qari("baleela_hafs", "بندر بليلة", Riwayah.HAFS, "https://cdn.mp3quran.net/audio/bandar-baleela/r1", "السعودية"),
        Qari("juhany_hafs", "عبدالله الجهني", Riwayah.HAFS, "https://server13.mp3quran.net/jhn", "السعودية"),
        Qari("budair_hafs", "صلاح البدير", Riwayah.HAFS, "https://cdn.mp3quran.net/audio/salah-budair/r1", "السعودية"),
        Qari("rifai_hafs", "هاني الرفاعي", Riwayah.HAFS, "https://server8.mp3quran.net/rifai", "السعودية"),
        Qari("akhdar_hafs", "إبراهيم الأخضر", Riwayah.HAFS, "https://cdn.mp3quran.net/audio/ibrahim-akhdar/r1", "السعودية"),
        Qari("basfar_hafs", "عبدالله بصفر", Riwayah.HAFS, "https://server6.mp3quran.net/bsfr", "السعودية"),
        Qari("tunaiji_hafs", "خليفة الطنيجي", Riwayah.HAFS, "https://server12.mp3quran.net/tnjy", "الإمارات"),
        Qari("bukhatir_hafs", "صلاح بو خاطر", Riwayah.HAFS, "https://server8.mp3quran.net/bu_khtr", "الإمارات"),
        Qari("kalbani_hafs", "عادل الكلباني", Riwayah.HAFS, "https://cdn.mp3quran.net/audio/adel-kalbani/r1", "السعودية"),
        Qari("zaki_hafs", "زكي داغستاني", Riwayah.HAFS, "https://server9.mp3quran.net/zaki", "السعودية"),
        Qari("qazabri_warsh", "عمر القزابري (ورش)", Riwayah.WARSH, "https://cdn.mp3quran.net/audio/omar-kazabri/r1", "المغرب"),
        Qari("husary_warsh", "محمود خليل الحصري (ورش)", Riwayah.WARSH, "https://server13.mp3quran.net/husr/Rewayat-Warsh-A-n-Nafi", "مصر"),
        Qari("dosary_warsh", "إبراهيم الدوسري (ورش)", Riwayah.WARSH, "https://server10.mp3quran.net/ibrahim_dosri/Rewayat-Warsh-A-n-Nafi", "السعودية"),
        Qari("yassin_warsh", "ياسين الجزائري (ورش)", Riwayah.WARSH, "https://server11.mp3quran.net/qari", "الجزائر"),
        Qari("abdulbasit_warsh", "عبد الباسط عبد الصمد (ورش)", Riwayah.WARSH, "https://server7.mp3quran.net/basit/Rewayat-Warsh-A-n-Nafi", "مصر"),
        Qari("hudhaify_qaloon", "علي الحذيفي (قالون)", Riwayah.QALOON, "https://server9.mp3quran.net/hthfi/Rewayat-Qalon-A-n-Nafi", "السعودية"),
        Qari("husary_qaloon", "محمود خليل الحصري (قالون)", Riwayah.QALOON, "https://server13.mp3quran.net/husr/Rewayat-Qalon-A-n-Nafi", "مصر"),
        Qari("sufi_shubah", "علي الحذيفي (شعبة)", Riwayah.SHUBAH, "https://cdn.mp3quran.net/audio/ali-hudhaifi/r3", "السعودية"),
        Qari("sufi_duri", "محمود خليل الحصري (الدوري)", Riwayah.DURI, "https://cdn.mp3quran.net/audio/mahmoud-husary/r4", "مصر"),
        Qari("sufi_soosi", "عبد الرشيد صوفي (السوسي)", Riwayah.SOOSI, "https://cdn.mp3quran.net/audio/abdulrasheed-sufi/r2", "الصومال")
    )

    fun getTafsirBooks(): List<TafsirBook> = listOf(
        TafsirBook(
            id = "muyassar",
            titleAr = "التفسير الميسر",
            authorAr = "مجمع الملك فهد لطباعة المصحف الشريف",
            approxSizeMb = "3.4 MB",
            cdnSlug = "ar-tafsir-muyassar",
            alquranEdition = "ar.muyassar"
        ),
        TafsirBook(
            id = "saadi",
            titleAr = "تفسير السعدي",
            authorAr = "الشيخ عبد الرحمن بن ناصر السعدي",
            approxSizeMb = "3.8 MB",
            cdnSlug = "ar-tafsir-as-saadi",
            fallbackCdnSlug = "ar-tafseer-al-saddi"
        ),
        TafsirBook(
            id = "ibn_kathir",
            titleAr = "تفسير ابن كثير",
            authorAr = "الحافظ عماد الدين ابن كثير",
            approxSizeMb = "16.0 MB",
            cdnSlug = "ar-tafsir-ibn-kathir"
        ),
        TafsirBook(
            id = "jalalayn",
            titleAr = "تفسير الجلالين",
            authorAr = "جلال الدين المحلي وجلال الدين السيوطي",
            approxSizeMb = "2.9 MB",
            cdnSlug = "ar-tafsir-al-jalalayn",
            alquranEdition = "ar.jalalayn"
        ),
        TafsirBook(
            id = "qurtubi",
            titleAr = "تفسير القرطبي",
            authorAr = "الإمام شمس الدين القرطبي",
            approxSizeMb = "14.2 MB",
            cdnSlug = "ar-tafseer-al-qurtubi",
            alquranEdition = "ar.qurtubi"
        ),
        TafsirBook(
            id = "baghawi",
            titleAr = "تفسير البغوي",
            authorAr = "الإمام محيي السنة البغوي",
            approxSizeMb = "8.6 MB",
            cdnSlug = "ar-tafsir-al-baghawi",
            alquranEdition = "ar.baghawi"
        ),
        TafsirBook(
            id = "waseet",
            titleAr = "التفسير الوسيط",
            authorAr = "الدكتور محمد سيد طنطاوي",
            approxSizeMb = "11.4 MB",
            cdnSlug = "ar-tafsir-al-wasit",
            alquranEdition = "ar.waseet"
        ),
        TafsirBook(
            id = "miqbas",
            titleAr = "تنوير المقباس",
            authorAr = "تفسير ابن عباس رضي الله عنهما",
            approxSizeMb = "3.1 MB",
            cdnSlug = "ar-tafseer-tanwir-al-miqbas",
            alquranEdition = "ar.miqbas"
        ),
        TafsirBook(
            id = "shaarawy",
            titleAr = "خواطر الشيخ الشعراوي (التفسير)",
            authorAr = "الإمام محمد متولي الشعراوي",
            approxSizeMb = "11.4 MB",
            cdnSlug = "ar-tafsir-al-wasit",
            fallbackCdnSlug = "ar-tafsir-muyassar",
            alquranEdition = "ar.waseet"
        )
    )

    fun getSurahs(): List<Surah> = sampleSurahs

    fun getSurahDirectory(): List<SurahDirectoryItem> = fullSurahDirectory

    fun getSurahByNumber(number: Int): Surah {
        return sampleSurahs.firstOrNull { it.number == number } ?: sampleSurahs.first()
    }

    fun getSurahStartPage(surahNumber: Int): Int {
        return fullSurahDirectory.firstOrNull { it.number == surahNumber }?.startPage ?: 1
    }

    fun getAyahRange(surahNumber: Int, startAyah: Int, endAyah: Int): List<Ayah> {
        val surah = getSurahByNumber(surahNumber)
        val safeStart = startAyah.coerceAtLeast(1)
        val safeEnd = endAyah.coerceAtLeast(safeStart)
        return surah.ayahs.filter { it.numberInSurah in safeStart..safeEnd }
    }

    fun getAvailablePages(): List<Int> {
        return (1..604).toList()
    }

    fun getAyahsByPage(page: Int): List<Pair<Surah, Ayah>> {
        return sampleSurahs.flatMap { surah ->
            surah.ayahs.filter { it.page == page }.map { ayah -> surah to ayah }
        }
    }

    fun getBuiltInTafsirEntry(surahNumber: Int, ayahNumber: Int, bookId: String): String? {
        return tafsirEntries["${surahNumber}_${ayahNumber}_$bookId"]
            ?: tafsirEntries["${surahNumber}_${ayahNumber}_muyassar"]
    }

    fun getTafsirForAyah(surahNumber: Int, ayahNumber: Int, bookId: String): AyahTafsir {
        val text = getBuiltInTafsirEntry(surahNumber, ayahNumber, bookId)
            ?: "جاري تحميل تفسير الآية $ayahNumber من سورة رقم $surahNumber..."
        return AyahTafsir(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            bookId = bookId,
            textAr = text
        )
    }

    private val fullSurahDirectory = listOf(
        SurahDirectoryItem(1, "الفاتحة", "مكية", 1, 7),
        SurahDirectoryItem(2, "البقرة", "مدنية", 2, 286),
        SurahDirectoryItem(3, "آل عمران", "مدنية", 50, 200),
        SurahDirectoryItem(4, "النساء", "مدنية", 77, 176),
        SurahDirectoryItem(5, "المائدة", "مدنية", 106, 120),
        SurahDirectoryItem(6, "الأنعام", "مكية", 128, 165),
        SurahDirectoryItem(7, "الأعراف", "مكية", 151, 206),
        SurahDirectoryItem(8, "الأنفال", "مدنية", 177, 75),
        SurahDirectoryItem(9, "التوبة", "مدنية", 187, 129),
        SurahDirectoryItem(10, "يونس", "مكية", 208, 109),
        SurahDirectoryItem(11, "هود", "مكية", 221, 123),
        SurahDirectoryItem(12, "يوسف", "مكية", 235, 111),
        SurahDirectoryItem(13, "الرعد", "مدنية", 249, 43),
        SurahDirectoryItem(14, "إبراهيم", "مكية", 255, 52),
        SurahDirectoryItem(15, "الحجر", "مكية", 262, 99),
        SurahDirectoryItem(16, "النحل", "مكية", 267, 128),
        SurahDirectoryItem(17, "الإسراء", "مكية", 282, 111),
        SurahDirectoryItem(18, "الكهف", "مكية", 293, 110),
        SurahDirectoryItem(19, "مريم", "مكية", 305, 98),
        SurahDirectoryItem(20, "طه", "مكية", 312, 135),
        SurahDirectoryItem(21, "الأنبياء", "مكية", 322, 112),
        SurahDirectoryItem(22, "الحج", "مدنية", 332, 78),
        SurahDirectoryItem(23, "المؤمنون", "مكية", 342, 118),
        SurahDirectoryItem(24, "النور", "مدنية", 350, 64),
        SurahDirectoryItem(25, "الفرقان", "مكية", 359, 77),
        SurahDirectoryItem(26, "الشعراء", "مكية", 367, 227),
        SurahDirectoryItem(27, "النمل", "مكية", 377, 93),
        SurahDirectoryItem(28, "القصص", "مكية", 385, 88),
        SurahDirectoryItem(29, "العنكبوت", "مكية", 396, 69),
        SurahDirectoryItem(30, "الروم", "مكية", 404, 60),
        SurahDirectoryItem(31, "لقمان", "مكية", 411, 34),
        SurahDirectoryItem(32, "السجدة", "مكية", 415, 30),
        SurahDirectoryItem(33, "الأحزاب", "مدنية", 418, 73),
        SurahDirectoryItem(34, "سبأ", "مكية", 428, 54),
        SurahDirectoryItem(35, "فاطر", "مكية", 434, 45),
        SurahDirectoryItem(36, "يس", "مكية", 440, 83),
        SurahDirectoryItem(37, "الصافات", "مكية", 446, 182),
        SurahDirectoryItem(38, "ص", "مكية", 453, 88),
        SurahDirectoryItem(39, "الزمر", "مكية", 458, 75),
        SurahDirectoryItem(40, "غافر", "مكية", 467, 85),
        SurahDirectoryItem(41, "فصلت", "مكية", 477, 54),
        SurahDirectoryItem(42, "الشورى", "مكية", 483, 53),
        SurahDirectoryItem(43, "الزخرف", "مكية", 489, 89),
        SurahDirectoryItem(44, "الدخان", "مكية", 496, 59),
        SurahDirectoryItem(45, "الجاثية", "مكية", 499, 37),
        SurahDirectoryItem(46, "الأحقاف", "مكية", 502, 35),
        SurahDirectoryItem(47, "محمد", "مدنية", 507, 38),
        SurahDirectoryItem(48, "الفتح", "مدنية", 511, 29),
        SurahDirectoryItem(49, "الحجرات", "مدنية", 515, 18),
        SurahDirectoryItem(50, "ق", "مكية", 518, 45),
        SurahDirectoryItem(51, "الذاريات", "مكية", 520, 60),
        SurahDirectoryItem(52, "الطور", "مكية", 523, 49),
        SurahDirectoryItem(53, "النجم", "مكية", 526, 62),
        SurahDirectoryItem(54, "القمر", "مكية", 528, 55),
        SurahDirectoryItem(55, "الرحمن", "مدنية", 531, 78),
        SurahDirectoryItem(56, "الواقعة", "مكية", 534, 96),
        SurahDirectoryItem(57, "الحديد", "مدنية", 537, 29),
        SurahDirectoryItem(58, "المجادلة", "مدنية", 542, 22),
        SurahDirectoryItem(59, "الحشر", "مدنية", 545, 24),
        SurahDirectoryItem(60, "الممتحنة", "مدنية", 549, 13),
        SurahDirectoryItem(61, "الصف", "مدنية", 551, 14),
        SurahDirectoryItem(62, "الجمعة", "مدنية", 553, 11),
        SurahDirectoryItem(63, "المنافقون", "مدنية", 554, 11),
        SurahDirectoryItem(64, "التغابن", "مدنية", 556, 18),
        SurahDirectoryItem(65, "الطلاق", "مدنية", 558, 12),
        SurahDirectoryItem(66, "التحريم", "مدنية", 560, 12),
        SurahDirectoryItem(67, "الملك", "مكية", 562, 30),
        SurahDirectoryItem(68, "القلم", "مكية", 564, 52),
        SurahDirectoryItem(69, "الحاقة", "مكية", 566, 52),
        SurahDirectoryItem(70, "المعارج", "مكية", 568, 44),
        SurahDirectoryItem(71, "نوح", "مكية", 570, 28),
        SurahDirectoryItem(72, "الجن", "مكية", 572, 28),
        SurahDirectoryItem(73, "المزمل", "مكية", 574, 20),
        SurahDirectoryItem(74, "المدثر", "مكية", 575, 56),
        SurahDirectoryItem(75, "القيامة", "مكية", 577, 40),
        SurahDirectoryItem(76, "الإنسان", "مدنية", 578, 31),
        SurahDirectoryItem(77, "المرسلات", "مكية", 580, 50),
        SurahDirectoryItem(78, "النبأ", "مكية", 582, 40),
        SurahDirectoryItem(79, "النازعات", "مكية", 583, 46),
        SurahDirectoryItem(80, "عبس", "مكية", 585, 42),
        SurahDirectoryItem(81, "التكوير", "مكية", 586, 29),
        SurahDirectoryItem(82, "الانفطار", "مكية", 587, 19),
        SurahDirectoryItem(83, "المطففين", "مكية", 587, 36),
        SurahDirectoryItem(84, "الانشقاق", "مكية", 589, 25),
        SurahDirectoryItem(85, "البروج", "مكية", 590, 22),
        SurahDirectoryItem(86, "الطارق", "مكية", 591, 17),
        SurahDirectoryItem(87, "الأعلى", "مكية", 591, 19),
        SurahDirectoryItem(88, "الغاشية", "مكية", 592, 26),
        SurahDirectoryItem(89, "الفجر", "مكية", 593, 30),
        SurahDirectoryItem(90, "البلد", "مكية", 594, 20),
        SurahDirectoryItem(91, "الشمس", "مكية", 595, 15),
        SurahDirectoryItem(92, "الليل", "مكية", 595, 21),
        SurahDirectoryItem(93, "الضحى", "مكية", 596, 11),
        SurahDirectoryItem(94, "الشرح", "مكية", 596, 8),
        SurahDirectoryItem(95, "التين", "مكية", 597, 8),
        SurahDirectoryItem(96, "العلق", "مكية", 597, 19),
        SurahDirectoryItem(97, "القدر", "مكية", 598, 5),
        SurahDirectoryItem(98, "البينة", "مدنية", 598, 8),
        SurahDirectoryItem(99, "الزلزلة", "مدنية", 599, 8),
        SurahDirectoryItem(100, "العاديات", "مكية", 599, 11),
        SurahDirectoryItem(101, "القارعة", "مكية", 600, 11),
        SurahDirectoryItem(102, "التكاثر", "مكية", 600, 8),
        SurahDirectoryItem(103, "العصر", "مكية", 601, 3),
        SurahDirectoryItem(104, "الهمزة", "مكية", 601, 9),
        SurahDirectoryItem(105, "الفيل", "مكية", 601, 5),
        SurahDirectoryItem(106, "قريش", "مكية", 602, 4),
        SurahDirectoryItem(107, "الماعون", "مكية", 602, 7),
        SurahDirectoryItem(108, "الكوثر", "مكية", 602, 3),
        SurahDirectoryItem(109, "الكافرون", "مكية", 603, 6),
        SurahDirectoryItem(110, "النصر", "مدنية", 603, 3),
        SurahDirectoryItem(111, "المسد", "مكية", 603, 5),
        SurahDirectoryItem(112, "الإخلاص", "مكية", 604, 4),
        SurahDirectoryItem(113, "الفلق", "مكية", 604, 5),
        SurahDirectoryItem(114, "الناس", "مكية", 604, 6)
    )

    private val sampleSurahs = listOf(
        Surah(
            number = 1,
            nameAr = "الفاتحة",
            revelationTypeAr = "مكية",
            ayahs = listOf(
                Ayah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", 1, 1),
                Ayah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", 1, 1),
                Ayah(3, "الرَّحْمَٰنِ الرَّحِيمِ", 1, 1),
                Ayah(4, "مَالِكِ يَوْمِ الدِّينِ", 1, 1),
                Ayah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", 1, 1),
                Ayah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", 1, 1),
                Ayah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", 1, 1)
            )
        ),
        Surah(
            number = 103,
            nameAr = "العصر",
            revelationTypeAr = "مكية",
            ayahs = listOf(
                Ayah(1, "وَالْعَصْرِ", 601, 30),
                Ayah(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", 601, 30),
                Ayah(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", 601, 30)
            )
        ),
        Surah(
            number = 108,
            nameAr = "الكوثر",
            revelationTypeAr = "مكية",
            ayahs = listOf(
                Ayah(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", 602, 30),
                Ayah(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", 602, 30),
                Ayah(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", 602, 30)
            )
        ),
        Surah(
            number = 112,
            nameAr = "الإخلاص",
            revelationTypeAr = "مكية",
            ayahs = listOf(
                Ayah(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", 604, 30),
                Ayah(2, "اللَّهُ الصَّمَدُ", 604, 30),
                Ayah(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", 604, 30),
                Ayah(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", 604, 30)
            )
        ),
        Surah(
            number = 113,
            nameAr = "الفلق",
            revelationTypeAr = "مكية",
            ayahs = listOf(
                Ayah(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", 604, 30),
                Ayah(2, "مِن شَرِّ مَا خَلَقَ", 604, 30),
                Ayah(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", 604, 30),
                Ayah(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", 604, 30),
                Ayah(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", 604, 30)
            )
        ),
        Surah(
            number = 114,
            nameAr = "الناس",
            revelationTypeAr = "مكية",
            ayahs = listOf(
                Ayah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", 604, 30),
                Ayah(2, "مَلِكِ النَّاسِ", 604, 30),
                Ayah(3, "إِلَٰهِ النَّاسِ", 604, 30),
                Ayah(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", 604, 30),
                Ayah(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", 604, 30),
                Ayah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", 604, 30)
            )
        )
    )

    private val tafsirEntries = mapOf(
        "1_1_muyassar" to "أبتدئ قراءة القرآن باسم الله مستعيناً به، الله اسم دال على الألوهية والعبودية، الرحمن ذو الرحمة العامة، الرحيم ذو الرحمة الخاصة بالمؤمنين.",
        "1_1_saadi" to "أي أبتدئ بكل اسم لله تعالى؛ لأن لفظ (اسم) مفرد مضاف فيعم جميع الأسماء الحسنى، والرحمن الرحيم اسمان دالان على سعة رحمته سبحانه.",
        "1_1_ibn_kathir" to "افتتح الله كتابه بالبسملة تعليماً لعباده أن يبدؤوا أعمالهم وأقوالهم بذكر الله وتبركاً باسمه العظيم.",
        "1_2_muyassar" to "الثناء على الله بصفاته التي كلها أوصاف كمال، وبنعمه الظاهرة والباطنة، فهو سبحانه المربي لجميع خلقه بنعمه.",
        "1_2_saadi" to "الحمد هو الثناء على الله بصفات الكمال وبأفعاله الدائرة بين الفضل والعدل، فله الحمد الكامل بجميع الوجوه.",
        "1_2_ibn_kathir" to "الشكر والثناء التام لله وحده دون ما سواه من المخلوقات، إذ هو خالق العالمين ومالكهم ومدبر شؤونهم.",
        "112_1_muyassar" to "قل أيها الرسول: هو الله المتفرد بالألوهية والربوبية والأسماء والصفات، لا شريك له ولا نظير.",
        "112_1_saadi" to "أي قل قولاً جازماً به معتقداً له عارفاً بمعناه: هو الله أحد؛ قد انحصرت فيه الأحدية والكمال المطلق."
    )
}
