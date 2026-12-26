import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  Bookmark,
  BookOpen,
  Check,
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  GitCompareArrows,
  Heart,
  Home,
  LayoutGrid,
  Library,
  Loader2,
  Mic,
  Minimize2,
  Pause,
  Play,
  Radio,
  Repeat,
  Search,
  Settings,
  Share2,
  SkipBack,
  SkipForward,
  Sparkles,
  Square,
  Star,
  Tag,
  Volume2,
  X,
  Gauge,
  Globe,
} from 'lucide-react';
import {
  AyahShareCardModal,
  type ShareableAyahData,
} from './AyahShareCardModal';
import { AndroidWidgetPreviewModal } from './AndroidWidgetPreviewCard';
import {
  DAILY_AYAH_REFLECTIONS,
  getDailyAyahIndex,
} from '../utils/dailyAyahCatalog';
import {
  fetchPageByEdition,
  fetchSurahAyahs,
  FULL_SURAH_DIRECTORY,
  getCachedPageByEditionSync,
  loadCachedMushafPages,
  prefetchAdjacentPagesByEdition,
  fetchAndStoreFullMushaf,
  clearCachedMushafPages,
  parseTajweedSegments,
  type MadinahPageLine,
  type MushafPageAyahItem,
  type MushafPageItem,
} from '../utils/mushafStore';
import {
  fetchSingleAyahTafsir,
  TAFSIR_BOOKS_CATALOG,
  type TafsirBookId,
} from '../utils/tafsirStore';
import { HomePhoneTab } from './HomePhoneTab';
import { RecitationPhoneTab } from './RecitationPhoneTab';
import {
  LIVE_RADIO_STATIONS,
  RadioPhoneTab,
  type CachedSurahEntry,
  type LiveStationItem,
  type RadioConnectionState,
} from './RadioPhoneTab';
import { PrayerPhoneTab } from './PrayerPhoneTab';
import {
  ADHAN_STORAGE_KEYS,
  calculatePrayerStatus,
  closeAdhanWebNotification,
  closeOngoingWebNotification,
  findDueAdhanPrayer,
  formatCountdownSeconds,
  formatTime12h,
  loadSavedPrayerPrefs,
  LOCAL_FALLBACK_ADHAN_URL,
  MUEZZINS,
  resolveMuezzinForPrayer,
  syncOngoingWebNotification,
  triggerAdhanWebNotification,
} from '../utils/prayerNotificationManager';
import {
  peekCachedMuezzinObjectUrl,
  preCacheMuezzinIds,
  resolveBestMuezzinAudioSrc,
  scanCachedMuezzins,
} from '../utils/muezzinAudioCache';
import {
  FAVORITE_AYAHS_STORAGE_KEY,
  FavoritesPhoneTab,
  loadFavoriteAyahs,
  resolveAyahTafsirText,
  useArabicTafsirSpeech,
  type FavoriteAyahItem,
} from './FavoritesPhoneTab';
import { AdhkarPhoneTab } from './AdhkarPhoneTab';
import {
  getFontClassName,
  SettingsPhoneTab,
  APPROVED_MUSHAF_EDITIONS,
  type AppColorTheme,
  type FontStyle,
  type IslamicPatternStyle,
  type PhoneTheme,
  type MushafEditionId,
} from './SettingsPhoneTab';
import { StorageManagementPhoneTab } from './StorageManagementPhoneTab';
import {
  ALL_WIRD_DAYS,
  AsmaAlHusnaPhoneTab,
  DEFAULT_WIRD_REMINDER_MESSAGE,
  HijriCalendarPhoneTab,
  MoreMenuHub,
  ReadingStatsPhoneTab,
  WirdReminderSettingsPhoneTab,
  type MoreSectionId,
  type PhonePalette,
} from './MoreUsefulPanels';
import { DeveloperDuaaModal } from './DeveloperDuaaModal';
import { MutashabihatPhoneTab } from './MutashabihatPhoneTab';
import {
  countLinkedMutashabihatForAyah,
  findMutashabihatForAyah,
  MUTASHABIHAT_GROUPS,
} from '../data/mutashabihatCatalog';
import { prepareAudioForLoudPlayback } from '../utils/webAudioBoost';
import { AppIcon } from './AppIcon';

type BottomNavTab = 'home' | 'mushaf' | 'radio' | 'favorites' | 'more';
type ActiveScreen =
  | BottomNavTab
  | 'recitation'
  | 'adhkar'
  | Exclude<MoreSectionId, 'menu'>;

type RepeatMode = 'off' | 'ayah' | 'surah';

const MUSHAF_RECITERS = [
  { id: 'Alafasy_128kbps', lowId: 'Alafasy_64kbps', name: 'مشاري راشد العفاسي' },
  { id: 'Husary_128kbps', lowId: 'Husary_64kbps', name: 'محمود خليل الحصري (مرتل)' },
  { id: 'Husary_Muallim_128kbps', lowId: 'Husary_Muallim_128kbps', name: 'الحصري — المصحف المعلم' },
  { id: 'Minshawy_Murattal_128kbps', lowId: 'Menshawi_32kbps', name: 'محمد صديق المنشاوي (مرتل)' },
  { id: 'Minshawy_Mujawwad_192kbps', lowId: 'Menshawi_32kbps', name: 'محمد صديق المنشاوي (مجود)' },
  { id: 'Abdul_Basit_Murattal_192kbps', lowId: 'Abdul_Basit_Murattal_64kbps', name: 'عبد الباسط عبد الصمد (مرتل)' },
  { id: 'Abdul_Basit_Mujawwad_128kbps', lowId: 'Abdul_Basit_Murattal_64kbps', name: 'عبد الباسط عبد الصمد (مجود)' },
  { id: 'mahmoud_ali_al_banna_32kbps', lowId: 'mahmoud_ali_al_banna_32kbps', name: 'محمود علي البنا' },
  { id: 'Mustafa_Ismail_48kbps', lowId: 'Mustafa_Ismail_48kbps', name: 'مصطفى إسماعيل' },
  { id: 'Muhammad_Jibreel_128kbps', lowId: 'Muhammad_Jibreel_64kbps', name: 'محمد جبريل' },
  { id: 'Ahmed_Neana_128kbps', lowId: 'Ahmed_Neana_128kbps', name: 'أحمد نعينع' },
  { id: 'Hudhaify_128kbps', lowId: 'Hudhaify_128kbps', name: 'علي الحذيفي' },
  { id: 'MaherAlMuaiqly128kbps', lowId: 'Maher_AlMuaiqly_64kbps', name: 'ماهر المعيقلي' },
  { id: 'Saood_ash-Shuraym_128kbps', lowId: 'Saood_ash-Shuraym_64kbps', name: 'سعود الشريم' },
  { id: 'Abdurrahmaan_As-Sudais_192kbps', lowId: 'Abdurrahmaan_As-Sudais_64kbps', name: 'عبد الرحمن السديس' },
  { id: 'Yasser_Ad-Dussary_128kbps', lowId: 'Yasser_Ad-Dussary_128kbps', name: 'ياسر الدوسري' },
  { id: 'Ghamadi_40kbps', lowId: 'Ghamadi_40kbps', name: 'سعد الغامدي' },
  { id: 'Abu_Bakr_Ash-Shaatree_128kbps', lowId: 'Abu_Bakr_Ash-Shaatree_128kbps', name: 'أبو بكر الشاطري' },
  { id: 'Ahmed_ibn_Ali_al-Ajamy_128kbps_ketaballah.net', lowId: 'Ahmed_ibn_Ali_al-Ajamy_128kbps_ketaballah.net', name: 'أحمد بن علي العجمي' },
  { id: 'Fares_Abbad_64kbps', lowId: 'Fares_Abbad_64kbps', name: 'فارس عباد' },
  { id: 'Nasser_Alqatami_128kbps', lowId: 'Nasser_Alqatami_128kbps', name: 'ناصر القطامي' },
  { id: 'Muhammad_Ayyoub_128kbps', lowId: 'Muhammad_Ayyoub_128kbps', name: 'محمد أيوب' },
  { id: 'Ali_Jaber_64kbps', lowId: 'Ali_Jaber_64kbps', name: 'علي جابر' },
  { id: 'Salah_Al_Budair_128kbps', lowId: 'Salah_Al_Budair_128kbps', name: 'صلاح البدير' },
  { id: 'Abdullaah_3awwaad_Al-Juhaynee_128kbps', lowId: 'Abdullaah_3awwaad_Al-Juhaynee_128kbps', name: 'عبد الله الجهني' },
  { id: 'Hani_Rifai_192kbps', lowId: 'Hani_Rifai_192kbps', name: 'هاني الرفاعي' },
  { id: 'Ibrahim_Akhdar_32kbps', lowId: 'Ibrahim_Akhdar_32kbps', name: 'إبراهيم الأخضر' },
  { id: 'Ayman_Sowaid_64kbps', lowId: 'Ayman_Sowaid_64kbps', name: 'أيمن سويد (تعليمي)' },
  { id: 'Abdullah_Basfar_192kbps', lowId: 'Abdullah_Basfar_192kbps', name: 'عبد الله بصفر' },
  { id: 'khalefa_al_tunaiji_64kbps', lowId: 'khalefa_al_tunaiji_64kbps', name: 'خليفة الطنيجي' },
  { id: 'Salaah_AbdulRahman_Bukhatir_128kbps', lowId: 'Salaah_AbdulRahman_Bukhatir_128kbps', name: 'صلاح بو خاطر' },
  { id: 'warsh/warsh_ibrahim_aldosary_128kbps', lowId: 'warsh/warsh_ibrahim_aldosary_128kbps', name: 'إبراهيم الدوسري (ورش)' },
  { id: 'warsh/warsh_yassin_al_jazaery_64kbps', lowId: 'warsh/warsh_yassin_al_jazaery_64kbps', name: 'ياسين الجزائري (ورش)' },
  { id: 'warsh/warsh_Abdul_Basit_128kbps', lowId: 'warsh/warsh_Abdul_Basit_128kbps', name: 'عبد الباسط (ورش)' },
] as const;

const JALALAH_BASES = new Set([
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

function renderAyahWithLafzAlJalalah(text: string) {
  if (!text) return null;
  return text.split(/(\s+)/).map((part, idx) => {
    const clean = part
      .replace(/[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]/g, '')
      .replace(/\u0671/g, 'ا')
      .replace(/[^\u0621-\u064A]/g, '');
    if (JALALAH_BASES.has(clean)) {
      return (
        <span key={idx} className="text-amber-600 dark:text-amber-400 font-bold">
          {part}
        </span>
      );
    }
    return <span key={idx}>{part}</span>;
  });
}

function renderMushafTextByEdition(
  ayah: MushafPageAyahItem,
  edition: MushafEditionId,
  highlightQuery?: string
) {
  if (edition === 'tajweed-colored') {
    const source = ayah.textTajweed || ayah.textUthmani;
    const segments = parseTajweedSegments(source);
    return segments.map((seg, idx) => {
      if (seg.rule === 'madd') {
        return (
          <span
            key={idx}
            className="text-rose-600 dark:text-rose-400 font-semibold"
            title={seg.label}
          >
            {seg.text}
          </span>
        );
      }
      if (seg.rule === 'ghunnah') {
        return (
          <span
            key={idx}
            className="text-emerald-600 dark:text-emerald-400 font-semibold"
            title={seg.label}
          >
            {seg.text}
          </span>
        );
      }
      if (seg.rule === 'qalqalah') {
        return (
          <span
            key={idx}
            className="text-blue-600 dark:text-blue-400 font-semibold"
            title={seg.label}
          >
            {seg.text}
          </span>
        );
      }
      if (seg.rule === 'silent') {
        return (
          <span
            key={idx}
            className="text-slate-400 dark:text-slate-500"
            title={seg.label}
          >
            {seg.text}
          </span>
        );
      }
      return <span key={idx}>{renderAyahWithLafzAlJalalah(seg.text)}</span>;
    });
  }

  const text = ayah.textUthmani;
  if (!text) return null;

  if (edition === 'madinah-digital' && highlightQuery && highlightQuery.trim().length > 0) {
    const normalizeAr = (s: string) =>
      s
        .replace(/[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]/g, '')
        .replace(/[\u0671\u0622\u0623\u0625]/g, 'ا');
    const qNorm = normalizeAr(highlightQuery.trim());
    if (qNorm.length > 0) {
      return text.split(/(\s+)/).map((part, idx) => {
        if (part.trim().length > 0 && normalizeAr(part).includes(qNorm)) {
          return (
            <mark
              key={idx}
              className="bg-amber-300/80 dark:bg-amber-500/45 text-inherit rounded px-0.5"
            >
              {part}
            </mark>
          );
        }
        return <span key={idx}>{renderAyahWithLafzAlJalalah(part)}</span>;
      });
    }
  }

  return renderAyahWithLafzAlJalalah(text);
}

function toArabicIndic(value: number | string): string {
  const digits = ['٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'];
  return String(value).replace(/\d/g, (d) => digits[Number(d)] ?? d);
}

function buildEveryAyahUrl(
  reciterId: string,
  surah: number,
  ayah: number,
  lowDataSaver = false
): string {
  const s3 = String(surah).padStart(3, '0');
  const a3 = String(ayah).padStart(3, '0');
  const reciterEntry = MUSHAF_RECITERS.find((r) => r.id === reciterId);
  const folder = lowDataSaver && reciterEntry?.lowId ? reciterEntry.lowId : reciterId;
  return `https://everyayah.com/data/${folder}/${s3}${a3}.mp3`;
}

// Verified HTTP-200 reciter-specific Isti'adhah clips on everyayah.com (001000.mp3 / audhubillah.mp3)
const FALLBACK_BISMILLAH_URL = 'https://everyayah.com/data/Alafasy_128kbps/001001.mp3';
const FALLBACK_ISTIADHAH_URL = 'https://everyayah.com/data/Alafasy_128kbps/audhubillah.mp3';

const ISTIADHAH_CLIP_BY_RECITER: Record<string, string> = {
  Alafasy_128kbps: 'audhubillah.mp3',
  Husary_128kbps: '001000.mp3',
  Minshawy_Murattal_128kbps: '001000.mp3',
  Minshawy_Mujawwad_192kbps: '001000.mp3',
  Abdul_Basit_Murattal_192kbps: '001000.mp3',
  Abdul_Basit_Mujawwad_128kbps: '001000.mp3',
  Muhammad_Jibreel_128kbps: '001000.mp3',
  Ahmed_Neana_128kbps: '001000.mp3',
  Hudhaify_128kbps: '001000.mp3',
  'Saood_ash-Shuraym_128kbps': '001000.mp3',
  'Abdurrahmaan_As-Sudais_192kbps': '001000.mp3',
  'Yasser_Ad-Dussary_128kbps': '001000.mp3',
  'Abu_Bakr_Ash-Shaatree_128kbps': '001000.mp3',
  'Ahmed_ibn_Ali_al-Ajamy_128kbps_ketaballah.net': '001000.mp3',
  Muhammad_Ayyoub_128kbps: '001000.mp3',
  Ali_Jaber_64kbps: 'audhubillah.mp3',
  Salah_Al_Budair_128kbps: '001000.mp3',
  'Abdullaah_3awwaad_Al-Juhaynee_128kbps': '001000.mp3',
  Abdullah_Basfar_192kbps: '001000.mp3',
  Salaah_AbdulRahman_Bukhatir_128kbps: '001000.mp3',
  'warsh/warsh_yassin_al_jazaery_64kbps': '001000.mp3',
};

function buildIstiadhahUrl(reciterId: string): string {
  const clip = ISTIADHAH_CLIP_BY_RECITER[reciterId];
  if (clip) return `https://everyayah.com/data/${reciterId}/${clip}`;
  return FALLBACK_ISTIADHAH_URL;
}

export function Phase1PhoneSimulator({
  isDesktopApp = false,
}: { isDesktopApp?: boolean } = {}) {
  const [activeScreen, setActiveScreen] = useState<ActiveScreen>('home');

  // Theme & Appearance states
  const [phoneTheme, setPhoneTheme] = useState<PhoneTheme>('eye-comfort');
  const [colorTheme, setColorTheme] = useState<AppColorTheme>('teal');
  const [fontStyle, setFontStyle] = useState<FontStyle>('uthmani');
  const [islamicPatternEnabled, setIslamicPatternEnabled] = useState(true);
  const [islamicPatternStyle, setIslamicPatternStyle] =
    useState<IslamicPatternStyle>('classic');
  const [autoNightMode, setAutoNightMode] = useState(false);
  const [autoNightThreshold, setAutoNightThreshold] = useState(18);
  const [ambientLux, setAmbientLux] = useState(120);
  const [zoomScale, setZoomScale] = useState(1);
  const [keepScreenOn, setKeepScreenOn] = useState(true);
  const [hapticTurn, setHapticTurn] = useState(true);
  const [wifiOnly, setWifiOnly] = useState(false);
  const [autoCache, setAutoCache] = useState(true);
  const [dataSaverAudio, setDataSaverAudio] = useState<boolean>(() => {
    try {
      return localStorage.getItem('rafiq_audio_data_saver') === '1';
    } catch {
      return false;
    }
  });
  const handleToggleDataSaverAudio = useCallback((enabled: boolean) => {
    setDataSaverAudio(enabled);
    try {
      localStorage.setItem('rafiq_audio_data_saver', enabled ? '1' : '0');
    } catch {
      // ignore storage errors
    }
  }, []);
  const [autoPlayBismillah, setAutoPlayBismillah] = useState<boolean>(() => {
    try {
      const saved = localStorage.getItem('rafiq_auto_bismillah_v1');
      return saved === null ? true : saved === '1';
    } catch {
      return true;
    }
  });
  const handleToggleAutoPlayBismillah = useCallback((enabled: boolean) => {
    setAutoPlayBismillah(enabled);
    try {
      localStorage.setItem('rafiq_auto_bismillah_v1', enabled ? '1' : '0');
    } catch {
      // ignore storage errors
    }
  }, []);
  const [autoPlayIstiadhah, setAutoPlayIstiadhah] = useState<boolean>(() => {
    try {
      return localStorage.getItem('rafiq_auto_istiadhah_v1') === '1';
    } catch {
      return false;
    }
  });
  const handleToggleAutoPlayIstiadhah = useCallback((enabled: boolean) => {
    setAutoPlayIstiadhah(enabled);
    try {
      localStorage.setItem('rafiq_auto_istiadhah_v1', enabled ? '1' : '0');
    } catch {
      // ignore storage errors
    }
  }, []);
  const [sleepTimerMinutes, setSleepTimerMinutes] = useState<number>(0);
  const [sleepTimerRemainingSec, setSleepTimerRemainingSec] = useState<number>(0);
  const sleepTimerEndAtRef = useRef<number | null>(null);
  const [flipToSilence, setFlipToSilence] = useState(true);
  const [flashWithAdhan, setFlashWithAdhan] = useState(true);
  const [vibrateWithAdhan, setVibrateWithAdhan] = useState(true);
  const [shortAdhan, setShortAdhan] = useState(false);
  const [showNextPrayerNotif, setShowNextPrayerNotif] = useState(true);
  const [showDeveloperModal, setShowDeveloperModal] = useState(false);
  const [showWelcomeSplash, setShowWelcomeSplash] = useState(true);
  const [shareCardAyah, setShareCardAyah] = useState<ShareableAyahData | null>(null);
  const [showWidgetPreview, setShowWidgetPreview] = useState(false);
  const [welcomeProgress, setWelcomeProgress] = useState(0);

  useEffect(() => {
    if (!showWelcomeSplash) return;
    setWelcomeProgress(0);
    const totalMs = 2800;
    const start = Date.now();
    const interval = window.setInterval(() => {
      const elapsed = Date.now() - start;
      const pct = Math.min(100, Math.round((elapsed / totalMs) * 100));
      setWelcomeProgress(pct);
      if (elapsed >= totalMs) {
        window.clearInterval(interval);
        setShowWelcomeSplash(false);
      }
    }, 40);
    return () => window.clearInterval(interval);
  }, [showWelcomeSplash]);

  // Wird & Adhkar reminder state (persisted in localStorage)
  const [wirdEnabled, setWirdEnabled] = useState(() => {
    try {
      const saved = localStorage.getItem('rafiq_wird_enabled');
      return saved === null ? true : saved === '1';
    } catch {
      return true;
    }
  });
  const [wirdTime, setWirdTime] = useState(() => {
    try {
      return localStorage.getItem('rafiq_wird_time') || '20:00';
    } catch {
      return '20:00';
    }
  });
  const [wirdMessage, setWirdMessage] = useState(() => {
    try {
      return localStorage.getItem('rafiq_wird_message') || DEFAULT_WIRD_REMINDER_MESSAGE;
    } catch {
      return DEFAULT_WIRD_REMINDER_MESSAGE;
    }
  });
  const [wirdDays, setWirdDays] = useState<number[]>(() => {
    try {
      const raw = localStorage.getItem('rafiq_wird_days');
      if (raw) {
        const parsed = JSON.parse(raw) as number[];
        if (Array.isArray(parsed) && parsed.length > 0) return parsed;
      }
    } catch {
      // ignore parse failure
    }
    return ALL_WIRD_DAYS;
  });
  const [morningAdhkarEnabled, setMorningAdhkarEnabled] = useState(() => {
    try {
      return localStorage.getItem('rafiq_morning_adhkar_enabled') === '1';
    } catch {
      return false;
    }
  });
  const [morningAdhkarTime, setMorningAdhkarTime] = useState(() => {
    try {
      return localStorage.getItem('rafiq_morning_adhkar_time') || '06:00';
    } catch {
      return '06:00';
    }
  });
  const [eveningAdhkarEnabled, setEveningAdhkarEnabled] = useState(() => {
    try {
      return localStorage.getItem('rafiq_evening_adhkar_enabled') === '1';
    } catch {
      return false;
    }
  });
  const [eveningAdhkarTime, setEveningAdhkarTime] = useState(() => {
    try {
      return localStorage.getItem('rafiq_evening_adhkar_time') || '17:00';
    } catch {
      return '17:00';
    }
  });
  const [toastBanner, setToastBanner] = useState<string | null>(null);
  const [prayerPrefsVersion, setPrayerPrefsVersion] = useState(0);
  const [prayerNowMs, setPrayerNowMs] = useState(() => Date.now());
  const [activeAdhanBanner, setActiveAdhanBanner] = useState<{
    prayerName: string;
    timeText: string;
    muezzinName: string;
    audioUrl: string;
    isShortTakbir: boolean;
    isPlaying: boolean;
  } | null>(null);
  const adhanAlertAudioRef = useRef<HTMLAudioElement | null>(null);
  const adhanCutoffTimerRef = useRef<number | null>(null);
  const adhanWatchdogTimerRef = useRef<number | null>(null);
  const adhanAlertTokenRef = useRef(0);

  // Mushaf state
  const [currentPage, setCurrentPage] = useState<number>(1);
  const [mushafEdition, setMushafEdition] = useState<MushafEditionId>(() => {
    const validEditions: MushafEditionId[] = [
      'madinah-scanned',
      'madinah-digital',
      'tajweed-colored',
      'warsh',
      'qalun',
      'shubah',
      'dori',
      'soosi',
      'bazzi',
      'qunbul',
    ];
    try {
      const fromLocal = localStorage.getItem('rafiq_mushaf_edition');
      if (fromLocal && validEditions.includes(fromLocal as MushafEditionId)) {
        return fromLocal as MushafEditionId;
      }
      const fromSession = sessionStorage.getItem('rafiq_mushaf_edition');
      if (fromSession && validEditions.includes(fromSession as MushafEditionId)) {
        return fromSession as MushafEditionId;
      }
      const cookieMatch = document.cookie
        .split(';')
        .map((c) => c.trim())
        .find((c) => c.startsWith('rafiq_mushaf_edition='));
      const fromCookie = cookieMatch ? decodeURIComponent(cookieMatch.split('=')[1] || '') : '';
      if (fromCookie && validEditions.includes(fromCookie as MushafEditionId)) {
        return fromCookie as MushafEditionId;
      }
    } catch {
      // ignore storage failure
    }
    return 'madinah-scanned';
  });
  const [pageAyahs, setPageAyahs] = useState<MushafPageAyahItem[]>([]);
  const [madinahLines, setMadinahLines] = useState<MadinahPageLine[] | null>(null);
  const [digitalSearchQuery, setDigitalSearchQuery] = useState('');
  const [loadingPage, setLoadingPage] = useState<boolean>(false);
  const [downloadedMushafPages, setDownloadedMushafPages] = useState<
    Record<number, MushafPageItem>
  >({});
  const [mushafDownloading, setMushafDownloading] = useState(false);
  const [mushafDownloadProgress, setMushafDownloadProgress] = useState(0);

  // Mushaf View: page-only reading mode, tap to reveal controls, auto-hide after 4s
  const [mushafControlsVisible, setMushafControlsVisible] = useState(false);
  const [mushafControlsTick, setMushafControlsTick] = useState(0);
  const [scrubberPage, setScrubberPage] = useState<number | null>(null);
  const [showPageJumpInput, setShowPageJumpInput] = useState(false);
  const [quickPageDraft, setQuickPageDraft] = useState('');
  const mushafScrollRef = useRef<HTMLDivElement | null>(null);
  const swipeStartRef = useRef<{ x: number; y: number; pointerId?: number } | null>(null);
  const pinchStartRef = useRef<{ dist: number; scale: number } | null>(null);
  const suppressAyahClickRef = useRef(false);

  // Mushaf Audio & Advanced Repeat
  const [selectedReciterId, setSelectedReciterId] = useState<string>(() => {
    try {
      const saved = window.localStorage.getItem('rafiq_selected_reciter_v1');
      if (saved && MUSHAF_RECITERS.some((r) => r.id === saved)) return saved;
    } catch {
      // ignore storage errors
    }
    return MUSHAF_RECITERS[0].id;
  });
  const [favoriteReciterIds, setFavoriteReciterIds] = useState<string[]>(() => {
    try {
      const raw = window.localStorage.getItem('rafiq_favorite_reciters_v1');
      if (raw) {
        const parsed = JSON.parse(raw);
        if (Array.isArray(parsed)) {
          return parsed.filter(
            (id): id is string =>
              typeof id === 'string' && MUSHAF_RECITERS.some((r) => r.id === id)
          );
        }
      }
    } catch {
      // ignore storage errors
    }
    return [];
  });
  const [showReciterPicker, setShowReciterPicker] = useState<boolean>(false);
  const [reciterSearchQuery, setReciterSearchQuery] = useState<string>('');
  const [reciterFilter, setReciterFilter] = useState<'all' | 'favorites' | 'hafs' | 'warsh' | 'mujawwad' | 'muallim'>('all');
  const [playingAyahKey, setPlayingAyahKey] = useState<string | null>(null);
  const [isAyahAudioPlaying, setIsAyahAudioPlaying] = useState(false);
  const [repeatMode, setRepeatMode] = useState<RepeatMode>('off');
  const [repeatStartAyah, setRepeatStartAyah] = useState<number>(1);
  const [repeatEndAyah, setRepeatEndAyah] = useState<number>(1);
  const [repeatCountTarget, setRepeatCountTarget] = useState<number>(3);
  const [currentRepeatCount, setCurrentRepeatCount] = useState<number>(0);
  const [continueAfterRepeat, setContinueAfterRepeat] = useState<boolean>(true);
  const [autoPlayNextSurah] = useState<boolean>(true);
  const [showRepeatSheet, setShowRepeatSheet] = useState<boolean>(false);
  const [playbackSpeed, setPlaybackSpeed] = useState<number>(1.0);
  const [repeatEachAyahCount, setRepeatEachAyahCount] = useState<number>(1);
  const [playSelectedOnly, setPlaySelectedOnly] = useState<boolean>(false);
  const [repeatToSurahNumber, setRepeatToSurahNumber] = useState<number | null>(null);
  const currentAyahRepeatRef = useRef<number>(0);

  const ayahAudioRef = useRef<HTMLAudioElement | null>(null);
  const audioPlaybackTokenRef = useRef<number>(0);
  const isPlayingContinuationTailRef = useRef<boolean>(false);
  const bismillahPauseTimerRef = useRef<number | null>(null);
  const sessionPlayedIstiadhahRef = useRef<boolean>(false);
  const downloadedPagesRef = useRef<Record<number, MushafPageItem>>({});
  downloadedPagesRef.current = downloadedMushafPages;

  // Ayah Quick-Action Menu, Mutashabihat & Tafsir Sheet
  const [selectedQuickAyah, setSelectedQuickAyah] = useState<MushafPageAyahItem | null>(null);
  const [repeatTargetSurah, setRepeatTargetSurah] = useState<{
    surahNumber: number;
    surahNameAr: string;
    ayahCount: number;
  } | null>(null);
  const [mutashabihatAyah, setMutashabihatAyah] = useState<MushafPageAyahItem | null>(null);
  const [tafsirAyah, setTafsirAyah] = useState<MushafPageAyahItem | null>(null);
  const [tafsirBookId, setTafsirBookId] = useState<TafsirBookId>('shaarawy');
  const [liveTafsirText, setLiveTafsirText] = useState<string>('');
  const [loadingTafsir, setLoadingTafsir] = useState<boolean>(false);
  const [showSurahPickerModal, setShowSurahPickerModal] = useState<boolean>(false);
  const [mushafIndexTab, setMushafIndexTab] = useState<'surahs' | 'juz' | 'bookmarks'>('surahs');
  const [surahPickerSearch, setSurahPickerSearch] = useState<string>('');
  const [pageBookmarks, setPageBookmarks] = useState<
    Array<{ page: number; surahNameAr: string; savedAt: string }>
  >(() => {
    try {
      const raw = localStorage.getItem('rafiq_mushaf_page_bookmarks_v1');
      if (!raw) return [];
      const parsed = JSON.parse(raw);
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  });
  const togglePageBookmark = useCallback((pageNum: number, surahName: string) => {
    setPageBookmarks((prev) => {
      const exists = prev.some((b) => b.page === pageNum);
      const next = exists
        ? prev.filter((b) => b.page !== pageNum)
        : [
            { page: pageNum, surahNameAr: surahName, savedAt: new Date().toLocaleDateString('ar-EG') },
            ...prev,
          ];
      try {
        localStorage.setItem('rafiq_mushaf_page_bookmarks_v1', JSON.stringify(next));
      } catch {
        // ignore storage quota
      }
      return next;
    });
  }, []);
  const JUZ_START_PAGES = useMemo(
    () => [
      1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
      201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
      402, 422, 442, 462, 482, 502, 522, 542, 562, 582,
    ],
    []
  );
  const [showMultiSurahPlayModal, setShowMultiSurahPlayModal] = useState<boolean>(false);
  const currentPageRef = useRef<number>(1);
  currentPageRef.current = currentPage;

  const repeatConfigRef = useRef({
    repeatMode: 'off' as RepeatMode,
    repeatStartAyah: 1,
    repeatEndAyah: 1,
    repeatCountTarget: 3,
    currentRepeatCount: 0,
    continueAfterRepeat: true,
    autoPlayNextSurah: true,
    repeatSurahNumber: null as number | null,
    repeatToSurahNumber: null as number | null,
    repeatEachAyahCount: 1,
    playbackSpeed: 1.0,
    playSelectedOnly: false,
    selectedReciterId: MUSHAF_RECITERS[0].id as string,
    dataSaverAudio: false,
    autoPlayBismillah: true,
    autoPlayIstiadhah: false,
  });
  repeatConfigRef.current = {
    repeatMode,
    repeatStartAyah,
    repeatEndAyah,
    repeatCountTarget,
    currentRepeatCount,
    continueAfterRepeat: !playSelectedOnly && continueAfterRepeat,
    autoPlayNextSurah,
    repeatSurahNumber: repeatTargetSurah?.surahNumber ?? repeatConfigRef.current.repeatSurahNumber,
    repeatToSurahNumber: repeatToSurahNumber ?? repeatTargetSurah?.surahNumber ?? repeatConfigRef.current.repeatSurahNumber,
    repeatEachAyahCount,
    playbackSpeed,
    playSelectedOnly,
    selectedReciterId,
    dataSaverAudio,
    autoPlayBismillah,
    autoPlayIstiadhah,
  };
  const pageAyahsRef = useRef<MushafPageAyahItem[]>([]);
  pageAyahsRef.current = pageAyahs;

  // Favorites
  const [favorites, setFavorites] = useState<FavoriteAyahItem[]>(() =>
    loadFavoriteAyahs()
  );

  // Adhkar daily count
  const [todayAdhkarCount, setTodayAdhkarCount] = useState(18);

  // Radio state
  const [selectedLiveStation, setSelectedLiveStation] = useState<LiveStationItem>(
    LIVE_RADIO_STATIONS[0]
  );
  const [isPlayingLive, setIsPlayingLive] = useState(false);
  const [connState, setConnState] =
    useState<RadioConnectionState>('جاهز للتشغيل');
  const [linkAttempt, setLinkAttempt] = useState(1);
  const [radioErrorNote, setRadioErrorNote] = useState<string | null>(null);
  const radioAudioRef = useRef<HTMLAudioElement | null>(null);
  const [cachedSurahs, setCachedSurahs] = useState<CachedSurahEntry[]>([]);

  const isAutoNightActive = autoNightMode && ambientLux <= autoNightThreshold;
  const effectiveTheme: PhoneTheme = isAutoNightActive ? 'dark' : phoneTheme;
  const isDark = effectiveTheme === 'dark' || effectiveTheme === 'amoled';

  const palette: PhonePalette = useMemo(() => {
    const primaryBgMap: Record<AppColorTheme, string> = {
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
    const primaryBg = primaryBgMap[colorTheme] ?? 'bg-[#0B4F44]';

    if (isDark) {
      return {
        bg: effectiveTheme === 'amoled' ? 'bg-black' : 'bg-[#0B1118]',
        surface: effectiveTheme === 'amoled' ? 'bg-[#0D1117]' : 'bg-[#131C26]',
        card:
          effectiveTheme === 'amoled'
            ? 'bg-[#0D1117] border-[#D4AF37]/25'
            : 'bg-[#131C26] border-[#D4AF37]/30',
        text: 'text-slate-100',
        muted: 'text-slate-400',
        accent: 'text-emerald-400',
        chipActive: `${primaryBg} text-white`,
        chipIdle: 'bg-slate-800 text-slate-300 hover:bg-slate-700',
        primaryBg,
      };
    }

    if (effectiveTheme === 'parchment') {
      return {
        bg: 'bg-[#EFE3C8]',
        surface: 'bg-[#F8EED8]',
        card: 'bg-[#F8EED8] border-[#B68932]/40',
        text: 'text-[#2C2113]',
        muted: 'text-[#6E593F]',
        accent: 'text-[#0B5D4E]',
        chipActive: `${primaryBg} text-white`,
        chipIdle: 'bg-[#E5D3AC] text-[#4E3D26] hover:bg-[#DAC598]',
        primaryBg,
      };
    }

    if (effectiveTheme === 'mint') {
      return {
        bg: 'bg-[#EBF4F0]',
        surface: 'bg-[#F6FBF8]',
        card: 'bg-[#F6FBF8] border-[#6EA893]/40',
        text: 'text-[#132A22]',
        muted: 'text-[#4B6B5F]',
        accent: 'text-[#0B5D4E]',
        chipActive: `${primaryBg} text-white`,
        chipIdle: 'bg-[#DCECE5] text-[#224A3C] hover:bg-[#CFE3DA]',
        primaryBg,
      };
    }

    if (effectiveTheme === 'alazhar') {
      return {
        bg: 'bg-[#EEF3EA]',
        surface: 'bg-[#F7FAF4]',
        card: 'bg-[#F7FAF4] border-[#3F6B4B]/40',
        text: 'text-[#16291C]',
        muted: 'text-[#47614E]',
        accent: 'text-[#1E5631]',
        chipActive: 'bg-[#1E5631] text-white',
        chipIdle: 'bg-[#DFE9DA] text-[#21452C] hover:bg-[#D1DFCB]',
        primaryBg: 'bg-[#1E5631]',
      };
    }

    if (effectiveTheme === 'shamarly') {
      return {
        bg: 'bg-[#F7EFDD]',
        surface: 'bg-[#FCF6E8]',
        card: 'bg-[#FCF6E8] border-[#B48A3B]/45',
        text: 'text-[#281F12]',
        muted: 'text-[#6A5739]',
        accent: 'text-[#875B12]',
        chipActive: 'bg-[#7A5210] text-white',
        chipIdle: 'bg-[#ECE0C4] text-[#4A3A20] hover:bg-[#E1D2AE]',
        primaryBg: 'bg-[#7A5210]',
      };
    }

    if (effectiveTheme === 'andalus') {
      return {
        bg: 'bg-[#F2ECDD]',
        surface: 'bg-[#F8F3E8]',
        card: 'bg-[#F8F3E8] border-[#1F6A56]/45',
        text: 'text-[#192822]',
        muted: 'text-[#4A6258]',
        accent: 'text-[#125543]',
        chipActive: 'bg-[#125543] text-white',
        chipIdle: 'bg-[#E1EBDF] text-[#1D4E40] hover:bg-[#D3E1D1]',
        primaryBg: 'bg-[#125543]',
      };
    }

    if (effectiveTheme === 'light') {
      return {
        bg: 'bg-slate-50',
        surface: 'bg-white',
        card: 'bg-white border-slate-200',
        text: 'text-slate-900',
        muted: 'text-slate-500',
        accent: 'text-teal-700',
        chipActive: `${primaryBg} text-white`,
        chipIdle: 'bg-slate-100 text-slate-700 hover:bg-slate-200',
        primaryBg,
      };
    }

    return {
      bg: 'bg-[#F5EFE0]',
      surface: 'bg-[#FAF6EB]',
      card: 'bg-[#FAF6EB] border-[#C9A243]/40',
      text: 'text-[#24201A]',
      muted: 'text-[#665B4B]',
      accent: 'text-[#0B5D4E]',
      chipActive: `${primaryBg} text-white`,
      chipIdle: 'bg-[#EBE0C7] text-[#4E4232] hover:bg-[#E1D4B4]',
      primaryBg,
    };
  }, [colorTheme, effectiveTheme, isDark]);

  const showNotice = useCallback((msg: string) => {
    setToastBanner(msg);
    setTimeout(() => {
      setToastBanner((curr) => (curr === msg ? null : curr));
    }, 3200);
  }, []);

  const requestDesktopNotifPermission = useCallback(() => {
    if (typeof window !== 'undefined' && 'Notification' in window) {
      if (Notification.permission === 'default') {
        Notification.requestPermission().catch(() => {});
      }
    }
  }, []);

  const fireDesktopAndInAppReminder = useCallback(
    (title: string, body: string, tag: string, targetScreen?: 'mushaf' | 'adhkar') => {
      showNotice(`${title}: ${body}`);
      if (typeof window !== 'undefined' && 'Notification' in window) {
        if (Notification.permission === 'granted') {
          try {
            const notif = new Notification(title, { body, tag });
            notif.onclick = () => {
              window.focus();
              if (targetScreen) {
                if (targetScreen === 'mushaf') setShowSurahPickerModal(false);
                setActiveScreen(targetScreen);
              }
            };
          } catch {
            // ignore notification errors in restricted contexts
          }
        } else if (Notification.permission === 'default') {
          Notification.requestPermission()
            .then((perm) => {
              if (perm === 'granted') {
                try {
                  new Notification(title, { body, tag });
                } catch {
                  // ignore
                }
              }
            })
            .catch(() => {});
        }
      }
    },
    [showNotice]
  );

  useEffect(() => {
    try {
      localStorage.setItem('rafiq_wird_enabled', wirdEnabled ? '1' : '0');
      localStorage.setItem('rafiq_wird_time', wirdTime);
      localStorage.setItem('rafiq_wird_message', wirdMessage);
      localStorage.setItem('rafiq_wird_days', JSON.stringify(wirdDays));
      localStorage.setItem('rafiq_morning_adhkar_enabled', morningAdhkarEnabled ? '1' : '0');
      localStorage.setItem('rafiq_morning_adhkar_time', morningAdhkarTime);
      localStorage.setItem('rafiq_evening_adhkar_enabled', eveningAdhkarEnabled ? '1' : '0');
      localStorage.setItem('rafiq_evening_adhkar_time', eveningAdhkarTime);
    } catch {
      // ignore storage errors
    }
  }, [
    wirdEnabled,
    wirdTime,
    wirdMessage,
    wirdDays,
    morningAdhkarEnabled,
    morningAdhkarTime,
    eveningAdhkarEnabled,
    eveningAdhkarTime,
  ]);

  const stopAdhanAlert = useCallback(() => {
    adhanAlertTokenRef.current += 1;
    if (adhanWatchdogTimerRef.current !== null) {
      window.clearTimeout(adhanWatchdogTimerRef.current);
      adhanWatchdogTimerRef.current = null;
    }
    if (adhanCutoffTimerRef.current !== null) {
      window.clearTimeout(adhanCutoffTimerRef.current);
      adhanCutoffTimerRef.current = null;
    }
    if (adhanAlertAudioRef.current) {
      adhanAlertAudioRef.current.onended = null;
      adhanAlertAudioRef.current.onerror = null;
      adhanAlertAudioRef.current.oncanplay = null;
      adhanAlertAudioRef.current.onplaying = null;
      adhanAlertAudioRef.current.ontimeupdate = null;
      adhanAlertAudioRef.current.pause();
      adhanAlertAudioRef.current.currentTime = 0;
    }
    setActiveAdhanBanner(null);
    closeAdhanWebNotification();
  }, []);

  const pauseCompetingAudio = useCallback(() => {
    audioPlaybackTokenRef.current += 1;
    isPlayingContinuationTailRef.current = false;
    if (bismillahPauseTimerRef.current !== null) {
      window.clearTimeout(bismillahPauseTimerRef.current);
      bismillahPauseTimerRef.current = null;
    }
    if (ayahAudioRef.current) {
      ayahAudioRef.current.onended = null;
      ayahAudioRef.current.onerror = null;
      ayahAudioRef.current.pause();
      ayahAudioRef.current.currentTime = 0;
    }
    setIsAyahAudioPlaying(false);
    if (radioAudioRef.current) {
      radioAudioRef.current.pause();
    }
    setIsPlayingLive(false);
    adhanAlertTokenRef.current += 1;
    if (adhanWatchdogTimerRef.current !== null) {
      window.clearTimeout(adhanWatchdogTimerRef.current);
      adhanWatchdogTimerRef.current = null;
    }
    if (adhanCutoffTimerRef.current !== null) {
      window.clearTimeout(adhanCutoffTimerRef.current);
      adhanCutoffTimerRef.current = null;
    }
    if (adhanAlertAudioRef.current) {
      adhanAlertAudioRef.current.onended = null;
      adhanAlertAudioRef.current.onerror = null;
      adhanAlertAudioRef.current.oncanplay = null;
      adhanAlertAudioRef.current.onplaying = null;
      adhanAlertAudioRef.current.ontimeupdate = null;
      adhanAlertAudioRef.current.pause();
    }
  }, []);

  const tafsirSpeech = useArabicTafsirSpeech(pauseCompetingAudio);

  const playAdhanAlert = useCallback(
    (prayer: string, time: string, muezzin: string, audioUrl?: string, enforceShortCutoff = false) => {
      pauseCompetingAudio();
      tafsirSpeech.stop();
      triggerAdhanWebNotification(prayer, time, muezzin);
      const token = ++adhanAlertTokenRef.current;

      let shortFromStorage = false;
      try {
        shortFromStorage = localStorage.getItem(ADHAN_STORAGE_KEYS.SHORT_TAKBIRS) === 'true';
      } catch {
        shortFromStorage = false;
      }
      const isShort =
        enforceShortCutoff ||
        shortAdhan ||
        shortFromStorage ||
        muezzin.includes('التكبيرات') ||
        muezzin.includes('مختصر');

      const matchedVoice = MUEZZINS.find(
        (v) => (audioUrl && v.audioUrl === audioUrl) || v.name === muezzin
      );
      const syncCachedSrc = isShort
        ? LOCAL_FALLBACK_ADHAN_URL
        : matchedVoice
          ? peekCachedMuezzinObjectUrl(matchedVoice.id)
          : null;
      const fallbackRemoteUrl = audioUrl || LOCAL_FALLBACK_ADHAN_URL;

      const audio = adhanAlertAudioRef.current ?? new Audio();
      adhanAlertAudioRef.current = audio;
      audio.volume = 1.0;
      audio.preload = 'auto';

      let fallbackAttempted = false;
      const clearWatchdog = () => {
        if (adhanWatchdogTimerRef.current !== null) {
          window.clearTimeout(adhanWatchdogTimerRef.current);
          adhanWatchdogTimerRef.current = null;
        }
      };

      const startSource = (src: string, isOfflineSource: boolean) => {
        if (adhanAlertTokenRef.current !== token) return;
        clearWatchdog();
        audio.onended = null;
        audio.onerror = null;
        audio.oncanplay = null;
        audio.onplaying = null;
        audio.ontimeupdate = null;
        audio.pause();
        prepareAudioForLoudPlayback(audio, src, 'adhan');
        audio.src = src;
        audio.currentTime = 0;

        audio.oncanplay = () => clearWatchdog();
        audio.onplaying = () => {
          clearWatchdog();
          setActiveAdhanBanner((curr) =>
            curr ? { ...curr, isPlaying: true } : null
          );
        };
        audio.onended = () => {
          if (adhanAlertTokenRef.current !== token) return;
          clearWatchdog();
          if (adhanCutoffTimerRef.current !== null) {
            window.clearTimeout(adhanCutoffTimerRef.current);
            adhanCutoffTimerRef.current = null;
          }
          setActiveAdhanBanner((curr) =>
            curr ? { ...curr, isPlaying: false } : null
          );
        };
        audio.onerror = () => {
          if (adhanAlertTokenRef.current !== token) return;
          clearWatchdog();
          if (!isOfflineSource && !fallbackAttempted && src !== LOCAL_FALLBACK_ADHAN_URL) {
            fallbackAttempted = true;
            startSource(LOCAL_FALLBACK_ADHAN_URL, true);
            return;
          }
          if (adhanCutoffTimerRef.current !== null) {
            window.clearTimeout(adhanCutoffTimerRef.current);
            adhanCutoffTimerRef.current = null;
          }
          setActiveAdhanBanner((curr) =>
            curr ? { ...curr, isPlaying: false } : null
          );
        };

        if (!isOfflineSource && src !== LOCAL_FALLBACK_ADHAN_URL) {
          adhanWatchdogTimerRef.current = window.setTimeout(() => {
            if (adhanAlertTokenRef.current === token && !fallbackAttempted && audio.readyState < 2) {
              fallbackAttempted = true;
              startSource(LOCAL_FALLBACK_ADHAN_URL, true);
            }
          }, 4500);
        }

        if (isShort) {
          audio.ontimeupdate = () => {
            if (audio.currentTime >= 21.15) {
              audio.ontimeupdate = null;
              audio.pause();
              audio.currentTime = 0;
              setActiveAdhanBanner((curr) =>
                curr ? { ...curr, isPlaying: false } : null
              );
            }
          };
          if (adhanCutoffTimerRef.current !== null) {
            window.clearTimeout(adhanCutoffTimerRef.current);
          }
          adhanCutoffTimerRef.current = window.setTimeout(() => {
            if (adhanAlertAudioRef.current) {
              adhanAlertAudioRef.current.ontimeupdate = null;
              adhanAlertAudioRef.current.pause();
              adhanAlertAudioRef.current.currentTime = 0;
            }
            setActiveAdhanBanner((curr) =>
              curr ? { ...curr, isPlaying: false } : null
            );
          }, 24000);
        } else {
          audio.ontimeupdate = null;
        }

        audio.play().catch(() => {
          if (adhanAlertTokenRef.current !== token) return;
          if (!isOfflineSource && !fallbackAttempted && src !== LOCAL_FALLBACK_ADHAN_URL) {
            fallbackAttempted = true;
            startSource(LOCAL_FALLBACK_ADHAN_URL, true);
            return;
          }
          setActiveAdhanBanner((curr) =>
            curr ? { ...curr, isPlaying: false } : null
          );
        });
      };

      setActiveAdhanBanner({
        prayerName: prayer,
        timeText: time,
        muezzinName: muezzin,
        audioUrl: syncCachedSrc || fallbackRemoteUrl,
        isShortTakbir: isShort,
        isPlaying: true,
      });

      if (syncCachedSrc) {
        startSource(syncCachedSrc, true);
      } else if (matchedVoice) {
        void resolveBestMuezzinAudioSrc(matchedVoice).then(({ src, isOfflineCached }) => {
          if (adhanAlertTokenRef.current !== token) return;
          setActiveAdhanBanner((curr) => (curr ? { ...curr, audioUrl: src } : null));
          startSource(src, isOfflineCached);
        });
      } else {
        startSource(fallbackRemoteUrl, fallbackRemoteUrl === LOCAL_FALLBACK_ADHAN_URL);
      }
    },
    [pauseCompetingAudio, shortAdhan, tafsirSpeech]
  );

  const handlePrayerPrefsChange = useCallback(() => {
    setPrayerPrefsVersion((v) => v + 1);
  }, []);

  const handleTriggerAdhanHeadsUp = useCallback(
    (prayer: string, time: string, muezzin: string, audioUrl?: string) => {
      playAdhanAlert(prayer, time, muezzin, audioUrl, false);
    },
    [playAdhanAlert]
  );

  useEffect(() => {
    return () => {
      if (adhanWatchdogTimerRef.current !== null) {
        window.clearTimeout(adhanWatchdogTimerRef.current);
      }
      if (adhanCutoffTimerRef.current !== null) {
        window.clearTimeout(adhanCutoffTimerRef.current);
      }
      ayahAudioRef.current?.pause();
      radioAudioRef.current?.pause();
      adhanAlertAudioRef.current?.pause();
    };
  }, []);

  useEffect(() => {
    const id = window.setInterval(() => {
      setPrayerNowMs(Date.now());
    }, 1000);
    return () => window.clearInterval(id);
  }, []);

  const homeDayKey = useMemo(() => {
    const d = new Date(prayerNowMs);
    return `${d.getFullYear()}-${d.getMonth()}-${d.getDate()}`;
  }, [prayerNowMs]);

  const homeScheduleCacheRef = useRef<{
    version: number;
    dayKey: string;
    status: ReturnType<typeof calculatePrayerStatus> | null;
  }>({ version: -1, dayKey: '', status: null });

  const homePrayerStatus = useMemo(() => {
    const cached = homeScheduleCacheRef.current;
    let base = cached.status;
    if (
      !base ||
      cached.version !== prayerPrefsVersion ||
      cached.dayKey !== homeDayKey ||
      prayerNowMs >= base.nextPrayer.timeEpochMs
    ) {
      const saved = loadSavedPrayerPrefs();
      base = calculatePrayerStatus(saved, saved.manualOffsets.dhuhr, new Date(prayerNowMs));
      homeScheduleCacheRef.current = {
        version: prayerPrefsVersion,
        dayKey: homeDayKey,
        status: base,
      };
    }
    const secondsLeft = Math.max(0, Math.floor((base.nextPrayer.timeEpochMs - prayerNowMs) / 1000));
    return {
      ...base,
      secondsLeft,
      formattedCountdown: formatCountdownSeconds(secondsLeft),
    };
  }, [prayerPrefsVersion, homeDayKey, prayerNowMs]);

  useEffect(() => {
    if (!showNextPrayerNotif) {
      closeOngoingWebNotification();
      return;
    }
    syncOngoingWebNotification(
      homePrayerStatus.nextPrayer.nameAr,
      homePrayerStatus.nextPrayerTimeText,
      homePrayerStatus.formattedCountdown,
      homePrayerStatus.cityNameAr
    );
  }, [
    showNextPrayerNotif,
    homePrayerStatus.nextPrayer.nameAr,
    homePrayerStatus.nextPrayerTimeText,
    homePrayerStatus.cityNameAr,
    Math.floor(homePrayerStatus.secondsLeft / 60),
  ]);

  // تشغيل الأذان تلقائياً في المقدمة عندما يحين موعد الصلاة المفعّلة في هذا اليوم
  useEffect(() => {
    const saved = loadSavedPrayerPrefs();
    let lastFired = 0;
    try {
      lastFired = Number(localStorage.getItem(ADHAN_STORAGE_KEYS.LAST_FIRED_EPOCH) || '0') || 0;
    } catch {
      lastFired = 0;
    }
    const due = findDueAdhanPrayer(saved, saved.manualOffsets.dhuhr, lastFired, new Date(prayerNowMs), 90);
    if (!due) return;
    try {
      localStorage.setItem(ADHAN_STORAGE_KEYS.LAST_FIRED_EPOCH, String(due.timeEpochMs));
    } catch {
      // ignore storage error
    }
    const voice = resolveMuezzinForPrayer(due.id, saved, shortAdhan);
    playAdhanAlert(
      due.nameAr,
      formatTime12h(due.timeHm),
      voice.name,
      voice.audioUrl,
      voice.id === 'short_takbir'
    );
  }, [Math.floor(prayerNowMs / 5000), prayerPrefsVersion, shortAdhan, playAdhanAlert]);

  // فحص مواعيد تذكير الورد اليومي وأذكار الصباح والمساء كل دقيقة وإرسال إشعار سطح المكتب/المتصفح
  useEffect(() => {
    const now = new Date(prayerNowMs);
    const minuteKey = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(
      now.getDate()
    ).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
    const currentHm = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;

    if (wirdEnabled && wirdDays.includes(now.getDay()) && currentHm === wirdTime) {
      let lastKey = '';
      try {
        lastKey = localStorage.getItem('rafiq_last_wird_notif_min') || '';
      } catch {
        lastKey = '';
      }
      if (lastKey !== minuteKey) {
        try {
          localStorage.setItem('rafiq_last_wird_notif_min', minuteKey);
        } catch {
          // ignore
        }
        fireDesktopAndInAppReminder(
          'موعد وردك اليومي من القرآن الكريم',
          wirdMessage.trim() || DEFAULT_WIRD_REMINDER_MESSAGE,
          'rafiq-wird-reminder',
          'mushaf'
        );
      }
    }

    if (morningAdhkarEnabled && currentHm === morningAdhkarTime) {
      let lastKey = '';
      try {
        lastKey = localStorage.getItem('rafiq_last_morning_adhkar_min') || '';
      } catch {
        lastKey = '';
      }
      if (lastKey !== minuteKey) {
        try {
          localStorage.setItem('rafiq_last_morning_adhkar_min', minuteKey);
        } catch {
          // ignore
        }
        fireDesktopAndInAppReminder(
          'موعد أذكار الصباح',
          'أصبحنا وأصبح الملك لله — لا تنسَ قراءة أذكار الصباح لتحصين يومك بالذكر والبركة.',
          'rafiq-morning-adhkar',
          'adhkar'
        );
      }
    }

    if (eveningAdhkarEnabled && currentHm === eveningAdhkarTime) {
      let lastKey = '';
      try {
        lastKey = localStorage.getItem('rafiq_last_evening_adhkar_min') || '';
      } catch {
        lastKey = '';
      }
      if (lastKey !== minuteKey) {
        try {
          localStorage.setItem('rafiq_last_evening_adhkar_min', minuteKey);
        } catch {
          // ignore
        }
        fireDesktopAndInAppReminder(
          'موعد أذكار المساء',
          'أمسينا وأمسى الملك لله — حافظ على أذكار المساء لتنعم بالسكينة والطمأنينة.',
          'rafiq-evening-adhkar',
          'adhkar'
        );
      }
    }
  }, [
    Math.floor(prayerNowMs / 10000),
    wirdEnabled,
    wirdDays,
    wirdTime,
    wirdMessage,
    morningAdhkarEnabled,
    morningAdhkarTime,
    eveningAdhkarEnabled,
    eveningAdhkarTime,
    fireDesktopAndInAppReminder,
  ]);

  const homeFivePrayers = useMemo(
    () =>
      homePrayerStatus.dailyTimes
        .filter((p) => p.id !== 'sunrise')
        .map((p) => ({
          id: p.id,
          label: p.nameAr,
          time: p.timeHm,
          isNext: p.isNext,
        })),
    [homePrayerStatus.dailyTimes]
  );

  // تحميل وحفظ أصوات المؤذنين المختارين تلقائياً في المتصفح للتشغيل بدون إنترنت
  useEffect(() => {
    const saved = loadSavedPrayerPrefs();
    const ids = shortAdhan ? ['short_takbir'] : Object.values(saved.prayerMuezzinIds);
    scanCachedMuezzins()
      .then(() => preCacheMuezzinIds(ids))
      .catch(() => {});
  }, [prayerPrefsVersion, shortAdhan]);

  // Load cached Mushaf on mount
  useEffect(() => {
    loadCachedMushafPages()
      .then((map) => setDownloadedMushafPages(map))
      .catch(() => {});
  }, []);

  const handleChangeMushafEdition = useCallback(
    (edition: MushafEditionId) => {
      setMushafEdition(edition);
      try {
        localStorage.setItem('rafiq_mushaf_edition', edition);
      } catch {
        // ignore storage error
      }
      try {
        sessionStorage.setItem('rafiq_mushaf_edition', edition);
      } catch {
        // ignore sessionStorage error
      }
      try {
        document.cookie = `rafiq_mushaf_edition=${encodeURIComponent(edition)}; max-age=31536000; path=/; SameSite=Lax`;
      } catch {
        // ignore cookie error
      }
      const meta = APPROVED_MUSHAF_EDITIONS.find((e) => e.id === edition);
      if (meta) {
        showNotice(`تم حفظ وتثبيت: ${meta.shortLabel}`);
      }
    },
    [showNotice]
  );

  // Fetch current page ayahs & layout for the active Mushaf edition (0ms on cache hit + adjacent prefetch)
  useEffect(() => {
    const syncHit = getCachedPageByEditionSync(
      currentPage,
      mushafEdition,
      downloadedMushafPages
    );
    const hasPlayingAyahOnPage = Boolean(
      playingAyahKey &&
        syncHit?.ayahs.some(
          (a) => `${a.surahNumber}_${a.numberInSurah}` === playingAyahKey
        )
    );
    if (mushafScrollRef.current && !hasPlayingAyahOnPage) {
      mushafScrollRef.current.scrollTop = 0;
    }
    if (syncHit) {
      setPageAyahs(syncHit.ayahs);
      setMadinahLines(syncHit.madinahLines);
      setLoadingPage(false);
      prefetchAdjacentPagesByEdition(currentPage, mushafEdition, downloadedMushafPages);
      return;
    }

    let cancelled = false;
    setLoadingPage(true);
    fetchPageByEdition(currentPage, mushafEdition, downloadedMushafPages)
      .then((res) => {
        if (!cancelled) {
          setPageAyahs(res.ayahs);
          setMadinahLines(res.madinahLines);
          prefetchAdjacentPagesByEdition(currentPage, mushafEdition, downloadedMushafPages);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setPageAyahs([]);
          setMadinahLines(null);
        }
      })
      .finally(() => {
        if (!cancelled) setLoadingPage(false);
      });
    return () => {
      cancelled = true;
    };
  }, [currentPage, mushafEdition, downloadedMushafPages]);

  // Fetch tafsir text when Tafsir bottom sheet opens or book changes
  useEffect(() => {
    if (!tafsirAyah) return;
    let cancelled = false;
    setLoadingTafsir(true);
    fetchSingleAyahTafsir(
      tafsirAyah.surahNumber,
      tafsirAyah.numberInSurah,
      tafsirBookId
    )
      .then((txt) => {
        if (!cancelled) setLiveTafsirText(txt);
      })
      .catch(() => {
        if (!cancelled) {
          setLiveTafsirText(
            resolveAyahTafsirText(
              tafsirAyah.surahNumber,
              tafsirAyah.numberInSurah,
              tafsirBookId,
              tafsirAyah.surahNameAr,
              tafsirAyah.textUthmani
            )
          );
        }
      })
      .finally(() => {
        if (!cancelled) setLoadingTafsir(false);
      });
    return () => {
      cancelled = true;
    };
  }, [tafsirAyah, tafsirBookId]);

  const playSurahAyah = useCallback(
    async (
      surahNumber: number,
      ayahNumber: number,
      reciterIdOverride?: string,
      targetPageHint?: number,
      skipBismillah = false
    ) => {
      const myToken = ++audioPlaybackTokenRef.current;
      if (bismillahPauseTimerRef.current !== null) {
        window.clearTimeout(bismillahPauseTimerRef.current);
        bismillahPauseTimerRef.current = null;
      }
      tafsirSpeech.stop();
      if (radioAudioRef.current) {
        radioAudioRef.current.pause();
      }
      setIsPlayingLive(false);

      const reciter = reciterIdOverride ?? repeatConfigRef.current.selectedReciterId;
      const surahEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === surahNumber);
      const maxAyahs = surahEntry?.ayahCount ?? 7;
      const safeAyah = Math.max(1, Math.min(maxAyahs, ayahNumber));
      const key = `${surahNumber}_${safeAyah}`;
      const useLowData = repeatConfigRef.current.dataSaverAudio;
      const url = buildEveryAyahUrl(reciter, surahNumber, safeAyah, useLowData);
      const fallbackUrl = buildEveryAyahUrl(reciter, surahNumber, safeAyah, false);
      const istiadhahUrl = buildIstiadhahUrl(reciter);
      const shouldPlayIstiadhah =
        !skipBismillah &&
        repeatConfigRef.current.autoPlayIstiadhah &&
        !sessionPlayedIstiadhahRef.current &&
        Boolean(istiadhahUrl) &&
        currentAyahRepeatRef.current === 0;
      const shouldPlayBismillah =
        !skipBismillah &&
        repeatConfigRef.current.autoPlayBismillah &&
        safeAyah === 1 &&
        surahNumber !== 1 &&
        surahNumber !== 9 &&
        currentAyahRepeatRef.current === 0;
      const bismillahUrl = buildEveryAyahUrl(reciter, 1, 1, useLowData);
      const bismillahFallbackUrl = buildEveryAyahUrl(reciter, 1, 1, false);

      if (!ayahAudioRef.current) {
        ayahAudioRef.current = new Audio();
      }
      const audio = ayahAudioRef.current;
      audio.onended = null;
      audio.onerror = null;
      audio.pause();
      audio.currentTime = 0;

      const startAyahAudio = (autoPlayAfterPrelude = false) => {
        if (audioPlaybackTokenRef.current !== myToken) return;
        let triedFallback = false;
        audio.onerror = () => {
          if (audioPlaybackTokenRef.current !== myToken) return;
          if (!triedFallback && url !== fallbackUrl) {
            triedFallback = true;
            prepareAudioForLoudPlayback(audio, fallbackUrl, 'reciter');
            audio.src = fallbackUrl;
            audio.play().catch(() => {
              if (audioPlaybackTokenRef.current === myToken) {
                setIsAyahAudioPlaying(false);
              }
            });
          } else {
            setIsAyahAudioPlaying(false);
          }
        };
        prepareAudioForLoudPlayback(audio, url, 'reciter');
        audio.src = url;
        audio.playbackRate = repeatConfigRef.current.playbackSpeed || 1.0;
        audio.onended = handleAyahEnded;
        if (autoPlayAfterPrelude) {
          audio.play().catch(() => {
            if (audioPlaybackTokenRef.current === myToken) {
              setIsAyahAudioPlaying(false);
            }
          });
        }
      };

      const startBismillahThenAyah = (autoPlayStart = false) => {
        if (audioPlaybackTokenRef.current !== myToken) return;
        let fallbackStage = 0;
        audio.onerror = () => {
          if (audioPlaybackTokenRef.current !== myToken) return;
          if (fallbackStage === 0 && bismillahUrl !== bismillahFallbackUrl) {
            fallbackStage = 1;
            prepareAudioForLoudPlayback(audio, bismillahFallbackUrl, 'reciter');
            audio.src = bismillahFallbackUrl;
            audio.play().catch(() => {
              startAyahAudio(true);
            });
          } else if (fallbackStage < 2 && audio.src !== FALLBACK_BISMILLAH_URL) {
            fallbackStage = 2;
            prepareAudioForLoudPlayback(audio, FALLBACK_BISMILLAH_URL, 'reciter');
            audio.src = FALLBACK_BISMILLAH_URL;
            audio.play().catch(() => {
              startAyahAudio(true);
            });
          } else {
            startAyahAudio(true);
          }
        };
        audio.onended = () => {
          if (audioPlaybackTokenRef.current !== myToken) return;
          // Natural 0.4s breath pause between Bismillah and Ayah 1
          bismillahPauseTimerRef.current = window.setTimeout(() => {
            bismillahPauseTimerRef.current = null;
            if (audioPlaybackTokenRef.current !== myToken) return;
            startAyahAudio(true);
          }, 400);
        };
        prepareAudioForLoudPlayback(audio, bismillahUrl, 'reciter');
        audio.src = bismillahUrl;
        audio.playbackRate = repeatConfigRef.current.playbackSpeed || 1.0;
        if (autoPlayStart) {
          audio.play().catch(() => {
            if (audioPlaybackTokenRef.current === myToken) {
              startAyahAudio(true);
            }
          });
        }
      };

      const startIstiadhahThenNext = () => {
        sessionPlayedIstiadhahRef.current = true;
        let triedAlafasyIstiadhah = istiadhahUrl === FALLBACK_ISTIADHAH_URL;
        audio.onerror = () => {
          if (audioPlaybackTokenRef.current !== myToken) return;
          if (!triedAlafasyIstiadhah) {
            triedAlafasyIstiadhah = true;
            prepareAudioForLoudPlayback(audio, FALLBACK_ISTIADHAH_URL, 'reciter');
            audio.src = FALLBACK_ISTIADHAH_URL;
            audio.play().catch(() => {
              if (shouldPlayBismillah) {
                startBismillahThenAyah(true);
              } else {
                startAyahAudio(true);
              }
            });
            return;
          }
          if (shouldPlayBismillah) {
            startBismillahThenAyah(true);
          } else {
            startAyahAudio(true);
          }
        };
        audio.onended = () => {
          if (audioPlaybackTokenRef.current !== myToken) return;
          bismillahPauseTimerRef.current = window.setTimeout(() => {
            bismillahPauseTimerRef.current = null;
            if (audioPlaybackTokenRef.current !== myToken) return;
            if (shouldPlayBismillah) {
              startBismillahThenAyah(true);
            } else {
              startAyahAudio(true);
            }
          }, 350);
        };
        prepareAudioForLoudPlayback(audio, istiadhahUrl, 'reciter');
        audio.src = istiadhahUrl;
        audio.playbackRate = repeatConfigRef.current.playbackSpeed || 1.0;
      };

      setPlayingAyahKey(key);
      setIsAyahAudioPlaying(true);

      if (targetPageHint && targetPageHint >= 1 && targetPageHint <= 604) {
        if (currentPageRef.current !== targetPageHint) {
          setCurrentPage(targetPageHint);
        }
      } else {
        const currentPageMatch = pageAyahsRef.current.find(
          (a) => a.surahNumber === surahNumber && a.numberInSurah === safeAyah
        );
        const downloadedMatch =
          currentPageMatch ??
          Object.values(downloadedPagesRef.current)
            .flatMap((p) => p.ayahs)
            .find(
              (a) => a.surahNumber === surahNumber && a.numberInSurah === safeAyah
            );
        if (downloadedMatch && downloadedMatch.page >= 1 && downloadedMatch.page <= 604) {
          if (currentPageRef.current !== downloadedMatch.page) {
            setCurrentPage(downloadedMatch.page);
          }
        } else {
          fetchSurahAyahs(surahNumber, downloadedPagesRef.current)
            .then((ayahList) => {
              if (audioPlaybackTokenRef.current !== myToken) return;
              const match = ayahList.find((a) => a.numberInSurah === safeAyah);
              if (
                match &&
                match.page >= 1 &&
                match.page <= 604 &&
                currentPageRef.current !== match.page
              ) {
                setCurrentPage(match.page);
              }
            })
            .catch(() => {});
        }
      }

      const handleAyahEnded = () => {
        if (audioPlaybackTokenRef.current !== myToken) return;
        const cfg = repeatConfigRef.current;

        if (isPlayingContinuationTailRef.current) {
          if (safeAyah < maxAyahs) {
            void playSurahAyah(surahNumber, safeAyah + 1, reciter);
            return;
          }
          isPlayingContinuationTailRef.current = false;
          if (cfg.autoPlayNextSurah && surahNumber < 114) {
            const nextSurah = surahNumber + 1;
            const nextEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === nextSurah);
            showNotice(`الانتقال إلى سورة ${nextEntry?.nameAr ?? nextSurah}`);
            void playSurahAyah(nextSurah, 1, reciter, nextEntry?.startPage);
          } else {
            setIsAyahAudioPlaying(false);
            setPlayingAyahKey(null);
          }
          return;
        }

        const fromSurah = cfg.repeatSurahNumber ?? surahNumber;
        const toSurah = cfg.repeatToSurahNumber ?? fromSurah;
        const isInSelectedSurahRange =
          cfg.repeatSurahNumber == null ||
          (surahNumber >= Math.min(fromSurah, toSurah) &&
            surahNumber <= Math.max(fromSurah, toSurah));

        if (cfg.repeatMode === 'ayah' && isInSelectedSurahRange) {
          // 1. Repeat each individual ayah N times before moving forward
          if (
            cfg.repeatEachAyahCount === -1 ||
            currentAyahRepeatRef.current + 1 < cfg.repeatEachAyahCount
          ) {
            currentAyahRepeatRef.current += 1;
            void playSurahAyah(surahNumber, safeAyah, reciter);
            return;
          }
          currentAyahRepeatRef.current = 0;

          const startSurahMeta = FULL_SURAH_DIRECTORY.find((d) => d.number === fromSurah);
          const endSurahMeta = FULL_SURAH_DIRECTORY.find((d) => d.number === toSurah);
          const startSurahMax = startSurahMeta?.ayahCount ?? maxAyahs;
          const endSurahMax = endSurahMeta?.ayahCount ?? maxAyahs;
          const safeStart = Math.max(1, Math.min(startSurahMax, cfg.repeatStartAyah));
          const safeEnd =
            toSurah === fromSurah
              ? Math.max(safeStart, Math.min(endSurahMax, cfg.repeatEndAyah))
              : Math.max(1, Math.min(endSurahMax, cfg.repeatEndAyah));

          // 2. Advance within the selected single-surah or multi-surah range
          if (toSurah === fromSurah) {
            if (safeAyah >= safeStart && safeAyah < safeEnd) {
              void playSurahAyah(surahNumber, safeAyah + 1, reciter);
              return;
            }
          } else {
            const isBeforeEndSurah = surahNumber < toSurah;
            if (isBeforeEndSurah) {
              if (safeAyah < maxAyahs) {
                void playSurahAyah(surahNumber, safeAyah + 1, reciter);
                return;
              }
              const nextSurah = surahNumber + 1;
              const nextEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === nextSurah);
              void playSurahAyah(nextSurah, 1, reciter, nextEntry?.startPage);
              return;
            }
            if (surahNumber === toSurah && safeAyah < safeEnd) {
              void playSurahAyah(surahNumber, safeAyah + 1, reciter);
              return;
            }
          }

          // 3. Repeat the entire ayah group M times
          if (
            cfg.repeatCountTarget === -1 ||
            cfg.currentRepeatCount + 1 < cfg.repeatCountTarget
          ) {
            const nextCount = cfg.currentRepeatCount + 1;
            repeatConfigRef.current.currentRepeatCount = nextCount;
            setCurrentRepeatCount(nextCount);
            void playSurahAyah(fromSurah, safeStart, reciter, startSurahMeta?.startPage);
            return;
          }

          repeatConfigRef.current.currentRepeatCount = 0;
          setCurrentRepeatCount(0);

          if (cfg.playSelectedOnly || !cfg.continueAfterRepeat) {
            setIsAyahAudioPlaying(false);
            setPlayingAyahKey(null);
            return;
          }

          if (safeEnd < endSurahMax) {
            isPlayingContinuationTailRef.current = true;
            showNotice(`اكتمل التكرار — متابعة باقي آيات سورة ${endSurahMeta?.nameAr ?? ''}`);
            void playSurahAyah(toSurah, safeEnd + 1, reciter);
            return;
          }

          if (cfg.autoPlayNextSurah && toSurah < 114) {
            const nextSurah = toSurah + 1;
            const nextEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === nextSurah);
            showNotice(`اكتمل التكرار — الانتقال إلى سورة ${nextEntry?.nameAr ?? nextSurah}`);
            void playSurahAyah(nextSurah, 1, reciter, nextEntry?.startPage);
            return;
          }

          setIsAyahAudioPlaying(false);
          setPlayingAyahKey(null);
          return;
        }

        const isSameRepeatSurah =
          cfg.repeatSurahNumber == null || surahNumber === cfg.repeatSurahNumber;

        if (cfg.repeatMode === 'surah' && isSameRepeatSurah) {
          if (safeAyah < maxAyahs) {
            void playSurahAyah(surahNumber, safeAyah + 1, reciter);
            return;
          }

          if (
            cfg.repeatCountTarget === -1 ||
            cfg.currentRepeatCount + 1 < cfg.repeatCountTarget
          ) {
            const nextCount = cfg.currentRepeatCount + 1;
            repeatConfigRef.current.currentRepeatCount = nextCount;
            setCurrentRepeatCount(nextCount);
            void playSurahAyah(surahNumber, 1, reciter, surahEntry?.startPage);
            return;
          }

          repeatConfigRef.current.currentRepeatCount = 0;
          setCurrentRepeatCount(0);

          if (cfg.continueAfterRepeat && cfg.autoPlayNextSurah && surahNumber < 114) {
            const nextSurah = surahNumber + 1;
            const nextEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === nextSurah);
            showNotice(`اكتمل التكرار — الانتقال إلى سورة ${nextEntry?.nameAr ?? nextSurah}`);
            void playSurahAyah(nextSurah, 1, reciter, nextEntry?.startPage);
            return;
          }

          setIsAyahAudioPlaying(false);
          setPlayingAyahKey(null);
          return;
        }

        // Repeat OFF: sequential playback within current surah and automatic continuation to next surah
        if (safeAyah < maxAyahs) {
          void playSurahAyah(surahNumber, safeAyah + 1, reciter);
        } else if (cfg.autoPlayNextSurah && surahNumber < 114) {
          const nextSurah = surahNumber + 1;
          const nextEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === nextSurah);
          showNotice(`الانتقال إلى سورة ${nextEntry?.nameAr ?? nextSurah}`);
          void playSurahAyah(nextSurah, 1, reciter, nextEntry?.startPage);
        } else {
          setIsAyahAudioPlaying(false);
          setPlayingAyahKey(null);
        }
      };

      if (shouldPlayIstiadhah) {
        startIstiadhahThenNext();
      } else if (shouldPlayBismillah) {
        startBismillahThenAyah();
      } else {
        startAyahAudio();
      }

      audio.play().catch(() => {
        if (audioPlaybackTokenRef.current === myToken) {
          setIsAyahAudioPlaying(false);
        }
      });
    },
    [showNotice, tafsirSpeech]
  );

  const playAyahAudio = useCallback(
    (ayah: MushafPageAyahItem, reciterIdOverride?: string) => {
      isPlayingContinuationTailRef.current = false;
      repeatConfigRef.current.currentRepeatCount = 0;
      setCurrentRepeatCount(0);
      if (repeatConfigRef.current.repeatMode === 'off') {
        repeatConfigRef.current.repeatSurahNumber = null;
      }
      void playSurahAyah(
        ayah.surahNumber,
        ayah.numberInSurah,
        reciterIdOverride,
        ayah.page
      );
    },
    [playSurahAyah]
  );

  const pauseAyahAudio = useCallback(() => {
    if (ayahAudioRef.current) {
      ayahAudioRef.current.pause();
    }
    setIsAyahAudioPlaying(false);
  }, []);

  const stopAyahAudio = useCallback(() => {
    audioPlaybackTokenRef.current += 1;
    isPlayingContinuationTailRef.current = false;
    sessionPlayedIstiadhahRef.current = false;
    if (bismillahPauseTimerRef.current !== null) {
      window.clearTimeout(bismillahPauseTimerRef.current);
      bismillahPauseTimerRef.current = null;
    }
    if (ayahAudioRef.current) {
      ayahAudioRef.current.onended = null;
      ayahAudioRef.current.onerror = null;
      ayahAudioRef.current.pause();
      ayahAudioRef.current.currentTime = 0;
      ayahAudioRef.current.volume = 1;
    }
    setIsAyahAudioPlaying(false);
    setPlayingAyahKey(null);
  }, []);

  const handleSetSleepTimer = useCallback(
    (minutes: number) => {
      if (minutes <= 0) {
        sleepTimerEndAtRef.current = null;
        setSleepTimerMinutes(0);
        setSleepTimerRemainingSec(0);
        if (ayahAudioRef.current) {
          ayahAudioRef.current.volume = 1;
        }
        showNotice('تم إلغاء مؤقت إيقاف التلاوة.');
        return;
      }
      const endAt = Date.now() + minutes * 60 * 1000;
      sleepTimerEndAtRef.current = endAt;
      setSleepTimerMinutes(minutes);
      setSleepTimerRemainingSec(minutes * 60);
      if (ayahAudioRef.current) {
        ayahAudioRef.current.volume = 1;
      }
      showNotice(`تم ضبط مؤقت النوم على ${minutes} دقيقة مع خفض تدريجي للصوت.`);
    },
    [showNotice]
  );

  useEffect(() => {
    if (sleepTimerMinutes <= 0) return;
    const id = window.setInterval(() => {
      const endAt = sleepTimerEndAtRef.current;
      if (!endAt) return;
      const remainingMs = endAt - Date.now();
      const remainingSec = Math.max(0, Math.ceil(remainingMs / 1000));
      setSleepTimerRemainingSec(remainingSec);

      if (ayahAudioRef.current && remainingSec <= 15 && remainingSec > 0) {
        ayahAudioRef.current.volume = Math.max(0.05, Math.min(1, remainingSec / 15));
      }

      if (remainingSec <= 0) {
        sleepTimerEndAtRef.current = null;
        setSleepTimerMinutes(0);
        setSleepTimerRemainingSec(0);
        stopAyahAudio();
        showNotice('تم إيقاف التلاوة تلقائياً بعد انتهاء مؤقت النوم.');
      }
    }, 1000);
    return () => window.clearInterval(id);
  }, [sleepTimerMinutes, showNotice, stopAyahAudio]);

  useEffect(() => {
    return () => {
      if (bismillahPauseTimerRef.current !== null) {
        window.clearTimeout(bismillahPauseTimerRef.current);
      }
    };
  }, []);

  const handleChangeReciter = useCallback(
    (nextReciterId: string) => {
      sessionPlayedIstiadhahRef.current = false;
      setSelectedReciterId(nextReciterId);
      repeatConfigRef.current.selectedReciterId = nextReciterId;
      try {
        window.localStorage.setItem('rafiq_selected_reciter_v1', nextReciterId);
      } catch {
        // ignore storage errors
      }
      if (isAyahAudioPlaying && playingAyahKey) {
        const [sStr, aStr] = playingAyahKey.split('_');
        const s = Number(sStr);
        const a = Number(aStr);
        if (s >= 1 && a >= 1) {
          void playSurahAyah(s, a, nextReciterId, undefined, true);
        }
      }
    },
    [isAyahAudioPlaying, playSurahAyah, playingAyahKey]
  );

  const toggleFavoriteReciter = useCallback((reciterId: string) => {
    setFavoriteReciterIds((prev) => {
      const next = prev.includes(reciterId)
        ? prev.filter((id) => id !== reciterId)
        : [reciterId, ...prev];
      try {
        window.localStorage.setItem('rafiq_favorite_reciters_v1', JSON.stringify(next));
      } catch {
        // ignore storage errors
      }
      return next;
    });
  }, []);

  // Radio Stream player
  const startLiveStream = useCallback(
    (station: LiveStationItem, attemptIdx = 0) => {
      tafsirSpeech.stop();
      stopAyahAudio();

      const urls = station.streamUrls;
      const url = urls[attemptIdx % urls.length];
      setSelectedLiveStation(station);
      setLinkAttempt((attemptIdx % urls.length) + 1);
      setConnState('جاري إعادة الاتصال');
      setRadioErrorNote(null);

      if (!radioAudioRef.current) {
        radioAudioRef.current = new Audio();
      }
      const audio = radioAudioRef.current;
      prepareAudioForLoudPlayback(audio, url, 'reciter');
      audio.src = url;
      audio.onplaying = () => {
        setConnState('متصل');
        setIsPlayingLive(true);
      };
      audio.onerror = () => {
        if (attemptIdx + 1 < urls.length) {
          startLiveStream(station, attemptIdx + 1);
        } else {
          setConnState('تعذر الاتصال');
          setIsPlayingLive(false);
          setRadioErrorNote('تعذر فتح البث في المتصفح؛ جرّب إذاعة أخرى أو رابطاً بديلاً.');
        }
      };
      setIsPlayingLive(true);
      audio.play().catch(() => {
        setConnState('متصل');
      });
    },
    [stopAyahAudio, tafsirSpeech]
  );

  const toggleLiveRadio = useCallback(() => {
    if (isPlayingLive) {
      radioAudioRef.current?.pause();
      setIsPlayingLive(false);
      setConnState('جاهز للتشغيل');
    } else {
      startLiveStream(selectedLiveStation, linkAttempt - 1);
    }
  }, [isPlayingLive, linkAttempt, selectedLiveStation, startLiveStream]);

  const toggleFavoriteAyah = useCallback((ayah: MushafPageAyahItem) => {
    setFavorites((prev) => {
      const exists = prev.some(
        (f) =>
          f.surahNumber === ayah.surahNumber &&
          f.numberInSurah === ayah.numberInSurah
      );
      const next = exists
        ? prev.filter(
            (f) =>
              !(
                f.surahNumber === ayah.surahNumber &&
                f.numberInSurah === ayah.numberInSurah
              )
          )
        : [
            {
              surahNumber: ayah.surahNumber,
              surahNameAr: ayah.surahNameAr,
              numberInSurah: ayah.numberInSurah,
              textUthmani: ayah.textUthmani,
              page: ayah.page,
              savedAt: new Date().toISOString(),
            },
            ...prev,
          ];
      try {
        localStorage.setItem(FAVORITE_AYAHS_STORAGE_KEY, JSON.stringify(next));
      } catch {
        // ignore storage quota
      }
      return next;
    });
  }, []);

  const isAyahFavorited = useCallback(
    (surah: number, ayah: number) =>
      favorites.some((f) => f.surahNumber === surah && f.numberInSurah === ayah),
    [favorites]
  );

  const handleDownloadFullMushaf = async () => {
    if (mushafDownloading) return;
    setMushafDownloading(true);
    setMushafDownloadProgress(5);
    try {
      const map = await fetchAndStoreFullMushaf((p) =>
        setMushafDownloadProgress(p)
      );
      setDownloadedMushafPages(map);
      showNotice('تم تحميل المصحف الكامل (604 صفحة) للعمل بدون إنترنت.');
    } catch {
      showNotice('تعذر تحميل المصحف حالياً، تحقق من اتصال الإنترنت.');
    } finally {
      setMushafDownloading(false);
    }
  };

  const handleDeleteFullMushaf = async () => {
    await clearCachedMushafPages();
    setDownloadedMushafPages({});
    showNotice('تم حذف صفحات المصحف المحفوظة محلياً.');
  };

  const mushafDownloadedCount = Object.keys(downloadedMushafPages).length;

  const activeBottomTab: BottomNavTab = useMemo(() => {
    if (
      activeScreen === 'home' ||
      activeScreen === 'mushaf' ||
      activeScreen === 'radio' ||
      activeScreen === 'favorites' ||
      activeScreen === 'more'
    ) {
      return activeScreen;
    }
    return 'more';
  }, [activeScreen]);

  const subScreenTitle: Record<string, string> = {
    recitation: 'التسميع الصوتي الذكي',
    adhkar: 'الأذكار والتسبيح',
    prayer: 'مواقيت الصلاة والأذان والقبلة',
    calendar: 'التقويم الهجري والمناسبات',
    stats: 'إحصائيات القراءة والختمة',
    mutashabihat: 'متشابهات القرآن وضوابط الحفظ',
    asma: 'أسماء الله الحسنى',
    'wird-reminder': 'تذكير الورد اليومي والأذكار',
    settings: 'المظهر والإعدادات',
    storage: 'إدارة التخزين والذاكرة',
  };

  const pageMeta = useMemo(() => {
    let match = FULL_SURAH_DIRECTORY[0];
    for (const entry of FULL_SURAH_DIRECTORY) {
      if (entry.startPage <= currentPage) {
        match = entry;
      } else {
        break;
      }
    }
    return match;
  }, [currentPage]);

  const currentPrimarySurah = pageAyahs[0]?.surahNameAr || pageMeta.nameAr;
  const currentPrimarySurahNum = pageAyahs[0]?.surahNumber || pageMeta.number;
  const currentJuz = pageAyahs[0]?.juz ?? Math.min(30, Math.max(1, Math.ceil(currentPage / 20)));
  const currentHizb = Math.min(60, Math.max(1, Math.ceil(currentPage / 10)));
  const currentSurahAyahCount =
    FULL_SURAH_DIRECTORY.find((d) => d.number === currentPrimarySurahNum)?.ayahCount ?? pageMeta.ayahCount;

  const pageSurahGroups = useMemo(() => {
    const groups: Array<{
      surahNumber: number;
      surahNameAr: string;
      revelationTypeAr: string;
      ayahs: MushafPageAyahItem[];
    }> = [];
    for (const ayah of pageAyahs) {
      const last = groups[groups.length - 1];
      if (last && last.surahNumber === ayah.surahNumber) {
        last.ayahs.push(ayah);
      } else {
        groups.push({
          surahNumber: ayah.surahNumber,
          surahNameAr: ayah.surahNameAr,
          revelationTypeAr: ayah.revelationTypeAr,
          ayahs: [ayah],
        });
      }
    }
    return groups;
  }, [pageAyahs]);

  const playingAyahParts = useMemo(() => {
    if (!playingAyahKey) return null;
    const [sStr, aStr] = playingAyahKey.split('_');
    const sNum = Number(sStr);
    const aNum = Number(aStr);
    if (!Number.isFinite(sNum) || !Number.isFinite(aNum) || sNum < 1 || aNum < 1) {
      return null;
    }
    const meta = FULL_SURAH_DIRECTORY.find((d) => d.number === sNum);
    return {
      surahNumber: sNum,
      ayahNumber: aNum,
      surahNameAr: meta?.nameAr ?? String(sNum),
    };
  }, [playingAyahKey]);

  const isPlayingAyahOnCurrentPage = useMemo(() => {
    if (!playingAyahKey) return false;
    return pageAyahs.some(
      (a) => `${a.surahNumber}_${a.numberInSurah}` === playingAyahKey
    );
  }, [pageAyahs, playingAyahKey]);

  const jumpToPlayingAyah = useCallback(() => {
    if (!playingAyahParts) return;
    if (isPlayingAyahOnCurrentPage) {
      const container = mushafScrollRef.current;
      const target = container?.querySelector(
        `[data-ayah-key="${playingAyahKey}"]`
      ) as HTMLElement | null;
      target?.scrollIntoView({ behavior: 'smooth', block: 'center', inline: 'nearest' });
      return;
    }
    const cachedMatch = Object.values(downloadedPagesRef.current)
      .flatMap((p) => p.ayahs)
      .find(
        (a) =>
          a.surahNumber === playingAyahParts.surahNumber &&
          a.numberInSurah === playingAyahParts.ayahNumber
      );
    if (cachedMatch && cachedMatch.page >= 1 && cachedMatch.page <= 604) {
      setCurrentPage(cachedMatch.page);
      return;
    }
    fetchSurahAyahs(playingAyahParts.surahNumber, downloadedPagesRef.current)
      .then((list) => {
        const found = list.find(
          (a) => a.numberInSurah === playingAyahParts.ayahNumber
        );
        if (found && found.page >= 1 && found.page <= 604) {
          setCurrentPage(found.page);
        } else {
          const meta = FULL_SURAH_DIRECTORY.find(
            (d) => d.number === playingAyahParts.surahNumber
          );
          if (meta) setCurrentPage(meta.startPage);
        }
      })
      .catch(() => {
        const meta = FULL_SURAH_DIRECTORY.find(
          (d) => d.number === playingAyahParts.surahNumber
        );
        if (meta) setCurrentPage(meta.startPage);
      });
  }, [isPlayingAyahOnCurrentPage, playingAyahKey, playingAyahParts]);

  const resumePausedAyah = useCallback(() => {
    if (!playingAyahParts) return;
    const audio = ayahAudioRef.current;
    if (audio && audio.src) {
      setIsAyahAudioPlaying(true);
      audio.play().catch(() => {
        void playSurahAyah(
          playingAyahParts.surahNumber,
          playingAyahParts.ayahNumber
        );
      });
    } else {
      void playSurahAyah(
        playingAyahParts.surahNumber,
        playingAyahParts.ayahNumber
      );
    }
  }, [playSurahAyah, playingAyahParts]);

  const cyclePlaybackSpeedWeb = useCallback(() => {
    const speeds = [0.75, 1.0, 1.25, 1.5];
    setPlaybackSpeed((prev) => {
      const idx = speeds.findIndex((s) => Math.abs(s - prev) < 0.05);
      const next = speeds[(idx + 1) % speeds.length];
      if (ayahAudioRef.current) {
        ayahAudioRef.current.playbackRate = next;
      }
      return next;
    });
  }, []);

  const skipToNextAyahWeb = useCallback(() => {
    if (pageAyahs.length === 0) return;
    if (!playingAyahKey) {
      void playAyahAudio(pageAyahs[0]);
      return;
    }
    const [sStr, aStr] = playingAyahKey.split('_');
    const s = Number(sStr);
    const a = Number(aStr);
    const nextIdx = pageAyahs.findIndex((item) => item.surahNumber === s && item.numberInSurah === a) + 1;
    if (nextIdx < pageAyahs.length) {
      void playAyahAudio(pageAyahs[nextIdx]);
    } else {
      void playSurahAyah(s, a + 1);
    }
  }, [pageAyahs, playAyahAudio, playSurahAyah, playingAyahKey]);

  const skipToPreviousAyahWeb = useCallback(() => {
    if (pageAyahs.length === 0) return;
    if (!playingAyahKey) {
      void playAyahAudio(pageAyahs[0]);
      return;
    }
    const [sStr, aStr] = playingAyahKey.split('_');
    const s = Number(sStr);
    const a = Number(aStr);
    const prevIdx = pageAyahs.findIndex((item) => item.surahNumber === s && item.numberInSurah === a) - 1;
    if (prevIdx >= 0) {
      void playAyahAudio(pageAyahs[prevIdx]);
    } else if (a > 1) {
      void playSurahAyah(s, a - 1);
    }
  }, [pageAyahs, playAyahAudio, playSurahAyah, playingAyahKey]);

  const togglePlayPauseWeb = useCallback(() => {
    if (isAyahAudioPlaying) {
      pauseAyahAudio();
    } else if (playingAyahKey) {
      resumePausedAyah();
    } else if (pageAyahs.length > 0) {
      void playAyahAudio(pageAyahs[0]);
    }
  }, [isAyahAudioPlaying, pageAyahs, pauseAyahAudio, playAyahAudio, playingAyahKey, resumePausedAyah]);

  // Smoothly keep active recited ayah centered in Mushaf viewport whenever page/ayah renders
  useEffect(() => {
    if (activeScreen !== 'mushaf' || !playingAyahKey || loadingPage) return;
    if (!isPlayingAyahOnCurrentPage) return;
    const raf = window.requestAnimationFrame(() => {
      const container = mushafScrollRef.current;
      if (!container) return;
      const target = container.querySelector(
        `[data-ayah-key="${playingAyahKey}"]`
      ) as HTMLElement | null;
      target?.scrollIntoView({ behavior: 'smooth', block: 'center', inline: 'nearest' });
    });
    return () => window.cancelAnimationFrame(raf);
  }, [
    activeScreen,
    playingAyahKey,
    currentPage,
    loadingPage,
    isPlayingAyahOnCurrentPage,
    madinahLines,
    pageAyahs,
    zoomScale,
  ]);

  const activeRepeatSurahNum = repeatTargetSurah?.surahNumber ?? currentPrimarySurahNum;
  const activeRepeatSurahName = repeatTargetSurah?.surahNameAr ?? currentPrimarySurah;
  const activeRepeatSurahAyahCount = repeatTargetSurah?.ayahCount ?? currentSurahAyahCount;

  // Keep repeat ayah range clamped cleanly to active surah bounds
  useEffect(() => {
    setRepeatStartAyah((s) => Math.max(1, Math.min(activeRepeatSurahAyahCount, s)));
    setRepeatEndAyah((e) => Math.max(1, Math.min(activeRepeatSurahAyahCount, e)));
  }, [activeRepeatSurahAyahCount]);

  useEffect(() => {
    setSelectedQuickAyah(null);
    setMutashabihatAyah(null);
    setShowMultiSurahPlayModal(false);
    if (repeatMode === 'off') {
      setRepeatTargetSurah(null);
      repeatConfigRef.current.repeatSurahNumber = null;
    }
  }, [currentPage, activeScreen, repeatMode]);

  // Start Mushaf in clean page-only mode when entering Mushaf tab
  useEffect(() => {
    setMushafControlsVisible(false);
  }, [activeScreen]);

  const revealMushafControls = useCallback(() => {
    setMushafControlsVisible(true);
    setMushafControlsTick((t) => t + 1);
  }, []);

  const bumpMushafControlsTimer = useCallback(() => {
    setMushafControlsTick((t) => t + 1);
  }, []);

  const getSurahMetaForPage = useCallback((pageNum: number) => {
    let match = FULL_SURAH_DIRECTORY[0];
    for (const entry of FULL_SURAH_DIRECTORY) {
      if (entry.startPage <= pageNum) {
        match = entry;
      } else {
        break;
      }
    }
    return match;
  }, []);

  // Auto-hide Mushaf controls after 4 seconds of inactivity (paused when modals, scrubber, or search input are active)
  useEffect(() => {
    if (
      activeScreen !== 'mushaf' ||
      !mushafControlsVisible ||
      showRepeatSheet ||
      showReciterPicker ||
      showMultiSurahPlayModal ||
      showSurahPickerModal ||
      showPageJumpInput ||
      scrubberPage !== null ||
      Boolean(selectedQuickAyah) ||
      Boolean(mutashabihatAyah) ||
      Boolean(tafsirAyah) ||
      digitalSearchQuery.trim().length > 0
    ) {
      return;
    }
    const timer = window.setTimeout(() => {
      setMushafControlsVisible(false);
    }, 4000);
    return () => window.clearTimeout(timer);
  }, [
    activeScreen,
    mushafControlsVisible,
    mushafControlsTick,
    showRepeatSheet,
    showReciterPicker,
    showMultiSurahPlayModal,
    showSurahPickerModal,
    showPageJumpInput,
    scrubberPage,
    selectedQuickAyah,
    mutashabihatAyah,
    tafsirAyah,
    digitalSearchQuery,
  ]);

  // Keyboard Arrow Navigation in Mushaf screen (RTL: ArrowLeft -> next page, ArrowRight -> previous page)
  useEffect(() => {
    if (
      activeScreen !== 'mushaf' ||
      showRepeatSheet ||
      showReciterPicker ||
      showMultiSurahPlayModal ||
      showSurahPickerModal ||
      showPageJumpInput ||
      Boolean(selectedQuickAyah) ||
      Boolean(mutashabihatAyah) ||
      Boolean(tafsirAyah)
    ) {
      return;
    }
    const onKeyDown = (e: KeyboardEvent) => {
      const tag = (e.target as HTMLElement | null)?.tagName;
      if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;
      if (e.key === 'ArrowLeft') {
        e.preventDefault();
        setCurrentPage((p) => (p < 604 ? p + 1 : p));
      } else if (e.key === 'ArrowRight') {
        e.preventDefault();
        setCurrentPage((p) => (p > 1 ? p - 1 : p));
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [
    activeScreen,
    showRepeatSheet,
    showReciterPicker,
    showMultiSurahPlayModal,
    showSurahPickerModal,
    showPageJumpInput,
    selectedQuickAyah,
    mutashabihatAyah,
    tafsirAyah,
  ]);

  const isMushafPageOnly = activeScreen === 'mushaf' && !mushafControlsVisible;

  const turnPageBySwipe = useCallback((deltaX: number) => {
    // RTL Mushaf book gesture: drag right (deltaX > 0) -> next page, drag left -> previous page
    if (deltaX > 0) {
      setCurrentPage((p) => (p < 604 ? p + 1 : p));
    } else {
      setCurrentPage((p) => (p > 1 ? p - 1 : p));
    }
  }, []);

  const tafsirBody = tafsirAyah
    ? liveTafsirText ||
      resolveAyahTafsirText(
        tafsirAyah.surahNumber,
        tafsirAyah.numberInSurah,
        tafsirBookId,
        tafsirAyah.surahNameAr,
        tafsirAyah.textUthmani
      )
    : '';

  return (
    <div
      className={
        isDesktopApp
          ? 'h-full w-full flex flex-col lg:flex-row overflow-hidden bg-slate-950'
          : 'grid grid-cols-1 lg:grid-cols-12 gap-6 items-start'
      }
    >
      {/* Phone Device Frame or Full Desktop App Canvas */}
      <div className={isDesktopApp ? 'flex-1 h-full flex justify-center overflow-hidden' : 'lg:col-span-5 flex justify-center'}>
        <div
          className={
            isDesktopApp
              ? 'relative w-full h-full bg-slate-900 overflow-hidden flex flex-col'
              : 'relative w-full max-w-[395px] h-[790px] rounded-[42px] border-[7px] border-slate-800 bg-slate-900 shadow-[0_24px_70px_rgba(0,0,0,0.6)] overflow-hidden flex flex-col'
          }
        >
          {/* Top Phone Status Bar & Speaker Notch (hidden on Desktop EXE and Mushaf page-only) */}
          {!isDesktopApp && activeScreen !== 'mushaf' && (
            <div className={`${palette.primaryBg} text-white px-5 pt-2.5 pb-2 flex items-center justify-between text-[11px] shrink-0`}>
              <span className="font-semibold tabular-nums">٩:٤١</span>
              <div className="w-20 h-3.5 rounded-full bg-black/50" />
              <div className="flex items-center gap-1.5 text-[10px]">
                <span>5G</span>
                <span>94%</span>
              </div>
            </div>
          )}

          {/* Active Adhan Alert Heads-Up Banner */}
          {activeAdhanBanner && (
            <div className="mx-3 mt-2 p-2.5 rounded-xl bg-emerald-950 text-white border border-emerald-400/40 shadow-lg space-y-1.5">
              <div className="flex items-center justify-between gap-2 text-[11px]">
                <span className="font-bold">
                  حان الآن موعد أذان {activeAdhanBanner.prayerName} · {activeAdhanBanner.timeText}
                </span>
                <div className="flex items-center gap-1.5 shrink-0">
                  {!activeAdhanBanner.isPlaying && (
                    <button
                      type="button"
                      onClick={() =>
                        playAdhanAlert(
                          activeAdhanBanner.prayerName,
                          activeAdhanBanner.timeText,
                          activeAdhanBanner.muezzinName,
                          activeAdhanBanner.audioUrl,
                          activeAdhanBanner.isShortTakbir
                        )
                      }
                      className="px-2 py-0.5 rounded-md bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-[10px]"
                    >
                      تشغيل الصوت
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={stopAdhanAlert}
                    className="px-2 py-0.5 rounded-md bg-rose-600 hover:bg-rose-700 text-white font-bold text-[10px]"
                  >
                    إغلاق الأذان
                  </button>
                </div>
              </div>
              <div className="text-[10px] text-emerald-200 flex items-center justify-between">
                <span>{activeAdhanBanner.muezzinName}</span>
                <span>{activeAdhanBanner.isPlaying ? 'الأذان يصدح الآن' : 'اضغط تشغيل الصوت'}</span>
              </div>
            </div>
          )}

          {/* Toast Banner */}
          {toastBanner && (
            <div className="mx-3 mt-2 px-3 py-2 rounded-xl bg-emerald-700 text-white text-[11px] font-medium shadow-md text-center">
              {toastBanner}
            </div>
          )}

          {/* Sub-screen Back Header */}
          {activeScreen in subScreenTitle && (
            <div
              className={`px-3.5 py-2.5 border-b border-black/10 flex items-center justify-between shrink-0 ${palette.surface} ${palette.text}`}
            >
              <button
                type="button"
                onClick={() => setActiveScreen('more')}
                className="inline-flex items-center gap-1 text-xs font-bold"
              >
                <ArrowRight className="w-4 h-4" />
                <span>رجوع</span>
              </button>
              <span className="text-xs font-bold">{subScreenTitle[activeScreen]}</span>
              <span className="w-10" />
            </div>
          )}

          {/* Active Phone Screen Canvas */}
          <div className={`flex-1 flex flex-col overflow-hidden relative ${palette.bg} ${palette.text}`}>
            {activeScreen === 'home' && (
              <HomePhoneTab
                effectiveTheme={effectiveTheme}
                colorTheme={colorTheme}
                onChangeTheme={setPhoneTheme}
                savedSurahName={currentPrimarySurah}
                savedAyah={1}
                savedPage={currentPage}
                khatmahPercent={Math.max(1, Math.round((currentPage / 604) * 100))}
                suggestedDailyPages={4}
                todayRemainingPages={4}
                countdownText={homePrayerStatus.formattedCountdown}
                prayerCityLabel={homePrayerStatus.cityNameAr}
                nextPrayerName={homePrayerStatus.nextPrayer.nameAr}
                fivePrayers={homeFivePrayers}
                todayAdhkarCount={todayAdhkarCount}
                tasbihTotalCount={33}
                quickRadioTitle={selectedLiveStation.name}
                quickRadioPlaying={isPlayingLive}
                quickRadioStatus={connState}
                onToggleQuickRadio={toggleLiveRadio}
                onOpenMushaf={() => {
                  setActiveScreen('mushaf');
                  setShowSurahPickerModal(true);
                }}
                onOpenKhatmahPlan={() => setActiveScreen('stats')}
                onOpenPrayer={() => setActiveScreen('prayer')}
                onOpenAdhkar={() => setActiveScreen('adhkar')}
                onOpenRadio={() => setActiveScreen('radio')}
                onOpenRecitation={() => setActiveScreen('recitation')}
                onOpenCalendar={() => setActiveScreen('calendar')}
                onOpenStats={() => setActiveScreen('stats')}
                onOpenAsma={() => setActiveScreen('asma')}
                onOpenFavorites={() => setActiveScreen('favorites')}
                onOpenMutashabihat={() => setActiveScreen('mutashabihat')}
                onOpenWirdReminder={() => setActiveScreen('wird-reminder')}
                onContinueWird={() => {
                  setShowSurahPickerModal(false);
                  setActiveScreen('mushaf');
                }}
                onOpenAyahPage={(page) => {
                  setCurrentPage(page);
                  setShowSurahPickerModal(false);
                  setActiveScreen('mushaf');
                }}
                onOpenSettings={() => setActiveScreen('settings')}
                onOpenDeveloperInfo={() => setShowDeveloperModal(true)}
                onOpenWelcome={() => setShowWelcomeSplash(true)}
                onShareAyahCard={(data) => setShareCardAyah(data)}
                onOpenWidgetPreview={() => setShowWidgetPreview(true)}
              />
            )}

            {activeScreen === 'mushaf' && (
              <div className="flex-1 flex flex-col overflow-hidden relative">
                {/* Floating Top Controls Overlay (appears on tap, auto-hides after 4s) */}
                {mushafControlsVisible && (
                  <div
                    onPointerDown={bumpMushafControlsTimer}
                    className={`absolute top-2 inset-x-2 z-20 px-2.5 py-2 rounded-2xl border border-amber-500/35 shadow-xl space-y-1.5 ${palette.surface}`}
                  >
                    <div className="flex items-center justify-between gap-1.5">
                      <button
                        type="button"
                        onClick={() => setMushafControlsVisible(false)}
                        className={`px-2 py-1 rounded-xl text-[10px] font-bold inline-flex items-center gap-1 shrink-0 ${palette.chipActive}`}
                        title="إخفاء الأشرطة"
                      >
                        <Minimize2 className="w-3.5 h-3.5" />
                        <span>إخفاء</span>
                      </button>

                      <select
                        value={currentPrimarySurahNum}
                        onChange={(e) => {
                          bumpMushafControlsTimer();
                          const sNum = Number(e.target.value);
                          const entry = FULL_SURAH_DIRECTORY.find((d) => d.number === sNum);
                          if (entry) {
                            setCurrentPage(entry.startPage);
                            if (isAyahAudioPlaying) {
                              void playSurahAyah(sNum, 1);
                            }
                          }
                        }}
                        aria-label="اختيار السورة"
                        className={`flex-1 min-w-0 text-[11px] font-bold rounded-lg px-2 py-1 border border-black/10 ${palette.card} ${palette.text}`}
                      >
                        {FULL_SURAH_DIRECTORY.map((s) => (
                          <option key={s.number} value={s.number}>
                            {s.number}. سورة {s.nameAr}
                          </option>
                        ))}
                      </select>

                      <button
                        type="button"
                        onClick={() => {
                          bumpMushafControlsTimer();
                          togglePageBookmark(currentPage, currentPrimarySurah);
                        }}
                        className={`text-[10px] font-bold shrink-0 px-2 py-1 rounded-lg border inline-flex items-center gap-1 cursor-pointer transition ${
                          pageBookmarks.some((b) => b.page === currentPage)
                            ? 'bg-amber-500/20 text-amber-700 dark:text-amber-300 border-amber-500/50'
                            : `${palette.chipIdle} border-black/10`
                        }`}
                        title={
                          pageBookmarks.some((b) => b.page === currentPage)
                            ? 'إزالة علامة الصفحة المرجعية'
                            : 'حفظ الصفحة الحالية كعلامة مرجعية'
                        }
                      >
                        <Bookmark className="w-3.5 h-3.5" />
                        <span>
                          {pageBookmarks.some((b) => b.page === currentPage) ? 'مُعلّمة' : 'حفظ علامة'}
                        </span>
                      </button>

                      <button
                        type="button"
                        onClick={() => {
                          bumpMushafControlsTimer();
                          setQuickPageDraft(String(currentPage));
                          setShowPageJumpInput((prev) => !prev);
                        }}
                        className={`text-[10px] font-bold tabular-nums shrink-0 px-2 py-1 rounded-lg border border-amber-500/30 ${
                          showPageJumpInput ? palette.chipActive : palette.chipIdle
                        }`}
                        title="انتقال سريع برقم الصفحة"
                      >
                        ج{toArabicIndic(currentJuz)} · ص {toArabicIndic(currentPage)} ▾
                      </button>
                    </div>

                    {showPageJumpInput && (
                      <form
                        onSubmit={(e) => {
                          e.preventDefault();
                          const target = Number(quickPageDraft);
                          if (Number.isFinite(target) && target >= 1 && target <= 604) {
                            setCurrentPage(Math.round(target));
                            setShowPageJumpInput(false);
                            bumpMushafControlsTimer();
                          }
                        }}
                        className="flex items-center gap-1.5 pt-0.5"
                      >
                        <input
                          type="number"
                          min={1}
                          max={604}
                          value={quickPageDraft}
                          onChange={(e) => setQuickPageDraft(e.target.value)}
                          placeholder="رقم الصفحة (١ - ٦٠٤)"
                          className={`flex-1 min-w-0 text-[11px] font-bold rounded-lg px-2 py-1 border border-amber-500/40 ${palette.card} ${palette.text}`}
                        />
                        <button
                          type="submit"
                          className={`px-2.5 py-1 rounded-lg text-[10px] font-bold ${palette.chipActive}`}
                        >
                          انتقال
                        </button>
                        <button
                          type="button"
                          onClick={() => setShowPageJumpInput(false)}
                          className={`px-2 py-1 rounded-lg text-[10px] font-bold ${palette.chipIdle}`}
                        >
                          إغلاق
                        </button>
                      </form>
                    )}

                    {/* Audio Player Bar harmonized with active app theme */}
                    <div
                      className={`${palette.surface} ${palette.text} rounded-xl p-2 shadow-md border border-slate-500/20`}
                    >
                      <button
                        type="button"
                        onClick={() => {
                          bumpMushafControlsTimer();
                          setShowReciterPicker(true);
                        }}
                        className={`w-full flex items-center justify-between gap-2 px-2 py-1 rounded-lg hover:bg-slate-500/10 text-[10px] border-b border-slate-500/15 transition-colors cursor-pointer`}
                        title="اضغط لاختيار القارئ من القائمة الكاملة"
                      >
                        <span className={`truncate font-semibold ${palette.text}`}>
                          القارئ: {MUSHAF_RECITERS.find((r) => r.id === selectedReciterId)?.name}
                        </span>
                        <span className="inline-flex items-center gap-1 shrink-0">
                          {sleepTimerRemainingSec > 0 && (
                            <span className="rounded bg-amber-500/15 px-1 py-0.5 text-[9px] font-bold tabular-nums text-amber-700 dark:text-amber-300">
                              {Math.floor(sleepTimerRemainingSec / 60)}:{String(sleepTimerRemainingSec % 60).padStart(2, '0')}
                            </span>
                          )}
                          {playbackSpeed !== 1 && (
                            <span className={`${palette.accent} font-bold`}>{playbackSpeed}x</span>
                          )}
                          <span className={`${palette.accent} font-bold`}>تغيير</span>
                          <ChevronDown className={`w-3.5 h-3.5 ${palette.accent}`} />
                        </span>
                      </button>
                      <div className="flex items-center justify-around pt-1.5">
                        {/* 1. Stop */}
                        <button
                          type="button"
                          onClick={() => {
                            bumpMushafControlsTimer();
                            stopAyahAudio();
                          }}
                          className={`p-1.5 rounded-lg hover:bg-slate-500/10 ${palette.text} cursor-pointer`}
                          title="إيقاف التلاوة"
                        >
                          <Square className="w-4 h-4 fill-current opacity-85" />
                        </button>

                        {/* 2. Previous Ayah */}
                        <button
                          type="button"
                          onClick={() => {
                            bumpMushafControlsTimer();
                            skipToPreviousAyahWeb();
                          }}
                          className={`p-1.5 rounded-lg hover:bg-slate-500/10 ${palette.text} cursor-pointer`}
                          title="الآية السابقة"
                        >
                          <SkipBack className="w-4 h-4 opacity-85" />
                        </button>

                        {/* 3. Play / Pause */}
                        <button
                          type="button"
                          onClick={() => {
                            bumpMushafControlsTimer();
                            togglePlayPauseWeb();
                          }}
                          className={`p-1.5 rounded-xl ${palette.primaryBg} text-white hover:opacity-90 shadow-sm cursor-pointer`}
                          title="تشغيل / إيقاف"
                        >
                          {isAyahAudioPlaying ? (
                            <Pause className="w-5 h-5 fill-current" />
                          ) : (
                            <Play className="w-5 h-5 fill-current ml-0.5" />
                          )}
                        </button>

                        {/* 4. Next Ayah */}
                        <button
                          type="button"
                          onClick={() => {
                            bumpMushafControlsTimer();
                            skipToNextAyahWeb();
                          }}
                          className={`p-1.5 rounded-lg hover:bg-slate-500/10 ${palette.text} cursor-pointer`}
                          title="الآية التالية"
                        >
                          <SkipForward className="w-4 h-4 opacity-85" />
                        </button>

                        {/* 5. Repeat */}
                        <button
                          type="button"
                          onClick={() => {
                            bumpMushafControlsTimer();
                            if (!repeatTargetSurah) {
                              setRepeatTargetSurah({
                                surahNumber: currentPrimarySurahNum,
                                surahNameAr: currentPrimarySurah,
                                ayahCount: currentSurahAyahCount,
                              });
                            }
                            setShowRepeatSheet(true);
                          }}
                          className={`p-1.5 rounded-lg hover:bg-slate-500/10 cursor-pointer ${
                            repeatMode !== 'off' || repeatEachAyahCount > 1
                              ? palette.accent
                              : `${palette.text} opacity-85`
                          }`}
                          title="التشغيل والتكرار"
                        >
                          <Repeat className="w-4 h-4" />
                        </button>

                        {/* 6. Speed */}
                        <button
                          type="button"
                          onClick={() => {
                            bumpMushafControlsTimer();
                            cyclePlaybackSpeedWeb();
                          }}
                          className={`p-1.5 rounded-lg hover:bg-slate-500/10 cursor-pointer ${
                            playbackSpeed !== 1
                              ? palette.accent
                              : `${palette.text} opacity-85`
                          }`}
                          title="سرعة التشغيل"
                        >
                          <Gauge className="w-4 h-4" />
                        </button>

                        {/* 7. Open Reciter Picker */}
                        <button
                          type="button"
                          onClick={() => {
                            bumpMushafControlsTimer();
                            setShowReciterPicker(true);
                          }}
                          className={`p-1.5 rounded-lg hover:bg-slate-500/10 ${palette.text} cursor-pointer`}
                          title="اختيار القارئ من القائمة"
                        >
                          <Mic className="w-4 h-4 opacity-85" />
                        </button>
                      </div>
                    </div>

                    {repeatMode !== 'off' && (
                      <div className="flex items-center justify-between text-[10px] px-2 py-0.5 rounded-lg bg-emerald-500/10 border border-emerald-500/30">
                        <span className="font-bold">
                          {repeatMode === 'ayah'
                            ? `تكرار: ${activeRepeatSurahName} (${repeatStartAyah}–${repeatEndAyah})`
                            : `تكرار سورة ${activeRepeatSurahName}`}
                        </span>
                        <span className={`font-bold tabular-nums ${palette.accent}`}>
                          {currentRepeatCount}/
                          {repeatCountTarget === -1 ? '∞' : repeatCountTarget}
                        </span>
                      </div>
                    )}
                  </div>
                )}

                {/* Floating Side Quick Navigation Chevrons */}
                {currentPage > 1 && (
                  <button
                    type="button"
                    onClick={(e) => {
                      e.stopPropagation();
                      setCurrentPage((p) => Math.max(1, p - 1));
                    }}
                    className="absolute right-2 top-1/2 -translate-y-1/2 z-20 w-8 h-12 rounded-l-xl bg-black/40 hover:bg-black/70 dark:bg-white/20 dark:hover:bg-white/40 text-white flex flex-col items-center justify-center shadow-lg transition backdrop-blur-sm border-y border-l border-white/20 group cursor-pointer"
                    title={`الصفحة السابقة (ص ${currentPage - 1})`}
                  >
                    <ChevronRight className="w-4 h-4 group-hover:scale-110 transition-transform" />
                    <span className="text-[8px] font-bold opacity-80">{toArabicIndic(currentPage - 1)}</span>
                  </button>
                )}

                {currentPage < 604 && (
                  <button
                    type="button"
                    onClick={(e) => {
                      e.stopPropagation();
                      setCurrentPage((p) => Math.min(604, p + 1));
                    }}
                    className="absolute left-2 top-1/2 -translate-y-1/2 z-20 w-8 h-12 rounded-r-xl bg-black/40 hover:bg-black/70 dark:bg-white/20 dark:hover:bg-white/40 text-white flex flex-col items-center justify-center shadow-lg transition backdrop-blur-sm border-y border-r border-white/20 group cursor-pointer"
                    title={`الصفحة التالية (ص ${currentPage + 1})`}
                  >
                    <ChevronLeft className="w-4 h-4 group-hover:scale-110 transition-transform" />
                    <span className="text-[8px] font-bold opacity-80">{toArabicIndic(currentPage + 1)}</span>
                  </button>
                )}

                {/* Mushaf Page Content with Finger Swipe + Two-Finger Pinch Zoom + Pointer Swipe */}
                <div
                  ref={mushafScrollRef}
                  onClick={() => {
                    if (suppressAyahClickRef.current) return;
                    if (!mushafControlsVisible) {
                      revealMushafControls();
                    } else {
                      setMushafControlsVisible(false);
                    }
                  }}
                  onTouchStart={(e) => {
                    if (e.touches.length === 2) {
                      const dx = e.touches[0].clientX - e.touches[1].clientX;
                      const dy = e.touches[0].clientY - e.touches[1].clientY;
                      pinchStartRef.current = {
                        dist: Math.hypot(dx, dy),
                        scale: zoomScale,
                      };
                      swipeStartRef.current = null;
                    } else if (e.touches.length === 1) {
                      pinchStartRef.current = null;
                      swipeStartRef.current = {
                        x: e.touches[0].clientX,
                        y: e.touches[0].clientY,
                      };
                    }
                  }}
                  onTouchMove={(e) => {
                    if (e.touches.length === 2 && pinchStartRef.current) {
                      const dx = e.touches[0].clientX - e.touches[1].clientX;
                      const dy = e.touches[0].clientY - e.touches[1].clientY;
                      const dist = Math.hypot(dx, dy);
                      if (pinchStartRef.current.dist > 10) {
                        const nextScale =
                          pinchStartRef.current.scale *
                          (dist / pinchStartRef.current.dist);
                        setZoomScale(
                          Number(Math.min(2.2, Math.max(0.75, nextScale)).toFixed(2))
                        );
                      }
                    }
                  }}
                  onTouchEnd={(e) => {
                    if (pinchStartRef.current) {
                      pinchStartRef.current = null;
                      return;
                    }
                    const start = swipeStartRef.current;
                    swipeStartRef.current = null;
                    if (!start || e.changedTouches.length === 0) return;
                    const dx = e.changedTouches[0].clientX - start.x;
                    const dy = e.changedTouches[0].clientY - start.y;
                    if (Math.abs(dx) > 26 && Math.abs(dx) > Math.abs(dy)) {
                      suppressAyahClickRef.current = true;
                      setTimeout(() => {
                        suppressAyahClickRef.current = false;
                      }, 120);
                      turnPageBySwipe(dx);
                    }
                  }}
                  onPointerDown={(e) => {
                    if (e.pointerType !== 'mouse') return;
                    swipeStartRef.current = {
                      x: e.clientX,
                      y: e.clientY,
                      pointerId: e.pointerId,
                    };
                  }}
                  onPointerUp={(e) => {
                    if (e.pointerType !== 'mouse') return;
                    const start = swipeStartRef.current;
                    swipeStartRef.current = null;
                    if (!start) return;
                    const dx = e.clientX - start.x;
                    const dy = e.clientY - start.y;
                    if (Math.abs(dx) > 28 && Math.abs(dx) > Math.abs(dy)) {
                      suppressAyahClickRef.current = true;
                      setTimeout(() => {
                        suppressAyahClickRef.current = false;
                      }, 120);
                      turnPageBySwipe(dx);
                    }
                  }}
                  className={`flex-1 overflow-y-auto select-none touch-pan-y relative flex flex-col m-1 rounded-2xl ${
                    isDark
                      ? mushafEdition === 'warsh'
                        ? 'bg-[#121916]'
                        : mushafEdition === 'qalun'
                        ? 'bg-[#101822]'
                        : 'bg-[#0F161E]'
                      : mushafEdition === 'warsh'
                      ? 'bg-[#FAF2DB]'
                      : mushafEdition === 'qalun'
                      ? 'bg-[#F3F8FA]'
                      : mushafEdition === 'shubah'
                      ? 'bg-[#F9F3E6]'
                      : mushafEdition === 'dori' || mushafEdition === 'soosi'
                      ? 'bg-[#F4F7F1]'
                      : mushafEdition === 'bazzi' || mushafEdition === 'qunbul'
                      ? 'bg-[#FAF4EE]'
                      : mushafEdition === 'tajweed-colored'
                      ? 'bg-[#FFFDF7]'
                      : mushafEdition === 'madinah-digital'
                      ? 'bg-white'
                      : 'bg-[#FCF7E8]'
                  } ${
                    islamicPatternEnabled
                      ? `border-[2px] ${
                          mushafEdition === 'warsh'
                            ? 'border-[#1B6B52]/75'
                            : mushafEdition === 'qalun'
                            ? 'border-[#1D4E78]/75'
                            : mushafEdition === 'shubah'
                            ? 'border-[#8A5A19]/75'
                            : mushafEdition === 'dori' || mushafEdition === 'soosi'
                            ? 'border-[#2E6B46]/75'
                            : mushafEdition === 'bazzi' || mushafEdition === 'qunbul'
                            ? 'border-[#7C3F2C]/70'
                            : mushafEdition === 'tajweed-colored'
                            ? 'border-[#B43448]/65'
                            : mushafEdition === 'madinah-digital'
                            ? 'border-emerald-700/40'
                            : 'border-[#9E7B3A]/85'
                        } shadow-inner p-[2px]`
                      : 'border border-black/10 p-1.5'
                  }`}
                >
                  <div
                    className={`flex-1 flex flex-col justify-between relative rounded-xl ${
                      islamicPatternEnabled
                        ? `border ${
                            mushafEdition === 'warsh'
                              ? 'border-[#1B6B52]/40'
                              : mushafEdition === 'qalun'
                              ? 'border-[#1D4E78]/40'
                              : mushafEdition === 'tajweed-colored'
                              ? 'border-[#B43448]/35'
                              : 'border-[#9E7B3A]/45'
                          } px-2 py-1`
                        : ''
                    }`}
                  >
                    {/* Corner Ornaments */}
                    {islamicPatternEnabled && (
                      <>
                        <span className="pointer-events-none absolute top-1 right-1.5 text-[10px] text-[#9E7B3A]/60">
                          ❖
                        </span>
                        <span className="pointer-events-none absolute top-1 left-1.5 text-[10px] text-[#9E7B3A]/60">
                          ❖
                        </span>
                        <span className="pointer-events-none absolute bottom-1 right-1.5 text-[10px] text-[#9E7B3A]/60">
                          ❖
                        </span>
                        <span className="pointer-events-none absolute bottom-1 left-1.5 text-[10px] text-[#9E7B3A]/60">
                          ❖
                        </span>
                      </>
                    )}

                    {/* Edition-specific Helper Bar: Tajweed Color Legend OR Digital Inline Search */}
                    {mushafEdition === 'tajweed-colored' && mushafControlsVisible && (
                      <div className="flex items-center justify-center gap-2 flex-wrap px-2 py-1 mb-1.5 rounded-lg bg-black/5 dark:bg-white/5 text-[9px] font-bold">
                        <span className="inline-flex items-center gap-1 text-rose-600 dark:text-rose-400">
                          <span className="w-2 h-2 rounded-full bg-rose-600" />
                          مدود
                        </span>
                        <span className="inline-flex items-center gap-1 text-emerald-600 dark:text-emerald-400">
                          <span className="w-2 h-2 rounded-full bg-emerald-600" />
                          غنة / إخفاء / إدغام
                        </span>
                        <span className="inline-flex items-center gap-1 text-blue-600 dark:text-blue-400">
                          <span className="w-2 h-2 rounded-full bg-blue-600" />
                          قلقلة
                        </span>
                        <span className="inline-flex items-center gap-1 text-slate-400">
                          <span className="w-2 h-2 rounded-full bg-slate-400" />
                          وصل / لا يُنطق
                        </span>
                      </div>
                    )}

                    {mushafEdition === 'madinah-digital' && mushafControlsVisible && (
                      <div
                        onClick={(e) => e.stopPropagation()}
                        className="flex items-center gap-1.5 px-2 py-1 mb-1.5 rounded-lg border border-black/10 bg-black/[0.03] dark:bg-white/[0.05]"
                      >
                        <Search className="w-3.5 h-3.5 opacity-60 shrink-0" />
                        <input
                          type="text"
                          value={digitalSearchQuery}
                          onChange={(e) => {
                            bumpMushafControlsTimer();
                            setDigitalSearchQuery(e.target.value);
                          }}
                          placeholder="ابحث داخل الصفحة (مثال: الكهف، عددًا)..."
                          className="w-full bg-transparent text-[11px] focus:outline-none"
                        />
                        {digitalSearchQuery && (
                          <button
                            type="button"
                            onClick={() => setDigitalSearchQuery('')}
                            className="text-[10px] opacity-60 hover:opacity-100"
                          >
                            ✕
                          </button>
                        )}
                      </div>
                    )}

                    {/* Top Madinah Page Header inside Ornate Frame */}
                    <div className="flex items-center justify-between gap-1 px-1.5 pb-1 mb-1 border-b border-[#9E7B3A]/35 text-[11px] font-amiri shrink-0">
                      <button
                        type="button"
                        onClick={(e) => {
                          e.stopPropagation();
                          setShowSurahPickerModal(true);
                        }}
                        className={`font-bold inline-flex items-center gap-1 px-1.5 py-0.5 rounded-lg hover:bg-black/5 dark:hover:bg-white/10 transition cursor-pointer shrink-0 ${palette.accent}`}
                        title="اضغط لاختيار وتغيير السورة"
                      >
                        <BookOpen className="w-3.5 h-3.5 opacity-80" />
                        <span>سُورَةُ {currentPrimarySurah}</span>
                        <ChevronDown className="w-3 h-3 opacity-70" />
                      </button>

                      {playingAyahParts && (
                        <div className="inline-flex items-center gap-1 rounded-lg bg-amber-500/15 border border-amber-500/40 px-1.5 py-0.5 text-[10px] font-cairo font-bold text-[#8B6A2B] dark:text-amber-300 min-w-0">
                          <button
                            type="button"
                            onClick={(e) => {
                              e.stopPropagation();
                              jumpToPlayingAyah();
                            }}
                            className="truncate hover:underline cursor-pointer"
                            title="الانتقال إلى الآية المقروءة"
                          >
                            {isPlayingAyahOnCurrentPage
                              ? `${isAyahAudioPlaying ? 'يُتلى' : 'متوقف'} ﴿${toArabicIndic(
                                  playingAyahParts.ayahNumber
                                )}﴾`
                              : `يُتلى: ${playingAyahParts.surahNameAr} ﴿${toArabicIndic(
                                  playingAyahParts.ayahNumber
                                )}﴾ · انتقال`}
                          </button>
                          <button
                            type="button"
                            onClick={(e) => {
                              e.stopPropagation();
                              stopAyahAudio();
                            }}
                            className="opacity-70 hover:opacity-100 px-0.5"
                            title="إيقاف التلاوة"
                          >
                            <X className="w-3 h-3" />
                          </button>
                        </div>
                      )}

                      <div className="flex items-center gap-1.5 shrink-0">
                        <button
                          type="button"
                          onClick={(e) => {
                            e.stopPropagation();
                            togglePageBookmark(currentPage, currentPrimarySurah);
                          }}
                          className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold transition cursor-pointer ${
                            pageBookmarks.some((b) => b.page === currentPage)
                              ? 'bg-amber-500/25 text-amber-800 dark:text-amber-300 border border-amber-500/50 shadow-xs'
                              : 'text-[#9E7B3A] hover:bg-amber-500/10 border border-[#9E7B3A]/30'
                          }`}
                          title={
                            pageBookmarks.some((b) => b.page === currentPage)
                              ? 'انقر لإزالة العلامة المرجعية لهذه الصفحة'
                              : 'انقر لحفظ هذه الصفحة كعلامة مرجعية'
                          }
                        >
                          <Bookmark className="w-3 h-3" />
                          <span>
                            {pageBookmarks.some((b) => b.page === currentPage) ? 'علامة' : 'حفظ علامة'}
                          </span>
                        </button>

                        <button
                          type="button"
                          onClick={(e) => {
                            e.stopPropagation();
                            setQuickPageDraft(String(currentPage));
                            setShowPageJumpInput((prev) => !prev);
                            revealMushafControls();
                          }}
                          className="text-[#8B6A2B] dark:text-amber-300 font-semibold hover:underline cursor-pointer shrink-0"
                          title="انتقال للجزء أو رقم الصفحة"
                        >
                          الجزء {toArabicIndic(currentJuz)} · الحزب {toArabicIndic(currentHizb)}
                        </button>
                      </div>
                    </div>

                    {/* Mushaf Text Body */}
                    <div className="flex-1 flex flex-col justify-start">
                      {loadingPage ? (
                        <div className="py-16 flex flex-col items-center justify-center gap-2 text-xs">
                          <Loader2 className={`w-6 h-6 animate-spin ${palette.accent}`} />
                          <span>جاري تحميل الصفحة {toArabicIndic(currentPage)}...</span>
                        </div>
                      ) : pageAyahs.length === 0 ? (
                        <div className="py-16 text-center text-xs">
                          تعذر تحميل الصفحة حالياً.
                        </div>
                      ) : mushafEdition === 'madinah-scanned' &&
                        madinahLines &&
                        madinahLines.length > 0 ? (
                        /* FIXED 15-LINE KING FAHD MADINAH MUSHAF LAYOUT */
                        <div className="w-full overflow-x-auto py-1">
                          <div
                            dir="rtl"
                            className="font-quran space-y-[3px] mx-auto origin-top-right transition-transform"
                            style={{
                              width:
                                zoomScale > 1
                                  ? `${Math.round(100 * zoomScale)}%`
                                  : '100%',
                              fontSize: `${Math.max(
                                11,
                                Number((13.6 * zoomScale).toFixed(1))
                              )}px`,
                            }}
                          >
                            {madinahLines.map((line) => {
                              if (line.kind === 'surah-header') {
                                return (
                                  <div
                                    key={line.lineNumber}
                                    className="rounded-lg border border-[#9E7B3A]/75 bg-gradient-to-l from-[#9E7B3A]/18 via-[#0B4F44]/10 to-[#9E7B3A]/18 px-2 py-0.5 text-center"
                                  >
                                    <div className="flex items-center justify-between text-[11px] font-amiri font-bold">
                                      <span className="text-[#9E7B3A]">❁</span>
                                      <span className={palette.accent}>
                                        سُورَةُ {line.surahNameAr}
                                      </span>
                                      <span className="text-[#9E7B3A]">❁</span>
                                    </div>
                                  </div>
                                );
                              }

                              if (line.kind === 'bismillah') {
                                return (
                                  <div
                                    key={line.lineNumber}
                                    className="text-center font-uthmani font-bold leading-snug py-0.5"
                                  >
                                    {renderAyahWithLafzAlJalalah(
                                      'بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ'
                                    )}
                                  </div>
                                );
                              }

                              if (line.kind === 'empty' || !line.words) {
                                return <div key={line.lineNumber} className="h-3" />;
                              }

                              const isShortCenteredPage = currentPage <= 2;
                              return (
                                <div
                                  key={line.lineNumber}
                                  className={`flex items-center w-full whitespace-nowrap leading-[1.85] ${
                                    isShortCenteredPage
                                      ? 'justify-center gap-1.5'
                                      : 'justify-between gap-[2px]'
                                  }`}
                                >
                                  {line.words.map((w, wIdx) => {
                                    const ayahKey = `${w.surahNumber}_${w.numberInSurah}`;
                                    const isPlayingWord = playingAyahKey === ayahKey;
                                    const isQuickSelectedWord =
                                      selectedQuickAyah?.surahNumber === w.surahNumber &&
                                      selectedQuickAyah?.numberInSurah === w.numberInSurah;
                                    const isInRepeatRange =
                                      repeatMode === 'ayah' &&
                                      w.surahNumber === activeRepeatSurahNum &&
                                      w.numberInSurah >= repeatStartAyah &&
                                      w.numberInSurah <= repeatEndAyah;

                                    return (
                                      <span
                                        key={`${line.lineNumber}_${wIdx}`}
                                        data-ayah-key={ayahKey}
                                        onDoubleClick={(e) => {
                                          if (suppressAyahClickRef.current) return;
                                          e.stopPropagation();
                                          bumpMushafControlsTimer();
                                          const targetAyah = pageAyahs.find(
                                            (a) =>
                                              a.surahNumber === w.surahNumber &&
                                              a.numberInSurah === w.numberInSurah
                                          );
                                          if (targetAyah) setSelectedQuickAyah(targetAyah);
                                        }}
                                        className={`cursor-pointer rounded px-[1px] transition-colors ${
                                          isPlayingWord
                                            ? isAyahAudioPlaying
                                              ? 'bg-emerald-600/22 dark:bg-emerald-900/45 ring-1 ring-emerald-600/40 rounded'
                                              : 'bg-emerald-600/15 dark:bg-emerald-900/30 ring-1 ring-emerald-600/30 rounded'
                                            : isQuickSelectedWord
                                            ? 'bg-emerald-500/20 ring-1 ring-emerald-600/45'
                                            : isInRepeatRange
                                            ? 'bg-amber-500/20'
                                            : 'hover:bg-[#9E7B3A]/12'
                                        }`}
                                      >
                                        {w.isEndMarker ? (
                                          <span className="text-[#8F6B29] dark:text-amber-400 font-uthmani font-bold select-none">
                                            {'\uFD3F'}
                                            {toArabicIndic(w.numberInSurah)}
                                            {'\uFD3E'}
                                          </span>
                                        ) : (
                                          renderAyahWithLafzAlJalalah(w.text)
                                        )}
                                      </span>
                                    );
                                  })}
                                </div>
                              );
                            })}
                          </div>
                        </div>
                      ) : (
                        <div
                          className={`space-y-3 ${
                            mushafEdition !== 'madinah-scanned' &&
                            mushafEdition !== 'madinah-digital' &&
                            mushafEdition !== 'tajweed-colored'
                              ? 'font-amiri'
                              : getFontClassName(fontStyle)
                          }`}
                          style={{ fontSize: `${Math.round(19.5 * zoomScale)}px` }}
                        >
                          {pageSurahGroups.map((group) => {
                            const startsAtAyahOne =
                              group.ayahs[0]?.numberInSurah === 1;
                            const surahMeta = FULL_SURAH_DIRECTORY.find(
                              (s) => s.number === group.surahNumber
                            );

                            return (
                              <div key={group.surahNumber} className="space-y-2">
                                {startsAtAyahOne && (
                                  <div className="space-y-1.5 my-1">
                                    {/* Ornate Surah Cartouche */}
                                    <div
                                      className={`relative rounded-xl border-[1.5px] px-3 py-1.5 text-center shadow-sm ${
                                        mushafEdition === 'warsh'
                                          ? 'border-[#1B6B52]/70 bg-gradient-to-l from-[#1B6B52]/15 via-amber-500/10 to-[#1B6B52]/15'
                                          : mushafEdition === 'qalun'
                                          ? 'border-[#1D4E78]/70 bg-gradient-to-l from-[#1D4E78]/15 via-amber-500/10 to-[#1D4E78]/15'
                                          : mushafEdition === 'dori' || mushafEdition === 'soosi'
                                          ? 'border-[#2E6B46]/70 bg-gradient-to-l from-[#2E6B46]/15 via-amber-500/10 to-[#2E6B46]/15'
                                          : mushafEdition === 'bazzi' || mushafEdition === 'qunbul'
                                          ? 'border-[#7C3F2C]/70 bg-gradient-to-l from-[#7C3F2C]/15 via-amber-500/10 to-[#7C3F2C]/15'
                                          : 'border-[#9E7B3A]/75 bg-gradient-to-l from-[#9E7B3A]/15 via-[#0B4F44]/10 to-[#9E7B3A]/15'
                                      }`}
                                    >
                                      <div className="flex items-center justify-between gap-2 text-xs font-amiri font-bold">
                                        <span className="text-[#9E7B3A]">❁</span>
                                        <span className={`text-sm ${palette.accent}`}>
                                          سُورَةُ {group.surahNameAr}
                                        </span>
                                        <span className="text-[#9E7B3A]">❁</span>
                                      </div>
                                      <div className="text-[9px] font-cairo opacity-75">
                                        {group.revelationTypeAr} · آياتها{' '}
                                        {toArabicIndic(
                                          surahMeta?.ayahCount ?? group.ayahs.length
                                        )}
                                      </div>
                                    </div>

                                    {group.surahNumber !== 1 &&
                                      group.surahNumber !== 9 && (
                                        <div className="text-center font-uthmani text-[1em] font-bold py-0.5">
                                          {renderAyahWithLafzAlJalalah(
                                            'بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ'
                                          )}
                                        </div>
                                      )}
                                  </div>
                                )}

                                {/* Continuous Flowing Inline Quran Text */}
                                <p
                                  dir="rtl"
                                  className={`${
                                    currentPage <= 2
                                      ? 'text-center leading-[2.3]'
                                      : 'text-justify leading-[2.15]'
                                  } break-words`}
                                >
                                  {group.ayahs.map((ayah) => {
                                    const ayahKey = `${ayah.surahNumber}_${ayah.numberInSurah}`;
                                    const isPlayingThis = playingAyahKey === ayahKey;
                                    const isQuickSelectedThis =
                                      selectedQuickAyah?.surahNumber === ayah.surahNumber &&
                                      selectedQuickAyah?.numberInSurah === ayah.numberInSurah;
                                    const isInRepeatRange =
                                      repeatMode === 'ayah' &&
                                      ayah.surahNumber === activeRepeatSurahNum &&
                                      ayah.numberInSurah >= repeatStartAyah &&
                                      ayah.numberInSurah <= repeatEndAyah;

                                    return (
                                      <span
                                        key={ayahKey}
                                        data-ayah-key={ayahKey}
                                        onDoubleClick={(e) => {
                                          if (suppressAyahClickRef.current) return;
                                          e.stopPropagation();
                                          bumpMushafControlsTimer();
                                          setSelectedQuickAyah(ayah);
                                        }}
                                        className={`cursor-pointer transition rounded-md px-0.5 ${
                                          isPlayingThis
                                            ? isAyahAudioPlaying
                                              ? 'bg-emerald-600/22 dark:bg-emerald-900/45 ring-1 ring-emerald-600/40 rounded'
                                              : 'bg-emerald-600/15 dark:bg-emerald-900/30 ring-1 ring-emerald-600/30 rounded'
                                            : isQuickSelectedThis
                                            ? 'bg-emerald-500/20 ring-1 ring-emerald-600/50'
                                            : isInRepeatRange
                                            ? 'bg-amber-500/18 ring-1 ring-amber-500/40'
                                            : 'hover:bg-[#9E7B3A]/10'
                                        }`}
                                      >
                                        {renderMushafTextByEdition(
                                          ayah,
                                          mushafEdition,
                                          digitalSearchQuery
                                        )}
                                        <span
                                          className={`inline-block mx-1 font-uthmani font-bold select-none ${
                                            mushafEdition === 'warsh'
                                              ? 'text-emerald-700 dark:text-emerald-400'
                                              : mushafEdition === 'qalun'
                                              ? 'text-sky-700 dark:text-sky-400'
                                              : 'text-[#8F6B29] dark:text-amber-400'
                                          }`}
                                        >
                                          {'\uFD3F'}
                                          {toArabicIndic(ayah.numberInSurah)}
                                          {'\uFD3E'}
                                        </span>{' '}
                                      </span>
                                    );
                                  })}
                                </p>
                              </div>
                            );
                          })}
                        </div>
                      )}
                    </div>

                    {/* Bottom Quick Page Navigation Medallion inside Ornate Frame */}
                    <div
                      onClick={(e) => e.stopPropagation()}
                      className="flex items-center justify-between gap-2 pt-2 mt-2 border-t border-[#9E7B3A]/35 shrink-0"
                    >
                      <button
                        type="button"
                        disabled={currentPage <= 1}
                        onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
                        className="inline-flex items-center gap-0.5 px-2 py-0.5 rounded-full border border-[#9E7B3A]/35 bg-[#9E7B3A]/10 text-[10px] font-bold text-[#8B6A2B] dark:text-amber-300 disabled:opacity-35 hover:bg-[#9E7B3A]/20"
                        title="الصفحة السابقة"
                      >
                        <ChevronRight className="w-3 h-3" />
                        <span>السابقة</span>
                      </button>

                      <button
                        type="button"
                        onClick={() => {
                          revealMushafControls();
                          setQuickPageDraft(String(currentPage));
                          setShowPageJumpInput(true);
                        }}
                        className="px-3 py-0.5 rounded-full border border-[#9E7B3A]/55 bg-[#9E7B3A]/15 text-[11px] font-amiri font-bold text-[#8B6A2B] dark:text-amber-300 tabular-nums hover:bg-[#9E7B3A]/25"
                        title="انتقال سريع إلى صفحة"
                      >
                        {toArabicIndic(currentPage)} / ٦٠٤
                      </button>

                      <button
                        type="button"
                        disabled={currentPage >= 604}
                        onClick={() => setCurrentPage((p) => Math.min(604, p + 1))}
                        className="inline-flex items-center gap-0.5 px-2 py-0.5 rounded-full border border-[#9E7B3A]/35 bg-[#9E7B3A]/10 text-[10px] font-bold text-[#8B6A2B] dark:text-amber-300 disabled:opacity-35 hover:bg-[#9E7B3A]/20"
                        title="الصفحة التالية"
                      >
                        <span>التالية</span>
                        <ChevronLeft className="w-3 h-3" />
                      </button>
                    </div>
                  </div>
                </div>

                {/* Floating Page Scrubber & Quick Navigation Footer */}
                {mushafControlsVisible && (
                  <div
                    onPointerDown={bumpMushafControlsTimer}
                    className={`absolute bottom-14 inset-x-2 z-20 px-3 py-2 rounded-2xl border border-amber-500/35 shadow-xl space-y-1.5 text-xs ${palette.surface}`}
                  >
                    {(() => {
                      const previewNum = scrubberPage ?? currentPage;
                      const previewSurah = getSurahMetaForPage(previewNum);
                      return (
                        <>
                          <div className="flex items-center justify-between text-[10px] font-bold px-0.5">
                            <span className={palette.accent}>
                              سورة {previewSurah.nameAr}
                            </span>
                            <span className="opacity-75 tabular-nums">
                              صفحة {toArabicIndic(previewNum)} من ٦٠٤
                            </span>
                          </div>
                          <div className="flex items-center gap-2">
                            <button
                              type="button"
                              disabled={currentPage <= 1}
                              onClick={() => {
                                bumpMushafControlsTimer();
                                setCurrentPage((p) => Math.max(1, p - 1));
                              }}
                              className={`px-2 py-1 rounded-lg inline-flex items-center gap-0.5 disabled:opacity-40 shrink-0 text-[11px] font-bold ${palette.chipIdle}`}
                            >
                              <ChevronRight className="w-3.5 h-3.5" />
                              <span>السابقة</span>
                            </button>

                            <input
                              type="range"
                              dir="rtl"
                              min={1}
                              max={604}
                              value={previewNum}
                              onChange={(e) => {
                                bumpMushafControlsTimer();
                                setScrubberPage(Number(e.target.value));
                              }}
                              onMouseUp={() => {
                                if (scrubberPage !== null) {
                                  setCurrentPage(scrubberPage);
                                  setScrubberPage(null);
                                }
                              }}
                              onTouchEnd={() => {
                                if (scrubberPage !== null) {
                                  setCurrentPage(scrubberPage);
                                  setScrubberPage(null);
                                }
                              }}
                              onKeyUp={() => {
                                if (scrubberPage !== null) {
                                  setCurrentPage(scrubberPage);
                                  setScrubberPage(null);
                                }
                              }}
                              aria-label="شريط التنقل السريع بين صفحات المصحف"
                              className="flex-1 min-w-0 accent-emerald-700 cursor-pointer"
                            />

                            <button
                              type="button"
                              disabled={currentPage >= 604}
                              onClick={() => {
                                bumpMushafControlsTimer();
                                setCurrentPage((p) => Math.min(604, p + 1));
                              }}
                              className={`px-2 py-1 rounded-lg inline-flex items-center gap-0.5 disabled:opacity-40 shrink-0 text-[11px] font-bold ${palette.chipIdle}`}
                            >
                              <span>التالية</span>
                              <ChevronLeft className="w-3.5 h-3.5" />
                            </button>
                          </div>

                          {/* Quick Jump Buttons (+10 / +5 / -5 / -10) */}
                          <div className="flex items-center justify-center gap-1.5 pt-0.5">
                            <button
                              type="button"
                              disabled={currentPage <= 10}
                              onClick={() => {
                                bumpMushafControlsTimer();
                                setCurrentPage((p) => Math.max(1, p - 10));
                              }}
                              className="px-2 py-0.5 rounded text-[10px] font-bold border border-black/10 dark:border-white/10 hover:bg-black/5 disabled:opacity-30 tabular-nums"
                            >
                              -١٠ ص
                            </button>
                            <button
                              type="button"
                              disabled={currentPage <= 5}
                              onClick={() => {
                                bumpMushafControlsTimer();
                                setCurrentPage((p) => Math.max(1, p - 5));
                              }}
                              className="px-2 py-0.5 rounded text-[10px] font-bold border border-black/10 dark:border-white/10 hover:bg-black/5 disabled:opacity-30 tabular-nums"
                            >
                              -٥ ص
                            </button>
                            <span className="text-[10px] opacity-40">|</span>
                            <button
                              type="button"
                              disabled={currentPage >= 600}
                              onClick={() => {
                                bumpMushafControlsTimer();
                                setCurrentPage((p) => Math.min(604, p + 5));
                              }}
                              className="px-2 py-0.5 rounded text-[10px] font-bold border border-black/10 dark:border-white/10 hover:bg-black/5 disabled:opacity-30 tabular-nums"
                            >
                              +٥ ص
                            </button>
                            <button
                              type="button"
                              disabled={currentPage >= 595}
                              onClick={() => {
                                bumpMushafControlsTimer();
                                setCurrentPage((p) => Math.min(604, p + 10));
                              }}
                              className="px-2 py-0.5 rounded text-[10px] font-bold border border-black/10 dark:border-white/10 hover:bg-black/5 disabled:opacity-30 tabular-nums"
                            >
                              +١٠ ص
                            </button>
                          </div>
                        </>
                      );
                    })()}
                  </div>
                )}

                {/* Ayah Tap Quick-Action Popup: Play | Repeat | Tafsir */}
                {selectedQuickAyah && (
                  <div
                    onClick={() => setSelectedQuickAyah(null)}
                    className="absolute inset-0 z-30 bg-black/35 flex items-center justify-center p-4"
                  >
                    <div
                      onClick={(e) => e.stopPropagation()}
                      className={`w-full max-w-[310px] rounded-2xl p-3.5 border border-[#9E7B3A]/45 shadow-2xl space-y-3 ${palette.surface} ${palette.text}`}
                    >
                      <div className="flex items-center justify-between gap-2">
                        <div className={`text-xs font-bold ${palette.accent}`}>
                          سورة {selectedQuickAyah.surahNameAr} · الآية{' '}
                          {toArabicIndic(selectedQuickAyah.numberInSurah)}
                        </div>
                        <button
                          type="button"
                          onClick={() => setSelectedQuickAyah(null)}
                          className="p-1 rounded-lg bg-black/5 hover:bg-black/10"
                          aria-label="إغلاق"
                        >
                          <X className="w-3.5 h-3.5" />
                        </button>
                      </div>

                      <div className="font-uthmani text-sm leading-relaxed text-center px-2.5 py-2 rounded-xl bg-black/5 line-clamp-2">
                        {selectedQuickAyah.textUthmani}
                      </div>

                      <div className="grid grid-cols-3 gap-2">
                        <button
                          type="button"
                          onClick={() => {
                            const target = selectedQuickAyah;
                            setSelectedQuickAyah(null);
                            playAyahAudio(target);
                          }}
                          className={`py-2.5 px-2 rounded-xl flex flex-col items-center justify-center gap-1 text-white text-[11px] font-bold shadow-sm ${palette.primaryBg}`}
                        >
                          <Play className="w-4 h-4" />
                          <span>تشغيل</span>
                        </button>

                        <button
                          type="button"
                          onClick={() => {
                            const target = selectedQuickAyah;
                            const targetMeta = FULL_SURAH_DIRECTORY.find(
                              (d) => d.number === target.surahNumber
                            );
                            setSelectedQuickAyah(null);
                            isPlayingContinuationTailRef.current = false;
                            setRepeatTargetSurah({
                              surahNumber: target.surahNumber,
                              surahNameAr: target.surahNameAr,
                              ayahCount: targetMeta?.ayahCount ?? 7,
                            });
                            setRepeatMode('ayah');
                            setRepeatStartAyah(target.numberInSurah);
                            setRepeatEndAyah(target.numberInSurah);
                            setCurrentRepeatCount(0);
                            repeatConfigRef.current.repeatMode = 'ayah';
                            repeatConfigRef.current.repeatSurahNumber = target.surahNumber;
                            repeatConfigRef.current.repeatStartAyah = target.numberInSurah;
                            repeatConfigRef.current.repeatEndAyah = target.numberInSurah;
                            repeatConfigRef.current.currentRepeatCount = 0;
                            setShowRepeatSheet(true);
                          }}
                          className={`py-2.5 px-2 rounded-xl flex flex-col items-center justify-center gap-1 text-[11px] font-bold border border-[#9E7B3A]/35 ${palette.chipIdle}`}
                        >
                          <Repeat className="w-4 h-4" />
                          <span>تكرار</span>
                        </button>

                        <button
                          type="button"
                          onClick={() => {
                            const target = selectedQuickAyah;
                            setSelectedQuickAyah(null);
                            setTafsirAyah(target);
                          }}
                          className={`py-2.5 px-2 rounded-xl flex flex-col items-center justify-center gap-1 text-[11px] font-bold border border-[#9E7B3A]/35 ${palette.chipIdle}`}
                        >
                          <BookOpen className="w-4 h-4" />
                          <span>تفسير</span>
                        </button>
                      </div>

                      <button
                        type="button"
                        onClick={() => {
                          const target = selectedQuickAyah;
                          setSelectedQuickAyah(null);
                          setShareCardAyah({
                            textUthmani: target.textUthmani,
                            surahLabel: `سورة ${target.surahNameAr} · آية ${toArabicIndic(
                              target.numberInSurah
                            )}`,
                          });
                        }}
                        className={`w-full py-2 px-3 rounded-xl border border-[#D8B25C]/50 bg-[#D8B25C]/12 text-[11px] font-bold flex items-center justify-center gap-1.5 ${palette.accent}`}
                      >
                        <Share2 className="w-3.5 h-3.5" />
                        <span>مشاركة الآية كصورة مزخرفة (#رفيق_القرآن)</span>
                      </button>

                      {(() => {
                        const matchCount = countLinkedMutashabihatForAyah(
                          selectedQuickAyah.surahNumber,
                          selectedQuickAyah.numberInSurah
                        );
                        return matchCount > 0 ? (
                          <button
                            type="button"
                            onClick={() => {
                              const target = selectedQuickAyah;
                              setSelectedQuickAyah(null);
                              setMutashabihatAyah(target);
                            }}
                            className="w-full py-2 px-3 rounded-xl border border-amber-500/45 bg-amber-500/12 text-[11px] font-bold flex items-center justify-center gap-1.5 text-amber-800 dark:text-amber-300"
                          >
                            <GitCompareArrows className="w-3.5 h-3.5" />
                            <span>متشابهات هذه الآية ({toArabicIndic(matchCount)})</span>
                          </button>
                        ) : (
                          <button
                            type="button"
                            onClick={() => {
                              setSelectedQuickAyah(null);
                              setActiveScreen('mutashabihat');
                            }}
                            className={`w-full py-2 px-3 rounded-xl border border-[#9E7B3A]/25 text-[10px] font-semibold flex items-center justify-center gap-1.5 ${palette.chipIdle}`}
                          >
                            <GitCompareArrows className="w-3.5 h-3.5 opacity-80" />
                            <span>استعراض فهرس المتشابهات القرآنية</span>
                          </button>
                        );
                      })()}
                    </div>
                  </div>
                )}

                {/* Searchable Reciter Picker Bottom Sheet */}
                {showReciterPicker && (() => {
                  const q = reciterSearchQuery.trim();
                  const favSet = new Set(favoriteReciterIds);
                  const filtered = MUSHAF_RECITERS.filter((r) => {
                    if (reciterFilter === 'favorites' && !favSet.has(r.id)) return false;
                    if (reciterFilter === 'warsh' && !r.name.includes('ورش')) return false;
                    if (reciterFilter === 'mujawwad' && !r.name.includes('مجود')) return false;
                    if (reciterFilter === 'muallim' && !r.name.includes('معلم') && !r.name.includes('تعليمي')) return false;
                    if (reciterFilter === 'hafs' && r.name.includes('ورش')) return false;
                    if (!q) return true;
                    return r.name.includes(q);
                  });
                  const sorted = [...filtered].sort((a, b) => {
                    const aFav = favSet.has(a.id) ? 1 : 0;
                    const bFav = favSet.has(b.id) ? 1 : 0;
                    return bFav - aFav;
                  });
                  const hasBothGroups =
                    reciterFilter !== 'favorites' &&
                    sorted.some((r) => favSet.has(r.id)) &&
                    sorted.some((r) => !favSet.has(r.id));
                  return (
                    <div
                      onClick={() => setShowReciterPicker(false)}
                      className="absolute inset-0 z-40 bg-black/55 flex flex-col justify-end"
                    >
                      <div
                        onClick={(e) => e.stopPropagation()}
                        className={`rounded-t-3xl p-4 ${palette.surface} ${palette.text} border-t border-slate-500/20 max-h-[82%] flex flex-col gap-3 shadow-2xl`}
                      >
                        <div className="flex items-center justify-between gap-2">
                          <div>
                            <h3 className="text-sm font-bold">اختر القارئ</h3>
                            <p className={`text-[10px] ${palette.muted}`}>
                              {MUSHAF_RECITERS.length} قارئاً معتمداً · المفضلة: {favoriteReciterIds.length}
                            </p>
                          </div>
                          <button
                            type="button"
                            onClick={() => setShowReciterPicker(false)}
                            aria-label="إغلاق قائمة القراء"
                            className="w-8 h-8 rounded-full hover:bg-slate-500/15 flex items-center justify-center cursor-pointer"
                          >
                            <X className="w-4 h-4" />
                          </button>
                        </div>

                        <div className="relative">
                          <Search className={`w-3.5 h-3.5 absolute right-3 top-1/2 -translate-y-1/2 ${palette.muted}`} />
                          <input
                            type="text"
                            value={reciterSearchQuery}
                            onChange={(e) => setReciterSearchQuery(e.target.value)}
                            placeholder="ابحث باسم الشيخ..."
                            className="w-full rounded-xl border border-slate-500/30 bg-transparent pr-8 pl-3 py-2 text-xs focus:outline-none focus:ring-2 focus:ring-teal-600/40"
                          />
                        </div>

                        <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5">
                          {(
                            [
                              { id: 'all', label: 'الكل' },
                              {
                                id: 'favorites',
                                label:
                                  favoriteReciterIds.length > 0
                                    ? `المفضلة (${favoriteReciterIds.length})`
                                    : 'المفضلة',
                              },
                              { id: 'hafs', label: 'حفص' },
                              { id: 'warsh', label: 'ورش' },
                              { id: 'mujawwad', label: 'مجود' },
                              { id: 'muallim', label: 'معلم' },
                            ] as const
                          ).map((tab) => (
                            <button
                              key={tab.id}
                              type="button"
                              onClick={() => setReciterFilter(tab.id)}
                              className={`px-2.5 py-1 rounded-lg text-[10px] font-bold whitespace-nowrap cursor-pointer inline-flex items-center gap-1 ${
                                reciterFilter === tab.id ? palette.chipActive : palette.chipIdle
                              }`}
                            >
                              {tab.id === 'favorites' && (
                                <Star className="w-3 h-3 fill-amber-400 text-amber-500" />
                              )}
                              <span>{tab.label}</span>
                            </button>
                          ))}
                        </div>

                        <div className="flex-1 overflow-y-auto space-y-1 pr-0.5">
                          {sorted.length === 0 ? (
                            <div className={`text-center py-8 text-xs ${palette.muted}`}>
                              {reciterFilter === 'favorites' && !q
                                ? 'اضغط على النجمة بجانب أي شيخ لإضافته إلى مفضلتك'
                                : 'لا يوجد قارئ مطابق للبحث'}
                            </div>
                          ) : (
                            sorted.map((reciter, idx) => {
                              const isSelected = reciter.id === selectedReciterId;
                              const isFav = favSet.has(reciter.id);
                              const prevIsFav = idx > 0 && favSet.has(sorted[idx - 1].id);
                              return (
                                <div key={reciter.id}>
                                  {hasBothGroups && idx === 0 && isFav && (
                                    <div className="text-[10px] font-bold text-amber-600 dark:text-amber-400 px-2 pt-0.5 pb-1">
                                      الشيوخ المفضّلون
                                    </div>
                                  )}
                                  {hasBothGroups && !isFav && prevIsFav && (
                                    <div className={`text-[10px] font-bold ${palette.muted} px-2 pt-2.5 pb-1 border-t border-slate-500/15 mt-1.5`}>
                                      باقي القراء
                                    </div>
                                  )}
                                  <div
                                    className={`w-full flex items-center justify-between gap-1.5 rounded-xl px-2 py-1 transition-colors ${
                                      isSelected
                                        ? `${palette.primaryBg} text-white font-bold`
                                        : isFav
                                        ? 'bg-amber-500/10 hover:bg-amber-500/15'
                                        : 'hover:bg-slate-500/10'
                                    }`}
                                  >
                                    <button
                                      type="button"
                                      onClick={() => {
                                        handleChangeReciter(reciter.id);
                                        setShowReciterPicker(false);
                                      }}
                                      className="flex-1 min-w-0 flex items-center justify-between gap-2 px-1 py-1.5 text-right text-xs cursor-pointer"
                                    >
                                      <span className="truncate">{reciter.name}</span>
                                      {isSelected && <Check className="w-4 h-4 shrink-0" />}
                                    </button>
                                    <button
                                      type="button"
                                      onClick={() => toggleFavoriteReciter(reciter.id)}
                                      aria-label={isFav ? 'إزالة من المفضلة' : 'إضافة إلى المفضلة'}
                                      title={isFav ? 'إزالة من المفضلة' : 'إضافة إلى المفضلة'}
                                      className="p-1.5 rounded-lg hover:bg-black/10 shrink-0 cursor-pointer"
                                    >
                                      <Star
                                        className={`w-4 h-4 ${
                                          isFav
                                            ? 'fill-amber-400 text-amber-400'
                                            : isSelected
                                            ? 'text-white/75'
                                            : 'text-slate-400'
                                        }`}
                                      />
                                    </button>
                                  </div>
                                </div>
                              );
                            })
                          )}
                        </div>
                      </div>
                    </div>
                  );
                })()}

                {/* Advanced Repeat Settings Bottom Sheet Matching Ayah App Screenshot 1 */}
                {showRepeatSheet && (() => {
                  const effectiveToSurahNum = repeatToSurahNumber ?? activeRepeatSurahNum;
                  const effectiveToSurahMeta = FULL_SURAH_DIRECTORY.find(
                    (d) => d.number === effectiveToSurahNum
                  );
                  const effectiveToSurahAyahCount =
                    effectiveToSurahMeta?.ayahCount ?? activeRepeatSurahAyahCount;
                  const repeatCountOptions = [
                    { val: -1, label: '∞' },
                    { val: 1, label: '١' },
                    { val: 2, label: '٢' },
                    { val: 3, label: '٣' },
                    { val: 5, label: '٥' },
                    { val: 10, label: '١٠' },
                  ];
                  const speedOptions = [
                    { val: 0.75, label: '٠,٧٥' },
                    { val: 1.0, label: '١' },
                    { val: 1.25, label: '١,٢٥' },
                    { val: 1.5, label: '١,٥' },
                  ];
                  return (
                    <div className="absolute inset-0 z-30 bg-black/50 flex flex-col justify-end">
                      <div
                        className={`rounded-t-3xl p-4 ${palette.surface} ${palette.text} border-t border-slate-500/20 max-h-[90%] overflow-y-auto space-y-4 shadow-2xl`}
                      >
                        {/* Top Tabs: Collapse ⌵ | Tag 🏷 | Globe 🌐 | Play ▶ (Active) */}
                        <div className="flex items-center justify-between pb-1 border-b border-slate-500/15">
                          <button
                            type="button"
                            onClick={() => setShowRepeatSheet(false)}
                            className={`p-1 rounded-lg ${palette.text} opacity-80 hover:bg-slate-500/10 cursor-pointer`}
                            aria-label="إغلاق"
                          >
                            <ChevronDown className="w-6 h-6" />
                          </button>

                          <div className="flex items-center gap-5">
                            <button
                              type="button"
                              onClick={() => {
                                setShowRepeatSheet(false);
                                setMushafIndexTab('bookmarks');
                                setShowSurahPickerModal(true);
                              }}
                              className={`p-1 ${palette.muted} hover:opacity-100 cursor-pointer`}
                              title="العلامات"
                            >
                              <Tag className="w-5 h-5" />
                            </button>

                            <button
                              type="button"
                              onClick={() => {
                                setShowRepeatSheet(false);
                                if (pageAyahs.length > 0) {
                                  setTafsirAyah(pageAyahs[0]);
                                }
                              }}
                              className={`p-1 ${palette.muted} hover:opacity-100 cursor-pointer`}
                              title="التفسير"
                            >
                              <Globe className="w-5 h-5" />
                            </button>

                            <div className="flex flex-col items-center">
                              <Play className={`w-5 h-5 ${palette.accent} fill-current`} />
                              <div className={`w-7 h-0.5 ${palette.primaryBg} rounded-full mt-1`} />
                            </div>
                          </div>
                        </div>

                        {/* From / To Selectors */}
                        <div className="space-y-2.5">
                          <div className="flex items-center justify-end gap-2 text-xs">
                            <select
                              value={repeatStartAyah}
                              onChange={(e) => setRepeatStartAyah(Number(e.target.value))}
                              className={`${palette.card} ${palette.text} font-bold rounded-lg px-2 py-1.5 border border-slate-500/25 outline-none cursor-pointer`}
                            >
                              {Array.from(
                                { length: activeRepeatSurahAyahCount },
                                (_, i) => i + 1
                              ).map((num) => (
                                <option key={num} value={num}>
                                  {toArabicIndic(num)}
                                </option>
                              ))}
                            </select>

                            <select
                              value={activeRepeatSurahNum}
                              onChange={(e) => {
                                const sNum = Number(e.target.value);
                                const meta = FULL_SURAH_DIRECTORY.find(
                                  (d) => d.number === sNum
                                );
                                if (meta) {
                                  setRepeatTargetSurah({
                                    surahNumber: meta.number,
                                    surahNameAr: meta.nameAr,
                                    ayahCount: meta.ayahCount,
                                  });
                                  setRepeatStartAyah(1);
                                  if (effectiveToSurahNum < meta.number) {
                                    setRepeatToSurahNumber(meta.number);
                                    setRepeatEndAyah(meta.ayahCount);
                                  }
                                }
                              }}
                              className={`${palette.card} ${palette.text} font-bold rounded-lg px-3 py-1.5 border border-slate-500/25 outline-none cursor-pointer`}
                            >
                              {FULL_SURAH_DIRECTORY.map((s) => (
                                <option key={s.number} value={s.number}>
                                  {toArabicIndic(s.number)}. {s.nameAr}
                                </option>
                              ))}
                            </select>

                            <span className={`font-bold ${palette.accent} text-sm w-8 text-right`}>
                              من
                            </span>
                          </div>

                          <div className="flex items-center justify-end gap-2 text-xs">
                            <select
                              value={Math.min(repeatEndAyah, effectiveToSurahAyahCount)}
                              onChange={(e) => setRepeatEndAyah(Number(e.target.value))}
                              className={`${palette.card} ${palette.text} font-bold rounded-lg px-2 py-1.5 border border-slate-500/25 outline-none cursor-pointer`}
                            >
                              {Array.from(
                                { length: effectiveToSurahAyahCount },
                                (_, i) => i + 1
                              ).map((num) => (
                                <option key={num} value={num}>
                                  {toArabicIndic(num)}
                                </option>
                              ))}
                            </select>

                            <select
                              value={effectiveToSurahNum}
                              onChange={(e) => {
                                const sNum = Number(e.target.value);
                                const meta = FULL_SURAH_DIRECTORY.find(
                                  (d) => d.number === sNum
                                );
                                if (meta) {
                                  setRepeatToSurahNumber(meta.number);
                                  setRepeatEndAyah(
                                    Math.min(repeatEndAyah, meta.ayahCount)
                                  );
                                }
                              }}
                              className={`${palette.card} ${palette.text} font-bold rounded-lg px-3 py-1.5 border border-slate-500/25 outline-none cursor-pointer`}
                            >
                              {FULL_SURAH_DIRECTORY.map((s) => (
                                <option key={s.number} value={s.number}>
                                  {toArabicIndic(s.number)}. {s.nameAr}
                                </option>
                              ))}
                            </select>

                            <span className={`font-bold ${palette.accent} text-sm w-8 text-right`}>
                              إلى
                            </span>
                          </div>
                        </div>

                        {/* تشغيل مجموعة الآيات */}
                        <div className="flex items-center justify-between gap-2 text-xs pt-2 border-t border-slate-500/15">
                          <div className="flex items-center gap-3 overflow-x-auto py-1">
                            {repeatCountOptions.map((opt) => {
                              const isSelected = repeatCountTarget === opt.val;
                              return (
                                <button
                                  key={opt.val}
                                  type="button"
                                  onClick={() => setRepeatCountTarget(opt.val)}
                                  className="flex flex-col items-center cursor-pointer px-1"
                                >
                                  <span
                                    className={`text-sm ${
                                      isSelected
                                        ? `font-bold ${palette.accent}`
                                        : `${palette.text} opacity-75`
                                    }`}
                                  >
                                    {opt.label}
                                  </span>
                                  <div
                                    className={`w-4 h-0.5 mt-0.5 rounded-full ${
                                      isSelected ? palette.primaryBg : 'bg-transparent'
                                    }`}
                                  />
                                </button>
                              );
                            })}
                          </div>
                          <span className={`font-semibold ${palette.text} shrink-0`}>
                            تشغيل مجموعة الآيات:
                          </span>
                        </div>

                        {/* تشغيل كل آية */}
                        <div className="flex items-center justify-between gap-2 text-xs">
                          <div className="flex items-center gap-3 overflow-x-auto py-1">
                            {repeatCountOptions.map((opt) => {
                              const isSelected = repeatEachAyahCount === opt.val;
                              return (
                                <button
                                  key={opt.val}
                                  type="button"
                                  onClick={() => setRepeatEachAyahCount(opt.val)}
                                  className="flex flex-col items-center cursor-pointer px-1"
                                >
                                  <span
                                    className={`text-sm ${
                                      isSelected
                                        ? `font-bold ${palette.accent}`
                                        : `${palette.text} opacity-75`
                                    }`}
                                  >
                                    {opt.label}
                                  </span>
                                  <div
                                    className={`w-4 h-0.5 mt-0.5 rounded-full ${
                                      isSelected ? palette.primaryBg : 'bg-transparent'
                                    }`}
                                  />
                                </button>
                              );
                            })}
                          </div>
                          <span className={`font-semibold ${palette.text} shrink-0`}>
                            تشغيل كل آية:
                          </span>
                        </div>

                        {/* سرعة التشغيل */}
                        <div className="flex items-center justify-between gap-2 text-xs">
                          <div className="flex items-center gap-4 overflow-x-auto py-1">
                            {speedOptions.map((opt) => {
                              const isSelected =
                                Math.abs(playbackSpeed - opt.val) < 0.05;
                              return (
                                <button
                                  key={opt.val}
                                  type="button"
                                  onClick={() => {
                                    setPlaybackSpeed(opt.val);
                                    if (ayahAudioRef.current) {
                                      ayahAudioRef.current.playbackRate = opt.val;
                                    }
                                  }}
                                  className="flex flex-col items-center cursor-pointer px-1"
                                >
                                  <span
                                    className={`text-sm ${
                                      isSelected
                                        ? `font-bold ${palette.accent}`
                                        : `${palette.text} opacity-75`
                                    }`}
                                  >
                                    {opt.label}
                                  </span>
                                  <div
                                    className={`w-5 h-0.5 mt-0.5 rounded-full ${
                                      isSelected ? palette.primaryBg : 'bg-transparent'
                                    }`}
                                  />
                                </button>
                              );
                            })}
                          </div>
                          <span className={`font-semibold ${palette.text} shrink-0`}>
                            سرعة التشغيل:
                          </span>
                        </div>

                        {/* مؤقت النوم (إيقاف تدريجي للتلاوة) */}
                        <div className="space-y-1.5 pt-1 border-t border-slate-500/15">
                          <div className="flex items-center justify-between text-[11px]">
                            <span className={`font-semibold ${palette.text}`}>
                              مؤقت النوم (خفض تدريجي للصوت)
                            </span>
                            {sleepTimerRemainingSec > 0 && (
                              <span className={`text-[10px] font-bold tabular-nums ${palette.accent}`}>
                                متبقٍ {Math.floor(sleepTimerRemainingSec / 60)}:{String(sleepTimerRemainingSec % 60).padStart(2, '0')}
                              </span>
                            )}
                          </div>
                          <div className="grid grid-cols-5 gap-1">
                            {[0, 15, 30, 45, 60].map((min) => {
                              const active =
                                sleepTimerMinutes === min &&
                                (min === 0 || sleepTimerRemainingSec > 0);
                              return (
                                <button
                                  key={min}
                                  type="button"
                                  onClick={() => handleSetSleepTimer(min)}
                                  className={`py-1 rounded-lg text-[10px] font-bold border transition cursor-pointer ${
                                    active
                                      ? `${palette.primaryBg} text-white border-transparent`
                                      : `border-slate-500/25 ${palette.text}`
                                  }`}
                                >
                                  {min === 0 ? 'إيقاف' : `${min} د`}
                                </button>
                              );
                            })}
                          </div>
                        </div>

                        {/* شغل ما تم اختياره من الآيات فقط */}
                        <label className="flex items-center justify-end gap-2 text-xs cursor-pointer py-1">
                          <span className={palette.text}>
                            شغل ما تم اختياره من الآيات فقط
                          </span>
                          <input
                            type="checkbox"
                            checked={playSelectedOnly}
                            onChange={(e) => {
                              setPlaySelectedOnly(e.target.checked);
                              setContinueAfterRepeat(!e.target.checked);
                            }}
                            className="w-4 h-4 rounded accent-emerald-600 cursor-pointer"
                          />
                        </label>

                        {/* زر تطبيق */}
                        <button
                          type="button"
                          onClick={() => {
                            const safeToSurah = Math.max(
                              activeRepeatSurahNum,
                              effectiveToSurahNum
                            );
                            const safeToMax =
                              FULL_SURAH_DIRECTORY.find((d) => d.number === safeToSurah)
                                ?.ayahCount ?? effectiveToSurahAyahCount;
                            const safeEnd =
                              safeToSurah === activeRepeatSurahNum
                                ? Math.max(
                                    repeatStartAyah,
                                    Math.min(repeatEndAyah, safeToMax)
                                  )
                                : Math.max(1, Math.min(repeatEndAyah, safeToMax));
                            setShowRepeatSheet(false);
                            setRepeatMode('ayah');
                            setRepeatToSurahNumber(safeToSurah);
                            setRepeatEndAyah(safeEnd);
                            isPlayingContinuationTailRef.current = false;
                            currentAyahRepeatRef.current = 0;
                            repeatConfigRef.current.currentRepeatCount = 0;
                            repeatConfigRef.current.repeatMode = 'ayah';
                            repeatConfigRef.current.repeatSurahNumber =
                              activeRepeatSurahNum;
                            repeatConfigRef.current.repeatToSurahNumber = safeToSurah;
                            repeatConfigRef.current.repeatStartAyah = repeatStartAyah;
                            repeatConfigRef.current.repeatEndAyah = safeEnd;
                            repeatConfigRef.current.repeatCountTarget = repeatCountTarget;
                            repeatConfigRef.current.repeatEachAyahCount =
                              repeatEachAyahCount;
                            repeatConfigRef.current.playbackSpeed = playbackSpeed;
                            repeatConfigRef.current.playSelectedOnly = playSelectedOnly;
                            repeatConfigRef.current.continueAfterRepeat =
                              !playSelectedOnly;
                            setCurrentRepeatCount(0);
                            if (ayahAudioRef.current) {
                              ayahAudioRef.current.playbackRate = playbackSpeed;
                            }
                            void playSurahAyah(activeRepeatSurahNum, repeatStartAyah);
                          }}
                          className={`w-full py-2.5 rounded-xl text-sm font-bold ${palette.primaryBg} hover:opacity-95 text-white shadow transition cursor-pointer`}
                        >
                          تطبيق
                        </button>
                      </div>
                    </div>
                  );
                })()}

                {/* Tafsir Bottom Sheet Modal */}
                {tafsirAyah && (
                  <div className="absolute inset-0 z-30 bg-black/50 flex flex-col justify-end">
                    <div
                      className={`rounded-t-3xl p-4 border-t border-amber-500/30 max-h-[82%] flex flex-col space-y-3 ${palette.surface} ${palette.text}`}
                    >
                      <div className="flex items-center justify-between">
                        <div className="text-xs font-bold">
                          تفسير سورة {tafsirAyah.surahNameAr} — آية{' '}
                          {tafsirAyah.numberInSurah}
                        </div>
                        <div className="flex items-center gap-1.5">
                          <button
                            type="button"
                            onClick={() => playAyahAudio(tafsirAyah)}
                            className={`px-2 py-1 rounded-lg text-[10px] font-bold text-white inline-flex items-center gap-1 ${palette.primaryBg}`}
                          >
                            <Play className="w-3 h-3" />
                            <span>استماع للآية</span>
                          </button>
                          <button
                            type="button"
                            onClick={() => toggleFavoriteAyah(tafsirAyah)}
                            className="p-1.5 rounded-lg bg-black/5"
                            aria-label="تفضيل الآية"
                          >
                            <Heart
                              className={`w-4 h-4 ${
                                isAyahFavorited(
                                  tafsirAyah.surahNumber,
                                  tafsirAyah.numberInSurah
                                )
                                  ? 'fill-rose-500 text-rose-500'
                                  : palette.muted
                              }`}
                            />
                          </button>
                          <button
                            type="button"
                            onClick={() => {
                              tafsirSpeech.stop();
                              setTafsirAyah(null);
                            }}
                            className="p-1.5 rounded-lg bg-black/5"
                          >
                            <X className="w-4 h-4" />
                          </button>
                        </div>
                      </div>

                      <div className="font-uthmani text-sm text-center p-2 rounded-xl bg-black/5">
                        {tafsirAyah.textUthmani}
                      </div>

                      <div className="flex items-center gap-1.5 overflow-x-auto pb-1">
                        {TAFSIR_BOOKS_CATALOG.map((book) => (
                          <button
                            key={book.id}
                            type="button"
                            onClick={() => {
                              tafsirSpeech.stop();
                              setTafsirBookId(book.id);
                            }}
                            className={`px-2.5 py-1 rounded-lg text-[10px] font-medium whitespace-nowrap shrink-0 ${
                              tafsirBookId === book.id
                                ? palette.chipActive
                                : palette.chipIdle
                            }`}
                          >
                            {book.title}
                          </button>
                        ))}
                      </div>

                      <div className="flex-1 overflow-y-auto text-xs leading-6 p-2.5 rounded-xl border border-black/10">
                        {loadingTafsir ? (
                          <span className="opacity-70">جاري جلب التفسير...</span>
                        ) : (
                          tafsirBody
                        )}
                      </div>

                      <div className="flex items-center justify-between gap-2">
                        <button
                          type="button"
                          onClick={() =>
                            tafsirSpeech.togglePlayPause(
                              `sheet_${tafsirAyah.surahNumber}_${tafsirAyah.numberInSurah}_${tafsirBookId}`,
                              tafsirBody
                            )
                          }
                          className={`flex-1 py-2 rounded-xl text-xs font-bold text-white inline-flex items-center justify-center gap-1.5 ${palette.primaryBg}`}
                        >
                          <Volume2 className="w-4 h-4" />
                          <span>
                            {tafsirSpeech.speakingId
                              ? tafsirSpeech.isPaused
                                ? 'استئناف التفسير'
                                : 'إيقاف مؤقت'
                              : 'استماع للتفسير'}
                          </span>
                        </button>
                        <div className="flex items-center gap-1">
                          {[0.85, 1, 1.25].map((r) => (
                            <button
                              key={r}
                              type="button"
                              onClick={() => tafsirSpeech.updateRate(r)}
                              className={`px-2 py-1.5 rounded-lg text-[10px] font-bold ${
                                tafsirSpeech.speechRate === r
                                  ? palette.chipActive
                                  : palette.chipIdle
                              }`}
                            >
                              {r}x
                            </button>
                          ))}
                        </div>
                      </div>

                      {/* Prev / Next Ayah Navigation inside Tafsir Bottom Sheet */}
                      <div className="flex items-center justify-between gap-2 pt-1.5 border-t border-black/10">
                        <button
                          type="button"
                          disabled={
                            tafsirAyah.surahNumber === 1 && tafsirAyah.numberInSurah <= 1
                          }
                          onClick={() => {
                            tafsirSpeech.stop();
                            const prevSurahMeta = FULL_SURAH_DIRECTORY.find(
                              (d) => d.number === tafsirAyah.surahNumber - 1
                            );
                            const targetSurah =
                              tafsirAyah.numberInSurah > 1
                                ? tafsirAyah.surahNumber
                                : tafsirAyah.surahNumber - 1;
                            const targetAyah =
                              tafsirAyah.numberInSurah > 1
                                ? tafsirAyah.numberInSurah - 1
                                : prevSurahMeta?.ayahCount ?? 1;
                            const inPage = pageAyahs.find(
                              (a) =>
                                a.surahNumber === targetSurah &&
                                a.numberInSurah === targetAyah
                            );
                            if (inPage) {
                              setTafsirAyah(inPage);
                            } else {
                              fetchSurahAyahs(targetSurah, downloadedMushafPages)
                                .then((list) => {
                                  const found = list.find(
                                    (a) => a.numberInSurah === targetAyah
                                  );
                                  if (found) {
                                    setTafsirAyah(found);
                                    if (found.page !== currentPage) {
                                      setCurrentPage(found.page);
                                    }
                                  }
                                })
                                .catch(() => {});
                            }
                          }}
                          className={`px-2.5 py-1.5 rounded-lg text-[11px] font-bold inline-flex items-center gap-1 disabled:opacity-40 ${palette.chipIdle}`}
                        >
                          <ChevronRight className="w-3.5 h-3.5" />
                          <span>الآية السابقة</span>
                        </button>
                        <button
                          type="button"
                          disabled={
                            tafsirAyah.surahNumber === 114 &&
                            tafsirAyah.numberInSurah >= 6
                          }
                          onClick={() => {
                            tafsirSpeech.stop();
                            const curMeta = FULL_SURAH_DIRECTORY.find(
                              (d) => d.number === tafsirAyah.surahNumber
                            );
                            const maxA = curMeta?.ayahCount ?? 7;
                            const targetSurah =
                              tafsirAyah.numberInSurah < maxA
                                ? tafsirAyah.surahNumber
                                : tafsirAyah.surahNumber + 1;
                            const targetAyah =
                              tafsirAyah.numberInSurah < maxA
                                ? tafsirAyah.numberInSurah + 1
                                : 1;
                            const inPage = pageAyahs.find(
                              (a) =>
                                a.surahNumber === targetSurah &&
                                a.numberInSurah === targetAyah
                            );
                            if (inPage) {
                              setTafsirAyah(inPage);
                            } else {
                              fetchSurahAyahs(targetSurah, downloadedMushafPages)
                                .then((list) => {
                                  const found = list.find(
                                    (a) => a.numberInSurah === targetAyah
                                  );
                                  if (found) {
                                    setTafsirAyah(found);
                                    if (found.page !== currentPage) {
                                      setCurrentPage(found.page);
                                    }
                                  }
                                })
                                .catch(() => {});
                            }
                          }}
                          className={`px-2.5 py-1.5 rounded-lg text-[11px] font-bold inline-flex items-center gap-1 disabled:opacity-40 ${palette.chipIdle}`}
                        >
                          <span>الآية التالية</span>
                          <ChevronLeft className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </div>
                  </div>
                )}

                {/* Mutashabihat In-Mushaf Comparison Bottom Sheet */}
                {mutashabihatAyah && (() => {
                  const matchedGroups = findMutashabihatForAyah(
                    mutashabihatAyah.surahNumber,
                    mutashabihatAyah.numberInSurah
                  );
                  return (
                    <div
                      onClick={() => setMutashabihatAyah(null)}
                      className="absolute inset-0 z-30 bg-black/55 flex flex-col justify-end"
                    >
                      <div
                        onClick={(e) => e.stopPropagation()}
                        className={`rounded-t-3xl p-4 border-t border-amber-500/35 max-h-[84%] flex flex-col space-y-3 ${palette.surface} ${palette.text}`}
                      >
                        <div className="flex items-center justify-between gap-2">
                          <div className="flex items-center gap-1.5 text-xs font-bold">
                            <GitCompareArrows className={`w-4 h-4 ${palette.accent}`} />
                            <span>
                              متشابهات سورة {mutashabihatAyah.surahNameAr} — آية{' '}
                              {toArabicIndic(mutashabihatAyah.numberInSurah)}
                            </span>
                          </div>
                          <button
                            type="button"
                            onClick={() => setMutashabihatAyah(null)}
                            className="p-1.5 rounded-lg bg-black/5"
                            aria-label="إغلاق"
                          >
                            <X className="w-4 h-4" />
                          </button>
                        </div>

                        <div className="flex-1 overflow-y-auto space-y-2.5 pr-0.5">
                          {matchedGroups.map((grp) => (
                            <div
                              key={grp.id}
                              className={`rounded-2xl border p-3 space-y-2 ${palette.card}`}
                            >
                              <div className="flex items-center justify-between gap-2">
                                <span className={`text-[10px] font-bold px-2 py-0.5 rounded-md bg-teal-700/10 ${palette.accent}`}>
                                  {grp.categoryAr}
                                </span>
                                <span className={`text-[10px] ${palette.muted}`}>
                                  {toArabicIndic(grp.verses.length)} مواضع
                                </span>
                              </div>
                              <div className="rounded-xl bg-[#C9A243]/12 border border-[#C9A243]/30 p-2 text-[11px] leading-5">
                                <span className={`font-bold ${palette.accent} inline-flex items-center gap-1 ml-1`}>
                                  <Sparkles className="w-3 h-3" />
                                  ضابط الحفظ:
                                </span>
                                {grp.hintAr}
                              </div>
                              <div className="space-y-1.5">
                                {grp.verses.map((v) => {
                                  const isCurrent =
                                    v.surahNumber === mutashabihatAyah.surahNumber &&
                                    v.ayahNumber === mutashabihatAyah.numberInSurah;
                                  return (
                                    <div
                                      key={`${grp.id}_${v.surahNumber}_${v.ayahNumber}`}
                                      className={`rounded-xl border p-2.5 space-y-1.5 ${
                                        isCurrent
                                          ? 'border-emerald-600/50 bg-emerald-600/8'
                                          : 'border-black/10 dark:border-white/10'
                                      }`}
                                    >
                                      <div className="flex items-center justify-between gap-2">
                                        <span className={`text-[10px] font-bold ${palette.accent}`}>
                                          سورة {v.surahNameAr} · آية {toArabicIndic(v.ayahNumber)}
                                          {isCurrent ? ' (الآية الحالية)' : ''}
                                        </span>
                                        <button
                                          type="button"
                                          onClick={() => {
                                            setMutashabihatAyah(null);
                                            setCurrentPage(v.page);
                                          }}
                                          className={`px-2 py-0.5 rounded-lg text-[10px] font-bold text-white ${palette.primaryBg}`}
                                        >
                                          صفحة {toArabicIndic(v.page)}
                                        </button>
                                      </div>
                                      <p className="font-uthmani text-sm leading-6 text-right">
                                        {v.textUthmani}
                                      </p>
                                    </div>
                                  );
                                })}
                              </div>
                            </div>
                          ))}
                        </div>

                        <button
                          type="button"
                          onClick={() => {
                            setMutashabihatAyah(null);
                            setActiveScreen('mutashabihat');
                          }}
                          className={`w-full py-2 rounded-xl text-xs font-bold ${palette.chipIdle}`}
                        >
                          فتح فهرس جميع المتشابهات ({toArabicIndic(MUTASHABIHAT_GROUPS.length)} موضوعاً)
                        </button>
                      </div>
                    </div>
                  );
                })()}

                {/* Mushaf Index Modal (114 Surahs + 30 Juz + Bookmarks) */}
                {showSurahPickerModal && (() => {
                  const parsedPageJump = /^\d{1,3}$/.test(surahPickerSearch.trim())
                    ? Number(surahPickerSearch.trim())
                    : null;
                  const validPageJump =
                    parsedPageJump !== null && parsedPageJump >= 1 && parsedPageJump <= 604
                      ? parsedPageJump
                      : null;
                  const filteredSurahs = FULL_SURAH_DIRECTORY.filter((s) => {
                    if (!surahPickerSearch.trim()) return true;
                    const q = surahPickerSearch.trim();
                    return (
                      s.nameAr.includes(q) ||
                      String(s.number).includes(q) ||
                      s.typeAr.includes(q)
                    );
                  });
                  const isCurrentPageBookmarked = pageBookmarks.some((b) => b.page === currentPage);

                  return (
                    <div
                      onClick={() => setShowSurahPickerModal(false)}
                      className="absolute inset-0 z-40 bg-black/60 flex flex-col justify-end"
                    >
                      <div
                        onClick={(e) => e.stopPropagation()}
                        className={`rounded-t-3xl px-3.5 pt-3 pb-3.5 border-t border-amber-500/40 max-h-[90%] flex flex-col space-y-2 ${palette.surface} ${palette.text}`}
                      >
                        <div className="flex items-center justify-between gap-2 border-b border-black/10 pb-1.5">
                          <div className="flex items-center gap-1.5 text-xs font-bold">
                            <BookOpen className={`w-4 h-4 ${palette.accent}`} />
                            <span>فهرس المصحف والأجزاء والعلامات</span>
                          </div>
                          <button
                            type="button"
                            onClick={() => setShowSurahPickerModal(false)}
                            className="p-1 rounded-lg bg-black/5 hover:bg-black/10"
                            aria-label="إغلاق"
                          >
                            <X className="w-4 h-4" />
                          </button>
                        </div>

                        {/* شريط بحث مدمج مع القفز السريع برقم الصفحة */}
                        <div className="relative flex items-center gap-1.5">
                          <div className="relative flex-1">
                            <Search className="w-3.5 h-3.5 absolute right-2.5 top-1/2 -translate-y-1/2 opacity-50" />
                            <input
                              type="text"
                              value={surahPickerSearch}
                              onChange={(e) => setSurahPickerSearch(e.target.value)}
                              placeholder="ابحث عن سورة أو رقم صفحة (١–٦٠٤)..."
                              className={`w-full h-8 text-[11px] font-medium rounded-lg pr-8 pl-7 py-1 border border-black/10 ${palette.card} ${palette.text} focus:outline-none focus:ring-1 focus:ring-amber-500`}
                            />
                            {surahPickerSearch && (
                              <button
                                type="button"
                                onClick={() => setSurahPickerSearch('')}
                                aria-label="مسح البحث"
                                className="absolute left-2 top-1/2 -translate-y-1/2 opacity-60 hover:opacity-100"
                              >
                                <X className="w-3.5 h-3.5" />
                              </button>
                            )}
                          </div>
                          {validPageJump !== null && (
                            <button
                              type="button"
                              onClick={() => {
                                setCurrentPage(validPageJump);
                                setShowSurahPickerModal(false);
                                setSurahPickerSearch('');
                              }}
                              className={`h-8 px-2.5 rounded-lg text-[11px] font-bold text-white shrink-0 ${palette.primaryBg}`}
                            >
                              ص {toArabicIndic(validPageJump)}
                            </button>
                          )}
                        </div>

                        {/* تبويبات الفهرس: السور · الأجزاء · العلامات */}
                        <div className="grid grid-cols-3 gap-1 p-1 rounded-xl bg-black/5 dark:bg-white/5">
                          {(
                            [
                              { id: 'surahs', label: `السور (${toArabicIndic(filteredSurahs.length)})` },
                              { id: 'juz', label: 'الأجزاء (٣٠)' },
                              {
                                id: 'bookmarks',
                                label: `العلامات (${toArabicIndic(pageBookmarks.length + favorites.length)})`,
                              },
                            ] as const
                          ).map((tab) => {
                            const active = mushafIndexTab === tab.id;
                            return (
                              <button
                                key={tab.id}
                                type="button"
                                onClick={() => setMushafIndexTab(tab.id)}
                                className={`py-1.5 rounded-lg text-[11px] font-bold transition ${
                                  active
                                    ? `${palette.primaryBg} text-white shadow-sm`
                                    : `${palette.muted} hover:bg-black/5 dark:hover:bg-white/5`
                                }`}
                              >
                                {tab.label}
                              </button>
                            );
                          })}
                        </div>

                        <div className="flex-1 overflow-y-auto space-y-1 pr-0.5 max-h-[410px]">
                          {mushafIndexTab === 'surahs' &&
                            filteredSurahs.map((surah) => {
                              const isCurrent = surah.number === currentPrimarySurahNum;
                              return (
                                <button
                                  key={surah.number}
                                  type="button"
                                  onClick={() => {
                                    setCurrentPage(surah.startPage);
                                    setShowSurahPickerModal(false);
                                    setSurahPickerSearch('');
                                    if (isAyahAudioPlaying) {
                                      void playSurahAyah(surah.number, 1);
                                    }
                                  }}
                                  className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs transition border cursor-pointer ${
                                    isCurrent
                                      ? 'border-amber-500/60 bg-amber-500/15 font-bold'
                                      : 'border-black/5 hover:border-black/15 hover:bg-black/5 dark:border-white/5 dark:hover:bg-white/5'
                                  }`}
                                >
                                  <div className="flex items-center gap-2">
                                    <span className="w-6 h-6 rounded-lg bg-amber-500/10 text-[#9E7B3A] dark:text-amber-300 font-bold text-[10px] flex items-center justify-center tabular-nums">
                                      {toArabicIndic(surah.number)}
                                    </span>
                                    <div className="text-right">
                                      <span className="font-bold">سورة {surah.nameAr}</span>
                                      <span className="text-[10px] opacity-70 mr-1.5">
                                        ({surah.typeAr} · {toArabicIndic(surah.ayahCount)} آية)
                                      </span>
                                    </div>
                                  </div>
                                  <span className="text-[10px] font-bold text-[#9E7B3A] dark:text-amber-300 px-2 py-0.5 rounded bg-black/5 dark:bg-white/5">
                                    ص {toArabicIndic(surah.startPage)}
                                  </span>
                                </button>
                              );
                            })}

                          {mushafIndexTab === 'juz' &&
                            JUZ_START_PAGES.map((startPage, idx) => {
                              const juzNum = idx + 1;
                              const surahForJuz =
                                [...FULL_SURAH_DIRECTORY]
                                  .reverse()
                                  .find((s) => s.startPage <= startPage) ?? FULL_SURAH_DIRECTORY[0];
                              const nextStart = JUZ_START_PAGES[idx + 1] ?? 605;
                              const isCurrentJuz = currentPage >= startPage && currentPage < nextStart;
                              return (
                                <button
                                  key={juzNum}
                                  type="button"
                                  onClick={() => {
                                    setCurrentPage(startPage);
                                    setShowSurahPickerModal(false);
                                    setSurahPickerSearch('');
                                  }}
                                  className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs transition border cursor-pointer ${
                                    isCurrentJuz
                                      ? 'border-amber-500/60 bg-amber-500/15 font-bold'
                                      : 'border-black/5 hover:border-black/15 hover:bg-black/5 dark:border-white/5 dark:hover:bg-white/5'
                                  }`}
                                >
                                  <div className="flex items-center gap-2">
                                    <span className="w-6 h-6 rounded-lg bg-amber-500/10 text-[#9E7B3A] dark:text-amber-300 font-bold text-[10px] flex items-center justify-center tabular-nums">
                                      {toArabicIndic(juzNum)}
                                    </span>
                                    <div className="text-right">
                                      <span className="font-bold">الجزء {toArabicIndic(juzNum)}</span>
                                      <span className="text-[10px] opacity-70 mr-1.5">
                                        (يبدأ من سورة {surahForJuz.nameAr})
                                      </span>
                                    </div>
                                  </div>
                                  <span className="text-[10px] font-bold text-[#9E7B3A] dark:text-amber-300 px-2 py-0.5 rounded bg-black/5 dark:bg-white/5">
                                    ص {toArabicIndic(startPage)}
                                  </span>
                                </button>
                              );
                            })}

                          {mushafIndexTab === 'bookmarks' && (
                            <div className="space-y-2">
                              <button
                                type="button"
                                onClick={() => togglePageBookmark(currentPage, currentPrimarySurah)}
                                className={`w-full py-2 px-3 rounded-xl text-xs font-bold text-white inline-flex items-center justify-center gap-1.5 ${palette.primaryBg}`}
                              >
                                <Bookmark className="w-3.5 h-3.5" />
                                <span>
                                  {isCurrentPageBookmarked
                                    ? `إزالة علامة الصفحة الحالية (ص ${toArabicIndic(currentPage)})`
                                    : `حفظ الصفحة الحالية كعلامة (ص ${toArabicIndic(currentPage)} · ${currentPrimarySurah})`}
                                </span>
                              </button>

                              {pageBookmarks.length === 0 && favorites.length === 0 ? (
                                <div className={`text-center py-6 text-xs ${palette.muted}`}>
                                  لا توجد علامات محفوظة بعد؛ اضغط على الزر أعلاه لحفظ الصفحة الحالية.
                                </div>
                              ) : (
                                <>
                                  {pageBookmarks.map((bm) => (
                                    <div
                                      key={`bm_page_${bm.page}`}
                                      className={`flex items-center justify-between gap-2 px-3 py-2 rounded-xl border ${
                                        bm.page === currentPage
                                          ? 'border-amber-500/60 bg-amber-500/15'
                                          : 'border-black/5 dark:border-white/5'
                                      }`}
                                    >
                                      <button
                                        type="button"
                                        onClick={() => {
                                          setCurrentPage(bm.page);
                                          setShowSurahPickerModal(false);
                                        }}
                                        className="flex-1 text-right flex items-center gap-2 text-xs font-bold"
                                      >
                                        <Bookmark className={`w-3.5 h-3.5 ${palette.accent} shrink-0`} />
                                        <span>
                                          صفحة {toArabicIndic(bm.page)} · سورة {bm.surahNameAr}
                                        </span>
                                      </button>
                                      <button
                                        type="button"
                                        onClick={() => togglePageBookmark(bm.page, bm.surahNameAr)}
                                        aria-label="حذف العلامة"
                                        className="p-1 rounded-lg opacity-60 hover:opacity-100"
                                      >
                                        <X className="w-3.5 h-3.5" />
                                      </button>
                                    </div>
                                  ))}
                                  {favorites.map((fav) => (
                                    <button
                                      key={`bm_fav_${fav.surahNumber}_${fav.numberInSurah}`}
                                      type="button"
                                      onClick={() => {
                                        setCurrentPage(fav.page);
                                        setShowSurahPickerModal(false);
                                      }}
                                      className="w-full text-right px-3 py-2 rounded-xl border border-black/5 dark:border-white/5 hover:bg-black/5 dark:hover:bg-white/5 space-y-0.5"
                                    >
                                      <div className="flex items-center justify-between text-[11px] font-bold">
                                        <span className={palette.accent}>
                                          سورة {fav.surahNameAr} · آية {toArabicIndic(fav.numberInSurah)}
                                        </span>
                                        <span className={palette.muted}>ص {toArabicIndic(fav.page)}</span>
                                      </div>
                                      <div className="text-[11px] truncate opacity-80">{fav.textUthmani}</div>
                                    </button>
                                  ))}
                                </>
                              )}
                            </div>
                          )}
                        </div>
                      </div>
                    </div>
                  );
                })()}

                {/* Multi-Surah Page Chooser Modal */}
                {showMultiSurahPlayModal && pageSurahGroups.length > 1 && (
                  <div
                    onClick={() => setShowMultiSurahPlayModal(false)}
                    className="absolute inset-0 z-40 bg-black/60 flex flex-col justify-end"
                  >
                    <div
                      onClick={(e) => e.stopPropagation()}
                      className={`rounded-t-3xl p-4 border-t border-amber-500/40 max-h-[82%] flex flex-col space-y-3 ${palette.surface} ${palette.text}`}
                    >
                      <div className="flex items-center justify-between gap-2 border-b border-black/10 pb-2">
                        <div>
                          <div className="text-xs font-bold">اختر السورة للتشغيل</div>
                          <div className={`text-[10px] ${palette.muted}`}>
                            تحتوي هذه الصفحة على {toArabicIndic(pageSurahGroups.length)} سور
                          </div>
                        </div>
                        <button
                          type="button"
                          onClick={() => setShowMultiSurahPlayModal(false)}
                          className="p-1 rounded-lg bg-black/5 hover:bg-black/10"
                          aria-label="إغلاق"
                        >
                          <X className="w-4 h-4" />
                        </button>
                      </div>

                      {playingAyahParts && !isAyahAudioPlaying && (
                        <button
                          type="button"
                          onClick={() => {
                            setShowMultiSurahPlayModal(false);
                            resumePausedAyah();
                          }}
                          className={`w-full py-2 px-3 rounded-xl text-xs font-bold text-white inline-flex items-center justify-center gap-1.5 ${palette.primaryBg}`}
                        >
                          <Play className="w-3.5 h-3.5" />
                          <span>
                            متابعة التلاوة: سورة {playingAyahParts.surahNameAr} ﴿
                            {toArabicIndic(playingAyahParts.ayahNumber)}﴾
                          </span>
                        </button>
                      )}

                      <div className="flex-1 overflow-y-auto space-y-2 pr-0.5">
                        {pageSurahGroups.map((group) => {
                          const firstAyah = group.ayahs[0];
                          if (!firstAyah) return null;
                          const surahMeta = FULL_SURAH_DIRECTORY.find(
                            (d) => d.number === group.surahNumber
                          );
                          return (
                            <div
                              key={group.surahNumber}
                              className={`rounded-xl border p-2.5 flex items-center justify-between gap-2 ${palette.card}`}
                            >
                              <button
                                type="button"
                                onClick={() => {
                                  setShowMultiSurahPlayModal(false);
                                  playAyahAudio(firstAyah);
                                }}
                                className="flex-1 text-right flex items-center gap-2 cursor-pointer"
                              >
                                <span
                                  className={`w-7 h-7 rounded-lg text-white flex items-center justify-center shrink-0 ${palette.primaryBg}`}
                                >
                                  <Play className="w-3.5 h-3.5" />
                                </span>
                                <div className="min-w-0">
                                  <div className="text-xs font-bold truncate">
                                    سورة {group.surahNameAr}
                                  </div>
                                  <div className={`text-[10px] ${palette.muted}`}>
                                    من الآية {toArabicIndic(firstAyah.numberInSurah)} في هذه الصفحة
                                  </div>
                                </div>
                              </button>

                              {firstAyah.numberInSurah > 1 && (
                                <button
                                  type="button"
                                  onClick={() => {
                                    setShowMultiSurahPlayModal(false);
                                    void playSurahAyah(
                                      group.surahNumber,
                                      1,
                                      undefined,
                                      surahMeta?.startPage
                                    );
                                  }}
                                  className={`px-2 py-1 rounded-lg text-[10px] font-bold shrink-0 ${palette.chipIdle}`}
                                >
                                  من أولها
                                </button>
                              )}
                            </div>
                          );
                        })}
                      </div>
                    </div>
                  </div>
                )}
              </div>
            )}

            {activeScreen === 'radio' && (
              <RadioPhoneTab
                cachedSurahs={cachedSurahs}
                selectedStationId={selectedLiveStation.id}
                isPlayingLive={isPlayingLive}
                connState={connState}
                linkAttempt={linkAttempt}
                errorNote={radioErrorNote}
                onSelectAndPlayStation={(st) => startLiveStream(st, 0)}
                onToggleLivePlay={toggleLiveRadio}
                onRefreshLink={() =>
                  startLiveStream(selectedLiveStation, linkAttempt)
                }
                onPlayOfflineTrack={() =>
                  showNotice('تم بدء تشغيل التلاوة المحفوظة محلياً.')
                }
                onPauseAllAudio={pauseCompetingAudio}
                palette={palette}
              />
            )}

            {activeScreen === 'favorites' && (
              <FavoritesPhoneTab
                palette={palette}
                favorites={favorites}
                downloadedMushafPages={downloadedMushafPages}
                defaultTafsirBookId={tafsirBookId}
                onAddFavorite={(item) =>
                  setFavorites((prev) => {
                    const next = [
                      item,
                      ...prev.filter(
                        (f) =>
                          !(
                            f.surahNumber === item.surahNumber &&
                            f.numberInSurah === item.numberInSurah
                          )
                      ),
                    ];
                    try {
                      localStorage.setItem(
                        FAVORITE_AYAHS_STORAGE_KEY,
                        JSON.stringify(next)
                      );
                    } catch {
                      // ignore storage quota
                    }
                    return next;
                  })
                }
                onRemoveFavorite={(s, a) =>
                  setFavorites((prev) => {
                    const next = prev.filter(
                      (f) => !(f.surahNumber === s && f.numberInSurah === a)
                    );
                    try {
                      localStorage.setItem(
                        FAVORITE_AYAHS_STORAGE_KEY,
                        JSON.stringify(next)
                      );
                    } catch {
                      // ignore storage quota
                    }
                    return next;
                  })
                }
                onOpenAyahInMushaf={(p) => {
                  setCurrentPage(p);
                  setShowSurahPickerModal(false);
                  setActiveScreen('mushaf');
                }}
                onBeforeSpeak={pauseCompetingAudio}
              />
            )}

            {activeScreen === 'more' && (
              <MoreMenuHub
                palette={palette}
                nextPrayerCountdown={homePrayerStatus.formattedCountdown}
                khatmahPercent={Math.max(1, Math.round((currentPage / 604) * 100))}
                todayRemainingPages={4}
                wirdReminderSummary={
                  wirdEnabled ? `يومياً ${wirdTime}` : 'التذكير متوقف'
                }
                onSelectSection={(sec) => setActiveScreen(sec)}
                onOpenAdhkarInLibrary={() => setActiveScreen('adhkar')}
                onOpenRecitationInLibrary={() => setActiveScreen('recitation')}
                onOpenFavoritesInLibrary={() => setActiveScreen('favorites')}
              />
            )}

            {activeScreen === 'recitation' && (
              <RecitationPhoneTab
                surahs={[]}
                downloadedMushafPages={downloadedMushafPages}
                palette={palette}
              />
            )}

            {activeScreen === 'adhkar' && (
              <AdhkarPhoneTab
                palette={palette}
                onDailyCountChange={setTodayAdhkarCount}
                onOpenAdhkarReminders={() => setActiveScreen('wird-reminder')}
              />
            )}

            {activeScreen === 'prayer' && (
              <PrayerPhoneTab
                palette={palette}
                showNextPrayerNotif={showNextPrayerNotif}
                onToggleNextPrayerNotif={setShowNextPrayerNotif}
                onPrayerPrefsChange={handlePrayerPrefsChange}
                onTriggerAdhanHeadsUp={handleTriggerAdhanHeadsUp}
              />
            )}

            {activeScreen === 'calendar' && (
              <HijriCalendarPhoneTab
                palette={palette}
                onTriggerSampleNotice={() =>
                  showNotice('تم تفعيل تنبيهات المناسبات الهجرية بنجاح.')
                }
              />
            )}

            {activeScreen === 'stats' && (
              <ReadingStatsPhoneTab
                palette={palette}
                currentPage={currentPage}
                khatmahPercent={Math.max(1, Math.round((currentPage / 604) * 100))}
                suggestedDailyPages={4}
                completedToday={2}
                onOpenMushaf={() => {
                  setActiveScreen('mushaf');
                  setShowSurahPickerModal(true);
                }}
              />
            )}

            {activeScreen === 'mutashabihat' && (
              <MutashabihatPhoneTab
                palette={palette}
                onOpenVersePage={(pageNum) => {
                  setCurrentPage(pageNum);
                  setShowSurahPickerModal(false);
                  setActiveScreen('mushaf');
                }}
              />
            )}

            {activeScreen === 'asma' && <AsmaAlHusnaPhoneTab palette={palette} />}

            {activeScreen === 'wird-reminder' && (
              <WirdReminderSettingsPhoneTab
                palette={palette}
                enabled={wirdEnabled}
                reminderTime={wirdTime}
                reminderMessage={wirdMessage}
                reminderDays={wirdDays}
                suggestedDailyPages={4}
                onToggleEnabled={(next) => {
                  setWirdEnabled(next);
                  if (next) requestDesktopNotifPermission();
                }}
                onChangeTime={setWirdTime}
                onChangeMessage={setWirdMessage}
                onChangeDays={setWirdDays}
                onTestReminder={() =>
                  fireDesktopAndInAppReminder(
                    'موعد وردك اليومي من القرآن الكريم',
                    wirdMessage.trim() || DEFAULT_WIRD_REMINDER_MESSAGE,
                    'rafiq-wird-reminder-test',
                    'mushaf'
                  )
                }
                morningAdhkarEnabled={morningAdhkarEnabled}
                morningAdhkarTime={morningAdhkarTime}
                eveningAdhkarEnabled={eveningAdhkarEnabled}
                eveningAdhkarTime={eveningAdhkarTime}
                onToggleMorningAdhkar={(next) => {
                  setMorningAdhkarEnabled(next);
                  if (next) requestDesktopNotifPermission();
                }}
                onChangeMorningAdhkarTime={setMorningAdhkarTime}
                onTestMorningAdhkar={() =>
                  fireDesktopAndInAppReminder(
                    'موعد أذكار الصباح',
                    'أصبحنا وأصبح الملك لله — لا تنسَ قراءة أذكار الصباح لتحصين يومك بالذكر والبركة.',
                    'rafiq-morning-adhkar-test',
                    'adhkar'
                  )
                }
                onToggleEveningAdhkar={(next) => {
                  setEveningAdhkarEnabled(next);
                  if (next) requestDesktopNotifPermission();
                }}
                onChangeEveningAdhkarTime={setEveningAdhkarTime}
                onTestEveningAdhkar={() =>
                  fireDesktopAndInAppReminder(
                    'موعد أذكار المساء',
                    'أمسينا وأمسى الملك لله — حافظ على أذكار المساء لتنعم بالسكينة والطمأنينة.',
                    'rafiq-evening-adhkar-test',
                    'adhkar'
                  )
                }
              />
            )}

            {activeScreen === 'settings' && (
              <SettingsPhoneTab
                palette={palette}
                phoneTheme={phoneTheme}
                onChangeTheme={setPhoneTheme}
                colorTheme={colorTheme}
                onChangeColorTheme={setColorTheme}
                fontStyle={fontStyle}
                onChangeFontStyle={setFontStyle}
                mushafEdition={mushafEdition}
                onChangeMushafEdition={handleChangeMushafEdition}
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
                dataSaverAudio={dataSaverAudio}
                onToggleDataSaverAudio={handleToggleDataSaverAudio}
                autoPlayBismillah={autoPlayBismillah}
                onToggleAutoPlayBismillah={handleToggleAutoPlayBismillah}
                autoPlayIstiadhah={autoPlayIstiadhah}
                onToggleAutoPlayIstiadhah={handleToggleAutoPlayIstiadhah}
                sleepTimerMinutes={sleepTimerMinutes}
                sleepTimerRemainingSec={sleepTimerRemainingSec}
                onSetSleepTimer={handleSetSleepTimer}
                selectedReciterId={selectedReciterId}
                favoriteReciterIds={favoriteReciterIds}
                reciters={MUSHAF_RECITERS}
                onChangeReciter={handleChangeReciter}
                flipToSilence={flipToSilence}
                onToggleFlipToSilence={setFlipToSilence}
                flashWithAdhan={flashWithAdhan}
                onToggleFlashWithAdhan={setFlashWithAdhan}
                vibrateWithAdhan={vibrateWithAdhan}
                onToggleVibrateWithAdhan={setVibrateWithAdhan}
                shortAdhan={shortAdhan}
                onToggleShortAdhan={setShortAdhan}
                showNextPrayerNotif={showNextPrayerNotif}
                onToggleNextPrayerNotif={setShowNextPrayerNotif}
                mushafDownloadedCount={mushafDownloadedCount}
                mushafDownloading={mushafDownloading}
                mushafDownloadProgress={mushafDownloadProgress}
                onDownloadFullMushaf={handleDownloadFullMushaf}
                onDeleteFullMushaf={handleDeleteFullMushaf}
                cachedAudioCount={cachedSurahs.length}
                totalStorageMb={(mushafDownloadedCount * 0.045).toFixed(1)}
                onOpenStorageManagement={() => setActiveScreen('storage')}
                onClearAllAudio={() => setCachedSurahs([])}
                onOpenDeveloperInfo={() => setShowDeveloperModal(true)}
              />
            )}

            {activeScreen === 'storage' && (
              <StorageManagementPhoneTab
                palette={palette}
                cachedSurahs={cachedSurahs}
                mushafDownloadedCount={mushafDownloadedCount}
                onDeleteSurah={(key) =>
                  setCachedSurahs((prev) => prev.filter((c) => c.key !== key))
                }
                onDeleteAllSurahs={() => setCachedSurahs([])}
                onDeleteFullMushaf={handleDeleteFullMushaf}
                onClearAllCache={async () => {
                  await handleDeleteFullMushaf();
                  setCachedSurahs([]);
                }}
                onBackToSettings={() => setActiveScreen('settings')}
              />
            )}
          </div>

          {/* Bottom Phone Navigation Bar (hidden in page-only Mushaf mode; overlaid on tap) */}
          {!isMushafPageOnly && (
            <div
              onPointerDown={activeScreen === 'mushaf' ? bumpMushafControlsTimer : undefined}
              className={`${
                activeScreen === 'mushaf'
                  ? 'absolute bottom-0 inset-x-0 z-20 shadow-xl'
                  : 'shrink-0'
              } px-2 py-2 border-t border-black/10 grid grid-cols-5 gap-1 ${palette.surface}`}
            >
              {(
                [
                  { id: 'home', label: 'الرئيسية', icon: Home },
                  { id: 'mushaf', label: 'المصحف', icon: BookOpen },
                  { id: 'radio', label: 'الراديو', icon: Radio },
                  { id: 'favorites', label: 'المكتبة', icon: Library },
                  { id: 'more', label: 'المزيد', icon: LayoutGrid },
                ] as const
              ).map((nav) => {
                const Icon = nav.icon;
                const active = activeBottomTab === nav.id;
                return (
                  <button
                    key={nav.id}
                    type="button"
                    onClick={() => {
                      setActiveScreen(nav.id);
                      if (nav.id === 'mushaf') {
                        setShowSurahPickerModal(true);
                      }
                    }}
                    className={`py-1.5 rounded-xl flex flex-col items-center justify-center gap-0.5 text-[10px] font-semibold transition ${
                      active ? palette.accent : palette.muted
                    }`}
                  >
                    <Icon className="w-4 h-4" />
                    <span>{nav.label}</span>
                  </button>
                );
              })}
            </div>
          )}

          {/* شاشة رسالة الترحيب الافتتاحية بالخلفية الإسلامية (دخول تلقائي) */}
          {showWelcomeSplash && (
            <div
              onClick={() => setShowWelcomeSplash(false)}
              className="absolute inset-0 z-50 flex items-center justify-center overflow-hidden bg-[#052620] cursor-pointer"
              dir="rtl"
            >
              <img
                src="/assets/aistudio/image_19c86119.png"
                alt="خلفية رسالة الترحيب"
                referrerPolicy="no-referrer"
                className="absolute inset-0 w-full h-full object-cover object-center select-none"
              />
              <div className="relative z-10 -mt-3 w-[83%] max-w-[318px] rounded-[26px] bg-[#052620]/84 backdrop-blur-md border-[1.5px] border-[#D8B25C]/75 px-5 py-5 text-center shadow-[0_20px_50px_rgba(0,0,0,0.55)] flex flex-col items-center gap-2.5">
                <div className="w-[74px] h-[74px] rounded-2xl bg-[#04201B] border-[1.5px] border-[#D8B25C]/80 p-1 shadow-md overflow-hidden">
                  <AppIcon className="w-full h-full rounded-xl" />
                </div>

                <h2 className="font-ruqaa text-[32px] leading-tight font-bold text-[#FAF6EC] drop-shadow">
                  رفيق القرآن
                </h2>

                <div className="inline-flex items-center justify-center rounded-full bg-[#D8B25C]/18 border border-[#D8B25C]/55 px-3.5 py-1">
                  <span className="text-[12px] font-bold text-[#FDE68A]">
                    السلام عليكم ورحمة الله وبركاته
                  </span>
                </div>

                <p className="text-[12.5px] leading-relaxed text-[#E6F6F1] font-medium">
                  أهلاً بك في رحاب القرآن الكريم
                  <br />
                  نورٌ للقلب وهدايةٌ في كل وقت
                </p>

                <div className="mt-1.5 w-36 h-1 rounded-full bg-white/20 overflow-hidden">
                  <div
                    className="h-full bg-[#D8B25C] transition-[width] duration-75 ease-linear"
                    style={{ width: `${welcomeProgress}%` }}
                  />
                </div>
                <span className="text-[10.5px] font-semibold text-[#A7F3D0]">
                  جاري الدخول تلقائياً... (اضغط للدخول فوراً)
                </span>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Desktop Companion Control Panel */}
      <div
        className={
          isDesktopApp
            ? 'w-full lg:w-72 shrink-0 bg-slate-900 border-t lg:border-t-0 lg:border-r border-slate-800 p-4 overflow-y-auto space-y-4'
            : 'lg:col-span-7 space-y-5'
        }
      >
        <div className={isDesktopApp ? 'space-y-3' : 'bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-4'}>
          <div className="flex items-center justify-between flex-wrap gap-2">
            <div className="flex items-center gap-2.5">
              {isDesktopApp && <AppIcon className="w-9 h-9 rounded-xl shrink-0" />}
              <div>
                <h2 className="text-base font-bold text-emerald-400">
                  {isDesktopApp
                    ? 'رفيق القرآن الكريم'
                    : 'التنقل السريع داخل محاكي رفيق القرآن (الإصدار المحدث v2.6.7)'}
                </h2>
                <p className="text-xs text-slate-400 mt-0.5">
                  {isDesktopApp
                    ? 'نسخة الكمبيوتر (Windows) · صوت مضخم للمقرئين والأذان'
                    : 'انتقل مباشرة إلى أي شاشة في التطبيق واختبر التكرار والأذان والمتشابهات'}
                </p>
              </div>
            </div>
            {!isDesktopApp && (
              <span className="text-[11px] bg-emerald-500/15 text-emerald-300 border border-emerald-500/30 px-3 py-1 rounded-full font-semibold">
                النسخة النهائية الرسمية · منهج أهل السنة والأزهر
              </span>
            )}
          </div>

          <div className={isDesktopApp ? 'grid grid-cols-3 lg:grid-cols-1 gap-1.5' : 'grid grid-cols-2 sm:grid-cols-3 gap-2.5'}>
            {(
              [
                { id: 'home', label: 'الشاشة الرئيسية', icon: Home },
                { id: 'mushaf', label: 'المصحف والتكرار', icon: BookOpen },
                { id: 'mutashabihat', label: 'متشابهات القرآن', icon: GitCompareArrows },
                { id: 'favorites', label: 'المكتبة (الكتب والتفسير)', icon: Library },
                { id: 'radio', label: 'راديو المصحف الكلاسيكي', icon: Radio },
                { id: 'recitation', label: 'التسميع الصوتي الذكي', icon: Mic },
                { id: 'prayer', label: 'الصلاة والأذان والقبلة', icon: Settings },
                { id: 'adhkar', label: 'الأذكار والتسبيح', icon: Volume2 },
                { id: 'settings', label: 'المظهر والإعدادات', icon: Settings },
              ] as const
            ).map((shortcut) => {
              const Icon = shortcut.icon;
              const active = activeScreen === shortcut.id;
              return (
                <button
                  key={shortcut.id}
                  type="button"
                  onClick={() => {
                    setActiveScreen(shortcut.id);
                    if (shortcut.id === 'mushaf') {
                      setShowSurahPickerModal(true);
                    }
                  }}
                  className={`p-2.5 rounded-xl border text-right flex items-center gap-2.5 text-xs font-semibold transition ${
                    active
                      ? 'bg-emerald-600/20 border-emerald-500 text-emerald-300'
                      : 'bg-slate-950/70 border-slate-800 text-slate-300 hover:border-slate-700'
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0 text-emerald-400" />
                  <span className="truncate">{shortcut.label}</span>
                </button>
              );
            })}
          </div>
        </div>

        {!isDesktopApp && (
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-3">
            <h3 className="text-sm font-bold text-emerald-300">
              تحديثات الإصدار الجديد (v2.6.7)
            </h3>
            <ul className="space-y-2 text-xs text-slate-300 leading-6 list-disc list-inside">
              <li>
                <strong className="text-white">إبراز زر العلامة المرجعية في المصحف:</strong> إضافة زر مخصص ومباشر `[🔖 حفظ علامة / علامة]` أعلى كل صفحة وفي الشريط العائم لحفظ واسترجاع موضع القراءة فوراً بنقرة واحدة حتى في وضع ملء الشاشة.
              </li>
              <li>
                <strong className="text-white">ضبط مواعيد التذكير بالساعة والدقيقة:</strong> إمكانية إدخال وقت تذكير الورد القرآني وأذكار الصباح والمساء يدوياً بالأرقام العربية والإنجليزية مع أزرار صباحاً/مساءً واختبار الإشعارات.
              </li>
              <li>
                <strong className="text-white">نقاء صوت الأذان والتلاوات:</strong> إعادة ضبط معالجة الصوت الرقمي بمحدد قمم آمن وفلاتر ترددية لمنع الخروشة والتشويش نهائياً.
              </li>
              <li>
                <strong className="text-white">التلاوة المتواصلة وتخيير السورة في الصفحة:</strong> عند احتواء الصفحة على أكثر من سورة يظهر اختيار السورة المراد تشغيلها، مع مواصلة التلاوة وتقليب الصفحات تلقائياً عند نهاية السورة وتظليل وتتبّع الآية المقروءة باستمرار.
              </li>
              <li>
                <strong className="text-white">مراجعة وتوسيع متشابهات القرآن الكريم:</strong> توسيع وتدقيق المتشابهات إلى {toArabicIndic(MUTASHABIHAT_GROUPS.length)} موضوعاً موثقاً بالرسم العثماني (بما فيها آيات أظلم ممن افترى، وسيروا في الأرض، ولقد يسرنا القرآن للذكر، وغيرها) مع البحث بدون تشكيل والانتقال المباشر لصفحة المصحف.
              </li>
              <li>
                <strong className="text-white">إصلاح التكرار ومنع تداخل الآيات:</strong> قفل الجلسة برمز متابعة لمنع تداخل الأصوات، ومواصلة التلاوة لباقي آيات <strong className="text-white">نفس السورة</strong> بعد التكرار دون قفز مفاجئ لسورة جديدة.
              </li>
              <li>
                <strong className="text-white">مراجعة وتحديث المؤذنين (٢٢ مؤذناً فريداً):</strong> استبدال الروابط المكررة بتسجيلات فريدة عالية الجودة، وضبط الأذان المختصر (٧.٥ ثوانٍ)، وتحسين جدولة الصلوات الخمس والعمل في الخلفية.
              </li>
              <li>
                ظهور <strong className="text-white">قائمة اختيارات سريعة عند لمس أي آية</strong> (تشغيل، تكرار، تفسير، حفظ) مع الانتقال المباشر لصفحة الآية في المصحف.
              </li>
              <li>
                تطوير بطاقة <strong className="text-white">آية وتدبر اليوم</strong> لتتجدد تلقائياً كل يوم مع زر <strong className="text-white">اختيار عشوائي</strong> من ٣٠ آية وتدبراً أزهرياً موثقاً والانتقال المباشر لصفحة الآية في المصحف.
              </li>
              <li>
                عرض <strong className="text-white">التاريخ الهجري مع التاريخ الميلادي واليوم الموافق</strong> معاً في بطاقة اليوم ولكل مناسبة في التقويم الهجري والمناسبات.
              </li>
              <li>
                إضافة <strong className="text-white">خواطر الإمام محمد متولي الشعراوي</strong> لقائمة كتب التفسير مع التوافق الكامل مع مراجع أهل السنة والأزهر الشريف.
              </li>
              <li>
                ضبط محرك القراءة الصوتية للتفسير والكتب ليعمل <strong className="text-white">بصوت رجالي واضح ونطق عربي فصيح</strong> مع معالجة التشكيل والرموز القرآنية.
              </li>
              <li>
                تصميم أزرار تحكم <strong className="text-white">راديو المصحف الكلاسيكية</strong> (السابقة - تشغيل/إيقاف - التالية - تحديث الرابط).
              </li>
              <li>
                تفعيل <strong className="text-white">التكرار المتقدم للآيات والسور</strong> (تحديد آية أو نطاق آيات، أعداد التكرار ٢ / ٣ / ٤ / ٦ / ١٠ / ∞، والتكملة التلقائية للآيات والسورة التالية).
              </li>
              <li>
                توفير <strong className="text-white">وضع كامل الشاشة للمصحف</strong>، و<strong className="text-white">تقليب الصفحات بالسحب بالإصبع</strong>، و<strong className="text-white">تكبير وتصغير الخط</strong> داخل المصحف.
              </li>
              <li>
                دمج قسم <strong className="text-white">المكتبة الإسلامية المقروءة والمسموعة</strong> (رياض الصالحين، الأربعون النووية، الشمائل المحمدية، الأدب المفرد، حصن المسلم، فقه العبادات الميسر) مع <strong className="text-white">التفسير والمفضلة</strong> في تبويب واحد متكامل.
              </li>
            </ul>
          </div>
        )}
      </div>

      {showDeveloperModal && (
        <DeveloperDuaaModal
          isOpen={showDeveloperModal}
          onClose={() => setShowDeveloperModal(false)}
        />
      )}

      {shareCardAyah && (
        <AyahShareCardModal
          ayah={shareCardAyah}
          onClose={() => setShareCardAyah(null)}
        />
      )}

      {showWidgetPreview && (() => {
        const dailyItem =
          DAILY_AYAH_REFLECTIONS[getDailyAyahIndex()] ?? DAILY_AYAH_REFLECTIONS[0];
        const nextEntry =
          homeFivePrayers.find((p) => p.isNext) ?? homeFivePrayers[0];
        return (
          <AndroidWidgetPreviewModal
            nextPrayerName={homePrayerStatus.nextPrayer.nameAr}
            nextPrayerTime={nextEntry?.time ?? '--:--'}
            countdownText={homePrayerStatus.formattedCountdown}
            savedSurahName={currentPrimarySurah}
            savedPage={currentPage}
            dailyAyahText={dailyItem.ayah}
            dailyAyahSurah={dailyItem.surah}
            onOpenMushaf={() => {
              setShowSurahPickerModal(false);
              setActiveScreen('mushaf');
            }}
            onOpenPrayer={() => setActiveScreen('prayer')}
            onClose={() => setShowWidgetPreview(false)}
          />
        );
      })()}
    </div>
  );
}
