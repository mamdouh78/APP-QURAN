import { useMemo, useState } from 'react';
import {
  Bell,
  BellRing,
  BookOpen,
  CalendarDays,
  ChevronLeft,
  Clock,
  Compass,
  GitCompareArrows,
  Heart,
  Plus,
  RotateCcw,
  Search,
  Settings,
  Sparkles,
  TrendingUp,
} from 'lucide-react';

export interface PhonePalette {
  bg: string;
  surface: string;
  card: string;
  text: string;
  muted: string;
  accent: string;
  chipActive: string;
  chipIdle: string;
  primaryBg: string;
}

export type MoreSectionId =
  | 'menu'
  | 'prayer'
  | 'calendar'
  | 'stats'
  | 'asma'
  | 'mutashabihat'
  | 'wird-reminder'
  | 'settings'
  | 'storage';

export const DEFAULT_WIRD_REMINDER_MESSAGE =
  'حان موعد وردك اليومي من القرآن الكريم، بارك الله في وقتك وتلاوتك.';

export const WIRD_WEEK_DAYS: Array<{ jsDay: number; label: string; shortLabel: string }> = [
  { jsDay: 6, label: 'السبت', shortLabel: 'السبت' },
  { jsDay: 0, label: 'الأحد', shortLabel: 'الأحد' },
  { jsDay: 1, label: 'الإثنين', shortLabel: 'الإثنين' },
  { jsDay: 2, label: 'الثلاثاء', shortLabel: 'الثلاثاء' },
  { jsDay: 3, label: 'الأربعاء', shortLabel: 'الأربعاء' },
  { jsDay: 4, label: 'الخميس', shortLabel: 'الخميس' },
  { jsDay: 5, label: 'الجمعة', shortLabel: 'الجمعة' },
];

export const ALL_WIRD_DAYS = [6, 0, 1, 2, 3, 4, 5];

const HIJRI_MONTHS_AR = [
  'محرم',
  'صفر',
  'ربيع الأول',
  'ربيع الآخر',
  'جمادى الأولى',
  'جمادى الآخرة',
  'رجب',
  'شعبان',
  'رمضان',
  'شوال',
  'ذو القعدة',
  'ذو الحجة',
];

const GREGORIAN_MONTHS_AR = [
  'يناير',
  'فبراير',
  'مارس',
  'أبريل',
  'مايو',
  'يونيو',
  'يوليو',
  'أغسطس',
  'سبتمبر',
  'أكتوبر',
  'نوفمبر',
  'ديسمبر',
];

const WEEKDAYS_AR = [
  'الأحد',
  'الإثنين',
  'الثلاثاء',
  'الأربعاء',
  'الخميس',
  'الجمعة',
  'السبت',
];

function toArabicDigits(value: number | string): string {
  return String(value).replace(/\d/g, (d) => '٠١٢٣٤٥٦٧٨٩'[Number(d)] ?? d);
}

function getHijriParts(date: Date): { day: number; month: number; year: number } | null {
  try {
    const parts = new Intl.DateTimeFormat('en-u-ca-islamic-umalqura-nu-latn', {
      day: 'numeric',
      month: 'numeric',
      year: 'numeric',
    }).formatToParts(date);
    const day = Number(parts.find((p) => p.type === 'day')?.value);
    const month = Number(parts.find((p) => p.type === 'month')?.value);
    const year = Number(parts.find((p) => p.type === 'year')?.value);
    if (!Number.isFinite(day) || !Number.isFinite(month) || !Number.isFinite(year)) {
      return null;
    }
    return { day, month, year };
  } catch {
    return null;
  }
}

export function formatWeekdayAr(date: Date = new Date()): string {
  return WEEKDAYS_AR[date.getDay()] ?? '';
}

export function formatGregorianDateAr(
  date: Date = new Date(),
  includeWeekday = true
): string {
  const day = toArabicDigits(date.getDate());
  const monthName = GREGORIAN_MONTHS_AR[date.getMonth()] ?? '';
  const year = toArabicDigits(date.getFullYear());
  const dateText = `${day} ${monthName} ${year} م`;
  return includeWeekday ? `${formatWeekdayAr(date)} ${dateText}` : dateText;
}

export function formatHijriDateAr(
  date: Date = new Date(),
  includeWeekday = true
): string {
  const parts = getHijriParts(date);
  if (parts) {
    const monthName = HIJRI_MONTHS_AR[parts.month - 1] ?? String(parts.month);
    const base = `${toArabicDigits(parts.day)} ${monthName} ${toArabicDigits(parts.year)} هـ`;
    return includeWeekday ? `${formatWeekdayAr(date)} ${base}` : base;
  }
  try {
    return new Intl.DateTimeFormat('ar-SA-u-ca-islamic-umalqura', {
      ...(includeWeekday ? { weekday: 'long' as const } : {}),
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    }).format(date);
  } catch {
    return 'التقويم الهجري ١٤٤٨ هـ';
  }
}

export function getTodayDualDateInfo(): {
  weekday: string;
  hijriDate: string;
  hijriWithWeekday: string;
  gregorianDate: string;
  gregorianWithWeekday: string;
} {
  const now = new Date();
  return {
    weekday: formatWeekdayAr(now),
    hijriDate: formatHijriDateAr(now, false),
    hijriWithWeekday: formatHijriDateAr(now, true),
    gregorianDate: formatGregorianDateAr(now, false),
    gregorianWithWeekday: formatGregorianDateAr(now, true),
  };
}

export function getTodayHijriLabel(): string {
  return formatHijriDateAr(new Date(), true);
}

export function getTodayGregorianLabel(): string {
  return formatGregorianDateAr(new Date(), true);
}

interface MoreMenuHubProps {
  palette: PhonePalette;
  nextPrayerCountdown: string;
  khatmahPercent: number;
  todayRemainingPages: number;
  wirdReminderSummary?: string;
  onSelectSection: (section: Exclude<MoreSectionId, 'menu'>) => void;
  onOpenAdhkarInLibrary: () => void;
  onOpenRecitationInLibrary: () => void;
  onOpenFavoritesInLibrary?: () => void;
}

export function MoreMenuHub({
  palette,
  nextPrayerCountdown,
  khatmahPercent,
  todayRemainingPages,
  wirdReminderSummary,
  onSelectSection,
  onOpenAdhkarInLibrary,
  onOpenRecitationInLibrary,
  onOpenFavoritesInLibrary,
}: MoreMenuHubProps) {
  const dualToday = useMemo(() => getTodayDualDateInfo(), []);

  const groups = [
    {
      title: 'العبادات والمواقيت',
      items: [
        {
          id: 'prayer' as const,
          title: 'أوقات الصلاة والأذان والقبلة',
          subtitle: `الصلاة القادمة: الظهر · متبقي ${nextPrayerCountdown}`,
          icon: Compass,
          onClick: () => onSelectSection('prayer'),
        },
        {
          id: 'calendar' as const,
          title: 'التقويم الهجري والمناسبات',
          subtitle: `${dualToday.weekday} · ${dualToday.hijriDate} · ${dualToday.gregorianDate}`,
          icon: CalendarDays,
          onClick: () => onSelectSection('calendar'),
        },
      ],
    },
    {
      title: 'التدبر والمتابعة',
      items: [
        ...(onOpenFavoritesInLibrary
          ? [
              {
                id: 'favorites' as const,
                title: 'الآيات المفضلة والتفسير المسموع',
                subtitle: 'استعرض آياتك المحفوظة واستمع لتفسيرها من المكتبة',
                icon: Heart,
                onClick: onOpenFavoritesInLibrary,
              },
            ]
          : []),
        {
          id: 'wird-reminder' as const,
          title: 'تذكير الورد اليومي',
          subtitle:
            wirdReminderSummary ??
            'توقيت التنبيه، نص الرسالة المخصصة، وأيام الأسبوع المفضلة',
          icon: BellRing,
          onClick: () => onSelectSection('wird-reminder'),
        },
        {
          id: 'stats' as const,
          title: 'إحصائيات القراءة والختمة',
          subtitle:
            todayRemainingPages === 0
              ? `إنجاز الختمة ${khatmahPercent}% · ورد اليوم مكتمل`
              : `إنجاز الختمة ${khatmahPercent}% · متبقي ${todayRemainingPages} ص اليوم`,
          icon: TrendingUp,
          onClick: () => onSelectSection('stats'),
        },
        {
          id: 'mutashabihat' as const,
          title: 'متشابهات القرآن وضوابط الحفظ',
          subtitle: '٣٠ موضعاً موثقاً برسم مصحف المدينة مع المقارنة والفتح في المصحف',
          icon: GitCompareArrows,
          onClick: () => onSelectSection('mutashabihat'),
        },
        {
          id: 'asma' as const,
          title: 'أسماء الله الحسنى',
          subtitle: '٩٩ اسماً مباركاً بالمعاني الميسرة والبحث السريع',
          icon: Sparkles,
          onClick: () => onSelectSection('asma'),
        },
        {
          id: 'adhkar' as const,
          title: 'حصن المسلم والمسبحة',
          subtitle: 'الانتقال مباشرة إلى الأذكار والأدعية في المكتبة',
          icon: BookOpen,
          onClick: onOpenAdhkarInLibrary,
        },
        {
          id: 'recitation' as const,
          title: 'التسميع ومراجعة الحفظ',
          subtitle: 'اختبر حفظك صوتياً مع التوجيه الفوري في المكتبة',
          icon: BookOpen,
          onClick: onOpenRecitationInLibrary,
        },
      ],
    },
    {
      title: 'التخصيص والإعدادات',
      items: [
        {
          id: 'settings' as const,
          title: 'الإعدادات والمظهر والخطوط والتخزين',
          subtitle: 'ألوان التطبيق، الزخارف، إدارة التخزين، القراءة الليلية، وعن التطبيق',
          icon: Settings,
          onClick: () => onSelectSection('settings'),
        },
      ],
    },
  ];

  return (
    <div className="flex-1 overflow-y-auto p-3.5 space-y-4">
      <div className="space-y-0.5">
        <h2 className="text-base font-bold">مركز الأقسام والأدوات</h2>
        <p className={`text-[11px] ${palette.muted}`}>
          كل خدمات «رفيق القرآن» مرتبة لسهولة الوصول في أي وقت
        </p>
      </div>

      {groups.map((group) => (
        <div key={group.title} className="space-y-2">
          <div className={`text-[11px] font-bold px-1 ${palette.accent}`}>{group.title}</div>
          <div className={`rounded-2xl border divide-y divide-[#C9A243]/20 overflow-hidden ${palette.card}`}>
            {group.items.map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={item.onClick}
                  className="w-full min-h-[56px] px-3.5 py-2.5 flex items-center justify-between gap-3 text-right hover:bg-black/5 dark:hover:bg-white/5 transition-colors"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <div className="w-9 h-9 rounded-xl bg-teal-700/10 dark:bg-teal-400/15 flex items-center justify-center shrink-0">
                      <Icon className={`w-4 h-4 ${palette.accent}`} />
                    </div>
                    <div className="min-w-0">
                      <div className="text-xs font-bold truncate">{item.title}</div>
                      <div className={`text-[10px] truncate mt-0.5 ${palette.muted}`}>
                        {item.subtitle}
                      </div>
                    </div>
                  </div>
                  <ChevronLeft className={`w-4 h-4 shrink-0 ${palette.muted}`} />
                </button>
              );
            })}
          </div>
        </div>
      ))}
    </div>
  );
}

interface IslamicEventDef {
  id: string;
  hijriMonth: number;
  hijriDay: number;
  endHijriDay?: number;
  dateLabel: string;
  title: string;
  desc: string;
}

const ISLAMIC_EVENTS: IslamicEventDef[] = [
  {
    id: 'muharram1',
    hijriMonth: 1,
    hijriDay: 1,
    dateLabel: '١ محرم',
    title: 'رأس السنة الهجرية',
    desc: 'بداية العام الهجري المبارك',
  },
  {
    id: 'ashura',
    hijriMonth: 1,
    hijriDay: 10,
    dateLabel: '١٠ محرم',
    title: 'يوم عاشوراء',
    desc: 'صيامه يكفر السنة الماضية كما ورد في السنة',
  },
  {
    id: 'shaban15',
    hijriMonth: 8,
    hijriDay: 15,
    dateLabel: '١٥ شعبان',
    title: 'ليلة النصف من شعبان',
    desc: 'استعداد قلبي وعملي لاستقبال شهر رمضان',
  },
  {
    id: 'ramadan1',
    hijriMonth: 9,
    hijriDay: 1,
    dateLabel: '١ رمضان',
    title: 'غرة شهر رمضان المبارك',
    desc: 'شهر الصيام والقيام وتلاوة القرآن الكريم',
  },
  {
    id: 'qadr',
    hijriMonth: 9,
    hijriDay: 21,
    endHijriDay: 29,
    dateLabel: '٢١–٢٩ رمضان',
    title: 'العشر الأواخر وليلة القدر',
    desc: 'تحرّي ليلة القدر خير من ألف شهر',
  },
  {
    id: 'fitr',
    hijriMonth: 10,
    hijriDay: 1,
    dateLabel: '١ شوال',
    title: 'عيد الفطر المبارك',
    desc: 'يوم الفرحة والشكر بعد إتمام الصيام',
  },
  {
    id: 'arafah',
    hijriMonth: 12,
    hijriDay: 9,
    dateLabel: '٩ ذو الحجة',
    title: 'يوم عرفة',
    desc: 'أعظم أيام الدعاء وصيامه يكفر سنتين',
  },
  {
    id: 'adha',
    hijriMonth: 12,
    hijriDay: 10,
    dateLabel: '١٠ ذو الحجة',
    title: 'عيد الأضحى المبارك',
    desc: 'أيام التشريق والتكبير والأضحية',
  },
];

function buildUpcomingHijriDateMap(): Map<string, { date: Date; hijriYear: number }> {
  const map = new Map<string, { date: Date; hijriYear: number }>();
  const base = new Date();
  base.setHours(12, 0, 0, 0);
  for (let offset = 0; offset <= 370; offset++) {
    const candidate = new Date(base.getTime() + offset * 86400000);
    const parts = getHijriParts(candidate);
    if (!parts) continue;
    const key = `${parts.month}_${parts.day}`;
    if (!map.has(key)) {
      map.set(key, { date: candidate, hijriYear: parts.year });
    }
  }
  return map;
}

export function HijriCalendarPhoneTab({
  palette,
  onTriggerSampleNotice,
}: {
  palette: PhonePalette;
  onTriggerSampleNotice: () => void;
}) {
  const dualToday = useMemo(() => getTodayDualDateInfo(), []);
  const upcomingLookup = useMemo(() => buildUpcomingHijriDateMap(), []);

  const orderedEvents = useMemo(() => {
    const todayNoon = new Date();
    todayNoon.setHours(12, 0, 0, 0);
    const todayParts = getHijriParts(todayNoon);

    return ISLAMIC_EVENTS.map((ev) => {
      const startMatch = upcomingLookup.get(`${ev.hijriMonth}_${ev.hijriDay}`);
      const endMatch = ev.endHijriDay
        ? upcomingLookup.get(`${ev.hijriMonth}_${ev.endHijriDay}`)
        : undefined;

      const isActiveRange = Boolean(
        ev.endHijriDay &&
          todayParts &&
          todayParts.month === ev.hijriMonth &&
          todayParts.day >= ev.hijriDay &&
          todayParts.day <= ev.endHijriDay
      );

      const daysUntil = isActiveRange
        ? 0
        : startMatch
          ? Math.max(0, Math.round((startMatch.date.getTime() - todayNoon.getTime()) / 86400000))
          : 999;

      return { ev, startMatch, endMatch, isActiveRange, daysUntil };
    }).sort((a, b) => a.daysUntil - b.daysUntil);
  }, [upcomingLookup]);

  return (
    <div className="flex-1 overflow-y-auto p-3.5 space-y-3">
      <div className={`rounded-2xl border p-4 text-center space-y-2 ${palette.card}`}>
        <div className="flex items-center justify-center gap-2">
          <CalendarDays className={`w-6 h-6 ${palette.accent}`} />
          <span className="inline-flex items-center rounded-lg bg-emerald-700/10 dark:bg-emerald-400/15 px-2.5 py-0.5 text-[11px] font-bold text-emerald-700 dark:text-emerald-300">
            اليوم: {dualToday.weekday}
          </span>
        </div>
        <div className={`text-sm font-bold ${palette.accent}`}>{dualToday.hijriDate}</div>
        <div className={`text-xs font-medium ${palette.muted}`}>
          الموافق ميلادياً: {dualToday.gregorianDate}
        </div>
      </div>

      <button
        type="button"
        onClick={onTriggerSampleNotice}
        className={`w-full min-h-[42px] rounded-xl ${palette.primaryBg} text-white text-xs font-bold inline-flex items-center justify-center gap-2 hover:opacity-90`}
      >
        <Bell className="w-4 h-4" />
        <span>تفعيل التذكير بالمناسبات المباركة</span>
      </button>

      <div className="space-y-2">
        <div className={`text-[11px] font-bold ${palette.accent}`}>
          المناسبات الهجرية القادمة حسب الترتيب الزمني
        </div>
        {orderedEvents.map(({ ev, startMatch, endMatch, isActiveRange, daysUntil }) => {
          const hijriDisplay = startMatch
            ? `${ev.dateLabel} ${toArabicDigits(startMatch.hijriYear)} هـ`
            : ev.dateLabel;
          const weekdayText = startMatch ? formatWeekdayAr(startMatch.date) : '';
          const gregorianText = startMatch
            ? endMatch
              ? `من ${formatWeekdayAr(startMatch.date)} ${formatGregorianDateAr(startMatch.date, false)} إلى ${formatWeekdayAr(endMatch.date)} ${formatGregorianDateAr(endMatch.date, false)}`
              : `${weekdayText} · ${formatGregorianDateAr(startMatch.date, false)}`
            : '';
          const countdownText = isActiveRange
            ? 'الآن'
            : daysUntil === 0
              ? 'اليوم'
              : daysUntil === 1
                ? 'غداً'
                : daysUntil < 999
                  ? `بعد ${toArabicDigits(daysUntil)} يوماً`
                  : '';

          return (
            <div key={ev.id} className={`rounded-xl border p-3 space-y-2 ${palette.card}`}>
              <div className="flex items-start justify-between gap-2">
                <div className="min-w-0">
                  <div className="flex items-center gap-1.5 flex-wrap">
                    <span className="text-xs font-bold">{ev.title}</span>
                    {countdownText && (
                      <span className="text-[9px] font-bold rounded-md bg-emerald-700/12 dark:bg-emerald-400/15 text-emerald-700 dark:text-emerald-300 px-1.5 py-0.5 tabular-nums">
                        {countdownText}
                      </span>
                    )}
                  </div>
                  <div className={`text-[10px] mt-0.5 ${palette.muted}`}>{ev.desc}</div>
                </div>
                <span className={`text-[10px] font-bold whitespace-nowrap shrink-0 rounded-lg bg-[#C9A243]/15 px-2 py-1 ${palette.accent}`}>
                  {hijriDisplay}
                </span>
              </div>
              {gregorianText && (
                <div className="flex items-center gap-1.5 rounded-lg bg-black/[0.04] dark:bg-white/[0.06] px-2.5 py-1.5 text-[10px]">
                  <CalendarDays className={`w-3.5 h-3.5 shrink-0 ${palette.accent}`} />
                  <span className={`font-semibold ${palette.muted}`}>
                    {ev.endHijriDay ? 'الموافق:' : 'اليوم الموافق:'}
                  </span>
                  <span className="font-bold">{gregorianText}</span>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}

interface ReadingSessionItem {
  id: string;
  date: string;
  pages: number;
  minutes: number;
}

const STATS_STORAGE_KEY = 'rafiq_reading_sessions_v1';

export function ReadingStatsPhoneTab({
  palette,
  currentPage,
  khatmahPercent,
  suggestedDailyPages,
  completedToday,
  onOpenMushaf,
}: {
  palette: PhonePalette;
  currentPage: number;
  khatmahPercent: number;
  suggestedDailyPages: number;
  completedToday: number;
  onOpenMushaf: () => void;
}) {
  const [sessions, setSessions] = useState<ReadingSessionItem[]>(() => {
    try {
      const raw = localStorage.getItem(STATS_STORAGE_KEY);
      if (raw) return JSON.parse(raw) as ReadingSessionItem[];
    } catch {
      // ignore
    }
    return [
      { id: 's1', date: getTodayGregorianLabel(), pages: Math.max(4, completedToday), minutes: 15 },
    ];
  });

  const totalSessionPages = sessions.reduce((sum, s) => sum + s.pages, 0);
  const totalMinutes = sessions.reduce((sum, s) => sum + s.minutes, 0);

  const handleAddSession = () => {
    const next: ReadingSessionItem = {
      id: `s_${Date.now()}`,
      date: getTodayGregorianLabel(),
      pages: Math.max(4, suggestedDailyPages),
      minutes: 15,
    };
    const updated = [next, ...sessions].slice(0, 12);
    setSessions(updated);
    try {
      localStorage.setItem(STATS_STORAGE_KEY, JSON.stringify(updated));
    } catch {
      // ignore storage quota
    }
  };

  return (
    <div className="flex-1 overflow-y-auto p-3.5 space-y-3">
      <div className="grid grid-cols-2 gap-2">
        <div className={`rounded-2xl border p-3 space-y-1 ${palette.card}`}>
          <div className={`text-[10px] ${palette.muted}`}>تقدم المصحف</div>
          <div className={`text-xl font-bold tabular-nums ${palette.accent}`}>{khatmahPercent}%</div>
          <div className={`text-[10px] tabular-nums ${palette.muted}`}>صفحة {currentPage} من ٦٠٤</div>
        </div>
        <div className={`rounded-2xl border p-3 space-y-1 ${palette.card}`}>
          <div className={`text-[10px] ${palette.muted}`}>إجمالي وقت القراءة</div>
          <div className={`text-xl font-bold tabular-nums ${palette.accent}`}>{totalMinutes} د</div>
          <div className={`text-[10px] tabular-nums ${palette.muted}`}>{totalSessionPages} صفحة مسجلة</div>
        </div>
      </div>

      <div className={`rounded-2xl border p-3.5 space-y-2 ${palette.card}`}>
        <div className="flex items-center justify-between text-xs">
          <span className="font-bold">إنجاز الورد اليومي</span>
          <span className={`font-bold tabular-nums ${palette.accent}`}>
            {completedToday} / {suggestedDailyPages} ص
          </span>
        </div>
        <div className="w-full h-2 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden">
          <div
            className={`h-full ${palette.primaryBg}`}
            style={{
              width: `${
                suggestedDailyPages > 0
                  ? Math.min(100, Math.round((completedToday / suggestedDailyPages) * 100))
                  : 100
              }%`,
            }}
          />
        </div>
        <div className="flex items-center gap-2 pt-1">
          <button
            type="button"
            onClick={onOpenMushaf}
            className={`flex-1 min-h-[38px] rounded-xl ${palette.primaryBg} text-white text-xs font-bold`}
          >
            افتح المصحف الآن
          </button>
          <button
            type="button"
            onClick={handleAddSession}
            className={`min-h-[38px] px-3 rounded-xl border border-[#C9A243]/40 text-xs font-semibold inline-flex items-center gap-1 ${palette.accent}`}
          >
            <Plus className="w-3.5 h-3.5" />
            <span>تسجيل جلسة</span>
          </button>
        </div>
      </div>

      <div className="space-y-1.5">
        <div className={`text-[11px] font-bold ${palette.accent}`}>سجل الجلسات الأخيرة</div>
        {sessions.map((s) => (
          <div key={s.id} className={`rounded-xl border px-3 py-2 flex items-center justify-between text-xs ${palette.card}`}>
            <div>
              <div className="font-semibold tabular-nums">{s.pages} صفحات</div>
              <div className={`text-[10px] ${palette.muted}`}>{s.date}</div>
            </div>
            <span className={`text-[11px] font-bold tabular-nums ${palette.accent}`}>{s.minutes} دقيقة</span>
          </div>
        ))}
      </div>
    </div>
  );
}

const ASMA_AL_HUSNA: Array<[string, string]> = [
  ['الله', 'الاسم الجامع لمعاني الألوهية والربوبية والكمال'],
  ['الرحمن', 'ذو الرحمة الواسعة التي شملت جميع الخلائق'],
  ['الرحيم', 'المنعم بالرحمة الخاصة على عباده المؤمنين'],
  ['الملك', 'المتصرف في ملكه كيف يشاء بلا منازع'],
  ['القدوس', 'المنزه عن كل نقص وعيب'],
  ['السلام', 'السالم من النقائص ومانح الأمان لعباده'],
  ['المؤمن', 'المصدق لرسله والمؤمّن لعباده من الخوف'],
  ['المهيمن', 'الرقيب الحافظ الشهيد على كل شيء'],
  ['العزيز', 'القوي الغالب الذي لا يُقهر'],
  ['الجبار', 'العظيم القاهر الذي يجبر كسر الضعفاء'],
  ['المتكبر', 'المتعالي عن صفات المخلوقين وعن السوء'],
  ['الخالق', 'المبدع لجميع الكائنات من العدم'],
  ['البارئ', 'الموجد للخلق بريئاً من التفاوت والخلل'],
  ['المصور', 'الذي منح كل مخلوق صورته وخصائصه'],
  ['الغفار', 'كثير المغفرة والستر لذنوب عباده'],
  ['القهار', 'الغالب لكل ما سواه وخاضع له كل شيء'],
  ['الوهاب', 'كثير العطاء والهبات بغير عوض'],
  ['الرزاق', 'المتكفل بأرزاق الخلائق كلها'],
  ['الفتاح', 'الذي يفتح أبواب الرحمة والرزق والنصر'],
  ['العليم', 'المحيط علمه بكل ظاهر وباطن'],
  ['القابض', 'الذي يمسك الرزق أو الروح لحكمته'],
  ['الباسط', 'الموسع للرزق والرحمة على من يشاء'],
  ['الخافض', 'الذي يضع من يستحق الهوان بعدله'],
  ['الرافع', 'الذي يرفع أولياءه وأهل طاعته'],
  ['المعز', 'المانح للعزة والرفعة لمن يشاء'],
  ['المذل', 'الذي يذل من طغى وتكبر'],
  ['السميع', 'الذي يسمع كل الأصوات على اختلافها'],
  ['البصير', 'الذي يرى كل شيء مهما دق أو خفي'],
  ['الحكم', 'الحاكم العدل الذي لا راد لقضائه'],
  ['العدل', 'المنزه عن الظلم في أحكامه وأفعاله'],
  ['اللطيف', 'الرفيق بعباده والموصل إليهم مصالحهم برفق'],
  ['الخبير', 'العالم ببواطن الأمور وخفاياها'],
  ['الحليم', 'الذي لا يعاجل بالعقوبة مع قدرته'],
  ['العظيم', 'البالغ غاية العظمة والكمال'],
  ['الغفور', 'الواسع المغفرة لمن تاب واستغفر'],
  ['الشكور', 'الذي يضاعف أجر القليل من العمل'],
  ['العلي', 'المتعالي فوق خلقه بذاته وقدره'],
  ['الكبير', 'الذي كل شيء دونه صغير'],
  ['الحفيظ', 'الحافظ للكون ولأعمال العباد'],
  ['المقيت', 'المقتدر الموصل لكل مخلوق قوته'],
  ['الحسيب', 'الكافي لعباده والمحاسب لهم على أعمالهم'],
  ['الجليل', 'العظيم القدر والصفات'],
  ['الكريم', 'الواسع الجود والعطاء والصفح'],
  ['الرقيب', 'المطلع الذي لا يغيب عنه شيء'],
  ['المجيب', 'الذي يجيب دعاء من دعاه'],
  ['الواسع', 'الذي وسع علمه ورحمته ورزقه كل شيء'],
  ['الحكيم', 'الذي يضع كل شيء في موضعه الصحيح'],
  ['الودود', 'المحب لعباده الصالحين والمحبوب في قلوبهم'],
  ['المجيد', 'الواسع المجد والشرف والكرم'],
  ['الباعث', 'الذي يبعث الموتى يوم القيامة'],
  ['الشهيد', 'الحاضر المطلع على كل شيء'],
  ['الحق', 'الثابت وجوده ووعيده وأمره'],
  ['الوكيل', 'الكفيل بأرزاق العباد ومصالح من توكل عليه'],
  ['القوي', 'صاحب القدرة التامة التي لا يلحقها ضعف'],
  ['المتين', 'الشديد القوة الذي لا يمل ولا ينقطع'],
  ['الولي', 'الناصر والمحب والمتولي لأمر المؤمنين'],
  ['الحميد', 'المستحق للحمد والثناء في كل حال'],
  ['المحصي', 'الذي أحصى كل شيء عدداً وعلماً'],
  ['المبدئ', 'الذي بدأ الخلق أول مرة'],
  ['المعيد', 'الذي يعيد الخلق بعد الموت'],
  ['المحيي', 'واهب الحياة للأبدان والقلوب'],
  ['المميت', 'المقدر للموت على كل حي'],
  ['الحي', 'الدائم الحياة الأزلية الأبدية'],
  ['القيوم', 'القائم بنفسه والمقيم لكل ما سواه'],
  ['الواجد', 'الغني الذي لا يفتقر إلى شيء'],
  ['الماجد', 'العظيم الشرف والفضل'],
  ['الواحد', 'المتفرد في ذاته وأسمائه وصفاته'],
  ['الأحد', 'المنفرد بالكمال الذي لا شريك له'],
  ['الصمد', 'السيد المقصود في الحوائج كلها'],
  ['القادر', 'الذي لا يعجزه شيء في الأرض ولا السماء'],
  ['المقتدر', 'التام القدرة والمبالغ في الإتقان'],
  ['المقدم', 'الذي يقدم من يشاء في الخلق والرتبة'],
  ['المؤخر', 'الذي يؤخر من يشاء لحكمته'],
  ['الأول', 'الذي ليس قبله شيء'],
  ['الآخر', 'الذي ليس بعده شيء'],
  ['الظاهر', 'العالي على كل شيء والظاهر بآياته'],
  ['الباطن', 'المحتجب عن الأبصار العالم بالخفيات'],
  ['الوالي', 'المالك المتصرف في شؤون خلقه'],
  ['المتعالي', 'المنزه عن أوهام الخلق بعلوه'],
  ['البر', 'كثير الإحسان واللطف بعباده'],
  ['التواب', 'الذي يوفق للتوبة ويقبلها'],
  ['المنتقم', 'الذي يعاقب الظالمين بعد إنذارهم'],
  ['العفو', 'الذي يمحو الذنوب ويتجاوز عنها'],
  ['الرؤوف', 'شديد الرحمة واللطف'],
  ['مالك الملك', 'المتصرف في الملك كله يعطي وينزع'],
  ['ذو الجلال والإكرام', 'صاحب العظمة والهيبة والإحسان'],
  ['المقسط', 'العادل في حكمه والمنتصف للمظلوم'],
  ['الجامع', 'الذي يجمع الخلائق ليوم لا ريب فيه'],
  ['الغني', 'المستغني عن خلقه والمغني لهم'],
  ['المغني', 'الذي يغني من يشاء من فضله'],
  ['المانع', 'الذي يمنع الأذى عمن يشاء بحكمته'],
  ['الضار', 'الذي يقدّر الابتلاء لحكمته البالغة'],
  ['النافع', 'الذي يقدّر الخير والنفع لعباده'],
  ['النور', 'هادي السماوات والأرض ومنوّر القلوب'],
  ['الهادي', 'المرشد إلى الصراط المستقيم'],
  ['البديع', 'المبدع على غير مثال سابق'],
  ['الباقي', 'الدائم الوجود الذي لا يفنى'],
  ['الوارث', 'الباقي بعد فناء الخلق أجمعين'],
  ['الرشيد', 'المصيب في تدبيره والمرشد للحق'],
  ['الصبور', 'الذي يمهل العصاة ولا يعجل بالعقوبة'],
];

export function AsmaAlHusnaPhoneTab({ palette }: { palette: PhonePalette }) {
  const [query, setQuery] = useState('');
  const [favorites, setFavorites] = useState<string[]>(() => {
    try {
      const raw = localStorage.getItem('rafiq_asma_favs');
      return raw ? (JSON.parse(raw) as string[]) : ['الرحمن', 'الودود', 'اللطيف'];
    } catch {
      return ['الرحمن', 'الودود', 'اللطيف'];
    }
  });
  const [onlyFavs, setOnlyFavs] = useState(false);

  const filtered = useMemo(() => {
    const q = query.trim();
    return ASMA_AL_HUSNA.map(([name, meaning], idx) => ({
      index: idx + 1,
      name,
      meaning,
    })).filter((item) => {
      if (onlyFavs && !favorites.includes(item.name)) return false;
      if (!q) return true;
      return item.name.includes(q) || item.meaning.includes(q);
    });
  }, [query, onlyFavs, favorites]);

  const toggleFav = (name: string) => {
    setFavorites((prev) => {
      const next = prev.includes(name) ? prev.filter((n) => n !== name) : [...prev, name];
      try {
        localStorage.setItem('rafiq_asma_favs', JSON.stringify(next));
      } catch {
        // ignore storage quota
      }
      return next;
    });
  };

  return (
    <div className="flex-1 overflow-y-auto p-3.5 space-y-3">
      <div className="flex items-center gap-2">
        <div className="relative flex-1">
          <Search className={`w-3.5 h-3.5 absolute right-3 top-1/2 -translate-y-1/2 ${palette.muted}`} />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="ابحث في أسماء الله الحسنى..."
            className="w-full pr-8 pl-3 py-2 text-xs rounded-xl border border-[#C9A243]/35 bg-black/5 dark:bg-white/5 focus:outline-none"
          />
        </div>
        <button
          type="button"
          onClick={() => setOnlyFavs((v) => !v)}
          className={`min-h-[36px] px-2.5 rounded-xl text-[11px] font-semibold border whitespace-nowrap ${
            onlyFavs ? `${palette.chipActive} border-transparent` : 'border-[#C9A243]/35'
          }`}
        >
          المفضلة ({favorites.length})
        </button>
      </div>

      <div className="space-y-2">
        {filtered.map((item) => {
          const isFav = favorites.includes(item.name);
          return (
            <div
              key={item.index}
              className={`rounded-xl border p-3 flex items-start justify-between gap-2.5 ${palette.card}`}
            >
              <div className="min-w-0">
                <div className="flex items-center gap-2">
                  <span className={`text-[10px] font-bold tabular-nums ${palette.muted}`}>
                    {item.index}.
                  </span>
                  <span className={`text-sm font-bold font-quran ${palette.accent}`}>
                    {item.name}
                  </span>
                </div>
                <p className={`text-[11px] leading-5 mt-0.5 ${palette.muted}`}>{item.meaning}</p>
              </div>
              <button
                type="button"
                onClick={() => toggleFav(item.name)}
                aria-label={`حفظ ${item.name} في المفضلة`}
                className="p-1.5 rounded-lg hover:bg-black/5 dark:hover:bg-white/10 shrink-0"
              >
                <Heart
                  className={`w-4 h-4 ${
                    isFav ? 'fill-amber-500 text-amber-500' : palette.muted
                  }`}
                />
              </button>
            </div>
          );
        })}
      </div>
    </div>
  );
}

const WIRD_MESSAGE_PRESETS: Array<{ label: string; text: string }> = [
  {
    label: 'الورد اليومي',
    text: DEFAULT_WIRD_REMINDER_MESSAGE,
  },
  {
    label: 'ربيع القلوب',
    text: 'اجعل القرآن ربيع قلبك اليوم؛ بضع صفحات تفتح لك أبواب السكينة والبركة.',
  },
  {
    label: 'خير الأعمال أدومها',
    text: 'تذكير بوردك القرآني: قليلٌ دائم خيرٌ من كثير منقطع، لا تنسَ نصيبك اليوم.',
  },
  {
    label: 'ورد السكينة',
    text: 'اقرأ ورتّل وردك اليومي الآن، فإن في كلام الله شفاءً للصدور ورفعة للدرجات.',
  },
];

const WIRD_TIME_PRESETS: Array<{ time: string; label: string }> = [
  { time: '05:30', label: 'بعد الفجر' },
  { time: '09:00', label: 'الضحى' },
  { time: '16:00', label: 'العصر' },
  { time: '20:00', label: 'المساء' },
  { time: '22:00', label: 'قبل النوم' },
];

export function WirdReminderSettingsPhoneTab({
  palette,
  enabled,
  reminderTime,
  reminderMessage,
  reminderDays,
  suggestedDailyPages,
  onToggleEnabled,
  onChangeTime,
  onChangeMessage,
  onChangeDays,
  onTestReminder,
}: {
  palette: PhonePalette;
  enabled: boolean;
  reminderTime: string;
  reminderMessage: string;
  reminderDays: number[];
  suggestedDailyPages: number;
  onToggleEnabled: (enabled: boolean) => void;
  onChangeTime: (time: string) => void;
  onChangeMessage: (message: string) => void;
  onChangeDays: (days: number[]) => void;
  onTestReminder: () => void;
}) {
  const toggleDay = (jsDay: number) => {
    const exists = reminderDays.includes(jsDay);
    if (exists) {
      if (reminderDays.length <= 1) return;
      onChangeDays(reminderDays.filter((d) => d !== jsDay));
    } else {
      onChangeDays([...reminderDays, jsDay]);
    }
  };

  const formatTimeDisplay = (hhmm: string) => {
    const [hRaw, mRaw] = hhmm.split(':').map(Number);
    const h = Number.isFinite(hRaw) ? hRaw : 20;
    const m = Number.isFinite(mRaw) ? mRaw : 0;
    const suffix = h >= 12 ? 'م' : 'ص';
    const h12 = h % 12 === 0 ? 12 : h % 12;
    return `${h12}:${String(m).padStart(2, '0')} ${suffix}`;
  };

  const selectedDaysText =
    reminderDays.length === 7
      ? 'جميع أيام الأسبوع'
      : WIRD_WEEK_DAYS.filter((d) => reminderDays.includes(d.jsDay))
          .map((d) => d.label)
          .join('، ');

  const effectiveMessage =
    reminderMessage.trim() || DEFAULT_WIRD_REMINDER_MESSAGE;

  return (
    <div className="flex-1 overflow-y-auto p-3.5 space-y-3">
      {/* تفعيل التذكير والملخص */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <label className="flex items-center justify-between gap-2 cursor-pointer">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className="w-9 h-9 rounded-xl bg-teal-700/10 dark:bg-teal-400/15 flex items-center justify-center shrink-0">
              <BellRing className={`w-4 h-4 ${palette.accent}`} />
            </div>
            <div className="min-w-0">
              <div className="text-xs font-bold">تفعيل إشعارات التذكير بالورد</div>
              <div className={`text-[10px] truncate ${palette.muted}`}>
                {enabled
                  ? `${formatTimeDisplay(reminderTime)} · ${selectedDaysText}`
                  : 'التنبيهات متوقفة حالياً'}
              </div>
            </div>
          </div>
          <input
            type="checkbox"
            checked={enabled}
            onChange={(e) => onToggleEnabled(e.target.checked)}
            className="w-4 h-4 accent-teal-700 shrink-0"
          />
        </label>
      </div>

      {/* توقيت الإشعار اليومي */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-1.5 text-xs font-bold">
            <Clock className={`w-4 h-4 ${palette.accent}`} />
            <span>توقيت التذكير</span>
          </div>
          <span className={`text-[11px] font-bold tabular-nums ${palette.accent}`}>
            {formatTimeDisplay(reminderTime)}
          </span>
        </div>

        <input
          type="time"
          value={reminderTime}
          onChange={(e) => {
            if (e.target.value) onChangeTime(e.target.value);
          }}
          className="w-full min-h-[42px] px-3 py-2 rounded-xl border border-[#C9A243]/35 bg-black/5 dark:bg-white/5 text-xs font-code tabular-nums"
        />

        <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5">
          {WIRD_TIME_PRESETS.map((preset) => {
            const active = reminderTime === preset.time;
            return (
              <button
                key={preset.time}
                type="button"
                onClick={() => onChangeTime(preset.time)}
                className={`min-h-[34px] px-2.5 py-1 rounded-xl text-[10px] font-semibold whitespace-nowrap shrink-0 transition-colors ${
                  active ? palette.chipActive : palette.chipIdle
                }`}
              >
                {preset.label} ({formatTimeDisplay(preset.time)})
              </button>
            );
          })}
        </div>
      </div>

      {/* اختيار الأيام المفضلة للتنبيه */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-1.5 text-xs font-bold">
            <CalendarDays className={`w-4 h-4 ${palette.accent}`} />
            <span>أيام التنبيه المفضلة</span>
          </div>
          <span className={`text-[10px] font-semibold tabular-nums ${palette.muted}`}>
            {reminderDays.length} / 7 أيام
          </span>
        </div>

        <div className="grid grid-cols-4 gap-1.5">
          {WIRD_WEEK_DAYS.map((day) => {
            const active = reminderDays.includes(day.jsDay);
            return (
              <button
                key={day.jsDay}
                type="button"
                onClick={() => toggleDay(day.jsDay)}
                className={`min-h-[38px] px-2 py-1.5 rounded-xl text-[11px] font-semibold transition-colors whitespace-nowrap ${
                  active ? palette.chipActive : palette.chipIdle
                }`}
              >
                {day.shortLabel}
              </button>
            );
          })}
        </div>

        <div className="flex items-center gap-1.5 flex-wrap pt-0.5">
          <button
            type="button"
            onClick={() => onChangeDays(ALL_WIRD_DAYS)}
            className={`px-2.5 py-1 rounded-lg text-[10px] font-semibold ${
              reminderDays.length === 7 ? palette.chipActive : palette.chipIdle
            }`}
          >
            كل الأيام
          </button>
          <button
            type="button"
            onClick={() => onChangeDays([1, 4, 5])}
            className={`px-2.5 py-1 rounded-lg text-[10px] font-semibold ${
              reminderDays.length === 3 &&
              [1, 4, 5].every((d) => reminderDays.includes(d))
                ? palette.chipActive
                : palette.chipIdle
            }`}
          >
            الإثنين والخميس والجمعة
          </button>
          <button
            type="button"
            onClick={() => onChangeDays([0, 1, 2, 3, 4])}
            className={`px-2.5 py-1 rounded-lg text-[10px] font-semibold ${
              reminderDays.length === 5 &&
              [0, 1, 2, 3, 4].every((d) => reminderDays.includes(d))
                ? palette.chipActive
                : palette.chipIdle
            }`}
          >
            الأحد – الخميس
          </button>
        </div>
      </div>

      {/* تخصيص نص رسالة التذكير */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <div className="flex items-center justify-between gap-2">
          <span className="text-xs font-bold">تخصيص نص رسالة التذكير</span>
          <button
            type="button"
            onClick={() => onChangeMessage(DEFAULT_WIRD_REMINDER_MESSAGE)}
            className={`inline-flex items-center gap-1 text-[10px] font-semibold hover:underline ${palette.accent}`}
          >
            <RotateCcw className="w-3 h-3" />
            <span>النص الافتراضي</span>
          </button>
        </div>

        <textarea
          rows={3}
          maxLength={180}
          value={reminderMessage}
          onChange={(e) => onChangeMessage(e.target.value)}
          placeholder="اكتب رسالة التذكير التي تود ظهورها في الإشعار..."
          className="w-full p-2.5 rounded-xl border border-[#C9A243]/35 bg-black/5 dark:bg-white/5 text-xs leading-5 focus:outline-none resize-none"
        />

        <div className="flex items-center justify-between text-[10px]">
          <span className={palette.muted}>اختر عبارة جاهزة أو عدّلها بحرية:</span>
          <span className={`tabular-nums ${palette.muted}`}>{reminderMessage.length}/180</span>
        </div>

        <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5">
          {WIRD_MESSAGE_PRESETS.map((preset) => (
            <button
              key={preset.label}
              type="button"
              onClick={() => onChangeMessage(preset.text)}
              className={`min-h-[32px] px-2.5 py-1 rounded-xl text-[10px] font-semibold whitespace-nowrap shrink-0 ${
                reminderMessage.trim() === preset.text
                  ? palette.chipActive
                  : palette.chipIdle
              }`}
            >
              {preset.label}
            </button>
          ))}
        </div>
      </div>

      {/* معاينة الإشعار وتجربته */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <div className={`text-[11px] font-bold ${palette.accent}`}>معاينة الإشعار اليومي</div>
        <div className="rounded-xl bg-black/5 dark:bg-white/5 p-3 space-y-1">
          <div className="flex items-center justify-between text-[11px] font-bold">
            <span>تذكير الورد اليومي · {suggestedDailyPages} صفحة</span>
            <span className={`tabular-nums ${palette.accent}`}>{formatTimeDisplay(reminderTime)}</span>
          </div>
          <p className={`text-[11px] leading-5 ${palette.muted}`}>{effectiveMessage}</p>
        </div>
        <button
          type="button"
          onClick={onTestReminder}
          className={`w-full min-h-[44px] rounded-xl ${palette.primaryBg} text-white text-xs font-bold inline-flex items-center justify-center gap-1.5 hover:opacity-90`}
        >
          <Bell className="w-4 h-4" />
          <span>تجربة تنبيه الورد الآن</span>
        </button>
      </div>
    </div>
  );
}

