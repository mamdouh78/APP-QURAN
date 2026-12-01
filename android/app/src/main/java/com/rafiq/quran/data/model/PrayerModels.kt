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
            nameAr = "الشيخ علي أحمد ملا",
            descriptionAr = "مؤذن المسجد الحرام بمكة المكرمة",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3"
        ),
        MuezzinVoice(
            id = "madinah_bukhari",
            nameAr = "الشيخ عصام بخاري",
            descriptionAr = "أذان المسجد النبوي الشريف",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan5.mp3"
        ),
        MuezzinVoice(
            id = "makkah_hadrawi",
            nameAr = "الشيخ فاروق حضراوي",
            descriptionAr = "مؤذن الحرم المكي — مقام الحجاز",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan6.mp3"
        ),
        MuezzinVoice(
            id = "makkah_feeda",
            nameAr = "الشيخ نايف فيدة",
            descriptionAr = "مؤذن المسجد الحرام — أداء خاشع",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan7.mp3"
        ),
        MuezzinVoice(
            id = "makkah_maroof",
            nameAr = "الشيخ محمد سراج معروف",
            descriptionAr = "أذان مكة الكلاسيكي الأصيل",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan8.mp3"
        ),
        MuezzinVoice(
            id = "alafasy_adhan",
            nameAr = "مشاري راشد العفاسي",
            descriptionAr = "أذان هادئ وعذب — الكويت",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3"
        ),
        MuezzinVoice(
            id = "abdulbasit_adhan",
            nameAr = "عبد الباسط عبد الصمد",
            descriptionAr = "الأذان المصري الكلاسيكي الخاشع",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan3.mp3"
        ),
        MuezzinVoice(
            id = "refaat_adhan",
            nameAr = "الشيخ محمد رفعت",
            descriptionAr = "الأذان المصري العريق — مدرسة التلاوة",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan9.mp3"
        ),
        MuezzinVoice(
            id = "mustafa_ismail_adhan",
            nameAr = "الشيخ مصطفى إسماعيل",
            descriptionAr = "أذان بمقام الصبا والحجاز",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan10.mp3"
        ),
        MuezzinVoice(
            id = "bannaa_adhan",
            nameAr = "الشيخ محمود علي البناء",
            descriptionAr = "الأذان المصري الندي الخاشع",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan3.mp3"
        ),
        MuezzinVoice(
            id = "minshawi_adhan",
            nameAr = "الشيخ محمد صديق المنشاوي",
            descriptionAr = "أذان بصوت الشيخ المنشاوي العذب",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan9.mp3"
        ),
        MuezzinVoice(
            id = "azhar_muezzin",
            nameAr = "مؤذن جامع الأزهر الشريف",
            descriptionAr = "القاهرة — الأذان الأزهري التاريخي",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan10.mp3"
        ),
        MuezzinVoice(
            id = "hussein_muezzin",
            nameAr = "مؤذن مسجد الإمام الحسين",
            descriptionAr = "القاهرة — أداء روحاني عريق",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan8.mp3"
        ),
        MuezzinVoice(
            id = "sayyida_muezzin",
            nameAr = "مؤذن مسجد السيدة زينب",
            descriptionAr = "القاهرة — نفحات مصرية أصيلة",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan6.mp3"
        ),
        MuezzinVoice(
            id = "qatami_adhan",
            nameAr = "ناصر القطامي",
            descriptionAr = "أذان جامع القاضي — الرياض",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan4.mp3"
        ),
        MuezzinVoice(
            id = "dosari_adhan",
            nameAr = "ياسر الدوسري",
            descriptionAr = "أذان مؤثر — المسجد الحرام",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan11.mp3"
        ),
        MuezzinVoice(
            id = "daghriri_adhan",
            nameAr = "حمد الدغريري",
            descriptionAr = "أذان شجي بصوت عذب",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan12.mp3"
        ),
        MuezzinVoice(
            id = "sayegh_adhan",
            nameAr = "توفيق الصائغ",
            descriptionAr = "أذان الحرم — جدة",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan13.mp3"
        ),
        MuezzinVoice(
            id = "aqsa_adhan",
            nameAr = "أذان المسجد الأقصى المبارك",
            descriptionAr = "القدس الشريف — أداء تقليدي",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan14.mp3"
        ),
        MuezzinVoice(
            id = "two_takbirs_short",
            nameAr = "أذان مختصر (تكبيرتين فقط)",
            descriptionAr = "الله أكبر، الله أكبر",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3",
            isShortTakbirOnly = true
        )
    )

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
