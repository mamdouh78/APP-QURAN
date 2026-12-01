import { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  Bell,
  BellRing,
  Bookmark,
  BookOpen,
  CalendarDays,
  CheckCircle2,
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  ChevronUp,
  Clock,
  CloudDownload,
  CloudOff,
  Compass,
  FolderKanban,
  Heart,
  Home,
  LayoutGrid,
  Library,
  List,
  Maximize2,
  Mic,
  Minimize2,
  Minus,
  MoonStar,
  Pause,
  Play,
  Plus,
  Radio,
  Repeat,
  Search,
  Settings,
  Sparkles,
  Square,
  Sun,
  Trash2,
  User,
  Volume2,
  X,
  ZoomIn,
  ZoomOut,
} from 'lucide-react';
import {
  clearCachedMushafPages,
  fetchAndStoreFullMushaf,
  fetchPageAyahs,
  fetchSurahAyahs,
  FULL_SURAH_DIRECTORY,
  loadCachedMushafPages,
  MushafPageAyahItem,
  MushafPageItem,
  stripLeadingBismillah,
} from '../utils/mushafStore';
import {
  TAFSIR_BOOKS_CATALOG,
  loadDownloadedTafsirSummaries,
  downloadFullTafsirBook,
  deleteDownloadedTafsirBook,
  fetchSingleAyahTafsir,
  getCachedOfflineTafsir,
  type DownloadedTafsirSummary,
  type TafsirBookId as StoreTafsirId,
} from '../utils/tafsirStore';
import {
  ADHAN_STORAGE_KEYS,
  calculatePrayerStatus,
  closeAdhanWebNotification,
  closeOngoingWebNotification,
  findDueAdhanPrayer,
  formatTime12h,
  getWebNotificationPermission,
  isWebNotificationSupported,
  loadSavedPrayerPrefs,
  MUEZZINS,
  NextPrayerStatus,
  requestWebNotificationPermission,
  resolveMuezzinForPrayer,
  syncOngoingWebNotification,
  triggerAdhanWebNotification,
} from '../utils/prayerNotificationManager';
import { AdhkarPhoneTab } from './AdhkarPhoneTab';
import { AppIcon } from './AppIcon';
import { DeveloperDuaaModal } from './DeveloperDuaaModal';
import {
  FAVORITE_AYAHS_STORAGE_KEY,
  FavoriteAyahItem,
  FavoritesPhoneTab,
  loadFavoriteAyahs,
  resolveAyahTafsirText,
  useArabicTafsirSpeech,
} from './FavoritesPhoneTab';
import { HomePhoneTab } from './HomePhoneTab';
import {
  ALL_WIRD_DAYS,
  AsmaAlHusnaPhoneTab,
  DEFAULT_WIRD_REMINDER_MESSAGE,
  HijriCalendarPhoneTab,
  MoreMenuHub,
  MoreSectionId,
  ReadingStatsPhoneTab,
  WirdReminderSettingsPhoneTab,
} from './MoreUsefulPanels';
import { PrayerPhoneTab } from './PrayerPhoneTab';
import {
  LIVE_RADIO_STATIONS,
  LiveStationItem,
  RadioConnectionState,
  RadioPhoneTab,
} from './RadioPhoneTab';
import { RecitationPhoneTab } from './RecitationPhoneTab';
import {
  AppColorTheme,
  FontStyle,
  getFontClassName,
  IslamicPatternStyle,
  PhoneTheme,
  SettingsPhoneTab,
} from './SettingsPhoneTab';
import { StorageManagementPhoneTab } from './StorageManagementPhoneTab';

interface AyahItem {
  numberInSurah: number;
  text: string;
  page: number;
  juz: number;
}

interface SurahItem {
  number: number;
  name: string;
  type: string;
  ayahs: AyahItem[];
}

type RiwayahId = 'all' | 'حفص عن عاصم' | 'ورش عن نافع' | 'قالون عن نافع' | 'شعبة عن عاصم' | 'الدوري عن أبي عمرو';

interface QariItem {
  id: string;
  name: string;
  riwayah: Exclude<RiwayahId, 'all'>;
  country: string;
  streamBase: string;
}

const SAMPLE_SURAHS: SurahItem[] = [
  {
    number: 1,
    name: 'الفاتحة',
    type: 'مكية',
    ayahs: [
      { numberInSurah: 1, text: 'بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ', page: 1, juz: 1 },
      { numberInSurah: 2, text: 'الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ', page: 1, juz: 1 },
      { numberInSurah: 3, text: 'الرَّحْمَٰنِ الرَّحِيمِ', page: 1, juz: 1 },
      { numberInSurah: 4, text: 'مَالِكِ يَوْمِ الدِّينِ', page: 1, juz: 1 },
      { numberInSurah: 5, text: 'إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ', page: 1, juz: 1 },
      { numberInSurah: 6, text: 'اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ', page: 1, juz: 1 },
      {
        numberInSurah: 7,
        text: 'صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ',
        page: 1,
        juz: 1,
      },
    ],
  },
  {
    number: 103,
    name: 'العصر',
    type: 'مكية',
    ayahs: [
      { numberInSurah: 1, text: 'وَالْعَصْرِ', page: 601, juz: 30 },
      { numberInSurah: 2, text: 'إِنَّ الْإِنسَانَ لَفِي خُسْرٍ', page: 601, juz: 30 },
      {
        numberInSurah: 3,
        text: 'إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ',
        page: 601,
        juz: 30,
      },
    ],
  },
  {
    number: 108,
    name: 'الكوثر',
    type: 'مكية',
    ayahs: [
      { numberInSurah: 1, text: 'إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ', page: 602, juz: 30 },
      { numberInSurah: 2, text: 'فَصَلِّ لِرَبِّكَ وَانْحَرْ', page: 602, juz: 30 },
      { numberInSurah: 3, text: 'إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ', page: 602, juz: 30 },
    ],
  },
  {
    number: 112,
    name: 'الإخلاص',
    type: 'مكية',
    ayahs: [
      { numberInSurah: 1, text: 'قُلْ هُوَ اللَّهُ أَحَدٌ', page: 604, juz: 30 },
      { numberInSurah: 2, text: 'اللَّهُ الصَّمَدُ', page: 604, juz: 30 },
      { numberInSurah: 3, text: 'لَمْ يَلِدْ وَلَمْ يُولَدْ', page: 604, juz: 30 },
      { numberInSurah: 4, text: 'وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ', page: 604, juz: 30 },
    ],
  },
  {
    number: 113,
    name: 'الفلق',
    type: 'مكية',
    ayahs: [
      { numberInSurah: 1, text: 'قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ', page: 604, juz: 30 },
      { numberInSurah: 2, text: 'مِن شَرِّ مَا خَلَقَ', page: 604, juz: 30 },
      { numberInSurah: 3, text: 'وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ', page: 604, juz: 30 },
      { numberInSurah: 4, text: 'وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ', page: 604, juz: 30 },
      { numberInSurah: 5, text: 'وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ', page: 604, juz: 30 },
    ],
  },
  {
    number: 114,
    name: 'الناس',
    type: 'مكية',
    ayahs: [
      { numberInSurah: 1, text: 'قُلْ أَعُوذُ بِرَبِّ النَّاسِ', page: 604, juz: 30 },
      { numberInSurah: 2, text: 'مَلِكِ النَّاسِ', page: 604, juz: 30 },
      { numberInSurah: 3, text: 'إِلَٰهِ النَّاسِ', page: 604, juz: 30 },
      { numberInSurah: 4, text: 'مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ', page: 604, juz: 30 },
      { numberInSurah: 5, text: 'الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ', page: 604, juz: 30 },
      { numberInSurah: 6, text: 'مِنَ الْجِنَّةِ وَالنَّاسِ', page: 604, juz: 30 },
    ],
  },
];

const QARIS: QariItem[] = [
  { id: 'alafasy_hafs', name: 'مشاري راشد العفاسي', riwayah: 'حفص عن عاصم', country: 'الكويت', streamBase: 'https://server8.mp3quran.net/afs' },
  { id: 'husary_hafs', name: 'محمود خليل الحصري', riwayah: 'حفص عن عاصم', country: 'مصر', streamBase: 'https://server13.mp3quran.net/husr' },
  { id: 'husary_muallim', name: 'الحصري — المصحف المعلم', riwayah: 'حفص عن عاصم', country: 'مصر', streamBase: 'https://server13.mp3quran.net/husr/Almusshaf-Al-Mojawwad' },
  { id: 'minshawi_hafs', name: 'محمد صديق المنشاوي (مرتل)', riwayah: 'حفص عن عاصم', country: 'مصر', streamBase: 'https://server10.mp3quran.net/minsh' },
  { id: 'minshawi_mojawwad', name: 'محمد صديق المنشاوي (مجود)', riwayah: 'حفص عن عاصم', country: 'مصر', streamBase: 'https://server10.mp3quran.net/minsh/Almusshaf-Al-Mojawwad' },
  { id: 'abdulbasit_murattal', name: 'عبد الباسط عبد الصمد (مرتل)', riwayah: 'حفص عن عاصم', country: 'مصر', streamBase: 'https://server7.mp3quran.net/basit' },
  { id: 'abdulbasit_mojawwad', name: 'عبد الباسط عبد الصمد (مجود)', riwayah: 'حفص عن عاصم', country: 'مصر', streamBase: 'https://server7.mp3quran.net/basit/Almusshaf-Al-Mojawwad' },
  { id: 'sudais_hafs', name: 'عبد الرحمن السديس', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server11.mp3quran.net/sds' },
  { id: 'shuraim_hafs', name: 'سعود الشريم', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server7.mp3quran.net/shur' },
  { id: 'maher_hafs', name: 'ماهر المعيقلي', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server12.mp3quran.net/maher' },
  { id: 'ghamdi_hafs', name: 'سعد الغامدي', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server7.mp3quran.net/s_gmd' },
  { id: 'dosari_hafs', name: 'ياسر الدوسري', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server11.mp3quran.net/yasser' },
  { id: 'qatami_hafs', name: 'ناصر القطامي', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server6.mp3quran.net/qtm' },
  { id: 'ajmi_hafs', name: 'أحمد بن علي العجمي', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server10.mp3quran.net/ajm' },
  { id: 'fares_hafs', name: 'فارس عباد', riwayah: 'حفص عن عاصم', country: 'اليمن', streamBase: 'https://server8.mp3quran.net/frs_a' },
  { id: 'shatri_hafs', name: 'أبو بكر الشاطري', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server11.mp3quran.net/shatri' },
  { id: 'ayyub_hafs', name: 'محمد أيوب', riwayah: 'حفص عن عاصم', country: 'السعودية', streamBase: 'https://server8.mp3quran.net/ayyub' },
  { id: 'banna_hafs', name: 'محمود علي البنا', riwayah: 'حفص عن عاصم', country: 'مصر', streamBase: 'https://server8.mp3quran.net/bna' },
  { id: 'qazabri_warsh', name: 'عمر القزابري (ورش)', riwayah: 'ورش عن نافع', country: 'المغرب', streamBase: 'https://server9.mp3quran.net/qazabri' },
  { id: 'husary_warsh', name: 'محمود خليل الحصري (ورش)', riwayah: 'ورش عن نافع', country: 'مصر', streamBase: 'https://server13.mp3quran.net/husr/Rewayat-Warsh-A-n-Nafi' },
  { id: 'hudhaify_qaloon', name: 'علي الحذيفي (قالون)', riwayah: 'قالون عن نافع', country: 'السعودية', streamBase: 'https://server9.mp3quran.net/hthfi/Rewayat-Qalon-A-n-Nafi' },
  { id: 'sufi_shubah', name: 'عبد الرشيد صوفي (شعبة)', riwayah: 'شعبة عن عاصم', country: 'الصومال', streamBase: 'https://server16.mp3quran.net/soufi/Rewayat-Sho-bah-A-n-Asim' },
  { id: 'sufi_duri', name: 'عبد الرشيد صوفي (الدوري)', riwayah: 'الدوري عن أبي عمرو', country: 'الصومال', streamBase: 'https://server16.mp3quran.net/soufi/Rewayat-Aldori-A-n-Abi-Amr' },
];

const TAFSIR_BOOKS = [
  { id: 'muyassar', title: 'التفسير الميسر' },
  { id: 'jalalayn', title: 'تفسير الجلالين' },
  { id: 'qurtubi', title: 'تفسير القرطبي' },
  { id: 'baghawi', title: 'تفسير البغوي' },
  { id: 'waseet', title: 'التفسير الوسيط' },
  { id: 'miqbas', title: 'تنوير المقباس' },
  { id: 'saadi', title: 'تفسير السعدي' },
  { id: 'ibn_kathir', title: 'تفسير ابن كثير' },
] as const;

export const JALALAH_BASES = new Set([
  'الله',
  'والله',
  'فالله',
  'بالله',
  'تالله',
  'لله',
  'ولله',
  'فلله',
  'اللهم',
  'واللهم',
  'فاللهم',
  'االله',
  'أالله',
  'ءالله',
  'ءاالله',
  'افالله',
  'أفالله',
  'وبالله',
]);

export function renderAyahWithLafzAlJalalah(text: string) {
  if (!text) return null;
  const tokens = text.split(/(\s+)/);
  return tokens.map((token, idx) => {
    if (!token || /^\s+$/.test(token)) return token;
    const base = token
      .replace(/[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06EDـ]/g, '')
      .replace(/[\u0671\u0622\u0623\u0625]/g, 'ا')
      .replace(/[ۖۗۘۙۚۛۜ۞۝.,:;()«»"'!؟،]/g, '')
      .trim();
    if (JALALAH_BASES.has(base)) {
      return (
        <span
          key={idx}
          className="text-rose-600 dark:text-rose-400 font-bold"
          title="لفظ الجلالة"
        >
          {token}
        </span>
      );
    }
    return token;
  });
}

const TAFSIR_TEXTS: Record<string, string> = {
  '1_1_muyassar':
    'أبتدئ قراءة القرآن باسم الله مستعيناً به، الله اسم دال على الألوهية والعبودية، الرحمن ذو الرحمة العامة، الرحيم ذو الرحمة الخاصة بالمؤمنين.',
  '1_1_saadi':
    'أي أبتدئ بكل اسم لله تعالى؛ لأن لفظ (اسم) مفرد مضاف فيعم جميع الأسماء الحسنى، والرحمن الرحيم اسمان دالان على سعة رحمته سبحانه.',
  '1_1_ibn_kathir':
    'افتتح الله كتابه بالبسملة تعليماً لعباده أن يبدؤوا أعمالهم وأقوالهم بذكر الله وتبركاً باسمه العظيم.',
  '1_2_muyassar':
    'الثناء على الله بصفاته التي كلها أوصاف كمال، وبنعمه الظاهرة والباطنة، فهو سبحانه المربي لجميع خلقه بنعمه.',
  '112_1_muyassar':
    'قل أيها الرسول: هو الله المتفرد بالألوهية والربوبية والأسماء والصفات، لا شريك له ولا نظير.',
};

function buildAyahAudioUrl(qariId: string, surahNumber: number, ayahNumber: number): string {
  let folder = 'Alafasy_128kbps';
  if (qariId.includes('husary_muallim')) folder = 'Husary_Muallim_128kbps';
  else if (qariId.includes('husary')) folder = 'Husary_128kbps';
  else if (qariId.includes('minshawi_mojawwad')) folder = 'Minshawy_Mujawwad_192kbps';
  else if (qariId.includes('minshawi')) folder = 'Minshawy_Murattal_128kbps';
  else if (qariId.includes('abdulbasit_mojawwad')) folder = 'Abdul_Basit_Mujawwad_128kbps';
  else if (qariId.includes('abdulbasit')) folder = 'Abdul_Basit_Murattal_192kbps';
  else if (qariId.includes('sudais')) folder = 'Abdurrahmaan_As-Sudais_192kbps';
  else if (qariId.includes('shuraim')) folder = 'Saood_ash-Shuraym_128kbps';
  else if (qariId.includes('maher')) folder = 'MaherAlMuaiqly128kbps';
  else if (qariId.includes('ghamdi')) folder = 'Ghamadi_40kbps';
  else if (qariId.includes('dosari')) folder = 'Yasser_Ad-Dussary_128kbps';
  else if (qariId.includes('qatami')) folder = 'Nasser_Alqatami_128kbps';
  else if (qariId.includes('ajmi')) folder = 'Ahmed_ibn_Ali_al-Ajamy_128kbps';
  else if (qariId.includes('shatri')) folder = 'Abu_Bakr_Ash-Shaatree_128kbps';
  else if (qariId.includes('ayyub')) folder = 'Muhammad_Ayyoub_128kbps';
  else if (qariId.includes('banna')) folder = 'mahmoud_ali_al_banna_32kbps';

  const s = String(surahNumber).padStart(3, '0');
  const a = String(ayahNumber).padStart(3, '0');
  return `https://everyayah.com/data/${folder}/${s}${a}.mp3`;
}

function MushafIslamicOrnament({
  enabled,
  style,
  borderHex,
}: {
  enabled: boolean;
  style: IslamicPatternStyle;
  borderHex: string;
}) {
  if (!enabled || style === 'none') return null;
  const corners = [
    'top-1 right-1',
    'top-1 left-1 -scale-x-100',
    'bottom-1 right-1 -scale-y-100',
    'bottom-1 left-1 -scale-x-100 -scale-y-100',
  ];
  return (
    <div className="pointer-events-none absolute inset-0 overflow-hidden rounded-lg">
      {style === 'andalusian' && (
        <div
          className="absolute inset-1 rounded-md border border-dashed opacity-45"
          style={{ borderColor: borderHex }}
        />
      )}
      {corners.map((pos, idx) => (
        <svg
          key={idx}
          viewBox="0 0 36 36"
          className={`absolute w-6 h-6 opacity-65 ${pos}`}
          fill="none"
        >
          <path
            d="M2 2 H22 M2 2 V22 M6 6 L16 6 L6 16 Z"
            stroke={borderHex}
            strokeWidth="1.4"
          />
          {style === 'geometric' ? (
            <>
              <rect x="8" y="8" width="9" height="9" stroke={borderHex} strokeWidth="1.1" />
              <rect
                x="8"
                y="8"
                width="9"
                height="9"
                stroke={borderHex}
                strokeWidth="1.1"
                transform="rotate(45 12.5 12.5)"
              />
            </>
          ) : (
            <circle cx="11" cy="11" r="4.5" stroke={borderHex} strokeWidth="1.1" />
          )}
        </svg>
      ))}
    </div>
  );
}

interface CachedSurahEntry {
  key: string;
  qariName: string;
  surahName: string;
  surahNumber: number;
  sizeMb: string;
}

interface SavedReadPosition {
  surah: number;
  ayah: number;
  page: number;
}

const STORAGE_KEY = 'rafiq_phase1_sim_state';
const KHATMAH_STORAGE_KEY = 'rafiq_khatmah_plan';

interface KhatmahPlan {
  enabled: boolean;
  targetDate: string; // YYYY-MM-DD
  completedToday: number;
  lastLogDate: string; // YYYY-MM-DD
  reminderEnabled: boolean;
  reminderTime: string; // HH:mm
  reminderMessage: string;
  reminderDays: number[]; // JS Date.getDay(): 0=Sun..6=Sat
}

function todayIsoDate(): string {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

function addDaysIsoDate(baseIso: string, days: number): string {
  const [y, m, d] = baseIso.split('-').map(Number);
  const dt = new Date(y, (m || 1) - 1, d || 1);
  dt.setDate(dt.getDate() + days);
  const ny = dt.getFullYear();
  const nm = String(dt.getMonth() + 1).padStart(2, '0');
  const nd = String(dt.getDate()).padStart(2, '0');
  return `${ny}-${m ? nm : '01'}-${nd}`;
}

function diffDaysIso(fromIso: string, toIso: string): number {
  const [fy, fm, fd] = fromIso.split('-').map(Number);
  const [ty, tm, td] = toIso.split('-').map(Number);
  const fromMs = Date.UTC(fy, (fm || 1) - 1, fd || 1);
  const toMs = Date.UTC(ty, (tm || 1) - 1, td || 1);
  return Math.max(1, Math.round((toMs - fromMs) / 86_400_000) + 1);
}

function formatArabicDate(iso: string): string {
  const [y, m, d] = iso.split('-').map(Number);
  if (!y || !m || !d) return iso;
  try {
    return new Intl.DateTimeFormat('ar-EG', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    }).format(new Date(y, m - 1, d));
  } catch {
    return iso;
  }
}

function formatTime12Ar(hhmm: string): string {
  const [hRaw, mRaw] = hhmm.split(':').map(Number);
  const h = Number.isFinite(hRaw) ? hRaw : 20;
  const m = Number.isFinite(mRaw) ? mRaw : 0;
  const suffix = h >= 12 ? 'م' : 'ص';
  const h12 = h % 12 === 0 ? 12 : h % 12;
  return `${h12}:${String(m).padStart(2, '0')} ${suffix}`;
}

function readKhatmahPlan(): KhatmahPlan {
  const today = todayIsoDate();
  const fallback: KhatmahPlan = {
    enabled: true,
    targetDate: addDaysIsoDate(today, 29),
    completedToday: 0,
    lastLogDate: today,
    reminderEnabled: true,
    reminderTime: '20:00',
    reminderMessage: DEFAULT_WIRD_REMINDER_MESSAGE,
    reminderDays: ALL_WIRD_DAYS,
  };
  const raw = localStorage.getItem(KHATMAH_STORAGE_KEY);
  if (!raw) return fallback;
  try {
    const parsed = JSON.parse(raw) as Partial<KhatmahPlan>;
    const lastLogDate = typeof parsed.lastLogDate === 'string' ? parsed.lastLogDate : today;
    const isSameDay = lastLogDate === today;
    const targetDate =
      typeof parsed.targetDate === 'string' && parsed.targetDate >= today
        ? parsed.targetDate
        : addDaysIsoDate(today, 29);
    const validDays = Array.isArray(parsed.reminderDays)
      ? parsed.reminderDays.filter((d): d is number => typeof d === 'number' && d >= 0 && d <= 6)
      : [];
    return {
      enabled: typeof parsed.enabled === 'boolean' ? parsed.enabled : true,
      targetDate,
      completedToday: isSameDay && typeof parsed.completedToday === 'number' ? Math.max(0, parsed.completedToday) : 0,
      lastLogDate: today,
      reminderEnabled: typeof parsed.reminderEnabled === 'boolean' ? parsed.reminderEnabled : true,
      reminderTime: typeof parsed.reminderTime === 'string' && /^\d{2}:\d{2}$/.test(parsed.reminderTime) ? parsed.reminderTime : '20:00',
      reminderMessage:
        typeof parsed.reminderMessage === 'string' && parsed.reminderMessage.trim().length > 0
          ? parsed.reminderMessage
          : DEFAULT_WIRD_REMINDER_MESSAGE,
      reminderDays: validDays.length > 0 ? validDays : ALL_WIRD_DAYS,
    };
  } catch {
    return fallback;
  }
}

function readSavedPosition(): SavedReadPosition {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (raw) {
    try {
      const parsed = JSON.parse(raw);
      return {
        surah: typeof parsed.surah === 'number' ? parsed.surah : 1,
        ayah: typeof parsed.ayah === 'number' ? parsed.ayah : 1,
        page: typeof parsed.page === 'number' ? Math.min(604, Math.max(1, parsed.page)) : 1,
      };
    } catch {
      return { surah: 1, ayah: 1, page: 1 };
    }
  }
  return { surah: 1, ayah: 1, page: 1 };
}

function getFallbackPage(pageNumber: number): MushafPageItem {
  const ayahsOnPage: MushafPageAyahItem[] = [];
  for (const s of SAMPLE_SURAHS) {
    for (const a of s.ayahs) {
      if (a.page === pageNumber) {
        ayahsOnPage.push({
          surahNumber: s.number,
          surahNameAr: s.name,
          revelationTypeAr: s.type,
          numberInSurah: a.numberInSurah,
          textUthmani: a.text,
          page: a.page,
          juz: a.juz,
        });
      }
    }
  }
  if (ayahsOnPage.length > 0) {
    return {
      pageNumber,
      juz: ayahsOnPage[0].juz,
      hizb: Math.min(60, Math.max(1, Math.ceil(pageNumber / 10))),
      primarySurahNumber: ayahsOnPage[0].surahNumber,
      primarySurahNameAr: ayahsOnPage[0].surahNameAr,
      ayahs: ayahsOnPage,
    };
  }
  const nearest =
    [...FULL_SURAH_DIRECTORY].reverse().find((s) => s.startPage <= pageNumber) ??
    FULL_SURAH_DIRECTORY[0];
  return {
    pageNumber,
    juz: Math.min(30, Math.max(1, Math.ceil(pageNumber / 20))),
    hizb: Math.min(60, Math.max(1, Math.ceil(pageNumber / 10))),
    primarySurahNumber: nearest.number,
    primarySurahNameAr: nearest.nameAr,
    ayahs: [],
  };
}

const CACHED_SURAHS_STORAGE_KEY = 'rafiq_cached_audio_surahs';

const DEFAULT_CACHED_SURAHS: CachedSurahEntry[] = [
  {
    key: 'alafasy_hafs_1',
    qariName: 'مشاري راشد العفاسي',
    surahName: 'الفاتحة',
    surahNumber: 1,
    sizeMb: '0.8',
  },
];

function loadCachedSurahsList(): CachedSurahEntry[] {
  try {
    const raw = localStorage.getItem(CACHED_SURAHS_STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as CachedSurahEntry[];
      if (Array.isArray(parsed)) return parsed;
    }
  } catch {
    // ignore
  }
  return DEFAULT_CACHED_SURAHS;
}

export function Phase1PhoneSimulator({
  onOpenCode,
  onOpenRoadmap,
}: {
  onOpenCode?: () => void;
  onOpenRoadmap?: () => void;
} = {}) {
  const [savedPosition, setSavedPosition] = useState<SavedReadPosition>(() => readSavedPosition());
  const [currentPage, setCurrentPage] = useState<number>(() => readSavedPosition().page);

  const [downloadedMushafPages, setDownloadedMushafPages] = useState<Record<number, MushafPageItem>>({});
  const [mushafDownloading, setMushafDownloading] = useState(false);
  const [mushafDownloadProgress, setMushafDownloadProgress] = useState(0);

  const [phoneTheme, setPhoneTheme] = useState<PhoneTheme>(() => {
    try {
      const saved = localStorage.getItem('rafiq_phone_theme_v1') as PhoneTheme | null;
      return saved && ['light', 'eye-comfort', 'parchment', 'mint', 'dark', 'amoled'].includes(saved)
        ? saved
        : 'eye-comfort';
    } catch {
      return 'eye-comfort';
    }
  });
  const [colorTheme, setColorTheme] = useState<AppColorTheme>(() => {
    try {
      const saved = localStorage.getItem('rafiq_color_theme_v1') as AppColorTheme | null;
      return saved && ['teal', 'gold', 'madinah', 'blue', 'burgundy', 'makkah', 'olive', 'indigo', 'copper', 'purple'].includes(saved)
        ? saved
        : 'teal';
    } catch {
      return 'teal';
    }
  });
  const [fontStyle, setFontStyle] = useState<FontStyle>(() => {
    try {
      const saved = localStorage.getItem('rafiq_font_style_v1') as FontStyle | null;
      return saved && ['uthmani', 'madinah', 'amiri', 'naskh', 'lateef', 'ruqaa', 'elmessiri', 'kufi', 'cairo', 'tajawal', 'almarai', 'sans'].includes(saved)
        ? saved
        : 'uthmani';
    } catch {
      return 'uthmani';
    }
  });
  const [islamicPatternEnabled, setIslamicPatternEnabled] = useState(true);
  const [islamicPatternStyle, setIslamicPatternStyle] = useState<IslamicPatternStyle>('classic');
  const [autoNightMode, setAutoNightMode] = useState(false);
  const [autoNightThreshold, setAutoNightThreshold] = useState(25);
  const [ambientLux, setAmbientLux] = useState(65);
  const [isAutoNightActive, setIsAutoNightActive] = useState(false);
  const [zoomScale, setZoomScale] = useState<number>(() => {
    try {
      const saved = Number(localStorage.getItem('rafiq_zoom_scale_v1'));
      return Number.isFinite(saved) && saved >= 0.85 && saved <= 2.4 ? saved : 1.0;
    } catch {
      return 1.0;
    }
  });
  const [showDeveloperModal, setShowDeveloperModal] = useState(false);
  const [panOffset, setPanOffset] = useState<{ x: number; y: number }>({ x: 0, y: 0 });
  const [swipeDragX, setSwipeDragX] = useState(0);
  const [isSwipingOrPanning, setIsSwipingOrPanning] = useState(false);
  const [foldTurnTarget, setFoldTurnTarget] = useState<{ page: number; dir: 1 | -1 } | null>(null);

  const [isFullScreen, setIsFullScreen] = useState(false);
  const [keepScreenOn, setKeepScreenOn] = useState(true);
  const [hapticTurn, setHapticTurn] = useState(true);
  const [flipToSilence, setFlipToSilence] = useState(true);
  const [flashWithAdhan, setFlashWithAdhan] = useState<boolean>(() => {
    try {
      const raw = localStorage.getItem(ADHAN_STORAGE_KEYS.FLASH_WITH_ADHAN);
      return raw !== null ? raw === 'true' : true;
    } catch {
      return true;
    }
  });
  const [vibrateWithAdhan, setVibrateWithAdhan] = useState<boolean>(() => {
    try {
      const raw = localStorage.getItem(ADHAN_STORAGE_KEYS.VIBRATE_WITH_ADHAN);
      return raw !== null ? raw === 'true' : true;
    } catch {
      return true;
    }
  });
  const [shortAdhan, setShortAdhan] = useState(false);

  const [selectedQariId, setSelectedQariId] = useState(QARIS[0].id);
  const [qariSearch, setQariSearch] = useState('');
  const [riwayahFilter, setRiwayahFilter] = useState<RiwayahId>('all');
  const [isPlaying, setIsPlaying] = useState(false);
  const [autoPlayNext, setAutoPlayNext] = useState(true);
  const [repeatMode, setRepeatMode] = useState<'off' | 'ayah' | 'surah'>('off');
  const [repeatStartAyah, setRepeatStartAyah] = useState(1);
  const [repeatEndAyah, setRepeatEndAyah] = useState(3);
  const [repeatCountTarget, setRepeatCountTarget] = useState(3);
  const [currentRepeatCount, setCurrentRepeatCount] = useState(0);
  const [continueAfterRepeat, setContinueAfterRepeat] = useState(true);
  const [playingSurahNumber, setPlayingSurahNumber] = useState<number | null>(null);
  const [playingAyahNumber, setPlayingAyahNumber] = useState<number | null>(null);
  const [loadedPagesMap, setLoadedPagesMap] = useState<Record<number, MushafPageItem>>({});
  const [downloadedTafsirs, setDownloadedTafsirs] = useState<DownloadedTafsirSummary[]>([]);
  const [tafsirDownloadingId, setTafsirDownloadingId] = useState<string | null>(null);
  const [tafsirDownloadProgress, setTafsirDownloadProgress] = useState<number>(0);
  const [liveTafsirText, setLiveTafsirText] = useState<string | null>(null);
  const [liveTafsirLoading, setLiveTafsirLoading] = useState<boolean>(false);
  const [playbackRate, setPlaybackRate] = useState<number>(1);
  const [sleepRemainingSec, setSleepRemainingSec] = useState<number>(0);
  const [showRepeatModal, setShowRepeatModal] = useState(false);
  const [audioNote, setAudioNote] = useState<string | null>(null);
  const [wifiOnly, setWifiOnly] = useState(true);
  const [autoCache, setAutoCache] = useState(true);
  const [cachedSurahs, setCachedSurahs] = useState<CachedSurahEntry[]>(() => loadCachedSurahsList());

  const [tafsirAyah, setTafsirAyah] = useState<MushafPageAyahItem | null>(null);
  const [tafsirBookId, setTafsirBookId] = useState<(typeof TAFSIR_BOOKS)[number]['id']>('muyassar');
  const [showOfflineDrawer, setShowOfflineDrawer] = useState(false);
  const [showQarisSheet, setShowQarisSheet] = useState(false);
  const [showIndexSheet, setShowIndexSheet] = useState(false);
  const [indexTab, setIndexTab] = useState<'surahs' | 'juz' | 'bookmarks'>('surahs');
  const [indexSearch, setIndexSearch] = useState('');
  const [jumpPageInput, setJumpPageInput] = useState('');
  const [bookmarks, setBookmarks] = useState<
    Array<{ id: string; surah: number; surahName: string; ayah: number; page: number }>
  >(() => {
    try {
      const raw = localStorage.getItem('rafiq_mushaf_bookmarks');
      if (raw) return JSON.parse(raw);
    } catch {
      // ignore
    }
    return [
      { id: 'bm_1_1', surah: 1, surahName: 'الفاتحة', ayah: 1, page: 1 },
      { id: 'bm_18_1', surah: 18, surahName: 'الكهف', ayah: 1, page: 293 },
      { id: 'bm_36_1', surah: 36, surahName: 'يس', ayah: 1, page: 440 },
    ];
  });
  const [showPageAyahsSheet, setShowPageAyahsSheet] = useState(false);
  const [showKhatmahSheet, setShowKhatmahSheet] = useState(false);
  const [khatmahPlan, setKhatmahPlan] = useState<KhatmahPlan>(() => readKhatmahPlan());
  const [headsUpKhatmah, setHeadsUpKhatmah] = useState<{
    title: string;
    body: string;
    timeText: string;
  } | null>(null);
  const [showNextPrayerNotif, setShowNextPrayerNotif] = useState<boolean>(() => {
    try {
      const raw = localStorage.getItem('rafiq_show_next_prayer_notif');
      return raw !== null ? raw === 'true' : true;
    } catch {
      return true;
    }
  });
  const [showNotifShade, setShowNotifShade] = useState(false);
  const [headsUpAdhan, setHeadsUpAdhan] = useState<{
    prayerName: string;
    timeText: string;
    muezzinName: string;
    audioUrl: string;
    mode: 'in-app' | 'lockscreen';
    isAudioPlaying: boolean;
    isSilenced: boolean;
  } | null>(null);
  const [prayerStatus, setPrayerStatus] = useState<NextPrayerStatus>(() => {
    const prefs = loadSavedPrayerPrefs();
    return calculatePrayerStatus(prefs, prefs.dhuhrOffset, new Date());
  });
  const [webNotifPerm, setWebNotifPerm] = useState(() => getWebNotificationPermission());
  const [activePhoneTab, setActivePhoneTab] = useState<
    'home' | 'mushaf' | 'library' | 'more'
  >('home');
  const [librarySubTab, setLibrarySubTab] = useState<'radio' | 'recitation' | 'adhkar' | 'favorites'>('radio');
  const [favoriteAyahs, setFavoriteAyahs] = useState<FavoriteAyahItem[]>(() => loadFavoriteAyahs());
  const [moreSubTab, setMoreSubTab] = useState<MoreSectionId>('menu');
  const [selectedRadioStationId, setSelectedRadioStationId] = useState<string>(() => {
    const saved = localStorage.getItem('rafiq_selected_radio_id');
    return LIVE_RADIO_STATIONS.some((s) => s.id === saved) ? (saved as string) : 'cairo';
  });
  const [radioIsPlaying, setRadioIsPlaying] = useState(false);
  const [radioConnState, setRadioConnState] = useState<RadioConnectionState>(() =>
    typeof navigator !== 'undefined' && !navigator.onLine ? 'لا يوجد إنترنت' : 'جاهز للتشغيل'
  );
  const [radioLinkAttempt, setRadioLinkAttempt] = useState(1);
  const [radioErrorNote, setRadioErrorNote] = useState<string | null>(null);
  const [todayAdhkarCount, setTodayAdhkarCount] = useState<number>(() => {
    const raw = localStorage.getItem('rafiq_adhkar_today_count');
    if (raw) {
      try {
        const parsed = JSON.parse(raw) as { date?: string; count?: number };
        if (parsed.date === new Date().toISOString().slice(0, 10)) {
          return parsed.count ?? 0;
        }
      } catch {
        return 0;
      }
    }
    return 0;
  });
  const [tasbihTotalCount] = useState<number>(() => {
    const raw = localStorage.getItem('rafiq_tasbih_sim');
    if (raw) {
      try {
        return JSON.parse(raw).total ?? 0;
      } catch {
        return 0;
      }
    }
    return 0;
  });

  const audioRef = useRef<HTMLAudioElement | null>(null);
  const radioAudioRef = useRef<HTMLAudioElement | null>(null);
  const adhanAudioRef = useRef<HTMLAudioElement | null>(null);
  const shortAdhanTimerRef = useRef<number | null>(null);
  const activeAdhanRef = useRef(headsUpAdhan);
  const lastFiredAdhanEpochRef = useRef<number>((() => {
    try {
      const raw = Number(localStorage.getItem(ADHAN_STORAGE_KEYS.LAST_FIRED_EPOCH) || '0');
      return Number.isFinite(raw) ? raw : 0;
    } catch {
      return 0;
    }
  })());
  const wasHiddenWhenPrayerPassedRef = useRef(false);
  const radioPlaySessionRef = useRef(0);
  const mushafViewportRef = useRef<HTMLDivElement | null>(null);
  const swipeStartRef = useRef<{ x: number; y: number; time: number } | null>(null);
  const swipeAxisRef = useRef<'x' | 'y' | null>(null);
  const swipeDragXRef = useRef(0);
  const pinchStartRef = useRef<{ dist: number; scale: number; midX: number; midY: number; origPanX: number; origPanY: number } | null>(null);
  const panStartRef = useRef<{ x: number; y: number; origX: number; origY: number } | null>(null);
  const zoomScaleRef = useRef(zoomScale);
  const panOffsetRef = useRef(panOffset);
  const currentPageRef = useRef(currentPage);
  const lastTriggeredKhatmahMinRef = useRef<string | null>(null);
  const isContinuingAfterRepeatRef = useRef(false);
  const playbackStateRef = useRef({
    repeatMode,
    repeatStartAyah,
    repeatEndAyah,
    repeatCountTarget,
    currentRepeatCount,
    continueAfterRepeat,
    autoPlayNext,
    playingAyahNumber,
    primarySurahNumber: 1,
    primarySurahNameAr: 'الفاتحة',
  });

  zoomScaleRef.current = zoomScale;
  panOffsetRef.current = panOffset;
  currentPageRef.current = currentPage;
  activeAdhanRef.current = headsUpAdhan;

  const stopAdhanAudioOnly = (markSilenced = false) => {
    if (shortAdhanTimerRef.current !== null) {
      window.clearTimeout(shortAdhanTimerRef.current);
      shortAdhanTimerRef.current = null;
    }
    if (typeof navigator !== 'undefined' && 'vibrate' in navigator) {
      navigator.vibrate(0);
    }
    if (adhanAudioRef.current) {
      adhanAudioRef.current.pause();
      adhanAudioRef.current.currentTime = 0;
    }
    setHeadsUpAdhan((prev) =>
      prev
        ? {
            ...prev,
            isAudioPlaying: false,
            isSilenced: markSilenced ? true : prev.isSilenced,
          }
        : null
    );
  };

  const playAdhanAudioUrl = (audioUrl: string, useShortTakbirs: boolean) => {
    if (shortAdhanTimerRef.current !== null) {
      window.clearTimeout(shortAdhanTimerRef.current);
      shortAdhanTimerRef.current = null;
    }
    if (audioRef.current && !audioRef.current.paused) {
      audioRef.current.pause();
      setIsPlaying(false);
      setPlayingAyahNumber(null);
    }
    if (radioAudioRef.current && !radioAudioRef.current.paused) {
      radioPlaySessionRef.current += 1;
      radioAudioRef.current.pause();
      setRadioIsPlaying(false);
      setRadioConnState('جاهز للتشغيل');
    }

    const audio = adhanAudioRef.current ?? new Audio();
    adhanAudioRef.current = audio;
    audio.pause();
    audio.volume = 1.0;
    audio.src = useShortTakbirs ? MUEZZINS[MUEZZINS.length - 1].audioUrl : audioUrl;
    audio.currentTime = 0;
    audio.onended = () => {
      if (typeof navigator !== 'undefined' && 'vibrate' in navigator) {
        navigator.vibrate(0);
      }
      // لا تغلق شاشة الأذان بعد انتهاء الصوت؛ تبقى مفتوحة حتى يضغط المستخدم «إغلاق الأذان»
      setHeadsUpAdhan((prev) => (prev ? { ...prev, isAudioPlaying: false } : null));
    };
    audio.onerror = () => {
      if (typeof navigator !== 'undefined' && 'vibrate' in navigator) {
        navigator.vibrate(0);
      }
      setHeadsUpAdhan((prev) => (prev ? { ...prev, isAudioPlaying: false } : null));
    };
    setHeadsUpAdhan((prev) =>
      prev ? { ...prev, isAudioPlaying: true, isSilenced: false } : null
    );
    const shouldVibrate = (() => {
      try {
        const raw = localStorage.getItem(ADHAN_STORAGE_KEYS.VIBRATE_WITH_ADHAN);
        return raw !== null ? raw === 'true' : vibrateWithAdhan;
      } catch {
        return vibrateWithAdhan;
      }
    })();
    if (shouldVibrate && typeof navigator !== 'undefined' && 'vibrate' in navigator) {
      navigator.vibrate([500, 300, 500, 300, 500, 300, 500]);
    }
    audio.play().catch(() => {
      // إذا حُظر التشغيل التلقائي أثناء قفل المتصفح، سيُعاد التشغيل فوراً عند فتح/تفاعل المستخدم
      setHeadsUpAdhan((prev) => (prev ? { ...prev, isAudioPlaying: false } : null));
    });

    if (useShortTakbirs) {
      shortAdhanTimerRef.current = window.setTimeout(() => {
        stopAdhanAudioOnly(false);
      }, 7500);
    }
  };

  const triggerAdhanNow = (
    prayerName: string,
    timeText: string,
    muezzinName: string,
    audioUrl?: string,
    mode: 'in-app' | 'lockscreen' = 'in-app'
  ) => {
    const prefs = loadSavedPrayerPrefs();
    const savedShort = (() => {
      try {
        return localStorage.getItem(ADHAN_STORAGE_KEYS.SHORT_TAKBIRS) === 'true';
      } catch {
        return false;
      }
    })();
    const useShort = shortAdhan || savedShort;
    const chosenMuezzin = resolveMuezzinForPrayer(prayerStatus.nextPrayer.id, prefs, useShort);
    const resolvedUrl = audioUrl || chosenMuezzin.audioUrl;
    const resolvedName = muezzinName || chosenMuezzin.name;

    setHeadsUpAdhan({
      prayerName,
      timeText,
      muezzinName: resolvedName,
      audioUrl: resolvedUrl,
      mode,
      isAudioPlaying: true,
      isSilenced: false,
    });
    playAdhanAudioUrl(resolvedUrl, useShort);
    triggerAdhanWebNotification(prayerName, timeText, resolvedName);
  };

  const dismissAdhanOnly = () => {
    if (shortAdhanTimerRef.current !== null) {
      window.clearTimeout(shortAdhanTimerRef.current);
      shortAdhanTimerRef.current = null;
    }
    if (typeof navigator !== 'undefined' && 'vibrate' in navigator) {
      navigator.vibrate(0);
    }
    if (adhanAudioRef.current) {
      adhanAudioRef.current.pause();
      adhanAudioRef.current.currentTime = 0;
    }
    closeAdhanWebNotification();
    setHeadsUpAdhan(null);
  };

  const checkAndSyncPrayerSchedule = (fromUnlockOrFocus = false) => {
    const now = new Date();
    const prefs = loadSavedPrayerPrefs();
    const status = calculatePrayerStatus(prefs, prefs.dhuhrOffset, now);
    setPrayerStatus(status);

    if (showNextPrayerNotif && status.secondsLeft % 60 === 0) {
      syncOngoingWebNotification(
        status.nextPrayer.nameAr,
        status.nextPrayerTimeText,
        status.formattedCountdown,
        status.cityNameAr
      );
    }

    // التحقق من دخول وقت الصلاة أو فواتها أثناء إغلاق/قفل الهاتف وتشغيل أذان تلك الصلاة بالتحديد
    const duePrayer = findDueAdhanPrayer(
      prefs,
      prefs.dhuhrOffset,
      lastFiredAdhanEpochRef.current,
      now,
      7200
    );

    if (duePrayer) {
      lastFiredAdhanEpochRef.current = duePrayer.timeEpochMs;
      try {
        localStorage.setItem(ADHAN_STORAGE_KEYS.LAST_FIRED_EPOCH, String(duePrayer.timeEpochMs));
      } catch {
        // ignore
      }
      const savedShort = (() => {
        try {
          return localStorage.getItem(ADHAN_STORAGE_KEYS.SHORT_TAKBIRS) === 'true';
        } catch {
          return false;
        }
      })();
      const useShort = shortAdhan || savedShort;
      const muezzin = resolveMuezzinForPrayer(duePrayer.id, prefs, useShort);

      const elapsedSec = Math.floor((now.getTime() - duePrayer.timeEpochMs) / 1000);
      const isHiddenNow = typeof document !== 'undefined' && document.visibilityState !== 'visible';
      const adhanMode: 'in-app' | 'lockscreen' =
        isHiddenNow || fromUnlockOrFocus || wasHiddenWhenPrayerPassedRef.current || elapsedSec > 20
          ? 'lockscreen'
          : 'in-app';

      triggerAdhanNow(
        duePrayer.nameAr,
        formatTime12h(duePrayer.timeHm),
        muezzin.name,
        muezzin.audioUrl,
        adhanMode
      );
      wasHiddenWhenPrayerPassedRef.current = false;
      return;
    }

    // عند فتح الهاتف/التطبيق بعد أن كان مغلقاً وأذان لا يزال مفتوحاً ولم يُضغط إغلاق بعد: أعد تنبيه الأذان فوراً
    if (fromUnlockOrFocus && activeAdhanRef.current && !activeAdhanRef.current.isAudioPlaying && !activeAdhanRef.current.isSilenced) {
      const savedShort = (() => {
        try {
          return localStorage.getItem(ADHAN_STORAGE_KEYS.SHORT_TAKBIRS) === 'true';
        } catch {
          return false;
        }
      })();
      playAdhanAudioUrl(activeAdhanRef.current.audioUrl, shortAdhan || savedShort);
    }
  };

  useEffect(() => {
    checkAndSyncPrayerSchedule(false);
    const id = window.setInterval(() => {
      if (typeof document !== 'undefined' && document.visibilityState !== 'visible') {
        wasHiddenWhenPrayerPassedRef.current = true;
      }
      checkAndSyncPrayerSchedule(false);
    }, 1000);

    const handleVisibilityOrFocus = () => {
      if (document.visibilityState === 'visible') {
        checkAndSyncPrayerSchedule(true);
      } else {
        wasHiddenWhenPrayerPassedRef.current = true;
      }
    };

    document.addEventListener('visibilitychange', handleVisibilityOrFocus);
    window.addEventListener('focus', handleVisibilityOrFocus);
    window.addEventListener('pageshow', handleVisibilityOrFocus);

    return () => {
      window.clearInterval(id);
      document.removeEventListener('visibilitychange', handleVisibilityOrFocus);
      window.removeEventListener('focus', handleVisibilityOrFocus);
      window.removeEventListener('pageshow', handleVisibilityOrFocus);
    };
  }, [showNextPrayerNotif, shortAdhan]);

  const handleToggleNextPrayerNotif = (enabled: boolean) => {
    setShowNextPrayerNotif(enabled);
    try {
      localStorage.setItem('rafiq_show_next_prayer_notif', String(enabled));
    } catch {
      // ignore
    }
    if (!enabled) {
      closeOngoingWebNotification();
    } else {
      syncOngoingWebNotification(
        prayerStatus.nextPrayer.nameAr,
        prayerStatus.nextPrayerTimeText,
        prayerStatus.formattedCountdown,
        prayerStatus.cityNameAr
      );
    }
  };

  useEffect(() => {
    if (audioRef.current) {
      audioRef.current.playbackRate = playbackRate;
    }
  }, [playbackRate]);

  useEffect(() => {
    if (sleepRemainingSec <= 0) return;
    const id = window.setInterval(() => {
      setSleepRemainingSec((prev) => {
        if (prev <= 1) {
          audioRef.current?.pause();
          radioAudioRef.current?.pause();
          setIsPlaying(false);
          setRadioIsPlaying(false);
          setPlayingAyahNumber(null);
          setAudioNote('انتهى مؤقت النوم الصوتي وتم إيقاف التلاوة');
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [sleepRemainingSec]);

  useEffect(() => {
    localStorage.setItem('rafiq_mushaf_bookmarks', JSON.stringify(bookmarks));
  }, [bookmarks]);

  useEffect(() => {
    localStorage.setItem(FAVORITE_AYAHS_STORAGE_KEY, JSON.stringify(favoriteAyahs));
  }, [favoriteAyahs]);

  useEffect(() => {
    localStorage.setItem('rafiq_selected_radio_id', selectedRadioStationId);
  }, [selectedRadioStationId]);

  useEffect(() => {
    try {
      localStorage.setItem(CACHED_SURAHS_STORAGE_KEY, JSON.stringify(cachedSurahs));
    } catch {
      // ignore
    }
  }, [cachedSurahs]);

  useEffect(() => {
    const onOnline = () => {
      setRadioConnState((prev) => (prev === 'لا يوجد إنترنت' ? 'جاهز للتشغيل' : prev));
    };
    const onOffline = () => {
      setRadioConnState('لا يوجد إنترنت');
      setRadioIsPlaying(false);
      radioAudioRef.current?.pause();
    };
    window.addEventListener('online', onOnline);
    window.addEventListener('offline', onOffline);
    return () => {
      window.removeEventListener('online', onOnline);
      window.removeEventListener('offline', onOffline);
    };
  }, []);

  const pauseCompetingAudio = () => {
    if (audioRef.current && !audioRef.current.paused) {
      audioRef.current.pause();
      setIsPlaying(false);
      setPlayingAyahNumber(null);
    }
    if (radioAudioRef.current && !radioAudioRef.current.paused) {
      radioPlaySessionRef.current += 1;
      radioAudioRef.current.pause();
      setRadioIsPlaying(false);
      setRadioConnState('جاهز للتشغيل');
    }
  };

  const tafsirSpeech = useArabicTafsirSpeech(pauseCompetingAudio);

  const isAyahFavorited = (surahNumber: number, ayahNumber: number) =>
    favoriteAyahs.some(
      (item) => item.surahNumber === surahNumber && item.ayahNumber === ayahNumber
    );

  const toggleFavoriteAyah = (ayah: MushafPageAyahItem) => {
    const id = `fav_${ayah.surahNumber}_${ayah.numberInSurah}`;
    setFavoriteAyahs((prev) => {
      const exists = prev.some(
        (item) => item.surahNumber === ayah.surahNumber && item.ayahNumber === ayah.numberInSurah
      );
      if (exists) {
        return prev.filter(
          (item) => !(item.surahNumber === ayah.surahNumber && item.ayahNumber === ayah.numberInSurah)
        );
      }
      return [
        {
          id,
          surahNumber: ayah.surahNumber,
          surahNameAr: ayah.surahNameAr,
          ayahNumber: ayah.numberInSurah,
          page: ayah.page,
          textUthmani: ayah.textUthmani,
          savedAt: new Date().toISOString(),
        },
        ...prev,
      ];
    });
  };

  const removeFavoriteAyah = (surahNumber: number, ayahNumber: number) => {
    setFavoriteAyahs((prev) =>
      prev.filter(
        (item) => !(item.surahNumber === surahNumber && item.ayahNumber === ayahNumber)
      )
    );
  };

  // مراقبة مستشعر الإضاءة المحيطة في المتصفحات المدعومة + تطبيق التبديل الليلي التلقائي مع الهستريزس
  useEffect(() => {
    if (!autoNightMode) {
      setIsAutoNightActive(false);
      return;
    }
    setIsAutoNightActive((prev) => {
      if (ambientLux <= autoNightThreshold) return true;
      if (ambientLux >= autoNightThreshold + 15) return false;
      return prev;
    });
  }, [autoNightMode, ambientLux, autoNightThreshold]);

  useEffect(() => {
    if (!autoNightMode) return;
    const SensorCtor = (
      window as unknown as { AmbientLightSensor?: new () => { illuminance: number; start: () => void; stop: () => void; addEventListener: (ev: string, cb: () => void) => void } }
    ).AmbientLightSensor;
    if (!SensorCtor) return;
    try {
      const sensor = new SensorCtor();
      sensor.addEventListener('reading', () => {
        if (typeof sensor.illuminance === 'number') {
          setAmbientLux(Math.round(sensor.illuminance));
        }
      });
      sensor.start();
      return () => {
        try {
          sensor.stop();
        } catch {
          // ignore
        }
      };
    } catch {
      return undefined;
    }
  }, [autoNightMode]);

  useEffect(() => {
    void loadCachedMushafPages().then((pages) => {
      if (Object.keys(pages).length > 0) {
        setDownloadedMushafPages(pages);
      }
    });
  }, []);

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(savedPosition));
  }, [savedPosition]);

  useEffect(() => {
    localStorage.setItem(KHATMAH_STORAGE_KEY, JSON.stringify(khatmahPlan));
  }, [khatmahPlan]);

  useEffect(() => {
    return () => {
      if (shortAdhanTimerRef.current !== null) {
        window.clearTimeout(shortAdhanTimerRef.current);
      }
      audioRef.current?.pause();
      radioAudioRef.current?.pause();
      adhanAudioRef.current?.pause();
    };
  }, []);

  const activeRadioStation =
    LIVE_RADIO_STATIONS.find((s) => s.id === selectedRadioStationId) ?? LIVE_RADIO_STATIONS[0];

  const stopRadioPlayback = () => {
    radioPlaySessionRef.current += 1;
    radioAudioRef.current?.pause();
    setRadioIsPlaying(false);
    setRadioConnState(navigator.onLine ? 'جاهز للتشغيل' : 'لا يوجد إنترنت');
    setRadioErrorNote(null);
  };

  const playRadioStation = async (station: LiveStationItem, startAttempt = 0) => {
    const sessionId = ++radioPlaySessionRef.current;
    setSelectedRadioStationId(station.id);
    setRadioErrorNote(null);

    if (typeof navigator !== 'undefined' && !navigator.onLine) {
      setRadioConnState('لا يوجد إنترنت');
      setRadioIsPlaying(false);
      setRadioErrorNote('لا يوجد اتصال بالإنترنت لتشغيل البث المباشر');
      return;
    }

    // إيقاف تلاوة المصحف أو التفسير المسموع لضمان عدم تداخل الأصوات
    if (audioRef.current && !audioRef.current.paused) {
      audioRef.current.pause();
      setIsPlaying(false);
      setPlayingAyahNumber(null);
    }
    tafsirSpeech.stop();

    const audio = radioAudioRef.current ?? new Audio();
    radioAudioRef.current = audio;

    const totalUrls = station.streamUrls.length;
    for (let offset = 0; offset < totalUrls; offset += 1) {
      if (radioPlaySessionRef.current !== sessionId) return;
      const idx = (startAttempt + offset) % totalUrls;
      const url = station.streamUrls[idx];
      setRadioLinkAttempt(idx + 1);
      setRadioConnState('جاري إعادة الاتصال');

      const started = await new Promise<boolean>((resolve) => {
        let settled = false;
        const finish = (ok: boolean) => {
          if (settled) return;
          settled = true;
          audio.removeEventListener('playing', onPlaying);
          audio.removeEventListener('error', onError);
          window.clearTimeout(timeoutId);
          resolve(ok);
        };
        const onPlaying = () => finish(true);
        const onError = () => finish(false);
        const timeoutId = window.setTimeout(() => finish(false), 7500);

        audio.addEventListener('playing', onPlaying, { once: true });
        audio.addEventListener('error', onError, { once: true });
        audio.src = url;
        audio.load();
        void audio.play().catch(() => finish(false));
      });

      if (radioPlaySessionRef.current !== sessionId) return;
      if (started) {
        setRadioConnState('متصل');
        setRadioIsPlaying(true);
        setRadioErrorNote(null);
        return;
      }
    }

    if (radioPlaySessionRef.current !== sessionId) return;
    setRadioIsPlaying(false);
    setRadioConnState(navigator.onLine ? 'تعذر الاتصال' : 'لا يوجد إنترنت');
    setRadioErrorNote('تعذر الاتصال بالبث حالياً — اضغط تحديث لتجربة رابط آخر');
  };

  const toggleQuickRadio = async () => {
    if (radioIsPlaying || radioConnState === 'جاري إعادة الاتصال') {
      stopRadioPlayback();
      return;
    }
    await playRadioStation(activeRadioStation, 0);
  };

  const playOfflineCachedEntry = (entry: CachedSurahEntry) => {
    stopRadioPlayback();
    tafsirSpeech.stop();
    const qari = QARIS.find((q) => q.name === entry.qariName) ?? currentQari;
    void playSurahAudio(
      entry.surahNumber,
      qari,
      0,
      `محطة محفوظة: سورة ${entry.surahName} — ${entry.qariName}`
    );
  };

  const khatmahSummary = useMemo(() => {
    const today = todayIsoDate();
    const remainingPages = Math.max(0, 604 - currentPage + 1);
    const daysRemaining = diffDaysIso(today, khatmahPlan.targetDate);
    const suggestedDailyPages = remainingPages === 0 ? 0 : Math.ceil(remainingPages / daysRemaining);
    const completedToday = khatmahPlan.lastLogDate === today ? khatmahPlan.completedToday : 0;
    const todayRemaining = Math.max(0, suggestedDailyPages - completedToday);
    const todayTargetEndPage = Math.min(604, currentPage + Math.max(0, todayRemaining - 1));
    const pagesPerPrayer = suggestedDailyPages > 0 ? Math.max(1, Math.ceil(suggestedDailyPages / 5)) : 0;
    const progressPercent = Math.min(100, Math.round((currentPage / 604) * 100));
    return {
      remainingPages,
      daysRemaining,
      suggestedDailyPages,
      completedToday,
      todayRemaining,
      todayTargetEndPage,
      pagesPerPrayer,
      progressPercent,
    };
  }, [currentPage, khatmahPlan]);

  const triggerKhatmahReminder = (manual = false) => {
    const customMsg = khatmahPlan.reminderMessage.trim() || DEFAULT_WIRD_REMINDER_MESSAGE;
    const title =
      khatmahSummary.todayRemaining === 0
        ? 'أتممت ورد الختمة اليومية'
        : `تذكير الورد اليومي · ${khatmahSummary.todayRemaining} صفحة متبقية`;
    const progressLine =
      khatmahSummary.todayRemaining === 0
        ? `أنجزت وردك اليومي (${khatmahSummary.completedToday} ص) وتواصل التقدم نحو ختمة ${formatArabicDate(khatmahPlan.targetDate)}.`
        : `وردك المقترح اليوم ${khatmahSummary.suggestedDailyPages} صفحات (حتى صفحة ${khatmahSummary.todayTargetEndPage}).`;
    const body = `${customMsg} — ${progressLine}`;
    const timeText = formatTime12Ar(khatmahPlan.reminderTime);
    setHeadsUpKhatmah({ title, body, timeText });

    if (manual && typeof window !== 'undefined' && 'Notification' in window) {
      if (Notification.permission === 'granted') {
        try {
          new Notification(title, { body });
        } catch {
          // ignore browser notification restriction
        }
      } else if (Notification.permission === 'default') {
        void Notification.requestPermission().then((perm) => {
          if (perm === 'granted') {
            try {
              new Notification(title, { body });
            } catch {
              // ignore
            }
          }
        });
      }
    }
  };

  useEffect(() => {
    if (!khatmahPlan.enabled || !khatmahPlan.reminderEnabled) return;
    const checkReminder = () => {
      const now = new Date();
      if (!khatmahPlan.reminderDays.includes(now.getDay())) return;
      const hhmm = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
      const minKey = `${todayIsoDate()}_${hhmm}`;
      if (hhmm === khatmahPlan.reminderTime && lastTriggeredKhatmahMinRef.current !== minKey) {
        lastTriggeredKhatmahMinRef.current = minKey;
        triggerKhatmahReminder(false);
      }
    };
    const id = window.setInterval(checkReminder, 15000);
    return () => window.clearInterval(id);
  });

  const downloadedPagesCount = Object.keys(downloadedMushafPages).length;

  // Auto-fetch pages on demand so all 604 pages work seamlessly without requiring full download first
  useEffect(() => {
    if (downloadedMushafPages[currentPage] || loadedPagesMap[currentPage]) return;
    let cancelled = false;
    void fetchPageAyahs(currentPage, downloadedMushafPages)
      .then((ayahs) => {
        if (cancelled || !ayahs.length) return;
        const first = ayahs[0];
        const pageItem: MushafPageItem = {
          pageNumber: currentPage,
          juz: first.juz,
          hizb: Math.min(60, Math.max(1, Math.ceil(currentPage / 10))),
          primarySurahNumber: first.surahNumber,
          primarySurahNameAr: first.surahNameAr,
          ayahs: ayahs.map((a) => ({
            ...a,
            textUthmani: stripLeadingBismillah(a.surahNumber, a.numberInSurah, a.textUthmani),
          })),
        };
        setLoadedPagesMap((prev) => ({ ...prev, [currentPage]: pageItem }));
      })
      .catch(() => undefined);
    return () => {
      cancelled = true;
    };
  }, [currentPage, downloadedMushafPages, loadedPagesMap]);

  // Load downloaded Tafsir book catalog summaries from IndexedDB
  useEffect(() => {
    void loadDownloadedTafsirSummaries().then((list) => {
      if (list && list.length > 0) setDownloadedTafsirs(list);
    });
  }, []);

  // Fetch real Tafsir text when user opens Tafsir sheet
  useEffect(() => {
    if (!tafsirAyah) {
      setLiveTafsirText(null);
      setLiveTafsirLoading(false);
      return;
    }
    const cached = getCachedOfflineTafsir(
      tafsirAyah.surahNumber,
      tafsirAyah.numberInSurah,
      tafsirBookId as StoreTafsirId
    );
    if (cached) {
      setLiveTafsirText(cached);
      setLiveTafsirLoading(false);
      return;
    }
    let cancelled = false;
    setLiveTafsirLoading(true);
    fetchSingleAyahTafsir(
      tafsirAyah.surahNumber,
      tafsirAyah.numberInSurah,
      tafsirBookId as StoreTafsirId
    )
      .then((txt) => {
        if (cancelled) return;
        setLiveTafsirText(txt);
      })
      .finally(() => {
        if (!cancelled) setLiveTafsirLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [tafsirAyah, tafsirBookId]);

  // Smoothly scroll the recited ayah into view during synchronized audio playback
  useEffect(() => {
    if (!playingSurahNumber || !playingAyahNumber) return;
    const rafId = window.requestAnimationFrame(() => {
      const el = document.getElementById(`ayah_${playingSurahNumber}_${playingAyahNumber}`);
      if (el) {
        el.scrollIntoView({ behavior: 'smooth', block: 'center' });
      }
    });
    return () => window.cancelAnimationFrame(rafId);
  }, [playingSurahNumber, playingAyahNumber, currentPage, loadedPagesMap, downloadedMushafPages]);

  const pageData = useMemo(() => {
    const raw = downloadedMushafPages[currentPage] ?? loadedPagesMap[currentPage] ?? getFallbackPage(currentPage);
    return {
      ...raw,
      ayahs: raw.ayahs.map((a) => ({
        ...a,
        textUthmani: stripLeadingBismillah(a.surahNumber, a.numberInSurah, a.textUthmani),
      })),
    };
  }, [downloadedMushafPages, loadedPagesMap, currentPage]);

  const currentSurahDirectory =
    FULL_SURAH_DIRECTORY.find((s) => s.number === pageData.primarySurahNumber) ??
    FULL_SURAH_DIRECTORY[0];
  const savedSurahEntry =
    FULL_SURAH_DIRECTORY.find((s) => s.number === savedPosition.surah) ?? FULL_SURAH_DIRECTORY[0];
  const currentQari = QARIS.find((q) => q.id === selectedQariId) ?? QARIS[0];
  const currentCacheKey = `${currentQari.id}_${pageData.primarySurahNumber}`;
  const isCurrentCached = cachedSurahs.some((c) => c.key === currentCacheKey);

  playbackStateRef.current = {
    repeatMode,
    repeatStartAyah,
    repeatEndAyah,
    repeatCountTarget,
    currentRepeatCount,
    continueAfterRepeat,
    autoPlayNext,
    playingAyahNumber,
    primarySurahNumber: pageData.primarySurahNumber,
    primarySurahNameAr: pageData.primarySurahNameAr,
  };

  const filteredQaris = useMemo(
    () =>
      QARIS.filter((q) => {
        const matchR = riwayahFilter === 'all' || q.riwayah === riwayahFilter;
        const matchQ = !qariSearch.trim() || q.name.includes(qariSearch.trim());
        return matchR && matchQ;
      }),
    [riwayahFilter, qariSearch]
  );

  const goToPage = (targetPage: number, savePosition = true) => {
    const safePage = Math.min(604, Math.max(1, targetPage));
    const prevPage = currentPageRef.current;
    setCurrentPage(safePage);
    setPanOffset({ x: 0, y: 0 });
    if (savePosition) {
      const targetData = downloadedMushafPages[safePage] ?? getFallbackPage(safePage);
      const firstAyah = targetData.ayahs[0];
      setSavedPosition({
        surah: firstAyah?.surahNumber ?? targetData.primarySurahNumber,
        ayah: firstAyah?.numberInSurah ?? 1,
        page: safePage,
      });
      const delta = safePage - prevPage;
      if (delta >= 1 && delta <= 4) {
        const today = todayIsoDate();
        setKhatmahPlan((prev) => {
          const prevDone = prev.lastLogDate === today ? prev.completedToday : 0;
          return {
            ...prev,
            completedToday: prevDone + delta,
            lastLogDate: today,
          };
        });
      }
    }
  };

  // طي الورقة كأنه مصحف ورقي حقيقي ثم تثبيت الصفحة الجديدة
  const foldFlipToPage = (targetPage: number) => {
    const safeTarget = Math.min(604, Math.max(1, targetPage));
    if (safeTarget === currentPageRef.current || foldTurnTarget) return;
    const dir: 1 | -1 = safeTarget > currentPageRef.current ? 1 : -1;
    setIsSwipingOrPanning(false);
    setFoldTurnTarget({ page: safeTarget, dir });
    setSwipeDragX(dir > 0 ? 270 : -270);
    window.setTimeout(() => {
      goToPageRef.current(safeTarget);
      setSwipeDragX(0);
      setFoldTurnTarget(null);
    }, 240);
  };

  const handleDownloadFullMushaf = async () => {
    if (mushafDownloading) return;
    setMushafDownloading(true);
    setMushafDownloadProgress(5);
    try {
      const map = await fetchAndStoreFullMushaf((pct) => setMushafDownloadProgress(pct));
      setDownloadedMushafPages(map);
    } catch {
      setAudioNote('تعذر تنزيل المصحف حالياً، تأكد من الاتصال بالإنترنت.');
    } finally {
      setMushafDownloading(false);
    }
  };

  const handleDeleteFullMushaf = async () => {
    await clearCachedMushafPages();
    setDownloadedMushafPages({});
    setMushafDownloadProgress(0);
  };

  const handleClearAllCache = async () => {
    setCachedSurahs([]);
    try {
      localStorage.removeItem(CACHED_SURAHS_STORAGE_KEY);
      localStorage.removeItem('rafiq_reading_sessions_v1');
      localStorage.removeItem('rafiq_adhkar_today_count');
    } catch {
      // ignore
    }
    await handleDeleteFullMushaf();
    if (typeof window !== 'undefined' && 'caches' in window) {
      try {
        const keys = await window.caches.keys();
        await Promise.all(keys.map((k) => window.caches.delete(k)));
      } catch {
        // ignore
      }
    }
  };

  const cacheSurahForQari = (qari: QariItem, surahNumber: number, surahName: string) => {
    const key = `${qari.id}_${surahNumber}`;
    setCachedSurahs((prev) => {
      if (prev.some((c) => c.key === key)) return prev;
      return [
        ...prev,
        {
          key,
          qariName: qari.name,
          surahName,
          surahNumber,
          sizeMb: (0.9 + (surahNumber % 7) * 0.4).toFixed(1),
        },
      ];
    });
  };

  const batchDownloadQariSurahs = (qari: QariItem) => {
    const sampleBatch = [1, 18, 36, 55, 67, 78, 103, 108, 112, 113, 114];
    sampleBatch.forEach((num) => {
      const entry = FULL_SURAH_DIRECTORY.find((s) => s.number === num);
      if (entry) {
        cacheSurahForQari(qari, entry.number, entry.nameAr);
      }
    });
    setAudioNote(`تم تنزيل مجموعة سور مختارة بصوت ${qari.name}`);
  };

  const getAyahPageNumber = (surahNumber: number, ayahNumber: number): number => {
    for (const p of Object.values(downloadedMushafPages)) {
      if (p.ayahs.some((a) => a.surahNumber === surahNumber && a.numberInSurah === ayahNumber)) {
        return p.pageNumber;
      }
    }
    for (const p of Object.values(loadedPagesMap)) {
      if (p.ayahs.some((a) => a.surahNumber === surahNumber && a.numberInSurah === ayahNumber)) {
        return p.pageNumber;
      }
    }
    for (const s of SAMPLE_SURAHS) {
      if (s.number === surahNumber) {
        const found = s.ayahs.find((a) => a.numberInSurah === ayahNumber);
        if (found) return found.page;
      }
    }
    const entry = FULL_SURAH_DIRECTORY.find((s) => s.number === surahNumber);
    return entry?.startPage ?? 1;
  };

  const playAyahAudio = async (
    surahNumber: number,
    ayahNumber: number,
    qari: QariItem,
    round: number,
    continuingTail: boolean
  ) => {
    // إيقاف الإذاعة والتفسير المسموع عند بدء تلاوة المصحف
    if (radioAudioRef.current && !radioAudioRef.current.paused) {
      radioPlaySessionRef.current += 1;
      radioAudioRef.current.pause();
      setRadioIsPlaying(false);
      setRadioConnState('جاهز للتشغيل');
    }
    tafsirSpeech.stop();

    const surahMeta = FULL_SURAH_DIRECTORY.find((s) => s.number === surahNumber) ?? FULL_SURAH_DIRECTORY[0];
    const audio = audioRef.current ?? new Audio();
    audioRef.current = audio;
    audio.src = buildAyahAudioUrl(qari.id, surahNumber, ayahNumber);
    audio.playbackRate = playbackRate;
    setPlayingSurahNumber(surahNumber);
    setPlayingAyahNumber(ayahNumber);

    // الانتقال التلقائي للصفحة في المصحف فور وصول القارئ إليها
    const targetAyahPage = getAyahPageNumber(surahNumber, ayahNumber);
    if (targetAyahPage && targetAyahPage !== currentPageRef.current) {
      goToPageRef.current(targetAyahPage, true);
    }

    audio.onended = () => {
      const cfg = playbackStateRef.current;
      const clampedStart = Math.max(1, Math.min(cfg.repeatStartAyah, surahMeta.ayahCount));
      const clampedEnd = Math.max(clampedStart, Math.min(cfg.repeatEndAyah, surahMeta.ayahCount));

      if (continuingTail) {
        if (ayahNumber < surahMeta.ayahCount) {
          void playAyahAudio(surahNumber, ayahNumber + 1, qari, round, true);
          return;
        }
        if (cfg.autoPlayNext && surahNumber < 114) {
          const nextEntry = FULL_SURAH_DIRECTORY.find((s) => s.number === surahNumber + 1);
          if (nextEntry) {
            goToPageRef.current(nextEntry.startPage, true);
            void playAyahAudio(nextEntry.number, 1, qari, 0, true);
            return;
          }
        }
        setIsPlaying(false);
        setPlayingSurahNumber(null);
        setPlayingAyahNumber(null);
        isContinuingAfterRepeatRef.current = false;
        return;
      }

      if (ayahNumber < clampedEnd) {
        void playAyahAudio(surahNumber, ayahNumber + 1, qari, round, false);
        return;
      }

      const nextRound = round + 1;
      if (cfg.repeatCountTarget === -1 || nextRound < cfg.repeatCountTarget) {
        setCurrentRepeatCount(nextRound);
        void playAyahAudio(surahNumber, clampedStart, qari, nextRound, false);
        return;
      }

      // انتهت دورات التكرار المحددة
      setCurrentRepeatCount(0);
      if (cfg.continueAfterRepeat) {
        if (clampedEnd < surahMeta.ayahCount) {
          isContinuingAfterRepeatRef.current = true;
          setAudioNote(`انتهى التكرار — تكملة سورة ${surahMeta.nameAr} من آية ${clampedEnd + 1}`);
          void playAyahAudio(surahNumber, clampedEnd + 1, qari, 0, true);
          return;
        }
        if (cfg.autoPlayNext && surahNumber < 114) {
          const nextEntry = FULL_SURAH_DIRECTORY.find((s) => s.number === surahNumber + 1);
          if (nextEntry) {
            goToPageRef.current(nextEntry.startPage, true);
            void playAyahAudio(nextEntry.number, 1, qari, 0, true);
            return;
          }
        }
      }

      setIsPlaying(false);
      setPlayingSurahNumber(null);
      setPlayingAyahNumber(null);
    };

    try {
      await audio.play();
      setIsPlaying(true);
      const targetStr = playbackStateRef.current.repeatCountTarget === -1 ? '∞' : playbackStateRef.current.repeatCountTarget;
      setAudioNote(
        continuingTail
          ? `تلاوة متزامنة: ${surahMeta.nameAr} ﴿${ayahNumber}﴾ · ${qari.name}`
          : `تكرار آية ${ayahNumber} (${round + 1}/${targetStr}) — سورة ${surahMeta.nameAr}`
      );
    } catch {
      setIsPlaying(true);
      setAudioNote(`معاينة تلاوة الآيات (${surahMeta.nameAr} ﴿${ayahNumber}﴾) — ${qari.name}`);
    }
  };

  const playSurahAudio = async (
    surahNumber: number,
    qari: QariItem,
    round: number,
    customNote?: string
  ) => {
    // تشغيل متزامن آية بآية
    void playAyahAudio(surahNumber, 1, qari, round, true);
  };

  const handlePlayToggle = async () => {
    if (isPlaying) {
      audioRef.current?.pause();
      setIsPlaying(false);
      setPlayingSurahNumber(null);
      setPlayingAyahNumber(null);
      isContinuingAfterRepeatRef.current = false;
      return;
    }

    setCurrentRepeatCount(0);
    isContinuingAfterRepeatRef.current = false;
    if (repeatMode === 'ayah') {
      const clampedStart = Math.max(1, Math.min(repeatStartAyah, currentSurahDirectory.ayahCount));
      await playAyahAudio(pageData.primarySurahNumber, clampedStart, currentQari, 0, false);
    } else if (repeatMode === 'surah') {
      await playAyahAudio(pageData.primarySurahNumber, 1, currentQari, 0, false);
    } else {
      // التشغيل العادي: يبدأ من الموضع المحفوظ بالصفحة أو أول آية بالصفحة مع متابعة الآيات وتقليب الصفحات آلياً
      const firstAyah = pageData.ayahs[0];
      const startSurah =
        savedPosition.page === currentPage && savedPosition.surah
          ? savedPosition.surah
          : firstAyah?.surahNumber ?? pageData.primarySurahNumber;
      const startAyah =
        savedPosition.page === currentPage && savedPosition.ayah
          ? savedPosition.ayah
          : firstAyah?.numberInSurah ?? 1;
      await playAyahAudio(startSurah, startAyah, currentQari, 0, true);
    }
  };

  const formatNotifCountdown = (sec: number) => {
    const h = Math.floor(sec / 3600);
    const m = Math.floor((sec % 3600) / 60);
    const s = sec % 60;
    return `-${h}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  };

  const goToPageRef = useRef(goToPage);
  goToPageRef.current = goToPage;

  const foldFlipToPageRef = useRef(foldFlipToPage);
  foldFlipToPageRef.current = foldFlipToPage;

  // ربط أحداث اللمس الحقيقية (non-passive) للتكبير بإصبعين والسحب الأفقي السلس بدون تداخل مع المتصفح
  useEffect(() => {
    const el = mushafViewportRef.current;
    if (!el || activePhoneTab !== 'mushaf') return;

    const onTouchStart = (e: TouchEvent) => {
      if (e.touches.length >= 2) {
        swipeStartRef.current = null;
        swipeAxisRef.current = null;
        panStartRef.current = null;
        swipeDragXRef.current = 0;
        setSwipeDragX(0);
        setIsSwipingOrPanning(true);

        const t0 = e.touches[0];
        const t1 = e.touches[1];
        const dist = Math.max(12, Math.hypot(t0.clientX - t1.clientX, t0.clientY - t1.clientY));
        pinchStartRef.current = {
          dist,
          scale: zoomScaleRef.current,
          midX: (t0.clientX + t1.clientX) / 2,
          midY: (t0.clientY + t1.clientY) / 2,
          origPanX: panOffsetRef.current.x,
          origPanY: panOffsetRef.current.y,
        };
        return;
      }

      if (e.touches.length === 1) {
        const t = e.touches[0];
        if (zoomScaleRef.current > 1.05) {
          setIsSwipingOrPanning(true);
          panStartRef.current = {
            x: t.clientX,
            y: t.clientY,
            origX: panOffsetRef.current.x,
            origY: panOffsetRef.current.y,
          };
        } else {
          swipeStartRef.current = { x: t.clientX, y: t.clientY, time: performance.now() };
          swipeAxisRef.current = null;
        }
      }
    };

    const onTouchMove = (e: TouchEvent) => {
      if (e.touches.length >= 2 && pinchStartRef.current) {
        if (e.cancelable) e.preventDefault();
        const t0 = e.touches[0];
        const t1 = e.touches[1];
        const dist = Math.hypot(t0.clientX - t1.clientX, t0.clientY - t1.clientY);
        const start = pinchStartRef.current;
        const nextScale = Math.min(2.5, Math.max(0.85, start.scale * (dist / start.dist)));
        setZoomScale(nextScale);

        if (nextScale > 1.02) {
          const midX = (t0.clientX + t1.clientX) / 2;
          const midY = (t0.clientY + t1.clientY) / 2;
          const limit = (nextScale - 1) * 160;
          setPanOffset({
            x: Math.max(-limit, Math.min(limit, start.origPanX + (midX - start.midX))),
            y: Math.max(-limit, Math.min(limit, start.origPanY + (midY - start.midY))),
          });
        } else {
          setPanOffset({ x: 0, y: 0 });
        }
        return;
      }

      if (e.touches.length === 1) {
        const t = e.touches[0];
        if (zoomScaleRef.current > 1.05 && panStartRef.current) {
          if (e.cancelable) e.preventDefault();
          const dx = t.clientX - panStartRef.current.x;
          const dy = t.clientY - panStartRef.current.y;
          const limit = (zoomScaleRef.current - 1) * 160;
          setPanOffset({
            x: Math.max(-limit, Math.min(limit, panStartRef.current.origX + dx)),
            y: Math.max(-limit, Math.min(limit, panStartRef.current.origY + dy)),
          });
          return;
        }

        if (swipeStartRef.current) {
          const dx = t.clientX - swipeStartRef.current.x;
          const dy = t.clientY - swipeStartRef.current.y;
          if (!swipeAxisRef.current && (Math.abs(dx) > 8 || Math.abs(dy) > 8)) {
            swipeAxisRef.current = Math.abs(dx) > Math.abs(dy) * 1.1 ? 'x' : 'y';
            if (swipeAxisRef.current === 'x') {
              setIsSwipingOrPanning(true);
            }
          }
          if (swipeAxisRef.current === 'x') {
            if (e.cancelable) e.preventDefault();
            const clamped = Math.max(-270, Math.min(270, dx));
            swipeDragXRef.current = clamped;
            setSwipeDragX(clamped);
          }
        }
      }
    };

    const onTouchEnd = (e: TouchEvent) => {
      if (e.touches.length < 2 && pinchStartRef.current) {
        pinchStartRef.current = null;
        if (zoomScaleRef.current >= 0.96 && zoomScaleRef.current <= 1.04) {
          setZoomScale(1.0);
          setPanOffset({ x: 0, y: 0 });
        }
      }

      if (e.touches.length === 0) {
        setIsSwipingOrPanning(false);
        panStartRef.current = null;
        let flipped = false;
        if (swipeStartRef.current && swipeAxisRef.current === 'x') {
          const dx = swipeDragXRef.current;
          const dt = Math.max(16, performance.now() - swipeStartRef.current.time);
          const velocity = Math.abs(dx) / dt;
          if (dx > 46 || (dx > 20 && velocity > 0.34)) {
            foldFlipToPageRef.current(currentPageRef.current + 1);
            flipped = true;
          } else if (dx < -46 || (dx < -20 && velocity > 0.34)) {
            foldFlipToPageRef.current(currentPageRef.current - 1);
            flipped = true;
          }
        }
        swipeStartRef.current = null;
        swipeAxisRef.current = null;
        swipeDragXRef.current = 0;
        if (!flipped) {
          setSwipeDragX(0);
        }
      }
    };

    const onWheel = (e: WheelEvent) => {
      if (!e.ctrlKey) return;
      e.preventDefault();
      const delta = e.deltaY < 0 ? 0.1 : -0.1;
      const next = Math.min(2.5, Math.max(0.85, Number((zoomScaleRef.current + delta).toFixed(2))));
      setZoomScale(next);
      if (next <= 1.04) {
        setPanOffset({ x: 0, y: 0 });
      }
    };

    el.addEventListener('touchstart', onTouchStart, { passive: false });
    el.addEventListener('touchmove', onTouchMove, { passive: false });
    el.addEventListener('touchend', onTouchEnd, { passive: true });
    el.addEventListener('touchcancel', onTouchEnd, { passive: true });
    el.addEventListener('wheel', onWheel, { passive: false });

    return () => {
      el.removeEventListener('touchstart', onTouchStart);
      el.removeEventListener('touchmove', onTouchMove);
      el.removeEventListener('touchend', onTouchEnd);
      el.removeEventListener('touchcancel', onTouchEnd);
      el.removeEventListener('wheel', onWheel);
    };
  }, [activePhoneTab]);

  // تقليب الصفحات بالسحب بالماوس على الحاسوب (يُتجاهل اللمس لتعمل معالجات اللمس أعلاه بدون تداخل)
  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (e.pointerType === 'touch') return;
    if (zoomScale > 1.05) {
      setIsSwipingOrPanning(true);
      panStartRef.current = {
        x: e.clientX,
        y: e.clientY,
        origX: panOffset.x,
        origY: panOffset.y,
      };
      return;
    }
    swipeStartRef.current = { x: e.clientX, y: e.clientY, time: performance.now() };
    swipeAxisRef.current = null;
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (e.pointerType === 'touch') return;
    if (zoomScale > 1.05 && panStartRef.current) {
      const dx = e.clientX - panStartRef.current.x;
      const dy = e.clientY - panStartRef.current.y;
      const limit = (zoomScale - 1) * 160;
      setPanOffset({
        x: Math.max(-limit, Math.min(limit, panStartRef.current.origX + dx)),
        y: Math.max(-limit, Math.min(limit, panStartRef.current.origY + dy)),
      });
      return;
    }
    if (!swipeStartRef.current) return;
    const dx = e.clientX - swipeStartRef.current.x;
    const dy = e.clientY - swipeStartRef.current.y;
    if (!swipeAxisRef.current && (Math.abs(dx) > 8 || Math.abs(dy) > 8)) {
      swipeAxisRef.current = Math.abs(dx) > Math.abs(dy) * 1.1 ? 'x' : 'y';
      if (swipeAxisRef.current === 'x') {
        setIsSwipingOrPanning(true);
      }
    }
    if (swipeAxisRef.current === 'x') {
      const clamped = Math.max(-220, Math.min(220, dx));
      swipeDragXRef.current = clamped;
      setSwipeDragX(clamped);
    }
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    if (e.pointerType === 'touch') return;
    setIsSwipingOrPanning(false);
    panStartRef.current = null;
    let flipped = false;
    if (swipeStartRef.current && swipeAxisRef.current === 'x') {
      const dx = swipeDragXRef.current;
      const dt = Math.max(16, performance.now() - swipeStartRef.current.time);
      const velocity = Math.abs(dx) / dt;
      if (dx > 46 || (dx > 20 && velocity > 0.34)) {
        foldFlipToPage(currentPage + 1);
        flipped = true;
      } else if (dx < -46 || (dx < -20 && velocity > 0.34)) {
        foldFlipToPage(currentPage - 1);
        flipped = true;
      }
    }
    swipeStartRef.current = null;
    swipeAxisRef.current = null;
    swipeDragXRef.current = 0;
    if (!flipped) {
      setSwipeDragX(0);
    }
  };

  const effectiveTheme: PhoneTheme =
    autoNightMode && isAutoNightActive ? 'dark' : phoneTheme;

  useEffect(() => {
    try {
      localStorage.setItem('rafiq_phone_theme_v1', phoneTheme);
      localStorage.setItem('rafiq_color_theme_v1', colorTheme);
      localStorage.setItem('rafiq_font_style_v1', fontStyle);
      localStorage.setItem('rafiq_zoom_scale_v1', String(zoomScale));
    } catch {
      // ignore storage errors
    }
    const isDarkActive = effectiveTheme === 'dark' || effectiveTheme === 'amoled';
    document.documentElement.classList.toggle('dark', isDarkActive);
  }, [phoneTheme, colorTheme, fontStyle, zoomScale, effectiveTheme]);

  const accentTokens: Record<
    AppColorTheme,
    {
      accentLight: string;
      accentDark: string;
      chipActiveLight: string;
      chipActiveDark: string;
      primaryBg: string;
      borderHex: string;
    }
  > = {
    teal: {
      accentLight: 'text-teal-700',
      accentDark: 'text-teal-400',
      chipActiveLight: 'bg-teal-700 text-white',
      chipActiveDark: 'bg-teal-600 text-white',
      primaryBg: 'bg-teal-700',
      borderHex: '#B4832E',
    },
    gold: {
      accentLight: 'text-amber-700',
      accentDark: 'text-amber-400',
      chipActiveLight: 'bg-amber-700 text-white',
      chipActiveDark: 'bg-amber-600 text-white',
      primaryBg: 'bg-amber-700',
      borderHex: '#A16207',
    },
    madinah: {
      accentLight: 'text-green-700',
      accentDark: 'text-green-400',
      chipActiveLight: 'bg-green-700 text-white',
      chipActiveDark: 'bg-green-600 text-white',
      primaryBg: 'bg-green-700',
      borderHex: '#15803D',
    },
    blue: {
      accentLight: 'text-blue-700',
      accentDark: 'text-blue-400',
      chipActiveLight: 'bg-blue-700 text-white',
      chipActiveDark: 'bg-blue-600 text-white',
      primaryBg: 'bg-blue-700',
      borderHex: '#1D4ED8',
    },
    burgundy: {
      accentLight: 'text-rose-800',
      accentDark: 'text-rose-400',
      chipActiveLight: 'bg-rose-800 text-white',
      chipActiveDark: 'bg-rose-700 text-white',
      primaryBg: 'bg-rose-800',
      borderHex: '#9F1239',
    },
    makkah: {
      accentLight: 'text-neutral-900',
      accentDark: 'text-amber-300',
      chipActiveLight: 'bg-neutral-900 text-amber-300',
      chipActiveDark: 'bg-amber-500 text-neutral-950',
      primaryBg: 'bg-neutral-900',
      borderHex: '#D4AF37',
    },
    olive: {
      accentLight: 'text-lime-800',
      accentDark: 'text-lime-400',
      chipActiveLight: 'bg-lime-800 text-white',
      chipActiveDark: 'bg-lime-700 text-white',
      primaryBg: 'bg-lime-800',
      borderHex: '#3F6212',
    },
    indigo: {
      accentLight: 'text-indigo-700',
      accentDark: 'text-indigo-400',
      chipActiveLight: 'bg-indigo-700 text-white',
      chipActiveDark: 'bg-indigo-600 text-white',
      primaryBg: 'bg-indigo-700',
      borderHex: '#4338CA',
    },
    copper: {
      accentLight: 'text-orange-800',
      accentDark: 'text-orange-400',
      chipActiveLight: 'bg-orange-800 text-white',
      chipActiveDark: 'bg-orange-700 text-white',
      primaryBg: 'bg-orange-800',
      borderHex: '#9A3412',
    },
    purple: {
      accentLight: 'text-purple-800',
      accentDark: 'text-purple-400',
      chipActiveLight: 'bg-purple-800 text-white',
      chipActiveDark: 'bg-purple-700 text-white',
      primaryBg: 'bg-purple-800',
      borderHex: '#6B21A8',
    },
  };

  const activeColor = accentTokens[colorTheme];

  const phonePalette =
    effectiveTheme === 'amoled'
      ? {
          bg: 'bg-black',
          surface: 'bg-[#090D12]',
          card: 'bg-[#0D1117] border-[#21262D]',
          text: 'text-slate-100',
          muted: 'text-slate-400',
          accent: activeColor.accentDark,
          chipActive: activeColor.chipActiveDark,
          chipIdle: 'bg-[#161B22] text-slate-300',
          primaryBg: activeColor.primaryBg,
        }
      : effectiveTheme === 'dark'
      ? {
          bg: 'bg-[#0B1118]',
          surface: 'bg-[#131C26]',
          card: 'bg-[#182330] border-[#263445]',
          text: 'text-slate-100',
          muted: 'text-slate-400',
          accent: activeColor.accentDark,
          chipActive: activeColor.chipActiveDark,
          chipIdle: 'bg-[#1E293B] text-slate-300',
          primaryBg: activeColor.primaryBg,
        }
      : effectiveTheme === 'parchment'
      ? {
          bg: 'bg-[#EFE3C8]',
          surface: 'bg-[#F8EED8]',
          card: 'bg-[#F8EED8] border-[#C9A86A]',
          text: 'text-[#2C2113]',
          muted: 'text-[#6E593F]',
          accent: activeColor.accentLight,
          chipActive: activeColor.chipActiveLight,
          chipIdle: 'bg-[#E5D4B0] text-[#3F311D]',
          primaryBg: activeColor.primaryBg,
        }
      : effectiveTheme === 'mint'
      ? {
          bg: 'bg-[#EBF4F0]',
          surface: 'bg-[#F6FBF8]',
          card: 'bg-[#F6FBF8] border-[#9EC7B5]',
          text: 'text-[#132A22]',
          muted: 'text-[#4B6B5F]',
          accent: activeColor.accentLight,
          chipActive: activeColor.chipActiveLight,
          chipIdle: 'bg-[#DCECE4] text-[#22463A]',
          primaryBg: activeColor.primaryBg,
        }
      : effectiveTheme === 'eye-comfort'
      ? {
          bg: 'bg-[#F5EFE0]',
          surface: 'bg-[#FAF6EB]',
          card: 'bg-[#FAF6EB] border-[#DFD4BC]',
          text: 'text-[#2B251D]',
          muted: 'text-[#6B5F4E]',
          accent: activeColor.accentLight,
          chipActive: activeColor.chipActiveLight,
          chipIdle: 'bg-[#EBE2CE] text-[#4A4034]',
          primaryBg: activeColor.primaryBg,
        }
      : {
          bg: 'bg-[#FAF6EC]',
          surface: 'bg-white',
          card: 'bg-white border-[#C9A243]/40',
          text: 'text-[#18221F]',
          muted: 'text-[#55635E]',
          accent: activeColor.accentLight,
          chipActive: activeColor.chipActiveLight,
          chipIdle: 'bg-[#F2ECDC] text-[#3F4A45]',
          primaryBg: activeColor.primaryBg,
        };

  const fontClass = getFontClassName(fontStyle);

  const groupedPageSurahs = useMemo(() => {
    const groups: Array<{ surahNumber: number; surahNameAr: string; revelationTypeAr: string; ayahs: MushafPageAyahItem[] }> = [];
    for (const ayah of pageData.ayahs) {
      const last = groups[groups.length - 1];
      if (!last || last.surahNumber !== ayah.surahNumber) {
        groups.push({
          surahNumber: ayah.surahNumber,
          surahNameAr: ayah.surahNameAr,
          revelationTypeAr: ayah.revelationTypeAr,
          ayahs: [ayah],
        });
      } else {
        last.ayahs.push(ayah);
      }
    }
    return groups;
  }, [pageData]);

  const tafsirBody = tafsirAyah
    ? resolveAyahTafsirText(
        tafsirAyah.surahNumber,
        tafsirAyah.numberInSurah,
        tafsirBookId,
        tafsirAyah.surahNameAr,
        tafsirAyah.textUthmani
      )
    : 'معنى الآية متاح ضمن قاعدة بيانات التفسير المحلية المرفقة مع المصحف.';

  const totalStorageMb = useMemo(() => {
    const audioMb = cachedSurahs.reduce((sum, s) => sum + (Number.parseFloat(s.sizeMb) || 1.2), 0);
    const mushafMb = downloadedPagesCount * 0.045;
    return (audioMb + mushafMb + 0.3).toFixed(1);
  }, [cachedSurahs, downloadedPagesCount]);

  return (
    <div
      style={{
        filter: autoNightMode && isAutoNightActive ? 'brightness(0.86)' : undefined,
      }}
      className={`relative h-[100dvh] w-full flex flex-col overflow-hidden transition-colors ${phonePalette.bg} ${phonePalette.text}`}
    >
      {/* شريط علوي مضغوط مدمج بالهوية البصرية (بدون إطار محاكي أو شريط حالة وهمي) */}
      {!isFullScreen && (
        <header className={`${phonePalette.surface} border-b border-[#C9A243]/25 shrink-0`}>
          <div className="max-w-2xl mx-auto h-12 px-3 flex items-center justify-between gap-2">
            <button
              type="button"
              onClick={() => setShowDeveloperModal(true)}
              title="اضغط لعرض اسم ورقم مُعِدّ التطبيق والدعاء له ولوالديه"
              className="flex items-center gap-2 min-w-0 text-right group cursor-pointer"
            >
              <AppIcon className="w-7 h-7 rounded-lg shrink-0 group-hover:scale-105 transition-transform" />
              <div className="min-w-0 leading-tight">
                <div className="text-xs font-bold truncate group-hover:underline">رفيق القرآن</div>
                <div className={`text-[10px] truncate ${phonePalette.muted}`}>
                  {activePhoneTab === 'home'
                    ? 'الرئيسية · اضغط على الأيقونة للدعاء للمُعِدّ'
                    : activePhoneTab === 'mushaf'
                    ? `سورة ${pageData.primarySurahNameAr} · ص ${currentPage}`
                    : activePhoneTab === 'library'
                    ? librarySubTab === 'radio'
                      ? 'إذاعة القرآن'
                      : librarySubTab === 'recitation'
                      ? 'التسميع'
                      : librarySubTab === 'adhkar'
                      ? 'حصن المسلم'
                      : 'المفضلة والتفسير'
                    : moreSubTab === 'storage'
                    ? 'إدارة التخزين'
                    : moreSubTab === 'prayer'
                    ? 'الصلاة والقبلة'
                    : moreSubTab === 'settings'
                    ? 'الإعدادات'
                    : 'الخدمات والمزيد'}
                </div>
              </div>
            </button>

            <div className="flex items-center gap-1.5 shrink-0">
              {showNextPrayerNotif && (
                <button
                  type="button"
                  onClick={() => setShowNotifShade((v) => !v)}
                  className={`min-h-[36px] px-2.5 py-1 rounded-xl border border-[#C9A243]/30 text-[10px] font-bold inline-flex items-center gap-1.5 tabular-nums hover:bg-black/5 dark:hover:bg-white/10 transition-colors ${phonePalette.accent}`}
                  title="إشعار الصلاة القادمة الدائم"
                >
                  <Clock className="w-3.5 h-3.5 shrink-0" />
                  <span className="whitespace-nowrap">
                    {prayerStatus.nextPrayer.nameAr} {prayerStatus.formattedCountdown}
                  </span>
                </button>
              )}

              <button
                type="button"
                onClick={() =>
                  setPhoneTheme((t) =>
                    t === 'eye-comfort'
                      ? 'light'
                      : t === 'light'
                      ? 'parchment'
                      : t === 'parchment'
                      ? 'mint'
                      : t === 'mint'
                      ? 'dark'
                      : t === 'dark'
                      ? 'amoled'
                      : 'eye-comfort'
                  )
                }
                aria-label="تبديل المظهر"
                title={
                  effectiveTheme === 'dark' || effectiveTheme === 'amoled'
                    ? 'مظهر ليلي'
                    : effectiveTheme === 'parchment'
                    ? 'رق عتيق'
                    : effectiveTheme === 'mint'
                    ? 'زمردي هادئ'
                    : effectiveTheme === 'eye-comfort'
                    ? 'ورق المصحف'
                    : 'نهاري'
                }
                className="min-w-[36px] min-h-[36px] rounded-xl flex items-center justify-center hover:bg-black/5 dark:hover:bg-white/10 transition-colors"
              >
                {effectiveTheme === 'dark' || effectiveTheme === 'amoled' ? (
                  <Sun className="w-4 h-4 text-amber-400" />
                ) : (
                  <MoonStar className={`w-4 h-4 ${phonePalette.accent}`} />
                )}
              </button>
            </div>
          </div>
        </header>
      )}

      {/* شريط الإشعار الدائم المتصل لميعاد الصلاة القادمة والعد التنازلي على الموبايل */}
      {showNextPrayerNotif && (
        <div
          role="status"
          aria-label="إشعار الصلاة القادمة المستمر"
          onClick={() => setShowNotifShade(true)}
          className="w-full shrink-0 bg-emerald-950/95 text-emerald-50 dark:bg-emerald-950/95 dark:text-emerald-100 border-b border-emerald-500/30 px-3.5 py-1.5 flex items-center justify-between text-xs cursor-pointer select-none transition-colors hover:bg-emerald-900 shadow-xs z-20"
        >
          <div className="flex items-center gap-2 min-w-0">
            <span className="relative flex h-2 w-2 shrink-0">
              <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
              <span className="relative inline-flex rounded-full h-2 w-2 bg-emerald-400"></span>
            </span>
            <span className="font-semibold truncate text-[11px]">
              التالي: صلاة {prayerStatus.nextPrayer.nameAr} · {prayerStatus.nextPrayerTimeText}
            </span>
          </div>
          <div className="flex items-center gap-1.5 shrink-0">
            <span className="text-[10px] font-bold font-code tabular-nums bg-black/25 dark:bg-white/10 text-emerald-200 px-2 py-0.5 rounded-full border border-emerald-400/25">
              متبقي {prayerStatus.formattedCountdown}
            </span>
            <ChevronDown className="w-3.5 h-3.5 text-emerald-300 shrink-0" />
          </div>
        </div>
      )}

      {/* مساحة المحتوى الرئيسية تملأ ارتفاع 100dvh */}
      <div className="relative flex-1 min-h-0 flex flex-col overflow-hidden w-full max-w-2xl mx-auto">

            {/* إشعار الأذان المنفرد (والتطبيق مفتوح) أو شاشة الأذان الكاملة فوق القفل — لا يُغلق تلقائياً ولا يغلق التطبيق */}
            {headsUpAdhan && headsUpAdhan.mode === 'lockscreen' && (
              <div className="absolute inset-0 z-50 bg-gradient-to-b from-[#042F2E] via-[#072627] to-[#0B1118] text-white p-5 flex flex-col justify-between">
                <div className="text-center pt-5 space-y-2.5">
                  <div className="mx-auto w-20 h-20 rounded-2xl border border-[#D4AF37]/60 bg-teal-900/40 p-1 flex items-center justify-center shadow-lg">
                    <AppIcon className="w-full h-full rounded-xl" />
                  </div>
                  <div className="text-lg font-bold">
                    حان الآن موعد أذان {headsUpAdhan.prayerName}
                  </div>
                  <div className="text-xs text-teal-200">
                    {headsUpAdhan.timeText} · {headsUpAdhan.muezzinName}
                    {shortAdhan ? ' (تكبيرتان فقط)' : ''}
                  </div>
                  <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/10 text-[11px] text-teal-100">
                    <Volume2 className="w-3.5 h-3.5 text-teal-300" />
                    <span>
                      {headsUpAdhan.isAudioPlaying
                        ? `الأذان يصدح الآن${flashWithAdhan || vibrateWithAdhan ? ` (${[flashWithAdhan ? 'فلاش 🔦' : '', vibrateWithAdhan ? 'اهتزاز 📳' : ''].filter(Boolean).join(' + ')})` : ''} · لا يُغلق تلقائياً`
                        : headsUpAdhan.isSilenced
                        ? 'تم كتم الصوت · بانتظار الضغط على «إغلاق الأذان»'
                        : 'تنبيه الأذان مستمر · اضغط «إغلاق الأذان» للإنهاء'}
                    </span>
                  </div>
                  {flashWithAdhan && headsUpAdhan.isAudioPlaying && (
                    <div className="mx-auto w-24 h-1.5 rounded-full bg-amber-300/90 animate-pulse shadow-[0_0_18px_rgba(253,224,71,0.9)]" />
                  )}
                </div>

                <div className="rounded-2xl bg-white/10 border border-white/10 p-4 text-center space-y-1.5">
                  <div className="text-xs font-semibold text-teal-300">دعاء بعد الأذان</div>
                  <p className="text-xs leading-6 text-slate-100">
                    «اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ»
                  </p>
                </div>

                <div className="space-y-2 pb-2">
                  {!headsUpAdhan.isAudioPlaying && (
                    <button
                      type="button"
                      onClick={() => playAdhanAudioUrl(headsUpAdhan.audioUrl, shortAdhan)}
                      className="w-full py-2.5 rounded-xl bg-white/10 hover:bg-white/15 text-teal-200 text-xs font-semibold inline-flex items-center justify-center gap-1.5"
                    >
                      <Play className="w-3.5 h-3.5" />
                      <span>إعادة تشغيل صوت الأذان</span>
                    </button>
                  )}
                  {flipToSilence && headsUpAdhan.isAudioPlaying && (
                    <button
                      type="button"
                      onClick={() => stopAdhanAudioOnly(true)}
                      className="w-full py-2 rounded-xl bg-white/10 hover:bg-white/15 text-[11px] text-teal-100"
                    >
                      كتم صوت الأذان فقط (إبقاء الشاشة مفتوحة)
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={dismissAdhanOnly}
                    className="w-full py-3 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold transition-colors shadow-lg"
                  >
                    إغلاق الأذان
                  </button>
                </div>
              </div>
            )}

            {headsUpAdhan && headsUpAdhan.mode === 'in-app' && (
              <div className="absolute top-2 inset-x-2 z-50 rounded-2xl bg-slate-900/98 text-white border border-emerald-500/70 p-3 shadow-2xl space-y-2 backdrop-blur-md">
                <div className="flex items-start justify-between gap-2">
                  <div className="flex items-start gap-2 min-w-0">
                    <AppIcon className="w-9 h-9 rounded-xl shrink-0" />
                    <div className="min-w-0">
                      <div className="text-xs font-bold truncate">
                        حان الآن موعد أذان {headsUpAdhan.prayerName} · {headsUpAdhan.timeText}
                      </div>
                      <div className="text-[11px] text-emerald-300 truncate">
                        {headsUpAdhan.isAudioPlaying
                          ? `يصدح الآن · ${headsUpAdhan.muezzinName}${flashWithAdhan || vibrateWithAdhan ? ` (${[flashWithAdhan ? 'فلاش 🔦' : '', vibrateWithAdhan ? 'اهتزاز 📳' : ''].filter(Boolean).join(' + ')})` : ''}`
                          : `إشعار أذان منفرد · ${headsUpAdhan.muezzinName}`}
                        {shortAdhan ? ' (تكبيرتان فقط)' : ''}
                      </div>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={dismissAdhanOnly}
                    aria-label="إغلاق الأذان"
                    className="p-1 rounded-lg hover:bg-white/10 shrink-0"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                </div>
                <p className="text-[11px] text-slate-200 leading-4">
                  اللهم رب هذه الدعوة التامة والصلاة القائمة آت محمداً الوسيلة والفضيلة.
                </p>
                <div className="flex items-center justify-end gap-2">
                  {!headsUpAdhan.isAudioPlaying && (
                    <button
                      type="button"
                      onClick={() => playAdhanAudioUrl(headsUpAdhan.audioUrl, shortAdhan)}
                      className="px-2.5 py-1.5 rounded-lg bg-white/10 hover:bg-white/20 text-teal-200 text-[11px] font-semibold inline-flex items-center gap-1"
                    >
                      <Play className="w-3 h-3" />
                      <span>تشغيل الأذان</span>
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={dismissAdhanOnly}
                    className="px-3 py-1.5 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white text-[11px] font-bold"
                  >
                    إغلاق الأذان
                  </button>
                </div>
              </div>
            )}

            {/* إشعار منبثق يومي لورد الختمة */}
            {headsUpKhatmah && !headsUpAdhan && (
              <div className="absolute top-2 inset-x-2 z-50 rounded-2xl bg-slate-900 text-white border border-teal-500/60 p-3 shadow-2xl space-y-2">
                <div className="flex items-start justify-between gap-2">
                  <div className="flex items-start gap-2 min-w-0">
                    <AppIcon className="w-9 h-9 rounded-xl" />
                    <div className="min-w-0">
                      <div className="text-xs font-bold truncate">{headsUpKhatmah.title}</div>
                      <div className="text-[10px] text-teal-300">
                        تنبيه يومي مجدول · {headsUpKhatmah.timeText}
                      </div>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => setHeadsUpKhatmah(null)}
                    aria-label="إخفاء"
                    className="p-1 rounded-lg hover:bg-white/10 shrink-0"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                </div>
                <p className="text-[11px] text-slate-200 leading-4">{headsUpKhatmah.body}</p>
                <div className="flex items-center justify-end gap-2">
                  <button
                    type="button"
                    onClick={() => {
                      setHeadsUpKhatmah(null);
                      setActivePhoneTab('mushaf');
                      setShowKhatmahSheet(true);
                    }}
                    className="px-2.5 py-1 rounded-lg bg-white/10 hover:bg-white/20 text-white text-[11px]"
                  >
                    خطة الختمة
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      const today = todayIsoDate();
                      setKhatmahPlan((prev) => ({
                        ...prev,
                        completedToday: Math.max(prev.completedToday, khatmahSummary.suggestedDailyPages),
                        lastLogDate: today,
                      }));
                      setHeadsUpKhatmah(null);
                    }}
                    className="px-3 py-1 rounded-lg bg-teal-600 hover:bg-teal-700 text-white text-[11px] font-semibold"
                  >
                    إتمام ورد اليوم
                  </button>
                </div>
              </div>
            )}

            {/* درج إشعارات أندرويد المنسدل */}
            {showNotifShade && (
              <div
                onClick={() => setShowNotifShade(false)}
                className="absolute inset-0 z-40 bg-black/45 p-3 pt-4 flex flex-col gap-2.5"
              >
                <div
                  onClick={(e) => e.stopPropagation()}
                  className="rounded-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border border-slate-200 dark:border-slate-700 p-3.5 shadow-xl space-y-2.5"
                >
                  <div className="flex items-center justify-between text-[11px] text-slate-500">
                    <span className="inline-flex items-center gap-1.5 font-medium">
                      <AppIcon className="w-4 h-4 rounded" />
                      <span>رفيق القرآن · الآن</span>
                    </span>
                    <button
                      type="button"
                      onClick={() => setShowNotifShade(false)}
                      className="p-1 rounded-full hover:bg-slate-100 dark:hover:bg-slate-800"
                    >
                      <ChevronUp className="w-3.5 h-3.5" />
                    </button>
                  </div>

                  {showNextPrayerNotif ? (
                    <div className="space-y-2.5">
                      <div className="flex items-center justify-between gap-3">
                        <div className="flex items-center gap-3 min-w-0">
                          <AppIcon className="w-11 h-11 rounded-xl shrink-0" />
                          <div className="min-w-0 space-y-0.5">
                            <div className="flex items-center gap-1.5">
                              <span className="text-xs font-bold">التالي: صلاة {prayerStatus.nextPrayer.nameAr}</span>
                              <span className="text-[10px] px-1.5 py-0.2 rounded bg-emerald-500/15 text-emerald-600 dark:text-emerald-400 font-semibold">
                                إشعار دائم
                              </span>
                            </div>
                            <div className="flex items-center gap-2 text-sm font-bold tabular-nums">
                              <span>{prayerStatus.nextPrayerTimeText}</span>
                              <span className="text-emerald-600 dark:text-emerald-400 text-xs">
                                (متبقي {prayerStatus.formattedCountdown})
                              </span>
                            </div>
                            <div className="text-[10px] text-slate-500 truncate">
                              {prayerStatus.cityNameAr} · محدّث حياً في شريط الإشعارات
                            </div>
                          </div>
                        </div>
                      </div>

                      {/* شريط التقدم نحو موعد الصلاة */}
                      <div className="w-full bg-slate-200 dark:bg-slate-700 h-1.5 rounded-full overflow-hidden">
                        <div
                          className="bg-emerald-600 h-full rounded-full transition-all"
                          style={{ width: `${prayerStatus.progressPercent}%` }}
                        />
                      </div>

                      {isWebNotificationSupported() && (
                        <div className="pt-1 flex items-center justify-between text-[11px] bg-emerald-500/10 rounded-xl px-2.5 py-1.5 border border-emerald-500/20">
                          <span className="text-slate-600 dark:text-slate-300">
                            {webNotifPerm === 'granted'
                              ? '✓ إشعارات المتصفح والنظام نشطة على الهاتف'
                              : 'تفعيل إشعارات الهاتف والمتصفح'}
                          </span>
                          {webNotifPerm !== 'granted' && (
                            <button
                              type="button"
                              onClick={async () => {
                                const granted = await requestWebNotificationPermission();
                                setWebNotifPerm(granted ? 'granted' : 'denied');
                                if (granted) {
                                  syncOngoingWebNotification(
                                    prayerStatus.nextPrayer.nameAr,
                                    prayerStatus.nextPrayerTimeText,
                                    prayerStatus.formattedCountdown,
                                    prayerStatus.cityNameAr
                                  );
                                }
                              }}
                              className="px-2 py-1 rounded-lg bg-emerald-600 text-white font-bold text-[10px] hover:bg-emerald-700"
                            >
                              طلب الإذن 🔔
                            </button>
                          )}
                        </div>
                      )}

                      <div className="flex items-center gap-2 pt-1">
                        <button
                          type="button"
                          onClick={() => {
                            setShowNotifShade(false);
                            setActivePhoneTab('more');
                            setMoreSubTab('prayer');
                          }}
                          className="flex-1 py-1.5 px-2 rounded-xl bg-teal-700 text-white text-[11px] font-semibold flex items-center justify-center gap-1 hover:bg-teal-800"
                        >
                          <Compass className="w-3.5 h-3.5" />
                          <span>مواقيت الصلاة والقبلة</span>
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setShowNotifShade(false);
                            const prefs = loadSavedPrayerPrefs();
                            const muezzin = resolveMuezzinForPrayer(
                              prayerStatus.nextPrayer.id,
                              prefs,
                              shortAdhan
                            );
                            triggerAdhanNow(
                              prayerStatus.nextPrayer.nameAr,
                              prayerStatus.nextPrayerTimeText,
                              muezzin.name,
                              muezzin.audioUrl,
                              'in-app'
                            );
                          }}
                          className="py-1.5 px-2.5 rounded-xl border border-teal-700/30 text-teal-700 dark:text-teal-300 text-[11px] font-semibold flex items-center justify-center gap-1 hover:bg-teal-500/10"
                        >
                          <BellRing className="w-3.5 h-3.5" />
                          <span>معاينة الأذان</span>
                        </button>
                      </div>
                    </div>
                  ) : (
                    <div className="text-xs text-slate-500 py-1">
                      الإشعار المستمر للصلاة القادمة متوقف من تبويب الصلاة أو الإعدادات.
                    </div>
                  )}

                  <div className="pt-2 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between gap-2">
                    <button
                      type="button"
                      onClick={() => handleToggleNextPrayerNotif(!showNextPrayerNotif)}
                      className="text-[11px] font-semibold text-teal-700 dark:text-teal-400 inline-flex items-center gap-1"
                    >
                      <BellRing className="w-3.5 h-3.5" />
                      <span>{showNextPrayerNotif ? 'إيقاف الإشعار مؤقتاً' : 'تفعيل الإشعار الدائم'}</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => setShowNotifShade(false)}
                      className="text-[11px] text-slate-500"
                    >
                      إغلاق
                    </button>
                  </div>
                </div>

                {/* بطاقة تنبيه الختمة اليومية في درج الإشعارات */}
                <div
                  onClick={(e) => e.stopPropagation()}
                  className="rounded-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border border-slate-200 dark:border-slate-700 p-3.5 shadow-xl space-y-2"
                >
                  <div className="flex items-center justify-between text-[11px] text-slate-500">
                    <span className="inline-flex items-center gap-1 text-teal-700 dark:text-teal-400 font-semibold">
                      <CalendarDays className="w-3.5 h-3.5" />
                      <span>الختمة اليومية</span>
                    </span>
                    <span className="tabular-nums">
                      {khatmahPlan.reminderEnabled
                        ? `التنبيه ${formatTime12Ar(khatmahPlan.reminderTime)}`
                        : 'التنبيه متوقف'}
                    </span>
                  </div>
                  <div className="text-xs font-bold">
                    {khatmahSummary.todayRemaining === 0
                      ? 'أتممت ورد اليوم — بارك الله فيك'
                      : `ورد اليوم: ${khatmahSummary.todayRemaining} صفحة متبقية (من ${khatmahSummary.suggestedDailyPages} ص/يوم)`}
                  </div>
                  <div className="flex items-center justify-between pt-1 border-t border-slate-100 dark:border-slate-800 text-[11px]">
                    <button
                      type="button"
                      onClick={() => {
                        setShowNotifShade(false);
                        triggerKhatmahReminder(true);
                      }}
                      className="font-semibold text-teal-700 dark:text-teal-400 inline-flex items-center gap-1"
                    >
                      <Bell className="w-3.5 h-3.5" />
                      <span>معاينة إشعار الختمة</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        setShowNotifShade(false);
                        setActivePhoneTab('mushaf');
                        setShowKhatmahSheet(true);
                      }}
                      className="text-slate-600 dark:text-slate-300 font-medium"
                    >
                      تعديل الخطة
                    </button>
                  </div>
                </div>
              </div>
            )}

            {activePhoneTab === 'home' ? (
              <HomePhoneTab
                effectiveTheme={effectiveTheme}
                colorTheme={colorTheme}
                onChangeTheme={setPhoneTheme}
                onOpenDeveloperInfo={() => setShowDeveloperModal(true)}
                savedSurahName={savedSurahEntry.nameAr}
                savedAyah={savedPosition.ayah}
                savedPage={savedPosition.page}
                khatmahPercent={khatmahSummary.progressPercent}
                suggestedDailyPages={khatmahSummary.suggestedDailyPages}
                todayRemainingPages={khatmahSummary.todayRemaining}
                countdownText={prayerStatus.formattedCountdown}
                prayerCityLabel={prayerStatus.cityNameAr}
                nextPrayerName={prayerStatus.nextPrayer.nameAr}
                fivePrayers={prayerStatus.dailyTimes
                  .filter((p) => p.id !== 'sunrise')
                  .map((p) => ({
                    id: p.id,
                    label: p.nameAr,
                    time: p.timeHm,
                    isNext: p.isNext,
                  }))}
                todayAdhkarCount={todayAdhkarCount}
                tasbihTotalCount={tasbihTotalCount}
                quickRadioTitle={activeRadioStation.name}
                quickRadioPlaying={radioIsPlaying}
                quickRadioStatus={
                  radioConnState === 'جاري إعادة الاتصال'
                    ? 'جاري الاتصال بالبث المباشر...'
                    : radioConnState === 'تعذر الاتصال' || radioConnState === 'لا يوجد إنترنت'
                    ? radioErrorNote ?? radioConnState
                    : radioIsPlaying
                    ? 'يعمل الآن · بث مباشر متواصل'
                    : 'اضغط للتشغيل السريع أو فتح المحطات'
                }
                onToggleQuickRadio={() => {
                  void toggleQuickRadio();
                }}
                onOpenMushaf={() => setActivePhoneTab('mushaf')}
                onOpenKhatmahPlan={() => {
                  setActivePhoneTab('mushaf');
                  setShowKhatmahSheet(true);
                }}
                onOpenPrayer={() => {
                  setMoreSubTab('prayer');
                  setActivePhoneTab('more');
                }}
                onOpenAdhkar={() => {
                  setLibrarySubTab('adhkar');
                  setActivePhoneTab('library');
                }}
                onOpenRadio={() => {
                  setLibrarySubTab('radio');
                  setActivePhoneTab('library');
                }}
                onOpenRecitation={() => {
                  setLibrarySubTab('recitation');
                  setActivePhoneTab('library');
                }}
                onOpenCalendar={() => {
                  setMoreSubTab('calendar');
                  setActivePhoneTab('more');
                }}
                onOpenStats={() => {
                  setMoreSubTab('stats');
                  setActivePhoneTab('more');
                }}
                onOpenAsma={() => {
                  setMoreSubTab('asma');
                  setActivePhoneTab('more');
                }}
                onOpenAyahPage={(targetPage) => {
                  goToPage(targetPage, false);
                  setActivePhoneTab('mushaf');
                }}
                onOpenSettings={() => {
                  setMoreSubTab('settings');
                  setActivePhoneTab('more');
                }}
              />
            ) : activePhoneTab === 'library' ? (
              <div className="flex-1 flex flex-col overflow-hidden">
                <div className={`${phonePalette.surface} border-b border-[#C9A243]/25 px-2 py-2 grid grid-cols-4 gap-1 shrink-0`}>
                  {(
                    [
                      { id: 'radio', label: 'الإذاعة', icon: Radio },
                      { id: 'recitation', label: 'التسميع', icon: Mic },
                      { id: 'adhkar', label: 'الأذكار', icon: Sparkles },
                      { id: 'favorites', label: 'المفضلة', icon: Heart },
                    ] as const
                  ).map((sub) => {
                    const SubIcon = sub.icon;
                    return (
                      <button
                        key={sub.id}
                        type="button"
                        onClick={() => setLibrarySubTab(sub.id)}
                        className={`min-h-[36px] px-1.5 py-1.5 rounded-xl text-[10px] font-semibold inline-flex items-center justify-center gap-1 transition-colors whitespace-nowrap shrink-0 ${
                          librarySubTab === sub.id ? phonePalette.chipActive : phonePalette.chipIdle
                        }`}
                      >
                        <SubIcon className="w-3.5 h-3.5 shrink-0" />
                        <span>{sub.label}</span>
                      </button>
                    );
                  })}
                </div>
                {librarySubTab === 'radio' ? (
                  <RadioPhoneTab
                    cachedSurahs={cachedSurahs}
                    selectedStationId={selectedRadioStationId}
                    isPlayingLive={radioIsPlaying}
                    connState={radioConnState}
                    linkAttempt={radioLinkAttempt}
                    errorNote={radioErrorNote}
                    onSelectAndPlayStation={(station) => {
                      void playRadioStation(station, 0);
                    }}
                    onToggleLivePlay={() => {
                      void toggleQuickRadio();
                    }}
                    onRefreshLink={() => {
                      void playRadioStation(activeRadioStation, radioLinkAttempt % activeRadioStation.streamUrls.length);
                    }}
                    onPlayOfflineTrack={playOfflineCachedEntry}
                    onPauseAllAudio={pauseCompetingAudio}
                    palette={phonePalette}
                  />
                ) : librarySubTab === 'recitation' ? (
                  <RecitationPhoneTab
                    surahs={SAMPLE_SURAHS}
                    downloadedMushafPages={downloadedMushafPages}
                    palette={phonePalette}
                  />
                ) : librarySubTab === 'adhkar' ? (
                  <AdhkarPhoneTab
                    palette={phonePalette}
                    onDailyCountChange={setTodayAdhkarCount}
                  />
                ) : (
                  <FavoritesPhoneTab
                    palette={phonePalette}
                    favorites={favoriteAyahs}
                    defaultTafsirBookId={tafsirBookId}
                    onRemoveFavorite={removeFavoriteAyah}
                    onOpenInMushaf={(targetPage) => {
                      goToPage(targetPage, false);
                      setActivePhoneTab('mushaf');
                    }}
                    onBeforeSpeak={pauseCompetingAudio}
                  />
                )}
              </div>
            ) : activePhoneTab === 'more' ? (
              <div className="flex-1 flex flex-col overflow-hidden">
                {moreSubTab !== 'menu' && (
                  <div className={`${phonePalette.surface} border-b border-[#C9A243]/25 px-3 py-2 flex items-center justify-between gap-2 shrink-0`}>
                    <button
                      type="button"
                      onClick={() => setMoreSubTab(moreSubTab === 'storage' ? 'settings' : 'menu')}
                      className={`inline-flex items-center gap-1.5 px-2.5 py-1.5 rounded-xl text-xs font-bold hover:bg-black/5 dark:hover:bg-white/10 ${phonePalette.accent}`}
                    >
                      <ArrowRight className="w-4 h-4" />
                      <span>{moreSubTab === 'storage' ? 'الإعدادات' : 'المزيد'}</span>
                    </button>
                    <span className="text-xs font-bold truncate">
                      {moreSubTab === 'prayer'
                        ? 'أوقات الصلاة والقبلة'
                        : moreSubTab === 'calendar'
                        ? 'التقويم الهجري والمناسبات'
                        : moreSubTab === 'stats'
                        ? 'إحصائيات القراءة'
                        : moreSubTab === 'asma'
                        ? 'أسماء الله الحسنى'
                        : moreSubTab === 'wird-reminder'
                        ? 'تذكير الورد اليومي'
                        : moreSubTab === 'storage'
                        ? 'إدارة التخزين والذاكرة المؤقتة'
                        : 'الإعدادات وعن التطبيق'}
                    </span>
                  </div>
                )}

                {moreSubTab === 'menu' ? (
                  <MoreMenuHub
                    palette={phonePalette}
                    nextPrayerCountdown={prayerStatus.formattedCountdown}
                    khatmahPercent={khatmahSummary.progressPercent}
                    todayRemainingPages={khatmahSummary.todayRemaining}
                    wirdReminderSummary={
                      khatmahPlan.reminderEnabled
                        ? `مفعّل · ${formatTime12Ar(khatmahPlan.reminderTime)} · ${
                            khatmahPlan.reminderDays.length === 7
                              ? 'كل الأيام'
                              : `${khatmahPlan.reminderDays.length} أيام بالأسبوع`
                          }`
                        : 'متوقف · اضغط للتفعيل وتخصيص الرسالة والأيام'
                    }
                    onSelectSection={(sec) => setMoreSubTab(sec)}
                    onOpenAdhkarInLibrary={() => {
                      setLibrarySubTab('adhkar');
                      setActivePhoneTab('library');
                    }}
                    onOpenRecitationInLibrary={() => {
                      setLibrarySubTab('recitation');
                      setActivePhoneTab('library');
                    }}
                    onOpenFavoritesInLibrary={() => {
                      setLibrarySubTab('favorites');
                      setActivePhoneTab('library');
                    }}
                  />
                ) : moreSubTab === 'prayer' ? (
                  <PrayerPhoneTab
                    palette={phonePalette}
                    showNextPrayerNotif={showNextPrayerNotif}
                    onToggleNextPrayerNotif={handleToggleNextPrayerNotif}
                    onPrayerPrefsChange={() => {
                      const prefs = loadSavedPrayerPrefs();
                      setPrayerStatus(calculatePrayerStatus(prefs, prefs.dhuhrOffset, new Date()));
                      try {
                        const fRaw = localStorage.getItem(ADHAN_STORAGE_KEYS.FLASH_WITH_ADHAN);
                        const vRaw = localStorage.getItem(ADHAN_STORAGE_KEYS.VIBRATE_WITH_ADHAN);
                        if (fRaw !== null) setFlashWithAdhan(fRaw === 'true');
                        if (vRaw !== null) setVibrateWithAdhan(vRaw === 'true');
                      } catch {
                        // ignore
                      }
                    }}
                    onTriggerAdhanHeadsUp={(prayerName, timeText, muezzinName, audioUrl, mode) => {
                      triggerAdhanNow(prayerName, timeText, muezzinName, audioUrl, mode ?? 'in-app');
                    }}
                  />
                ) : moreSubTab === 'calendar' ? (
                  <HijriCalendarPhoneTab
                    palette={phonePalette}
                    onTriggerSampleNotice={() =>
                      setHeadsUpKhatmah({
                        title: 'تذكير التقويم الهجري والمناسبات',
                        body: 'تم تفعيل تنبيهات الأيام المباركة: صيام الإثنين والخميس والأيام البيض وفضل المناسبات الإسلامية.',
                        timeText: 'تنبيه نشط',
                      })
                    }
                  />
                ) : moreSubTab === 'stats' ? (
                  <ReadingStatsPhoneTab
                    palette={phonePalette}
                    currentPage={currentPage}
                    khatmahPercent={khatmahSummary.progressPercent}
                    suggestedDailyPages={khatmahSummary.suggestedDailyPages}
                    completedToday={khatmahSummary.completedToday}
                    onOpenMushaf={() => setActivePhoneTab('mushaf')}
                  />
                ) : moreSubTab === 'asma' ? (
                  <AsmaAlHusnaPhoneTab palette={phonePalette} />
                ) : moreSubTab === 'wird-reminder' ? (
                  <WirdReminderSettingsPhoneTab
                    palette={phonePalette}
                    enabled={khatmahPlan.reminderEnabled}
                    reminderTime={khatmahPlan.reminderTime}
                    reminderMessage={khatmahPlan.reminderMessage}
                    reminderDays={khatmahPlan.reminderDays}
                    suggestedDailyPages={khatmahSummary.suggestedDailyPages}
                    onToggleEnabled={(enabled) =>
                      setKhatmahPlan((prev) => ({ ...prev, reminderEnabled: enabled }))
                    }
                    onChangeTime={(reminderTime) =>
                      setKhatmahPlan((prev) => ({ ...prev, reminderTime }))
                    }
                    onChangeMessage={(reminderMessage) =>
                      setKhatmahPlan((prev) => ({ ...prev, reminderMessage }))
                    }
                    onChangeDays={(reminderDays) =>
                      setKhatmahPlan((prev) => ({ ...prev, reminderDays }))
                    }
                    onTestReminder={() => triggerKhatmahReminder(true)}
                  />
                ) : moreSubTab === 'storage' ? (
                  <StorageManagementPhoneTab
                    palette={phonePalette}
                    cachedSurahs={cachedSurahs}
                    mushafDownloadedCount={downloadedPagesCount}
                    onDeleteSurah={(key) =>
                      setCachedSurahs((prev) => prev.filter((item) => item.key !== key))
                    }
                    onDeleteAllSurahs={() => setCachedSurahs([])}
                    onDeleteFullMushaf={handleDeleteFullMushaf}
                    onClearAllCache={handleClearAllCache}
                    onBackToSettings={() => setMoreSubTab('settings')}
                  />
                ) : (
                  <div className="flex-1 flex flex-col overflow-hidden">
                    <SettingsPhoneTab
                      palette={phonePalette}
                      phoneTheme={phoneTheme}
                      onChangeTheme={setPhoneTheme}
                      colorTheme={colorTheme}
                      onChangeColorTheme={setColorTheme}
                      fontStyle={fontStyle}
                      onChangeFontStyle={setFontStyle}
                      islamicPatternEnabled={islamicPatternEnabled}
                      onToggleIslamicPattern={setIslamicPatternEnabled}
                      islamicPatternStyle={islamicPatternStyle}
                      onChangeIslamicPatternStyle={setIslamicPatternStyle}
                      autoNightMode={autoNightMode}
                      onToggleAutoNightMode={setAutoNightMode}
                      autoNightThreshold={autoNightThreshold}
                      onChangeAutoNightThreshold={setAutoNightThreshold}
                      ambientLux={ambientLux}
                      onChangeAmbientLux={setAmbientLux}
                      isAutoNightActive={isAutoNightActive}
                      zoomScale={zoomScale}
                      onChangeZoom={setZoomScale}
                      keepScreenOn={keepScreenOn}
                      onToggleKeepScreenOn={setKeepScreenOn}
                      hapticTurn={hapticTurn}
                      onToggleHapticTurn={setHapticTurn}
                      wifiOnly={wifiOnly}
                      onToggleWifiOnly={setWifiOnly}
                      autoCache={autoCache}
                      onToggleAutoCache={setAutoCache}
                      flipToSilence={flipToSilence}
                      onToggleFlipToSilence={setFlipToSilence}
                      flashWithAdhan={flashWithAdhan}
                      onToggleFlashWithAdhan={(val) => {
                        setFlashWithAdhan(val);
                        try {
                          localStorage.setItem(ADHAN_STORAGE_KEYS.FLASH_WITH_ADHAN, String(val));
                        } catch {
                          // ignore
                        }
                      }}
                      vibrateWithAdhan={vibrateWithAdhan}
                      onToggleVibrateWithAdhan={(val) => {
                        setVibrateWithAdhan(val);
                        try {
                          localStorage.setItem(ADHAN_STORAGE_KEYS.VIBRATE_WITH_ADHAN, String(val));
                        } catch {
                          // ignore
                        }
                      }}
                      shortAdhan={shortAdhan}
                      onToggleShortAdhan={setShortAdhan}
                      showNextPrayerNotif={showNextPrayerNotif}
                      onToggleNextPrayerNotif={handleToggleNextPrayerNotif}
                      mushafDownloadedCount={downloadedPagesCount}
                      mushafDownloading={mushafDownloading}
                      mushafDownloadProgress={mushafDownloadProgress}
                      onDownloadFullMushaf={handleDownloadFullMushaf}
                      onDeleteFullMushaf={handleDeleteFullMushaf}
                      cachedAudioCount={cachedSurahs.length}
                      totalStorageMb={totalStorageMb}
                      onOpenStorageManagement={() => setMoreSubTab('storage')}
                      onClearAllAudio={() => setCachedSurahs([])}
                      onOpenDeveloperInfo={() => setShowDeveloperModal(true)}
                    />
                    {(onOpenCode || onOpenRoadmap) && (
                      <div className={`${phonePalette.surface} border-t border-black/10 px-3.5 py-2 flex items-center justify-center gap-3 text-[11px]`}>
                        {onOpenCode && (
                          <button
                            type="button"
                            onClick={onOpenCode}
                            className={`font-semibold hover:underline ${phonePalette.accent}`}
                          >
                            عرض كود مشروع أندرويد
                          </button>
                        )}
                        {onOpenRoadmap && (
                          <button
                            type="button"
                            onClick={onOpenRoadmap}
                            className={`font-semibold hover:underline ${phonePalette.muted}`}
                          >
                            خارطة المراحل
                          </button>
                        )}
                      </div>
                    )}
                  </div>
                )}
              </div>
            ) : (
              <>
                {/* الشريط العلوي داخل المصحف */}
                {!isFullScreen && (
                  <div className={`${phonePalette.surface} border-b border-black/10 px-3.5 pt-3 pb-2`}>
                    <div className="flex items-center justify-between gap-2">
                      <div className="min-w-0">
                        <div className="flex items-center gap-1.5">
                          <span className="text-sm font-bold truncate">
                            سورة {pageData.primarySurahNameAr} · صفحة {currentPage}
                          </span>
                          {autoNightMode && (
                            <span
                              title="القراءة الليلية التلقائية"
                              className={`inline-flex items-center gap-0.5 px-1.5 py-0.5 rounded text-[9px] font-semibold ${
                                isAutoNightActive
                                  ? 'bg-amber-500/20 text-amber-400'
                                  : 'bg-black/5 dark:bg-white/10'
                              }`}
                            >
                              <MoonStar className="w-2.5 h-2.5" />
                              <span>{ambientLux}lx</span>
                            </span>
                          )}
                        </div>
                        <div className="flex items-center gap-2 flex-wrap">
                          <span className={`text-[11px] tabular-nums ${phonePalette.muted}`}>
                            آخر موضع: {savedSurahEntry.nameAr} · ص {savedPosition.page}
                          </span>
                          {currentPage !== savedPosition.page && (
                            <button
                              type="button"
                              onClick={() => goToPage(savedPosition.page, false)}
                              className={`text-[11px] font-semibold underline ${phonePalette.accent}`}
                            >
                              العودة لمكاني
                            </button>
                          )}
                        </div>
                      </div>
                      <div className="flex items-center gap-1 shrink-0">
                        <button
                          type="button"
                          onClick={() => setShowIndexSheet(true)}
                          aria-label="فهرس السور"
                          title="فهرس السور"
                          className="p-1.5 rounded-lg hover:bg-black/5"
                        >
                          <List className="w-4 h-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setZoomScale(1.0);
                            setPanOffset({ x: 0, y: 0 });
                          }}
                          aria-label="صفحة كاملة"
                          title="عرض صفحة كاملة متناسقة"
                          className={`px-2 py-1 rounded-lg text-[10px] font-bold transition-colors ${
                            Math.abs(zoomScale - 1) < 0.04
                              ? 'bg-amber-600/15 text-amber-800 dark:text-amber-300'
                              : 'hover:bg-black/5 text-slate-600 dark:text-slate-300'
                          }`}
                        >
                          صفحة كاملة
                        </button>
                        <button
                          type="button"
                          onClick={() => setZoomScale((z) => Math.max(0.85, z - 0.15))}
                          aria-label="تصغير الكلام"
                          title="تصغير الكلام"
                          className="p-1.5 rounded-lg hover:bg-black/5"
                        >
                          <ZoomOut className="w-4 h-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setZoomScale((z) => Math.min(2.4, z + 0.15))}
                          aria-label="تكبير الكلام"
                          title="تكبير الكلام"
                          className="p-1.5 rounded-lg hover:bg-black/5"
                        >
                          <ZoomIn className="w-4 h-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setIsFullScreen(true)}
                          aria-label="ملء الشاشة"
                          title="وضع ملء الشاشة"
                          className="p-1.5 rounded-lg hover:bg-black/5 text-amber-600 dark:text-amber-400 font-bold"
                        >
                          <Maximize2 className="w-4 h-4" />
                        </button>
                      </div>
                    </div>

                    {/* شريط تقدم ختمة القرآن الكريم الحالية + الورد اليومي */}
                    <button
                      type="button"
                      onClick={() => setShowKhatmahSheet(true)}
                      className="mt-1.5 w-full flex items-center gap-2 text-[10px] rounded-lg px-1.5 py-1 hover:bg-black/5 dark:hover:bg-white/5 transition-colors text-right"
                    >
                      <CalendarDays className={`w-3.5 h-3.5 shrink-0 ${phonePalette.accent}`} />
                      <span className={phonePalette.muted}>
                        الختمة {khatmahSummary.progressPercent}%
                      </span>
                      <div className="flex-1 h-1.5 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden">
                        <div
                          className={`h-full ${phonePalette.primaryBg} transition-all`}
                          style={{ width: `${Math.max(2, khatmahSummary.progressPercent)}%` }}
                        />
                      </div>
                      <span className={`font-semibold tabular-nums shrink-0 ${phonePalette.accent}`}>
                        {khatmahSummary.todayRemaining === 0
                          ? 'ورد اليوم ✓'
                          : `ورد اليوم: ${khatmahSummary.todayRemaining} ص`}
                      </span>
                    </button>

                    {downloadedPagesCount < 604 && (
                      <div className="mt-2 flex items-center justify-between gap-2 rounded-lg bg-teal-700/10 px-2.5 py-1.5 text-[11px]">
                        <span>
                          {mushafDownloading
                            ? `جاري تنزيل المصحف (${mushafDownloadProgress}%)...`
                            : 'نزّل المصحف الكامل (٦٠٤ صفحة) بالرسم العثماني'}
                        </span>
                        {!mushafDownloading && (
                          <button
                            type="button"
                            onClick={handleDownloadFullMushaf}
                            className={`font-bold underline shrink-0 ${phonePalette.accent}`}
                          >
                            تنزيل الآن
                          </button>
                        )}
                      </div>
                    )}
                  </div>
                )}

                {isFullScreen && (
                  <div className={`${phonePalette.surface} border-b border-[#C9A243]/30 px-2 sm:px-3 py-1.5 flex items-center justify-between gap-1.5 shrink-0 z-30 shadow-xs`}>
                    <button
                      type="button"
                      onClick={() => setIsFullScreen(false)}
                      className="inline-flex items-center gap-1 px-2 py-1 rounded-xl bg-black/5 dark:bg-white/10 text-xs font-bold shrink-0 hover:bg-black/10 dark:hover:bg-white/20 transition-colors"
                      title="تصغير الشاشة والعودة"
                    >
                      <Minimize2 className="w-3.5 h-3.5" />
                      <span>تصغير</span>
                    </button>

                    <div className="flex items-center gap-1 bg-black/5 dark:bg-white/10 px-1.5 py-0.5 rounded-xl text-xs min-w-0 overflow-x-auto">
                      <button
                        type="button"
                        onClick={() => setShowIndexSheet(true)}
                        className="inline-flex items-center gap-1 px-1.5 py-1 rounded-lg bg-amber-500/10 hover:bg-amber-500/20 text-[11px] font-bold text-amber-800 dark:text-amber-300 shrink-0"
                        title="تغيير السورة"
                      >
                        <List className="w-3.5 h-3.5 text-amber-600 dark:text-amber-400 shrink-0" />
                        <span className="truncate max-w-[78px]">سورة {pageData.primarySurahNameAr}</span>
                        <ChevronDown className="w-3 h-3 opacity-75 shrink-0" />
                      </button>
                      <button
                        type="button"
                        onClick={() => setShowQarisSheet(true)}
                        className="inline-flex items-center gap-1 px-1.5 py-1 rounded-lg bg-teal-500/10 hover:bg-teal-500/20 text-[11px] font-semibold text-teal-800 dark:text-teal-300 shrink-0"
                        title="تغيير الشيخ"
                      >
                        <Mic className="w-3.5 h-3.5 text-teal-600 dark:text-teal-400 shrink-0" />
                        <span className="truncate max-w-[72px]">{currentQari.name}</span>
                        <ChevronDown className="w-3 h-3 opacity-75 shrink-0" />
                      </button>
                      <button
                        type="button"
                        onClick={() => void handlePlayToggle()}
                        className={`w-6 h-6 rounded-full ${phonePalette.primaryBg} text-white flex items-center justify-center shrink-0 hover:opacity-90 shadow-xs`}
                        aria-label="تشغيل / إيقاف"
                        title={isPlaying ? 'إيقاف التلاوة' : 'تشغيل التلاوة'}
                      >
                        {isPlaying ? <Pause className="w-3 h-3" /> : <Play className="w-3 h-3" />}
                      </button>
                    </div>

                    <div className="flex items-center gap-0.5 shrink-0">
                      <button
                        type="button"
                        onClick={() => {
                          setZoomScale(1.0);
                          setPanOffset({ x: 0, y: 0 });
                        }}
                        title="عرض صفحة كاملة"
                        className={`px-1.5 py-1 rounded-lg text-[10px] font-bold transition-colors ${
                          Math.abs(zoomScale - 1) < 0.04
                            ? 'bg-amber-600/20 text-amber-800 dark:text-amber-300'
                            : 'hover:bg-black/5 dark:hover:bg-white/10'
                        }`}
                      >
                        صفحة كاملة
                      </button>
                      <button
                        type="button"
                        onClick={() => setZoomScale((z) => Math.min(2.4, z + 0.15))}
                        title="تكبير الكلام"
                        className="p-1 rounded-lg hover:bg-black/5 dark:hover:bg-white/10"
                      >
                        <ZoomIn className="w-3.5 h-3.5" />
                      </button>
                      <button
                        type="button"
                        onClick={() => setZoomScale((z) => Math.max(0.85, z - 0.15))}
                        title="تصغير الكلام"
                        className="p-1 rounded-lg hover:bg-black/5 dark:hover:bg-white/10"
                      >
                        <ZoomOut className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                )}

                {/* صفحة المصحف الورقية بطي الورقة ثلاثي الأبعاد كالمصحف الحقيقي مع تكبير الخط التلقائي داخل الحيز */}
                {(() => {
                  const peekingPageNum =
                    foldTurnTarget?.page ??
                    (swipeDragX > 2
                      ? Math.min(604, currentPage + 1)
                      : swipeDragX < -2
                      ? Math.max(1, currentPage - 1)
                      : null);
                  const peekingPageData =
                    peekingPageNum && peekingPageNum !== currentPage
                      ? downloadedMushafPages[peekingPageNum] ?? getFallbackPage(peekingPageNum)
                      : null;
                  const foldProgress = Math.max(-1, Math.min(1, swipeDragX / 270));
                  const absFold = Math.abs(foldProgress);
                  const foldAngleDeg =
                    swipeDragX >= 0 ? Math.min(108, foldProgress * 108) : Math.max(-108, foldProgress * 108);

                  return (
                    <div
                      ref={mushafViewportRef}
                      style={{ perspective: '1300px' }}
                      className="relative flex-1 overflow-hidden p-2 select-none touch-pan-y"
                      onPointerDown={handlePointerDown}
                      onPointerMove={handlePointerMove}
                      onPointerUp={handlePointerUp}
                      onPointerCancel={handlePointerUp}
                      onDoubleClick={() => {
                        if (zoomScale > 1.05) {
                          setZoomScale(1.0);
                          setPanOffset({ x: 0, y: 0 });
                        } else {
                          setZoomScale(1.35);
                        }
                      }}
                    >

                      {/* الورقة التالية/السابقة مستقرة أسفل الورقة المطوية */}
                      {peekingPageData && (
                        <div
                          className={`pointer-events-none absolute inset-2 rounded-xl border-2 border-amber-700/45 p-1 flex flex-col ${phonePalette.surface}`}
                        >
                          <div className="relative h-full rounded-lg border border-amber-700/25 px-3 py-2 flex flex-col overflow-hidden">
                            <div className="flex items-center justify-between text-[10px] pb-1.5 border-b border-amber-700/20">
                              <span className={`font-bold ${phonePalette.accent}`}>
                                سُورَةُ {peekingPageData.primarySurahNameAr}
                              </span>
                              <span className={phonePalette.muted}>
                                الجزء {peekingPageData.juz} · صفحة {peekingPageData.pageNumber}
                              </span>
                            </div>
                            <div className="flex-1 overflow-hidden py-2">
                              {peekingPageData.ayahs.length > 0 ? (
                                <p className={`${fontClass} text-justify leading-[2.1] text-[17px]`}>
                                  {peekingPageData.ayahs.slice(0, 7).map((a) => (
                                    <span key={`${a.surahNumber}_${a.numberInSurah}`}>
                                      {renderAyahWithLafzAlJalalah(stripLeadingBismillah(a.surahNumber, a.numberInSurah, a.textUthmani))}{' '}
                                      <span className="text-amber-700 dark:text-amber-400 font-bold text-sm">
                                        ﴿{a.numberInSurah}﴾
                                      </span>{' '}
                                    </span>
                                  ))}
                                </p>
                              ) : (
                                <div className="h-full flex items-center justify-center text-xs font-semibold">
                                  صفحة {peekingPageData.pageNumber} — سورة {peekingPageData.primarySurahNameAr}
                                </div>
                              )}
                            </div>
                            {/* ظل طي الصفحة الساقط على الورقة السفلية */}
                            <div
                              style={{ opacity: Math.max(0, 0.36 * (1 - absFold * 0.7)) }}
                              className="absolute inset-0 bg-gradient-to-r from-black/35 via-black/10 to-transparent pointer-events-none"
                            />
                          </div>
                        </div>
                      )}

                      {/* الورقة الحالية تطوى حول كعب المصحف كالكتاب الحقيقي مع بقاء الحيز داخل الشاشة دون خروج */}
                      <div
                        style={{
                          transformStyle: 'preserve-3d',
                          transform: `translate3d(${swipeDragX * 0.08}px, 0, 0) rotateY(${foldAngleDeg}deg)`,
                          transformOrigin: swipeDragX >= 0 ? 'right center' : 'left center',
                          opacity: absFold > 0.88 ? Math.max(0.1, 1 - (absFold - 0.88) * 7) : 1,
                          borderColor:
                            islamicPatternEnabled && islamicPatternStyle !== 'none'
                              ? activeColor.borderHex
                              : undefined,
                          boxShadow:
                            absFold > 0.03
                              ? `${swipeDragX >= 0 ? '-14px' : '14px'} 6px 26px rgba(0, 0, 0, ${
                                  0.18 + absFold * 0.18
                                })`
                              : undefined,
                        }}
                        className={`relative z-10 h-full max-h-full rounded-xl ${
                          islamicPatternEnabled && islamicPatternStyle !== 'none'
                            ? 'border-2'
                            : 'border border-amber-700/35'
                        } p-1 flex flex-col ${
                          isSwipingOrPanning
                            ? 'transition-none'
                            : 'transition-all duration-200 ease-out'
                        } ${phonePalette.surface}`}
                      >
                        <div className="relative h-full rounded-lg border border-amber-700/25 px-3 py-1.5 flex flex-col overflow-hidden">
                          <MushafIslamicOrnament
                            enabled={islamicPatternEnabled}
                            style={islamicPatternStyle}
                            borderHex={activeColor.borderHex}
                          />
                          {/* لمعة وظل ثني الورقة أثناء الطي */}
                          {absFold > 0.02 && (
                            <div
                              style={{ opacity: Math.min(0.65, absFold * 0.8) }}
                              className={`pointer-events-none absolute inset-0 z-20 ${
                                swipeDragX >= 0
                                  ? 'bg-gradient-to-l from-black/15 via-white/25 to-black/15'
                                  : 'bg-gradient-to-r from-black/15 via-white/25 to-black/15'
                              }`}
                            />
                          )}

                          {/* رأس الصفحة العثمانية */}
                          <div className="flex items-center justify-between text-[11px] pb-1 border-b border-amber-700/20 shrink-0 gap-1.5">
                            <span className={`font-bold truncate ${phonePalette.accent}`}>
                              سُورَةُ {pageData.primarySurahNameAr}
                            </span>
                            {isPlaying && playingSurahNumber && playingAyahNumber ? (
                              <button
                                type="button"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  const el = document.getElementById(`ayah_${playingSurahNumber}_${playingAyahNumber}`);
                                  el?.scrollIntoView({ behavior: 'smooth', block: 'center' });
                                }}
                                className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-amber-500/20 border border-amber-600/40 text-amber-900 dark:text-amber-200 text-[10px] font-bold shrink-0 animate-pulse"
                              >
                                <Volume2 className="w-3 h-3" />
                                <span>يُتلى ﴿{playingAyahNumber}﴾</span>
                              </button>
                            ) : (
                              <span className={`${phonePalette.muted} shrink-0`}>
                                الجزء {pageData.juz} · الحزب {pageData.hizb}
                              </span>
                            )}
                          </div>

                          {/* متن المصحف المتصل — تكبير الخط ينساب للأسفل دون الخروج خارج الحيز */}
                          <div className="flex-1 overflow-y-auto py-1.5 space-y-2 px-0.5">
                            {pageData.ayahs.length === 0 ? (
                              <div className="h-full flex flex-col items-center justify-center text-center px-3 space-y-2.5">
                                <div className="text-xs font-bold">
                                  صفحة {currentPage} — سورة {pageData.primarySurahNameAr}
                                </div>
                                <p className={`text-[11px] leading-5 ${phonePalette.muted}`}>
                                  جاري الاتصال لتحميل آيات الصفحة أو يمكنك تنزيل المصحف كاملاً للقراءة بدون إنترنت.
                                </p>
                                <button
                                  type="button"
                                  disabled={mushafDownloading}
                                  onClick={(e) => {
                                    e.stopPropagation();
                                    void handleDownloadFullMushaf();
                                  }}
                                  className="px-3 py-1.5 rounded-lg bg-teal-700 text-white text-xs font-medium inline-flex items-center gap-1.5"
                                >
                                  <CloudDownload className="w-3.5 h-3.5" />
                                  <span>تنزيل المصحف الكامل</span>
                                </button>
                              </div>
                            ) : (
                              groupedPageSurahs.map((group) => {
                                const startsAtOne = group.ayahs[0]?.numberInSurah === 1;
                                return (
                                  <div key={group.surahNumber} className="space-y-2">
                                    {startsAtOne && (
                                      <>
                                        <div className="text-center py-1.5 px-2 rounded-md bg-amber-700/10 border border-amber-700/35 text-xs font-bold font-quran">
                                          سُورَةُ {group.surahNameAr} ({group.revelationTypeAr})
                                        </div>
                                        {group.surahNumber !== 1 && group.surahNumber !== 9 && (
                                          <div className={`${fontClass} text-center text-sm font-semibold`}>
                                            بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ
                                          </div>
                                        )}
                                      </>
                                    )}
                                    <p
                                      className={`${fontClass} text-justify`}
                                      style={{
                                        fontSize: `${Math.round(
                                          (isFullScreen ? 15.5 : 14.8) *
                                            Math.min(2.4, Math.max(0.85, zoomScale))
                                        )}px`,
                                        lineHeight: `${(
                                          1.88 * Math.min(1.25, Math.max(0.92, zoomScale * 0.95))
                                        ).toFixed(2)}`,
                                      }}
                                    >
                                      {group.ayahs.map((ayah) => {
                                        const isSaved =
                                          savedPosition.surah === ayah.surahNumber &&
                                          savedPosition.ayah === ayah.numberInSurah;
                                        const isCurrentlyRecited =
                                          isPlaying &&
                                          playingSurahNumber === ayah.surahNumber &&
                                          playingAyahNumber === ayah.numberInSurah;
                                        const cleanText = stripLeadingBismillah(
                                          ayah.surahNumber,
                                          ayah.numberInSurah,
                                          ayah.textUthmani
                                        );
                                        return (
                                          <span
                                            key={`${ayah.surahNumber}_${ayah.numberInSurah}`}
                                            id={`ayah_${ayah.surahNumber}_${ayah.numberInSurah}`}
                                            onClick={(e) => {
                                              e.stopPropagation();
                                              setSavedPosition({
                                                surah: ayah.surahNumber,
                                                ayah: ayah.numberInSurah,
                                                page: ayah.page,
                                              });
                                              setTafsirAyah(ayah);
                                            }}
                                            className={`cursor-pointer transition-all duration-200 inline [box-decoration-break:clone] [-webkit-box-decoration-break:clone] ${
                                              isCurrentlyRecited
                                                ? 'bg-gradient-to-l from-amber-300/80 via-yellow-200/85 to-amber-300/80 dark:from-amber-500/45 dark:via-amber-400/40 dark:to-amber-500/45 text-slate-950 dark:text-amber-50 border-b-2 border-amber-600 dark:border-amber-300 rounded-md px-1.5 py-0.5 shadow-[0_0_12px_rgba(245,158,11,0.35)] font-semibold'
                                                : isSaved
                                                ? 'bg-teal-600/20 rounded px-0.5'
                                                : 'rounded px-0.5 hover:bg-amber-500/10'
                                            }`}
                                          >
                                            {renderAyahWithLafzAlJalalah(cleanText)}{' '}
                                            <span
                                              className={`font-bold inline-block select-none transition-colors ${
                                                isCurrentlyRecited
                                                  ? 'bg-amber-600 text-white dark:bg-amber-400 dark:text-slate-950 px-1.5 rounded-full text-xs shadow-xs mx-0.5'
                                                  : 'text-amber-700 dark:text-amber-400 text-sm'
                                              }`}
                                            >
                                              ﴿{ayah.numberInSurah}﴾
                                            </span>{' '}
                                          </span>
                                        );
                                      })}
                                    </p>
                                  </div>
                                );
                              })
                            )}
                          </div>

                          {/* ذيل الصفحة: التنقل بين الصفحات بطي الورقة وحفظ الموضع */}
                          <div className="pt-1 border-t border-amber-700/20 flex items-center justify-between text-[11px] shrink-0">
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                foldFlipToPage(currentPage - 1);
                              }}
                              disabled={currentPage <= 1}
                              className="inline-flex items-center gap-0.5 disabled:opacity-35"
                            >
                              <ChevronRight className="w-3.5 h-3.5" />
                              <span>السابقة</span>
                            </button>

                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                setShowPageAyahsSheet(true);
                              }}
                              className="font-bold text-amber-800 dark:text-amber-400 font-code tabular-nums"
                            >
                              ﴿ {currentPage} / 604 ﴾
                            </button>

                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                foldFlipToPage(currentPage + 1);
                              }}
                              disabled={currentPage >= 604}
                              className="inline-flex items-center gap-0.5 disabled:opacity-35"
                            >
                              <span>التالية</span>
                              <ChevronLeft className="w-3.5 h-3.5" />
                            </button>
                          </div>
                        </div>
                      </div>
                    </div>
                  );
                })()}

                {/* شريط القارئ والصوت */}
                {!isFullScreen && (
                  <div className={`${phonePalette.surface} border-t border-black/10 px-3.5 py-2`}>
                    {audioNote && (
                      <div className={`text-[10px] mb-1 truncate ${phonePalette.accent}`}>{audioNote}</div>
                    )}
                    <div className="flex items-center justify-between gap-2">
                      <button
                        type="button"
                        onClick={() => setShowQarisSheet(true)}
                        className="min-w-0 text-right flex items-center gap-2"
                      >
                        <User className={`w-4 h-4 shrink-0 ${phonePalette.accent}`} />
                        <div className="min-w-0">
                          <div className="text-xs font-semibold truncate">{currentQari.name}</div>
                          <div className={`text-[10px] truncate ${phonePalette.muted}`}>
                            {currentQari.riwayah} · اضغط لاختيار وتنزيل الشيوخ
                          </div>
                        </div>
                      </button>
                      <div className="flex items-center gap-1 shrink-0">
                        <button
                          type="button"
                          onClick={() => setShowRepeatModal(true)}
                          aria-label="التكرار والتشغيل التلقائي"
                          className={`p-1.5 rounded-lg hover:bg-black/5 ${repeatMode !== 'off' || !autoPlayNext ? 'text-teal-600 dark:text-teal-400 font-bold' : ''}`}
                        >
                          <Repeat className="w-4 h-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setShowOfflineDrawer(true)}
                          aria-label="الملفات المحملة"
                          className="p-1.5 rounded-lg hover:bg-black/5"
                        >
                          <FolderKanban className="w-4 h-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() =>
                            cacheSurahForQari(
                              currentQari,
                              pageData.primarySurahNumber,
                              pageData.primarySurahNameAr
                            )
                          }
                          aria-label="تحميل السورة"
                          className="p-1.5 rounded-lg hover:bg-black/5"
                        >
                          {isCurrentCached ? (
                            <CloudDownload className={`w-4 h-4 ${phonePalette.accent}`} />
                          ) : (
                            <CloudOff className="w-4 h-4" />
                          )}
                        </button>
                        <button
                          type="button"
                          onClick={handlePlayToggle}
                          aria-label="تشغيل أو إيقاف"
                          className={`w-8 h-8 rounded-full ${phonePalette.primaryBg} text-white flex items-center justify-center hover:opacity-90 transition-opacity`}
                        >
                          {isPlaying ? <Pause className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5" />}
                        </button>
                      </div>
                    </div>
                  </div>
                )}
              </>
            )}

            {/* شريط التنقل السفلي الثابت يملأ واجهة الموبايل بالكامل */}
            {!isFullScreen && (
              <nav className={`${phonePalette.surface} border-t border-[#C9A243]/30 w-full shrink-0 pb-[env(safe-area-inset-bottom)]`}>
                <div className="max-w-2xl mx-auto grid grid-cols-4 h-14 px-1">
                  {(
                    [
                      { id: 'home', label: 'الرئيسية', icon: Home },
                      { id: 'mushaf', label: 'المصحف', icon: BookOpen },
                      { id: 'library', label: 'المكتبة', icon: Library },
                      { id: 'more', label: 'المزيد', icon: LayoutGrid },
                    ] as const
                  ).map((tab) => {
                    const IconComp = tab.icon;
                    const active = activePhoneTab === tab.id;
                    return (
                      <button
                        key={tab.id}
                        type="button"
                        onClick={() => {
                          if (tab.id === 'more' && activePhoneTab === 'more') {
                            setMoreSubTab('menu');
                          }
                          setActivePhoneTab(tab.id);
                        }}
                        className={`min-h-[44px] flex flex-col items-center justify-center gap-0.5 text-[11px] font-semibold transition-colors ${
                          active ? phonePalette.accent : phonePalette.muted
                        }`}
                      >
                        <IconComp className="w-[18px] h-[18px]" />
                        <span className="whitespace-nowrap">{tab.label}</span>
                      </button>
                    );
                  })}
                </div>
              </nav>
            )}

            {/* فهرس المصحف المنظم (السور ١١٤ · الأجزاء ٣٠ · العلامات · قفز سريع بالصفحة) */}
            {showIndexSheet && (
              <div className="absolute inset-x-0 bottom-0 z-40 rounded-t-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border-t border-slate-200 dark:border-slate-700 p-4 shadow-xl max-h-[82%] flex flex-col space-y-2.5">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-bold">فهرس المصحف الشريف</span>
                  <button
                    type="button"
                    onClick={() => setShowIndexSheet(false)}
                    className="p-1 rounded-md hover:bg-slate-100 dark:hover:bg-slate-800"
                  >
                    <X className="w-4 h-4" />
                  </button>
                </div>

                {/* انتقال سريع برقم الصفحة */}
                <form
                  onSubmit={(e) => {
                    e.preventDefault();
                    const p = parseInt(jumpPageInput, 10);
                    if (!Number.isNaN(p) && p >= 1 && p <= 604) {
                      goToPage(p);
                      setJumpPageInput('');
                      setShowIndexSheet(false);
                    }
                  }}
                  className="flex items-center gap-1.5"
                >
                  <input
                    type="number"
                    min={1}
                    max={604}
                    value={jumpPageInput}
                    onChange={(e) => setJumpPageInput(e.target.value)}
                    placeholder="انتقل لصفحة (١ - ٦٠٤)"
                    className="flex-1 px-2.5 py-1.5 text-xs rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 tabular-nums"
                  />
                  <button
                    type="submit"
                    className="px-3 py-1.5 rounded-lg bg-teal-700 text-white text-xs font-semibold hover:bg-teal-800"
                  >
                    انتقال
                  </button>
                </form>

                {/* تبويبات الفهرس الثلاثة */}
                <div className="grid grid-cols-3 gap-1 p-1 rounded-xl bg-slate-100 dark:bg-slate-800">
                  {(
                    [
                      { id: 'surahs', label: 'السور (١١٤)' },
                      { id: 'juz', label: 'الأجزاء (٣٠)' },
                      { id: 'bookmarks', label: `العلامات (${bookmarks.length})` },
                    ] as const
                  ).map((it) => (
                    <button
                      key={it.id}
                      type="button"
                      onClick={() => setIndexTab(it.id)}
                      className={`py-1.5 px-1 rounded-lg text-[11px] font-semibold transition-colors ${
                        indexTab === it.id
                          ? 'bg-white dark:bg-slate-900 text-teal-700 dark:text-teal-400 shadow-sm'
                          : 'text-slate-600 dark:text-slate-300'
                      }`}
                    >
                      {it.label}
                    </button>
                  ))}
                </div>

                {indexTab === 'surahs' && (
                  <>
                    <div className="relative">
                      <Search className="w-3.5 h-3.5 text-slate-400 absolute right-2.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                      <input
                        type="text"
                        value={indexSearch}
                        onChange={(e) => setIndexSearch(e.target.value)}
                        placeholder="ابحث باسم السورة أو رقمها..."
                        className="w-full pr-8 pl-3 py-1.5 text-xs rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800"
                      />
                    </div>
                    <div className="overflow-y-auto space-y-1.5">
                      {FULL_SURAH_DIRECTORY.filter((item) => {
                        const q = indexSearch.trim();
                        if (!q) return true;
                        return item.nameAr.includes(q) || String(item.number) === q;
                      }).map((item) => (
                        <button
                          key={item.number}
                          type="button"
                          onClick={() => {
                            goToPage(item.startPage);
                            setShowIndexSheet(false);
                          }}
                          className="w-full text-right flex items-center justify-between px-3 py-2 rounded-lg border border-slate-200 dark:border-slate-800 text-xs hover:bg-slate-50 dark:hover:bg-slate-800"
                        >
                          <span>
                            {item.number}. سورة {item.nameAr}{' '}
                            <span className="text-[10px] text-slate-500">({item.typeAr})</span>
                          </span>
                          <span className="font-code tabular-nums text-teal-700 dark:text-teal-400">
                            ص {item.startPage}
                          </span>
                        </button>
                      ))}
                    </div>
                  </>
                )}

                {indexTab === 'juz' && (
                  <div className="overflow-y-auto grid grid-cols-2 gap-1.5">
                    {[1, 22, 42, 62, 82, 102, 121, 142, 162, 182, 201, 222, 242, 262, 282, 302, 322, 342, 362, 382, 402, 422, 442, 462, 482, 502, 522, 542, 562, 582].map(
                      (startPage, idx) => (
                        <button
                          key={idx + 1}
                          type="button"
                          onClick={() => {
                            goToPage(startPage);
                            setShowIndexSheet(false);
                          }}
                          className="flex items-center justify-between px-3 py-2.5 rounded-lg border border-slate-200 dark:border-slate-800 text-xs hover:bg-slate-50 dark:hover:bg-slate-800"
                        >
                          <span className="font-semibold">الجزء {idx + 1}</span>
                          <span className="font-code tabular-nums text-teal-700 dark:text-teal-400">
                            ص {startPage}
                          </span>
                        </button>
                      )
                    )}
                  </div>
                )}

                {indexTab === 'bookmarks' && (
                  <div className="overflow-y-auto space-y-1.5">
                    {bookmarks.length === 0 ? (
                      <p className="text-xs text-slate-500 py-6 text-center">
                        لا توجد علامات محفوظة بعد — اضغط رقم الصفحة أسفل المصحف لإضافة علامة.
                      </p>
                    ) : (
                      bookmarks.map((bm) => (
                        <div
                          key={bm.id}
                          className="flex items-center justify-between px-3 py-2 rounded-lg border border-slate-200 dark:border-slate-800 text-xs"
                        >
                          <button
                            type="button"
                            onClick={() => {
                              goToPage(bm.page, false);
                              setShowIndexSheet(false);
                            }}
                            className="text-right flex-1 min-w-0"
                          >
                            <div className="font-semibold">
                              سورة {bm.surahName} · آية {bm.ayah}
                            </div>
                            <div className="text-[10px] text-slate-500 tabular-nums">
                              صفحة {bm.page}
                            </div>
                          </button>
                          <button
                            type="button"
                            onClick={() =>
                              setBookmarks((prev) => prev.filter((b) => b.id !== bm.id))
                            }
                            aria-label="حذف العلامة"
                            className="p-1.5 text-red-600 hover:bg-red-50 dark:hover:bg-red-950/30 rounded-md"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      ))
                    )}
                  </div>
                )}
              </div>
            )}

            {/* مكتبة الشيوخ الـ ٢٣ وتنزيلهم */}
            {showQarisSheet && (
              <div className="absolute inset-x-0 bottom-0 z-40 rounded-t-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border-t border-slate-200 dark:border-slate-700 p-4 shadow-xl max-h-[82%] flex flex-col space-y-2.5">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-bold">مكتبة الشيوخ والقراء ({QARIS.length})</span>
                  <button
                    type="button"
                    onClick={() => setShowQarisSheet(false)}
                    className="p-1 rounded-md hover:bg-slate-100 dark:hover:bg-slate-800"
                  >
                    <X className="w-4 h-4" />
                  </button>
                </div>
                <input
                  type="text"
                  value={qariSearch}
                  onChange={(e) => setQariSearch(e.target.value)}
                  placeholder="ابحث باسم الشيخ..."
                  className="w-full px-3 py-1.5 text-xs rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800"
                />
                <div className="flex items-center gap-1 overflow-x-auto pb-1">
                  {(
                    ['all', 'حفص عن عاصم', 'ورش عن نافع', 'قالون عن نافع', 'شعبة عن عاصم', 'الدوري عن أبي عمرو'] as const
                  ).map((rw) => (
                    <button
                      key={rw}
                      type="button"
                      onClick={() => setRiwayahFilter(rw)}
                      className={`px-2 py-1 rounded text-[10px] whitespace-nowrap shrink-0 ${
                        riwayahFilter === rw
                          ? 'bg-teal-700 text-white'
                          : 'bg-slate-100 dark:bg-slate-800'
                      }`}
                    >
                      {rw === 'all' ? 'الكل' : rw}
                    </button>
                  ))}
                </div>
                <div className="overflow-y-auto space-y-1.5">
                  {filteredQaris.map((q) => (
                    <div
                      key={q.id}
                      className={`flex items-center justify-between gap-2 p-2.5 rounded-lg border text-xs ${
                        q.id === selectedQariId
                          ? 'border-teal-600 bg-teal-50/60 dark:bg-teal-950/30'
                          : 'border-slate-200 dark:border-slate-800'
                      }`}
                    >
                      <button
                        type="button"
                        onClick={() => {
                          setSelectedQariId(q.id);
                          setShowQarisSheet(false);
                        }}
                        className="text-right flex-1 min-w-0"
                      >
                        <div className="font-semibold truncate">{q.name}</div>
                        <div className="text-[10px] text-slate-500">
                          {q.riwayah} · {q.country}
                        </div>
                      </button>
                      <button
                        type="button"
                        onClick={() => batchDownloadQariSurahs(q)}
                        className="px-2 py-1 rounded border border-teal-700/40 text-teal-700 dark:text-teal-400 text-[10px] shrink-0"
                      >
                        تنزيل
                      </button>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* خيارات آيات الصفحة الحالية (تفسير وحفظ موضع) */}
            {showPageAyahsSheet && (
              <div className="absolute inset-x-0 bottom-0 z-30 rounded-t-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border-t border-slate-200 dark:border-slate-700 p-4 shadow-xl max-h-[65%] flex flex-col">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-xs font-bold">آيات صفحة {currentPage}</span>
                  <button
                    type="button"
                    onClick={() => setShowPageAyahsSheet(false)}
                    className="p-1 rounded-md hover:bg-slate-100 dark:hover:bg-slate-800"
                  >
                    <X className="w-4 h-4" />
                  </button>
                </div>
                <div className="overflow-y-auto space-y-1.5">
                  {pageData.ayahs.map((ayah) => {
                    const fav = isAyahFavorited(ayah.surahNumber, ayah.numberInSurah);
                    return (
                      <div
                        key={`${ayah.surahNumber}_${ayah.numberInSurah}`}
                        className="flex items-center justify-between p-2 rounded-lg border border-slate-200 dark:border-slate-800 text-xs"
                      >
                        <span className="truncate">
                          {ayah.surahNameAr} ﴿{ayah.numberInSurah}﴾
                        </span>
                        <div className="flex items-center gap-2 shrink-0">
                          <button
                            type="button"
                            onClick={() => {
                              setShowPageAyahsSheet(false);
                              setCurrentRepeatCount(0);
                              isContinuingAfterRepeatRef.current = false;
                              void playAyahAudio(ayah.surahNumber, ayah.numberInSurah, currentQari, 0, true);
                            }}
                            className="inline-flex items-center gap-1 text-emerald-700 dark:text-emerald-400 font-semibold text-[11px]"
                          >
                            <Play className="w-3.5 h-3.5" />
                            <span>تلاوة</span>
                          </button>
                          <button
                            type="button"
                            onClick={() => toggleFavoriteAyah(ayah)}
                            className={`inline-flex items-center gap-1 text-[11px] ${
                              fav
                                ? 'text-rose-600 font-semibold'
                                : 'text-slate-600 dark:text-slate-300'
                            }`}
                          >
                            <Heart className={`w-3.5 h-3.5 ${fav ? 'fill-rose-600 text-rose-600' : ''}`} />
                            <span>{fav ? 'بالمفضلة' : 'مفضلة'}</span>
                          </button>
                          <button
                            type="button"
                            onClick={() => {
                              setSavedPosition({
                                surah: ayah.surahNumber,
                                ayah: ayah.numberInSurah,
                                page: ayah.page,
                              });
                              const bmId = `bm_${ayah.surahNumber}_${ayah.numberInSurah}`;
                              setBookmarks((prev) =>
                                prev.some((b) => b.id === bmId)
                                  ? prev
                                  : [
                                      {
                                        id: bmId,
                                        surah: ayah.surahNumber,
                                        surahName: ayah.surahNameAr,
                                        ayah: ayah.numberInSurah,
                                        page: ayah.page,
                                      },
                                      ...prev,
                                    ]
                              );
                              setShowPageAyahsSheet(false);
                            }}
                            className="inline-flex items-center gap-1 text-teal-700 dark:text-teal-400 text-[11px]"
                          >
                            <Bookmark className="w-3.5 h-3.5" />
                            <span>علامة</span>
                          </button>
                          <button
                            type="button"
                            onClick={() => {
                              setTafsirAyah(ayah);
                              setShowPageAyahsSheet(false);
                            }}
                            className="inline-flex items-center gap-1 text-teal-700 dark:text-teal-400 text-[11px]"
                          >
                            <BookOpen className="w-3.5 h-3.5" />
                            <span>تفسير</span>
                          </button>
                        </div>
                      </div>
                    );
                  })}
                </div>
              </div>
            )}

            {/* ورقة التفسير مع الحفظ في المفضلة والتفسير المسموع */}
            {tafsirAyah && (() => {
              const isFav = isAyahFavorited(tafsirAyah.surahNumber, tafsirAyah.numberInSurah);
              const sheetSpeechKey = `sheet_${tafsirAyah.surahNumber}_${tafsirAyah.numberInSurah}_${tafsirBookId}`;
              const isSpeakingSheet = tafsirSpeech.speakingId === sheetSpeechKey;
              return (
                <div className="absolute inset-x-0 bottom-0 z-30 rounded-t-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border-t border-slate-200 dark:border-slate-700 p-4 shadow-xl max-h-[72%] flex flex-col">
                  <div className="flex items-center justify-between gap-2 mb-2">
                    <span className="text-xs font-bold text-teal-700 dark:text-teal-400 truncate">
                      تفسير {tafsirAyah.surahNameAr} — آية {tafsirAyah.numberInSurah}
                    </span>
                    <div className="flex items-center gap-1 shrink-0">
                      <button
                        type="button"
                        onClick={() => {
                          const targetSurah = tafsirAyah.surahNumber;
                          const targetAyah = tafsirAyah.numberInSurah;
                          tafsirSpeech.stop();
                          setTafsirAyah(null);
                          setCurrentRepeatCount(0);
                          isContinuingAfterRepeatRef.current = false;
                          void playAyahAudio(targetSurah, targetAyah, currentQari, 0, true);
                        }}
                        className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-[11px] font-semibold bg-emerald-600 hover:bg-emerald-700 text-white transition-colors"
                      >
                        <Play className="w-3 h-3" />
                        <span>تلاوة</span>
                      </button>
                      <button
                        type="button"
                        onClick={() => toggleFavoriteAyah(tafsirAyah)}
                        className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-[11px] font-semibold border transition-colors ${
                          isFav
                            ? 'bg-rose-50 dark:bg-rose-950/40 border-rose-300 dark:border-rose-700 text-rose-600 dark:text-rose-400'
                            : 'border-slate-200 dark:border-slate-700 hover:bg-slate-100 dark:hover:bg-slate-800'
                        }`}
                      >
                        <Heart className={`w-3.5 h-3.5 ${isFav ? 'fill-rose-600 text-rose-600' : ''}`} />
                        <span>{isFav ? 'في المفضلة' : 'حفظ بالمفضلة'}</span>
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          tafsirSpeech.stop();
                          setTafsirAyah(null);
                        }}
                        className="p-1 rounded-md hover:bg-slate-100 dark:hover:bg-slate-800"
                      >
                        <X className="w-4 h-4" />
                      </button>
                    </div>
                  </div>
                  <p className="font-quran text-base mb-2.5 text-slate-800 dark:text-slate-200 leading-8">
                    {tafsirAyah.textUthmani}
                  </p>
                  <div className="flex items-center gap-1.5 mb-2.5 overflow-x-auto pb-0.5">
                    {TAFSIR_BOOKS.map((book) => (
                      <button
                        key={book.id}
                        type="button"
                        onClick={() => {
                          setTafsirBookId(book.id);
                          if (isSpeakingSheet) {
                            const nextBody = resolveAyahTafsirText(
                              tafsirAyah.surahNumber,
                              tafsirAyah.numberInSurah,
                              book.id,
                              tafsirAyah.surahNameAr,
                              tafsirAyah.textUthmani
                            );
                            tafsirSpeech.speak(
                              `sheet_${tafsirAyah.surahNumber}_${tafsirAyah.numberInSurah}_${book.id}`,
                              nextBody
                            );
                          }
                        }}
                        className={`px-2.5 py-1 rounded-md text-[11px] whitespace-nowrap shrink-0 ${
                          tafsirBookId === book.id
                            ? 'bg-teal-700 text-white'
                            : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300'
                        }`}
                      >
                        {book.title}
                      </button>
                    ))}
                  </div>

                  {/* مشغل التفسير المسموع */}
                  <div className="rounded-xl bg-teal-50/70 dark:bg-teal-950/30 border border-teal-200 dark:border-teal-800/60 px-2.5 py-2 mb-2.5 flex items-center justify-between gap-2">
                    <div className="flex items-center gap-1.5 min-w-0">
                      <button
                        type="button"
                        onClick={() => tafsirSpeech.togglePlayPause(sheetSpeechKey, tafsirBody)}
                        className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-teal-700 hover:bg-teal-800 text-white text-[11px] font-semibold shrink-0"
                      >
                        {isSpeakingSheet && !tafsirSpeech.isPaused ? (
                          <>
                            <Pause className="w-3.5 h-3.5" />
                            <span>إيقاف مؤقت</span>
                          </>
                        ) : isSpeakingSheet && tafsirSpeech.isPaused ? (
                          <>
                            <Play className="w-3.5 h-3.5" />
                            <span>استئناف</span>
                          </>
                        ) : (
                          <>
                            <Volume2 className="w-3.5 h-3.5" />
                            <span>استماع للتفسير</span>
                          </>
                        )}
                      </button>
                      {isSpeakingSheet && (
                        <button
                          type="button"
                          onClick={() => tafsirSpeech.stop()}
                          aria-label="إيقاف التفسير المسموع"
                          className="p-1.5 rounded-lg border border-slate-300 dark:border-slate-700 hover:bg-white dark:hover:bg-slate-800 shrink-0"
                        >
                          <Square className="w-3 h-3" />
                        </button>
                      )}
                    </div>
                    <div className="flex items-center gap-1 shrink-0">
                      {[0.85, 1, 1.25].map((r) => (
                        <button
                          key={r}
                          type="button"
                          onClick={() => tafsirSpeech.updateRate(r)}
                          className={`px-1.5 py-0.5 rounded text-[10px] font-bold tabular-nums ${
                            tafsirSpeech.speechRate === r
                              ? 'bg-teal-700 text-white'
                              : 'bg-white dark:bg-slate-800 text-slate-700 dark:text-slate-300 border border-slate-200 dark:border-slate-700'
                          }`}
                        >
                          {r}x
                        </button>
                      ))}
                    </div>
                  </div>
                  {tafsirSpeech.speechStatus && (
                    <div className="text-[10px] text-amber-700 dark:text-amber-400 mb-2">
                      {tafsirSpeech.speechStatus}
                    </div>
                  )}

                  <div className="overflow-y-auto text-xs leading-6 text-slate-700 dark:text-slate-300">
                    {tafsirBody}
                  </div>
                </div>
              );
            })()}

            {/* نافذة خيارات التكرار والتشغيل التلقائي */}
            {showRepeatModal && (
              <div className="absolute inset-x-0 bottom-0 z-35 rounded-t-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border-t border-slate-200 dark:border-slate-700 p-4 shadow-xl max-h-[82%] overflow-y-auto space-y-3.5">
                <div className="flex items-center justify-between">
                  <div className="text-xs font-bold">التكرار وتحديد الآيات والتشغيل التلقائي</div>
                  <button
                    type="button"
                    onClick={() => setShowRepeatModal(false)}
                    className="p-1 rounded-md hover:bg-slate-100 dark:hover:bg-slate-800"
                  >
                    <X className="w-4 h-4" />
                  </button>
                </div>

                <div className="flex items-center justify-between text-xs">
                  <div>
                    <div className="font-semibold">التشغيل التلقائي للسورة التالية</div>
                    <div className="text-[11px] text-slate-500">الانتقال التلقائي في المصحف وتشغيل السورة التالية</div>
                  </div>
                  <input
                    type="checkbox"
                    checked={autoPlayNext}
                    onChange={(e) => setAutoPlayNext(e.target.checked)}
                    className="accent-teal-700 w-4 h-4"
                  />
                </div>

                <div className="border-t border-slate-200 dark:border-slate-800 pt-3 space-y-2">
                  <div className="text-xs font-semibold">نطاق التكرار</div>
                  <div className="grid grid-cols-3 gap-1.5">
                    <button
                      type="button"
                      onClick={() => {
                        setRepeatMode('off');
                        setCurrentRepeatCount(0);
                      }}
                      className={`py-1.5 px-2 rounded-lg text-[11px] font-medium border ${
                        repeatMode === 'off'
                          ? `${phonePalette.chipActive} border-transparent`
                          : 'border-slate-300 dark:border-slate-700'
                      }`}
                    >
                      بدون تكرار
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        setRepeatMode('ayah');
                        setCurrentRepeatCount(0);
                      }}
                      className={`py-1.5 px-2 rounded-lg text-[11px] font-medium border ${
                        repeatMode === 'ayah'
                          ? `${phonePalette.chipActive} border-transparent`
                          : 'border-slate-300 dark:border-slate-700'
                      }`}
                    >
                      عدد من الآيات
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        setRepeatMode('surah');
                        setCurrentRepeatCount(0);
                      }}
                      className={`py-1.5 px-2 rounded-lg text-[11px] font-medium border ${
                        repeatMode === 'surah'
                          ? `${phonePalette.chipActive} border-transparent`
                          : 'border-slate-300 dark:border-slate-700'
                      }`}
                    >
                      السورة كاملة
                    </button>
                  </div>
                </div>

                {repeatMode === 'ayah' && (
                  <div className="rounded-xl bg-slate-50 dark:bg-slate-800/80 border border-slate-200 dark:border-slate-700 p-3 space-y-2.5 text-xs">
                    <div className="flex items-center justify-between font-semibold">
                      <span>تحديد آيات سورة {pageData.primarySurahNameAr}</span>
                      <span className="text-[11px] font-code text-teal-700 dark:text-teal-400">
                        من {repeatStartAyah} إلى {Math.min(repeatEndAyah, currentSurahDirectory.ayahCount)}
                      </span>
                    </div>

                    <div className="grid grid-cols-2 gap-2">
                      <div className="flex items-center justify-between rounded-lg border border-slate-200 dark:border-slate-700 px-2 py-1.5">
                        <span className="text-[11px]">من آية</span>
                        <div className="flex items-center gap-1.5">
                          <button
                            type="button"
                            onClick={() => {
                              const nextStart = Math.max(1, repeatStartAyah - 1);
                              setRepeatStartAyah(nextStart);
                              if (repeatEndAyah < nextStart) setRepeatEndAyah(nextStart);
                            }}
                            className="p-0.5 rounded bg-black/5 dark:bg-white/10"
                          >
                            <Minus className="w-3 h-3" />
                          </button>
                          <span className="font-code tabular-nums font-bold">{repeatStartAyah}</span>
                          <button
                            type="button"
                            onClick={() => {
                              const nextStart = Math.min(currentSurahDirectory.ayahCount, repeatStartAyah + 1);
                              setRepeatStartAyah(nextStart);
                              if (repeatEndAyah < nextStart) setRepeatEndAyah(nextStart);
                            }}
                            className="p-0.5 rounded bg-black/5 dark:bg-white/10"
                          >
                            <Plus className="w-3 h-3" />
                          </button>
                        </div>
                      </div>

                      <div className="flex items-center justify-between rounded-lg border border-slate-200 dark:border-slate-700 px-2 py-1.5">
                        <span className="text-[11px]">عدد الآيات</span>
                        <div className="flex items-center gap-1.5">
                          <button
                            type="button"
                            onClick={() =>
                              setRepeatEndAyah((e) => Math.max(repeatStartAyah, e - 1))
                            }
                            className="p-0.5 rounded bg-black/5 dark:bg-white/10"
                          >
                            <Minus className="w-3 h-3" />
                          </button>
                          <span className="font-code tabular-nums font-bold">
                            {Math.max(1, Math.min(repeatEndAyah, currentSurahDirectory.ayahCount) - repeatStartAyah + 1)}
                          </span>
                          <button
                            type="button"
                            onClick={() =>
                              setRepeatEndAyah((e) =>
                                Math.min(currentSurahDirectory.ayahCount, e + 1)
                              )
                            }
                            className="p-0.5 rounded bg-black/5 dark:bg-white/10"
                          >
                            <Plus className="w-3 h-3" />
                          </button>
                        </div>
                      </div>
                    </div>

                    <div className="flex items-center gap-1.5">
                      {[1, 3, 5, 10].map((cnt) => {
                        const targetEnd = Math.min(
                          currentSurahDirectory.ayahCount,
                          repeatStartAyah + cnt - 1
                        );
                        const selected =
                          Math.min(repeatEndAyah, currentSurahDirectory.ayahCount) -
                            repeatStartAyah +
                            1 ===
                          cnt;
                        return (
                          <button
                            key={cnt}
                            type="button"
                            onClick={() => setRepeatEndAyah(targetEnd)}
                            className={`flex-1 py-1 rounded text-[11px] font-medium border ${
                              selected
                                ? `${phonePalette.chipActive} border-transparent`
                                : 'border-slate-200 dark:border-slate-700'
                            }`}
                          >
                            {cnt === 1 ? 'آية واحدة' : `${cnt} آيات`}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                )}

                {repeatMode !== 'off' && (
                  <div className="space-y-2.5">
                    <div className="text-xs font-semibold">عدد مرات التكرار</div>
                    <div className="flex flex-wrap gap-1.5">
                      {[1, 2, 3, 5, 10, -1].map((c) => (
                        <button
                          key={c}
                          type="button"
                          onClick={() => {
                            setRepeatCountTarget(c);
                            setCurrentRepeatCount(0);
                          }}
                          className={`px-2.5 py-1 rounded-md text-[11px] font-medium border ${
                            repeatCountTarget === c
                              ? `${phonePalette.chipActive} border-transparent`
                              : 'border-slate-200 dark:border-slate-700'
                          }`}
                        >
                          {c === -1 ? 'مستمر (∞)' : `${c} مرات`}
                        </button>
                      ))}
                    </div>

                    <label className="flex items-center justify-between text-xs cursor-pointer pt-1">
                      <div>
                        <div className="font-semibold">التكملة بعد انتهاء عدد التكرار</div>
                        <div className="text-[10px] text-slate-500">
                          متابعة التلاوة للآيات أو السور التالية تلقائياً
                        </div>
                      </div>
                      <input
                        type="checkbox"
                        checked={continueAfterRepeat}
                        onChange={(e) => setContinueAfterRepeat(e.target.checked)}
                        className="accent-teal-700 w-4 h-4"
                      />
                    </label>

                    {currentRepeatCount > 0 && (
                      <div className="text-[11px] text-teal-600 dark:text-teal-400 font-medium">
                        التكرار الحالي: {currentRepeatCount} من {repeatCountTarget === -1 ? '∞' : repeatCountTarget}
                      </div>
                    )}
                  </div>
                )}

                {/* سرعة التلاوة ومؤقت النوم */}
                <div className="border-t border-slate-200 dark:border-slate-800 pt-3 space-y-2.5">
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-semibold">سرعة التلاوة</span>
                    <div className="flex items-center gap-1">
                      {[0.75, 1, 1.25, 1.5].map((rate) => (
                        <button
                          key={rate}
                          type="button"
                          onClick={() => setPlaybackRate(rate)}
                          className={`px-2 py-1 rounded-md text-[10px] font-bold border tabular-nums ${
                            playbackRate === rate
                              ? `${phonePalette.chipActive} border-transparent`
                              : 'border-slate-200 dark:border-slate-700'
                          }`}
                        >
                          {rate}x
                        </button>
                      ))}
                    </div>
                  </div>

                  <div className="flex items-center justify-between text-xs">
                    <div>
                      <div className="font-semibold">مؤقت النوم الصوتي</div>
                      {sleepRemainingSec > 0 && (
                        <div className="text-[10px] text-teal-600 dark:text-teal-400 tabular-nums">
                          يتوقف خلال {Math.ceil(sleepRemainingSec / 60)} دقيقة
                        </div>
                      )}
                    </div>
                    <div className="flex items-center gap-1">
                      {[0, 15, 30, 60].map((mins) => {
                        const active =
                          (mins === 0 && sleepRemainingSec === 0) ||
                          (mins > 0 &&
                            sleepRemainingSec > (mins - 15) * 60 &&
                            sleepRemainingSec <= mins * 60);
                        return (
                          <button
                            key={mins}
                            type="button"
                            onClick={() => setSleepRemainingSec(mins * 60)}
                            className={`px-2 py-1 rounded-md text-[10px] font-semibold border tabular-nums ${
                              active
                                ? `${phonePalette.chipActive} border-transparent`
                                : 'border-slate-200 dark:border-slate-700'
                            }`}
                          >
                            {mins === 0 ? 'إيقاف' : `${mins} د`}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                </div>

                <div className="flex gap-2">
                  {repeatMode !== 'off' && (
                    <button
                      type="button"
                      onClick={() => {
                        setShowRepeatModal(false);
                        setCurrentRepeatCount(0);
                        isContinuingAfterRepeatRef.current = false;
                        if (repeatMode === 'ayah') {
                          const start = Math.max(1, Math.min(repeatStartAyah, currentSurahDirectory.ayahCount));
                          void playAyahAudio(pageData.primarySurahNumber, start, currentQari, 0, false);
                        } else {
                          void playSurahAudio(pageData.primarySurahNumber, currentQari, 0);
                        }
                      }}
                      className={`flex-1 py-2 rounded-xl ${phonePalette.primaryBg} text-white text-xs font-bold hover:opacity-90`}
                    >
                      ابدأ التكرار الآن
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={() => setShowRepeatModal(false)}
                    className={`py-2 px-4 rounded-xl text-xs font-bold border border-slate-300 dark:border-slate-700 ${
                      repeatMode === 'off' ? `flex-1 ${phonePalette.primaryBg} text-white border-transparent` : ''
                    }`}
                  >
                    حفظ وإغلاق
                  </button>
                </div>
              </div>
            )}

            {/* نافذة الختمة اليومية وخطة القراءة والتنبيهات */}
            {showKhatmahSheet && (
              <div className="absolute inset-x-0 bottom-0 z-35 rounded-t-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border-t border-slate-200 dark:border-slate-700 p-4 shadow-xl max-h-[86%] overflow-y-auto space-y-3.5">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2">
                    <CalendarDays className="w-4 h-4 text-teal-700 dark:text-teal-400" />
                    <span className="text-xs font-bold">الختمة اليومية وخطة القراءة</span>
                  </div>
                  <button
                    type="button"
                    onClick={() => setShowKhatmahSheet(false)}
                    className="p-1 rounded-md hover:bg-slate-100 dark:hover:bg-slate-800"
                  >
                    <X className="w-4 h-4" />
                  </button>
                </div>

                {/* ملخص الورد اليومي المقترح */}
                <div className="rounded-xl bg-teal-50/80 dark:bg-teal-950/40 border border-teal-200 dark:border-teal-800/60 p-3 space-y-2">
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-semibold">الورد اليومي المقترح</span>
                    <span className="text-sm font-bold text-teal-700 dark:text-teal-400 tabular-nums">
                      {khatmahSummary.suggestedDailyPages} صفحة / يوم
                    </span>
                  </div>
                  <div className="text-[11px] text-slate-600 dark:text-slate-300 flex items-center justify-between tabular-nums">
                    <span>حوالي {khatmahSummary.pagesPerPrayer} صفحات بعد كل صلاة</span>
                    <span>المتبقي: {khatmahSummary.remainingPages} ص</span>
                  </div>
                  <div className="text-[11px] text-slate-600 dark:text-slate-300 flex items-center justify-between tabular-nums">
                    <span>
                      النطاق اليوم: ص {currentPage} ← ص {khatmahSummary.todayTargetEndPage}
                    </span>
                    <span className="font-semibold text-teal-700 dark:text-teal-400">
                      أُنجز اليوم: {khatmahSummary.completedToday} / {khatmahSummary.suggestedDailyPages}
                    </span>
                  </div>
                  <div className="w-full h-2 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden">
                    <div
                      className="h-full bg-teal-600 transition-all"
                      style={{
                        width: `${
                          khatmahSummary.suggestedDailyPages > 0
                            ? Math.min(
                                100,
                                Math.round(
                                  (khatmahSummary.completedToday / khatmahSummary.suggestedDailyPages) * 100
                                )
                              )
                            : 100
                        }%`,
                      }}
                    />
                  </div>
                  <div className="flex items-center gap-2 pt-1">
                    <button
                      type="button"
                      onClick={() => {
                        const today = todayIsoDate();
                        setKhatmahPlan((prev) => ({
                          ...prev,
                          completedToday: (prev.lastLogDate === today ? prev.completedToday : 0) + 1,
                          lastLogDate: today,
                        }));
                      }}
                      className="py-1.5 px-2.5 rounded-lg border border-teal-700/40 text-teal-700 dark:text-teal-300 text-[11px] font-semibold"
                    >
                      +1 صفحة اليوم
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        const today = todayIsoDate();
                        setKhatmahPlan((prev) => ({
                          ...prev,
                          completedToday: Math.max(
                            prev.lastLogDate === today ? prev.completedToday : 0,
                            khatmahSummary.suggestedDailyPages
                          ),
                          lastLogDate: today,
                        }));
                      }}
                      className="flex-1 py-1.5 px-3 rounded-lg bg-teal-700 text-white text-[11px] font-bold inline-flex items-center justify-center gap-1 hover:bg-teal-800"
                    >
                      <CheckCircle2 className="w-3.5 h-3.5" />
                      <span>إتمام ورد اليوم</span>
                    </button>
                  </div>
                </div>

                {/* تاريخ الانتهاء المفضل */}
                <div className="rounded-xl border border-slate-200 dark:border-slate-700 p-3 space-y-2.5 text-xs">
                  <div className="flex items-center justify-between">
                    <span className="font-semibold">تاريخ الانتهاء المفضل</span>
                    <span className="text-[11px] font-bold text-teal-700 dark:text-teal-400 tabular-nums">
                      متبقي {khatmahSummary.daysRemaining} يوم
                    </span>
                  </div>

                  <div className="flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={() => {
                        const today = todayIsoDate();
                        const next = addDaysIsoDate(khatmahPlan.targetDate, -1);
                        if (next >= today) {
                          setKhatmahPlan((prev) => ({ ...prev, targetDate: next }));
                        }
                      }}
                      aria-label="إنقاص يوم"
                      className="p-2 rounded-lg border border-slate-200 dark:border-slate-700 hover:bg-slate-100 dark:hover:bg-slate-800"
                    >
                      <Minus className="w-3.5 h-3.5" />
                    </button>
                    <input
                      type="date"
                      min={todayIsoDate()}
                      value={khatmahPlan.targetDate}
                      onChange={(e) => {
                        const v = e.target.value;
                        if (v && v >= todayIsoDate()) {
                          setKhatmahPlan((prev) => ({ ...prev, targetDate: v }));
                        }
                      }}
                      className="flex-1 px-2.5 py-1.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-xs font-code tabular-nums"
                    />
                    <button
                      type="button"
                      onClick={() =>
                        setKhatmahPlan((prev) => ({
                          ...prev,
                          targetDate: addDaysIsoDate(prev.targetDate, 1),
                        }))
                      }
                      aria-label="زيادة يوم"
                      className="p-2 rounded-lg border border-slate-200 dark:border-slate-700 hover:bg-slate-100 dark:hover:bg-slate-800"
                    >
                      <Plus className="w-3.5 h-3.5" />
                    </button>
                  </div>

                  <div className="grid grid-cols-5 gap-1">
                    {[
                      { days: 7, label: '٧ أيام' },
                      { days: 15, label: '١٥ يوماً' },
                      { days: 30, label: '٣٠ يوماً' },
                      { days: 60, label: '٦٠ يوماً' },
                      { days: 90, label: '٩٠ يوماً' },
                    ].map((preset) => {
                      const active = khatmahSummary.daysRemaining === preset.days;
                      return (
                        <button
                          key={preset.days}
                          type="button"
                          onClick={() =>
                            setKhatmahPlan((prev) => ({
                              ...prev,
                              targetDate: addDaysIsoDate(todayIsoDate(), preset.days - 1),
                            }))
                          }
                          className={`py-1 px-1 rounded-md text-[10px] font-medium border ${
                            active
                              ? `${phonePalette.chipActive} border-transparent`
                              : 'border-slate-200 dark:border-slate-700'
                          }`}
                        >
                          {preset.label}
                        </button>
                      );
                    })}
                  </div>
                </div>

                {/* نظام التنبيهات اليومي */}
                <div className="rounded-xl border border-slate-200 dark:border-slate-700 p-3 space-y-2.5 text-xs">
                  <label className="flex items-center justify-between gap-2 cursor-pointer">
                    <div>
                      <div className="font-semibold">تنبيه يومي بموعد الختمة</div>
                      <div className="text-[10px] text-slate-500">
                        إشعار يومي يذكرك بالصفحات المقترحة في الساعة المحددة
                      </div>
                    </div>
                    <input
                      type="checkbox"
                      checked={khatmahPlan.reminderEnabled}
                      onChange={(e) =>
                        setKhatmahPlan((prev) => ({ ...prev, reminderEnabled: e.target.checked }))
                      }
                      className="w-4 h-4 accent-teal-700"
                    />
                  </label>

                  {khatmahPlan.reminderEnabled && (
                    <div className="flex items-center justify-between gap-2 pt-1">
                      <span className="text-[11px] text-slate-600 dark:text-slate-300">
                        وقت التنبيه اليومي:
                      </span>
                      <input
                        type="time"
                        value={khatmahPlan.reminderTime}
                        onChange={(e) => {
                          if (e.target.value) {
                            setKhatmahPlan((prev) => ({ ...prev, reminderTime: e.target.value }));
                          }
                        }}
                        className="px-2.5 py-1 rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-xs font-code tabular-nums"
                      />
                    </div>
                  )}

                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      onClick={() => {
                        setShowKhatmahSheet(false);
                        triggerKhatmahReminder(true);
                      }}
                      className="flex-1 py-2 rounded-lg border border-teal-700/40 text-teal-700 dark:text-teal-400 text-[11px] font-bold inline-flex items-center justify-center gap-1.5 hover:bg-teal-50 dark:hover:bg-teal-950/30"
                    >
                      <Bell className="w-3.5 h-3.5" />
                      <span>تجربة التنبيه</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        setShowKhatmahSheet(false);
                        setMoreSubTab('wird-reminder');
                        setActivePhoneTab('more');
                      }}
                      className="py-2 px-2.5 rounded-lg border border-slate-200 dark:border-slate-700 text-[11px] font-semibold hover:bg-slate-100 dark:hover:bg-slate-800"
                    >
                      تخصيص الرسالة والأيام
                    </button>
                  </div>
                </div>
              </div>
            )}

            {/* إدارة التلاوات المحفوظة */}
            {showOfflineDrawer && (
              <div className="absolute inset-x-0 bottom-0 z-30 rounded-t-2xl bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 border-t border-slate-200 dark:border-slate-700 p-4 shadow-xl max-h-[70%] flex flex-col">
                <div className="flex items-center justify-between mb-3">
                  <div>
                    <div className="text-xs font-bold">التلاوات المحملة (بدون نت)</div>
                    <div className="text-[11px] text-slate-500 tabular-nums">
                      {cachedSurahs.length} سورة محفوظة
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    {cachedSurahs.length > 0 && (
                      <button
                        type="button"
                        onClick={() => setCachedSurahs([])}
                        className="text-[11px] text-red-600 hover:underline"
                      >
                        حذف الكل
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => setShowOfflineDrawer(false)}
                      className="p-1 rounded-md hover:bg-slate-100 dark:hover:bg-slate-800"
                    >
                      <X className="w-4 h-4" />
                    </button>
                  </div>
                </div>
                {cachedSurahs.length === 0 ? (
                  <p className="text-xs text-slate-500 py-6 text-center">لا توجد تلاوات محفوظة حالياً.</p>
                ) : (
                  <div className="space-y-2 overflow-y-auto">
                    {cachedSurahs.map((item) => (
                      <div
                        key={item.key}
                        className="flex items-center justify-between py-2 border-b border-slate-100 dark:border-slate-800 text-xs"
                      >
                        <div>
                          <div className="font-medium">سورة {item.surahName}</div>
                          <div className="text-[11px] text-slate-500">
                            {item.qariName} · {item.sizeMb} MB
                          </div>
                        </div>
                        <button
                          type="button"
                          onClick={() =>
                            setCachedSurahs((prev) => prev.filter((c) => c.key !== item.key))
                          }
                          aria-label="حذف"
                          className="p-1.5 text-red-600 hover:bg-red-50 dark:hover:bg-red-950/40 rounded-md"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            )}

            <DeveloperDuaaModal
              isOpen={showDeveloperModal}
              onClose={() => setShowDeveloperModal(false)}
            />
      </div>
    </div>
  );
}
