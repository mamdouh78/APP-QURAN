package com.rafiq.quran.data.model

import kotlinx.serialization.Serializable

enum class AppThemeMode(val titleAr: String, val subtitleAr: String, val previewHex: Long) {
    EYE_COMFORT("ورق المصحف", "مريح للعين", 0xFFF5EFE0L),
    LIGHT("نهاري ناصع", "إضاءة واضحة", 0xFFFFFFFFL),
    PARCHMENT("رق عتيق", "تراثي دافئ", 0xFFEFE3C8L),
    ALAZHAR("مصحف الأزهر", "أخضر هادئ", 0xFFEEF3EAL),
    SHAMARLY("مصحف الشمرلي", "عاجي مذهب", 0xFFF7EFDDL),
    ANDALUS("الأندلسي", "تراثي مزخرف", 0xFFF2ECDDL),
    MINT("زمردي هادئ", "مريح للأعصاب", 0xFFE9F3EEL),
    DARK("ليلي هادئ", "كحلي داكن", 0xFF131C26L),
    AMOLED("داكن جداً", "أسود ليلي", 0xFF000000L),
    SYSTEM("تلقائي", "حسب النظام", 0xFF64748BL)
}

enum class AppColorTheme(val titleAr: String, val primaryHex: Long, val secondaryHex: Long) {
    EMERALD_TEAL("الزمردي", 0xFF0F766EL, 0xFFB45309L),
    ROYAL_GOLD("الذهبي", 0xFFA16207L, 0xFF0F766EL),
    MADINAH_GREEN("الحرم", 0xFF15803DL, 0xFFB45309L),
    DAMASCUS_BLUE("الدمشقي", 0xFF1D4ED8L, 0xFF0F766EL),
    BURGUNDY_VELVET("العنابي", 0xFF9F1239L, 0xFFD97706L),
    MAKKAH_DARK("الكعبة", 0xFF171717L, 0xFFD97706L),
    OLIVE_GREEN("الزيتوني", 0xFF3F6212L, 0xFFB45309L),
    ANDALUSIAN_INDIGO("الأندلسي", 0xFF4338CAL, 0xFF0F766EL),
    MAMLUK_COPPER("المملوكي", 0xFF9A3412L, 0xFFB45309L),
    HEJAZI_PURPLE("الحجازي", 0xFF6B21A8L, 0xFFD97706L)
}

enum class IslamicPatternStyle(val titleAr: String) {
    CLASSIC_GOLD("زخرفة مصحف المدينة"),
    GEOMETRIC_STAR("نجمة ثمانية هندسية"),
    ANDALUSIAN("نقش أندلسي مزدوج"),
    NONE("إطار بسيط")
}

enum class QuranFontChoice(val titleAr: String, val subtitleAr: String) {
    UTHMANI_SERIF("العثماني الأصيل", "رسم المصحف الشريف"),
    HAFS_PRO("مصحف المدينة", "شهرزاد واضح ومشكول"),
    AMIRI_CLASSIC("الأميري الفاخر", "تراثي متزن وأنيق"),
    NASKH_DEFAULT("النسخ الواضح", "مريح للقراءة الطويلة"),
    LATEEF("خط لطيف", "رشيق ومدور الحروف"),
    THULUTH_ART("الرقعة المزخرف", "لمسة خطاط أصيلة"),
    EL_MESSIRI("المسيري الكلاسيكي", "عربي متقن متباين"),
    REEM_KUFI("الكوفي الأنيق", "زخرفي مميز"),
    CAIRO("القاهرة العصري", "واضح وعالي التباين"),
    TAJAWAL("تجوال الهادئ", "بسيط وخفيف للعين"),
    ALMARAI("المرعي الدقيق", "متناسق للشاشات"),
    SANS_CLEAN("الحديث الواضح", "IBM Plex واضح")
}

enum class Riwayah(val titleAr: String, val code: String) {
    HAFS("حفص عن عاصم", "hafs"),
    WARSH("ورش عن نافع", "warsh"),
    QALOON("قالون عن نافع", "qaloon"),
    SHUBAH("شعبة عن عاصم", "shubah"),
    DURI("الدوري عن أبي عمرو", "duri"),
    SOOSI("السوسي عن أبي عمرو", "soosi"),
    BAZZI("البزي عن ابن كثير", "bazzi"),
    QUNBUL("قنبل عن ابن كثير", "qunbul")
}

enum class MushafEdition(
    val id: String,
    val titleAr: String,
    val shortLabelAr: String,
    val badgeAr: String,
    val publisherAr: String,
    val descriptionAr: String
) {
    MADINAH_SCANNED(
        id = "madinah-scanned",
        titleAr = "مصحف المدينة المنورة (طبعة مجمع الملك فهد)",
        shortLabelAr = "مصحف المدينة (١٥ سطراً)",
        badgeAr = "١٥ سطراً مطابقة",
        publisherAr = "مجمع الملك فهد لطباعة المصحف الشريف",
        descriptionAr = "الرسم العثماني القياسي بترتيب ١٥ سطراً ثابتاً في كل صفحة كما في المصحف الورقي تماماً."
    ),
    MADINAH_DIGITAL(
        id = "madinah-digital",
        titleAr = "المصحف المبرمج / العادي (النص الرقمي المتدفق)",
        shortLabelAr = "المصحف المبرمج",
        badgeAr = "بحث + خط مرن",
        publisherAr = "النص الرقمي المتدفق",
        descriptionAr = "نص رقمي مرن يدعم البحث السريع داخل الصفحة وتغيير حجم الخط ونوعه بحرية تامة."
    ),
    TAJWEED_COLORED(
        id = "tajweed-colored",
        titleAr = "مصحف التجويد الملون",
        shortLabelAr = "التجويد الملون",
        badgeAr = "أحكام التجويد بالألوان",
        publisherAr = "مصحف التجويد المعتمد",
        descriptionAr = "تمييز أحكام التجويد (المدود، الغنة، الإدغام، القلقلة، والوصل) بألوان واضحة أثناء القراءة."
    ),
    WARSH(
        id = "warsh",
        titleAr = "مصحف رواية ورش عن نافع",
        shortLabelAr = "رواية ورش",
        badgeAr = "طريق الأزرق",
        publisherAr = "المصحف المغاربي — رواية ورش عن نافع",
        descriptionAr = "النص المعتمد برواية الإمام ورش عن نافع المدني من طريق الأزرق بطابع مغاربي أصيل."
    ),
    QALUN(
        id = "qalun",
        titleAr = "مصحف رواية قالون عن نافع",
        shortLabelAr = "رواية قالون",
        badgeAr = "الدار الجماهيرية",
        publisherAr = "طبعة الدار الجماهيرية — رواية قالون",
        descriptionAr = "النص المعتمد برواية الإمام قالون عن نافع المدني على وفق طبعة الدار الجماهيرية."
    ),
    SHUBAH(
        id = "shubah",
        titleAr = "مصحف رواية شعبة عن عاصم",
        shortLabelAr = "رواية شعبة",
        badgeAr = "قراءة عاصم",
        publisherAr = "رواية الإمام شعبة بن عياش عن عاصم الكوفي",
        descriptionAr = "النص المتواتر برواية شعبة عن عاصم من طريق الشاطبية بطابع كوفي واضح."
    ),
    DURI(
        id = "dori",
        titleAr = "مصحف رواية الدوري عن أبي عمرو",
        shortLabelAr = "رواية الدوري",
        badgeAr = "قراءة أبي عمرو",
        publisherAr = "رواية الإمام حفص الدوري عن أبي عمرو البصري",
        descriptionAr = "النص المتواتر برواية الدوري عن أبي عمرو البصري المشتهرة في شرق أفريقيا والسودان."
    ),
    SOOSI(
        id = "soosi",
        titleAr = "مصحف رواية السوسي عن أبي عمرو",
        shortLabelAr = "رواية السوسي",
        badgeAr = "قراءة أبي عمرو",
        publisherAr = "رواية الإمام صالح السوسي عن أبي عمرو البصري",
        descriptionAr = "النص المتواتر برواية السوسي عن أبي عمرو البصري مع مراعاة الإدغام الكبير."
    ),
    BAZZI(
        id = "bazzi",
        titleAr = "مصحف رواية البزي عن ابن كثير",
        shortLabelAr = "رواية البزي",
        badgeAr = "قراءة مكة",
        publisherAr = "رواية الإمام البزي عن ابن كثير المكي",
        descriptionAr = "النص المتواتر برواية البزي عن الإمام ابن كثير قارئ مكة المكرمة."
    ),
    QUNBUL(
        id = "qunbul",
        titleAr = "مصحف رواية قنبل عن ابن كثير",
        shortLabelAr = "رواية قنبل",
        badgeAr = "قراءة مكة",
        publisherAr = "رواية الإمام قنبل عن ابن كثير المكي",
        descriptionAr = "النص المتواتر برواية قنبل عن الإمام ابن كثير المكي من طريق الشاطبية."
    );

    companion object {
        fun fromId(id: String?): MushafEdition =
            entries.firstOrNull { it.id == id || it.name == id } ?: MADINAH_SCANNED
    }
}

enum class MadinahLineKind {
    WORDS,
    SURAH_HEADER,
    BISMILLAH,
    EMPTY
}

data class MadinahLineWord(
    val text: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val isAyahEnd: Boolean = false
)

data class MadinahPageLine(
    val lineNumber: Int,
    val kind: MadinahLineKind,
    val words: List<MadinahLineWord> = emptyList(),
    val surahNameAr: String? = null,
    val revelationTypeAr: String? = null,
    val surahNumber: Int? = null
)

data class Qari(
    val id: String,
    val nameAr: String,
    val riwayah: Riwayah,
    val baseAudioUrl: String,
    val countryAr: String = ""
) {
    fun buildSurahAudioUrl(surahNumber: Int): String {
        val padded = surahNumber.toString().padStart(3, '0')
        return "$baseAudioUrl/$padded.mp3"
    }

    fun buildAyahAudioUrl(
        surahNumber: Int,
        ayahNumber: Int,
        lowDataSaver: Boolean = false
    ): String {
        val folder = if (lowDataSaver) {
            when {
                id == "dosary_warsh" -> "warsh/warsh_ibrahim_aldosary_128kbps"
                id == "yassin_warsh" -> "warsh/warsh_yassin_al_jazaery_64kbps"
                id == "abdulbasit_warsh" -> "warsh/warsh_Abdul_Basit_128kbps"
                id == "husary_muallim" -> "Husary_Muallim_128kbps"
                id == "minshawi_muallim" -> "Minshawy_Teacher_128kbps"
                id.contains("husary") -> "Husary_64kbps"
                id.contains("minshawi_mojawwad") -> "Minshawy_Mujawwad_64kbps"
                id.contains("minshawi") -> "Menshawi_32kbps"
                id.contains("abdulbasit_mojawwad") -> "Abdul_Basit_Mujawwad_128kbps"
                id.contains("abdulbasit") -> "Abdul_Basit_Murattal_64kbps"
                id.contains("mustafa_ismail") -> "Mustafa_Ismail_48kbps"
                id.contains("ahmed_neana") -> "Ahmed_Neana_128kbps"
                id.contains("jibreel") -> "Muhammad_Jibreel_64kbps"
                id.contains("sudais") -> "Abdurrahmaan_As-Sudais_64kbps"
                id.contains("shuraim") -> "Saood_ash-Shuraym_64kbps"
                id.contains("maher") -> "Maher_AlMuaiqly_64kbps"
                id.contains("hudhaify") -> "Hudhaify_64kbps"
                id.contains("ali_jaber") -> "Ali_Jaber_64kbps"
                id.contains("ghamdi") -> "Ghamadi_40kbps"
                id.contains("dosari") -> "Yasser_Ad-Dussary_128kbps"
                id.contains("qatami") -> "Nasser_Alqatami_128kbps"
                id.contains("ajmi") -> "Ahmed_ibn_Ali_al-Ajamy_128kbps_ketaballah.net"
                id.contains("fares") -> "Fares_Abbad_64kbps"
                id.contains("shatri") -> "Abu_Bakr_Ash-Shaatree_64kbps"
                id.contains("ayyub") -> "Muhammad_Ayyoub_64kbps"
                id.contains("banna") -> "mahmoud_ali_al_banna_32kbps"
                id.contains("juhany") -> "Abdullaah_3awwaad_Al-Juhaynee_128kbps"
                id.contains("budair") -> "Salah_Al_Budair_128kbps"
                id.contains("rifai") -> "Hani_Rifai_64kbps"
                id.contains("akhdar") -> "Ibrahim_Akhdar_32kbps"
                id.contains("basfar") -> "Abdullah_Basfar_64kbps"
                id.contains("tunaiji") -> "khalefa_al_tunaiji_64kbps"
                id.contains("bukhatir") -> "Salaah_AbdulRahman_Bukhatir_128kbps"
                else -> "Alafasy_64kbps"
            }
        } else {
            when {
                id == "dosary_warsh" -> "warsh/warsh_ibrahim_aldosary_128kbps"
                id == "yassin_warsh" -> "warsh/warsh_yassin_al_jazaery_64kbps"
                id == "abdulbasit_warsh" -> "warsh/warsh_Abdul_Basit_128kbps"
                id == "husary_muallim" -> "Husary_Muallim_128kbps"
                id == "minshawi_muallim" -> "Minshawy_Teacher_128kbps"
                id.contains("husary") -> "Husary_128kbps"
                id.contains("minshawi_mojawwad") -> "Minshawy_Mujawwad_192kbps"
                id.contains("minshawi") -> "Minshawy_Murattal_128kbps"
                id.contains("abdulbasit_mojawwad") -> "Abdul_Basit_Mujawwad_128kbps"
                id.contains("abdulbasit") -> "Abdul_Basit_Murattal_192kbps"
                id.contains("mustafa_ismail") -> "Mustafa_Ismail_48kbps"
                id.contains("ahmed_neana") -> "Ahmed_Neana_128kbps"
                id.contains("jibreel") -> "Muhammad_Jibreel_128kbps"
                id.contains("sudais") -> "Abdurrahmaan_As-Sudais_192kbps"
                id.contains("shuraim") -> "Saood_ash-Shuraym_128kbps"
                id.contains("maher") -> "MaherAlMuaiqly128kbps"
                id.contains("hudhaify") -> "Hudhaify_128kbps"
                id.contains("ali_jaber") -> "Ali_Jaber_64kbps"
                id.contains("ghamdi") -> "Ghamadi_40kbps"
                id.contains("dosari") -> "Yasser_Ad-Dussary_128kbps"
                id.contains("qatami") -> "Nasser_Alqatami_128kbps"
                id.contains("ajmi") -> "Ahmed_ibn_Ali_al-Ajamy_128kbps_ketaballah.net"
                id.contains("fares") -> "Fares_Abbad_64kbps"
                id.contains("shatri") -> "Abu_Bakr_Ash-Shaatree_128kbps"
                id.contains("ayyub") -> "Muhammad_Ayyoub_128kbps"
                id.contains("banna") -> "mahmoud_ali_al_banna_32kbps"
                id.contains("juhany") -> "Abdullaah_3awwaad_Al-Juhaynee_128kbps"
                id.contains("budair") -> "Salah_Al_Budair_128kbps"
                id.contains("rifai") -> "Hani_Rifai_192kbps"
                id.contains("akhdar") -> "Ibrahim_Akhdar_32kbps"
                id.contains("basfar") -> "Abdullah_Basfar_192kbps"
                id.contains("tunaiji") -> "khalefa_al_tunaiji_64kbps"
                id.contains("bukhatir") -> "Salaah_AbdulRahman_Bukhatir_128kbps"
                else -> "Alafasy_128kbps"
            }
        }
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/$folder/$s$a.mp3"
    }

    /** Verified HTTP-200 reciter-specific Isti'adhah clips on everyayah.com, with Alafasy fallback for all remaining reciters */
    fun buildIstiadhahAudioUrl(): String {
        val path = when {
            id == "alafasy_hafs" -> "Alafasy_128kbps/audhubillah.mp3"
            id.contains("husary") && id != "husary_muallim" -> "Husary_128kbps/001000.mp3"
            id.contains("minshawi_mojawwad") -> "Minshawy_Mujawwad_192kbps/001000.mp3"
            id.contains("minshawi") && id != "minshawi_muallim" -> "Minshawy_Murattal_128kbps/001000.mp3"
            id.contains("abdulbasit_mojawwad") -> "Abdul_Basit_Mujawwad_128kbps/001000.mp3"
            id == "abdulbasit_murattal" -> "Abdul_Basit_Murattal_192kbps/001000.mp3"
            id.contains("jibreel") -> "Muhammad_Jibreel_128kbps/001000.mp3"
            id.contains("ahmed_neana") -> "Ahmed_Neana_128kbps/001000.mp3"
            id.contains("hudhaify") -> "Hudhaify_128kbps/001000.mp3"
            id.contains("shuraim") -> "Saood_ash-Shuraym_128kbps/001000.mp3"
            id.contains("sudais") -> "Abdurrahmaan_As-Sudais_192kbps/001000.mp3"
            id.contains("dosari") && !id.contains("warsh") -> "Yasser_Ad-Dussary_128kbps/001000.mp3"
            id.contains("shatri") -> "Abu_Bakr_Ash-Shaatree_128kbps/001000.mp3"
            id.contains("ajmi") -> "Ahmed_ibn_Ali_al-Ajamy_128kbps_ketaballah.net/001000.mp3"
            id.contains("ayyub") -> "Muhammad_Ayyoub_128kbps/001000.mp3"
            id.contains("ali_jaber") -> "Ali_Jaber_64kbps/audhubillah.mp3"
            id.contains("budair") -> "Salah_Al_Budair_128kbps/001000.mp3"
            id.contains("juhany") -> "Abdullaah_3awwaad_Al-Juhaynee_128kbps/001000.mp3"
            id.contains("basfar") -> "Abdullah_Basfar_192kbps/001000.mp3"
            id.contains("bukhatir") -> "Salaah_AbdulRahman_Bukhatir_128kbps/001000.mp3"
            id == "yassin_warsh" -> "warsh/warsh_yassin_al_jazaery_64kbps/001000.mp3"
            else -> "Alafasy_128kbps/audhubillah.mp3"
        }
        return "https://everyayah.com/data/$path"
    }
}

@Serializable
data class Ayah(
    val numberInSurah: Int,
    val textUthmani: String,
    val page: Int,
    val juz: Int
)

@Serializable
data class Surah(
    val number: Int,
    val nameAr: String,
    val revelationTypeAr: String,
    val ayahs: List<Ayah>
)

data class SurahDirectoryItem(
    val number: Int,
    val nameAr: String,
    val revelationTypeAr: String,
    val startPage: Int,
    val ayahCount: Int
)

@Serializable
data class MushafPageAyah(
    val surahNumber: Int,
    val surahNameAr: String,
    val revelationTypeAr: String,
    val numberInSurah: Int,
    val textUthmani: String,
    val page: Int,
    val juz: Int,
    val hizbQuarter: Int = 1,
    val textTajweed: String? = null
)

@Serializable
data class MushafPageData(
    val pageNumber: Int,
    val juz: Int,
    val hizb: Int,
    val primarySurahNumber: Int,
    val primarySurahNameAr: String,
    val ayahs: List<MushafPageAyah>
)

data class MushafDownloadState(
    val isFullMushafDownloaded: Boolean = false,
    val downloadedPages: Int = 0,
    val totalPages: Int = 604,
    val isDownloading: Boolean = false,
    val progressPercent: Int = 0,
    val errorMessage: String? = null
)

data class TafsirBook(
    val id: String,
    val titleAr: String,
    val authorAr: String,
    val approxSizeMb: String = "",
    val cdnSlug: String = "",
    val fallbackCdnSlug: String = "",
    val alquranEdition: String? = null
)

data class AyahTafsir(
    val surahNumber: Int,
    val ayahNumber: Int,
    val bookId: String,
    val textAr: String
)

data class DownloadedSurahFile(
    val qariId: String,
    val qariNameAr: String,
    val surahNumber: Int,
    val surahNameAr: String,
    val sizeBytes: Long,
    val filePath: String
)

data class LastReadPosition(
    val surahNumber: Int = 1,
    val ayahNumber: Int = 1,
    val pageNumber: Int = 1,
    val updatedAtMillis: Long = 0L
)

@Serializable
data class FavoriteAyah(
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val page: Int,
    val textUthmani: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

data class UserPreferences(
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val lastReadPage: Int = 1,
    val lastReadUpdatedAt: Long = 0L,
    val lastListenedSurah: Int = 1,
    val selectedQariId: String = "alafasy_hafs",
    val selectedTafsirBookId: String = "muyassar",
    val wifiOnlyDownload: Boolean = true,
    val autoCacheAfterListen: Boolean = true,
    val audioDataSaverEnabled: Boolean = false,
    val autoPlayBismillah: Boolean = true,
    val autoPlayIstiadhah: Boolean = false,
    val keepScreenOn: Boolean = true,
    val hapticPageTurn: Boolean = true,
    val autoFullScreenOnRead: Boolean = false,
    val fontScale: Float = 1.0f,
    val themeMode: AppThemeMode = AppThemeMode.EYE_COMFORT,
    val colorTheme: AppColorTheme = AppColorTheme.EMERALD_TEAL,
    val fontChoice: QuranFontChoice = QuranFontChoice.UTHMANI_SERIF,
    val islamicPatternEnabled: Boolean = true,
    val islamicPatternStyle: IslamicPatternStyle = IslamicPatternStyle.CLASSIC_GOLD,
    val mushafEdition: MushafEdition = MushafEdition.MADINAH_SCANNED,
    val autoNightModeEnabled: Boolean = false,
    val autoNightLuxThreshold: Float = 25f,
    val favoriteAyahs: List<FavoriteAyah> = emptyList(),
    val favoriteQariIds: Set<String> = emptySet()
)

data class KhatmahPlan(
    val isEnabled: Boolean = true,
    val startDateEpochDay: Long = java.time.LocalDate.now().toEpochDay(),
    val targetDateEpochDay: Long = java.time.LocalDate.now().plusDays(30).toEpochDay(),
    val startPage: Int = 1,
    val completedPagesToday: Int = 0,
    val lastLogDateEpochDay: Long = java.time.LocalDate.now().toEpochDay(),
    val dailyReminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val reminderMessage: String = DEFAULT_REMINDER_MESSAGE,
    val reminderDays: Set<Int> = ALL_WEEK_DAYS
) {
    companion object {
        const val DEFAULT_REMINDER_MESSAGE =
            "حان موعد وردك اليومي من القرآن الكريم، بارك الله في وقتك وتلاوتك."
        val ALL_WEEK_DAYS: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7)
    }
}

data class AdhkarReminderConfig(
    val morningEnabled: Boolean = false,
    val morningHour: Int = 6,
    val morningMinute: Int = 0,
    val eveningEnabled: Boolean = false,
    val eveningHour: Int = 17,
    val eveningMinute: Int = 0,
    val morningCategoryId: String = "morning",
    val eveningCategoryId: String = "evening"
)

data class KhatmahDailySummary(
    val currentPage: Int = 1,
    val totalPages: Int = 604,
    val remainingPages: Int = 604,
    val daysRemaining: Long = 30L,
    val suggestedDailyPages: Int = 21,
    val todayCompletedPages: Int = 0,
    val todayRemainingPages: Int = 21,
    val todayTargetEndPage: Int = 21,
    val pagesPerPrayer: Int = 5,
    val progressPercent: Int = 0
) {
    companion object {
        fun calculate(
            plan: KhatmahPlan,
            currentPage: Int,
            todayEpochDay: Long = java.time.LocalDate.now().toEpochDay()
        ): KhatmahDailySummary {
            val safePage = currentPage.coerceIn(1, 604)
            val remaining = (604 - safePage + 1).coerceAtLeast(0)
            val daysLeft = (plan.targetDateEpochDay - todayEpochDay).coerceAtLeast(1L)
            val dailyTarget = if (remaining == 0) 0 else kotlin.math.ceil(remaining.toDouble() / daysLeft.toDouble()).toInt().coerceAtLeast(1)
            val doneToday = if (plan.lastLogDateEpochDay == todayEpochDay) plan.completedPagesToday else 0
            val todayLeft = (dailyTarget - doneToday).coerceAtLeast(0)
            val targetEndPage = (safePage + todayLeft - 1).coerceIn(safePage, 604)
            val perPrayer = if (dailyTarget == 0) 0 else kotlin.math.ceil(dailyTarget / 5.0).toInt().coerceAtLeast(1)
            val percent = ((safePage * 100f) / 604f).toInt().coerceIn(0, 100)

            return KhatmahDailySummary(
                currentPage = safePage,
                totalPages = 604,
                remainingPages = remaining,
                daysRemaining = daysLeft,
                suggestedDailyPages = dailyTarget,
                todayCompletedPages = doneToday,
                todayRemainingPages = todayLeft,
                todayTargetEndPage = targetEndPage,
                pagesPerPrayer = perPrayer,
                progressPercent = percent
            )
        }
    }
}

