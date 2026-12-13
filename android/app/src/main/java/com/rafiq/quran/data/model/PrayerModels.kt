package com.rafiq.quran.data.model

import java.time.LocalDateTime

enum class PrayerType(val titleAr: String, val isAdhanEligible: Boolean = true) {
    FAJR("الفجر", true),
    SUNRISE("الشروق", false),
    DHUHR("الظهر", true),
    ASR("العصر", true),
    MAGHRIB("المغرب", true),
    ISHA("العشاء", true)
}

enum class CalculationMethod(
    val titleAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaFixedMinutesAfterMaghrib: Int?
) {
    UMM_AL_QURA("أم القرى (مكة)", 18.5, null, 90),
    MWL("رابطة العالم الإسلامي", 18.0, 17.0, null),
    EGYPTIAN("الهيئة المصرية العامة", 19.5, 17.5, null),
    ISNA("أمريكا الشمالية (ISNA)", 15.0, 15.0, null)
}

data class MuezzinVoice(
    val id: String,
    val nameAr: String,
    val descriptionAr: String,
    val audioUrl: String,
    val isShortTakbirOnly: Boolean = false
)

data class CityLocationPreset(
    val id: String,
    val nameAr: String,
    val latitude: Double,
    val longitude: Double
)

data class PrayerTimeItem(
    val type: PrayerType,
    val dateTime: LocalDateTime,
    val isNext: Boolean = false
)

enum class QiblaCalibrationAlgorithm(val titleAr: String, val subtitleAr: String) {
    STANDARD("الخوارزمية العادية", "دمج المستشعرات القياسي Rotation Vector"),
    GYROSCOPE("خوارزمية الجيروسكوب", "ثبات أعلى عبر مستشعر الجيروسكوب"),
    MAGNETIC("الخوارزمية المغناطيسية", "المستشعر المغناطيسي والتسارع مع تصحيح الانحراف")
}

data class PrayerSettings(
    val cityNameAr: String = "مكة المكرمة",
    val countryNameAr: String = "السعودية",
    val governorateNameAr: String = "منطقة مكة المكرمة",
    val areaNameAr: String = "مكة المكرمة (الحرم)",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val useGpsLocation: Boolean = true,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val shortTwoTakbirsOnly: Boolean = false,
    val flipToSilenceEnabled: Boolean = true,
    val flashWithAdhanEnabled: Boolean = true,
    val vibrateWithAdhanEnabled: Boolean = true,
    val showNextPrayerNotification: Boolean = true,
    val qiblaAlgorithm: QiblaCalibrationAlgorithm = QiblaCalibrationAlgorithm.STANDARD,
    val qiblaManualOffsetDegrees: Float = 0f,
    val enabledPrayers: Set<PrayerType> = setOf(
        PrayerType.FAJR,
        PrayerType.DHUHR,
        PrayerType.ASR,
        PrayerType.MAGHRIB,
        PrayerType.ISHA
    ),
    val prayerMuezzinIds: Map<PrayerType, String> = mapOf(
        PrayerType.FAJR to "makkah_mulla",
        PrayerType.DHUHR to "madinah_bukhari",
        PrayerType.ASR to "alafasy_adhan",
        PrayerType.MAGHRIB to "abdulbasit_adhan",
        PrayerType.ISHA to "qatami_adhan"
    ),
    val manualOffsetsMinutes: Map<PrayerType, Int> = emptyMap()
)

object PrayerCatalog {
    val muezzinVoices = listOf(
        MuezzinVoice(
            id = "makkah_mulla",
            nameAr = "الشيخ علي أحمد ملا (الحرم المكي)",
            descriptionAr = "مؤذن المسجد الحرام بمكة المكرمة",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Ali_Ibn_Ahmad_Mala_1_-_Al_Haram_Al_Maki_%28%D8%B9%D9%84%D9%8A_%D8%A8%D9%86_%D8%A3%D8%AD%D9%85%D8%AF_%D9%85%D9%84%D8%A7_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3"
        ),
        MuezzinVoice(
            id = "madinah_bukhari",
            nameAr = "الشيخ منصور الزهراني (الحرم النبوي)",
            descriptionAr = "أذان عذب على طريقة الحرم المدني",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mansur_Al_Zahrane_-_HQ_%28%D9%85%D9%86%D8%B5%D9%88%D8%B1_%D8%A7%D9%84%D8%B2%D9%87%D8%B1%D8%A7%D9%86%D9%8A%29.mp3"
        ),
        MuezzinVoice(
            id = "makkah_hadrawi",
            nameAr = "الشيخ فاروق حضراوي (الحرم المكي)",
            descriptionAr = "مؤذن الحرم المكي — مقام الحجاز الأصيل",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Faruq_Abdul_Rahman_Hadrawe_-_Al_Haram_Al_Maki_%28%D9%81%D8%A7%D8%B1%D9%88%D9%82_%D8%B9%D8%A8%D8%AF%D8%A7%D9%84%D8%B1%D8%AD%D9%85%D9%86_%D8%AD%D8%B6%D8%B1%D8%A7%D9%88%D9%8A_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3"
        ),
        MuezzinVoice(
            id = "makkah_feeda",
            nameAr = "الشيخ نايف فيدة (الحرم المكي)",
            descriptionAr = "مؤذن المسجد الحرام — أداء خاشع",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Nayf_Fedah_-_Al_Haram_Al_Maki_%28%D9%86%D8%A7%D9%8A%D9%81_%D9%81%D8%AF%D8%A7%D8%AD_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3"
        ),
        MuezzinVoice(
            id = "makkah_maroof",
            nameAr = "الشيخ علي أحمد ملا (مكة الكلاسيكي)",
            descriptionAr = "التسجيل المكي النقي — جودة عالية",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Ali_Ibn_Ahmad_Mala_-_HQ_%28%D8%B9%D9%84%D9%8A_%D8%A8%D9%86_%D8%A3%D8%AD%D9%85%D8%AF_%D9%85%D9%84%D8%A7%29.mp3"
        ),
        MuezzinVoice(
            id = "alafasy_adhan",
            nameAr = "مشاري راشد العفاسي (الكويت)",
            descriptionAr = "أذان هادئ وعذب — جودة عالية",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mishary_Al_Afasy_-_HQ_%28%D9%85%D8%B4%D8%A7%D8%B1%D9%8A_%D8%A7%D9%84%D8%B9%D9%81%D8%A7%D8%B3%D9%8A%29.mp3"
        ),
        MuezzinVoice(
            id = "alafasy_fajr_adhan",
            nameAr = "مشاري راشد العفاسي (أذان الفجر)",
            descriptionAr = "أذان الفجر الندي — الكويت",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mishary_Rashid_Alafasy_3_-_Fajr_Kuwait_%28%D9%85%D8%B4%D8%A7%D8%B1%D9%8A_%D8%B1%D8%A7%D8%B4%D8%AF_%D8%A7%D9%84%D8%B9%D9%81%D8%A7%D8%B3%D9%8A_-_%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D9%83%D9%88%D9%8A%D8%AA%29.mp3"
        ),
        MuezzinVoice(
            id = "abdulbasit_adhan",
            nameAr = "عبد الباسط عبد الصمد (مصر)",
            descriptionAr = "الأذان المصري الكلاسيكي الخاشع",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Abdulbasit_Abdusamad_1_-_Egypt_%28%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%A8%D8%A7%D8%B3%D8%B7_%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%B5%D9%85%D8%AF_-_%D9%85%D8%B5%D8%B1%29.mp3"
        ),
        MuezzinVoice(
            id = "refaat_adhan",
            nameAr = "الشيخ محمد رفعت (القاهرة)",
            descriptionAr = "الأذان المصري العريق — مدرسة التلاوة",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Muhammad_Refaat_-_Cairo_%28%D9%85%D8%AD%D9%85%D8%AF_%D8%B1%D9%81%D8%B9%D8%AA_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3"
        ),
        MuezzinVoice(
            id = "mustafa_ismail_adhan",
            nameAr = "الشيخ مصطفى إسماعيل (مصر)",
            descriptionAr = "أذان مصري بمقام الصبا والحجاز",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mustafa_Ismail_-_Egypt_%28%D9%85%D8%B5%D8%B7%D9%81%D9%89_%D8%A5%D8%B3%D9%85%D8%A7%D8%B9%D9%8A%D9%84_-_%D9%85%D8%B5%D8%B1%29.mp3"
        ),
        MuezzinVoice(
            id = "bannaa_adhan",
            nameAr = "الشيخ محمود علي البناء (القاهرة)",
            descriptionAr = "الأذان المصري الندي الخاشع",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mahmoud_Ali_Al_Banna_-_Cairo_%28%D9%85%D8%AD%D9%85%D9%88%D8%AF_%D8%B9%D9%84%D9%8A_%D8%A7%D9%84%D8%A8%D9%86%D8%A7_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3"
        ),
        MuezzinVoice(
            id = "minshawi_adhan",
            nameAr = "الشيخ محمد صديق المنشاوي (مصر)",
            descriptionAr = "أذان بصوت الشيخ المنشاوي العذب",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mohamed_Siddiq_El-Minshawi_-_Egypt_1_%28%D9%85%D8%AD%D9%85%D8%AF_%D8%B5%D8%AF%D9%8A%D9%82_%D8%A7%D9%84%D9%85%D9%86%D8%B4%D8%A7%D9%88%D9%8A_-_%D9%85%D8%B5%D8%B1%29.mp3"
        ),
        MuezzinVoice(
            id = "hussary_adhan",
            nameAr = "الشيخ محمود خليل الحصري (القاهرة)",
            descriptionAr = "أذان متقن رصين من مصر المحروسة",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mahmoud_Khalil_Al_Hussary_-_Cairo_%28%D9%85%D8%AD%D9%85%D9%88%D8%AF_%D8%AE%D9%84%D9%8A%D9%84_%D8%A7%D9%84%D8%AD%D8%B5%D8%B1%D9%8A_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3"
        ),
        MuezzinVoice(
            id = "shuaisha_adhan",
            nameAr = "الشيخ أبو العينين شعيشع (القاهرة)",
            descriptionAr = "القاهرة — أذان قاهري عريق من كبار القراء",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Abul_Ainain_Shuaisha_-_Cairo_%28%D8%A3%D8%A8%D9%88_%D8%A7%D9%84%D8%B9%D9%8A%D9%86%D9%8A%D9%86_%D8%B4%D8%B9%D9%8A%D8%B4%D8%B9_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3"
        ),
        MuezzinVoice(
            id = "naqshbandi_adhan",
            nameAr = "الشيخ سيد النقشبندي (مصر)",
            descriptionAr = "القاهرة — أذان روحاني عريق",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Sheikh_Al_Naqshbandi_%28%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%89%29.mp3"
        ),
        MuezzinVoice(
            id = "toubar_adhan",
            nameAr = "الشيخ نصر الدين طوبار (مصر)",
            descriptionAr = "أذان مصري مؤثر بصوت خاشع",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Nasreddine_Toubar_%28%D9%86%D8%B5%D8%B1_%D8%A7%D9%84%D8%AF%D9%8A%D9%86_%D8%B7%D9%88%D8%A8%D8%A7%D8%B1%29.mp3"
        ),
        MuezzinVoice(
            id = "tawakh_adhan",
            nameAr = "الشيخ محمود الطوخي (مسجد الرفاعي)",
            descriptionAr = "القاهرة — أذان مسجد الرفاعي التاريخي",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mahmud_Al_Tawakh_2_-_Masjid_Al_Rifai_Cairo_%28%D9%85%D8%AD%D9%85%D9%88%D8%AF_%D8%A7%D9%84%D8%B7%D9%88%D8%A7%D8%AE_-_%D9%85%D8%B3%D8%AC%D8%AF_%D8%A7%D9%84%D8%B1%D9%81%D8%A7%D8%B9%D9%8A_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3"
        ),
        MuezzinVoice(
            id = "qatami_adhan",
            nameAr = "ناصر القطامي (الرياض)",
            descriptionAr = "أذان جامع القاضي بالرياض — جودة عالية",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Nasser_Al_Qatami_-_HQ_%28%D9%86%D8%A7%D8%B5%D8%B1_%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A%29.mp3"
        ),
        MuezzinVoice(
            id = "dosari_adhan",
            nameAr = "ياسر الدوسري (الحرم المكي)",
            descriptionAr = "أذان مؤثر — المسجد الحرام",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Yasser_Al-Dosari_-_Saudi_Arabia_%28%D9%8A%D8%A7%D8%B3%D8%B1_%D8%A7%D9%84%D8%AF%D9%88%D8%B3%D8%B1%D9%8A_-_%D8%A7%D9%84%D9%85%D9%85%D9%84%D9%83%D8%A9_%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9_%D8%A7%D9%84%D8%B3%D8%B9%D9%88%D8%AF%D9%8A%D8%A9%29.mp3"
        ),
        MuezzinVoice(
            id = "daghriri_adhan",
            nameAr = "حمد الدغريري (جدة)",
            descriptionAr = "أذان شجي بصوت عذب — جودة عالية",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Hamad_Al_Daghriri_-_HQ_%28%D8%AD%D9%85%D8%AF_%D8%A7%D9%84%D8%AF%D8%BA%D8%B1%D9%8A%D8%B1%D9%8A%29.mp3"
        ),
        MuezzinVoice(
            id = "kazabri_adhan",
            nameAr = "الشيخ عمر القزابري (المغرب)",
            descriptionAr = "الأذان المغربي الهادئ والوقور",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Omar_Al_Kazabri_%28%D8%B9%D9%85%D8%B1_%D8%A7%D9%84%D9%82%D8%B2%D8%A7%D8%A8%D8%B1%D9%8A%29.mp3"
        ),
        MuezzinVoice(
            id = "aqsa_adhan",
            nameAr = "الشيخ ناجي قزاز (المسجد الأقصى)",
            descriptionAr = "القدس الشريف — أذان المسجد الأقصى المبارك",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Najee_Qazaz_-_Al_Aqsa_Jerusalem_%28%D9%86%D8%A7%D8%AC%D9%8A_%D9%82%D8%B2%D8%A7%D8%B2_-_%D8%A7%D9%84%D9%85%D8%B3%D8%AC%D8%AF_%D8%A7%D9%84%D8%A3%D9%82%D8%B5%D9%89_%D8%A7%D9%84%D9%82%D8%AF%D8%B3%29.mp3"
        ),
        MuezzinVoice(
            id = "two_takbirs_short",
            nameAr = "التكبيرات",
            descriptionAr = "٤ تكبيرات (الله أكبر ٤ مرات — ٢١ ثانية)",
            audioUrl = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Ali_Ibn_Ahmad_Mala_1_-_Al_Haram_Al_Maki_%28%D8%B9%D9%84%D9%8A_%D8%A8%D9%86_%D8%A3%D8%AD%D9%85%D8%AF_%D9%85%D9%84%D8%A7_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3",
            isShortTakbirOnly = true
        )
    )

    private val legacyIdMap = mapOf(
        "azhar_muezzin" to "shuaisha_adhan",
        "hussein_muezzin" to "naqshbandi_adhan",
        "sayyida_muezzin" to "tawakh_adhan",
        "sayegh_adhan" to "kazabri_adhan"
    )

    fun findMuezzinById(id: String?): MuezzinVoice {
        val normalized = id?.let { legacyIdMap[it] ?: it }
        return muezzinVoices.firstOrNull { it.id == normalized } ?: muezzinVoices.first()
    }

    val cityPresets = listOf(
        CityLocationPreset("makkah", "مكة المكرمة", 21.4225, 39.8262),
        CityLocationPreset("madinah", "المدينة المنورة", 24.4672, 39.6112),
        CityLocationPreset("riyadh", "الرياض", 24.7136, 46.6753),
        CityLocationPreset("cairo", "القاهرة", 30.0444, 31.2357),
        CityLocationPreset("amman", "عمّان", 31.9539, 35.9106),
        CityLocationPreset("istanbul", "إسطنبول", 41.0082, 28.9784),
        CityLocationPreset("rabat", "الرباط", 34.0209, -6.8416)
    )
}
