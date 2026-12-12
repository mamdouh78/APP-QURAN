export interface PhaseSpec {
  phaseNumber: number;
  title: string;
  status: 'مكتملة بالكود' | 'مخطط لها';
  scopeSummary: string;
  androidApis: string[];
  deliverables: string[];
}

export const PROJECT_PHASES: PhaseSpec[] = [
  {
    phaseNumber: 1,
    title: 'المرحلة الأولى: نواة المشروع، المصحف، الصوتيات، التخزين دون نت، والتفسير',
    status: 'مكتملة بالكود',
    scopeSummary:
      'إعداد مشروع Android Studio بـ Kotlin وJetpack Compose، نظام الثيمات (نهاري، ليلي، مريح للعين) وتحجيم الخطوط، قارئ المصحف بملء الشاشة والتكبير، حفظ آخر موضع تلقائياً، خدمة Media3 للتلاوة بعدة قراء وروايات، التخزين التلقائي دون إنترنت مع خيار Wi-Fi فقط، وتفسير الآيات المتعدد.',
    androidApis: ['Jetpack Compose M3', 'Media3 ExoPlayer', 'DataStore Preferences', 'OkHttp', 'WindowInsetsControllerCompat'],
    deliverables: [
      'بنية Gradle كاملة + AndroidManifest.xml بـ Foreground Service وRTL',
      'MushafScreen بملء الشاشة وتكبير باللمس وحفظ الموضع التلقائي',
      'QuranAudioService + OfflineAudioManager مع إدارة الحذف وWi-Fi فقط',
      'TafsirBottomSheet للتبديل بين التفسير الميسر والسعدي وابن كثير',
    ],
  },
  {
    phaseNumber: 2,
    title: 'المرحلة الثانية: تسميع القرآن الكريم والميكروفون',
    status: 'مكتملة بالكود',
    scopeSummary:
      'اختيار سورة أو نطاق آيات أو صفحة للتسميع، استخدام واجهة SpeechRecognizer الأصلية مع طلب صلاحية RECORD_AUDIO، وتطبيع النص العربي ومقارنته لإبراز الكلمات غير المطابقة وعرض الصواب وملخص الدقة.',
    androidApis: ['android.speech.SpeechRecognizer', 'ActivityResultContracts.RequestPermission', 'Arabic Normalizer & Diff Engine'],
    deliverables: [
      'شاشة تحديد السورة أو نطاق الآيات أو رقم الصفحة',
      'التعرف الصوتي المباشر + وضع التصحيح بالكتابة',
      'تلوين الكلمات المطابقة والمفقودة والزائدة مع توضيح الصواب',
      'بطاقة ملخص الجلسة وحفظ سجل التسميع',
    ],
  },
  {
    phaseNumber: 3,
    title: 'المرحلة الثالثة: مواقيت الصلاة، الأذان في الخلفية، والقبلة',
    status: 'مكتملة بالكود',
    scopeSummary:
      'حساب مواقيت الصلاة حسب الموقع الجغرافي أو الضبط اليدوي وطرق الحساب المعتمدة، جدولة الأذان في الخلفية، شاشة منبثقة وقت الأذان مع خيار «التكبيرات (٤ تكبيرات)»، إيقاف الأذان عند قلب الهاتف (Face Down)، وبوصلة القبلة.',
    androidApis: ['AlarmManager (setExactAndAllowWhileIdle)', 'FusedLocationProviderClient', 'SensorManager (Accelerometer & RotationVector)', 'FullScreenIntent'],
    deliverables: [
      'حساب المواقيت والعد التنازلي للصلاة التالية',
      'اختيار المؤذن لكل صلاة + خيار التكبيرات (٤ تكبيرات فقط)',
      'شاشة الأذان المنبثقة فوق القفل مع زر «إغلاق للصلاة» ومستشعر قلب الهاتف',
      'بوصلة القبلة بدقة مستشعرات الاتجاه',
    ],
  },
  {
    phaseNumber: 4,
    title: 'المرحلة الرابعة: راديو المصحف (بث مباشر ومحطات بدون نت)',
    status: 'مكتملة بالكود',
    scopeSummary:
      'تبويب بث مباشر لعدة إذاعات قرآنية مع إعادة اتصال تلقائي وتحديث الرابط وعرض حالة الاتصال، وتبويب «محطات بدون نت» لتشغيل التلاوات المحفوظة محلياً بالتسلسل أو عشوائياً.',
    androidApis: ['Media3 ExoPlayer HLS/MP3', 'ConnectivityManager.NetworkCallback', 'MediaLibraryService'],
    deliverables: [
      'تبويب البث المباشر مع حالات: متصل / جاري إعادة الاتصال / لا يوجد إنترنت',
      'مؤقت إعادة المحاولة التلقائي وتحديث رابط البث عند الانقطاع',
      'تبويب محطات بدون نت (محطة قارئ معين / محطة المحفوظات)',
      'أزرار تشغيل/إيقاف والمحطة التالية من الإشعار والتطبيق',
    ],
  },
  {
    phaseNumber: 5,
    title: 'المرحلة الخامسة: حصن المسلم، المسبحة الإلكترونية، ومعلومات التطبيق',
    status: 'مكتملة بالكود',
    scopeSummary:
      'أذكار حصن المسلم مصنفة مع عدادات تكرار واهتزاز لطيف، مسبحة إلكترونية بعداد وحفظ وتصفير وتحديد هدف، وصفحة الإعدادات الكاملة ومعلومات التطبيق والمصادر وسياسة الخصوصية.',
    androidApis: ['Room / Local JSON Assets', 'VibratorManager / HapticFeedback', 'DataStore'],
    deliverables: [
      'موسوعة حصن المسلم مصنفة حسب الأبواب مع عداد لكل ذكر',
      'المسبحة الإلكترونية مع حفظ التقدم وتحديد الهدف والتصفير',
      'شاشة الإعدادات الموحدة (الخط، الثيم، قلب الهاتف، التخزين)',
      'صفحة عن التطبيق، رقم الإصدار، المصادر الشرعية، وسياسة الخصوصية',
    ],
  },
];
