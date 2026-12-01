package com.rafiq.quran.data.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoAreaOption(
    val id: String,
    val countryAr: String,
    val governorateAr: String,
    val areaAr: String,
    val latitude: Double,
    val longitude: Double,
    val recommendedMethod: CalculationMethod
) {
    val fullDisplayNameAr: String
        get() = if (areaAr == governorateAr) {
            "$areaAr، $countryAr"
        } else {
            "$areaAr، $governorateAr، $countryAr"
        }
}

object GeoLocationDirectory {

    val areas: List<GeoAreaOption> = listOf(
        // ==================== مصر (كل المحافظات وأهم المناطق) ====================
        GeoAreaOption("eg_cairo_downtown", "مصر", "القاهرة", "وسط البلد", 30.0444, 31.2357, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_cairo_nasr", "مصر", "القاهرة", "مدينة نصر", 30.0511, 31.3656, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_cairo_maadi", "مصر", "القاهرة", "المعادي", 29.9602, 31.2569, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_cairo_heliopolis", "مصر", "القاهرة", "مصر الجديدة", 30.0866, 31.3225, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_cairo_tagamoa", "مصر", "القاهرة", "التجمع الخامس", 30.0074, 31.4913, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_cairo_helwan", "مصر", "القاهرة", "حلوان", 29.8403, 31.3342, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_cairo_shubra", "مصر", "القاهرة", "شبرا", 30.0725, 31.2449, CalculationMethod.EGYPTIAN),

        GeoAreaOption("eg_giza_dokki", "مصر", "الجيزة", "الدقي والمهندسين", 30.0385, 31.2119, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_giza_haram", "مصر", "الجيزة", "الهرم وفيصل", 29.9949, 31.1583, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_giza_october", "مصر", "الجيزة", "6 أكتوبر", 29.9285, 30.9188, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_giza_zayed", "مصر", "الجيزة", "الشيخ زايد", 30.0440, 30.9765, CalculationMethod.EGYPTIAN),

        GeoAreaOption("eg_alex_center", "مصر", "الإسكندرية", "محطة الرمل", 31.2001, 29.9187, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_alex_smouha", "مصر", "الإسكندرية", "سموحة وسيدي جابر", 31.2156, 29.9467, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_alex_agami", "مصر", "الإسكندرية", "العجمي", 31.0956, 29.7601, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_alex_borg", "مصر", "الإسكندرية", "برج العرب", 30.8920, 29.5467, CalculationMethod.EGYPTIAN),

        GeoAreaOption("eg_qalyubia_banha", "مصر", "القليوبية", "بنها", 30.4660, 31.1848, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_qalyubia_shubra", "مصر", "القليوبية", "شبرا الخيمة", 30.1286, 31.2422, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_dakahlia_mansoura", "مصر", "الدقهلية", "المنصورة", 31.0409, 31.3785, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_dakahlia_mitghamr", "مصر", "الدقهلية", "ميت غمر", 30.7167, 31.2586, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_sharqia_zagazig", "مصر", "الشرقية", "الزقازيق", 30.5877, 31.5020, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_sharqia_tenth", "مصر", "الشرقية", "العاشر من رمضان", 30.2965, 31.7410, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_gharbia_tanta", "مصر", "الغربية", "طنطا", 30.7865, 31.0004, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_gharbia_mahalla", "مصر", "الغربية", "المحلة الكبرى", 30.9706, 31.1669, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_monufia_shibin", "مصر", "المنوفية", "شبين الكوم", 30.5503, 31.0106, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_monufia_sadat", "مصر", "المنوفية", "مدينة السادات", 30.3612, 30.5250, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_beheira_damanhur", "مصر", "البحيرة", "دمنهور", 31.0341, 30.4682, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_beheira_kafr", "مصر", "البحيرة", "كفر الدوار", 31.1338, 30.1297, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_kafrelsheikh_city", "مصر", "كفر الشيخ", "كفر الشيخ", 31.1107, 30.9388, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_kafrelsheikh_desouk", "مصر", "كفر الشيخ", "دسوق", 31.1326, 30.6479, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_damietta_city", "مصر", "دمياط", "دمياط", 31.4175, 31.8144, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_damietta_ras", "مصر", "دمياط", "رأس البر", 31.5150, 31.8389, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_portsaid_city", "مصر", "بورسعيد", "حي الشرق والمناخ", 31.2653, 32.3019, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_ismailia_city", "مصر", "الإسماعيلية", "الإسماعيلية", 30.5965, 32.2715, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_suez_city", "مصر", "السويس", "السويس", 29.9668, 32.5498, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_nsinai_arish", "مصر", "شمال سيناء", "العريش", 31.1316, 33.7984, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_ssinai_sharm", "مصر", "جنوب سيناء", "شرم الشيخ", 27.9158, 34.3300, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_ssinai_tur", "مصر", "جنوب سيناء", "الطور", 28.2417, 33.6222, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_redsea_hurghada", "مصر", "البحر الأحمر", "الغردقة", 27.2579, 33.8116, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_matrouh_marsa", "مصر", "مطروح", "مرسى مطروح", 31.3543, 27.2373, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_fayoum_city", "مصر", "الفيوم", "الفيوم", 29.3084, 30.8428, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_benisuef_city", "مصر", "بني سويف", "بني سويف", 29.0661, 31.0994, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_minya_city", "مصر", "المنيا", "المنيا", 28.0871, 30.7618, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_asyut_city", "مصر", "أسيوط", "أسيوط", 27.1783, 31.1859, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_sohag_city", "مصر", "سوهاج", "سوهاج", 26.5569, 31.6948, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_qena_city", "مصر", "قنا", "قنا", 26.1551, 32.7160, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_luxor_city", "مصر", "الأقصر", "الأقصر", 25.6872, 32.6396, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_aswan_city", "مصر", "أسوان", "أسوان", 24.0889, 32.8998, CalculationMethod.EGYPTIAN),
        GeoAreaOption("eg_newvalley_kharga", "مصر", "الوادي الجديد", "الخارجة", 25.4390, 30.5586, CalculationMethod.EGYPTIAN),

        // ==================== السعودية ====================
        GeoAreaOption("sa_makkah_haram", "السعودية", "منطقة مكة المكرمة", "مكة المكرمة (الحرم)", 21.4225, 39.8262, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_makkah_jeddah", "السعودية", "منطقة مكة المكرمة", "جدة", 21.4858, 39.1925, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_makkah_taif", "السعودية", "منطقة مكة المكرمة", "الطائف", 21.2703, 40.4158, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_madinah_haram", "السعودية", "منطقة المدينة المنورة", "المدينة المنورة", 24.4672, 39.6112, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_madinah_yanbu", "السعودية", "منطقة المدينة المنورة", "ينبع", 24.0232, 38.1900, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_riyadh_center", "السعودية", "منطقة الرياض", "الرياض", 24.7136, 46.6753, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_riyadh_kharj", "السعودية", "منطقة الرياض", "الخرج", 24.1554, 47.3346, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_eastern_dammam", "السعودية", "المنطقة الشرقية", "الدمام", 26.4207, 50.0888, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_eastern_khobar", "السعودية", "المنطقة الشرقية", "الخبر", 26.2172, 50.1971, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_eastern_ahsa", "السعودية", "المنطقة الشرقية", "الأحساء (الهفوف)", 25.3833, 49.5867, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_asir_abha", "السعودية", "منطقة عسير", "أبها", 18.2164, 42.5053, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_qassim_buraidah", "السعودية", "منطقة القصيم", "بريدة", 26.3260, 43.9750, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_tabuk_city", "السعودية", "منطقة تبوك", "تبوك", 28.3835, 36.5662, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_hail_city", "السعودية", "منطقة حائل", "حائل", 27.5114, 41.7208, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("sa_jazan_city", "السعودية", "منطقة جازان", "جازان", 16.8894, 42.5706, CalculationMethod.UMM_AL_QURA),

        // ==================== الخليج العربي ====================
        GeoAreaOption("ae_dubai", "الإمارات", "دبي", "دبي", 25.2048, 55.2708, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("ae_abudhabi", "الإمارات", "أبوظبي", "أبوظبي", 24.4539, 54.3773, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("ae_sharjah", "الإمارات", "الشارقة", "الشارقة", 25.3463, 55.4209, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("ae_ain", "الإمارات", "أبوظبي", "العين", 24.1302, 55.8023, CalculationMethod.UMM_AL_QURA),

        GeoAreaOption("kw_capital", "الكويت", "العاصمة", "مدينة الكويت", 29.3759, 47.9774, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("kw_hawalli", "الكويت", "حولي", "السالمية وحولي", 29.3328, 48.0286, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("qa_doha", "قطر", "الدوحة", "الدوحة", 25.2854, 51.5310, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("bh_manama", "البحرين", "العاصمة", "المنامة", 26.2285, 50.5860, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("om_muscat", "عُمان", "مسقط", "مسقط", 23.5880, 58.3829, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("om_salalah", "عُمان", "ظفار", "صلالة", 17.0151, 54.0924, CalculationMethod.UMM_AL_QURA),

        // ==================== بلاد الشام والعراق واليمن ====================
        GeoAreaOption("jo_amman", "الأردن", "العاصمة عمّان", "عمّان", 31.9539, 35.9106, CalculationMethod.MWL),
        GeoAreaOption("jo_irbid", "الأردن", "إربد", "إربد", 32.5568, 35.8469, CalculationMethod.MWL),
        GeoAreaOption("jo_zarqa", "الأردن", "الزرقاء", "الزرقاء", 32.0728, 36.0880, CalculationMethod.MWL),
        GeoAreaOption("ps_jerusalem", "فلسطين", "القدس", "القدس الشريف", 31.7683, 35.2137, CalculationMethod.MWL),
        GeoAreaOption("ps_gaza", "فلسطين", "غزة", "غزة", 31.5017, 34.4668, CalculationMethod.MWL),
        GeoAreaOption("ps_ramallah", "فلسطين", "رام الله والبيرة", "رام الله", 31.9038, 35.2034, CalculationMethod.MWL),
        GeoAreaOption("iq_baghdad", "العراق", "بغداد", "بغداد", 33.3152, 44.3661, CalculationMethod.MWL),
        GeoAreaOption("iq_basra", "العراق", "البصرة", "البصرة", 30.5085, 47.7804, CalculationMethod.MWL),
        GeoAreaOption("iq_erbil", "العراق", "أربيل", "أربيل", 36.1911, 44.0092, CalculationMethod.MWL),
        GeoAreaOption("sy_damascus", "سوريا", "دمشق", "دمشق", 33.5138, 36.2765, CalculationMethod.MWL),
        GeoAreaOption("sy_aleppo", "سوريا", "حلب", "حلب", 36.2021, 37.1343, CalculationMethod.MWL),
        GeoAreaOption("lb_beirut", "لبنان", "بيروت", "بيروت", 33.8938, 35.5018, CalculationMethod.MWL),
        GeoAreaOption("ye_sanaa", "اليمن", "أمانة العاصمة", "صنعاء", 15.3694, 44.1910, CalculationMethod.UMM_AL_QURA),
        GeoAreaOption("ye_aden", "اليمن", "عدن", "عدن", 12.7855, 45.0187, CalculationMethod.UMM_AL_QURA),

        // ==================== المغرب العربي والسودان ====================
        GeoAreaOption("ma_rabat", "المغرب", "الرباط سلا القنيطرة", "الرباط", 34.0209, -6.8416, CalculationMethod.MWL),
        GeoAreaOption("ma_casablanca", "المغرب", "الدار البيضاء سطات", "الدار البيضاء", 33.5731, -7.5898, CalculationMethod.MWL),
        GeoAreaOption("ma_fes", "المغرب", "فاس مكناس", "فاس", 34.0181, -5.0078, CalculationMethod.MWL),
        GeoAreaOption("ma_marrakesh", "المغرب", "مراكش آسفي", "مراكش", 31.6295, -7.9811, CalculationMethod.MWL),
        GeoAreaOption("dz_algiers", "الجزائر", "الجزائر", "الجزائر العاصمة", 36.7538, 3.0588, CalculationMethod.MWL),
        GeoAreaOption("dz_oran", "الجزائر", "وهران", "وهران", 35.6971, -0.6308, CalculationMethod.MWL),
        GeoAreaOption("tn_tunis", "تونس", "تونس", "تونس العاصمة", 36.8065, 10.1815, CalculationMethod.MWL),
        GeoAreaOption("tn_sfax", "تونس", "صفاقس", "صفاقس", 34.7406, 10.7603, CalculationMethod.MWL),
        GeoAreaOption("ly_tripoli", "ليبيا", "طرابلس", "طرابلس", 32.8872, 13.1913, CalculationMethod.EGYPTIAN),
        GeoAreaOption("ly_benghazi", "ليبيا", "بنغازي", "بنغازي", 32.1194, 20.0868, CalculationMethod.EGYPTIAN),
        GeoAreaOption("sd_khartoum", "السودان", "الخرطوم", "الخرطوم", 15.5007, 32.5599, CalculationMethod.EGYPTIAN),

        // ==================== دول إسلامية وعالمية ====================
        GeoAreaOption("tr_istanbul", "تركيا", "إسطنبول", "الفاتح والسلطان أحمد", 41.0082, 28.9784, CalculationMethod.MWL),
        GeoAreaOption("tr_ankara", "تركيا", "أنقرة", "أنقرة", 39.9334, 32.8597, CalculationMethod.MWL),
        GeoAreaOption("my_kl", "ماليزيا", "كوالالمبور", "كوالالمبور", 3.1390, 101.6869, CalculationMethod.MWL),
        GeoAreaOption("id_jakarta", "إندونيسيا", "جاكرتا", "جاكرتا", -6.2088, 106.8456, CalculationMethod.MWL),
        GeoAreaOption("gb_london", "بريطانيا", "لندن الكبرى", "لندن", 51.5072, -0.1276, CalculationMethod.MWL),
        GeoAreaOption("fr_paris", "فرنسا", "إيل دو فرانس", "باريس", 48.8566, 2.3522, CalculationMethod.MWL),
        GeoAreaOption("de_berlin", "ألمانيا", "برلين", "برلين", 52.5200, 13.4050, CalculationMethod.MWL),
        GeoAreaOption("us_ny", "الولايات المتحدة", "نيويورك", "نيويورك", 40.7128, -74.0060, CalculationMethod.ISNA),
        GeoAreaOption("ca_toronto", "كندا", "أونتاريو", "تورونتو", 43.6532, -79.3832, CalculationMethod.ISNA)
    )

    fun countries(): List<String> = areas.map { it.countryAr }.distinct()

    fun governoratesFor(countryAr: String): List<String> =
        areas.filter { it.countryAr == countryAr }.map { it.governorateAr }.distinct()

    fun areasFor(countryAr: String, governorateAr: String): List<GeoAreaOption> =
        areas.filter { it.countryAr == countryAr && it.governorateAr == governorateAr }

    fun search(query: String): List<GeoAreaOption> {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) return emptyList()
        return areas.filter {
            it.areaAr.lowercase().contains(clean) ||
                it.governorateAr.lowercase().contains(clean) ||
                it.countryAr.lowercase().contains(clean)
        }.take(20)
    }

    fun nearestArea(latitude: Double, longitude: Double): GeoAreaOption {
        return areas.minBy { option ->
            haversineKm(latitude, longitude, option.latitude, option.longitude)
        }
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
