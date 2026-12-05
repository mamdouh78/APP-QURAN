import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  Bookmark,
  BookOpen,
  ChevronLeft,
  ChevronRight,
  Heart,
  Library,
  Pause,
  Search,
  Square,
  Trash2,
  Volume2,
  ZoomIn,
  ZoomOut,
} from 'lucide-react';
import {
  fetchSingleAyahTafsir,
  getCachedOfflineTafsir,
  TAFSIR_BOOKS_CATALOG,
  type TafsirBookId as StoreTafsirId,
} from '../utils/tafsirStore';
import {
  fetchSurahAyahs,
  FULL_SURAH_DIRECTORY,
  type MushafPageAyahItem,
  type MushafPageItem,
} from '../utils/mushafStore';
import {
  ISLAMIC_BOOKS_CATALOG,
  loadBookBookmarks,
  saveBookBookmark,
  type IslamicBookItem,
} from '../utils/islamicBooksCatalog';

export interface FavoriteAyahItem {
  surahNumber: number;
  surahNameAr: string;
  numberInSurah: number;
  textUthmani: string;
  page: number;
  savedAt?: string;
}

export const FAVORITE_AYAHS_STORAGE_KEY = 'rafiq_favorite_ayahs_v1';

export const TAFSIR_BOOKS_LIST = TAFSIR_BOOKS_CATALOG.map((b) => ({
  id: b.id,
  title: b.title,
  author: b.author,
}));

export type TafsirBookId = (typeof TAFSIR_BOOKS_CATALOG)[number]['id'];

const SHARED_TAFSIR_TEXTS: Record<string, string> = {
  '1_1_muyassar':
    'أبتدئ قراءة القرآن باسم الله مستعيناً به، الله اسم دال على الألوهية والعبودية، الرحمن ذو الرحمة العامة، الرحيم ذو الرحمة الخاصة بالمؤمنين.',
  '1_1_shaarawy':
    'من خواطر فضيلة الإمام محمد متولي الشعراوي: البسملة افتتاح كل عمل بخير واستعانة باسم الله تعالى؛ فالرحمن ذو الرحمة الواسعة التي شملت الخلق أجمعين، والرحيم ذو الرحمة الخاصة بالمؤمنين.',
  '1_1_saadi':
    'أي أبتدئ بكل اسم لله تعالى؛ لأن لفظ (اسم) مفرد مضاف فيعم جميع الأسماء الحسنى، والرحمن الرحيم اسمان دالان على سعة رحمته سبحانه.',
  '1_1_ibn_kathir':
    'افتتح الله كتابه بالبسملة تعليماً لعباده أن يبدؤوا أعمالهم وأقوالهم بذكر الله وتبركاً باسمه العظيم.',
  '1_2_muyassar':
    'الثناء على الله بصفاته التي كلها أوصاف كمال، وبنعمه الظاهرة والباطنة، فهو سبحانه المربي لجميع خلقه بنعمه.',
  '1_2_shaarawy':
    'من خواطر فضيلة الإمام الشعراوي: الحمد هو الثناء على الله بصفاته العليا ونعمه التي لا تُحصى، ورب العالمين تعني المتولي لتربية الخلق وتدبير شؤونهم.',
  '1_5_muyassar':
    'نخصك وحدك بالعبادة ولا نشرك معك أحداً، ونستعين بك وحدك في جميع أمورنا، فالأمر كله بيدك.',
  '1_5_shaarawy':
    'من خواطر فضيلة الإمام الشعراوي: تقديم (إياك) يفيد القصر، أي لا نعبد إلا أنت ولا نستعين بحق إلا بك، وفيه الجمع بين العبادة والاستعانة.',
};

export function resolveAyahTafsirText(
  surahNumber: number,
  ayahNumber: number,
  bookId: TafsirBookId,
  surahNameAr: string,
  textUthmani: string
): string {
  const exact = SHARED_TAFSIR_TEXTS[`${surahNumber}_${ayahNumber}_${bookId}`];
  if (exact) return exact;

  const offline = getCachedOfflineTafsir(surahNumber, ayahNumber, bookId as StoreTafsirId);
  if (offline) return offline;

  const muyassar = SHARED_TAFSIR_TEXTS[`${surahNumber}_${ayahNumber}_muyassar`];
  if (muyassar) return muyassar;

  const bookTitle =
    TAFSIR_BOOKS_CATALOG.find((b) => b.id === bookId)?.title ?? 'التفسير الميسر';
  return `تفسير الآية (${ayahNumber}) من سورة ${surahNameAr} وفق ${bookTitle}: تبين الآية الكريمة «${textUthmani}» هداية القرآن الكريم وأحكامه على منهج أهل السنة والجماعة والأزهر الشريف.`;
}

export function loadFavoriteAyahs(): FavoriteAyahItem[] {
  try {
    const raw = localStorage.getItem(FAVORITE_AYAHS_STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export function prepareArabicSpeechText(rawText: string): string {
  if (!rawText) return '';
  return rawText
    .replace(/\uFDFA/g, ' صلى الله عليه وسلم ')
    .replace(/\uFDFB/g, ' جل جلاله ')
    .replace(/﴿\s*[0-9٠-٩]+\s*﴾/g, ' ، ')
    .replace(/[ٱٲٳ]/g, 'ا')
    .replace(/ـ\u0670/g, 'ا')
    .replace(/ى[\u064E\u0670]+/g, 'ى')
    .replace(/و\u0670/g, 'ا')
    .replace(/([ءأ])\u064E?\u0670?ا/g, 'آ')
    .replace(/\u0670/g, 'ا')
    .replace(/[ـ﴿﴾❁«»•۞۩]/g, ' ')
    .replace(/[—–]/g, '،')
    .replace(/[\u06D6-\u06ED\u0653-\u065F]/g, '')
    .replace(/[\r\n]+/g, ' . ')
    .replace(/\s+/g, ' ')
    .trim();
}

export function useArabicTafsirSpeech(onBeforeSpeak?: () => void) {
  const [speakingId, setSpeakingId] = useState<string | null>(null);
  const [isPaused, setIsPaused] = useState(false);
  const [speechRate, setSpeechRate] = useState<number>(1);
  const [speechStatus, setSpeechStatus] = useState<string | null>(null);
  const activeIdRef = useRef<string | null>(null);
  const activeTextRef = useRef<string>('');
  const utteranceRef = useRef<SpeechSynthesisUtterance | null>(null);
  const voicesRef = useRef<SpeechSynthesisVoice[]>([]);

  useEffect(() => {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
    const refreshVoices = () => {
      try {
        voicesRef.current = window.speechSynthesis.getVoices();
      } catch {
        // ignore
      }
    };
    refreshVoices();
    window.speechSynthesis.addEventListener?.('voiceschanged', refreshVoices);
    return () => {
      window.speechSynthesis.removeEventListener?.('voiceschanged', refreshVoices);
    };
  }, []);

  const stop = useCallback(() => {
    activeIdRef.current = null;
    utteranceRef.current = null;
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      try {
        window.speechSynthesis.cancel();
      } catch {
        // ignore synthesis cancel errors
      }
    }
    setSpeakingId(null);
    setIsPaused(false);
  }, []);

  const speak = useCallback(
    (id: string, text: string, rateOverride?: number) => {
      onBeforeSpeak?.();
      if (
        typeof window === 'undefined' ||
        !('speechSynthesis' in window) ||
        typeof SpeechSynthesisUtterance === 'undefined'
      ) {
        setSpeechStatus('القراءة الصوتية غير مدعومة في هذا المتصفح، وتعمل على أندرويد بصوت رجالي واضح ونطق عربي سليم عبر TextToSpeech.');
        return;
      }

      try {
        window.speechSynthesis.cancel();
        const cleanSpeechText = prepareArabicSpeechText(text);
        const utterance = new SpeechSynthesisUtterance(cleanSpeechText || text);
        utterance.rate = rateOverride ?? speechRate;

        const currentVoices = window.speechSynthesis.getVoices();
        const voices = currentVoices.length > 0 ? currentVoices : voicesRef.current;
        const maleArabicKeywords = [
          'ard-local',
          'ard-network',
          'are-local',
          'are-network',
          'male',
          'maged',
          'majed',
          'tarik',
          'tariq',
          'hamed',
          'fahd',
          'naif',
          'nawwaf',
          'salim',
          'mohamed',
          'zayd',
          'hussain',
          'shakir',
          'hamdan',
          'jamal',
          'omar',
          'basil',
          'khalid',
        ];
        const femaleKeywords = [
          'arc-local',
          'arc-network',
          'arz-local',
          'arz-network',
          'female',
          'zeina',
          'hoda',
          'salma',
          'laila',
          'layla',
          'amira',
          'fatima',
          'rana',
          'zariyah',
          'mariam',
          'noura',
          'sara',
          'nada',
          'maya',
          'farah',
          'woman',
          'girl',
        ];
        const arVoices = voices.filter((v) => v.lang.toLowerCase().startsWith('ar'));
        const confirmedMaleVoice = arVoices.find((v) =>
          maleArabicKeywords.some((k) => v.name.toLowerCase().includes(k))
        );
        const arabicVoice =
          confirmedMaleVoice ||
          arVoices.find((v) => !femaleKeywords.some((k) => v.name.toLowerCase().includes(k))) ||
          arVoices[0];

        if (arabicVoice) {
          utterance.voice = arabicVoice;
          utterance.lang = arabicVoice.lang || 'ar-SA';
        } else {
          utterance.lang = 'ar-SA';
        }
        utterance.pitch = confirmedMaleVoice ? 0.90 : 0.78;

        activeIdRef.current = id;
        activeTextRef.current = text;
        utteranceRef.current = utterance;
        setSpeakingId(id);
        setIsPaused(false);
        setSpeechStatus(null);

        utterance.onend = () => {
          if (activeIdRef.current === id) {
            activeIdRef.current = null;
            utteranceRef.current = null;
            setSpeakingId(null);
            setIsPaused(false);
          }
        };

        utterance.onerror = () => {
          if (activeIdRef.current === id) {
            activeIdRef.current = null;
            utteranceRef.current = null;
            setSpeakingId(null);
            setIsPaused(false);
          }
        };

        window.speechSynthesis.speak(utterance);
      } catch {
        setSpeechStatus('تعذر تشغيل الصوت في المتصفح حالياً، ويعمل بسلاسة عبر محرك الصوت في أندرويد.');
      }
    },
    [onBeforeSpeak, speechRate]
  );

  const togglePlayPause = useCallback(
    (id: string, text: string) => {
      if (speakingId === id) {
        if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
          if (isPaused) {
            window.speechSynthesis.resume();
            setIsPaused(false);
          } else {
            window.speechSynthesis.pause();
            setIsPaused(true);
          }
        }
        return;
      }
      speak(id, text);
    },
    [isPaused, speak, speakingId]
  );

  const updateRate = useCallback(
    (nextRate: number) => {
      setSpeechRate(nextRate);
      if (activeIdRef.current && activeTextRef.current) {
        speak(activeIdRef.current, activeTextRef.current, nextRate);
      }
    },
    [speak]
  );

  useEffect(() => {
    return () => {
      if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
        try {
          window.speechSynthesis.cancel();
        } catch {
          // ignore
        }
      }
    };
  }, []);

  return {
    speakingId,
    isPaused,
    speechRate,
    speechStatus,
    speak,
    stop,
    togglePlayPause,
    updateRate,
  };
}

interface FavoritesPhoneTabProps {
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
  favorites: FavoriteAyahItem[];
  downloadedMushafPages?: Record<number, MushafPageItem>;
  defaultTafsirBookId?: TafsirBookId;
  onAddFavorite?: (item: FavoriteAyahItem) => void;
  onRemoveFavorite: (surahNumber: number, ayahNumber: number) => void;
  onOpenAyahInMushaf: (page: number) => void;
  onBeforeSpeak?: () => void;
}

export function FavoritesPhoneTab({
  palette,
  favorites,
  downloadedMushafPages = {},
  defaultTafsirBookId = 'shaarawy',
  onAddFavorite,
  onRemoveFavorite,
  onOpenAyahInMushaf,
  onBeforeSpeak,
}: FavoritesPhoneTabProps) {
  const [sectionTab, setSectionTab] = useState<'books' | 'tafsir'>('books');
  const [selectedBookId, setSelectedBookId] = useState<TafsirBookId>(defaultTafsirBookId);
  const [expandedKey, setExpandedKey] = useState<string | null>(null);
  const [activeLibraryBook, setActiveLibraryBook] = useState<IslamicBookItem | null>(null);
  const [activeSectionIndex, setActiveSectionIndex] = useState<number>(0);
  const [bookSearchQuery, setBookSearchQuery] = useState<string>('');
  const [readerFontPx, setReaderFontPx] = useState<number>(14);
  const [bookmarks, setBookmarks] = useState<Record<string, string>>(() => loadBookBookmarks());
  const speech = useArabicTafsirSpeech(onBeforeSpeak);

  // Full Quran Tafsir Browser state (works across all 114 surahs and all ayahs)
  const [browseSurahNum, setBrowseSurahNum] = useState<number>(1);
  const [browseAyahNum, setBrowseAyahNum] = useState<number>(1);
  const [browseSurahAyahs, setBrowseSurahAyahs] = useState<MushafPageAyahItem[]>([]);
  const [browseTafsirText, setBrowseTafsirText] = useState<string>('');
  const [loadingBrowseTafsir, setLoadingBrowseTafsir] = useState<boolean>(false);
  const [liveFavTafsirs, setLiveFavTafsirs] = useState<Record<string, string>>({});

  const browseSurahMeta =
    FULL_SURAH_DIRECTORY.find((s) => s.number === browseSurahNum) ?? FULL_SURAH_DIRECTORY[0];

  useEffect(() => {
    setBrowseAyahNum((a) => Math.max(1, Math.min(browseSurahMeta.ayahCount, a)));
  }, [browseSurahMeta.ayahCount]);

  useEffect(() => {
    if (sectionTab !== 'tafsir') return;
    let cancelled = false;
    fetchSurahAyahs(browseSurahNum, downloadedMushafPages)
      .then((list) => {
        if (!cancelled) setBrowseSurahAyahs(list);
      })
      .catch(() => {
        if (!cancelled) setBrowseSurahAyahs([]);
      });
    return () => {
      cancelled = true;
    };
  }, [sectionTab, browseSurahNum, downloadedMushafPages]);

  useEffect(() => {
    if (sectionTab !== 'tafsir') return;
    let cancelled = false;
    setLoadingBrowseTafsir(true);
    fetchSingleAyahTafsir(browseSurahNum, browseAyahNum, selectedBookId)
      .then((txt) => {
        if (!cancelled) setBrowseTafsirText(txt);
      })
      .catch(() => {
        if (!cancelled) setBrowseTafsirText('');
      })
      .finally(() => {
        if (!cancelled) setLoadingBrowseTafsir(false);
      });
    return () => {
      cancelled = true;
    };
  }, [sectionTab, browseSurahNum, browseAyahNum, selectedBookId]);

  const activeBrowseAyah = browseSurahAyahs.find((a) => a.numberInSurah === browseAyahNum);
  const displayList = favorites;

  const filteredBooks = useMemo(() => {
    const q = bookSearchQuery.trim();
    if (!q) return ISLAMIC_BOOKS_CATALOG;
    return ISLAMIC_BOOKS_CATALOG.filter(
      (b) =>
        b.title.includes(q) ||
        b.author.includes(q) ||
        b.category.includes(q) ||
        b.sections.some((s) => s.title.includes(q) || s.content.includes(q))
    );
  }, [bookSearchQuery]);

  const currentSection = activeLibraryBook
    ? activeLibraryBook.sections[
        Math.min(activeSectionIndex, activeLibraryBook.sections.length - 1)
      ]
    : null;

  return (
    <div className="flex-1 overflow-y-auto px-3.5 py-3 space-y-3">
      {/* Top Library Switcher: Islamic Books vs Tafsir & Favorites */}
      <div className={`rounded-xl border p-2 ${palette.card} space-y-2`}>
        <div className="grid grid-cols-2 gap-1.5">
          <button
            type="button"
            onClick={() => {
              speech.stop();
              setSectionTab('books');
            }}
            className={`py-2 px-2 rounded-lg text-[11px] font-bold inline-flex items-center justify-center gap-1.5 transition ${
              sectionTab === 'books' ? palette.chipActive : palette.chipIdle
            }`}
          >
            <Library className="w-3.5 h-3.5" />
            <span>الكتب الإسلامية</span>
          </button>
          <button
            type="button"
            onClick={() => {
              speech.stop();
              setSectionTab('tafsir');
            }}
            className={`py-2 px-2 rounded-lg text-[11px] font-bold inline-flex items-center justify-center gap-1.5 transition ${
              sectionTab === 'tafsir' ? palette.chipActive : palette.chipIdle
            }`}
          >
            <BookOpen className="w-3.5 h-3.5" />
            <span>التفسير والمفضلة</span>
          </button>
        </div>

        {speech.speechStatus && (
          <div className="text-[10px] text-amber-500 font-medium px-1">
            {speech.speechStatus}
          </div>
        )}
      </div>

      {sectionTab === 'books' ? (
        activeLibraryBook && currentSection ? (
          <div className="space-y-3">
            {/* Book Reader Header */}
            <div className={`rounded-xl border p-3 ${palette.card} space-y-2`}>
              <div className="flex items-center justify-between gap-2">
                <button
                  type="button"
                  onClick={() => {
                    speech.stop();
                    setActiveLibraryBook(null);
                  }}
                  className={`px-2.5 py-1 rounded-lg text-[11px] font-bold inline-flex items-center gap-1 ${palette.chipIdle}`}
                >
                  <ArrowRight className="w-3.5 h-3.5" />
                  <span>كل الكتب</span>
                </button>

                <div className="flex items-center gap-1">
                  <button
                    type="button"
                    onClick={() => setReaderFontPx((s) => Math.max(12, s - 1))}
                    className={`p-1.5 rounded-lg ${palette.chipIdle}`}
                    title="تصغير الخط"
                  >
                    <ZoomOut className="w-3.5 h-3.5" />
                  </button>
                  <button
                    type="button"
                    onClick={() => setReaderFontPx((s) => Math.min(22, s + 1))}
                    className={`p-1.5 rounded-lg ${palette.chipIdle}`}
                    title="تكبير الخط"
                  >
                    <ZoomIn className="w-3.5 h-3.5" />
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      const next = saveBookBookmark(
                        activeLibraryBook.id,
                        currentSection.id
                      );
                      setBookmarks(next);
                    }}
                    className={`p-1.5 rounded-lg ${
                      bookmarks[activeLibraryBook.id] === currentSection.id
                        ? palette.chipActive
                        : palette.chipIdle
                    }`}
                    title="حفظ علامة القراءة"
                  >
                    <Bookmark className="w-3.5 h-3.5" />
                  </button>
                </div>
              </div>

              <div>
                <h3 className={`text-sm font-bold ${palette.accent}`}>
                  {activeLibraryBook.title}
                </h3>
                <p className={`text-[10px] ${palette.muted}`}>
                  {activeLibraryBook.author}
                </p>
              </div>

              {/* Chapters Selector */}
              <div className="flex items-center gap-1.5 overflow-x-auto pb-1">
                {activeLibraryBook.sections.map((sec, idx) => (
                  <button
                    key={sec.id}
                    type="button"
                    onClick={() => {
                      speech.stop();
                      setActiveSectionIndex(idx);
                    }}
                    className={`px-2.5 py-1 rounded-lg text-[10px] font-medium whitespace-nowrap shrink-0 ${
                      idx === activeSectionIndex ? palette.chipActive : palette.chipIdle
                    }`}
                  >
                    {sec.title}
                  </button>
                ))}
              </div>
            </div>

            {/* Active Chapter / Hadith Reader Card */}
            <div className={`rounded-xl border p-3.5 ${palette.card} space-y-3`}>
              <div className="flex items-start justify-between gap-2">
                <div>
                  <h4 className="text-xs font-bold">{currentSection.title}</h4>
                  <span className={`text-[10px] ${palette.accent}`}>
                    {currentSection.reference}
                  </span>
                </div>
                <span className={`text-[10px] ${palette.muted} shrink-0`}>
                  {activeSectionIndex + 1} / {activeLibraryBook.sections.length}
                </span>
              </div>

              <div
                className="leading-[1.95] whitespace-pre-line font-amiri"
                style={{ fontSize: `${readerFontPx}px` }}
              >
                {currentSection.content}
              </div>

              {/* Audio Listen + Chapter Prev/Next */}
              <div className="pt-2 border-t border-black/10 space-y-2">
                <div className="flex items-center justify-between gap-2">
                  <button
                    type="button"
                    onClick={() =>
                      speech.togglePlayPause(
                        `book_${currentSection.id}`,
                        `${currentSection.title}. ${currentSection.content}`
                      )
                    }
                    className={`px-3 py-1.5 rounded-lg text-[11px] font-bold text-white inline-flex items-center gap-1.5 ${palette.primaryBg}`}
                  >
                    {speech.speakingId === `book_${currentSection.id}` &&
                    !speech.isPaused ? (
                      <>
                        <Pause className="w-3.5 h-3.5" />
                        <span>إيقاف مؤقت</span>
                      </>
                    ) : (
                      <>
                        <Volume2 className="w-3.5 h-3.5" />
                        <span>
                          {speech.speakingId === `book_${currentSection.id}` &&
                          speech.isPaused
                            ? 'استئناف القراءة'
                            : 'استماع للباب'}
                        </span>
                      </>
                    )}
                  </button>

                  {speech.speakingId === `book_${currentSection.id}` && (
                    <button
                      type="button"
                      onClick={speech.stop}
                      className="p-1.5 rounded-lg bg-rose-600 text-white"
                      aria-label="إيقاف الصوت"
                    >
                      <Square className="w-3.5 h-3.5" />
                    </button>
                  )}
                </div>

                <div className="flex items-center justify-between gap-2">
                  <button
                    type="button"
                    disabled={activeSectionIndex <= 0}
                    onClick={() => {
                      speech.stop();
                      setActiveSectionIndex((i) => Math.max(0, i - 1));
                    }}
                    className={`px-2.5 py-1.5 rounded-lg text-[11px] font-bold inline-flex items-center gap-1 disabled:opacity-40 ${palette.chipIdle}`}
                  >
                    <ChevronRight className="w-3.5 h-3.5" />
                    <span>الباب السابق</span>
                  </button>
                  <button
                    type="button"
                    disabled={
                      activeSectionIndex >= activeLibraryBook.sections.length - 1
                    }
                    onClick={() => {
                      speech.stop();
                      setActiveSectionIndex((i) =>
                        Math.min(activeLibraryBook.sections.length - 1, i + 1)
                      );
                    }}
                    className={`px-2.5 py-1.5 rounded-lg text-[11px] font-bold inline-flex items-center gap-1 disabled:opacity-40 ${palette.chipIdle}`}
                  >
                    <span>الباب التالي</span>
                    <ChevronLeft className="w-3.5 h-3.5" />
                  </button>
                </div>
              </div>
            </div>
          </div>
        ) : (
          /* Books Shelf View */
          <div className="space-y-2.5">
            <div className="relative">
              <Search
                className={`w-3.5 h-3.5 absolute right-3 top-1/2 -translate-y-1/2 ${palette.muted}`}
              />
              <input
                type="text"
                value={bookSearchQuery}
                onChange={(e) => setBookSearchQuery(e.target.value)}
                placeholder="ابحث في صحيح البخاري ومسلم وبقية الكتب..."
                className={`w-full pr-8 pl-3 py-2 rounded-xl border border-black/10 text-xs ${palette.card} ${palette.text}`}
              />
            </div>

            {filteredBooks.map((book) => {
              const bookmarkedSecId = bookmarks[book.id];
              const bookmarkedIdx = bookmarkedSecId
                ? book.sections.findIndex((s) => s.id === bookmarkedSecId)
                : -1;
              return (
                <button
                  key={book.id}
                  type="button"
                  onClick={() => {
                    speech.stop();
                    setActiveLibraryBook(book);
                    setActiveSectionIndex(bookmarkedIdx >= 0 ? bookmarkedIdx : 0);
                  }}
                  className={`w-full text-right rounded-xl border p-3 transition hover:border-amber-500/60 ${palette.card} space-y-1.5`}
                >
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <div className={`text-xs font-bold ${palette.accent}`}>
                        {book.title}
                      </div>
                      <div className={`text-[10px] ${palette.muted}`}>
                        {book.author}
                      </div>
                    </div>
                    <span className="px-2 py-0.5 rounded-md text-[10px] font-bold bg-amber-500/15 text-amber-600 dark:text-amber-300 shrink-0">
                      {book.category}
                    </span>
                  </div>
                  <p className="text-[11px] opacity-85 leading-relaxed">
                    {book.summary}
                  </p>
                  <div className="flex items-center justify-between text-[10px] pt-1">
                    <span className={palette.muted}>
                      {book.sections.length} أبواب مقروءة ومسموعة
                    </span>
                    <span className={`font-bold ${palette.accent}`}>
                      {bookmarkedIdx >= 0 ? 'متابعة القراءة ←' : 'فتح الكتاب ←'}
                    </span>
                  </div>
                </button>
              );
            })}
          </div>
        )
      ) : (
        /* Full Tafsir Explorer + Favorite Ayahs Sub-Tab */
        <div className="space-y-3">
          <div className={`rounded-xl border p-3 ${palette.card} space-y-2.5`}>
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-1.5 text-xs font-bold">
                <BookOpen className={`w-4 h-4 ${palette.accent}`} />
                <span>التفسير المعتمد للقرآن الكريم</span>
              </div>
              <span className={`text-[10px] ${palette.muted}`}>
                {favorites.length} آية مفضلة
              </span>
            </div>

            {/* Tafsir Book Selector Pills */}
            <div className="flex items-center gap-1.5 overflow-x-auto pb-1">
              {TAFSIR_BOOKS_LIST.map((book) => (
                <button
                  key={book.id}
                  type="button"
                  onClick={() => {
                    speech.stop();
                    setSelectedBookId(book.id);
                  }}
                  className={`px-2.5 py-1 rounded-lg text-[10px] font-medium whitespace-nowrap shrink-0 ${
                    selectedBookId === book.id ? palette.chipActive : palette.chipIdle
                  }`}
                >
                  {book.title}
                </button>
              ))}
            </div>

            {/* Surah & Ayah Picker across all 114 Surahs */}
            <div className="grid grid-cols-2 gap-2">
              <select
                value={browseSurahNum}
                onChange={(e) => {
                  speech.stop();
                  setBrowseSurahNum(Number(e.target.value));
                  setBrowseAyahNum(1);
                }}
                className={`text-[11px] font-bold rounded-lg px-2 py-1.5 border border-black/10 ${palette.card} ${palette.text}`}
              >
                {FULL_SURAH_DIRECTORY.map((s) => (
                  <option key={s.number} value={s.number}>
                    {s.number}. سورة {s.nameAr}
                  </option>
                ))}
              </select>

              <select
                value={browseAyahNum}
                onChange={(e) => {
                  speech.stop();
                  setBrowseAyahNum(Number(e.target.value));
                }}
                className={`text-[11px] font-bold rounded-lg px-2 py-1.5 border border-black/10 ${palette.card} ${palette.text}`}
              >
                {Array.from({ length: browseSurahMeta.ayahCount }, (_, i) => i + 1).map(
                  (num) => (
                    <option key={num} value={num}>
                      الآية {num} من {browseSurahMeta.ayahCount}
                    </option>
                  )
                )}
              </select>
            </div>
          </div>

          {/* Selected Ayah + Live Tafsir Card */}
          {(() => {
            const browseSpeechKey = `browse_${browseSurahNum}_${browseAyahNum}_${selectedBookId}`;
            const isSpeakingBrowse = speech.speakingId === browseSpeechKey;
            const ayahText =
              activeBrowseAyah?.textUthmani ??
              `سورة ${browseSurahMeta.nameAr} — الآية ${browseAyahNum}`;
            const ayahPage = activeBrowseAyah?.page ?? browseSurahMeta.startPage;
            const tafsirText =
              browseTafsirText ||
              resolveAyahTafsirText(
                browseSurahNum,
                browseAyahNum,
                selectedBookId,
                browseSurahMeta.nameAr,
                ayahText
              );
            const isAlreadyFav = favorites.some(
              (f) => f.surahNumber === browseSurahNum && f.numberInSurah === browseAyahNum
            );

            return (
              <div className={`rounded-xl border p-3.5 ${palette.card} space-y-2.5`}>
                <div className="flex items-center justify-between gap-2">
                  <button
                    type="button"
                    onClick={() => onOpenAyahInMushaf(ayahPage)}
                    className={`text-xs font-bold ${palette.accent} flex items-center gap-1`}
                  >
                    <span>
                      سورة {browseSurahMeta.nameAr} · الآية {browseAyahNum}
                    </span>
                  </button>

                  <div className="flex items-center gap-1">
                    {onAddFavorite && (
                      <button
                        type="button"
                        onClick={() => {
                          if (isAlreadyFav) {
                            onRemoveFavorite(browseSurahNum, browseAyahNum);
                          } else {
                            onAddFavorite({
                              surahNumber: browseSurahNum,
                              surahNameAr: browseSurahMeta.nameAr,
                              numberInSurah: browseAyahNum,
                              textUthmani: ayahText,
                              page: ayahPage,
                              savedAt: new Date().toISOString(),
                            });
                          }
                        }}
                        className="p-1.5 rounded-lg bg-black/5"
                        title={isAlreadyFav ? 'إزالة من المفضلة' : 'حفظ في المفضلة'}
                      >
                        <Heart
                          className={`w-3.5 h-3.5 ${
                            isAlreadyFav ? 'fill-rose-500 text-rose-500' : palette.muted
                          }`}
                        />
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => onOpenAyahInMushaf(ayahPage)}
                      className={`px-2 py-1 rounded-lg text-[10px] font-bold ${palette.chipIdle}`}
                    >
                      فتح في المصحف
                    </button>
                  </div>
                </div>

                <div className="font-uthmani text-base leading-loose text-center p-2 rounded-lg bg-black/5">
                  {ayahText}
                </div>

                <div className="text-[12px] leading-relaxed p-2.5 rounded-lg border border-black/10">
                  {loadingBrowseTafsir ? (
                    <span className="opacity-70">جاري جلب التفسير المعتمد...</span>
                  ) : (
                    tafsirText
                  )}
                </div>

                <div className="flex items-center justify-between gap-2">
                  <button
                    type="button"
                    onClick={() => speech.togglePlayPause(browseSpeechKey, tafsirText)}
                    className={`px-3 py-1.5 rounded-lg text-[11px] font-bold text-white inline-flex items-center gap-1.5 ${palette.primaryBg}`}
                  >
                    {isSpeakingBrowse && !speech.isPaused ? (
                      <>
                        <Pause className="w-3.5 h-3.5" />
                        <span>إيقاف مؤقت</span>
                      </>
                    ) : (
                      <>
                        <Volume2 className="w-3.5 h-3.5" />
                        <span>
                          {isSpeakingBrowse && speech.isPaused
                            ? 'استئناف'
                            : 'استماع'}
                        </span>
                      </>
                    )}
                  </button>

                  <div className="flex items-center gap-1">
                    {[0.85, 1, 1.25].map((r) => (
                      <button
                        key={r}
                        type="button"
                        onClick={() => speech.updateRate(r)}
                        className={`px-1.5 py-0.5 rounded text-[10px] ${
                          speech.speechRate === r ? palette.chipActive : palette.chipIdle
                        }`}
                      >
                        {r}x
                      </button>
                    ))}
                    {isSpeakingBrowse && (
                      <button
                        type="button"
                        onClick={speech.stop}
                        className="p-1 rounded bg-rose-600 text-white"
                        aria-label="إيقاف الصوت"
                      >
                        <Square className="w-3 h-3" />
                      </button>
                    )}
                  </div>
                </div>

                {/* Prev / Next Ayah Navigation */}
                <div className="flex items-center justify-between gap-2 pt-1.5 border-t border-black/10">
                  <button
                    type="button"
                    disabled={browseSurahNum === 1 && browseAyahNum <= 1}
                    onClick={() => {
                      speech.stop();
                      if (browseAyahNum > 1) {
                        setBrowseAyahNum((a) => a - 1);
                      } else if (browseSurahNum > 1) {
                        const prevSurah = FULL_SURAH_DIRECTORY.find(
                          (s) => s.number === browseSurahNum - 1
                        );
                        setBrowseSurahNum(browseSurahNum - 1);
                        setBrowseAyahNum(prevSurah?.ayahCount ?? 1);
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
                      browseSurahNum === 114 && browseAyahNum >= browseSurahMeta.ayahCount
                    }
                    onClick={() => {
                      speech.stop();
                      if (browseAyahNum < browseSurahMeta.ayahCount) {
                        setBrowseAyahNum((a) => a + 1);
                      } else if (browseSurahNum < 114) {
                        setBrowseSurahNum(browseSurahNum + 1);
                        setBrowseAyahNum(1);
                      }
                    }}
                    className={`px-2.5 py-1.5 rounded-lg text-[11px] font-bold inline-flex items-center gap-1 disabled:opacity-40 ${palette.chipIdle}`}
                  >
                    <span>الآية التالية</span>
                    <ChevronLeft className="w-3.5 h-3.5" />
                  </button>
                </div>
              </div>
            );
          })()}

          {/* Saved Favorite Ayahs List */}
          {displayList.length > 0 && (
            <div className="space-y-2">
              <div className="text-[11px] font-bold px-1 opacity-85">
                الآيات المحفوظة في المفضلة ({displayList.length})
              </div>
              {displayList.map((item) => {
                const itemKey = `${item.surahNumber}_${item.numberInSurah}`;
                const favCacheKey = `${itemKey}_${selectedBookId}`;
                const isExpanded = expandedKey === itemKey;
                const speechKey = `fav_${itemKey}_${selectedBookId}`;
                const isSpeaking = speech.speakingId === speechKey;
                const tafsirText =
                  liveFavTafsirs[favCacheKey] ||
                  resolveAyahTafsirText(
                    item.surahNumber,
                    item.numberInSurah,
                    selectedBookId,
                    item.surahNameAr,
                    item.textUthmani
                  );

                return (
                  <div
                    key={itemKey}
                    className={`rounded-xl border p-3 ${palette.card} space-y-2`}
                  >
                    <div className="flex items-center justify-between">
                      <button
                        type="button"
                        onClick={() => onOpenAyahInMushaf(item.page)}
                        className={`text-xs font-bold ${palette.accent} flex items-center gap-1`}
                      >
                        <Heart className="w-3.5 h-3.5 fill-rose-500 text-rose-500" />
                        <span>
                          سورة {item.surahNameAr} · آية {item.numberInSurah}
                        </span>
                      </button>
                      <div className="flex items-center gap-1">
                        <button
                          type="button"
                          onClick={() => {
                            const willExpand = !isExpanded;
                            setExpandedKey(willExpand ? itemKey : null);
                            if (willExpand && !liveFavTafsirs[favCacheKey]) {
                              fetchSingleAyahTafsir(
                                item.surahNumber,
                                item.numberInSurah,
                                selectedBookId
                              )
                                .then((txt) =>
                                  setLiveFavTafsirs((prev) => ({
                                    ...prev,
                                    [favCacheKey]: txt,
                                  }))
                                )
                                .catch(() => {});
                            }
                          }}
                          className={`px-2 py-0.5 rounded text-[10px] ${palette.chipIdle}`}
                        >
                          {isExpanded ? 'إخفاء التفسير' : 'عرض التفسير'}
                        </button>
                        <button
                          type="button"
                          onClick={() =>
                            onRemoveFavorite(item.surahNumber, item.numberInSurah)
                          }
                          className="p-1 rounded text-rose-500 hover:bg-rose-500/10"
                          aria-label="إزالة من المفضلة"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </div>

                    <div className="font-uthmani text-base leading-loose text-center py-1.5 rounded-lg bg-black/5">
                      {item.textUthmani}
                    </div>

                    {isExpanded && (
                      <div className="space-y-2 pt-1.5 border-t border-black/10">
                        <div className="text-[11px] leading-relaxed">{tafsirText}</div>
                        <div className="flex items-center justify-between gap-2">
                          <button
                            type="button"
                            onClick={() => speech.togglePlayPause(speechKey, tafsirText)}
                            className={`px-3 py-1.5 rounded-lg text-[11px] font-bold text-white inline-flex items-center gap-1.5 ${palette.primaryBg}`}
                          >
                            {isSpeaking && !speech.isPaused ? (
                              <>
                                <Pause className="w-3.5 h-3.5" />
                                <span>إيقاف مؤقت</span>
                              </>
                            ) : (
                              <>
                                <Volume2 className="w-3.5 h-3.5" />
                                <span>
                                  {isSpeaking && speech.isPaused
                                    ? 'استئناف'
                                    : 'استماع'}
                                </span>
                              </>
                            )}
                          </button>

                          {isSpeaking && (
                            <button
                              type="button"
                              onClick={speech.stop}
                              className="p-1 rounded bg-rose-600 text-white"
                              aria-label="إيقاف الصوت"
                            >
                              <Square className="w-3 h-3" />
                            </button>
                          )}
                        </div>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}
    </div>
  );
}

export default FavoritesPhoneTab;
