package com.rafiq.quran.data.model

enum class RadioConnectionState(val titleAr: String) {
    IDLE("جاهز للتشغيل"),
    CONNECTED("متصل"),
    RECONNECTING("جاري إعادة الاتصال"),
    NO_INTERNET("لا يوجد إنترنت")
}

enum class OfflinePlayOrder(val titleAr: String) {
    SEQUENTIAL("بالترتيب"),
    SHUFFLE("عشوائي")
}

enum class RadioStationGroup(val titleAr: String) {
    ALL("الكل"),
    OFFICIAL("إذاعات رسمية"),
    RECITERS("أعلام القراء"),
    TAFSIR("التفسير والخشوع")
}

data class LiveRadioStation(
    val id: String,
    val nameAr: String,
    val categoryAr: String,
    val group: RadioStationGroup,
    val streamUrls: List<String>
) {
    fun getStreamUrlAt(attemptIndex: Int): String {
        return streamUrls[attemptIndex % streamUrls.size]
    }
}

data class OfflineRadioStation(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val tracks: List<DownloadedSurahFile>
)

object RadioCatalog {
    val liveStations = listOf(
        LiveRadioStation(
            id = "cairo_quran",
            nameAr = "إذاعة القرآن الكريم — القاهرة",
            categoryAr = "بث رسمي متواصل وبرامج قرآنية",
            group = RadioStationGroup.OFFICIAL,
            streamUrls = listOf(
                "https://stream.radiojar.com/8s5u5tpdtwzuv",
                "https://n0e.radiojar.com/8s5u5tpdtwzuv",
                "https://qurango.net/radio/mix"
            )
        ),
        LiveRadioStation(
            id = "saudi_quran",
            nameAr = "إذاعة القرآن الكريم — السعودية",
            categoryAr = "البث الرسمي من المملكة العربية السعودية",
            group = RadioStationGroup.OFFICIAL,
            streamUrls = listOf(
                "https://stream.radiojar.com/4wqre23fytzuv",
                "https://stream.radiojar.com/0tpy1h0kxtzuv",
                "https://qurango.net/radio/saud_alshuraim"
            )
        ),
        LiveRadioStation(
            id = "makkah_haram",
            nameAr = "إذاعة الحرم المكي الشريف",
            categoryAr = "تلاوات أئمة المسجد الحرام على مدار الساعة",
            group = RadioStationGroup.OFFICIAL,
            streamUrls = listOf(
                "https://qurango.net/radio/abdullah_aljohany",
                "https://qurango.net/radio/saud_alshuraim",
                "https://backup.qurango.net/radio/abdullah_aljohany"
            )
        ),
        LiveRadioStation(
            id = "madinah_haram",
            nameAr = "إذاعة المسجد النبوي الشريف",
            categoryAr = "تلاوات أئمة المسجد النبوي",
            group = RadioStationGroup.OFFICIAL,
            streamUrls = listOf(
                "https://qurango.net/radio/ali_alhuthaifi",
                "https://qurango.net/radio/abdulmohsen_alqasim",
                "https://backup.qurango.net/radio/abdulmohsen_alqasim"
            )
        ),
        LiveRadioStation(
            id = "alafasy_radio",
            nameAr = "إذاعة الشيخ مشاري العفاسي",
            categoryAr = "تلاوات متواصلة برواية حفص",
            group = RadioStationGroup.RECITERS,
            streamUrls = listOf(
                "https://qurango.net/radio/mishary_alafasi"
            )
        ),
        LiveRadioStation(
            id = "abdulbasit_radio",
            nameAr = "إذاعة الشيخ عبد الباسط عبد الصمد",
            categoryAr = "المصحف المجود والمرتل",
            group = RadioStationGroup.RECITERS,
            streamUrls = listOf(
                "https://qurango.net/radio/abdulbasit_abdulsamad_mojawwad",
                "https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad"
            )
        ),
        LiveRadioStation(
            id = "minshawi_radio",
            nameAr = "إذاعة الشيخ محمد صديق المنشاوي",
            categoryAr = "تلاوات خاشعة ومجودة",
            group = RadioStationGroup.RECITERS,
            streamUrls = listOf(
                "https://qurango.net/radio/mohammed_siddiq_alminshawi",
                "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi"
            )
        ),
        LiveRadioStation(
            id = "husary_radio",
            nameAr = "إذاعة الشيخ محمود خليل الحصري",
            categoryAr = "تلاوات تعليمية متقنة",
            group = RadioStationGroup.RECITERS,
            streamUrls = listOf(
                "https://qurango.net/radio/mahmoud_khalil_alhussary",
                "https://backup.qurango.net/radio/mahmoud_khalil_alhussary"
            )
        ),
        LiveRadioStation(
            id = "maher_radio",
            nameAr = "إذاعة الشيخ ماهر المعيقلي",
            categoryAr = "تلاوات الحرم المكي",
            group = RadioStationGroup.RECITERS,
            streamUrls = listOf(
                "https://qurango.net/radio/maher",
                "https://backup.qurango.net/radio/maher"
            )
        ),
        LiveRadioStation(
            id = "sudais_radio",
            nameAr = "إذاعة الشيخ عبد الرحمن السديس",
            categoryAr = "تلاوات مختارة على مدار الساعة",
            group = RadioStationGroup.RECITERS,
            streamUrls = listOf(
                "https://qurango.net/radio/abdulrahman_alsudaes"
            )
        ),
        LiveRadioStation(
            id = "dosari_radio",
            nameAr = "إذاعة الشيخ ياسر الدوسري",
            categoryAr = "تلاوات مؤثرة متواصلة",
            group = RadioStationGroup.RECITERS,
            streamUrls = listOf(
                "https://qurango.net/radio/yasser_aldosari"
            )
        ),
        LiveRadioStation(
            id = "qatami_radio",
            nameAr = "إذاعة الشيخ ناصر القطامي",
            categoryAr = "تلاوات هادئة ومرتلة",
            group = RadioStationGroup.RECITERS,
            streamUrls = listOf(
                "https://qurango.net/radio/nasser_alqatami",
                "https://backup.qurango.net/radio/nasser_alqatami"
            )
        ),
        LiveRadioStation(
            id = "tafsir_radio",
            nameAr = "إذاعة التفسير المختصر للقرآن",
            categoryAr = "تلاوة الآيات مع بيان معانيها",
            group = RadioStationGroup.TAFSIR,
            streamUrls = listOf(
                "https://qurango.net/radio/tafseer",
                "https://backup.qurango.net/radio/mukhtasartafsir"
            )
        ),
        LiveRadioStation(
            id = "sakinah_radio",
            nameAr = "إذاعة تلاوات الخشوع والسكينة",
            categoryAr = "تلاوات قصيرة مختارة للتدبر",
            group = RadioStationGroup.TAFSIR,
            streamUrls = listOf(
                "https://qurango.net/radio/sakeenah",
                "https://qurango.net/radio/mix",
                "https://backup.qurango.net/radio/sakeenah"
            )
        )
    )
}
