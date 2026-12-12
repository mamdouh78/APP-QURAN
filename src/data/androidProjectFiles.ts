import settingsGradle from '../../android/settings.gradle.kts?raw';
import rootBuildGradle from '../../android/build.gradle.kts?raw';
import libsVersionsToml from '../../android/gradle/libs.versions.toml?raw';
import appBuildGradle from '../../android/app/build.gradle.kts?raw';
import proguardRules from '../../android/app/proguard-rules.pro?raw';
import androidManifest from '../../android/app/src/main/AndroidManifest.xml?raw';
import stringsXml from '../../android/app/src/main/res/values/strings.xml?raw';
import themesXml from '../../android/app/src/main/res/values/themes.xml?raw';
import rafiqApplication from '../../android/app/src/main/java/com/rafiq/quran/RafiqApplication.kt?raw';
import mainActivity from '../../android/app/src/main/java/com/rafiq/quran/MainActivity.kt?raw';
import themeKt from '../../android/app/src/main/java/com/rafiq/quran/ui/theme/Theme.kt?raw';
import quranModels from '../../android/app/src/main/java/com/rafiq/quran/data/model/QuranModels.kt?raw';
import dailyAyahCatalog from '../../android/app/src/main/java/com/rafiq/quran/data/model/DailyAyahCatalog.kt?raw';
import preferencesDataStore from '../../android/app/src/main/java/com/rafiq/quran/data/preferences/AppPreferencesDataStore.kt?raw';
import offlineAudioManager from '../../android/app/src/main/java/com/rafiq/quran/data/offline/OfflineAudioManager.kt?raw';
import surahAudioCompressor from '../../android/app/src/main/java/com/rafiq/quran/data/offline/SurahAudioCompressor.kt?raw';
import downloadManagerService from '../../android/app/src/main/java/com/rafiq/quran/service/DownloadManagerService.kt?raw';
import mushafDownloadManager from '../../android/app/src/main/java/com/rafiq/quran/data/offline/MushafDownloadManager.kt?raw';
import tafsirDownloadManager from '../../android/app/src/main/java/com/rafiq/quran/data/offline/TafsirDownloadManager.kt?raw';
import quranAudioService from '../../android/app/src/main/java/com/rafiq/quran/audio/QuranAudioService.kt?raw';
import quranRepository from '../../android/app/src/main/java/com/rafiq/quran/data/repository/QuranRepository.kt?raw';
import mushafViewModel from '../../android/app/src/main/java/com/rafiq/quran/ui/mushaf/MushafViewModel.kt?raw';
import mushafScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/mushaf/MushafScreen.kt?raw';
import tafsirBottomSheet from '../../android/app/src/main/java/com/rafiq/quran/ui/mushaf/TafsirBottomSheet.kt?raw';
import offlineDownloadsSheet from '../../android/app/src/main/java/com/rafiq/quran/ui/mushaf/OfflineDownloadsSheet.kt?raw';
import khatmahReminderReceiver from '../../android/app/src/main/java/com/rafiq/quran/khatmah/KhatmahReminderReceiver.kt?raw';
import khatmahReminderScheduler from '../../android/app/src/main/java/com/rafiq/quran/khatmah/KhatmahReminderScheduler.kt?raw';
import homeScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/home/HomeScreen.kt?raw';
import libraryAndMoreHubScreens from '../../android/app/src/main/java/com/rafiq/quran/ui/hub/LibraryAndMoreHubScreens.kt?raw';
import rafiqNavHost from '../../android/app/src/main/java/com/rafiq/quran/ui/navigation/RafiqNavHost.kt?raw';

import quranTextComparator from '../../android/app/src/main/java/com/rafiq/quran/domain/recitation/QuranTextComparator.kt?raw';
import quranSpeechRecognizerManager from '../../android/app/src/main/java/com/rafiq/quran/audio/QuranSpeechRecognizerManager.kt?raw';
import recitationViewModel from '../../android/app/src/main/java/com/rafiq/quran/ui/recitation/RecitationViewModel.kt?raw';
import tarteelView from '../../android/app/src/main/java/com/rafiq/quran/ui/recitation/TarteelView.kt?raw';
import recitationScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/recitation/RecitationScreen.kt?raw';

import prayerModels from '../../android/app/src/main/java/com/rafiq/quran/data/model/PrayerModels.kt?raw';
import prayerTimeCalculator from '../../android/app/src/main/java/com/rafiq/quran/domain/prayer/PrayerTimeCalculator.kt?raw';
import prayerPreferences from '../../android/app/src/main/java/com/rafiq/quran/data/preferences/PrayerPreferencesDataStore.kt?raw';
import faceDownDetector from '../../android/app/src/main/java/com/rafiq/quran/sensors/FaceDownSensorDetector.kt?raw';
import ambientLightMonitor from '../../android/app/src/main/java/com/rafiq/quran/sensors/AmbientLightMonitor.kt?raw';
import qiblaCompassManager from '../../android/app/src/main/java/com/rafiq/quran/sensors/QiblaCompassManager.kt?raw';
import adhanScheduler from '../../android/app/src/main/java/com/rafiq/quran/prayer/AdhanScheduler.kt?raw';
import prayerAlarmReceiver from '../../android/app/src/main/java/com/rafiq/quran/prayer/PrayerAlarmReceiver.kt?raw';
import adhanBootReceiver from '../../android/app/src/main/java/com/rafiq/quran/prayer/AdhanBootReceiver.kt?raw';
import adhanPlaybackService from '../../android/app/src/main/java/com/rafiq/quran/prayer/AdhanPlaybackService.kt?raw';
import adhanRuntimeState from '../../android/app/src/main/java/com/rafiq/quran/prayer/AdhanRuntimeState.kt?raw';
import nextPrayerNotificationService from '../../android/app/src/main/java/com/rafiq/quran/prayer/NextPrayerNotificationService.kt?raw';
import adhanAlertActivity from '../../android/app/src/main/java/com/rafiq/quran/ui/prayer/AdhanAlertActivity.kt?raw';
import prayerViewModel from '../../android/app/src/main/java/com/rafiq/quran/ui/prayer/PrayerViewModel.kt?raw';
import prayerScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/prayer/PrayerScreen.kt?raw';

import radioModels from '../../android/app/src/main/java/com/rafiq/quran/data/model/RadioModels.kt?raw';
import networkConnectivityObserver from '../../android/app/src/main/java/com/rafiq/quran/network/NetworkConnectivityObserver.kt?raw';
import radioViewModel from '../../android/app/src/main/java/com/rafiq/quran/ui/radio/RadioViewModel.kt?raw';
import radioScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/radio/RadioScreen.kt?raw';

import adhkarModels from '../../android/app/src/main/java/com/rafiq/quran/data/model/AdhkarModels.kt?raw';
import tasbihPreferences from '../../android/app/src/main/java/com/rafiq/quran/data/preferences/TasbihPreferencesDataStore.kt?raw';
import adhkarViewModel from '../../android/app/src/main/java/com/rafiq/quran/ui/adhkar/AdhkarAndMoreViewModel.kt?raw';
import adhkarScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/adhkar/AdhkarAndMoreScreen.kt?raw';
import settingsViewModel from '../../android/app/src/main/java/com/rafiq/quran/ui/settings/SettingsViewModel.kt?raw';
import settingsScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/settings/SettingsScreen.kt?raw';

import gradleWrapperProperties from '../../android/gradle/wrapper/gradle-wrapper.properties?raw';
import buildApkWorkflow from '../../android/.github/workflows/build-apk.yml?raw';
import buildBetaApkWorkflow from '../../android/.github/workflows/build-beta-apk.yml?raw';
import readingDatabase from '../../android/app/src/main/java/com/rafiq/quran/data/db/ReadingDatabase.kt?raw';
import geoLocationDirectory from '../../android/app/src/main/java/com/rafiq/quran/data/model/GeoLocationDirectory.kt?raw';
import hijriCalendarManager from '../../android/app/src/main/java/com/rafiq/quran/calendar/HijriCalendarManager.kt?raw';
import hijriCalendarScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/calendar/HijriCalendarScreen.kt?raw';
import readingStatsScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/stats/ReadingStatsScreen.kt?raw';
import notificationAssets from '../../android/app/src/main/java/com/rafiq/quran/prayer/NotificationAssets.kt?raw';
import developerDuaaDialog from '../../android/app/src/main/java/com/rafiq/quran/ui/home/DeveloperDuaaDialog.kt?raw';
import splashScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/splash/SplashScreen.kt?raw';
import audioBoostHelper from '../../android/app/src/main/java/com/rafiq/quran/audio/AudioBoostHelper.kt?raw';
import appUpdateChecker from '../../android/app/src/main/java/com/rafiq/quran/update/AppUpdateChecker.kt?raw';
import filePathsXml from '../../android/app/src/main/res/xml/file_paths.xml?raw';
import versionJson from '../../android/version.json?raw';
import mutashabihatCatalog from '../../android/app/src/main/java/com/rafiq/quran/data/model/MutashabihatCatalog.kt?raw';
import mutashabihatSheetAndScreen from '../../android/app/src/main/java/com/rafiq/quran/ui/mushaf/MutashabihatSheetAndScreen.kt?raw';
import adhanRescheduleWorker from '../../android/app/src/main/java/com/rafiq/quran/prayer/AdhanRescheduleWorker.kt?raw';

export interface AndroidProjectFile {
  id: string;
  path: string;
  name: string;
  group: 'إعداد Gradle والمانيفست' | 'طبقة البيانات والصوتيات' | 'واجهات Jetpack Compose';
  summaryAr: string;
  language: 'kotlin' | 'xml' | 'toml' | 'json';
  content: string;
}

export const ANDROID_PROJECT_FILES: AndroidProjectFile[] = [
  {
    id: 'settings-gradle',
    path: 'RafiqAlQuran/settings.gradle.kts',
    name: 'settings.gradle.kts',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'تعريف مستودعات Google وMaven Central واسم مشروع Android Studio',
    language: 'kotlin',
    content: settingsGradle,
  },
  {
    id: 'root-build-gradle',
    path: 'RafiqAlQuran/build.gradle.kts',
    name: 'build.gradle.kts',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'تصريح إضافات AGP وKotlin Compose وHilt وKSP على مستوى المشروع',
    language: 'kotlin',
    content: rootBuildGradle,
  },
  {
    id: 'libs-versions',
    path: 'RafiqAlQuran/gradle/libs.versions.toml',
    name: 'libs.versions.toml',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'فهرس الاعتماديات: Compose BOM، Media3 ExoPlayer، DataStore، OkHttp، Hilt',
    language: 'toml',
    content: libsVersionsToml,
  },
  {
    id: 'app-build-gradle',
    path: 'RafiqAlQuran/app/build.gradle.kts',
    name: 'app/build.gradle.kts',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'إعداد وحدة التطبيق compileSdk 35 وminSdk 26 وتفعيل Jetpack Compose',
    language: 'kotlin',
    content: appBuildGradle,
  },
  {
    id: 'proguard',
    path: 'RafiqAlQuran/app/proguard-rules.pro',
    name: 'proguard-rules.pro',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'قواعد الحفاظ على بيانات Kotlin Serialization عند البناء النهائي',
    language: 'toml',
    content: proguardRules,
  },
  {
    id: 'manifest',
    path: 'RafiqAlQuran/app/src/main/AndroidManifest.xml',
    name: 'AndroidManifest.xml',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'الصلاحيات الأصلية، دعم RTL، وخدمة Media3 Foreground لتشغيل الصوت في الخلفية',
    language: 'xml',
    content: androidManifest,
  },
  {
    id: 'strings-xml',
    path: 'RafiqAlQuran/app/src/main/res/values/strings.xml',
    name: 'strings.xml',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'السلاسل النصية العربية لاسم التطبيق وقناة إشعار التلاوة',
    language: 'xml',
    content: stringsXml,
  },
  {
    id: 'themes-xml',
    path: 'RafiqAlQuran/app/src/main/res/values/themes.xml',
    name: 'themes.xml',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'السمة الأساسية لنافذة Activity بدون ActionBar تقليدي',
    language: 'xml',
    content: themesXml,
  },
  {
    id: 'quran-models',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/model/QuranModels.kt',
    name: 'QuranModels.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'نماذج السور، الآيات، القراء والروايات، كتب التفسير، والملفات المحفوظة',
    language: 'kotlin',
    content: quranModels,
  },
  {
    id: 'daily-ayah-catalog',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/model/DailyAyahCatalog.kt',
    name: 'DailyAyahCatalog.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'مكتبة ٣٠ آية وتدبراً أزهرياً متجددة يومياً مع الاختيار العشوائي وأرقام صفحات مصحف المدينة',
    language: 'kotlin',
    content: dailyAyahCatalog,
  },
  {
    id: 'preferences-datastore',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/preferences/AppPreferencesDataStore.kt',
    name: 'AppPreferencesDataStore.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'حفظ آخر موضع قراءة واستماع، حجم ونوع الخط، السمة، وخيار Wi-Fi فقط',
    language: 'kotlin',
    content: preferencesDataStore,
  },
  {
    id: 'offline-audio-manager',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/offline/OfflineAudioManager.kt',
    name: 'OfflineAudioManager.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'التنزيل التلقائي والفردي والكامل (١١٤ سورة) للشيوخ مع دعم الملفات المضغوطة',
    language: 'kotlin',
    content: offlineAudioManager,
  },
  {
    id: 'surah-audio-compressor',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/offline/SurahAudioCompressor.kt',
    name: 'SurahAudioCompressor.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'محرك ضغط التلاوات محلياً إلى AAC Mono 48kbps لتقليل المساحة ~60% بجودة واضحة',
    language: 'kotlin',
    content: surahAudioCompressor,
  },
  {
    id: 'download-manager-service',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/service/DownloadManagerService.kt',
    name: 'DownloadManagerService.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'خدمة WorkManager لتنزيل السور في الخلفية مع التحقق من الاتصال (Wi-Fi) والمساحة',
    language: 'kotlin',
    content: downloadManagerService,
  },
  {
    id: 'mushaf-download-manager',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/offline/MushafDownloadManager.kt',
    name: 'MushafDownloadManager.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'تنزيل وتخزين المصحف الشريف كاملاً (٦٠٤ صفحة) بالرسم العثماني للعمل بدون نت',
    language: 'kotlin',
    content: mushafDownloadManager,
  },
  {
    id: 'tafsir-download-manager',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/offline/TafsirDownloadManager.kt',
    name: 'TafsirDownloadManager.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'جلب وتخزين كتب التفسير المعتمد الـ ٨ (الميسر، السعدي، ابن كثير، الجلالين...) أونلاين وبدون نت',
    language: 'kotlin',
    content: tafsirDownloadManager,
  },
  {
    id: 'quran-audio-service',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/audio/QuranAudioService.kt',
    name: 'QuranAudioService.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'خدمة MediaSessionService مع ExoPlayer لإدارة الصوت بالخلفية وشاشة القفل',
    language: 'kotlin',
    content: quranAudioService,
  },
  {
    id: 'quran-repository',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/repository/QuranRepository.kt',
    name: 'QuranRepository.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'بيانات القراء والروايات (حفص، ورش، قالون) وكتب التفسير المتعددة',
    language: 'kotlin',
    content: quranRepository,
  },
  {
    id: 'rafiq-application',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/RafiqApplication.kt',
    name: 'RafiqApplication.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'نقطة تهيئة Hilt وإنشاء قناة إشعارات التلاوة',
    language: 'kotlin',
    content: rafiqApplication,
  },
  {
    id: 'main-activity',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/MainActivity.kt',
    name: 'MainActivity.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'نقطة الدخول Edge-to-Edge وفرض اتجاه RTL وربط تفضيلات الثيم والخط',
    language: 'kotlin',
    content: mainActivity,
  },
  {
    id: 'theme-kt',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/theme/Theme.kt',
    name: 'Theme.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'ألوان Material 3 للوضع النهاري والليلي والمريح للعين مع تحجيم الخطوط',
    language: 'kotlin',
    content: themeKt,
  },
  {
    id: 'mushaf-viewmodel',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/mushaf/MushafViewModel.kt',
    name: 'MushafViewModel.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'ربط MediaController، التكبير، ملء الشاشة، التخزين التلقائي، والتفسير',
    language: 'kotlin',
    content: mushafViewModel,
  },
  {
    id: 'mushaf-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/mushaf/MushafScreen.kt',
    name: 'MushafScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'شاشة المصحف الكاملة: وضع ملء الشاشة، تكبير باللمس، شريط القارئ والتفسير',
    language: 'kotlin',
    content: mushafScreen,
  },
  {
    id: 'tafsir-sheet',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/mushaf/TafsirBottomSheet.kt',
    name: 'TafsirBottomSheet.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'ورقة عرض تفسير الآية مع التبديل الفوري بين كتب التفسير المعتمدة',
    language: 'kotlin',
    content: tafsirBottomSheet,
  },
  {
    id: 'offline-sheet',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/mushaf/OfflineDownloadsSheet.kt',
    name: 'OfflineDownloadsSheet.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'إدارة الملفات المحملة بدون نت وخيار التحميل عبر Wi-Fi فقط وحذف السور',
    language: 'kotlin',
    content: offlineDownloadsSheet,
  },
  {
    id: 'khatmah-reminder-scheduler',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/khatmah/KhatmahReminderScheduler.kt',
    name: 'KhatmahReminderScheduler.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'جدولة التنبيه اليومي للختمة عبر AlarmManager بالساعة والدقيقة المحددة وإطلاق الإشعار الفوري للتجربة',
    language: 'kotlin',
    content: khatmahReminderScheduler,
  },
  {
    id: 'khatmah-reminder-receiver',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/khatmah/KhatmahReminderReceiver.kt',
    name: 'KhatmahReminderReceiver.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'استقبال منبه الختمة اليومية وعرض الإشعار بعدد الصفحات المقترحة لليوم وإعادة الجدولة لليوم التالي',
    language: 'kotlin',
    content: khatmahReminderReceiver,
  },
  {
    id: 'home-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/home/HomeScreen.kt',
    name: 'HomeScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'الشاشة الرئيسية بالرأس الزمردي الداكن، الورد اليومي، أوقات الصلاة، حصن المسلم، وإذاعة القرآن',
    language: 'kotlin',
    content: homeScreen,
  },
  {
    id: 'library-more-hubs',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/hub/LibraryAndMoreHubScreens.kt',
    name: 'LibraryAndMoreHubScreens.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'شاشات المكتبة والمزيد المجمعة لشريط التنقل السفلي الرباعي',
    language: 'kotlin',
    content: libraryAndMoreHubScreens,
  },
  {
    id: 'nav-host',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/navigation/RafiqNavHost.kt',
    name: 'RafiqNavHost.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'شريط التنقل السفلي الثابت (الرئيسية، المصحف، المكتبة، المزيد) مع التنقل المباشر من البطاقات',
    language: 'kotlin',
    content: rafiqNavHost,
  },
  {
    id: 'quran-text-comparator',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/domain/recitation/QuranTextComparator.kt',
    name: 'QuranTextComparator.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'تطبيع النص القرآني ومطابقة الكلمات بخوارزمية LCS مع إبراز الأخطاء والصواب',
    language: 'kotlin',
    content: quranTextComparator,
  },
  {
    id: 'speech-recognizer-manager',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/audio/QuranSpeechRecognizerManager.kt',
    name: 'QuranSpeechRecognizerManager.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'تغليف واجهة SpeechRecognizer الأصلية باللغة العربية مع قياس شدة الصوت',
    language: 'kotlin',
    content: quranSpeechRecognizerManager,
  },
  {
    id: 'recitation-viewmodel',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/recitation/RecitationViewModel.kt',
    name: 'RecitationViewModel.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'إدارة اختيار السورة/النطاق/الصفحة، صلاحية الميكروفون، وملخص التسميع',
    language: 'kotlin',
    content: recitationViewModel,
  },
  {
    id: 'tarteel-view',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/recitation/TarteelView.kt',
    name: 'TarteelView.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'مكون TarteelView المباشر باستخدام SpeechRecognizer و AnnotatedString لتلوين الأخطاء بالأحمر',
    language: 'kotlin',
    content: tarteelView,
  },
  {
    id: 'recitation-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/recitation/RecitationScreen.kt',
    name: 'RecitationScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'واجهة التسميع: طلب صلاحية RECORD_AUDIO، الميكروفون أو الكتابة، وتلوين الكلمات',
    language: 'kotlin',
    content: recitationScreen,
  },
  {
    id: 'prayer-models',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/model/PrayerModels.kt',
    name: 'PrayerModels.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'نماذج الصلوات، طرق الحساب، أصوات المؤذنين، وتخصيص كل صلاة وخيار «التكبيرات»',
    language: 'kotlin',
    content: prayerModels,
  },
  {
    id: 'prayer-calculator',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/domain/prayer/PrayerTimeCalculator.kt',
    name: 'PrayerTimeCalculator.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'حساب مواقيت الصلاة فلكياً مع التعديل اليدوي وحساب زاوية القبلة نحو الكعبة',
    language: 'kotlin',
    content: prayerTimeCalculator,
  },
  {
    id: 'prayer-preferences',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/preferences/PrayerPreferencesDataStore.kt',
    name: 'PrayerPreferencesDataStore.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'حفظ الموقع وطريقة الحساب والمؤذن لكل صلاة وخيار قلب الهاتف لإسكات الأذان',
    language: 'kotlin',
    content: prayerPreferences,
  },
  {
    id: 'facedown-detector',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/sensors/FaceDownSensorDetector.kt',
    name: 'FaceDownSensorDetector.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'مراقبة مستشعر التسارع لإيقاف صوت الأذان تلقائياً عند قلب الهاتف للأسفل',
    language: 'kotlin',
    content: faceDownDetector,
  },
  {
    id: 'ambient-light-monitor',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/sensors/AmbientLightMonitor.kt',
    name: 'AmbientLightMonitor.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'مراقبة مستشعر الإضاءة المحيطة (TYPE_LIGHT) لتفعيل الوضع الليلي وخفض السطوع تلقائياً',
    language: 'kotlin',
    content: ambientLightMonitor,
  },
  {
    id: 'qibla-compass-manager',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/sensors/QiblaCompassManager.kt',
    name: 'QiblaCompassManager.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'قراءة اتجاه البوصلة بسلاسة عبر RotationVector مع بديل Accelerometer + Magnetometer',
    language: 'kotlin',
    content: qiblaCompassManager,
  },
  {
    id: 'adhan-scheduler',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/prayer/AdhanScheduler.kt',
    name: 'AdhanScheduler.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'جدولة منبهات الصلاة الدقيقة في الخلفية عبر AlarmManager حتى في وضع السكون',
    language: 'kotlin',
    content: adhanScheduler,
  },
  {
    id: 'prayer-alarm-receiver',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/prayer/PrayerAlarmReceiver.kt',
    name: 'PrayerAlarmReceiver.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'استقبال منبه AlarmManager وإطلاق إشعار منبثق (Heads-up) وقت الصلاة وتشغيل الأذان',
    language: 'kotlin',
    content: prayerAlarmReceiver,
  },
  {
    id: 'adhan-boot-receiver',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/prayer/AdhanBootReceiver.kt',
    name: 'AdhanBootReceiver.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'إعادة جدولة مواقيت الأذان تلقائياً بعد إعادة تشغيل الهاتف أو تغيير الوقت',
    language: 'kotlin',
    content: adhanBootReceiver,
  },
  {
    id: 'adhan-playback-service',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/prayer/AdhanPlaybackService.kt',
    name: 'AdhanPlaybackService.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'خدمة Foreground للأذان بالخلفية مع FullScreenIntent وربط مستشعر قلب الهاتف',
    language: 'kotlin',
    content: adhanPlaybackService,
  },
  {
    id: 'adhan-runtime-state',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/prayer/AdhanRuntimeState.kt',
    name: 'AdhanRuntimeState.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'إدارة حالة الأذان النشطة المشتركة بين شاشة القفل وإشعار التطبيق المنفرد',
    language: 'kotlin',
    content: adhanRuntimeState,
  },
  {
    id: 'next-prayer-notification-service',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/prayer/NextPrayerNotificationService.kt',
    name: 'NextPrayerNotificationService.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'إشعار مستمر في شريط الهاتف باسم الصلاة القادمة وموعدها والعد التنازلي المتبقي عليها',
    language: 'kotlin',
    content: nextPrayerNotificationService,
  },
  {
    id: 'adhan-alert-activity',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/prayer/AdhanAlertActivity.kt',
    name: 'AdhanAlertActivity.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'الشاشة المنبثقة فوق القفل وقت الأذان مع الدعاء وزر «إغلاق للصلاة»',
    language: 'kotlin',
    content: adhanAlertActivity,
  },
  {
    id: 'prayer-viewmodel',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/prayer/PrayerViewModel.kt',
    name: 'PrayerViewModel.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'إدارة العد التنازلي، الموقع الجغرافي، التعديلات اليدوية، وبوصلة القبلة',
    language: 'kotlin',
    content: prayerViewModel,
  },
  {
    id: 'prayer-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/prayer/PrayerScreen.kt',
    name: 'PrayerScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'شاشة مواقيت الصلاة، بوصلة القبلة التفاعلية، وإعدادات المؤذنين وقلب الهاتف',
    language: 'kotlin',
    content: prayerScreen,
  },
  {
    id: 'radio-models',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/model/RadioModels.kt',
    name: 'RadioModels.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'محطات راديو القرآن المباشرة بروابط احتياطية ومحطات التلاوات المحفوظة بدون نت',
    language: 'kotlin',
    content: radioModels,
  },
  {
    id: 'network-observer',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/network/NetworkConnectivityObserver.kt',
    name: 'NetworkConnectivityObserver.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'مراقبة حالة الإنترنت لحظياً عبر ConnectivityManager.NetworkCallback',
    language: 'kotlin',
    content: networkConnectivityObserver,
  },
  {
    id: 'radio-viewmodel',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/radio/RadioViewModel.kt',
    name: 'RadioViewModel.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'إعادة الاتصال التلقائية وتحديث الرابط للبث المباشر، وتشغيل محطات بدون نت بالترتيب/عشوائي',
    language: 'kotlin',
    content: radioViewModel,
  },
  {
    id: 'radio-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/radio/RadioScreen.kt',
    name: 'RadioScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'واجهة راديو المصحف: تبويب البث المباشر وتبويب محطات بدون نت وأزرار المحطة التالية',
    language: 'kotlin',
    content: radioScreen,
  },
  {
    id: 'adhkar-models',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/model/AdhkarModels.kt',
    name: 'AdhkarModels.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'أذكار حصن المسلم المصنفة وأذكار المسبحة الإلكترونية',
    language: 'kotlin',
    content: adhkarModels,
  },
  {
    id: 'tasbih-preferences',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/preferences/TasbihPreferencesDataStore.kt',
    name: 'TasbihPreferencesDataStore.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'حفظ عدد المسبحة الحالي والهدف المختار والإجمالي التراكمي عبر DataStore',
    language: 'kotlin',
    content: tasbihPreferences,
  },
  {
    id: 'adhkar-viewmodel',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/adhkar/AdhkarAndMoreViewModel.kt',
    name: 'AdhkarAndMoreViewModel.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'إدارة عدادات حصن المسلم والمسبحة وتفضيلات الخطوط والثيم والأذان',
    language: 'kotlin',
    content: adhkarViewModel,
  },
  {
    id: 'adhkar-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/adhkar/AdhkarAndMoreScreen.kt',
    name: 'AdhkarAndMoreScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'شاشة أذكار حصن المسلم المصنفة والمسبحة الإلكترونية التفاعلية',
    language: 'kotlin',
    content: adhkarScreen,
  },
  {
    id: 'settings-viewmodel',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/settings/SettingsViewModel.kt',
    name: 'SettingsViewModel.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'إدارة جميع حالات التحكم بالمصحف والخطوط والمظهر والتنزيلات والأذان',
    language: 'kotlin',
    content: settingsViewModel,
  },
  {
    id: 'settings-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/settings/SettingsScreen.kt',
    name: 'SettingsScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'قسم الإعدادات المختص بكل حالات التحكم وبطاقة عن التطبيق والخصوصية بداخله',
    language: 'kotlin',
    content: settingsScreen,
  },
  {
    id: 'gradle-wrapper-props',
    path: 'RafiqAlQuran/gradle/wrapper/gradle-wrapper.properties',
    name: 'gradle-wrapper.properties',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'إعداد Gradle Wrapper الإصدار 8.10.2 المتوافق مع AGP 8.7.3',
    language: 'toml',
    content: gradleWrapperProperties,
  },
  {
    id: 'github-build-apk',
    path: 'RafiqAlQuran/.github/workflows/build-apk.yml',
    name: 'build-apk.yml',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'ملف GitHub Actions لنشر النسخة العامة فقط يدوياً أو عند وضع Tag إصدار',
    language: 'toml',
    content: buildApkWorkflow,
  },
  {
    id: 'github-build-beta-apk',
    path: 'RafiqAlQuran/.github/workflows/build-beta-apk.yml',
    name: 'build-beta-apk.yml',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'ملف GitHub Actions لبناء النسخة التجريبية الخاصة (com.rafiq.quran.beta) كـ Artifact لك وحدك',
    language: 'toml',
    content: buildBetaApkWorkflow,
  },
  {
    id: 'reading-database',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/db/ReadingDatabase.kt',
    name: 'ReadingDatabase.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'قاعدة بيانات Room لتخزين جلسات القراءة والعلامات المرجعية (Bookmarks) للآيات والصفحات',
    language: 'kotlin',
    content: readingDatabase,
  },
  {
    id: 'geo-location-directory',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/model/GeoLocationDirectory.kt',
    name: 'GeoLocationDirectory.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'دليل الدول والمحافظات والمدن العربية والعالمية بإحداثياتها لحساب مواقيت الصلاة',
    language: 'kotlin',
    content: geoLocationDirectory,
  },
  {
    id: 'hijri-calendar-manager',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/calendar/HijriCalendarManager.kt',
    name: 'HijriCalendarManager.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'إدارة التقويم الهجري والمناسبات الإسلامية والتحويل الفلكي للتاريخ',
    language: 'kotlin',
    content: hijriCalendarManager,
  },
  {
    id: 'notification-assets',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/prayer/NotificationAssets.kt',
    name: 'NotificationAssets.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'موارد وأيقونات إشعارات الصلاة والورد اليومي',
    language: 'kotlin',
    content: notificationAssets,
  },
  {
    id: 'developer-duaa-dialog',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/home/DeveloperDuaaDialog.kt',
    name: 'DeveloperDuaaDialog.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'نافذة تعريفية بمعد التطبيق والدعاء والصدقة الجارية',
    language: 'kotlin',
    content: developerDuaaDialog,
  },
  {
    id: 'hijri-calendar-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/calendar/HijriCalendarScreen.kt',
    name: 'HijriCalendarScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'واجهة التقويم الهجري والمناسبات الإسلامية والسنن المرتبطة بها',
    language: 'kotlin',
    content: hijriCalendarScreen,
  },
  {
    id: 'reading-stats-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/stats/ReadingStatsScreen.kt',
    name: 'ReadingStatsScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'شاشة إحصائيات القراءة الأسبوعية والصفحات والمدد الزمنية من قاعدة بيانات Room',
    language: 'kotlin',
    content: readingStatsScreen,
  },
  {
    id: 'splash-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/splash/SplashScreen.kt',
    name: 'SplashScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'شاشة الترحيب الافتتاحية بشعار رفيق القرآن والتحية قبل الدخول التلقائي لقارئ المصحف',
    language: 'kotlin',
    content: splashScreen,
  },
  {
    id: 'audio-boost-helper',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/audio/AudioBoostHelper.kt',
    name: 'AudioBoostHelper.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'تعزيز ورفع مستوى الصوت عبر LoudnessEnhancer وضمان مستوى صوت واضح للتلاوات والأذان والتفسير',
    language: 'kotlin',
    content: audioBoostHelper,
  },
  {
    id: 'app-update-checker',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/update/AppUpdateChecker.kt',
    name: 'AppUpdateChecker.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'التحقق التلقائي من التحديثات عبر GitHub Releases وتنزيل وتثبيت APK الجديد فوق المثبت دون حذف البيانات',
    language: 'kotlin',
    content: appUpdateChecker,
  },
  {
    id: 'file-paths-xml',
    path: 'RafiqAlQuran/app/src/main/res/xml/file_paths.xml',
    name: 'file_paths.xml',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'تعريف مسارات FileProvider الآمنة لتثبيت ملفات التحديث APK داخل التطبيق',
    language: 'xml',
    content: filePathsXml,
  },
  {
    id: 'version-json',
    path: 'RafiqAlQuran/version.json',
    name: 'version.json',
    group: 'إعداد Gradle والمانيفست',
    summaryAr: 'ملف بيانات الإصدار الحالي للتطبيق للتحقق من التحديثات التلقائية من GitHub',
    language: 'json',
    content: versionJson,
  },
  {
    id: 'mutashabihat-catalog',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/data/model/MutashabihatCatalog.kt',
    name: 'MutashabihatCatalog.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'موسوعة متشابهات القرآن اللفظية المعتمدة بـ ٣٠ مجموعة و٨٨ موضعاً بالرسم العثماني',
    language: 'kotlin',
    content: mutashabihatCatalog,
  },
  {
    id: 'mutashabihat-sheet-screen',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/ui/mushaf/MutashabihatSheetAndScreen.kt',
    name: 'MutashabihatSheetAndScreen.kt',
    group: 'واجهات Jetpack Compose',
    summaryAr: 'نافذة متشابهات الآية داخل المصحف وشاشة مستكشف المتشابهات الكامل مع الانتقال للصفحة',
    language: 'kotlin',
    content: mutashabihatSheetAndScreen,
  },
  {
    id: 'adhan-reschedule-worker',
    path: 'RafiqAlQuran/app/src/main/java/com/rafiq/quran/prayer/AdhanRescheduleWorker.kt',
    name: 'AdhanRescheduleWorker.kt',
    group: 'طبقة البيانات والصوتيات',
    summaryAr: 'مجدول WorkManager الدوري كل ٤ ساعات لإعادة جدولة منبهات الأذان وتخزين ملفات المؤذنين مسبقاً',
    language: 'kotlin',
    content: adhanRescheduleWorker,
  },
];
