import { useEffect, useMemo, useState } from 'react';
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
  Moon,
  RotateCcw,
  Search,
  Settings,
  Sparkles,
  Sun,
  TrendingUp,
} from 'lucide-react';
import { RajabShabanPanel } from './RajabShabanPanel';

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
          title: 'تذكير الورد اليومي والأذكار',
          subtitle:
            wirdReminderSummary ??
            'ضبط الساعة والدقيقة للورد اليومي وتنبيهات أذكار الصباح والمساء',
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

      <RajabShabanPanel palette={palette} />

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

interface KhatmahPlanState {
  targetDays: number;
  startDateIso: string;
  startPage: number;
  pagesCompletedTotal: number;
}

const KHATMAH_PLAN_STORAGE_KEY = 'rafiq_khatmah_plan_v1';
const TOTAL_MUSHAF_PAGES = 604;

function getTodayIso(): string {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

function diffDaysInclusive(startIso: string, endIso: string): number {
  const a = new Date(`${startIso}T12:00:00`).getTime();
  const b = new Date(`${endIso}T12:00:00`).getTime();
  if (!Number.isFinite(a) || !Number.isFinite(b)) return 1;
  return Math.max(1, Math.floor((b - a) / 86400000) + 1);
}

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

  const [plan, setPlan] = useState<KhatmahPlanState>(() => {
    try {
      const raw = localStorage.getItem(KHATMAH_PLAN_STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw) as Partial<KhatmahPlanState>;
        if (parsed.targetDays && parsed.startDateIso) {
          return {
            targetDays: Math.max(5, Math.min(365, Number(parsed.targetDays) || 30)),
            startDateIso: parsed.startDateIso,
            startPage: Math.max(1, Math.min(TOTAL_MUSHAF_PAGES, Number(parsed.startPage) || 1)),
            pagesCompletedTotal: Math.max(0, Number(parsed.pagesCompletedTotal) || 0),
          };
        }
      }
    } catch {
      // ignore
    }
    return {
      targetDays: 30,
      startDateIso: getTodayIso(),
      startPage: Math.max(1, Math.min(TOTAL_MUSHAF_PAGES, currentPage)),
      pagesCompletedTotal: Math.max(0, completedToday),
    };
  });

  const [customDaysInput, setCustomDaysInput] = useState<string>(String(plan.targetDays));
  const [rebalanceNotice, setRebalanceNotice] = useState<string | null>(null);

  const persistPlan = (next: KhatmahPlanState) => {
    setPlan(next);
    try {
      localStorage.setItem(KHATMAH_PLAN_STORAGE_KEY, JSON.stringify(next));
    } catch {
      // ignore
    }
  };

  const todayIso = getTodayIso();
  const elapsedDays = diffDaysInclusive(plan.startDateIso, todayIso);
  const remainingDays = Math.max(1, plan.targetDays - elapsedDays + 1);
  const actualReadPages = Math.min(
    TOTAL_MUSHAF_PAGES,
    Math.max(plan.pagesCompletedTotal, Math.max(0, currentPage - 1))
  );
  const remainingPages = Math.max(0, TOTAL_MUSHAF_PAGES - actualReadPages);
  const baseDailyTarget = Math.max(1, Math.ceil((TOTAL_MUSHAF_PAGES - (plan.startPage - 1)) / plan.targetDays));
  const expectedByToday = Math.min(
    TOTAL_MUSHAF_PAGES,
    (plan.startPage - 1) + baseDailyTarget * Math.max(0, elapsedDays - 1)
  );
  const missedPages = Math.max(0, expectedByToday - actualReadPages);
  const adjustedDailyTarget =
    remainingPages === 0 ? 0 : Math.max(1, Math.ceil(remainingPages / remainingDays));
  const planPercent = Math.min(100, Math.round((actualReadPages / TOTAL_MUSHAF_PAGES) * 100));
  const estimatedFinishDate = useMemo(() => {
    const finish = new Date();
    finish.setDate(finish.getDate() + Math.max(0, remainingDays - 1));
    return formatGregorianDateAr(finish, false);
  }, [remainingDays]);

  const totalSessionPages = sessions.reduce((sum, s) => sum + s.pages, 0);
  const totalMinutes = sessions.reduce((sum, s) => sum + s.minutes, 0);

  const handleSelectTargetDays = (days: number) => {
    const clamped = Math.max(5, Math.min(365, Math.round(days)));
    setCustomDaysInput(String(clamped));
    persistPlan({
      targetDays: clamped,
      startDateIso: todayIso,
      startPage: Math.min(TOTAL_MUSHAF_PAGES, actualReadPages + 1),
      pagesCompletedTotal: actualReadPages,
    });
    setRebalanceNotice(
      `تم تحديث الخطة إلى ${toArabicDigits(clamped)} يوماً بورد يومي ${toArabicDigits(
        Math.max(1, Math.ceil(Math.max(1, TOTAL_MUSHAF_PAGES - actualReadPages) / clamped))
      )} صفحة`
    );
    window.setTimeout(() => setRebalanceNotice(null), 3000);
  };

  const handleAutoRebalance = () => {
    const newStartPage = Math.min(TOTAL_MUSHAF_PAGES, actualReadPages + 1);
    const nextPlan: KhatmahPlanState = {
      targetDays: remainingDays,
      startDateIso: todayIso,
      startPage: newStartPage,
      pagesCompletedTotal: actualReadPages,
    };
    persistPlan(nextPlan);
    setRebalanceNotice(
      `تمت إعادة التوزيع تلقائياً: ${toArabicDigits(adjustedDailyTarget)} صفحة يومياً خلال ${toArabicDigits(remainingDays)} يوماً`
    );
    window.setTimeout(() => setRebalanceNotice(null), 3200);
  };

  const handleLogPages = (pagesToAdd: number, minutesToAdd: number) => {
    const nextSession: ReadingSessionItem = {
      id: `s_${Date.now()}`,
      date: getTodayGregorianLabel(),
      pages: pagesToAdd,
      minutes: minutesToAdd,
    };
    const updatedSessions = [nextSession, ...sessions].slice(0, 12);
    setSessions(updatedSessions);
    try {
      localStorage.setItem(STATS_STORAGE_KEY, JSON.stringify(updatedSessions));
    } catch {
      // ignore storage quota
    }
    const nextTotal = Math.min(TOTAL_MUSHAF_PAGES, actualReadPages + pagesToAdd);
    persistPlan({
      ...plan,
      pagesCompletedTotal: nextTotal,
    });
  };

  const handleResetPlan = () => {
    const reset: KhatmahPlanState = {
      targetDays: 30,
      startDateIso: todayIso,
      startPage: 1,
      pagesCompletedTotal: 0,
    };
    setCustomDaysInput('30');
    persistPlan(reset);
    setRebalanceNotice('تم بدء خطة ختمة جديدة من الصفحة ١');
    window.setTimeout(() => setRebalanceNotice(null), 2600);
  };

  const effectiveDaily = adjustedDailyTarget || Math.max(4, suggestedDailyPages);

  return (
    <div className="flex-1 overflow-y-auto p-3.5 space-y-3">
      {/* خطة الختمة المرنة ذاتية إعادة الجدولة */}
      <div className={`rounded-2xl border p-3.5 space-y-3 ${palette.card}`}>
        <div className="flex items-center justify-between gap-2">
          <div>
            <div className="text-xs font-bold">خطة الختمة المرنة</div>
            <div className={`text-[10px] ${palette.muted}`}>
              إعادة توزيع تلقائية للصفحات المتبقية عند فوات أي يوم
            </div>
          </div>
          <button
            type="button"
            onClick={handleResetPlan}
            title="بدء ختمة جديدة"
            className={`p-1.5 rounded-lg border border-[#C9A243]/35 ${palette.muted} hover:opacity-85`}
          >
            <RotateCcw className="w-3.5 h-3.5" />
          </button>
        </div>

        {/* اختيار المدة */}
        <div className="grid grid-cols-4 gap-1.5">
          {[15, 30, 45, 60].map((d) => {
            const active = plan.targetDays === d;
            return (
              <button
                key={d}
                type="button"
                onClick={() => handleSelectTargetDays(d)}
                className={`py-1.5 rounded-xl text-[11px] font-bold transition-colors ${
                  active ? palette.chipActive : palette.chipIdle
                }`}
              >
                {toArabicDigits(d)} يوماً
              </button>
            );
          })}
        </div>

        {/* مدة مخصصة */}
        <div className="flex items-center gap-2">
          <input
            type="number"
            min={5}
            max={365}
            value={customDaysInput}
            onChange={(e) => setCustomDaysInput(e.target.value)}
            className="flex-1 min-h-[34px] px-2.5 rounded-xl border border-[#C9A243]/35 bg-black/5 dark:bg-white/5 text-xs font-bold tabular-nums focus:outline-none"
            placeholder="عدد أيام مخصص (٥-٣٦٥)"
          />
          <button
            type="button"
            onClick={() => {
              const num = Number(customDaysInput);
              if (Number.isFinite(num) && num >= 5) handleSelectTargetDays(num);
            }}
            className={`min-h-[34px] px-3 rounded-xl text-[11px] font-bold ${palette.primaryBg} text-white`}
          >
            اعتماد
          </button>
        </div>

        {/* ملخص الخطة الذكي */}
        <div className="grid grid-cols-3 gap-1.5 text-center">
          <div className="rounded-xl bg-black/[0.04] dark:bg-white/[0.05] p-2">
            <div className={`text-[9.5px] ${palette.muted}`}>الورد اليومي</div>
            <div className={`text-sm font-bold tabular-nums ${palette.accent}`}>
              {toArabicDigits(adjustedDailyTarget)} ص
            </div>
          </div>
          <div className="rounded-xl bg-black/[0.04] dark:bg-white/[0.05] p-2">
            <div className={`text-[9.5px] ${palette.muted}`}>المتبقي</div>
            <div className={`text-sm font-bold tabular-nums ${palette.accent}`}>
              {toArabicDigits(remainingPages)} ص
            </div>
          </div>
          <div className="rounded-xl bg-black/[0.04] dark:bg-white/[0.05] p-2">
            <div className={`text-[9.5px] ${palette.muted}`}>الأيام المتبقية</div>
            <div className={`text-sm font-bold tabular-nums ${palette.accent}`}>
              {toArabicDigits(remainingDays)} ي
            </div>
          </div>
        </div>

        {/* شريط التقدم العام */}
        <div className="space-y-1">
          <div className="flex items-center justify-between text-[10.5px]">
            <span className="font-semibold">
              التقدم الكلي: {toArabicDigits(actualReadPages)} / ٦٠٤ صفحة
            </span>
            <span className={`font-bold tabular-nums ${palette.accent}`}>
              {toArabicDigits(planPercent)}%
            </span>
          </div>
          <div className="w-full h-2 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden">
            <div
              className={`h-full ${palette.primaryBg} transition-[width] duration-300`}
              style={{ width: `${planPercent}%` }}
            />
          </div>
          <div className={`text-[10px] ${palette.muted}`}>
            تاريخ الختمة المتوقع: {estimatedFinishDate}
          </div>
        </div>

        {/* تنبيه إعادة الجدولة عند التأخر */}
        {missedPages > 0 ? (
          <div className="rounded-xl bg-amber-500/12 border border-amber-500/40 p-2.5 space-y-2">
            <div className="text-[11px] font-bold text-amber-800 dark:text-amber-300">
              متأخر عن الجدول بـ {toArabicDigits(missedPages)} صفحة
            </div>
            <button
              type="button"
              onClick={handleAutoRebalance}
              className="w-full py-2 rounded-xl bg-amber-600 hover:bg-amber-700 text-white text-[11px] font-bold"
            >
              إعادة توزيع المتبقي تلقائياً ({toArabicDigits(adjustedDailyTarget)} ص/يوم)
            </button>
          </div>
        ) : (
          <button
            type="button"
            onClick={handleAutoRebalance}
            className={`w-full py-2 rounded-xl border border-[#C9A243]/40 text-[11px] font-bold ${palette.accent} hover:bg-[#C9A243]/10`}
          >
            تحديث وإعادة موازنة الجدول اليومي
          </button>
        )}

        {rebalanceNotice && (
          <div className="text-[10.5px] font-bold text-center text-emerald-700 dark:text-emerald-300 bg-emerald-600/10 border border-emerald-500/35 rounded-xl py-1.5 px-2">
            {rebalanceNotice}
          </div>
        )}
      </div>

      {/* إحصائيات القراءة السريعة */}
      <div className="grid grid-cols-2 gap-2">
        <div className={`rounded-2xl border p-3 space-y-1 ${palette.card}`}>
          <div className={`text-[10px] ${palette.muted}`}>تقدم المصحف</div>
          <div className={`text-xl font-bold tabular-nums ${palette.accent}`}>
            {toArabicDigits(Math.max(khatmahPercent, planPercent))}%
          </div>
          <div className={`text-[10px] tabular-nums ${palette.muted}`}>
            صفحة {toArabicDigits(currentPage)} من ٦٠٤
          </div>
        </div>
        <div className={`rounded-2xl border p-3 space-y-1 ${palette.card}`}>
          <div className={`text-[10px] ${palette.muted}`}>إجمالي وقت القراءة</div>
          <div className={`text-xl font-bold tabular-nums ${palette.accent}`}>
            {toArabicDigits(totalMinutes)} د
          </div>
          <div className={`text-[10px] tabular-nums ${palette.muted}`}>
            {toArabicDigits(totalSessionPages)} صفحة مسجلة
          </div>
        </div>
      </div>

      {/* أزرار تسجيل القراءة السريعة */}
      <div className={`rounded-2xl border p-3 space-y-2 ${palette.card}`}>
        <div className="text-[11px] font-bold">تسجيل سريع لقراءة اليوم</div>
        <div className="grid grid-cols-3 gap-1.5">
          <button
            type="button"
            onClick={() => handleLogPages(4, 10)}
            className={`py-2 rounded-xl border border-[#C9A243]/35 text-[11px] font-bold ${palette.accent}`}
          >
            +٤ ص
          </button>
          <button
            type="button"
            onClick={() => handleLogPages(effectiveDaily, 20)}
            className={`py-2 rounded-xl border border-[#C9A243]/35 text-[11px] font-bold ${palette.accent}`}
          >
            +ورد اليوم ({toArabicDigits(effectiveDaily)})
          </button>
          <button
            type="button"
            onClick={() => handleLogPages(20, 35)}
            className={`py-2 rounded-xl border border-[#C9A243]/35 text-[11px] font-bold ${palette.accent}`}
          >
            +جزء (٢٠)
          </button>
        </div>
        <button
          type="button"
          onClick={onOpenMushaf}
          className={`w-full min-h-[38px] rounded-xl ${palette.primaryBg} text-white text-xs font-bold inline-flex items-center justify-center gap-1.5`}
        >
          <BookOpen className="w-3.5 h-3.5" />
          <span>افتح المصحف لمتابعة الورد</span>
        </button>
      </div>

      <div className="space-y-1.5">
        <div className={`text-[11px] font-bold ${palette.accent}`}>سجل الجلسات الأخيرة</div>
        {sessions.map((s) => (
          <div key={s.id} className={`rounded-xl border px-3 py-2 flex items-center justify-between text-xs ${palette.card}`}>
            <div>
              <div className="font-semibold tabular-nums">{toArabicDigits(s.pages)} صفحات</div>
              <div className={`text-[10px] ${palette.muted}`}>{s.date}</div>
            </div>
            <span className={`text-[11px] font-bold tabular-nums ${palette.accent}`}>
              {toArabicDigits(s.minutes)} دقيقة
            </span>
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

const MORNING_ADHKAR_PRESETS: Array<{ time: string; label: string }> = [
  { time: '05:00', label: '5:00 ص' },
  { time: '06:00', label: '6:00 ص' },
  { time: '07:30', label: '7:30 ص' },
];

const EVENING_ADHKAR_PRESETS: Array<{ time: string; label: string }> = [
  { time: '16:00', label: '4:00 م' },
  { time: '17:00', label: '5:00 م' },
  { time: '18:30', label: '6:30 م' },
];

function normalizeAsciiDigitsWeb(raw: string): string {
  return raw
    .replace(/[٠-٩]/g, (d) => String(d.charCodeAt(0) - 0x0660))
    .replace(/[۰-۹]/g, (d) => String(d.charCodeAt(0) - 0x06f0))
    .replace(/[^0-9]/g, '');
}

function parseHhMm(hhmm: string, fallbackH = 20, fallbackM = 0): { hour24: number; minute: number } {
  const [hRaw, mRaw] = hhmm.split(':').map(Number);
  const hour24 = Number.isFinite(hRaw) && hRaw >= 0 && hRaw <= 23 ? hRaw : fallbackH;
  const minute = Number.isFinite(mRaw) && mRaw >= 0 && mRaw <= 59 ? mRaw : fallbackM;
  return { hour24, minute };
}

function toHhMm(hour24: number, minute: number): string {
  const h = Math.max(0, Math.min(23, Math.trunc(hour24)));
  const m = Math.max(0, Math.min(59, Math.trunc(minute)));
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`;
}

function ManualTimeHourMinuteInput({
  palette,
  valueHhMm,
  onChangeHhMm,
  showStepButtons = false,
}: {
  palette: PhonePalette;
  valueHhMm: string;
  onChangeHhMm: (next: string) => void;
  showStepButtons?: boolean;
}) {
  const { hour24, minute } = parseHhMm(valueHhMm);
  const isPm = hour24 >= 12;
  const hour12 = hour24 % 12 === 0 ? 12 : hour24 % 12;

  const [hourText, setHourText] = useState(String(hour12));
  const [minuteText, setMinuteText] = useState(String(minute).padStart(2, '0'));

  useEffect(() => {
    setHourText(String(hour12));
    setMinuteText(String(minute).padStart(2, '0'));
  }, [hour12, minute]);

  const handleHourInput = (raw: string) => {
    const clean = normalizeAsciiDigitsWeb(raw).slice(0, 2);
    setHourText(clean);
    if (!clean) return;
    const parsed = Number.parseInt(clean, 10);
    if (!Number.isFinite(parsed)) return;
    let next24 = hour24;
    if (parsed >= 13 && parsed <= 23) {
      next24 = parsed;
    } else if (parsed === 0) {
      next24 = 0;
    } else if (parsed >= 1 && parsed <= 12) {
      const base = parsed % 12;
      next24 = isPm ? base + 12 : base;
    } else {
      return;
    }
    onChangeHhMm(toHhMm(next24, minute));
  };

  const handleMinuteInput = (raw: string) => {
    const clean = normalizeAsciiDigitsWeb(raw).slice(0, 2);
    setMinuteText(clean);
    if (!clean) return;
    const parsed = Number.parseInt(clean, 10);
    if (!Number.isFinite(parsed) || parsed < 0 || parsed > 59) return;
    onChangeHhMm(toHhMm(hour24, parsed));
  };

  const stepMinutes = (delta: number) => {
    const total = ((hour24 * 60 + minute + delta) % 1440 + 1440) % 1440;
    onChangeHhMm(toHhMm(Math.floor(total / 60), total % 60));
  };

  return (
    <div className="space-y-2">
      <div className="grid grid-cols-12 gap-1.5 items-end" dir="rtl">
        <label className="col-span-4 space-y-1">
          <span className={`block text-[10px] font-semibold ${palette.muted}`}>الساعة</span>
          <input
            type="text"
            inputMode="numeric"
            maxLength={2}
            value={hourText}
            onChange={(e) => handleHourInput(e.target.value)}
            onBlur={() => setHourText(String(hour12))}
            placeholder="1-12"
            className="w-full min-h-[40px] px-2.5 rounded-xl border border-[#C9A243]/35 bg-black/5 dark:bg-white/5 text-center text-sm font-bold tabular-nums focus:outline-none focus:border-teal-600"
          />
        </label>

        <div className="col-span-1 text-center pb-2 font-bold text-base opacity-70">:</div>

        <label className="col-span-4 space-y-1">
          <span className={`block text-[10px] font-semibold ${palette.muted}`}>الدقيقة</span>
          <input
            type="text"
            inputMode="numeric"
            maxLength={2}
            value={minuteText}
            onChange={(e) => handleMinuteInput(e.target.value)}
            onBlur={() => setMinuteText(String(minute).padStart(2, '0'))}
            placeholder="00-59"
            className="w-full min-h-[40px] px-2.5 rounded-xl border border-[#C9A243]/35 bg-black/5 dark:bg-white/5 text-center text-sm font-bold tabular-nums focus:outline-none focus:border-teal-600"
          />
        </label>

        <div className="col-span-3 grid grid-cols-2 gap-1">
          <button
            type="button"
            onClick={() => onChangeHhMm(toHhMm(hour12 % 12, minute))}
            className={`min-h-[40px] rounded-xl text-[11px] font-bold transition-colors ${
              !isPm ? palette.chipActive : palette.chipIdle
            }`}
          >
            ص
          </button>
          <button
            type="button"
            onClick={() => onChangeHhMm(toHhMm((hour12 % 12) + 12, minute))}
            className={`min-h-[40px] rounded-xl text-[11px] font-bold transition-colors ${
              isPm ? palette.chipActive : palette.chipIdle
            }`}
          >
            م
          </button>
        </div>
      </div>

      {showStepButtons && (
        <div className="grid grid-cols-2 gap-1.5">
          <button
            type="button"
            onClick={() => stepMinutes(-15)}
            className={`min-h-[34px] rounded-xl text-[11px] font-semibold ${palette.chipIdle}`}
          >
            -15 دقيقة
          </button>
          <button
            type="button"
            onClick={() => stepMinutes(15)}
            className={`min-h-[34px] rounded-xl text-[11px] font-semibold ${palette.chipIdle}`}
          >
            +15 دقيقة
          </button>
        </div>
      )}
    </div>
  );
}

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
  morningAdhkarEnabled,
  morningAdhkarTime,
  eveningAdhkarEnabled,
  eveningAdhkarTime,
  onToggleMorningAdhkar,
  onChangeMorningAdhkarTime,
  onTestMorningAdhkar,
  onToggleEveningAdhkar,
  onChangeEveningAdhkarTime,
  onTestEveningAdhkar,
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
  morningAdhkarEnabled: boolean;
  morningAdhkarTime: string;
  eveningAdhkarEnabled: boolean;
  eveningAdhkarTime: string;
  onToggleMorningAdhkar: (enabled: boolean) => void;
  onChangeMorningAdhkarTime: (time: string) => void;
  onTestMorningAdhkar: () => void;
  onToggleEveningAdhkar: (enabled: boolean) => void;
  onChangeEveningAdhkarTime: (time: string) => void;
  onTestEveningAdhkar: () => void;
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

      {/* توقيت الإشعار اليومي بالساعة والدقيقة */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-1.5 text-xs font-bold">
            <Clock className={`w-4 h-4 ${palette.accent}`} />
            <span>توقيت الورد (اكتب الساعة والدقيقة)</span>
          </div>
          <span className={`text-[11px] font-bold tabular-nums ${palette.accent}`}>
            {formatTimeDisplay(reminderTime)}
          </span>
        </div>

        <ManualTimeHourMinuteInput
          palette={palette}
          valueHhMm={reminderTime}
          onChangeHhMm={onChangeTime}
          showStepButtons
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

      {/* معاينة الإشعار وتجربته للورد */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <div className={`text-[11px] font-bold ${palette.accent}`}>معاينة إشعار الورد اليومي</div>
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
          className={`w-full min-h-[42px] rounded-xl ${palette.primaryBg} text-white text-xs font-bold inline-flex items-center justify-center gap-1.5 hover:opacity-90`}
        >
          <Bell className="w-4 h-4" />
          <span>تجربة تنبيه الورد الآن</span>
        </button>
      </div>

      {/* تنبيه أذكار الصباح */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <label className="flex items-center justify-between gap-2 cursor-pointer">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className="w-9 h-9 rounded-xl bg-amber-500/15 flex items-center justify-center shrink-0">
              <Sun className="w-4 h-4 text-amber-600 dark:text-amber-400" />
            </div>
            <div className="min-w-0">
              <div className="text-xs font-bold">تنبيه أذكار الصباح</div>
              <div className={`text-[10px] truncate ${palette.muted}`}>
                {morningAdhkarEnabled
                  ? `موعد الإشعار يومياً: ${formatTimeDisplay(morningAdhkarTime)}`
                  : 'مطفأ — فعّله ليصلك إشعار أذكار الصباح'}
              </div>
            </div>
          </div>
          <input
            type="checkbox"
            checked={morningAdhkarEnabled}
            onChange={(e) => onToggleMorningAdhkar(e.target.checked)}
            className="w-4 h-4 accent-teal-700 shrink-0"
          />
        </label>

        <ManualTimeHourMinuteInput
          palette={palette}
          valueHhMm={morningAdhkarTime}
          onChangeHhMm={onChangeMorningAdhkarTime}
        />

        <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5">
          {MORNING_ADHKAR_PRESETS.map((preset) => (
            <button
              key={preset.time}
              type="button"
              onClick={() => {
                onChangeMorningAdhkarTime(preset.time);
                if (!morningAdhkarEnabled) onToggleMorningAdhkar(true);
              }}
              className={`min-h-[32px] px-2.5 py-1 rounded-xl text-[10px] font-semibold whitespace-nowrap shrink-0 ${
                morningAdhkarTime === preset.time ? palette.chipActive : palette.chipIdle
              }`}
            >
              {preset.label}
            </button>
          ))}
        </div>

        <button
          type="button"
          onClick={onTestMorningAdhkar}
          className={`w-full min-h-[38px] rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1.5 ${palette.chipIdle}`}
        >
          <Bell className="w-3.5 h-3.5" />
          <span>تجربة إشعار أذكار الصباح</span>
        </button>
      </div>

      {/* تنبيه أذكار المساء */}
      <div className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}>
        <label className="flex items-center justify-between gap-2 cursor-pointer">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className="w-9 h-9 rounded-xl bg-teal-700/10 dark:bg-teal-400/15 flex items-center justify-center shrink-0">
              <Moon className={`w-4 h-4 ${palette.accent}`} />
            </div>
            <div className="min-w-0">
              <div className="text-xs font-bold">تنبيه أذكار المساء</div>
              <div className={`text-[10px] truncate ${palette.muted}`}>
                {eveningAdhkarEnabled
                  ? `موعد الإشعار يومياً: ${formatTimeDisplay(eveningAdhkarTime)}`
                  : 'مطفأ — فعّله ليصلك إشعار أذكار المساء'}
              </div>
            </div>
          </div>
          <input
            type="checkbox"
            checked={eveningAdhkarEnabled}
            onChange={(e) => onToggleEveningAdhkar(e.target.checked)}
            className="w-4 h-4 accent-teal-700 shrink-0"
          />
        </label>

        <ManualTimeHourMinuteInput
          palette={palette}
          valueHhMm={eveningAdhkarTime}
          onChangeHhMm={onChangeEveningAdhkarTime}
        />

        <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5">
          {EVENING_ADHKAR_PRESETS.map((preset) => (
            <button
              key={preset.time}
              type="button"
              onClick={() => {
                onChangeEveningAdhkarTime(preset.time);
                if (!eveningAdhkarEnabled) onToggleEveningAdhkar(true);
              }}
              className={`min-h-[32px] px-2.5 py-1 rounded-xl text-[10px] font-semibold whitespace-nowrap shrink-0 ${
                eveningAdhkarTime === preset.time ? palette.chipActive : palette.chipIdle
              }`}
            >
              {preset.label}
            </button>
          ))}
        </div>

        <button
          type="button"
          onClick={onTestEveningAdhkar}
          className={`w-full min-h-[38px] rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1.5 ${palette.chipIdle}`}
        >
          <Bell className="w-3.5 h-3.5" />
          <span>تجربة إشعار أذكار المساء</span>
        </button>
      </div>
    </div>
  );
}

