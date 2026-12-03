import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  BookOpen,
  ChevronLeft,
  ChevronRight,
  Heart,
  Home,
  LayoutGrid,
  Library,
  Loader2,
  Maximize2,
  Mic,
  Minimize2,
  Minus,
  Pause,
  Play,
  Plus,
  Radio,
  Repeat,
  Repeat1,
  Settings,
  Volume2,
  X,
  ZoomIn,
  ZoomOut,
} from 'lucide-react';
import {
  fetchPageAyahs,
  fetchSurahAyahs,
  FULL_SURAH_DIRECTORY,
  loadCachedMushafPages,
  fetchAndStoreFullMushaf,
  clearCachedMushafPages,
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
  type AppColorTheme,
  type FontStyle,
  type IslamicPatternStyle,
  type PhoneTheme,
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

type BottomNavTab = 'home' | 'mushaf' | 'radio' | 'favorites' | 'more';
type ActiveScreen =
  | BottomNavTab
  | 'recitation'
  | 'adhkar'
  | Exclude<MoreSectionId, 'menu'>;

type RepeatMode = 'off' | 'ayah' | 'surah';

const MUSHAF_RECITERS = [
  { id: 'Alafasy_128kbps', name: 'مشاري راشد العفاسي' },
  { id: 'Husary_128kbps', name: 'محمود خليل الحصري' },
  { id: 'Minshawy_Murattal_128kbps', name: 'محمد صديق المنشاوي' },
  { id: 'Abdul_Basit_Murattal_192kbps', name: 'عبد الباسط عبد الصمد' },
  { id: 'MaherAlMuaiqly128kbps', name: 'ماهر المعيقلي' },
  { id: 'Muhammad_Jibreel_128kbps', name: 'محمد جبريل' },
  { id: 'Saood_ash-Shuraym_128kbps', name: 'سعود الشريم' },
  { id: 'Abdurrahmaan_As-Sudais_192kbps', name: 'عبد الرحمن السديس' },
  { id: 'Yasser_Ad-Dussary_128kbps', name: 'ياسر الدوسري' },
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

function toArabicIndic(value: number | string): string {
  const digits = ['٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'];
  return String(value).replace(/\d/g, (d) => digits[Number(d)] ?? d);
}

function buildEveryAyahUrl(reciterId: string, surah: number, ayah: number): string {
  const s3 = String(surah).padStart(3, '0');
  const a3 = String(ayah).padStart(3, '0');
  return `https://everyayah.com/data/${reciterId}/${s3}${a3}.mp3`;
}

export function Phase1PhoneSimulator() {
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
  const [flipToSilence, setFlipToSilence] = useState(true);
  const [flashWithAdhan, setFlashWithAdhan] = useState(true);
  const [vibrateWithAdhan, setVibrateWithAdhan] = useState(true);
  const [shortAdhan, setShortAdhan] = useState(false);
  const [showNextPrayerNotif, setShowNextPrayerNotif] = useState(true);
  const [showDeveloperModal, setShowDeveloperModal] = useState(false);

  // Wird reminder state
  const [wirdEnabled, setWirdEnabled] = useState(true);
  const [wirdTime, setWirdTime] = useState('20:00');
  const [wirdMessage, setWirdMessage] = useState(DEFAULT_WIRD_REMINDER_MESSAGE);
  const [wirdDays, setWirdDays] = useState<number[]>(ALL_WIRD_DAYS);
  const [toastBanner, setToastBanner] = useState<string | null>(null);

  // Mushaf state
  const [currentPage, setCurrentPage] = useState<number>(1);
  const [pageAyahs, setPageAyahs] = useState<MushafPageAyahItem[]>([]);
  const [loadingPage, setLoadingPage] = useState<boolean>(false);
  const [downloadedMushafPages, setDownloadedMushafPages] = useState<
    Record<number, MushafPageItem>
  >({});
  const [mushafDownloading, setMushafDownloading] = useState(false);
  const [mushafDownloadProgress, setMushafDownloadProgress] = useState(0);

  // Mushaf View, Full-Screen, Swipe & Zoom
  const [isFullScreen, setIsFullScreen] = useState(false);
  const swipeStartRef = useRef<{ x: number; y: number; pointerId?: number } | null>(null);
  const pinchStartRef = useRef<{ dist: number; scale: number } | null>(null);
  const suppressAyahClickRef = useRef(false);

  // Mushaf Audio & Advanced Repeat
  const [selectedReciterId, setSelectedReciterId] = useState<string>(
    MUSHAF_RECITERS[0].id
  );
  const [playingAyahKey, setPlayingAyahKey] = useState<string | null>(null);
  const [isAyahAudioPlaying, setIsAyahAudioPlaying] = useState(false);
  const [repeatMode, setRepeatMode] = useState<RepeatMode>('off');
  const [repeatStartAyah, setRepeatStartAyah] = useState<number>(1);
  const [repeatEndAyah, setRepeatEndAyah] = useState<number>(1);
  const [repeatCountTarget, setRepeatCountTarget] = useState<number>(3);
  const [currentRepeatCount, setCurrentRepeatCount] = useState<number>(0);
  const [continueAfterRepeat, setContinueAfterRepeat] = useState<boolean>(true);
  const [autoPlayNextSurah, setAutoPlayNextSurah] = useState<boolean>(true);
  const [showRepeatSheet, setShowRepeatSheet] = useState<boolean>(false);

  const ayahAudioRef = useRef<HTMLAudioElement | null>(null);
  const isPlayingContinuationTailRef = useRef<boolean>(false);
  const downloadedPagesRef = useRef<Record<number, MushafPageItem>>({});
  downloadedPagesRef.current = downloadedMushafPages;
  const repeatConfigRef = useRef({
    repeatMode: 'off' as RepeatMode,
    repeatStartAyah: 1,
    repeatEndAyah: 1,
    repeatCountTarget: 3,
    currentRepeatCount: 0,
    continueAfterRepeat: true,
    autoPlayNextSurah: true,
    selectedReciterId: MUSHAF_RECITERS[0].id as string,
  });
  repeatConfigRef.current = {
    repeatMode,
    repeatStartAyah,
    repeatEndAyah,
    repeatCountTarget,
    currentRepeatCount,
    continueAfterRepeat,
    autoPlayNextSurah,
    selectedReciterId,
  };
  const pageAyahsRef = useRef<MushafPageAyahItem[]>([]);
  pageAyahsRef.current = pageAyahs;

  // Tafsir Sheet
  const [tafsirAyah, setTafsirAyah] = useState<MushafPageAyahItem | null>(null);
  const [tafsirBookId, setTafsirBookId] = useState<TafsirBookId>('shaarawy');
  const [liveTafsirText, setLiveTafsirText] = useState<string>('');
  const [loadingTafsir, setLoadingTafsir] = useState<boolean>(false);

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

  const pauseCompetingAudio = useCallback(() => {
    if (ayahAudioRef.current) {
      ayahAudioRef.current.pause();
    }
    setIsAyahAudioPlaying(false);
    if (radioAudioRef.current) {
      radioAudioRef.current.pause();
    }
    setIsPlayingLive(false);
  }, []);

  const tafsirSpeech = useArabicTafsirSpeech(pauseCompetingAudio);

  // Load cached Mushaf on mount
  useEffect(() => {
    loadCachedMushafPages()
      .then((map) => setDownloadedMushafPages(map))
      .catch(() => {});
  }, []);

  // Fetch current page ayahs
  useEffect(() => {
    let cancelled = false;
    setLoadingPage(true);
    fetchPageAyahs(currentPage, downloadedMushafPages)
      .then((ayahs) => {
        if (!cancelled) {
          setPageAyahs(ayahs);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setPageAyahs([]);
        }
      })
      .finally(() => {
        if (!cancelled) setLoadingPage(false);
      });
    return () => {
      cancelled = true;
    };
  }, [currentPage, downloadedMushafPages]);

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
      targetPageHint?: number
    ) => {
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
      const url = buildEveryAyahUrl(reciter, surahNumber, safeAyah);

      if (!ayahAudioRef.current) {
        ayahAudioRef.current = new Audio();
      }
      const audio = ayahAudioRef.current;
      audio.src = url;
      setPlayingAyahKey(key);
      setIsAyahAudioPlaying(true);

      if (targetPageHint && targetPageHint >= 1 && targetPageHint <= 604) {
        setCurrentPage(targetPageHint);
      } else {
        fetchSurahAyahs(surahNumber, downloadedPagesRef.current)
          .then((ayahList) => {
            const match = ayahList.find((a) => a.numberInSurah === safeAyah);
            if (match && match.page >= 1 && match.page <= 604) {
              setCurrentPage(match.page);
            }
          })
          .catch(() => {});
      }

      audio.onended = () => {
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

        if (cfg.repeatMode === 'ayah') {
          const safeStart = Math.max(1, Math.min(maxAyahs, cfg.repeatStartAyah));
          const safeEnd = Math.max(safeStart, Math.min(maxAyahs, cfg.repeatEndAyah));

          if (safeAyah >= safeStart && safeAyah < safeEnd) {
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
            void playSurahAyah(surahNumber, safeStart, reciter);
            return;
          }

          repeatConfigRef.current.currentRepeatCount = 0;
          setCurrentRepeatCount(0);

          if (!cfg.continueAfterRepeat) {
            setIsAyahAudioPlaying(false);
            setPlayingAyahKey(null);
            return;
          }

          if (safeEnd < maxAyahs) {
            isPlayingContinuationTailRef.current = true;
            showNotice(`اكتمل التكرار — جاري إكمال باقي سورة ${surahEntry?.nameAr ?? ''}`);
            void playSurahAyah(surahNumber, safeEnd + 1, reciter);
            return;
          }

          if (cfg.autoPlayNextSurah && surahNumber < 114) {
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

        if (cfg.repeatMode === 'surah') {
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

        // Repeat OFF: sequential playback across ayahs, pages, and surahs
        if (safeAyah < maxAyahs) {
          void playSurahAyah(surahNumber, safeAyah + 1, reciter);
        } else if (cfg.autoPlayNextSurah && surahNumber < 114) {
          const nextSurah = surahNumber + 1;
          const nextEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === nextSurah);
          void playSurahAyah(nextSurah, 1, reciter, nextEntry?.startPage);
        } else {
          setIsAyahAudioPlaying(false);
          setPlayingAyahKey(null);
        }
      };

      audio.play().catch(() => {
        setIsAyahAudioPlaying(false);
      });
    },
    [showNotice, tafsirSpeech]
  );

  const playAyahAudio = useCallback(
    (ayah: MushafPageAyahItem, reciterIdOverride?: string) => {
      isPlayingContinuationTailRef.current = false;
      repeatConfigRef.current.currentRepeatCount = 0;
      setCurrentRepeatCount(0);
      void playSurahAyah(
        ayah.surahNumber,
        ayah.numberInSurah,
        reciterIdOverride,
        ayah.page
      );
    },
    [playSurahAyah]
  );

  const stopAyahAudio = useCallback(() => {
    isPlayingContinuationTailRef.current = false;
    if (ayahAudioRef.current) {
      ayahAudioRef.current.pause();
    }
    setIsAyahAudioPlaying(false);
    setPlayingAyahKey(null);
  }, []);

  const handleChangeReciter = useCallback(
    (nextReciterId: string) => {
      setSelectedReciterId(nextReciterId);
      repeatConfigRef.current.selectedReciterId = nextReciterId;
      if (isAyahAudioPlaying && playingAyahKey) {
        const [sStr, aStr] = playingAyahKey.split('_');
        const s = Number(sStr);
        const a = Number(aStr);
        if (s >= 1 && a >= 1) {
          void playSurahAyah(s, a, nextReciterId);
        }
      }
    },
    [isAyahAudioPlaying, playSurahAyah, playingAyahKey]
  );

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
    asma: 'أسماء الله الحسنى',
    'wird-reminder': 'إعدادات تذكير الورد',
    settings: 'المظهر والإعدادات',
    storage: 'إدارة التخزين والذاكرة',
  };

  const currentPrimarySurah = pageAyahs[0]?.surahNameAr ?? 'الفاتحة';
  const currentPrimarySurahNum = pageAyahs[0]?.surahNumber ?? 1;
  const currentJuz = pageAyahs[0]?.juz ?? 1;
  const currentHizb = Math.min(60, Math.max(1, Math.ceil(currentPage / 10)));
  const currentSurahAyahCount =
    FULL_SURAH_DIRECTORY.find((d) => d.number === currentPrimarySurahNum)?.ayahCount ?? 7;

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

  // Keep repeat ayah range clamped cleanly to active surah bounds
  useEffect(() => {
    setRepeatStartAyah((s) => Math.max(1, Math.min(currentSurahAyahCount, s)));
    setRepeatEndAyah((e) => Math.max(1, Math.min(currentSurahAyahCount, e)));
  }, [currentSurahAyahCount]);

  // Exit full screen automatically when leaving Mushaf
  useEffect(() => {
    if (activeScreen !== 'mushaf' && isFullScreen) {
      setIsFullScreen(false);
    }
  }, [activeScreen, isFullScreen]);

  const setSafeRepeatRange = useCallback(
    (start: number, end: number) => {
      const safeStart = Math.max(1, Math.min(currentSurahAyahCount, start));
      const safeEnd = Math.max(safeStart, Math.min(currentSurahAyahCount, end));
      setRepeatStartAyah(safeStart);
      setRepeatEndAyah(safeEnd);
      setCurrentRepeatCount(0);
    },
    [currentSurahAyahCount]
  );

  const applyQuickAyahCount = useCallback(
    (count: number) => {
      const safeStart = Math.max(1, Math.min(currentSurahAyahCount, repeatStartAyah));
      const safeEnd = Math.min(currentSurahAyahCount, safeStart + count - 1);
      setRepeatStartAyah(safeStart);
      setRepeatEndAyah(safeEnd);
      setCurrentRepeatCount(0);
    },
    [currentSurahAyahCount, repeatStartAyah]
  );

  const isMushafFullScreen = activeScreen === 'mushaf' && isFullScreen;

  const adjustZoom = useCallback((delta: number) => {
    setZoomScale((prev) =>
      Number(Math.min(2.2, Math.max(0.75, prev + delta)).toFixed(2))
    );
  }, []);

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
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
      {/* Phone Device Frame */}
      <div className="lg:col-span-5 flex justify-center">
        <div className="relative w-full max-w-[395px] h-[790px] rounded-[42px] border-[7px] border-slate-800 bg-slate-900 shadow-[0_24px_70px_rgba(0,0,0,0.6)] overflow-hidden flex flex-col">
          {/* Top Phone Status Bar & Speaker Notch */}
          {!isMushafFullScreen && (
            <div className={`${palette.primaryBg} text-white px-5 pt-2.5 pb-2 flex items-center justify-between text-[11px] shrink-0`}>
              <span className="font-semibold tabular-nums">٩:٤١</span>
              <div className="w-20 h-3.5 rounded-full bg-black/50" />
              <div className="flex items-center gap-1.5 text-[10px]">
                <span>5G</span>
                <span>94%</span>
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
                countdownText="01:42:18"
                prayerCityLabel="القاهرة"
                nextPrayerName="العصر"
                todayAdhkarCount={todayAdhkarCount}
                tasbihTotalCount={33}
                quickRadioTitle={selectedLiveStation.name}
                quickRadioPlaying={isPlayingLive}
                quickRadioStatus={connState}
                onToggleQuickRadio={toggleLiveRadio}
                onOpenMushaf={() => setActiveScreen('mushaf')}
                onOpenKhatmahPlan={() => setActiveScreen('stats')}
                onOpenPrayer={() => setActiveScreen('prayer')}
                onOpenAdhkar={() => setActiveScreen('adhkar')}
                onOpenRadio={() => setActiveScreen('radio')}
                onOpenRecitation={() => setActiveScreen('recitation')}
                onOpenCalendar={() => setActiveScreen('calendar')}
                onOpenStats={() => setActiveScreen('stats')}
                onOpenAsma={() => setActiveScreen('asma')}
                onOpenAyahPage={() => setActiveScreen('mushaf')}
                onOpenSettings={() => setActiveScreen('settings')}
                onOpenDeveloperInfo={() => setShowDeveloperModal(true)}
              />
            )}

            {activeScreen === 'mushaf' && (
              <div className="flex-1 flex flex-col overflow-hidden relative">
                {/* Mushaf Top Toolbar (hidden in full-screen) */}
                {!isMushafFullScreen && (
                  <div className={`p-2.5 border-b border-black/10 space-y-2 ${palette.surface}`}>
                    <div className="flex items-center justify-between gap-2">
                      <select
                        value={currentPrimarySurahNum}
                        onChange={(e) => {
                          const sNum = Number(e.target.value);
                          const entry = FULL_SURAH_DIRECTORY.find((d) => d.number === sNum);
                          if (entry) setCurrentPage(entry.startPage);
                        }}
                        className={`text-xs font-bold rounded-lg px-2.5 py-1.5 border border-black/10 ${palette.card} ${palette.text}`}
                      >
                        {FULL_SURAH_DIRECTORY.map((s) => (
                          <option key={s.number} value={s.number}>
                            {s.number}. سورة {s.nameAr}
                          </option>
                        ))}
                      </select>

                      <div className="flex items-center gap-1.5">
                        <div className="flex items-center gap-1 text-[11px] font-bold">
                          <span className={palette.accent}>ج{currentJuz}</span>
                          <span>·</span>
                          <span>ص {currentPage}</span>
                        </div>
                        <button
                          type="button"
                          onClick={() => setIsFullScreen(true)}
                          title="وضع كامل الشاشة"
                          className={`p-1.5 rounded-lg text-[10px] font-bold inline-flex items-center gap-1 ${palette.chipIdle}`}
                        >
                          <Maximize2 className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </div>

                    {/* Reciter + Play + Advanced Repeat + Text Zoom Row */}
                    <div className="flex items-center gap-1.5 flex-wrap">
                      <select
                        value={selectedReciterId}
                        onChange={(e) => handleChangeReciter(e.target.value)}
                        className={`flex-1 min-w-[110px] text-[11px] rounded-lg px-2 py-1 border border-black/10 ${palette.card} ${palette.text}`}
                      >
                        {MUSHAF_RECITERS.map((r) => (
                          <option key={r.id} value={r.id}>
                            {r.name}
                          </option>
                        ))}
                      </select>

                      <button
                        type="button"
                        onClick={() => {
                          if (isAyahAudioPlaying) {
                            stopAyahAudio();
                          } else if (repeatMode === 'ayah') {
                            isPlayingContinuationTailRef.current = false;
                            setCurrentRepeatCount(0);
                            void playSurahAyah(currentPrimarySurahNum, repeatStartAyah);
                          } else if (repeatMode === 'surah') {
                            isPlayingContinuationTailRef.current = false;
                            setCurrentRepeatCount(0);
                            void playSurahAyah(currentPrimarySurahNum, 1);
                          } else if (pageAyahs.length > 0) {
                            playAyahAudio(pageAyahs[0]);
                          }
                        }}
                        className={`px-2.5 py-1 rounded-lg text-[11px] font-bold text-white inline-flex items-center gap-1 ${palette.primaryBg}`}
                      >
                        {isAyahAudioPlaying ? (
                          <>
                            <Pause className="w-3 h-3" />
                            <span>إيقاف</span>
                          </>
                        ) : (
                          <>
                            <Play className="w-3 h-3" />
                            <span>تلاوة</span>
                          </>
                        )}
                      </button>

                      <button
                        type="button"
                        onClick={() => setShowRepeatSheet(true)}
                        title="إعدادات التكرار المتقدم"
                        className={`px-2 py-1 rounded-lg text-[10px] font-bold inline-flex items-center gap-1 ${
                          repeatMode !== 'off' ? palette.chipActive : palette.chipIdle
                        }`}
                      >
                        {repeatMode === 'ayah' ? (
                          <Repeat1 className="w-3.5 h-3.5" />
                        ) : (
                          <Repeat className="w-3.5 h-3.5" />
                        )}
                        <span>
                          {repeatMode === 'off'
                            ? 'تكرار'
                            : repeatCountTarget === -1
                            ? '∞'
                            : `${repeatCountTarget}×`}
                        </span>
                      </button>

                      {/* Inline Text Zoom Controls */}
                      <div className="flex items-center rounded-lg border border-black/10 overflow-hidden shrink-0">
                        <button
                          type="button"
                          onClick={() => adjustZoom(-0.1)}
                          title="تصغير الخط"
                          className={`px-1.5 py-1 text-[10px] ${palette.chipIdle}`}
                        >
                          <ZoomOut className="w-3.5 h-3.5" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setZoomScale(1)}
                          title="إعادة الحجم الافتراضي"
                          className="px-1.5 py-1 text-[10px] font-bold tabular-nums"
                        >
                          {Math.round(zoomScale * 100)}%
                        </button>
                        <button
                          type="button"
                          onClick={() => adjustZoom(0.1)}
                          title="تكبير الخط"
                          className={`px-1.5 py-1 text-[10px] ${palette.chipIdle}`}
                        >
                          <ZoomIn className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </div>

                    {/* Active Repeat Summary Pill */}
                    {repeatMode !== 'off' && (
                      <div className="flex items-center justify-between text-[10px] px-2.5 py-1 rounded-lg bg-emerald-500/10 border border-emerald-500/30">
                        <span className="font-bold">
                          {repeatMode === 'ayah'
                            ? `تكرار: سورة ${currentPrimarySurah} (${repeatStartAyah}–${repeatEndAyah})`
                            : `تكرار سورة ${currentPrimarySurah} كاملة`}
                          {' · '}
                          {repeatCountTarget === -1 ? 'مستمر (∞)' : `${repeatCountTarget} مرات`}
                          {continueAfterRepeat ? ' · مع التكملة' : ''}
                        </span>
                        <span className={`font-bold tabular-nums ${palette.accent}`}>
                          {currentRepeatCount}/
                          {repeatCountTarget === -1 ? '∞' : repeatCountTarget}
                        </span>
                      </div>
                    )}
                  </div>
                )}

                {/* Full-Screen Floating Control Bar */}
                {isMushafFullScreen && (
                  <div
                    className={`mx-2 mt-2 px-2.5 py-2 rounded-2xl border border-amber-500/35 shadow-lg space-y-1.5 shrink-0 z-20 ${palette.surface}`}
                  >
                    {/* Row 1: Exit Full-Screen + Surah Picker + Page Badge */}
                    <div className="flex items-center justify-between gap-1.5">
                      <button
                        type="button"
                        onClick={() => setIsFullScreen(false)}
                        className={`px-2 py-1 rounded-xl text-[10px] font-bold inline-flex items-center gap-1 shrink-0 ${palette.chipActive}`}
                      >
                        <Minimize2 className="w-3.5 h-3.5" />
                        <span>تصغير</span>
                      </button>

                      <select
                        value={currentPrimarySurahNum}
                        onChange={(e) => {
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

                      <span className="text-[10px] font-bold tabular-nums shrink-0 px-1">
                        ص {toArabicIndic(currentPage)}
                      </span>
                    </div>

                    {/* Row 2: Reciter Picker + Zoom + Repeat + Play/Pause */}
                    <div className="flex items-center justify-between gap-1.5">
                      <select
                        value={selectedReciterId}
                        onChange={(e) => handleChangeReciter(e.target.value)}
                        aria-label="اختيار المقرئ"
                        className={`flex-1 min-w-0 text-[10px] font-semibold rounded-lg px-2 py-1 border border-black/10 ${palette.card} ${palette.text}`}
                      >
                        {MUSHAF_RECITERS.map((r) => (
                          <option key={r.id} value={r.id}>
                            الشيخ {r.name}
                          </option>
                        ))}
                      </select>

                      <div className="flex items-center gap-1 shrink-0">
                        <button
                          type="button"
                          onClick={() => adjustZoom(-0.1)}
                          className={`p-1 rounded-lg ${palette.chipIdle}`}
                          title="تصغير الخط"
                        >
                          <ZoomOut className="w-3.5 h-3.5" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setZoomScale(1)}
                          className="text-[10px] font-bold tabular-nums px-0.5"
                          title="الحجم الافتراضي"
                        >
                          {Math.round(zoomScale * 100)}%
                        </button>
                        <button
                          type="button"
                          onClick={() => adjustZoom(0.1)}
                          className={`p-1 rounded-lg ${palette.chipIdle}`}
                          title="تكبير الخط"
                        >
                          <ZoomIn className="w-3.5 h-3.5" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setShowRepeatSheet(true)}
                          className={`p-1 rounded-lg ${
                            repeatMode !== 'off' ? palette.chipActive : palette.chipIdle
                          }`}
                          title="التكرار"
                        >
                          <Repeat className="w-3.5 h-3.5" />
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            if (isAyahAudioPlaying) {
                              stopAyahAudio();
                            } else if (repeatMode === 'ayah') {
                              void playSurahAyah(currentPrimarySurahNum, repeatStartAyah);
                            } else if (pageAyahs.length > 0) {
                              playAyahAudio(pageAyahs[0]);
                            }
                          }}
                          className={`p-1 rounded-lg text-white ${palette.primaryBg}`}
                          title="تشغيل/إيقاف"
                        >
                          {isAyahAudioPlaying ? (
                            <Pause className="w-3.5 h-3.5" />
                          ) : (
                            <Play className="w-3.5 h-3.5" />
                          )}
                        </button>
                      </div>
                    </div>
                  </div>
                )}

                {/* Mushaf Page Content with Finger Swipe + Two-Finger Pinch Zoom + Pointer Swipe */}
                <div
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
                    if (Math.abs(dx) > 45 && Math.abs(dx) > Math.abs(dy) * 1.3) {
                      suppressAyahClickRef.current = true;
                      setTimeout(() => {
                        suppressAyahClickRef.current = false;
                      }, 150);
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
                    if (Math.abs(dx) > 55 && Math.abs(dx) > Math.abs(dy) * 1.4) {
                      suppressAyahClickRef.current = true;
                      setTimeout(() => {
                        suppressAyahClickRef.current = false;
                      }, 150);
                      turnPageBySwipe(dx);
                    }
                  }}
                  className={`flex-1 overflow-y-auto select-none touch-pan-y relative flex flex-col ${
                    isMushafFullScreen ? 'm-1.5' : 'm-1.5'
                  } rounded-2xl ${
                    isDark ? 'bg-[#0F161E]' : 'bg-[#FCF7E8]'
                  } ${
                    islamicPatternEnabled
                      ? 'border-[2px] border-[#9E7B3A]/75 shadow-inner p-[3px]'
                      : 'border border-black/10 p-2.5'
                  }`}
                >
                  <div
                    className={`flex-1 flex flex-col justify-between relative rounded-xl ${
                      islamicPatternEnabled
                        ? 'border border-[#9E7B3A]/45 px-3 py-2'
                        : ''
                    }`}
                  >
                    {/* Madinah Mushaf Corner Ornaments */}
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

                    {/* Top Madinah Page Header inside Ornate Frame */}
                    <div className="flex items-center justify-between px-3 pb-1.5 mb-2 border-b border-[#9E7B3A]/35 text-[11px] font-amiri shrink-0">
                      <span className={`font-bold ${palette.accent}`}>
                        سُورَةُ {currentPrimarySurah}
                      </span>
                      <span className="text-[#8B6A2B] dark:text-amber-300 font-semibold">
                        الجزء {toArabicIndic(currentJuz)} · الحزب{' '}
                        {toArabicIndic(currentHizb)}
                      </span>
                    </div>

                    {/* Connected Quran Text Body */}
                    <div className="flex-1 flex flex-col justify-center">
                      {loadingPage ? (
                        <div className="py-16 flex flex-col items-center justify-center gap-2 text-xs">
                          <Loader2 className={`w-6 h-6 animate-spin ${palette.accent}`} />
                          <span>جاري تحميل الصفحة {toArabicIndic(currentPage)}...</span>
                        </div>
                      ) : pageAyahs.length === 0 ? (
                        <div className="py-16 text-center text-xs">
                          تعذر تحميل الصفحة حالياً.
                        </div>
                      ) : (
                        <div
                          className={`space-y-3 ${getFontClassName(fontStyle)}`}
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
                                    {/* Ornate Madinah Surah Cartouche */}
                                    <div className="relative rounded-xl border-[1.5px] border-[#9E7B3A]/75 bg-gradient-to-l from-[#9E7B3A]/15 via-[#0B4F44]/10 to-[#9E7B3A]/15 px-3 py-1.5 text-center shadow-sm">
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
                                      : 'text-justify leading-[2.12]'
                                  } break-words`}
                                >
                                  {group.ayahs.map((ayah) => {
                                    const ayahKey = `${ayah.surahNumber}_${ayah.numberInSurah}`;
                                    const isPlayingThis = playingAyahKey === ayahKey;
                                    const isInRepeatRange =
                                      repeatMode === 'ayah' &&
                                      ayah.surahNumber === currentPrimarySurahNum &&
                                      ayah.numberInSurah >= repeatStartAyah &&
                                      ayah.numberInSurah <= repeatEndAyah;

                                    return (
                                      <span
                                        key={ayahKey}
                                        onClick={() => {
                                          if (suppressAyahClickRef.current) return;
                                          setTafsirAyah(ayah);
                                        }}
                                        className={`cursor-pointer transition rounded-md px-0.5 ${
                                          isPlayingThis
                                            ? 'bg-emerald-500/25 ring-1 ring-emerald-500/60'
                                            : isInRepeatRange
                                            ? 'bg-amber-500/18 ring-1 ring-amber-500/40'
                                            : 'hover:bg-[#9E7B3A]/10'
                                        }`}
                                      >
                                        {renderAyahWithLafzAlJalalah(ayah.textUthmani)}
                                        <span className="inline-block mx-1 text-[#8F6B29] dark:text-amber-400 font-uthmani font-bold select-none">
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

                    {/* Bottom Madinah Page Medallion inside Ornate Frame */}
                    <div className="flex items-center justify-center gap-3 pt-2 mt-2 border-t border-[#9E7B3A]/35 shrink-0">
                      <span className="h-px w-8 bg-[#9E7B3A]/40" />
                      <span className="px-2.5 py-0.5 rounded-full border border-[#9E7B3A]/55 bg-[#9E7B3A]/10 text-[11px] font-amiri font-bold text-[#8B6A2B] dark:text-amber-300 tabular-nums">
                        {toArabicIndic(currentPage)}
                      </span>
                      <span className="h-px w-8 bg-[#9E7B3A]/40" />
                    </div>
                  </div>
                </div>

                {/* Page Navigation Footer (hidden in full-screen; full-screen uses swipe + floating arrows) */}
                {!isMushafFullScreen ? (
                  <div
                    className={`px-3 py-2 border-t border-black/10 flex items-center justify-between text-xs ${palette.surface}`}
                  >
                    <button
                      type="button"
                      disabled={currentPage <= 1}
                      onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
                      className={`px-2.5 py-1 rounded-lg inline-flex items-center gap-1 disabled:opacity-40 ${palette.chipIdle}`}
                    >
                      <ChevronRight className="w-3.5 h-3.5" />
                      <span>السابقة</span>
                    </button>
                    <span className="text-[10px] font-medium opacity-80 text-center">
                      اسحب لتقليب الصفحات · اضغط على الآية للتفسير
                    </span>
                    <button
                      type="button"
                      disabled={currentPage >= 604}
                      onClick={() => setCurrentPage((p) => Math.min(604, p + 1))}
                      className={`px-2.5 py-1 rounded-lg inline-flex items-center gap-1 disabled:opacity-40 ${palette.chipIdle}`}
                    >
                      <span>التالية</span>
                      <ChevronLeft className="w-3.5 h-3.5" />
                    </button>
                  </div>
                ) : (
                  <div className="px-3 pb-2 flex items-center justify-between text-[10px] opacity-80">
                    <button
                      type="button"
                      disabled={currentPage <= 1}
                      onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
                      className={`px-2.5 py-1 rounded-xl inline-flex items-center gap-1 disabled:opacity-35 ${palette.chipIdle}`}
                    >
                      <ChevronRight className="w-3.5 h-3.5" />
                      <span>السابقة</span>
                    </button>
                    <span>اسحب يميناً/يساراً لتقليب الصفحة</span>
                    <button
                      type="button"
                      disabled={currentPage >= 604}
                      onClick={() => setCurrentPage((p) => Math.min(604, p + 1))}
                      className={`px-2.5 py-1 rounded-xl inline-flex items-center gap-1 disabled:opacity-35 ${palette.chipIdle}`}
                    >
                      <span>التالية</span>
                      <ChevronLeft className="w-3.5 h-3.5" />
                    </button>
                  </div>
                )}

                {/* Advanced Repeat Settings Bottom Sheet */}
                {showRepeatSheet && (
                  <div className="absolute inset-0 z-30 bg-black/55 flex flex-col justify-end">
                    <div
                      className={`rounded-t-3xl p-4 border-t border-amber-500/35 max-h-[88%] overflow-y-auto space-y-3 ${palette.surface} ${palette.text}`}
                    >
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-2 text-xs font-bold">
                          <Repeat className={`w-4 h-4 ${palette.accent}`} />
                          <span>إعدادات التكرار المتقدمة</span>
                        </div>
                        <button
                          type="button"
                          onClick={() => setShowRepeatSheet(false)}
                          className="p-1.5 rounded-lg bg-black/5"
                        >
                          <X className="w-4 h-4" />
                        </button>
                      </div>

                      {/* Repeat Mode Selector */}
                      <div className="grid grid-cols-3 gap-1.5">
                        {(
                          [
                            { id: 'off', label: 'إيقاف التكرار' },
                            { id: 'ayah', label: 'تكرار آيات' },
                            { id: 'surah', label: 'السورة كاملة' },
                          ] as const
                        ).map((m) => (
                          <button
                            key={m.id}
                            type="button"
                            onClick={() => {
                              isPlayingContinuationTailRef.current = false;
                              setRepeatMode(m.id);
                              setCurrentRepeatCount(0);
                            }}
                            className={`py-2 px-2 rounded-xl text-[11px] font-bold transition ${
                              repeatMode === m.id ? palette.chipActive : palette.chipIdle
                            }`}
                          >
                            {m.label}
                          </button>
                        ))}
                      </div>

                      {/* Ayah Range Selector when repeatMode === 'ayah' */}
                      {repeatMode === 'ayah' && (
                        <div className="space-y-2 pt-1">
                          <div className={`text-[11px] font-bold ${palette.accent}`}>
                            تحديد الآيات في سورة {currentPrimarySurah} (١ إلى {currentSurahAyahCount})
                          </div>

                          <div className="flex items-center gap-1.5 flex-wrap">
                            {[
                              { count: 1, label: 'آية واحدة' },
                              { count: 3, label: '٣ آيات' },
                              { count: 5, label: '٥ آيات' },
                              { count: 10, label: '١٠ آيات' },
                            ].map((preset) => {
                              const active =
                                repeatEndAyah - repeatStartAyah + 1 === preset.count;
                              return (
                                <button
                                  key={preset.count}
                                  type="button"
                                  onClick={() => applyQuickAyahCount(preset.count)}
                                  className={`px-2.5 py-1 rounded-lg text-[10px] font-bold ${
                                    active ? palette.chipActive : palette.chipIdle
                                  }`}
                                >
                                  {preset.label}
                                </button>
                              );
                            })}
                          </div>

                          <div className="grid grid-cols-2 gap-2">
                            <div
                              className={`flex items-center justify-between px-2 py-1.5 rounded-xl border border-black/10 ${palette.card}`}
                            >
                              <button
                                type="button"
                                onClick={() =>
                                  setSafeRepeatRange(repeatStartAyah - 1, repeatEndAyah)
                                }
                                className="p-1 rounded-lg bg-black/5"
                                title="إنقاص البداية"
                              >
                                <Minus className="w-3.5 h-3.5" />
                              </button>
                              <span className="text-[11px] font-bold">
                                من آية {repeatStartAyah}
                              </span>
                              <button
                                type="button"
                                onClick={() =>
                                  setSafeRepeatRange(repeatStartAyah + 1, repeatEndAyah)
                                }
                                className="p-1 rounded-lg bg-black/5"
                                title="زيادة البداية"
                              >
                                <Plus className="w-3.5 h-3.5" />
                              </button>
                            </div>

                            <div
                              className={`flex items-center justify-between px-2 py-1.5 rounded-xl border border-black/10 ${palette.card}`}
                            >
                              <button
                                type="button"
                                onClick={() =>
                                  setSafeRepeatRange(repeatStartAyah, repeatEndAyah - 1)
                                }
                                className="p-1 rounded-lg bg-black/5"
                                title="إنقاص النهاية"
                              >
                                <Minus className="w-3.5 h-3.5" />
                              </button>
                              <span className="text-[11px] font-bold">
                                إلى آية {repeatEndAyah}
                              </span>
                              <button
                                type="button"
                                onClick={() =>
                                  setSafeRepeatRange(repeatStartAyah, repeatEndAyah + 1)
                                }
                                className="p-1 rounded-lg bg-black/5"
                                title="زيادة النهاية"
                              >
                                <Plus className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          </div>
                        </div>
                      )}

                      {/* Repeat Count Chips: 2, 3, 4, 6, 10, ∞ */}
                      {repeatMode !== 'off' && (
                        <div className="space-y-2.5 pt-1">
                          <div className="text-[11px] font-bold">عدد مرات التكرار</div>
                          <div className="flex items-center gap-1.5 flex-wrap">
                            {[2, 3, 4, 6, 10, -1].map((c) => {
                              const label = c === -1 ? '∞ مستمر' : `${c} مرات`;
                              return (
                                <button
                                  key={c}
                                  type="button"
                                  onClick={() => {
                                    setRepeatCountTarget(c);
                                    setCurrentRepeatCount(0);
                                  }}
                                  className={`px-2.5 py-1.5 rounded-lg text-[11px] font-bold ${
                                    repeatCountTarget === c
                                      ? palette.chipActive
                                      : palette.chipIdle
                                  }`}
                                >
                                  {label}
                                </button>
                              );
                            })}
                          </div>

                          {/* Continue After Repeat Toggle */}
                          <label
                            className={`flex items-center justify-between gap-2 p-2.5 rounded-xl border border-black/10 cursor-pointer ${palette.card}`}
                          >
                            <div>
                              <div className="text-[11px] font-bold">
                                التكملة بعد انتهاء عدد التكرار
                              </div>
                              <div className="text-[10px] opacity-75">
                                مواصلة التلاوة للآيات المتبقية أو السورة التالية تلقائياً
                              </div>
                            </div>
                            <input
                              type="checkbox"
                              checked={continueAfterRepeat}
                              onChange={(e) => setContinueAfterRepeat(e.target.checked)}
                              className="w-4 h-4 accent-emerald-600 shrink-0"
                            />
                          </label>

                          {/* Auto Play Next Surah Toggle */}
                          <label
                            className={`flex items-center justify-between gap-2 p-2.5 rounded-xl border border-black/10 cursor-pointer ${palette.card}`}
                          >
                            <div>
                              <div className="text-[11px] font-bold">
                                الانتقال التلقائي للسورة التالية
                              </div>
                              <div className="text-[10px] opacity-75">
                                بدء تلاوة السورة التالية في المصحف عند انتهاء السورة
                              </div>
                            </div>
                            <input
                              type="checkbox"
                              checked={autoPlayNextSurah}
                              onChange={(e) => setAutoPlayNextSurah(e.target.checked)}
                              className="w-4 h-4 accent-emerald-600 shrink-0"
                            />
                          </label>

                          <div className={`text-[11px] font-bold ${palette.accent}`}>
                            التكرار الحالي: {currentRepeatCount} من{' '}
                            {repeatCountTarget === -1 ? '∞' : repeatCountTarget}
                          </div>
                        </div>
                      )}

                      <div className="flex items-center gap-2 pt-1">
                        {repeatMode !== 'off' && (
                          <button
                            type="button"
                            onClick={() => {
                              setShowRepeatSheet(false);
                              isPlayingContinuationTailRef.current = false;
                              repeatConfigRef.current.currentRepeatCount = 0;
                              setCurrentRepeatCount(0);
                              if (repeatMode === 'ayah') {
                                void playSurahAyah(currentPrimarySurahNum, repeatStartAyah);
                              } else {
                                void playSurahAyah(currentPrimarySurahNum, 1);
                              }
                            }}
                            className={`flex-1 py-2.5 rounded-xl text-xs font-bold text-white inline-flex items-center justify-center gap-1.5 ${palette.primaryBg}`}
                          >
                            <Play className="w-4 h-4" />
                            <span>تشغيل بالتكرار</span>
                          </button>
                        )}
                        <button
                          type="button"
                          onClick={() => setShowRepeatSheet(false)}
                          className={`flex-1 py-2.5 rounded-xl text-xs font-bold ${palette.chipIdle}`}
                        >
                          إغلاق
                        </button>
                      </div>
                    </div>
                  </div>
                )}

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
                              : 'استماع للتفسير (صوت رجل)'}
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
                  setActiveScreen('mushaf');
                }}
                onBeforeSpeak={pauseCompetingAudio}
              />
            )}

            {activeScreen === 'more' && (
              <MoreMenuHub
                palette={palette}
                nextPrayerCountdown="01:42:18"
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
              />
            )}

            {activeScreen === 'prayer' && (
              <PrayerPhoneTab
                palette={palette}
                showNextPrayerNotif={showNextPrayerNotif}
                onToggleNextPrayerNotif={setShowNextPrayerNotif}
                onTriggerAdhanHeadsUp={(prayer, time, muezzin) =>
                  showNotice(`حان الآن موعد أذان ${prayer} (${time}) — ${muezzin}`)
                }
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
                onOpenMushaf={() => setActiveScreen('mushaf')}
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
                onToggleEnabled={setWirdEnabled}
                onChangeTime={setWirdTime}
                onChangeMessage={setWirdMessage}
                onChangeDays={setWirdDays}
                onTestReminder={() =>
                  showNotice(wirdMessage || DEFAULT_WIRD_REMINDER_MESSAGE)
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

          {/* Bottom Phone Navigation Bar (hidden in full-screen Mushaf mode) */}
          {!isMushafFullScreen && (
            <div
              className={`px-2 py-2 border-t border-black/10 grid grid-cols-5 gap-1 shrink-0 ${palette.surface}`}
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
                    onClick={() => setActiveScreen(nav.id)}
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
        </div>
      </div>

      {/* Desktop Companion Control Panel */}
      <div className="lg:col-span-7 space-y-5">
        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-4">
          <div className="flex items-center justify-between flex-wrap gap-2">
            <div>
              <h2 className="text-base font-bold text-emerald-400">
                التنقل السريع داخل محاكي رفيق القرآن (v2.5.5)
              </h2>
              <p className="text-xs text-slate-400 mt-0.5">
                انتقل مباشرة إلى أي شاشة في التطبيق واختبر جميع المزايا المضافة
              </p>
            </div>
            <span className="text-[11px] bg-emerald-500/15 text-emerald-300 border border-emerald-500/30 px-3 py-1 rounded-full font-semibold">
              منهج أهل السنة والجماعة والأزهر الشريف
            </span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
            {(
              [
                { id: 'home', label: 'الشاشة الرئيسية', icon: Home },
                { id: 'mushaf', label: 'المصحف والتكرار', icon: BookOpen },
                { id: 'favorites', label: 'المكتبة (الكتب والتفسير)', icon: Library },
                { id: 'radio', label: 'راديو المصحف الكلاسيكي', icon: Radio },
                { id: 'recitation', label: 'التسميع الصوتي الذكي', icon: Mic },
                { id: 'prayer', label: 'الصلاة والأذان والقبلة', icon: Settings },
                { id: 'adhkar', label: 'الأذكار والتسبيح', icon: Volume2 },
                { id: 'calendar', label: 'التقويم الهجري العربي', icon: LayoutGrid },
                { id: 'settings', label: 'المظهر والإعدادات', icon: Settings },
              ] as const
            ).map((shortcut) => {
              const Icon = shortcut.icon;
              const active = activeScreen === shortcut.id;
              return (
                <button
                  key={shortcut.id}
                  type="button"
                  onClick={() => setActiveScreen(shortcut.id)}
                  className={`p-3 rounded-xl border text-right flex items-center gap-2.5 text-xs font-semibold transition ${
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

        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-3">
          <h3 className="text-sm font-bold text-amber-300">
            ملخص التحديثات المتوفرة في الإصدار 2.5.5 (تحسين دقة إطلاق منبه الأذان في الميعاد المحدد وضمان الرنين في الخلفية)
          </h3>
          <ul className="space-y-2 text-xs text-slate-300 leading-6 list-disc list-inside">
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
              ضبط محرك القراءة الصوتية للتفسير ليعمل <strong className="text-white">بصوت رجل</strong> (طبقة صوت عميقة وتفضيل الأصوات الرجالية العربية).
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
      </div>

      {showDeveloperModal && (
        <DeveloperDuaaModal
          isOpen={showDeveloperModal}
          onClose={() => setShowDeveloperModal(false)}
        />
      )}
    </div>
  );
}
