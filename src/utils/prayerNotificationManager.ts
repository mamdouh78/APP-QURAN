/**
 * مدير حساب مواقيت الصلاة الفلكي والإشعار الدائم ومنبه الأذان على الموبايل والمتصفح
 * يدعم تخصيص صوت مؤذن مستقل لكل صلاة، وتحديد الموقع عبر GPS أو اختيار البلد/المحافظة/المنطقة.
 */

export type PrayerId = 'fajr' | 'sunrise' | 'dhuhr' | 'asr' | 'maghrib' | 'isha';
export type AdhanPrayerId = 'fajr' | 'dhuhr' | 'asr' | 'maghrib' | 'isha';
export type CalcMethodId = 'UMM_AL_QURA' | 'MWL' | 'EGYPTIAN' | 'ISNA';

export type PrayerMuezzinMap = Record<AdhanPrayerId, string>;
export type PrayerOffsetsMap = Record<AdhanPrayerId, number>;
export type PrayerEnabledMap = Record<AdhanPrayerId, boolean>;

export interface PrayerInfo {
  id: PrayerId;
  nameAr: string;
  timeHm: string;
  isNext: boolean;
  timeEpochMs: number;
}

export interface NextPrayerStatus {
  currentPrayer: PrayerInfo;
  nextPrayer: PrayerInfo;
  dailyTimes: PrayerInfo[];
  secondsLeft: number;
  formattedCountdown: string;
  nextPrayerTimeText: string;
  cityNameAr: string;
  locationFullLabelAr: string;
  progressPercent: number;
}

export interface GeoLocationEntry {
  id: string;
  countryAr: string;
  governorateAr: string;
  areaAr: string;
  lat: number;
  lng: number;
  tzOffsetHours: number;
  recommendedMethod: CalcMethodId;
}

export interface MuezzinVoice {
  id: string;
  name: string;
  desc: string;
  audioUrl: string;
}

export interface SavedPrayerPrefs {
  cityId: string;
  locationMode: 'gps' | 'manual';
  countryNameAr: string;
  governorateNameAr: string;
  areaNameAr: string;
  lat: number;
  lng: number;
  tzOffsetHours: number;
  calcMethod: CalcMethodId;
  dhuhrOffset: number;
  manualOffsets: PrayerOffsetsMap;
  muezzinId: string;
  prayerMuezzinIds: PrayerMuezzinMap;
  enabledPrayers: PrayerEnabledMap;
}

export const ADHAN_STORAGE_KEYS = {
  CITY_ID: 'rafiq_prayer_city_id',
  DHUHR_OFFSET: 'rafiq_prayer_dhuhr_offset',
  MUEZZIN_ID: 'rafiq_prayer_muezzin_id',
  PRAYER_MUEZZIN_MAP: 'rafiq_prayer_muezzin_map',
  MANUAL_OFFSETS_MAP: 'rafiq_prayer_manual_offsets_map',
  ENABLED_PRAYERS_MAP: 'rafiq_prayer_enabled_map',
  LOCATION_MODE: 'rafiq_prayer_location_mode',
  COUNTRY_NAME: 'rafiq_prayer_country_name',
  GOVERNORATE_NAME: 'rafiq_prayer_governorate_name',
  AREA_NAME: 'rafiq_prayer_area_name',
  LAT: 'rafiq_prayer_lat',
  LNG: 'rafiq_prayer_lng',
  TZ_OFFSET: 'rafiq_prayer_tz_offset',
  CALC_METHOD: 'rafiq_prayer_calc_method',
  SHORT_TAKBIRS: 'rafiq_prayer_short_takbirs',
  FLIP_TO_SILENCE: 'rafiq_prayer_flip_to_silence',
  FLASH_WITH_ADHAN: 'rafiq_prayer_flash_with_adhan',
  VIBRATE_WITH_ADHAN: 'rafiq_prayer_vibrate_with_adhan',
  LAST_FIRED_EPOCH: 'rafiq_last_fired_adhan_epoch',
} as const;

export const CALCULATION_METHODS: Array<{
  id: CalcMethodId;
  titleAr: string;
  fajrAngle: number;
  ishaAngle: number | null;
  ishaFixedMinAfterMaghrib: number | null;
}> = [
  { id: 'UMM_AL_QURA', titleAr: 'أم القرى (مكة)', fajrAngle: 18.5, ishaAngle: null, ishaFixedMinAfterMaghrib: 90 },
  { id: 'MWL', titleAr: 'رابطة العالم الإسلامي', fajrAngle: 18.0, ishaAngle: 17.0, ishaFixedMinAfterMaghrib: null },
  { id: 'EGYPTIAN', titleAr: 'الهيئة المصرية العامة', fajrAngle: 19.5, ishaAngle: 17.5, ishaFixedMinAfterMaghrib: null },
  { id: 'ISNA', titleAr: 'أمريكا الشمالية (ISNA)', fajrAngle: 15.0, ishaAngle: 15.0, ishaFixedMinAfterMaghrib: null },
];

export const LOCAL_FALLBACK_ADHAN_URL = '/audio/adhan_makkah.mp3';

export const MUEZZINS: MuezzinVoice[] = [
  { id: 'makkah_mulla', name: 'الشيخ علي أحمد ملا (الحرم المكي)', desc: 'مؤذن المسجد الحرام بمكة المكرمة', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Ali_Ibn_Ahmad_Mala_1_-_Al_Haram_Al_Maki_%28%D8%B9%D9%84%D9%8A_%D8%A8%D9%86_%D8%A3%D8%AD%D9%85%D8%AF_%D9%85%D9%84%D8%A7_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3' },
  { id: 'madinah_bukhari', name: 'الشيخ منصور الزهراني (الحرم النبوي)', desc: 'أذان عذب على طريقة الحرم المدني', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mansur_Al_Zahrane_-_HQ_%28%D9%85%D9%86%D8%B5%D9%88%D8%B1_%D8%A7%D9%84%D8%B2%D9%87%D8%B1%D8%A7%D9%86%D9%8A%29.mp3' },
  { id: 'makkah_hadrawi', name: 'الشيخ فاروق حضراوي (الحرم المكي)', desc: 'مؤذن الحرم المكي — مقام الحجاز الأصيل', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Faruq_Abdul_Rahman_Hadrawe_-_Al_Haram_Al_Maki_%28%D9%81%D8%A7%D8%B1%D9%88%D9%82_%D8%B9%D8%A8%D8%AF%D8%A7%D9%84%D8%B1%D8%AD%D9%85%D9%86_%D8%AD%D8%B6%D8%B1%D8%A7%D9%88%D9%8A_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3' },
  { id: 'makkah_feeda', name: 'الشيخ نايف فيدة (الحرم المكي)', desc: 'أداء خاشع من المسجد الحرام بمكة', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Nayf_Fedah_-_Al_Haram_Al_Maki_%28%D9%86%D8%A7%D9%8A%D9%81_%D9%81%D8%AF%D8%A7%D8%AD_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3' },
  { id: 'makkah_maroof', name: 'الشيخ علي أحمد ملا (مكة الكلاسيكي)', desc: 'التسجيل المكي النقي — جودة عالية', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Ali_Ibn_Ahmad_Mala_-_HQ_%28%D8%B9%D9%84%D9%8A_%D8%A8%D9%86_%D8%A3%D8%AD%D9%85%D8%AF_%D9%85%D9%84%D8%A7%29.mp3' },
  { id: 'alafasy', name: 'مشاري راشد العفاسي (الكويت)', desc: 'أذان هادئ وعذب — جودة عالية', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mishary_Al_Afasy_-_HQ_%28%D9%85%D8%B4%D8%A7%D8%B1%D9%8A_%D8%A7%D9%84%D8%B9%D9%81%D8%A7%D8%B3%D9%8A%29.mp3' },
  { id: 'alafasy_fajr', name: 'مشاري راشد العفاسي (أذان الفجر)', desc: 'أذان الفجر الندي — الكويت', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mishary_Rashid_Alafasy_3_-_Fajr_Kuwait_%28%D9%85%D8%B4%D8%A7%D8%B1%D9%8A_%D8%B1%D8%A7%D8%B4%D8%AF_%D8%A7%D9%84%D8%B9%D9%81%D8%A7%D8%B3%D9%8A_-_%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D9%83%D9%88%D9%8A%D8%AA%29.mp3' },
  { id: 'abdulbasit', name: 'عبد الباسط عبد الصمد (مصر)', desc: 'الأذان المصري الكلاسيكي الخاشع', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Abdulbasit_Abdusamad_1_-_Egypt_%28%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%A8%D8%A7%D8%B3%D8%B7_%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%B5%D9%85%D8%AF_-_%D9%85%D8%B5%D8%B1%29.mp3' },
  { id: 'refaat', name: 'الشيخ محمد رفعت (القاهرة)', desc: 'الأذان المصري العريق بصوت القيثارة', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Muhammad_Refaat_-_Cairo_%28%D9%85%D8%AD%D9%85%D8%AF_%D8%B1%D9%81%D8%B9%D8%AA_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3' },
  { id: 'mustafa_ismail', name: 'الشيخ مصطفى إسماعيل (مصر)', desc: 'أذان مصري بمقام الصبا والحجاز', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mustafa_Ismail_-_Egypt_%28%D9%85%D8%B5%D8%B7%D9%81%D9%89_%D8%A5%D8%B3%D9%85%D8%A7%D8%B9%D9%8A%D9%84_-_%D9%85%D8%B5%D8%B1%29.mp3' },
  { id: 'bannaa', name: 'الشيخ محمود علي البناء (القاهرة)', desc: 'الأذان المصري الندي الخاشع', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mahmoud_Ali_Al_Banna_-_Cairo_%28%D9%85%D8%AD%D9%85%D9%88%D8%AF_%D8%B9%D9%84%D9%8A_%D8%A7%D9%84%D8%A8%D9%86%D8%A7_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3' },
  { id: 'minshawi', name: 'الشيخ محمد صديق المنشاوي (مصر)', desc: 'أذان خاشع بصوت الشيخ المنشاوي', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mohamed_Siddiq_El-Minshawi_-_Egypt_1_%28%D9%85%D8%AD%D9%85%D8%AF_%D8%B5%D8%AF%D9%8A%D9%82_%D8%A7%D9%84%D9%85%D9%86%D8%B4%D8%A7%D9%88%D9%8A_-_%D9%85%D8%B5%D8%B1%29.mp3' },
  { id: 'hussary', name: 'الشيخ محمود خليل الحصري (القاهرة)', desc: 'أذان متقن رصين من مصر المحروسة', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mahmoud_Khalil_Al_Hussary_-_Cairo_%28%D9%85%D8%AD%D9%85%D9%88%D8%AF_%D8%AE%D9%84%D9%8A%D9%84_%D8%A7%D9%84%D8%AD%D8%B5%D8%B1%D9%8A_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3' },
  { id: 'shuaisha', name: 'الشيخ أبو العينين شعيشع (القاهرة)', desc: 'أذان قاهري عريق من كبار القراء', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Abul_Ainain_Shuaisha_-_Cairo_%28%D8%A3%D8%A8%D9%88_%D8%A7%D9%84%D8%B9%D9%8A%D9%86%D9%8A%D9%86_%D8%B4%D8%B9%D9%8A%D8%B4%D8%B9_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3' },
  { id: 'naqshbandi', name: 'الشيخ سيد النقشبندي (مصر)', desc: 'أذان روحاني من إذاعة القاهرة', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Sheikh_Al_Naqshbandi_%28%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%89%29.mp3' },
  { id: 'toubar', name: 'الشيخ نصر الدين طوبار (مصر)', desc: 'أذان مصري مؤثر بصوت خاشع', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Nasreddine_Toubar_%28%D9%86%D8%B5%D8%B1_%D8%A7%D9%84%D8%AF%D9%8A%D9%86_%D8%B7%D9%88%D8%A8%D8%A7%D8%B1%29.mp3' },
  { id: 'tawakh', name: 'الشيخ محمود الطوخي (مسجد الرفاعي)', desc: 'أذان القاهرة التاريخي من مسجد الرفاعي', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Mahmud_Al_Tawakh_2_-_Masjid_Al_Rifai_Cairo_%28%D9%85%D8%AD%D9%85%D9%88%D8%AF_%D8%A7%D9%84%D8%B7%D9%88%D8%A7%D8%AE_-_%D9%85%D8%B3%D8%AC%D8%AF_%D8%A7%D9%84%D8%B1%D9%81%D8%A7%D8%B9%D9%8A_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3' },
  { id: 'qatami', name: 'ناصر القطامي (الرياض)', desc: 'أذان جامع القاضي بالرياض — جودة عالية', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Nasser_Al_Qatami_-_HQ_%28%D9%86%D8%A7%D8%B5%D8%B1_%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A%29.mp3' },
  { id: 'dosari', name: 'ياسر الدوسري (الحرم المكي)', desc: 'أذان مؤثر وخاشع من المملكة العربية السعودية', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Yasser_Al-Dosari_-_Saudi_Arabia_%28%D9%8A%D8%A7%D8%B3%D8%B1_%D8%A7%D9%84%D8%AF%D9%88%D8%B3%D8%B1%D9%8A_-_%D8%A7%D9%84%D9%85%D9%85%D9%84%D9%83%D8%A9_%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9_%D8%A7%D9%84%D8%B3%D8%B9%D9%88%D8%AF%D9%8A%D8%A9%29.mp3' },
  { id: 'daghriri', name: 'حمد الدغريري (جدة)', desc: 'أذان شجي بصوت عذب — جودة عالية', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Hamad_Al_Daghriri_-_HQ_%28%D8%AD%D9%85%D8%AF_%D8%A7%D9%84%D8%AF%D8%BA%D8%B1%D9%8A%D8%B1%D9%8A%29.mp3' },
  { id: 'kazabri', name: 'الشيخ عمر القزابري (المغرب)', desc: 'الأذان المغربي الهادئ والوقور', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Omar_Al_Kazabri_%28%D8%B9%D9%85%D8%B1_%D8%A7%D9%84%D9%82%D8%B2%D8%A7%D8%A8%D8%B1%D9%8A%29.mp3' },
  { id: 'aqsa', name: 'الشيخ ناجي قزاز (المسجد الأقصى)', desc: 'القدس الشريف — أذان المسجد الأقصى المبارك', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Najee_Qazaz_-_Al_Aqsa_Jerusalem_%28%D9%86%D8%A7%D8%AC%D9%8A_%D9%82%D8%B2%D8%A7%D8%B2_-_%D8%A7%D9%84%D9%85%D8%B3%D8%AC%D8%AF_%D8%A7%D9%84%D8%A3%D9%82%D8%B5%D9%89_%D8%A7%D9%84%D9%82%D8%AF%D8%B3%29.mp3' },
  { id: 'short_takbir', name: 'التكبيرات', desc: '٤ تكبيرات (الله أكبر ٤ مرات — ٢١ ثانية)', audioUrl: 'https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@main/Ali_Ibn_Ahmad_Mala_1_-_Al_Haram_Al_Maki_%28%D8%B9%D9%84%D9%8A_%D8%A8%D9%86_%D8%A3%D8%AD%D9%85%D8%AF_%D9%85%D9%84%D8%A7_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3' },
];

const MUEZZIN_LEGACY_ID_MAP: Record<string, string> = {
  azhar: 'shuaisha',
  hussein: 'naqshbandi',
  sayyida: 'tawakh',
  sayegh: 'kazabri',
};

export function findMuezzinById(id: string | null | undefined): MuezzinVoice {
  if (!id) return MUEZZINS[0];
  const resolvedId = MUEZZIN_LEGACY_ID_MAP[id] ?? id;
  return MUEZZINS.find((m) => m.id === resolvedId) ?? MUEZZINS[0];
}

export const DEFAULT_PRAYER_MUEZZIN_MAP: PrayerMuezzinMap = {
  fajr: 'makkah_mulla',
  dhuhr: 'madinah_bukhari',
  asr: 'alafasy',
  maghrib: 'abdulbasit',
  isha: 'qatami',
};

export const DEFAULT_MANUAL_OFFSETS: PrayerOffsetsMap = {
  fajr: 0,
  dhuhr: 0,
  asr: 0,
  maghrib: 0,
  isha: 0,
};

export const DEFAULT_ENABLED_PRAYERS: PrayerEnabledMap = {
  fajr: true,
  dhuhr: true,
  asr: true,
  maghrib: true,
  isha: true,
};

export const GEO_DIRECTORY: GeoLocationEntry[] = [
  // مصر (كل المحافظات والمناطق الرئيسية)
  { id: 'eg_cairo_downtown', countryAr: 'مصر', governorateAr: 'القاهرة', areaAr: 'وسط البلد', lat: 30.0444, lng: 31.2357, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_cairo_nasr', countryAr: 'مصر', governorateAr: 'القاهرة', areaAr: 'مدينة نصر', lat: 30.0511, lng: 31.3656, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_cairo_maadi', countryAr: 'مصر', governorateAr: 'القاهرة', areaAr: 'المعادي', lat: 29.9602, lng: 31.2569, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_cairo_heliopolis', countryAr: 'مصر', governorateAr: 'القاهرة', areaAr: 'مصر الجديدة', lat: 30.0866, lng: 31.3225, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_cairo_tagamoa', countryAr: 'مصر', governorateAr: 'القاهرة', areaAr: 'التجمع الخامس', lat: 30.0074, lng: 31.4913, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_cairo_helwan', countryAr: 'مصر', governorateAr: 'القاهرة', areaAr: 'حلوان', lat: 29.8403, lng: 31.3342, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_cairo_shubra', countryAr: 'مصر', governorateAr: 'القاهرة', areaAr: 'شبرا', lat: 30.0725, lng: 31.2449, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },

  { id: 'eg_giza_dokki', countryAr: 'مصر', governorateAr: 'الجيزة', areaAr: 'الدقي والمهندسين', lat: 30.0385, lng: 31.2119, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_giza_haram', countryAr: 'مصر', governorateAr: 'الجيزة', areaAr: 'الهرم وفيصل', lat: 29.9949, lng: 31.1583, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_giza_october', countryAr: 'مصر', governorateAr: 'الجيزة', areaAr: '6 أكتوبر', lat: 29.9285, lng: 30.9188, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_giza_zayed', countryAr: 'مصر', governorateAr: 'الجيزة', areaAr: 'الشيخ زايد', lat: 30.0440, lng: 30.9765, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },

  { id: 'eg_alex_center', countryAr: 'مصر', governorateAr: 'الإسكندرية', areaAr: 'محطة الرمل', lat: 31.2001, lng: 29.9187, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_alex_smouha', countryAr: 'مصر', governorateAr: 'الإسكندرية', areaAr: 'سموحة وسيدي جابر', lat: 31.2156, lng: 29.9467, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_alex_agami', countryAr: 'مصر', governorateAr: 'الإسكندرية', areaAr: 'العجمي', lat: 31.0956, lng: 29.7601, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_qalyubia_banha', countryAr: 'مصر', governorateAr: 'القليوبية', areaAr: 'بنها', lat: 30.4660, lng: 31.1848, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_qalyubia_shubra', countryAr: 'مصر', governorateAr: 'القليوبية', areaAr: 'شبرا الخيمة', lat: 30.1286, lng: 31.2422, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_dakahlia_mansoura', countryAr: 'مصر', governorateAr: 'الدقهلية', areaAr: 'المنصورة', lat: 31.0409, lng: 31.3785, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_sharqia_zagazig', countryAr: 'مصر', governorateAr: 'الشرقية', areaAr: 'الزقازيق', lat: 30.5877, lng: 31.5020, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_sharqia_tenth', countryAr: 'مصر', governorateAr: 'الشرقية', areaAr: 'العاشر من رمضان', lat: 30.2965, lng: 31.7410, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_gharbia_tanta', countryAr: 'مصر', governorateAr: 'الغربية', areaAr: 'طنطا', lat: 30.7865, lng: 31.0004, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_gharbia_mahalla', countryAr: 'مصر', governorateAr: 'الغربية', areaAr: 'المحلة الكبرى', lat: 30.9706, lng: 31.1669, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_monufia_shibin', countryAr: 'مصر', governorateAr: 'المنوفية', areaAr: 'شبين الكوم', lat: 30.5503, lng: 31.0106, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_beheira_damanhur', countryAr: 'مصر', governorateAr: 'البحيرة', areaAr: 'دمنهور', lat: 31.0341, lng: 30.4682, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_kafrelsheikh', countryAr: 'مصر', governorateAr: 'كفر الشيخ', areaAr: 'كفر الشيخ', lat: 31.1107, lng: 30.9388, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_damietta', countryAr: 'مصر', governorateAr: 'دمياط', areaAr: 'دمياط', lat: 31.4175, lng: 31.8144, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_portsaid', countryAr: 'مصر', governorateAr: 'بورسعيد', areaAr: 'بورسعيد', lat: 31.2653, lng: 32.3019, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_ismailia', countryAr: 'مصر', governorateAr: 'الإسماعيلية', areaAr: 'الإسماعيلية', lat: 30.5965, lng: 32.2715, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_suez', countryAr: 'مصر', governorateAr: 'السويس', areaAr: 'السويس', lat: 29.9668, lng: 32.5498, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_nsinai', countryAr: 'مصر', governorateAr: 'شمال سيناء', areaAr: 'العريش', lat: 31.1316, lng: 33.7984, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_ssinai', countryAr: 'مصر', governorateAr: 'جنوب سيناء', areaAr: 'شرم الشيخ', lat: 27.9158, lng: 34.3300, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_redsea', countryAr: 'مصر', governorateAr: 'البحر الأحمر', areaAr: 'الغردقة', lat: 27.2579, lng: 33.8116, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_matrouh', countryAr: 'مصر', governorateAr: 'مطروح', areaAr: 'مرسى مطروح', lat: 31.3543, lng: 27.2373, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_fayoum', countryAr: 'مصر', governorateAr: 'الفيوم', areaAr: 'الفيوم', lat: 29.3084, lng: 30.8428, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_benisuef', countryAr: 'مصر', governorateAr: 'بني سويف', areaAr: 'بني سويف', lat: 29.0661, lng: 31.0994, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_minya', countryAr: 'مصر', governorateAr: 'المنيا', areaAr: 'المنيا', lat: 28.0871, lng: 30.7618, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_asyut', countryAr: 'مصر', governorateAr: 'أسيوط', areaAr: 'أسيوط', lat: 27.1783, lng: 31.1859, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_sohag', countryAr: 'مصر', governorateAr: 'سوهاج', areaAr: 'سوهاج', lat: 26.5569, lng: 31.6948, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_qena', countryAr: 'مصر', governorateAr: 'قنا', areaAr: 'قنا', lat: 26.1551, lng: 32.7160, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_luxor', countryAr: 'مصر', governorateAr: 'الأقصر', areaAr: 'الأقصر', lat: 25.6872, lng: 32.6396, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_aswan', countryAr: 'مصر', governorateAr: 'أسوان', areaAr: 'أسوان', lat: 24.0889, lng: 32.8998, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'eg_newvalley', countryAr: 'مصر', governorateAr: 'الوادي الجديد', areaAr: 'الخارجة', lat: 25.4390, lng: 30.5586, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },

  // السعودية
  { id: 'sa_makkah_haram', countryAr: 'السعودية', governorateAr: 'منطقة مكة المكرمة', areaAr: 'مكة المكرمة (الحرم)', lat: 21.4225, lng: 39.8262, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'sa_makkah_jeddah', countryAr: 'السعودية', governorateAr: 'منطقة مكة المكرمة', areaAr: 'جدة', lat: 21.4858, lng: 39.1925, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'sa_makkah_taif', countryAr: 'السعودية', governorateAr: 'منطقة مكة المكرمة', areaAr: 'الطائف', lat: 21.2703, lng: 40.4158, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'sa_madinah', countryAr: 'السعودية', governorateAr: 'منطقة المدينة المنورة', areaAr: 'المدينة المنورة', lat: 24.4672, lng: 39.6112, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'sa_riyadh', countryAr: 'السعودية', governorateAr: 'منطقة الرياض', areaAr: 'الرياض', lat: 24.7136, lng: 46.6753, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'sa_eastern_dammam', countryAr: 'السعودية', governorateAr: 'المنطقة الشرقية', areaAr: 'الدمام والخبر', lat: 26.4207, lng: 50.0888, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'sa_asir_abha', countryAr: 'السعودية', governorateAr: 'منطقة عسير', areaAr: 'أبها', lat: 18.2164, lng: 42.5053, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'sa_qassim', countryAr: 'السعودية', governorateAr: 'منطقة القصيم', areaAr: 'بريدة', lat: 26.3260, lng: 43.9750, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'sa_tabuk', countryAr: 'السعودية', governorateAr: 'منطقة تبوك', areaAr: 'تبوك', lat: 28.3835, lng: 36.5662, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },

  // الخليج والشام والمغرب العربي والعالم
  { id: 'ae_dubai', countryAr: 'الإمارات', governorateAr: 'دبي', areaAr: 'دبي', lat: 25.2048, lng: 55.2708, tzOffsetHours: 4, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'ae_abudhabi', countryAr: 'الإمارات', governorateAr: 'أبوظبي', areaAr: 'أبوظبي', lat: 24.4539, lng: 54.3773, tzOffsetHours: 4, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'ae_sharjah', countryAr: 'الإمارات', governorateAr: 'الشارقة', areaAr: 'الشارقة', lat: 25.3463, lng: 55.4209, tzOffsetHours: 4, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'kw_city', countryAr: 'الكويت', governorateAr: 'العاصمة', areaAr: 'مدينة الكويت', lat: 29.3759, lng: 47.9774, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'qa_doha', countryAr: 'قطر', governorateAr: 'الدوحة', areaAr: 'الدوحة', lat: 25.2854, lng: 51.5310, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'bh_manama', countryAr: 'البحرين', governorateAr: 'العاصمة', areaAr: 'المنامة', lat: 26.2285, lng: 50.5860, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'om_muscat', countryAr: 'عُمان', governorateAr: 'مسقط', areaAr: 'مسقط', lat: 23.5880, lng: 58.3829, tzOffsetHours: 4, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'jo_amman', countryAr: 'الأردن', governorateAr: 'عمّان', areaAr: 'عمّان', lat: 31.9539, lng: 35.9106, tzOffsetHours: 3, recommendedMethod: 'MWL' },
  { id: 'ps_jerusalem', countryAr: 'فلسطين', governorateAr: 'القدس', areaAr: 'القدس الشريف', lat: 31.7683, lng: 35.2137, tzOffsetHours: 2, recommendedMethod: 'MWL' },
  { id: 'ps_gaza', countryAr: 'فلسطين', governorateAr: 'غزة', areaAr: 'غزة', lat: 31.5017, lng: 34.4668, tzOffsetHours: 2, recommendedMethod: 'MWL' },
  { id: 'iq_baghdad', countryAr: 'العراق', governorateAr: 'بغداد', areaAr: 'بغداد', lat: 33.3152, lng: 44.3661, tzOffsetHours: 3, recommendedMethod: 'MWL' },
  { id: 'sy_damascus', countryAr: 'سوريا', governorateAr: 'دمشق', areaAr: 'دمشق', lat: 33.5138, lng: 36.2765, tzOffsetHours: 3, recommendedMethod: 'MWL' },
  { id: 'lb_beirut', countryAr: 'لبنان', governorateAr: 'بيروت', areaAr: 'بيروت', lat: 33.8938, lng: 35.5018, tzOffsetHours: 2, recommendedMethod: 'MWL' },
  { id: 'ye_sanaa', countryAr: 'اليمن', governorateAr: 'صنعاء', areaAr: 'صنعاء', lat: 15.3694, lng: 44.1910, tzOffsetHours: 3, recommendedMethod: 'UMM_AL_QURA' },
  { id: 'ma_rabat', countryAr: 'المغرب', governorateAr: 'الرباط سلا القنيطرة', areaAr: 'الرباط', lat: 34.0209, lng: -6.8416, tzOffsetHours: 1, recommendedMethod: 'MWL' },
  { id: 'ma_casablanca', countryAr: 'المغرب', governorateAr: 'الدار البيضاء سطات', areaAr: 'الدار البيضاء', lat: 33.5731, lng: -7.5898, tzOffsetHours: 1, recommendedMethod: 'MWL' },
  { id: 'dz_algiers', countryAr: 'الجزائر', governorateAr: 'الجزائر', areaAr: 'الجزائر العاصمة', lat: 36.7538, lng: 3.0588, tzOffsetHours: 1, recommendedMethod: 'MWL' },
  { id: 'tn_tunis', countryAr: 'تونس', governorateAr: 'تونس', areaAr: 'تونس العاصمة', lat: 36.8065, lng: 10.1815, tzOffsetHours: 1, recommendedMethod: 'MWL' },
  { id: 'ly_tripoli', countryAr: 'ليبيا', governorateAr: 'طرابلس', areaAr: 'طرابلس', lat: 32.8872, lng: 13.1913, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'sd_khartoum', countryAr: 'السودان', governorateAr: 'الخرطوم', areaAr: 'الخرطوم', lat: 15.5007, lng: 32.5599, tzOffsetHours: 2, recommendedMethod: 'EGYPTIAN' },
  { id: 'tr_istanbul', countryAr: 'تركيا', governorateAr: 'إسطنبول', areaAr: 'الفاتح والسلطان أحمد', lat: 41.0082, lng: 28.9784, tzOffsetHours: 3, recommendedMethod: 'MWL' },
  { id: 'gb_london', countryAr: 'بريطانيا', governorateAr: 'لندن الكبرى', areaAr: 'لندن', lat: 51.5072, lng: -0.1276, tzOffsetHours: 0, recommendedMethod: 'MWL' },
  { id: 'fr_paris', countryAr: 'فرنسا', governorateAr: 'إيل دو فرانس', areaAr: 'باريس', lat: 48.8566, lng: 2.3522, tzOffsetHours: 1, recommendedMethod: 'MWL' },
  { id: 'us_ny', countryAr: 'الولايات المتحدة', governorateAr: 'نيويورك', areaAr: 'نيويورك', lat: 40.7128, lng: -74.0060, tzOffsetHours: -5, recommendedMethod: 'ISNA' },
];

export const PRAYER_CITIES = [
  { id: 'makkah', name: 'مكة المكرمة', lat: 21.4225, lng: 39.8262 },
  { id: 'madinah', name: 'المدينة المنورة', lat: 24.4672, lng: 39.6112 },
  { id: 'cairo', name: 'القاهرة', lat: 30.0444, lng: 31.2357 },
  { id: 'riyadh', name: 'الرياض', lat: 24.7136, lng: 46.6753 },
  { id: 'istanbul', name: 'إسطنبول', lat: 41.0082, lng: 28.9784 },
];

const PRAYER_NAMES: Record<PrayerId, string> = {
  fajr: 'الفجر',
  sunrise: 'الشروق',
  dhuhr: 'الظهر',
  asr: 'العصر',
  maghrib: 'المغرب',
  isha: 'العشاء',
};

function toRad(deg: number): number {
  return (deg * Math.PI) / 180;
}

function toDeg(rad: number): number {
  return (rad * 180) / Math.PI;
}

function fixAngle(a: number): number {
  return a - 360 * Math.floor(a / 360);
}

function fixHour(a: number): number {
  return a - 24 * Math.floor(a / 24);
}

function julianDate(year: number, month: number, day: number): number {
  let y = year;
  let m = month;
  if (m <= 2) {
    y -= 1;
    m += 12;
  }
  const a = Math.floor(y / 100);
  const b = 2 - a + Math.floor(a / 4);
  return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5;
}

function sunPosition(jd: number): { decl: number; eqTimeMin: number } {
  const d = jd - 2451545.0;
  const g = fixAngle(357.529 + 0.98560028 * d);
  const q = fixAngle(280.459 + 0.98564736 * d);
  const l = fixAngle(q + 1.915 * Math.sin(toRad(g)) + 0.02 * Math.sin(toRad(2 * g)));
  const e = 23.439 - 0.00000036 * d;
  const ra = toDeg(Math.atan2(Math.cos(toRad(e)) * Math.sin(toRad(l)), Math.cos(toRad(l)))) / 15.0;
  const decl = toDeg(Math.asin(Math.sin(toRad(e)) * Math.sin(toRad(l))));
  let eqTime = q / 15.0 - fixHour(ra);
  while (eqTime > 12) eqTime -= 24;
  while (eqTime < -12) eqTime += 24;
  return { decl, eqTimeMin: eqTime * 60.0 };
}

function sunHourAngle(angleDeg: number, lat: number, decl: number): number {
  const num = -Math.sin(toRad(angleDeg)) - Math.sin(toRad(lat)) * Math.sin(toRad(decl));
  const den = Math.cos(toRad(lat)) * Math.cos(toRad(decl));
  const ratio = Math.max(-1, Math.min(1, num / den));
  return toDeg(Math.acos(ratio)) / 15.0;
}

function asrHourAngle(shadowFactor: number, lat: number, decl: number): number {
  const targetAngle = -toDeg(
    Math.atan2(1.0, shadowFactor + Math.tan(toRad(Math.abs(lat - decl))))
  );
  return sunHourAngle(targetAngle, lat, decl);
}

function hoursToHm(hoursValue: number, offsetMin = 0): string {
  const normalized = fixHour(hoursValue);
  const totalMinutes = ((Math.round(normalized * 60) + offsetMin) % 1440 + 1440) % 1440;
  const hh = Math.floor(totalMinutes / 60);
  const mm = totalMinutes % 60;
  return `${String(hh).padStart(2, '0')}:${String(mm).padStart(2, '0')}`;
}

export function computeSolarPrayerTimes(
  lat: number,
  lng: number,
  methodId: CalcMethodId,
  date: Date,
  tzOffsetHours: number,
  manualOffsets: Partial<PrayerOffsetsMap> = {}
): Record<PrayerId, string> {
  const method = CALCULATION_METHODS.find((m) => m.id === methodId) ?? CALCULATION_METHODS[2];
  const jdBase = julianDate(date.getFullYear(), date.getMonth() + 1, date.getDate()) - lng / 360.0;

  const computeDhuhr = (jd: number) => {
    const { decl, eqTimeMin } = sunPosition(jd);
    return { decl, dhuhr: 12.0 + tzOffsetHours - lng / 15.0 - eqTimeMin / 60.0 };
  };

  // المرحلة الأولى: التقدير الأولي عند الساعة الشمسية التقريبية لكل صلاة
  const sDhuhr = computeDhuhr(jdBase + 12.0 / 24.0);
  const sFajr = computeDhuhr(jdBase + 5.0 / 24.0);
  const fajr1 = sFajr.dhuhr - sunHourAngle(method.fajrAngle, lat, sFajr.decl);
  const sSunrise = computeDhuhr(jdBase + 6.0 / 24.0);
  const sunrise1 = sSunrise.dhuhr - sunHourAngle(0.833, lat, sSunrise.decl);
  const sAsr = computeDhuhr(jdBase + 15.0 / 24.0);
  const asr1 = sAsr.dhuhr + asrHourAngle(1.0, lat, sAsr.decl);
  const sSunset = computeDhuhr(jdBase + 18.0 / 24.0);
  const sunset1 = sSunset.dhuhr + sunHourAngle(0.833, lat, sSunset.decl);
  const sIsha = computeDhuhr(jdBase + 19.5 / 24.0);
  const isha1 =
    method.ishaFixedMinAfterMaghrib !== null
      ? sunset1 + method.ishaFixedMinAfterMaghrib / 60.0
      : sIsha.dhuhr + sunHourAngle(method.ishaAngle ?? 17.0, lat, sIsha.decl);

  // المرحلة الثانية: التنقيح الدقيق لزاوية الشمس عند توقيت كل صلاة
  const dayFrac = (localH: number) => (localH - tzOffsetHours + lng / 15.0) / 24.0;

  const dhuhrH = computeDhuhr(jdBase + dayFrac(sDhuhr.dhuhr)).dhuhr;
  const rFajr = computeDhuhr(jdBase + dayFrac(fajr1));
  const fajrH = rFajr.dhuhr - sunHourAngle(method.fajrAngle, lat, rFajr.decl);
  const rSunrise = computeDhuhr(jdBase + dayFrac(sunrise1));
  const sunriseH = rSunrise.dhuhr - sunHourAngle(0.833, lat, rSunrise.decl);
  const rAsr = computeDhuhr(jdBase + dayFrac(asr1));
  const asrH = rAsr.dhuhr + asrHourAngle(1.0, lat, rAsr.decl);
  const rSunset = computeDhuhr(jdBase + dayFrac(sunset1));
  const sunsetH = rSunset.dhuhr + sunHourAngle(0.833, lat, rSunset.decl);
  const ishaH =
    method.ishaFixedMinAfterMaghrib !== null
      ? sunsetH + method.ishaFixedMinAfterMaghrib / 60.0
      : (() => {
          const rIsha = computeDhuhr(jdBase + dayFrac(isha1));
          return rIsha.dhuhr + sunHourAngle(method.ishaAngle ?? 17.0, lat, rIsha.decl);
        })();

  return {
    fajr: hoursToHm(fajrH, manualOffsets.fajr ?? 0),
    sunrise: hoursToHm(sunriseH, 0),
    dhuhr: hoursToHm(dhuhrH, manualOffsets.dhuhr ?? 0),
    asr: hoursToHm(asrH, manualOffsets.asr ?? 0),
    maghrib: hoursToHm(sunsetH, manualOffsets.maghrib ?? 0),
    isha: hoursToHm(ishaH, manualOffsets.isha ?? 0),
  };
}

export function nearestGeoArea(lat: number, lng: number): GeoLocationEntry {
  const toKm = (aLat: number, aLng: number) => {
    const r = 6371;
    const dLat = toRad(aLat - lat);
    const dLng = toRad(aLng - lng);
    const a =
      Math.sin(dLat / 2) ** 2 +
      Math.cos(toRad(lat)) * Math.cos(toRad(aLat)) * Math.sin(dLng / 2) ** 2;
    return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  };
  let best = GEO_DIRECTORY[0];
  let bestDist = Number.POSITIVE_INFINITY;
  for (const item of GEO_DIRECTORY) {
    const d = toKm(item.lat, item.lng);
    if (d < bestDist) {
      bestDist = d;
      best = item;
    }
  }
  return best;
}

export function searchGeoDirectory(query: string): GeoLocationEntry[] {
  const clean = query.trim().toLowerCase();
  if (!clean) return [];
  return GEO_DIRECTORY.filter(
    (g) =>
      g.areaAr.toLowerCase().includes(clean) ||
      g.governorateAr.toLowerCase().includes(clean) ||
      g.countryAr.toLowerCase().includes(clean)
  ).slice(0, 15);
}

export function loadSavedPrayerPrefs(): SavedPrayerPrefs {
  const fallbackArea = GEO_DIRECTORY[0];
  try {
    const cityId = localStorage.getItem(ADHAN_STORAGE_KEYS.CITY_ID) || fallbackArea.id;
    const dhuhrRaw = Number(localStorage.getItem(ADHAN_STORAGE_KEYS.DHUHR_OFFSET) || '0');
    const dhuhrOffset = Number.isFinite(dhuhrRaw) ? Math.max(-30, Math.min(30, dhuhrRaw)) : 0;

    const muezzinIdRaw = localStorage.getItem(ADHAN_STORAGE_KEYS.MUEZZIN_ID) || MUEZZINS[0].id;
    const muezzinId = findMuezzinById(muezzinIdRaw).id;

    let prayerMuezzinIds: PrayerMuezzinMap = { ...DEFAULT_PRAYER_MUEZZIN_MAP };
    const mapRaw = localStorage.getItem(ADHAN_STORAGE_KEYS.PRAYER_MUEZZIN_MAP);
    if (mapRaw) {
      const parsed = JSON.parse(mapRaw) as Partial<PrayerMuezzinMap>;
      (['fajr', 'dhuhr', 'asr', 'maghrib', 'isha'] as AdhanPrayerId[]).forEach((pid) => {
        const val = parsed[pid];
        if (val) {
          prayerMuezzinIds[pid] = findMuezzinById(val).id;
        }
      });
    }

    let manualOffsets: PrayerOffsetsMap = { ...DEFAULT_MANUAL_OFFSETS, dhuhr: dhuhrOffset };
    const offsetsRaw = localStorage.getItem(ADHAN_STORAGE_KEYS.MANUAL_OFFSETS_MAP);
    if (offsetsRaw) {
      const parsed = JSON.parse(offsetsRaw) as Partial<PrayerOffsetsMap>;
      (['fajr', 'dhuhr', 'asr', 'maghrib', 'isha'] as AdhanPrayerId[]).forEach((pid) => {
        const val = parsed[pid];
        if (typeof val === 'number' && Number.isFinite(val)) {
          manualOffsets[pid] = Math.max(-30, Math.min(30, val));
        }
      });
    }

    let enabledPrayers: PrayerEnabledMap = { ...DEFAULT_ENABLED_PRAYERS };
    const enabledRaw = localStorage.getItem(ADHAN_STORAGE_KEYS.ENABLED_PRAYERS_MAP);
    if (enabledRaw) {
      const parsed = JSON.parse(enabledRaw) as Partial<PrayerEnabledMap>;
      (['fajr', 'dhuhr', 'asr', 'maghrib', 'isha'] as AdhanPrayerId[]).forEach((pid) => {
        if (typeof parsed[pid] === 'boolean') {
          enabledPrayers[pid] = parsed[pid] as boolean;
        }
      });
    }

    const locationMode =
      localStorage.getItem(ADHAN_STORAGE_KEYS.LOCATION_MODE) === 'gps' ? 'gps' : 'manual';

    const matchedGeo = GEO_DIRECTORY.find((g) => g.id === cityId) ?? fallbackArea;
    const countryNameAr = localStorage.getItem(ADHAN_STORAGE_KEYS.COUNTRY_NAME) || matchedGeo.countryAr;
    const governorateNameAr =
      localStorage.getItem(ADHAN_STORAGE_KEYS.GOVERNORATE_NAME) || matchedGeo.governorateAr;
    const areaNameAr = localStorage.getItem(ADHAN_STORAGE_KEYS.AREA_NAME) || matchedGeo.areaAr;

    const latStr = localStorage.getItem(ADHAN_STORAGE_KEYS.LAT);
    const lngStr = localStorage.getItem(ADHAN_STORAGE_KEYS.LNG);
    const tzStr = localStorage.getItem(ADHAN_STORAGE_KEYS.TZ_OFFSET);
    const latRaw = latStr !== null && latStr !== '' ? Number(latStr) : NaN;
    const lngRaw = lngStr !== null && lngStr !== '' ? Number(lngStr) : NaN;
    const tzRaw = tzStr !== null && tzStr !== '' ? Number(tzStr) : NaN;
    const lat = Number.isFinite(latRaw) && latRaw >= -90 && latRaw <= 90 ? latRaw : matchedGeo.lat;
    const lng = Number.isFinite(lngRaw) && lngRaw >= -180 && lngRaw <= 180 ? lngRaw : matchedGeo.lng;
    const tzOffsetHours = Number.isFinite(tzRaw)
      ? tzRaw
      : locationMode === 'gps'
      ? -new Date().getTimezoneOffset() / 60
      : matchedGeo.tzOffsetHours;

    const methodRaw = localStorage.getItem(ADHAN_STORAGE_KEYS.CALC_METHOD) as CalcMethodId | null;
    const calcMethod =
      methodRaw && CALCULATION_METHODS.some((m) => m.id === methodRaw)
        ? methodRaw
        : matchedGeo.recommendedMethod;

    return {
      cityId,
      locationMode,
      countryNameAr,
      governorateNameAr,
      areaNameAr,
      lat,
      lng,
      tzOffsetHours,
      calcMethod,
      dhuhrOffset: manualOffsets.dhuhr,
      manualOffsets,
      muezzinId,
      prayerMuezzinIds,
      enabledPrayers,
    };
  } catch {
    return {
      cityId: fallbackArea.id,
      locationMode: 'manual',
      countryNameAr: fallbackArea.countryAr,
      governorateNameAr: fallbackArea.governorateAr,
      areaNameAr: fallbackArea.areaAr,
      lat: fallbackArea.lat,
      lng: fallbackArea.lng,
      tzOffsetHours: fallbackArea.tzOffsetHours,
      calcMethod: fallbackArea.recommendedMethod,
      dhuhrOffset: 0,
      manualOffsets: { ...DEFAULT_MANUAL_OFFSETS },
      muezzinId: MUEZZINS[0].id,
      prayerMuezzinIds: { ...DEFAULT_PRAYER_MUEZZIN_MAP },
      enabledPrayers: { ...DEFAULT_ENABLED_PRAYERS },
    };
  }
}

export function savePrayerPrefs(next: SavedPrayerPrefs): void {
  try {
    localStorage.setItem(ADHAN_STORAGE_KEYS.CITY_ID, next.cityId);
    localStorage.setItem(ADHAN_STORAGE_KEYS.LOCATION_MODE, next.locationMode);
    localStorage.setItem(ADHAN_STORAGE_KEYS.COUNTRY_NAME, next.countryNameAr);
    localStorage.setItem(ADHAN_STORAGE_KEYS.GOVERNORATE_NAME, next.governorateNameAr);
    localStorage.setItem(ADHAN_STORAGE_KEYS.AREA_NAME, next.areaNameAr);
    localStorage.setItem(ADHAN_STORAGE_KEYS.LAT, String(next.lat));
    localStorage.setItem(ADHAN_STORAGE_KEYS.LNG, String(next.lng));
    localStorage.setItem(ADHAN_STORAGE_KEYS.TZ_OFFSET, String(next.tzOffsetHours));
    localStorage.setItem(ADHAN_STORAGE_KEYS.CALC_METHOD, next.calcMethod);
    localStorage.setItem(ADHAN_STORAGE_KEYS.DHUHR_OFFSET, String(next.manualOffsets.dhuhr));
    localStorage.setItem(ADHAN_STORAGE_KEYS.MANUAL_OFFSETS_MAP, JSON.stringify(next.manualOffsets));
    localStorage.setItem(ADHAN_STORAGE_KEYS.MUEZZIN_ID, next.muezzinId);
    localStorage.setItem(ADHAN_STORAGE_KEYS.PRAYER_MUEZZIN_MAP, JSON.stringify(next.prayerMuezzinIds));
    localStorage.setItem(ADHAN_STORAGE_KEYS.ENABLED_PRAYERS_MAP, JSON.stringify(next.enabledPrayers));
  } catch {
    // ignore storage errors
  }
}

export function resolveMuezzinForPrayer(
  prayerId: PrayerId | string,
  prefs: SavedPrayerPrefs,
  shortTakbirOverride = false
): MuezzinVoice {
  let savedShort = false;
  try {
    savedShort = localStorage.getItem(ADHAN_STORAGE_KEYS.SHORT_TAKBIRS) === 'true';
  } catch {
    savedShort = false;
  }
  if (shortTakbirOverride || savedShort) {
    return MUEZZINS[MUEZZINS.length - 1];
  }
  const key = prayerId as AdhanPrayerId;
  const assignedId = prefs.prayerMuezzinIds[key] || prefs.muezzinId;
  return findMuezzinById(assignedId);
}

function parseTimeToTodayEpoch(hm: string, baseDate = new Date(), dayOffset = 0): number {
  const [h, m] = hm.split(':').map(Number);
  const d = new Date(baseDate);
  d.setDate(d.getDate() + dayOffset);
  d.setHours(h, m, 0, 0);
  return d.getTime();
}

export function formatTime12h(hm: string): string {
  const [hStr, mStr] = hm.split(':');
  let h = Number.parseInt(hStr, 10);
  const m = Number.parseInt(mStr, 10);
  const suffix = h >= 12 ? 'م' : 'ص';
  h = h % 12;
  if (h === 0) h = 12;
  return `${h}:${String(m).padStart(2, '0')} ${suffix}`;
}

export function formatCountdownSeconds(totalSeconds: number): string {
  const sec = Math.max(0, Math.floor(totalSeconds));
  const h = Math.floor(sec / 3600);
  const m = Math.floor((sec % 3600) / 60);
  const s = sec % 60;
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export function getEffectiveTzOffsetHours(prefs: SavedPrayerPrefs, date: Date): number {
  if (prefs.locationMode === 'gps') {
    return -date.getTimezoneOffset() / 60;
  }
  return prefs.tzOffsetHours;
}

export function calculatePrayerStatus(
  prefsOrCityId: SavedPrayerPrefs | string = 'cairo',
  dhuhrOffsetMinutes = 0,
  now = new Date()
): NextPrayerStatus {
  const prefs: SavedPrayerPrefs =
    typeof prefsOrCityId === 'string'
      ? {
          ...loadSavedPrayerPrefs(),
          dhuhrOffset: dhuhrOffsetMinutes,
          manualOffsets: { ...loadSavedPrayerPrefs().manualOffsets, dhuhr: dhuhrOffsetMinutes },
        }
      : prefsOrCityId;

  const todayTzHours = getEffectiveTzOffsetHours(prefs, now);
  const times = computeSolarPrayerTimes(
    prefs.lat,
    prefs.lng,
    prefs.calcMethod,
    now,
    todayTzHours,
    prefs.manualOffsets
  );

  const nowMs = now.getTime();
  const schedule: Array<{ id: PrayerId; hm: string }> = [
    { id: 'fajr', hm: times.fajr },
    { id: 'sunrise', hm: times.sunrise },
    { id: 'dhuhr', hm: times.dhuhr },
    { id: 'asr', hm: times.asr },
    { id: 'maghrib', hm: times.maghrib },
    { id: 'isha', hm: times.isha },
  ];

  const maghribMs = parseTimeToTodayEpoch(times.maghrib, now, 0);
  const todayTimes: PrayerInfo[] = schedule.map((item) => {
    let epoch = parseTimeToTodayEpoch(item.hm, now, 0);
    if (item.id === 'isha' && epoch <= maghribMs) {
      epoch = parseTimeToTodayEpoch(item.hm, now, 1);
    }
    return {
      id: item.id,
      nameAr: PRAYER_NAMES[item.id],
      timeHm: item.hm,
      isNext: false,
      timeEpochMs: epoch,
    };
  });

  const nextIdx = todayTimes.findIndex((p) => p.timeEpochMs > nowMs);
  let nextPrayer: PrayerInfo;
  let currentPrayer: PrayerInfo;
  let previousEpochMs: number;

  if (nextIdx !== -1) {
    todayTimes[nextIdx] = { ...todayTimes[nextIdx], isNext: true };
    nextPrayer = todayTimes[nextIdx];
    if (nextIdx > 0) {
      currentPrayer = todayTimes[nextIdx - 1];
      previousEpochMs = todayTimes[nextIdx - 1].timeEpochMs;
    } else {
      const yesterdayIshaMs = parseTimeToTodayEpoch(times.isha, now, -1);
      currentPrayer = {
        ...todayTimes[todayTimes.length - 1],
        timeEpochMs: yesterdayIshaMs,
      };
      previousEpochMs = yesterdayIshaMs;
    }
  } else {
    const tomorrowDate = new Date(now);
    tomorrowDate.setDate(tomorrowDate.getDate() + 1);
    const tomorrowTzHours = getEffectiveTzOffsetHours(prefs, tomorrowDate);
    const tomorrowTimes = computeSolarPrayerTimes(
      prefs.lat,
      prefs.lng,
      prefs.calcMethod,
      tomorrowDate,
      tomorrowTzHours,
      prefs.manualOffsets
    );
    const tomorrowFajrMs = parseTimeToTodayEpoch(tomorrowTimes.fajr, now, 1);
    nextPrayer = {
      id: 'fajr',
      nameAr: 'الفجر',
      timeHm: tomorrowTimes.fajr,
      isNext: true,
      timeEpochMs: tomorrowFajrMs,
    };
    currentPrayer = todayTimes[todayTimes.length - 1];
    previousEpochMs = todayTimes[todayTimes.length - 1].timeEpochMs;
  }

  const secondsLeft = Math.max(0, Math.floor((nextPrayer.timeEpochMs - nowMs) / 1000));
  const totalWindowSec = Math.max(1, Math.floor((nextPrayer.timeEpochMs - previousEpochMs) / 1000));
  const elapsedSec = totalWindowSec - secondsLeft;
  const progressPercent = Math.min(100, Math.max(0, Math.round((elapsedSec / totalWindowSec) * 100)));

  const shortCity =
    prefs.areaNameAr === prefs.governorateNameAr
      ? prefs.areaNameAr
      : `${prefs.areaNameAr}، ${prefs.governorateNameAr}`;
  const fullLocation =
    prefs.areaNameAr === prefs.governorateNameAr
      ? `${prefs.areaNameAr}، ${prefs.countryNameAr}`
      : `${prefs.areaNameAr}، ${prefs.governorateNameAr}، ${prefs.countryNameAr}`;

  return {
    currentPrayer,
    nextPrayer,
    dailyTimes: todayTimes,
    secondsLeft,
    formattedCountdown: formatCountdownSeconds(secondsLeft),
    nextPrayerTimeText: formatTime12h(nextPrayer.timeHm),
    cityNameAr: shortCity,
    locationFullLabelAr: fullLocation,
    progressPercent,
  };
}

export function findDueAdhanPrayer(
  prefsOrCityId: SavedPrayerPrefs | string = 'cairo',
  dhuhrOffsetMinutes = 0,
  lastFiredEpochMs = 0,
  now = new Date(),
  maxLookbackSeconds = 7200
): PrayerInfo | null {
  const prefs =
    typeof prefsOrCityId === 'string' ? loadSavedPrayerPrefs() : prefsOrCityId;
  const status = calculatePrayerStatus(prefs, dhuhrOffsetMinutes, now);
  const current = status.currentPrayer;
  if (current.id === 'sunrise') return null;
  if (prefs.enabledPrayers[current.id as AdhanPrayerId] === false) return null;

  const elapsedSec = Math.floor((now.getTime() - current.timeEpochMs) / 1000);
  if (elapsedSec < 0 || elapsedSec > maxLookbackSeconds) return null;
  if (lastFiredEpochMs >= current.timeEpochMs) return null;

  return current;
}

let activeWebNotification: Notification | null = null;
let activeAdhanWebNotification: Notification | null = null;
let lastNotifTitle = '';

export function isWebNotificationSupported(): boolean {
  return typeof window !== 'undefined' && 'Notification' in window;
}

export function getWebNotificationPermission(): NotificationPermission | 'unsupported' {
  if (!isWebNotificationSupported()) return 'unsupported';
  return Notification.permission;
}

export async function requestWebNotificationPermission(): Promise<boolean> {
  if (!isWebNotificationSupported()) return false;
  try {
    const perm = await Notification.requestPermission();
    return perm === 'granted';
  } catch {
    return false;
  }
}

export function syncOngoingWebNotification(
  prayerNameAr: string,
  timeFormatted: string,
  countdownText: string,
  cityNameAr: string
): void {
  if (!isWebNotificationSupported() || Notification.permission !== 'granted') {
    return;
  }

  const title = `التالي: صلاة ${prayerNameAr} · ${timeFormatted}`;
  const body = `متبقي: ${countdownText} · ${cityNameAr} — رفيق القرآن`;

  if (activeWebNotification && lastNotifTitle === title) {
    return;
  }

  try {
    if (activeWebNotification) {
      activeWebNotification.close();
    }

    lastNotifTitle = title;
    activeWebNotification = new window.Notification(title, {
      body,
      icon: '/app-icon.jpg',
      tag: 'rafiq-ongoing-next-prayer',
      silent: true,
    });
  } catch {
    // ignore
  }
}

export function closeOngoingWebNotification(): void {
  if (activeWebNotification) {
    try {
      activeWebNotification.close();
    } catch {
      // ignore
    }
    activeWebNotification = null;
    lastNotifTitle = '';
  }
}

export function triggerAdhanWebNotification(
  prayerNameAr: string,
  timeFormatted: string,
  muezzinName: string
): void {
  if (!isWebNotificationSupported() || Notification.permission !== 'granted') {
    return;
  }
  try {
    if (activeAdhanWebNotification) {
      activeAdhanWebNotification.close();
    }
    activeAdhanWebNotification = new window.Notification(
      `حان الآن موعد أذان ${prayerNameAr} · ${timeFormatted}`,
      {
        body: `${muezzinName}\nإشعار أذان منفرد — اضغط «إغلاق الأذان» داخل التطبيق للإنهاء`,
        icon: '/app-icon.jpg',
        tag: 'rafiq-adhan-alarm',
        requireInteraction: true,
      }
    );
  } catch {
    // ignore
  }
}

export function closeAdhanWebNotification(): void {
  if (activeAdhanWebNotification) {
    try {
      activeAdhanWebNotification.close();
    } catch {
      // ignore
    }
    activeAdhanWebNotification = null;
  }
}
