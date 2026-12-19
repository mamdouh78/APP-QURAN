const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const OUT_DIR = path.join(ROOT, 'win-extra');
const SHEIKHS_DIR = path.join(OUT_DIR, 'الشيوخ');
const MUEZZINS_DIR = path.join(OUT_DIR, 'المؤذنين');

const SHEIKHS = [
  { folder: 'مشاري راشد العفاسي', id: 'Alafasy_128kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'محمود خليل الحصري', id: 'Husary_128kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'محمد صديق المنشاوي', id: 'Minshawy_Murattal_128kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'عبد الباسط عبد الصمد', id: 'Abdul_Basit_Murattal_192kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'ماهر المعيقلي', id: 'MaherAlMuaiqly128kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'محمد جبريل', id: 'Muhammad_Jibreel_128kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'سعود الشريم', id: 'Saood_ash-Shuraym_128kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'عبد الرحمن السديس', id: 'Abdurrahmaan_As-Sudais_192kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'ياسر الدوسري', id: 'Yasser_Ad-Dussary_128kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
  { folder: 'ناصر القطامي', id: 'Nasser_Alqatami_128kbps', note: 'تلاوة مرتلة — برواية حفص عن عاصم' },
];

const MUEZZINS = [
  'الشيخ علي أحمد ملا (الحرم المكي)',
  'الشيخ منصور الزهراني (الحرم النبوي)',
  'الشيخ فاروق حضراوي (الحرم المكي)',
  'الشيخ نايف فيدة (الحرم المكي)',
  'الشيخ علي أحمد ملا (مكة الكلاسيكي)',
  'مشاري راشد العفاسي (الكويت)',
  'مشاري راشد العفاسي (أذان الفجر)',
  'عبد الباسط عبد الصمد (مصر)',
  'الشيخ محمد رفعت (القاهرة)',
  'الشيخ مصطفى إسماعيل (مصر)',
  'الشيخ محمود علي البناء (القاهرة)',
  'الشيخ محمد صديق المنشاوي (مصر)',
  'الشيخ محمود خليل الحصري (القاهرة)',
  'الشيخ أبو العينين شعيشع (القاهرة)',
  'الشيخ سيد النقشبندي (مصر)',
  'الشيخ نصر الدين طوبار (مصر)',
  'الشيخ محمود الطوخي (مسجد الرفاعي)',
  'ناصر القطامي (الرياض)',
  'ياسر الدوسري (الحرم المكي)',
  'حمد الدغريري (جدة)',
  'الشيخ عمر القزابري (المغرب)',
  'الشيخ ناجي قزاز (المسجد الأقصى)',
  'التكبيرات',
];

function sanitizeFolderName(name) {
  return name.replace(/[<>:"/\\|?*]/g, '-').trim();
}

function build() {
  fs.rmSync(OUT_DIR, { recursive: true, force: true });
  fs.mkdirSync(SHEIKHS_DIR, { recursive: true });
  fs.mkdirSync(MUEZZINS_DIR, { recursive: true });

  for (const sheikh of SHEIKHS) {
    const dir = path.join(SHEIKHS_DIR, sanitizeFolderName(sheikh.folder));
    fs.mkdirSync(dir, { recursive: true });
    fs.writeFileSync(
      path.join(dir, 'معلومات القارئ.txt'),
      [
        `القارئ: ${sheikh.folder}`,
        `المعرف الصوتي: ${sheikh.id}`,
        `الوصف: ${sheikh.note}`,
        '',
        'يمكنك وضع ملفات التلاوة الصوتية (MP3) الخاصة بهذا الشيخ داخل هذا المجلد.',
      ].join('\r\n'),
      'utf8'
    );
  }

  const defaultAdhanSrc = path.join(ROOT, 'public', 'audio', 'adhan_makkah.mp3');
  const hasDefaultAdhan = fs.existsSync(defaultAdhanSrc);

  for (let i = 0; i < MUEZZINS.length; i += 1) {
    const name = MUEZZINS[i];
    const dir = path.join(MUEZZINS_DIR, sanitizeFolderName(name));
    fs.mkdirSync(dir, { recursive: true });
    fs.writeFileSync(
      path.join(dir, 'معلومات المؤذن.txt'),
      [
        `المؤذن: ${name}`,
        '',
        'يمكنك وضع ملف الأذان الصوتي (MP3) الخاص بهذا المؤذن داخل هذا المجلد.',
      ].join('\r\n'),
      'utf8'
    );
    if (i === 0 && hasDefaultAdhan) {
      fs.copyFileSync(defaultAdhanSrc, path.join(dir, 'adhan_makkah.mp3'));
    }
  }

  fs.writeFileSync(
    path.join(OUT_DIR, 'اقرأني.txt'),
    [
      'رفيق القرآن الكريم الشامل — نسخة الكمبيوتر (Windows)',
      '====================================================',
      '',
      'محتويات مجلد البرنامج:',
      '- RafiqAlQuran.exe : ملف تشغيل البرنامج (بأيقونة التطبيق وينشئ اختصاراً على سطح المكتب).',
      '- مجلد الشيوخ : يحتوي على مجلد مستقل لكل شيخ وقارئ.',
      '- مجلد المؤذنين : يحتوي على مجلد مستقل لكل مؤذن مع صوت أذان الحرم المكي الافتراضي.',
      '- RafiqAlQuran_Data : مجلد لحفظ الإعدادات والعلامات المرجعية محلياً.',
      '',
      'ملاحظة: يمكنك فتح مجلد الشيوخ أو المؤذنين أو إنشاء اختصار جديد على سطح المكتب مباشرةً',
      'من أيقونة البرنامج بجانب الساعة في شريط المهام.',
    ].join('\r\n'),
    'utf8'
  );

  console.log(
    `Prepared win-extra: ${SHEIKHS.length} sheikh folders, ${MUEZZINS.length} muezzin folders (default adhan copied: ${hasDefaultAdhan}).`
  );
}

build();
