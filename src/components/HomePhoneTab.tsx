import { useMemo, useState } from 'react';
import {
  BookOpen,
  CalendarDays,
  ChevronLeft,
  Compass,
  Menu,
  Mic,
  Radio,
  Settings,
  Share2,
  Shuffle,
  Smartphone,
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
  onOpenWelcome?: () => void;
  onShareAyahCard?: (data: { textUthmani: string; surahLabel: string; reflection?: string }) => void;
  onOpenWidgetPreview?: () => void;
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
  onOpenWelcome,
  onShareAyahCard,
  onOpenWidgetPreview,
}: HomePhoneTabProps) {
  const [menuOpen, setMenuOpen] = useState(false);
  const dualToday = useMemo(() => getTodayDualDateInfo(), []);
  const defaultDailyIndex = useMemo(() => getDailyAyahIndex(), []);
  const [ayahIndex, setAyahIndex] = useState<number>(defaultDailyIndex);
  const dailyAyah = DAILY_AYAH_REFLECTIONS[ayahIndex] ?? DAILY_AYAH_REFLECTIONS[0];
  const prayerList = fivePrayers && fivePrayers.length === 5 ? fivePrayers : FIVE_PRAYERS;
  const nextPrayerEntry = prayerList.find((p) => p.isNext) ?? prayerList[0];
  const nextPrayerTime = nextPrayerEntry?.time ?? '--:--';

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
    : effectiveTheme === 'alazhar'
    ? {
        canvasBg: 'bg-[#EEF3EA]',
        headerBg: headerColorMap[colorTheme],
        headerText: 'text-white',
        headerSub: 'text-[#DCEAE5]',
        cardBg: 'bg-[#F7FAF4]',
        cardHover: 'hover:bg-white',
        goldBorder: 'border-[#3F6B4B]/45',
        goldStroke: '#3F6B4B',
        goldText: 'text-[#2B5A39]',
        textPrimary: 'text-[#16291C]',
        textMuted: 'text-[#47614E]',
        emeraldText: 'text-[#1E5631]',
        emeraldBg: 'bg-[#1E5631] hover:bg-[#256B3D] text-white',
        nextPrayerBox: 'bg-[#1E5631]/10 border-[#3F6B4B]/55',
        prayerBox: 'bg-[#E1EBDB] border-transparent',
        trackBg: 'bg-[#B9CCB0]/60',
        progressFill: 'bg-[#1E5631]',
        divider: 'border-[#3F6B4B]/25',
      }
    : effectiveTheme === 'shamarly'
    ? {
        canvasBg: 'bg-[#F7EFDD]',
        headerBg: headerColorMap[colorTheme],
        headerText: 'text-[#FAF6EC]',
        headerSub: 'text-[#EFE4CA]',
        cardBg: 'bg-[#FCF6E8]',
        cardHover: 'hover:bg-[#FFFDF5]',
        goldBorder: 'border-[#B48A3B]/55',
        goldStroke: '#9E7324',
        goldText: 'text-[#875B12]',
        textPrimary: 'text-[#281F12]',
        textMuted: 'text-[#6A5739]',
        emeraldText: 'text-[#7A5210]',
        emeraldBg: 'bg-[#7A5210] hover:bg-[#8E6116] text-white',
        nextPrayerBox: 'bg-[#7A5210]/10 border-[#B48A3B]/55',
        prayerBox: 'bg-[#ECE0C4] border-transparent',
        trackBg: 'bg-[#D3BF94]/50',
        progressFill: 'bg-[#7A5210]',
        divider: 'border-[#B48A3B]/25',
      }
    : effectiveTheme === 'andalus'
    ? {
        canvasBg: 'bg-[#F2ECDD]',
        headerBg: headerColorMap[colorTheme],
        headerText: 'text-white',
        headerSub: 'text-[#DCEAE5]',
        cardBg: 'bg-[#F8F3E8]',
        cardHover: 'hover:bg-white',
        goldBorder: 'border-[#1F6A56]/50',
        goldStroke: '#1F6A56',
        goldText: 'text-[#165A48]',
        textPrimary: 'text-[#192822]',
        textMuted: 'text-[#4A6258]',
        emeraldText: 'text-[#125543]',
        emeraldBg: 'bg-[#125543] hover:bg-[#176A54] text-white',
        nextPrayerBox: 'bg-[#125543]/10 border-[#1F6A56]/55',
        prayerBox: 'bg-[#E1EBDF] border-transparent',
        trackBg: 'bg-[#B9CFC6]/60',
        progressFill: 'bg-[#125543]',
        divider: 'border-[#1F6A56]/25',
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
      {/* ١) واجهة البداية بالمحراب الإسلامي المذهّب والخط العربي المميز */}
      <header
        className={`relative overflow-hidden rounded-b-[26px] border-b ${themeTokens.goldBorder} shadow-sm ${
          isDark ? 'bg-[#0F1722]' : 'bg-[#FAF8F4]'
        }`}
      >
        <div className="relative w-full aspect-[16/9] min-h-[212px]">
          <img
            src="/assets/aistudio/pngtree-islamic-arch-frame-mosque-architecture-image_20862532_08c42c16.webp"
            alt="واجهة رفيق القرآن الكريم"
            referrerPolicy="no-referrer"
            className={`w-full h-full object-cover object-center select-none ${
              isDark ? 'brightness-[0.88] contrast-[1.04]' : ''
            }`}
          />

          {/* زر القائمة في الزاوية العليا اليسرى بعيداً عن الفوانيس والمحراب */}
          <button
            type="button"
            onClick={() => setMenuOpen(true)}
            aria-label="قائمة الأقسام والمظهر"
            className="absolute top-2.5 left-2.5 z-20 min-w-[40px] min-h-[40px] rounded-xl bg-white/85 hover:bg-white backdrop-blur-sm border border-[#C9A243]/60 flex items-center justify-center text-[#0B4F44] shadow-sm transition-colors"
          >
            <Menu className="w-5 h-5" />
          </button>

          {/* اسم التطبيق المميز والأيقونة والتاريخ داخل قلب المحراب المذهّب */}
          <button
            type="button"
            onClick={() => onOpenDeveloperInfo?.()}
            className="absolute inset-0 z-10 flex flex-col items-center justify-center px-[26%] pt-5 pb-3 text-center group"
            title="اضغط لعرض بيانات مُعِدّ التطبيق والدعاء له"
          >
            <AppIcon className="w-9 h-9 rounded-xl border border-[#C9A243]/65 shadow-sm group-hover:scale-105 transition-transform" />
            <h2 className="font-ruqaa text-[25px] leading-tight text-[#0A4B40] mt-1.5 drop-shadow-[0_1px_0_rgba(255,255,255,0.85)] group-hover:opacity-90">
              رفيق القرآن
            </h2>
            <span className="font-amiri text-[11px] font-bold text-[#8A6118] -mt-0.5">
              الكريم الشامل
            </span>
            <span className="mt-1 w-14 h-[1px] bg-gradient-to-r from-transparent via-[#C9A243]/70 to-transparent" />
            <p className="text-[9.5px] font-semibold text-[#1E3B34] mt-1 leading-tight line-clamp-1">
              {dualToday.weekday} · {dualToday.hijriDate}
            </p>
            <p className="text-[9px] text-[#5F4B26] leading-tight">
              {dualToday.gregorianDate}
            </p>
          </button>
        </div>
      </header>

      {/* المحتوى الرئيسي: شريط الصلاة القادمة ثم شبكة الأقسام ثم بطاقة آية وتدبر اليوم */}
      <div className="p-3.5 space-y-3">
        {/* شريط ميعاد أقرب صلاة قادمة */}
        <button
          type="button"
          onClick={onOpenPrayer}
          className={`w-full rounded-xl ${themeTokens.cardBg} ${themeTokens.cardHover} border ${themeTokens.goldBorder} px-3 py-2 flex items-center justify-between gap-2 text-right shadow-sm transition-colors`}
        >
          <span className="inline-flex items-center gap-1.5 min-w-0">
            <Compass className={`w-4 h-4 ${themeTokens.goldText} shrink-0`} />
            <span className={`text-xs font-bold truncate ${themeTokens.textPrimary}`}>
              الصلاة القادمة: {nextPrayerName} · {nextPrayerTime}
            </span>
          </span>
          <span className={`text-[11px] font-bold tabular-nums ${themeTokens.emeraldText} shrink-0`}>
            متبقي {countdownText}
          </span>
        </button>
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
                onClick={() =>
                  onShareAyahCard?.({
                    textUthmani: dailyAyah.ayah,
                    surahLabel: dailyAyah.surah,
                    reflection: dailyAyah.reflection,
                  })
                }
                aria-label="مشاركة الآية كصورة"
                title="مشاركة الآية كصورة"
                className={`h-7 px-2.5 rounded-lg border ${themeTokens.goldBorder} ${themeTokens.emeraldText} text-[11px] font-bold inline-flex items-center gap-1 hover:opacity-85 transition-opacity`}
              >
                <Share2 className="w-3.5 h-3.5" />
                <span>صورة</span>
              </button>
              <button
                type="button"
                onClick={() => setAyahIndex((prev) => getRandomAyahIndex(prev))}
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
                  ...(onOpenWidgetPreview
                    ? [{ label: 'معاينة ويدجت الشاشة الرئيسية', icon: Smartphone, action: onOpenWidgetPreview }]
                    : []),
                  ...(onOpenWelcome
                    ? [{ label: 'عرض رسالة الترحيب', icon: Sparkles, action: onOpenWelcome }]
                    : []),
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
