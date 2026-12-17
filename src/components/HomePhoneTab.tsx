import { useMemo, useState } from 'react';
import {
  BookOpen,
  CalendarDays,
  Check,
  ChevronLeft,
  Compass,
  Copy,
  Menu,
  Mic,
  Radio,
  Settings,
  Shuffle,
  Sparkles,
  TrendingUp,
  X,
} from 'lucide-react';
import { AppIcon } from './AppIcon';
import { HomeSectionId, SectionArtwork } from './SectionArtwork';
import {
  DAILY_AYAH_REFLECTIONS,
  getDailyAyahIndex,
  getRandomAyahIndex,
} from '../utils/dailyAyahCatalog';
import { getTodayDualDateInfo } from './MoreUsefulPanels';
import { MUTASHABIHAT_GROUPS } from '../data/mutashabihatCatalog';
import { AppColorTheme, PHONE_THEMES, PhoneTheme } from './SettingsPhoneTab';

interface HomePhoneTabProps {
  effectiveTheme: PhoneTheme;
  colorTheme?: AppColorTheme;
  onChangeTheme: (theme: PhoneTheme) => void;
  savedSurahName: string;
  savedAyah: number;
  savedPage: number;
  khatmahPercent: number;
  suggestedDailyPages: number;
  todayRemainingPages: number;
  countdownText: string;
  prayerCityLabel?: string;
  nextPrayerName?: string;
  fivePrayers?: Array<{ id: string; label: string; time: string; isNext: boolean }>;
  todayAdhkarCount: number;
  tasbihTotalCount: number;
  quickRadioTitle: string;
  quickRadioPlaying: boolean;
  quickRadioStatus?: string;
  onToggleQuickRadio: () => void;
  onOpenMushaf: () => void;
  onOpenKhatmahPlan: () => void;
  onOpenPrayer: () => void;
  onOpenAdhkar: () => void;
  onOpenRadio: () => void;
  onOpenRecitation: () => void;
  onOpenCalendar: () => void;
  onOpenStats: () => void;
  onOpenAsma: () => void;
  onOpenFavorites?: () => void;
  onOpenMutashabihat?: () => void;
  onOpenWirdReminder?: () => void;
  onContinueWird?: () => void;
  onOpenAyahPage: (page: number) => void;
  onOpenSettings: () => void;
  onOpenDeveloperInfo?: () => void;
}

const FIVE_PRAYERS = [
  { id: 'fajr', label: 'الفجر', time: '04:58', isNext: false },
  { id: 'dhuhr', label: 'الظهر', time: '11:42', isNext: true },
  { id: 'asr', label: 'العصر', time: '15:02', isNext: false },
  { id: 'maghrib', label: 'المغرب', time: '17:24', isNext: false },
  { id: 'isha', label: 'العشاء', time: '18:45', isNext: false },
] as const;

export function HomePhoneTab({
  effectiveTheme,
  colorTheme = 'teal',
  onChangeTheme,
  savedSurahName,
  savedPage,
  countdownText,
  nextPrayerName = 'الظهر',
  fivePrayers,
  quickRadioPlaying,
  onOpenMushaf,
  onOpenKhatmahPlan,
  onOpenPrayer,
  onOpenAdhkar,
  onOpenRadio,
  onOpenRecitation,
  onOpenCalendar,
  onOpenStats,
  onOpenAsma,
  onOpenFavorites,
  onOpenMutashabihat,
  onOpenWirdReminder,
  onContinueWird,
  onOpenAyahPage,
  onOpenSettings,
  onOpenDeveloperInfo,
}: HomePhoneTabProps) {
  const [menuOpen, setMenuOpen] = useState(false);
  const dualToday = useMemo(() => getTodayDualDateInfo(), []);
  const defaultDailyIndex = useMemo(() => getDailyAyahIndex(), []);
  const [ayahIndex, setAyahIndex] = useState<number>(defaultDailyIndex);
  const [copiedAyah, setCopiedAyah] = useState(false);
  const dailyAyah = DAILY_AYAH_REFLECTIONS[ayahIndex] ?? DAILY_AYAH_REFLECTIONS[0];
  const prayerList = fivePrayers && fivePrayers.length === 5 ? fivePrayers : FIVE_PRAYERS;
  const nextPrayerEntry = prayerList.find((p) => p.isNext) ?? prayerList[0];
  const nextPrayerTime = nextPrayerEntry?.time ?? '--:--';

  const handleCopyDailyAyah = async () => {
    const textToCopy = `﴿${dailyAyah.ayah}﴾ — ${dailyAyah.surah}`;
    try {
      if (navigator.clipboard && typeof navigator.clipboard.writeText === 'function') {
        await navigator.clipboard.writeText(textToCopy);
      } else {
        const textarea = document.createElement('textarea');
        textarea.value = textToCopy;
        textarea.style.position = 'fixed';
        textarea.style.opacity = '0';
        document.body.appendChild(textarea);
        textarea.select();
        document.execCommand('copy');
        document.body.removeChild(textarea);
      }
      setCopiedAyah(true);
      window.setTimeout(() => setCopiedAyah(false), 2000);
    } catch {
      const textarea = document.createElement('textarea');
      textarea.value = textToCopy;
      textarea.style.position = 'fixed';
      textarea.style.opacity = '0';
      document.body.appendChild(textarea);
      textarea.select();
      document.execCommand('copy');
      document.body.removeChild(textarea);
      setCopiedAyah(true);
      window.setTimeout(() => setCopiedAyah(false), 2000);
    }
  };

  const headerColorMap: Record<AppColorTheme, string> = {
    teal: 'bg-[#0B4F44]',
    gold: 'bg-[#785111]',
    madinah: 'bg-[#14532D]',
    blue: 'bg-[#1E3A8A]',
    burgundy: 'bg-[#7F1D1D]',
    makkah: 'bg-[#141414]',
    olive: 'bg-[#365314]',
    indigo: 'bg-[#312E81]',
    copper: 'bg-[#7C2D12]',
    purple: 'bg-[#581C87]',
  };

  const isDark = effectiveTheme === 'dark' || effectiveTheme === 'amoled';
  const themeTokens = isDark
    ? {
        canvasBg: effectiveTheme === 'amoled' ? 'bg-black' : 'bg-[#0B1118]',
        headerBg: effectiveTheme === 'amoled' ? 'bg-[#0C1412]' : headerColorMap[colorTheme],
        headerText: 'text-[#F3F6F4]',
        headerSub: 'text-[#C8DED9]',
        cardBg: effectiveTheme === 'amoled' ? 'bg-[#0D1117]' : 'bg-[#131C26]',
        cardHover: effectiveTheme === 'amoled' ? 'hover:bg-[#161B22]' : 'hover:bg-[#182432]',
        goldBorder: 'border-[#D4AF37]/35',
        goldStroke: '#D4AF37',
        goldText: 'text-[#E3B958]',
        textPrimary: 'text-slate-100',
        textMuted: 'text-slate-400',
        emeraldText: 'text-emerald-400',
        emeraldBg: 'bg-[#0D594B] hover:bg-[#0F6958] text-white',
        nextPrayerBox: 'bg-emerald-950/60 border-[#D4AF37]/45',
        prayerBox: effectiveTheme === 'amoled' ? 'bg-[#161B22] border-transparent' : 'bg-[#192431] border-transparent',
        trackBg: 'bg-white/10',
        progressFill: 'bg-emerald-500',
        divider: 'border-[#D4AF37]/20',
      }
    : effectiveTheme === 'parchment'
    ? {
        canvasBg: 'bg-[#EFE3C8]',
        headerBg: headerColorMap[colorTheme],
        headerText: 'text-[#FAF6EC]',
        headerSub: 'text-[#EFE4CA]',
        cardBg: 'bg-[#F8EED8]',
        cardHover: 'hover:bg-[#FDF6E6]',
        goldBorder: 'border-[#B68932]/55',
        goldStroke: '#A57822',
        goldText: 'text-[#8C5E12]',
        textPrimary: 'text-[#2C2113]',
        textMuted: 'text-[#6E593F]',
        emeraldText: 'text-[#0B5D4E]',
        emeraldBg: 'bg-[#0B4F44] hover:bg-[#0E6254] text-[#FAF6EC]',
        nextPrayerBox: 'bg-[#0B4F44]/10 border-[#B68932]/55',
        prayerBox: 'bg-[#E9DAB8] border-transparent',
        trackBg: 'bg-[#CDB98D]/50',
        progressFill: 'bg-[#0B5D4E]',
        divider: 'border-[#B68932]/25',
      }
    : effectiveTheme === 'mint'
    ? {
        canvasBg: 'bg-[#EBF4F0]',
        headerBg: headerColorMap[colorTheme],
        headerText: 'text-white',
        headerSub: 'text-[#DCEAE5]',
        cardBg: 'bg-[#F6FBF8]',
        cardHover: 'hover:bg-white',
        goldBorder: 'border-[#6EA893]/45',
        goldStroke: '#528B76',
        goldText: 'text-[#2B6E57]',
        textPrimary: 'text-[#132A22]',
        textMuted: 'text-[#4B6B5F]',
        emeraldText: 'text-[#0B5D4E]',
        emeraldBg: 'bg-[#0B4F44] hover:bg-[#0E6254] text-white',
        nextPrayerBox: 'bg-[#0B4F44]/10 border-[#6EA893]/55',
        prayerBox: 'bg-[#DFEDE6] border-transparent',
        trackBg: 'bg-[#BBD5C9]/60',
        progressFill: 'bg-[#0B5D4E]',
        divider: 'border-[#6EA893]/25',
      }
    : effectiveTheme === 'eye-comfort'
    ? {
        canvasBg: 'bg-[#F5EFE0]',
        headerBg: headerColorMap[colorTheme],
        headerText: 'text-[#FAF6EC]',
        headerSub: 'text-[#DCEAE5]',
        cardBg: 'bg-[#FAF6EB]',
        cardHover: 'hover:bg-[#FFFDF6]',
        goldBorder: 'border-[#C9A243]/55',
        goldStroke: '#B88D2E',
        goldText: 'text-[#9F731D]',
        textPrimary: 'text-[#24201A]',
        textMuted: 'text-[#665B4B]',
        emeraldText: 'text-[#0B5D4E]',
        emeraldBg: 'bg-[#0B4F44] hover:bg-[#0E6254] text-[#FAF6EC]',
        nextPrayerBox: 'bg-[#0B4F44]/10 border-[#C9A243]/55',
        prayerBox: 'bg-[#F1E9D6] border-transparent',
        trackBg: 'bg-[#D6C7A3]/45',
        progressFill: 'bg-[#0B5D4E]',
        divider: 'border-[#C9A243]/25',
      }
    : {
        canvasBg: 'bg-[#FAF6EC]',
        headerBg: headerColorMap[colorTheme],
        headerText: 'text-white',
        headerSub: 'text-[#DCEAE5]',
        cardBg: 'bg-white',
        cardHover: 'hover:bg-[#FFFDF8]',
        goldBorder: 'border-[#C9A243]/45',
        goldStroke: '#C9A243',
        goldText: 'text-[#9E731C]',
        textPrimary: 'text-[#18221F]',
        textMuted: 'text-[#55635E]',
        emeraldText: 'text-[#0B5D4E]',
        emeraldBg: 'bg-[#0B4F44] hover:bg-[#0D6052] text-white',
        nextPrayerBox: 'bg-[#0B4F44]/10 border-[#C9A243]/50',
        prayerBox: 'bg-[#F6F1E4] border-transparent',
        trackBg: 'bg-[#E5DAC0]/60',
        progressFill: 'bg-[#0B5D4E]',
        divider: 'border-[#C9A243]/25',
      };

  return (
    <div className={`relative flex-1 overflow-y-auto ${themeTokens.canvasBg}`}>
      {/* ١) رأس علوي أخضر زمردي داكن بعنوان «رفيق القرآن» وعبارة تعريفية وزر قائمة */}
      <header
        className={`relative overflow-hidden ${themeTokens.headerBg} rounded-b-[24px] px-4 pt-4 pb-5 shadow-sm`}
      >
        {/* نقوش إسلامية هادئة */}
        <svg
          className="pointer-events-none absolute inset-0 w-full h-full opacity-[0.14]"
          aria-hidden="true"
        >
          <defs>
            <pattern
              id="rafiq-emerald-rosette"
              width="52"
              height="52"
              patternUnits="userSpaceOnUse"
            >
              <circle cx="26" cy="26" r="16" fill="none" stroke="#D4AF37" strokeWidth="1" />
              <rect
                x="15"
                y="15"
                width="22"
                height="22"
                fill="none"
                stroke="#D4AF37"
                strokeWidth="0.9"
                transform="rotate(45 26 26)"
              />
              <rect
                x="15"
                y="15"
                width="22"
                height="22"
                fill="none"
                stroke="#D4AF37"
                strokeWidth="0.8"
              />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#rafiq-emerald-rosette)" />
        </svg>

        <div className="relative z-10 flex items-center justify-between gap-3">
          <button
            type="button"
            onClick={() => onOpenDeveloperInfo?.()}
            className="flex items-center gap-2.5 min-w-0 text-right group"
            title="اضغط لعرض بيانات مُعِدّ التطبيق والدعاء له"
          >
            <AppIcon className="w-11 h-11 rounded-xl group-hover:scale-105 transition-transform" />
            <div className="min-w-0">
              <h2 className={`text-xl font-bold tracking-tight ${themeTokens.headerText} group-hover:underline`}>
                رفيق القرآن
              </h2>
              <p className={`text-[10.5px] mt-0.5 leading-snug ${themeTokens.headerSub}`}>
                {dualToday.weekday} · {dualToday.hijriDate}
                <span className="mx-1 opacity-75">|</span>
                {dualToday.gregorianDate}
              </p>
              <p className={`text-[10px] mt-0.5 underline opacity-85 ${themeTokens.headerSub}`}>
                بيانات المُعِدّ والدعاء
              </p>
            </div>
          </button>

          <button
            type="button"
            onClick={() => setMenuOpen(true)}
            aria-label="قائمة الأقسام والمظهر"
            className="min-w-[44px] min-h-[44px] rounded-xl bg-white/10 hover:bg-white/20 border border-[#D4AF37]/40 flex items-center justify-center text-white transition-colors shrink-0"
          >
            <Menu className="w-5 h-5" />
          </button>
        </div>

        {/* شريط ميعاد أقرب صلاة قادمة بجوار/أسفل التاريخ */}
        <button
          type="button"
          onClick={onOpenPrayer}
          className="relative z-10 mt-3 w-full rounded-xl bg-white/10 hover:bg-white/15 border border-[#D4AF37]/45 px-3 py-2 flex items-center justify-between gap-2 text-right transition-colors"
        >
          <span className="inline-flex items-center gap-1.5 min-w-0">
            <Compass className="w-4 h-4 text-[#E6C567] shrink-0" />
            <span className={`text-xs font-bold truncate ${themeTokens.headerText}`}>
              الصلاة القادمة: {nextPrayerName} · {nextPrayerTime}
            </span>
          </span>
          <span className="text-[11px] font-bold tabular-nums text-[#F4D57A] shrink-0">
            متبقي {countdownText}
          </span>
        </button>
      </header>

      {/* المحتوى الرئيسي: شبكة أيقونات الأقسام بأسمائها ثم بطاقة آية وتدبر اليوم فقط */}
      <div className="p-3.5 space-y-3">
        {/* شبكة أيقونات أقسام التطبيق بأسمائها ومحتواها */}
        <div className="space-y-2">
          <div className="flex items-center justify-between px-0.5">
            <span className={`text-sm font-bold ${themeTokens.textPrimary}`}>
              أقسام التطبيق
            </span>
            <span className={`text-[10.5px] font-semibold ${themeTokens.goldText}`}>
              اضغط لفتح القسم مباشرة
            </span>
          </div>
          <div className="grid grid-cols-3 gap-2">
            {(
              [
                {
                  title: 'المصحف الشريف',
                  subtitle: 'القراءة والتفسير',
                  artworkId: 'mushaf' as HomeSectionId,
                  onClick: onOpenMushaf,
                },
                {
                  title: 'التسميع الصوتي',
                  subtitle: 'اختبار الحفظ',
                  artworkId: 'recitation' as HomeSectionId,
                  onClick: onOpenRecitation,
                },
                {
                  title: 'أوقات الصلاة',
                  subtitle: 'الأذان والقبلة',
                  artworkId: 'prayer' as HomeSectionId,
                  onClick: onOpenPrayer,
                },
                {
                  title: 'حصن المسلم',
                  subtitle: 'الأذكار والمسبحة',
                  artworkId: 'adhkar' as HomeSectionId,
                  onClick: onOpenAdhkar,
                },
                {
                  title: 'إذاعة القرآن',
                  subtitle: quickRadioPlaying ? 'يعمل الآن' : 'البث والتلاوات',
                  artworkId: 'radio' as HomeSectionId,
                  onClick: onOpenRadio,
                },
                {
                  title: 'الورد اليومي',
                  subtitle: `أكمل ص ${savedPage} · ${savedSurahName}`,
                  artworkId: 'reminder' as HomeSectionId,
                  onClick: onContinueWird ?? onOpenWirdReminder ?? onOpenKhatmahPlan,
                },
                {
                  title: 'متشابهات القرآن',
                  subtitle: `${String(MUTASHABIHAT_GROUPS.length).replace(/\d/g, (d) => '٠١٢٣٤٥٦٧٨٩'[Number(d)] ?? d)} موضوعاً موثقاً`,
                  artworkId: 'mutashabihat' as HomeSectionId,
                  onClick: onOpenMutashabihat ?? onOpenMushaf,
                },
                {
                  title: 'أسماء الله الحسنى',
                  subtitle: 'الشرح والدلالة',
                  artworkId: 'asma' as HomeSectionId,
                  onClick: onOpenAsma,
                },
                {
                  title: 'التقويم الهجري',
                  subtitle: 'المناسبات الدينية',
                  artworkId: 'calendar' as HomeSectionId,
                  onClick: onOpenCalendar,
                },
                {
                  title: 'إحصائيات الختمة',
                  subtitle: 'الورد والمنجز',
                  artworkId: 'stats' as HomeSectionId,
                  onClick: onOpenStats,
                },
                {
                  title: 'المكتبة والكتب',
                  subtitle: 'الكتب والمفضلة',
                  artworkId: 'books' as HomeSectionId,
                  onClick: onOpenFavorites ?? onOpenMushaf,
                },
                {
                  title: 'الإعدادات',
                  subtitle: 'المظهر والصوت',
                  artworkId: 'settings' as HomeSectionId,
                  onClick: onOpenSettings,
                },
              ] as const
            ).map((tile) => (
              <button
                key={tile.title}
                type="button"
                onClick={tile.onClick}
                className={`rounded-2xl border ${themeTokens.goldBorder} ${themeTokens.cardBg} ${themeTokens.cardHover} px-1.5 py-2.5 flex flex-col items-center justify-center gap-1.5 text-center transition-colors group`}
              >
                <div
                  className={`w-[52px] h-[52px] rounded-full border ${themeTokens.goldBorder} overflow-hidden flex items-center justify-center shadow-sm group-hover:scale-105 transition-transform`}
                >
                  <SectionArtwork id={tile.artworkId} className="w-[52px] h-[52px]" />
                </div>
                <span className={`text-[11px] font-bold leading-tight truncate w-full ${themeTokens.textPrimary}`}>
                  {tile.title}
                </span>
                  <span className={`text-[9.5px] leading-tight truncate w-full ${themeTokens.textMuted}`}>
                    {tile.subtitle}
                  </span>
              </button>
            ))}
          </div>
        </div>

        {/* ٢) بطاقة «آية وتدبر اليوم» فقط أسفل الأيقونات */}
        <div
          className={`relative overflow-hidden rounded-2xl border ${themeTokens.goldBorder} ${themeTokens.cardBg} p-3.5 space-y-2 text-right`}
        >
          <div className="flex items-center justify-between gap-2 text-[11px]">
            <span className={`font-bold ${themeTokens.emeraldText}`}>آية وتدبر اليوم</span>
            <span className={themeTokens.goldText}>{dailyAyah.surah}</span>
          </div>
          <p className={`font-quran text-base leading-8 select-text ${themeTokens.textPrimary}`}>
            ﴿{dailyAyah.ayah}﴾
          </p>
          <p className={`text-[11px] leading-5 ${themeTokens.textMuted}`}>{dailyAyah.reflection}</p>
          <div className="flex items-center justify-between gap-2 pt-1">
            <button
              type="button"
              onClick={() => onOpenAyahPage(dailyAyah.page)}
              className={`text-[11px] font-bold inline-flex items-center gap-1 ${themeTokens.emeraldText} hover:underline`}
            >
              <span>اقرأها في المصحف</span>
              <ChevronLeft className="w-3.5 h-3.5" />
            </button>
            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={handleCopyDailyAyah}
                aria-label="نسخ الآية"
                title="نسخ الآية"
                className={`h-7 px-2.5 rounded-lg border ${themeTokens.goldBorder} ${themeTokens.emeraldText} text-[11px] font-bold inline-flex items-center gap-1 hover:opacity-85 transition-opacity`}
              >
                {copiedAyah ? (
                  <>
                    <Check className="w-3.5 h-3.5" />
                    <span>تم النسخ</span>
                  </>
                ) : (
                  <>
                    <Copy className="w-3.5 h-3.5" />
                    <span>نسخ</span>
                  </>
                )}
              </button>
              <button
                type="button"
                onClick={() => {
                  setCopiedAyah(false);
                  setAyahIndex((prev) => getRandomAyahIndex(prev));
                }}
                aria-label="تبديل الآية"
                title="آية أخرى"
                className={`w-7 h-7 rounded-lg border ${themeTokens.goldBorder} ${themeTokens.emeraldText} inline-flex items-center justify-center hover:opacity-85 transition-opacity`}
              >
                <Shuffle className="w-3.5 h-3.5" />
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* قائمة الرأس السريعة للتنقل وتبديل المظهر */}
      {menuOpen && (
        <div
          onClick={() => setMenuOpen(false)}
          className="absolute inset-0 z-40 bg-black/45 flex items-end"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className={`w-full rounded-t-3xl border-t ${themeTokens.goldBorder} ${themeTokens.cardBg} ${themeTokens.textPrimary} p-4 space-y-3 shadow-2xl`}
          >
            <div className="flex items-center justify-between">
              <button
                type="button"
                onClick={() => {
                  setMenuOpen(false);
                  onOpenDeveloperInfo?.();
                }}
                className="inline-flex items-center gap-2 text-sm font-bold hover:opacity-85"
                title="اضغط لعرض بطاقة معد التطبيق والدعاء له"
              >
                <AppIcon className="w-7 h-7 rounded-lg" />
                <span>قائمة «رفيق القرآن»</span>
              </button>
              <button
                type="button"
                onClick={() => setMenuOpen(false)}
                aria-label="إغلاق القائمة"
                className="min-w-[40px] min-h-[40px] rounded-xl flex items-center justify-center hover:bg-black/5 dark:hover:bg-white/10"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-1.5">
              <div className={`text-[11px] font-medium ${themeTokens.textMuted}`}>
                المظهر العام للتطبيق ({PHONE_THEMES.length} ثيمات)
              </div>
              <div className="grid grid-cols-3 gap-1.5">
                {PHONE_THEMES.map((item) => (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => onChangeTheme(item.id)}
                    className={`min-h-[36px] px-1.5 rounded-xl text-[11px] font-semibold border transition-colors truncate ${
                      effectiveTheme === item.id
                        ? `${themeTokens.emeraldBg} border-transparent`
                        : `${themeTokens.goldBorder} ${themeTokens.textPrimary}`
                    }`}
                  >
                    {item.label}
                  </button>
                ))}
              </div>
            </div>

            <div className={`pt-2 border-t ${themeTokens.divider} space-y-1 max-h-[260px] overflow-y-auto`}>
              {(
                [
                  { label: 'المصحف الشريف والختمة اليومية', icon: BookOpen, action: onOpenMushaf },
                  { label: 'التسميع ومراجعة الحفظ', icon: Mic, action: onOpenRecitation },
                  { label: 'أوقات الصلاة والقبلة', icon: Compass, action: onOpenPrayer },
                  { label: 'حصن المسلم والمسبحة', icon: Sparkles, action: onOpenAdhkar },
                  { label: 'إذاعة القرآن والتلاوات', icon: Radio, action: onOpenRadio },
                  { label: 'التقويم الهجري والمناسبات', icon: CalendarDays, action: onOpenCalendar },
                  { label: 'إحصائيات القراءة والختمة', icon: TrendingUp, action: onOpenStats },
                  { label: 'أسماء الله الحسنى', icon: Sparkles, action: onOpenAsma },
                  { label: 'الإعدادات والخطوط وعن التطبيق', icon: Settings, action: onOpenSettings },
                ] as const
              ).map((row) => {
                const RowIcon = row.icon;
                return (
                  <button
                    key={row.label}
                    type="button"
                    onClick={() => {
                      setMenuOpen(false);
                      row.action();
                    }}
                    className="w-full min-h-[44px] px-2.5 rounded-xl flex items-center justify-between text-xs font-medium hover:bg-black/5 dark:hover:bg-white/5 transition-colors"
                  >
                    <span className="inline-flex items-center gap-2.5">
                      <RowIcon className={`w-4 h-4 ${themeTokens.emeraldText}`} />
                      <span>{row.label}</span>
                    </span>
                    <ChevronLeft className={`w-4 h-4 ${themeTokens.textMuted}`} />
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
