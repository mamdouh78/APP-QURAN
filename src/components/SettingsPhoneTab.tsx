import { useState } from 'react';
import { BookOpen, ChevronDown, ChevronLeft, ChevronUp, CloudDownload, HardDrive, MoonStar, Sparkles, Trash2 } from 'lucide-react';
import { AppIcon } from './AppIcon';
import type { MushafEditionId } from '../utils/mushafStore';

export type { MushafEditionId };

export type PhoneTheme =
  | 'light'
  | 'eye-comfort'
  | 'parchment'
  | 'mint'
  | 'alazhar'
  | 'shamarly'
  | 'andalus'
  | 'dark'
  | 'amoled';
export type AppColorTheme =
  | 'teal'
  | 'gold'
  | 'madinah'
  | 'blue'
  | 'burgundy'
  | 'makkah'
  | 'olive'
  | 'indigo'
  | 'copper'
  | 'purple';
export type IslamicPatternStyle = 'classic' | 'geometric' | 'andalusian' | 'none';
export type FontStyle =
  | 'uthmani'
  | 'madinah'
  | 'amiri'
  | 'naskh'
  | 'lateef'
  | 'ruqaa'
  | 'elmessiri'
  | 'kufi'
  | 'cairo'
  | 'tajawal'
  | 'almarai'
  | 'sans';

export const APPROVED_MUSHAF_EDITIONS: Array<{
  id: MushafEditionId;
  name: string;
  shortLabel: string;
  badge: string;
  publisher: string;
  description: string;
}> = [
  {
    id: 'madinah-scanned',
    name: 'مصحف المدينة المنورة (طبعة مجمع الملك فهد)',
    shortLabel: 'مصحف المدينة (١٥ سطر)',
    badge: '١٥ سطراً ثابتاً',
    publisher: 'مجمع الملك فهد لطباعة المصحف الشريف',
    description: 'النسخة المطابقة للمصحف الورقي (١٥ سطراً لكل صفحة) لضمان ثبات مواضع الكلمات وأرقام الآيات تماماً مثل المصحف المطبوع.'
  },
  {
    id: 'madinah-digital',
    name: 'المصحف المبرمج / العادي (النص الرقمي المتدفق)',
    shortLabel: 'الرقمي المتدفق',
    badge: 'بحث + تكبير حر',
    publisher: 'الرسم العثماني القياسي المتدفق',
    description: 'نص رقمي متدفق يتجاوب مع حجم الخط والبحث السريع داخل الصفحة والسورة بكل حرية.'
  },
  {
    id: 'tajweed-colored',
    name: 'مصحف التجويد الملون',
    shortLabel: 'التجويد الملون',
    badge: 'ملون بالأحكام',
    publisher: 'دار المعرفة — ألوان أحكام التجويد المعتمدة',
    description: 'يميز أحكام التجويد بألوان واضحة: الأحمر للمدود، الأخضر للغنة والإخفاء، والأزرق للقلقلة.'
  },
  {
    id: 'warsh',
    name: 'مصحف رواية ورش عن نافع',
    shortLabel: 'رواية ورش',
    badge: 'المغاربي / ورش',
    publisher: 'برواية الإمام ورش عن نافع من طريق الأزرق',
    description: 'النص الكامل والضبط الخاص برواية الإمام ورش عن نافع المعتمدة في المغرب العربي.'
  },
  {
    id: 'qalun',
    name: 'مصحف رواية قالون عن نافع',
    shortLabel: 'رواية قالون',
    badge: 'الدار الجماهيرية',
    publisher: 'طبعة الدار الجماهيرية — برواية قالون عن نافع',
    description: 'النص الكامل برواية الإمام قالون عن نافع المدني المعتمدة في ليبيا وتونس.'
  },
  {
    id: 'shubah',
    name: 'مصحف رواية شعبة عن عاصم',
    shortLabel: 'رواية شعبة',
    badge: 'متواترة معتمدة',
    publisher: 'برواية الإمام شعبة بن عياش عن عاصم الكوفي',
    description: 'إحدى الروايتين المتواترتين عن الإمام عاصم الكوفي بضبطها المعتمد.'
  },
  {
    id: 'dori',
    name: 'مصحف رواية الدوري عن أبي عمرو',
    shortLabel: 'رواية الدوري',
    badge: 'أبي عمرو البصري',
    publisher: 'برواية الإمام الدوري عن أبي عمرو البصري',
    description: 'الرواية المشهورة في السودان وشرق إفريقيا عن الإمام أبي عمرو البصري.'
  },
  {
    id: 'soosi',
    name: 'مصحف رواية السوسي عن أبي عمرو',
    shortLabel: 'رواية السوسي',
    badge: 'أبي عمرو البصري',
    publisher: 'برواية الإمام السوسي عن أبي عمرو البصري',
    description: 'الرواية المتواترة الثانية عن الإمام أبي عمرو البصري.'
  },
  {
    id: 'bazzi',
    name: 'مصحف رواية البزي عن ابن كثير',
    shortLabel: 'رواية البزي',
    badge: 'قراءة مكة',
    publisher: 'برواية الإمام البزي عن ابن كثير المكي',
    description: 'قراءة أهل مكة المكرمة الموثقة برواية الإمام البزي عن ابن كثير.'
  },
  {
    id: 'qunbul',
    name: 'مصحف رواية قنبل عن ابن كثير',
    shortLabel: 'رواية قنبل',
    badge: 'قراءة مكة',
    publisher: 'برواية الإمام قنبل عن ابن كثير المكي',
    description: 'الرواية المتواترة الثانية عن الإمام ابن كثير إمام قراء مكة المكرمة.'
  },
];

export function getFontClassName(font: FontStyle): string {
  switch (font) {
    case 'uthmani':
      return 'font-quran';
    case 'madinah':
      return 'font-madinah';
    case 'amiri':
      return 'font-amiri';
    case 'naskh':
      return 'font-naskh';
    case 'lateef':
      return 'font-lateef';
    case 'ruqaa':
      return 'font-ruqaa';
    case 'elmessiri':
      return 'font-elmessiri';
    case 'kufi':
      return 'font-kufi';
    case 'cairo':
      return 'font-cairo';
    case 'tajawal':
      return 'font-tajawal';
    case 'almarai':
      return 'font-almarai';
    default:
      return 'font-sans';
  }
}

interface Props {
  palette: {
    bg: string;
    surface: string;
    card: string;
    text: string;
    muted: string;
    accent: string;
    chipActive: string;
    chipIdle: string;
    primaryBg: string;
  };
  phoneTheme: PhoneTheme;
  onChangeTheme: (theme: PhoneTheme) => void;
  colorTheme: AppColorTheme;
  onChangeColorTheme: (color: AppColorTheme) => void;
  fontStyle: FontStyle;
  onChangeFontStyle: (font: FontStyle) => void;
  mushafEdition: MushafEditionId;
  onChangeMushafEdition: (edition: MushafEditionId) => void;
  islamicPatternEnabled: boolean;
  onToggleIslamicPattern: (v: boolean) => void;
  islamicPatternStyle: IslamicPatternStyle;
  onChangeIslamicPatternStyle: (style: IslamicPatternStyle) => void;
  autoNightMode: boolean;
  onToggleAutoNightMode: (v: boolean) => void;
  autoNightThreshold: number;
  onChangeAutoNightThreshold: (lux: number) => void;
  ambientLux: number;
  onChangeAmbientLux: (lux: number) => void;
  isAutoNightActive: boolean;
  zoomScale: number;
  onChangeZoom: (scale: number) => void;
  keepScreenOn: boolean;
  onToggleKeepScreenOn: (v: boolean) => void;
  hapticTurn: boolean;
  onToggleHapticTurn: (v: boolean) => void;
  wifiOnly: boolean;
  onToggleWifiOnly: (v: boolean) => void;
  autoCache: boolean;
  onToggleAutoCache: (v: boolean) => void;
  dataSaverAudio?: boolean;
  onToggleDataSaverAudio?: (v: boolean) => void;
  autoPlayBismillah?: boolean;
  onToggleAutoPlayBismillah?: (v: boolean) => void;
  autoPlayIstiadhah?: boolean;
  onToggleAutoPlayIstiadhah?: (v: boolean) => void;
  sleepTimerMinutes?: number;
  sleepTimerRemainingSec?: number;
  onSetSleepTimer?: (minutes: number) => void;
  selectedReciterId?: string;
  favoriteReciterIds?: string[];
  reciters?: ReadonlyArray<{ id: string; name: string }>;
  onChangeReciter?: (id: string) => void;
  flipToSilence: boolean;
  onToggleFlipToSilence: (v: boolean) => void;
  flashWithAdhan?: boolean;
  onToggleFlashWithAdhan?: (v: boolean) => void;
  vibrateWithAdhan?: boolean;
  onToggleVibrateWithAdhan?: (v: boolean) => void;
  shortAdhan: boolean;
  onToggleShortAdhan: (v: boolean) => void;
  showNextPrayerNotif?: boolean;
  onToggleNextPrayerNotif?: (v: boolean) => void;
  mushafDownloadedCount: number;
  mushafDownloading: boolean;
  mushafDownloadProgress: number;
  onDownloadFullMushaf: () => void;
  onDeleteFullMushaf: () => void;
  cachedAudioCount: number;
  totalStorageMb: string;
  onOpenStorageManagement: () => void;
  onClearAllAudio: () => void;
  onOpenDeveloperInfo?: () => void;
}

export const PHONE_THEMES: Array<{
  id: PhoneTheme;
  label: string;
  desc: string;
  previewClass: string;
}> = [
  { id: 'eye-comfort', label: 'ورق المصحف', desc: 'مريح للعين', previewClass: 'bg-[#F5EFE0] border-[#D4C39A]' },
  { id: 'light', label: 'نهاري ناصع', desc: 'إضاءة واضحة', previewClass: 'bg-white border-slate-300' },
  { id: 'parchment', label: 'رق عتيق', desc: 'تراثي دافئ', previewClass: 'bg-[#EFE3C8] border-[#C9A86A]' },
  { id: 'mint', label: 'زمردي هادئ', desc: 'مريح للأعصاب', previewClass: 'bg-[#E9F3EE] border-[#9EC7B5]' },
  { id: 'alazhar', label: 'مصحف الأزهر', desc: 'طابع مصري أصيل', previewClass: 'bg-[#F2F6EE] border-[#3F6B4B]' },
  { id: 'shamarly', label: 'مصحف الشمرلي', desc: 'ورق كريمي دافئ', previewClass: 'bg-[#F8F1E1] border-[#B48A3B]' },
  { id: 'andalus', label: 'المخطوط الأندلسي', desc: 'عاجي بإطار زمردي', previewClass: 'bg-[#F4EEE0] border-[#1F6A56]' },
  { id: 'dark', label: 'ليلي هادئ', desc: 'كحلي داكن', previewClass: 'bg-[#131C26] border-slate-700' },
  { id: 'amoled', label: 'داكن جداً', desc: 'أسود ليلي', previewClass: 'bg-black border-neutral-800' },
];

export const COLOR_THEMES: Array<{ id: AppColorTheme; label: string; swatchClass: string }> = [
  { id: 'teal', label: 'الزمردي', swatchClass: 'bg-teal-700' },
  { id: 'gold', label: 'الذهبي', swatchClass: 'bg-amber-700' },
  { id: 'madinah', label: 'الحرم', swatchClass: 'bg-green-700' },
  { id: 'blue', label: 'الدمشقي', swatchClass: 'bg-blue-700' },
  { id: 'burgundy', label: 'العنابي', swatchClass: 'bg-rose-800' },
  { id: 'makkah', label: 'الكعبة', swatchClass: 'bg-neutral-900 ring-1 ring-amber-400' },
  { id: 'olive', label: 'الزيتوني', swatchClass: 'bg-lime-800' },
  { id: 'indigo', label: 'الأندلسي', swatchClass: 'bg-indigo-700' },
  { id: 'copper', label: 'المملوكي', swatchClass: 'bg-orange-800' },
  { id: 'purple', label: 'الحجازي', swatchClass: 'bg-purple-800' },
];

const PATTERN_STYLES: Array<{ id: IslamicPatternStyle; label: string }> = [
  { id: 'classic', label: 'زخرفة مصحف المدينة' },
  { id: 'geometric', label: 'نجمة ثمانية' },
  { id: 'andalusian', label: 'نقش أندلسي' },
  { id: 'none', label: 'إطار بسيط' },
];

export const FONT_CHOICES: Array<{ id: FontStyle; label: string; subtitle: string }> = [
  { id: 'uthmani', label: 'العثماني الأصيل', subtitle: 'رسم المصحف الشريف' },
  { id: 'madinah', label: 'مصحف المدينة', subtitle: 'شهرزاد واضح ومشكول' },
  { id: 'amiri', label: 'الأميري الفاخر', subtitle: 'تراثي متزن وأنيق' },
  { id: 'naskh', label: 'النسخ الواضح', subtitle: 'مريح للقراءة الطويلة' },
  { id: 'lateef', label: 'خط لطيف', subtitle: 'رشيق ومدور الحروف' },
  { id: 'ruqaa', label: 'الرقعة المزخرف', subtitle: 'لمسة خطاط أصيلة' },
  { id: 'elmessiri', label: 'المسيري الكلاسيكي', subtitle: 'عربي متقن متباين' },
  { id: 'kufi', label: 'الكوفي الأنيق', subtitle: 'زخرفي مميز' },
  { id: 'cairo', label: 'القاهرة العصري', subtitle: 'واضح وعالي التباين' },
  { id: 'tajawal', label: 'تجوال الهادئ', subtitle: 'بسيط وخفيف للعين' },
  { id: 'almarai', label: 'المرعي الدقيق', subtitle: 'متناسق للشاشات' },
  { id: 'sans', label: 'الحديث الواضح', subtitle: 'خط نظام واضح' },
];

export function SettingsPhoneTab({
  palette,
  phoneTheme,
  onChangeTheme,
  colorTheme,
  onChangeColorTheme,
  fontStyle,
  onChangeFontStyle,
  mushafEdition,
  onChangeMushafEdition,
  islamicPatternEnabled,
  onToggleIslamicPattern,
  islamicPatternStyle,
  onChangeIslamicPatternStyle,
  autoNightMode,
  onToggleAutoNightMode,
  autoNightThreshold,
  onChangeAutoNightThreshold,
  ambientLux,
  onChangeAmbientLux,
  isAutoNightActive,
  zoomScale,
  onChangeZoom,
  keepScreenOn,
  onToggleKeepScreenOn,
  hapticTurn,
  onToggleHapticTurn,
  wifiOnly,
  onToggleWifiOnly,
  autoCache,
  onToggleAutoCache,
  dataSaverAudio = false,
  onToggleDataSaverAudio,
  autoPlayBismillah = true,
  onToggleAutoPlayBismillah,
  autoPlayIstiadhah = false,
  onToggleAutoPlayIstiadhah,
  sleepTimerMinutes = 0,
  sleepTimerRemainingSec = 0,
  onSetSleepTimer,
  selectedReciterId,
  favoriteReciterIds = [],
  reciters,
  onChangeReciter,
  flipToSilence,
  onToggleFlipToSilence,
  flashWithAdhan = true,
  onToggleFlashWithAdhan,
  vibrateWithAdhan = true,
  onToggleVibrateWithAdhan,
  shortAdhan,
  onToggleShortAdhan,
  showNextPrayerNotif = true,
  onToggleNextPrayerNotif,
  mushafDownloadedCount,
  mushafDownloading,
  mushafDownloadProgress,
  onDownloadFullMushaf,
  onDeleteFullMushaf,
  cachedAudioCount,
  totalStorageMb,
  onOpenStorageManagement,
  onClearAllAudio,
  onOpenDeveloperInfo,
}: Props) {
  const [showAbout, setShowAbout] = useState(true);
  const currentFontClass = getFontClassName(fontStyle);

  return (
    <div className="flex-1 overflow-y-auto px-3.5 py-3 space-y-3">
      <div>
        <div className="text-sm font-bold">الإعدادات والتحكم الكامل</div>
        <div className={`text-[11px] ${palette.muted}`}>
          ١٢ خطاً للمصحف، {PHONE_THEMES.length} ثيمات للقراءة، و{COLOR_THEMES.length} ألوان للهوية الإسلامية
        </div>
      </div>

      {/* ١. ثيمات المظهر وألوان التطبيق */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-3`}>
        <div className="space-y-1.5">
          <div className="text-xs font-bold">ثيمات الخلفية والقراءة ({PHONE_THEMES.length} ثيمات)</div>
          <div className="grid grid-cols-3 gap-1.5">
            {PHONE_THEMES.map((item) => {
              const active = phoneTheme === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onChangeTheme(item.id)}
                  className={`p-2 rounded-xl border text-right transition-all flex flex-col gap-1 ${
                    active
                      ? `${palette.chipActive} border-transparent ring-2 ring-amber-400/60`
                      : `${palette.chipIdle} border-black/10 hover:opacity-90`
                  }`}
                >
                  <div className="flex items-center justify-between w-full">
                    <span className={`w-4 h-4 rounded-full border shrink-0 ${item.previewClass}`} />
                    {active && <span className="text-[10px] font-bold">✓</span>}
                  </div>
                  <div className="text-[11px] font-bold truncate">{item.label}</div>
                  <div className="text-[9px] opacity-80 truncate">{item.desc}</div>
                </button>
              );
            })}
          </div>
        </div>

        <div className="space-y-1.5 pt-2 border-t border-black/10">
          <div className="text-[11px] font-semibold">ثيمات ألوان التطبيق ({COLOR_THEMES.length} ألوان)</div>
          <div className="grid grid-cols-5 gap-1.5">
            {COLOR_THEMES.map((c) => {
              const active = colorTheme === c.id;
              return (
                <button
                  key={c.id}
                  type="button"
                  onClick={() => onChangeColorTheme(c.id)}
                  className={`flex flex-col items-center gap-1 p-1.5 rounded-lg border text-[10px] transition-all ${
                    active ? 'border-current ring-2 ring-current/35 font-bold bg-black/5 dark:bg-white/10' : 'border-black/10 opacity-85 hover:opacity-100'
                  }`}
                >
                  <span className={`w-4 h-4 rounded-full shadow-xs ${c.swatchClass}`} />
                  <span className="truncate w-full text-center">{c.label}</span>
                </button>
              );
            })}
          </div>
        </div>
      </div>

      {/* ٢. القراءة الليلية التلقائية بمستشعر الضوء */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5`}>
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-1.5">
            <MoonStar className={`w-4 h-4 -scale-x-100 ${palette.accent}`} />
            <div>
              <div className="text-xs font-bold">القراءة الليلية التلقائية (مستشعر الضوء)</div>
              <div className={`text-[10px] ${palette.muted}`}>
                ضبط الثيم والسطوع تلقائياً حسب إضاءة الغرفة ({ambientLux} Lux)
              </div>
            </div>
          </div>
          <input
            type="checkbox"
            checked={autoNightMode}
            onChange={(e) => onToggleAutoNightMode(e.target.checked)}
            className="accent-teal-700"
          />
        </div>

        {autoNightMode && (
          <div className="space-y-2 pt-1.5 border-t border-black/10 text-[11px]">
            <div className="flex items-center justify-between">
              <span>الحالة الآن:</span>
              <span className={`font-bold ${isAutoNightActive ? 'text-amber-500' : palette.accent}`}>
                {isAutoNightActive ? 'إضاءة خافتة — الوضع الليلي نشط' : 'إضاءة جيدة — الثيم المعتاد'}
              </span>
            </div>
            <div>
              <div className="flex justify-between mb-1">
                <span>إضاءة الغرفة المحاكاة (Sensor.TYPE_LIGHT)</span>
                <span className="font-code tabular-nums">{ambientLux} Lux</span>
              </div>
              <input
                type="range"
                min={0}
                max={200}
                step={1}
                value={ambientLux}
                onChange={(e) => onChangeAmbientLux(Number(e.target.value))}
                className="w-full accent-teal-700"
              />
            </div>
            <div>
              <div className="flex justify-between mb-1">
                <span>حساسية التحويل الليلي (عتبة التفعيل)</span>
                <span className="font-code tabular-nums">{autoNightThreshold} Lux</span>
              </div>
              <input
                type="range"
                min={5}
                max={80}
                step={5}
                value={autoNightThreshold}
                onChange={(e) => onChangeAutoNightThreshold(Number(e.target.value))}
                className="w-full accent-teal-700"
              />
            </div>
          </div>
        )}
      </div>

      {/* مكتبة المصاحف المعتمدة والمتعددة */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5`}>
        <div className="flex items-center justify-between gap-1.5 text-xs font-bold">
          <span className="inline-flex items-center gap-1.5">
            <BookOpen className={`w-3.5 h-3.5 ${palette.accent}`} />
            <span>مكتبة المصاحف المعتمدة ({APPROVED_MUSHAF_EDITIONS.length} طبعات)</span>
          </span>
          <span className={`text-[10px] font-normal ${palette.muted}`}>
            اختر طبعة المصحف
          </span>
        </div>
        <div className={`text-[11px] ${palette.muted}`}>
          يُحفظ اختيارك للمصحف تلقائياً وبشكل دائم. ويتيح مصحف المدينة المنورة المصور (15 سطر) ثبات مكان الكلمات والآيات تماماً مثل المصحف الورقي.
        </div>
        <div className="rounded-lg px-2.5 py-1.5 bg-amber-500/10 border border-amber-500/25 text-[11px] font-bold text-amber-700 dark:text-amber-300">
          المصحف المفعّل الآن:{' '}
          {APPROVED_MUSHAF_EDITIONS.find((e) => e.id === mushafEdition)?.name}
        </div>
        <div className="space-y-1.5">
          {APPROVED_MUSHAF_EDITIONS.map((ed) => {
            const active = mushafEdition === ed.id;
            return (
              <button
                key={ed.id}
                type="button"
                onClick={() => onChangeMushafEdition(ed.id)}
                className={`w-full p-2.5 rounded-xl text-right transition-all border flex flex-col gap-1 ${
                  active
                    ? `${palette.chipActive} border-transparent ring-2 ring-amber-400/60 font-bold`
                    : `${palette.chipIdle} border-black/10 hover:opacity-95`
                }`}
              >
                <div className="flex items-center justify-between w-full">
                  <span className="text-xs font-bold">{ed.name}</span>
                  {active && <span className="text-[11px] text-amber-500 font-bold">✓ مفعل</span>}
                </div>
                <div className="text-[10px] opacity-80">{ed.publisher}</div>
                <div className="text-[10px] opacity-70 leading-relaxed">{ed.description}</div>
              </button>
            );
          })}
        </div>
      </div>

      {/* ٣. الخطوط والزخرفة والنقش الإسلامي */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5`}>
        <div className="flex items-center justify-between gap-1.5 text-xs font-bold">
          <span className="inline-flex items-center gap-1.5">
            <Sparkles className={`w-3.5 h-3.5 ${palette.accent}`} />
            <span>خطوط المصحف الشريف ({FONT_CHOICES.length} خطوط)</span>
          </span>
          <span className={`text-[10px] font-normal ${palette.muted}`}>
            معاينة مباشرة
          </span>
        </div>

        {/* معاينة حية لخط المصحف المختار */}
        <div className="rounded-xl p-2.5 border border-[#C9A243]/35 bg-amber-500/5 text-center space-y-1">
          <div
            className={`${currentFontClass} leading-loose transition-all`}
            style={{ fontSize: `${Math.round(16 * Math.min(1.6, Math.max(0.85, zoomScale)))}px` }}
          >
            بِسْمِ <span className="text-rose-600 dark:text-rose-400 font-bold">اللَّهِ</span> الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ الْحَمْدُ <span className="text-rose-600 dark:text-rose-400 font-bold">لِلَّهِ</span> رَبِّ الْعَالَمِينَ ﴿٢﴾
          </div>
          <div className={`text-[10px] ${palette.muted}`}>
            الخط الحالي: {FONT_CHOICES.find((f) => f.id === fontStyle)?.label}
          </div>
        </div>

        <div className="grid grid-cols-2 gap-1.5">
          {FONT_CHOICES.map((item) => {
            const active = fontStyle === item.id;
            const itemFontClass = getFontClassName(item.id);
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onChangeFontStyle(item.id)}
                className={`py-2 px-2.5 rounded-xl text-right transition-all border ${
                  active
                    ? `${palette.chipActive} border-transparent ring-1 ring-amber-400/50`
                    : `${palette.chipIdle} border-black/5 hover:opacity-95`
                }`}
              >
                <div className={`${itemFontClass} text-xs font-bold truncate`}>{item.label}</div>
                <div className="text-[9px] opacity-80 truncate">{item.subtitle}</div>
              </button>
            );
          })}
        </div>

        <div>
          <div className="flex justify-between text-[11px] mb-1">
            <span>حجم خط المصحف</span>
            <span className="font-code tabular-nums">{Math.round(zoomScale * 100)}%</span>
          </div>
          <input
            type="range"
            min={0.85}
            max={2.2}
            step={0.05}
            value={zoomScale}
            onChange={(e) => onChangeZoom(Number(e.target.value))}
            className="w-full accent-teal-700"
          />
        </div>

        <div className="pt-1.5 border-t border-black/10 space-y-2">
          <label className="flex items-center justify-between text-[11px] cursor-pointer">
            <span className="font-semibold">تفعيل الزخرفة والنقش الإسلامي للمصحف</span>
            <input
              type="checkbox"
              checked={islamicPatternEnabled}
              onChange={(e) => onToggleIslamicPattern(e.target.checked)}
              className="accent-teal-700"
            />
          </label>
          {islamicPatternEnabled && (
            <div className="grid grid-cols-2 gap-1.5">
              {PATTERN_STYLES.map((st) => (
                <button
                  key={st.id}
                  type="button"
                  onClick={() => onChangeIslamicPatternStyle(st.id)}
                  className={`py-1.5 px-2 rounded text-[11px] truncate ${
                    islamicPatternStyle === st.id ? palette.chipActive : palette.chipIdle
                  }`}
                >
                  {st.label}
                </button>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* ٤. المصحف الكامل والقراءة */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-2`}>
        <div className="text-xs font-bold">المصحف الكامل والقراءة</div>

        <label className="flex items-center justify-between text-[11px] cursor-pointer">
          <span>إبقاء الشاشة مضاءة أثناء التلاوة</span>
          <input
            type="checkbox"
            checked={keepScreenOn}
            onChange={(e) => onToggleKeepScreenOn(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        <label className="flex items-center justify-between text-[11px] cursor-pointer">
          <span>استجابة لمسية عند تقليب الصفحات</span>
          <input
            type="checkbox"
            checked={hapticTurn}
            onChange={(e) => onToggleHapticTurn(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        <div className="pt-1.5 border-t border-black/10 space-y-1.5">
          <div className="flex items-center justify-between text-[11px]">
            <span>المصحف الكامل (٦٠٤ صفحة)</span>
            <span className={`font-code tabular-nums ${palette.accent}`}>
              {mushafDownloadedCount >= 604 ? 'محفوظ بالكامل' : `${mushafDownloadedCount}/604`}
            </span>
          </div>
          {mushafDownloading && (
            <div className="w-full h-1.5 rounded bg-black/10 overflow-hidden">
              <div
                className={`h-full ${palette.primaryBg} transition-all`}
                style={{ width: `${mushafDownloadProgress}%` }}
              />
            </div>
          )}
          <div className="flex gap-1.5">
            {mushafDownloadedCount < 604 ? (
              <button
                type="button"
                disabled={mushafDownloading}
                onClick={onDownloadFullMushaf}
                className={`flex-1 py-1.5 rounded-lg ${palette.primaryBg} text-white text-[11px] font-medium inline-flex items-center justify-center gap-1 disabled:opacity-60`}
              >
                <CloudDownload className="w-3.5 h-3.5" />
                <span>{mushafDownloading ? `جاري التنزيل ${mushafDownloadProgress}%` : 'تنزيل المصحف الكامل'}</span>
              </button>
            ) : (
              <button
                type="button"
                onClick={onDeleteFullMushaf}
                className="flex-1 py-1.5 rounded-lg border border-red-500/40 text-red-600 text-[11px] inline-flex items-center justify-center gap-1"
              >
                <Trash2 className="w-3.5 h-3.5" />
                <span>حذف نسخة المصحف</span>
              </button>
            )}
          </div>
        </div>
      </div>

      {/* ٥. التلاوات والشيوخ والأذان */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5`}>
        <div className="text-xs font-bold">التلاوات والأذان</div>

        {reciters && reciters.length > 0 && onChangeReciter && (
          <div className="space-y-1">
            <div className="flex items-center justify-between text-[11px]">
              <span className="font-semibold">القارئ الافتراضي للتلاوة</span>
              <span className={`text-[10px] ${palette.muted}`}>{reciters.length} قارئاً</span>
            </div>
            <select
              value={selectedReciterId ?? reciters[0].id}
              onChange={(e) => onChangeReciter(e.target.value)}
              className="w-full rounded-lg border border-slate-400/40 bg-transparent px-2.5 py-2 text-[11px] font-semibold focus:outline-none focus:ring-2 focus:ring-teal-600/40"
            >
              {(() => {
                const favSet = new Set(favoriteReciterIds);
                const favs = reciters.filter((r) => favSet.has(r.id));
                const rest = reciters.filter((r) => !favSet.has(r.id));
                if (favs.length === 0) {
                  return reciters.map((r) => (
                    <option key={r.id} value={r.id} className="text-slate-900 bg-white">
                      {r.name}
                    </option>
                  ));
                }
                return (
                  <>
                    <optgroup label="الشيوخ المفضّلون" className="text-slate-900 bg-white">
                      {favs.map((r) => (
                        <option key={r.id} value={r.id} className="text-slate-900 bg-white">
                          ★ {r.name}
                        </option>
                      ))}
                    </optgroup>
                    <optgroup label="باقي القراء" className="text-slate-900 bg-white">
                      {rest.map((r) => (
                        <option key={r.id} value={r.id} className="text-slate-900 bg-white">
                          {r.name}
                        </option>
                      ))}
                    </optgroup>
                  </>
                );
              })()}
            </select>
          </div>
        )}

        <label className="flex items-center justify-between text-[11px] cursor-pointer">
          <span>التحميل عبر Wi-Fi فقط</span>
          <input
            type="checkbox"
            checked={wifiOnly}
            onChange={(e) => onToggleWifiOnly(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        <label className="flex items-center justify-between text-[11px] cursor-pointer">
          <span>حفظ السور تلقائياً بعد الاستماع</span>
          <input
            type="checkbox"
            checked={autoCache}
            onChange={(e) => onToggleAutoCache(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        {onToggleDataSaverAudio && (
          <label className="flex items-center justify-between text-[11px] cursor-pointer py-0.5">
            <div className="min-w-0 pr-1">
              <div className="font-semibold text-teal-700 dark:text-teal-400">جودة موفّرة للمساحة والإنترنت (ضغط ذكي)</div>
              <div className={`text-[10px] ${palette.muted}`}>تقليل حجم التلاوات بنسبة 50%–65% بصوت نقي وواضح</div>
            </div>
            <input
              type="checkbox"
              checked={dataSaverAudio}
              onChange={(e) => onToggleDataSaverAudio(e.target.checked)}
              className="accent-teal-700"
            />
          </label>
        )}

        {onToggleAutoPlayBismillah && (
          <label className="flex items-center justify-between text-[11px] cursor-pointer py-0.5">
            <div className="min-w-0 pr-1">
              <div className="font-semibold">نطق البسملة في بداية كل سورة</div>
              <div className={`text-[10px] ${palette.muted}`}>تعمل لجميع القراء بصوتهم أو بصوت الشيخ العفاسي عند عدم توفرها (عدا الفاتحة والتوبة)</div>
            </div>
            <input
              type="checkbox"
              checked={autoPlayBismillah}
              onChange={(e) => onToggleAutoPlayBismillah(e.target.checked)}
              className="accent-teal-700"
            />
          </label>
        )}

        {onToggleAutoPlayIstiadhah && (
          <label className="flex items-center justify-between text-[11px] cursor-pointer py-0.5">
            <div className="min-w-0 pr-1">
              <div className="font-semibold">الاستعاذة عند بدء جلسة التلاوة</div>
              <div className={`text-[10px] ${palette.muted}`}>تعمل لجميع القراء: بصوت ٢١ قارئاً أصلياً وبصوت الشيخ العفاسي لباقي القراء</div>
            </div>
            <input
              type="checkbox"
              checked={autoPlayIstiadhah}
              onChange={(e) => onToggleAutoPlayIstiadhah(e.target.checked)}
              className="accent-teal-700"
            />
          </label>
        )}

        {onSetSleepTimer && (
          <div className="space-y-1.5 pt-1 border-t border-black/10 dark:border-white/10">
            <div className="flex items-center justify-between text-[11px]">
              <span className="font-semibold">مؤقت إيقاف التلاوة (النوم)</span>
              {sleepTimerRemainingSec > 0 && (
                <span className={`text-[10px] font-bold tabular-nums ${palette.accent}`}>
                  متبقٍ {Math.floor(sleepTimerRemainingSec / 60)}:{String(sleepTimerRemainingSec % 60).padStart(2, '0')}
                </span>
              )}
            </div>
            <div className="grid grid-cols-5 gap-1">
              {[0, 15, 30, 45, 60].map((min) => {
                const active = sleepTimerMinutes === min && (min === 0 || sleepTimerRemainingSec > 0);
                return (
                  <button
                    key={min}
                    type="button"
                    onClick={() => onSetSleepTimer(min)}
                    className={`py-1.5 rounded-lg text-[10px] font-bold border transition cursor-pointer ${
                      active
                        ? `${palette.chipActive} border-transparent`
                        : `${palette.chipIdle} border-black/10`
                    }`}
                  >
                    {min === 0 ? 'إيقاف' : `${min} د`}
                  </button>
                );
              })}
            </div>
            <div className={`text-[9.5px] ${palette.muted}`}>
              ينخفض الصوت تدريجياً خلال آخر ١٥ ثانية قبل الإيقاف التلقائي.
            </div>
          </div>
        )}

        <label className="flex items-center justify-between text-[11px] cursor-pointer">
          <span>إيقاف الأذان عند قلب الهاتف</span>
          <input
            type="checkbox"
            checked={flipToSilence}
            onChange={(e) => onToggleFlipToSilence(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        <label className="flex items-center justify-between text-[11px] cursor-pointer">
          <span>تشغيل الفلاش مع الأذان</span>
          <input
            type="checkbox"
            checked={flashWithAdhan}
            onChange={(e) => onToggleFlashWithAdhan?.(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        <label className="flex items-center justify-between text-[11px] cursor-pointer">
          <span>تشغيل الاهتزاز (Vibration) مع الأذان</span>
          <input
            type="checkbox"
            checked={vibrateWithAdhan}
            onChange={(e) => onToggleVibrateWithAdhan?.(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        <label className="flex items-center justify-between text-[11px] cursor-pointer">
          <span>التكبيرات (٤ تكبيرات فقط)</span>
          <input
            type="checkbox"
            checked={shortAdhan}
            onChange={(e) => onToggleShortAdhan(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        <label className="flex items-center justify-between text-[11px] cursor-pointer py-0.5">
          <div className="min-w-0 pr-1">
            <div className="font-semibold text-teal-700 dark:text-teal-400">إشعار دائم على الموبايل بميعاد الصلاة القادمة والوقت المتبقي</div>
            <div className={`text-[10px] ${palette.muted}`}>عد تنازلي مستمر ومثبت في شريط إشعارات الهاتف والمتصفح</div>
          </div>
          <input
            type="checkbox"
            checked={showNextPrayerNotif}
            onChange={(e) => onToggleNextPrayerNotif?.(e.target.checked)}
            className="accent-teal-700"
          />
        </label>

        <div className="pt-1.5 border-t border-black/10 space-y-2">
          {cachedAudioCount > 0 && (
            <div className="flex items-center justify-between text-[11px]">
              <span className={palette.muted}>{cachedAudioCount} سورة محملة للاستماع بدون إنترنت</span>
              <button type="button" onClick={onClearAllAudio} className="text-red-600 hover:underline">
                حذف الكل
              </button>
            </div>
          )}

          <button
            type="button"
            onClick={onOpenStorageManagement}
            className="w-full min-h-[46px] rounded-xl px-3 py-2 border border-[#C9A243]/40 bg-black/[0.025] dark:bg-white/[0.04] hover:bg-black/5 dark:hover:bg-white/10 flex items-center justify-between gap-2 text-right transition-colors"
          >
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-8 h-8 rounded-lg bg-teal-700/12 text-teal-700 dark:text-teal-400 flex items-center justify-center shrink-0">
                <HardDrive className="w-4 h-4" />
              </div>
              <div className="min-w-0">
                <div className="text-xs font-bold">إدارة التخزين والذاكرة المؤقتة</div>
                <div className={`text-[10px] truncate ${palette.muted} tabular-nums`}>
                  عرض السور المحملة، حذف سور محددة، أو مسح الكاش · {totalStorageMb} MB
                </div>
              </div>
            </div>
            <ChevronLeft className={`w-4 h-4 shrink-0 ${palette.muted}`} />
          </button>
        </div>
      </div>

      {/* ٦. عن التطبيق (بداخل قسم الإعدادات) */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-2`}>
        <button
          type="button"
          onClick={() => setShowAbout((v) => !v)}
          className="w-full flex items-center justify-between text-right"
        >
          <span className="inline-flex items-center gap-2 text-xs font-bold">
            <AppIcon className="w-6 h-6 rounded-md" />
            <span>عن التطبيق</span>
          </span>
          {showAbout ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
        </button>

        {showAbout && (
          <div className="pt-2 border-t border-black/10 space-y-2 text-[11px] leading-5">
            <div className="flex items-center justify-between gap-2.5">
              <div className="flex items-center gap-2.5">
                <AppIcon
                  className="w-11 h-11 rounded-xl"
                  title="اضغط لعرض بطاقة معد التطبيق والدعاء له"
                  onClick={() => onOpenDeveloperInfo?.()}
                />
                <div>
                  <div className={`font-bold ${palette.accent}`}>رفيق القرآن — الإصدار النهائي 2.6.3</div>
                  <div className={`text-[10px] ${palette.muted}`}>اضغط على الأيقونة لعرض بطاقة الدعاء للمُعِدّ</div>
                </div>
              </div>
              {onOpenDeveloperInfo && (
                <button
                  type="button"
                  onClick={onOpenDeveloperInfo}
                  className={`px-2.5 py-1.5 rounded-lg text-[10px] font-bold shrink-0 ${palette.chipActive}`}
                >
                  الدعاء للمعد
                </button>
              )}
            </div>
            <p className={palette.muted}>
              تطبيق أندرويد أصلي بـ Kotlin وJetpack Compose للمصحف الكامل بالصفحات والتقليب والتكبير، مكتبة الشيوخ، التسميع، المواقيت والأذان (١٥ مؤذناً)، إذاعات القرآن، وحصن المسلم والأدعية.
            </p>
            <div className="bg-black/5 dark:bg-white/5 p-2.5 rounded-xl border border-[#C9A243]/25 space-y-1.5">
              <div className={`font-bold ${palette.accent}`}>إعداد التطبيق والتواصل:</div>
              <div className="font-bold font-amiri text-sm">الفقير إلى الله ممدوح إدريس صديق</div>
              <div dir="ltr" className="font-mono text-right">01021115587</div>
              <a
                href="https://facebook.com/Alidrisi.soft"
                target="_blank"
                rel="noopener noreferrer"
                aria-label="برامج الإدريسي"
                className="w-full flex items-center justify-center gap-2 px-3 py-2 rounded-xl bg-gradient-to-r from-[#1877F2] to-[#0D65D9] text-white text-xs font-bold hover:from-[#166FE5] hover:to-[#0B59C2] transition-all shadow-xs"
              >
                <span className="w-5 h-5 rounded-full bg-white text-[#1877F2] flex items-center justify-center shrink-0">
                  <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 fill-current" aria-hidden="true">
                    <path d="M13.5 22v-8h2.7l.4-3h-3.1V9.1c0-.9.3-1.5 1.6-1.5h1.6V4.9c-.3 0-1.3-.1-2.4-.1-2.4 0-4 1.4-4 4.1V11H7.7v3h2.6v8h3.2z" />
                  </svg>
                </span>
                <span>برامج الإدريسي</span>
              </a>
            </div>
            <div className="bg-black/5 dark:bg-white/5 p-2.5 rounded-xl border border-[#C9A243]/25 space-y-1">
              <div className={`font-bold ${palette.accent}`}>دعاء للمعد ولوالديه:</div>
              <p className={`${palette.muted} font-amiri text-xs leading-6`}>
                اللهم اغفر لعبدك الفقير إليك ممدوح إدريس صديق ولوالديه، وارحمهما كما ربياه صغيراً، واجعل هذا العمل خالصاً لوجهك الكريم وصدقةً جاريةً له ولوالديه، وبارك له في عمره وأهله، واجمعهم في الفردوس الأعلى من الجنة.
              </p>
            </div>
            <div>
              <div className="font-semibold">المصادر المعتمدة</div>
              <p className={palette.muted}>
                مجمع الملك فهد (النص العثماني والتفسير الميسر)، السعدي، ابن كثير، mp3quran.net، وحصن المسلم (مع زيادة الأدعية).
              </p>
            </div>
            <div>
              <div className="font-semibold">الخصوصية</div>
              <p className={palette.muted}>
                تُعالج بيانات الموقع ومستشعر الضوء والميكروفون وتفضيلات القراءة محلياً على جهازك فقط دون إرسال أي بيانات.
              </p>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
