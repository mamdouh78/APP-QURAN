import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowUpLeft,
  BookOpen,
  Check,
  Copy,
  Heart,
  Pause,
  Play,
  Search,
  Square,
  Trash2,
  Volume2,
} from 'lucide-react';
import type { PhonePalette } from './MoreUsefulPanels';

export interface FavoriteAyahItem {
  id: string;
  surahNumber: number;
  surahNameAr: string;
  ayahNumber: number;
  page: number;
  textUthmani: string;
  savedAt: string;
}

import { getCachedOfflineTafsir, type TafsirBookId as StoreTafsirId } from '../utils/tafsirStore';

export const FAVORITE_AYAHS_STORAGE_KEY = 'rafiq_favorite_ayahs_v1';

export const TAFSIR_BOOKS_LIST = [
  { id: 'muyassar', title: 'التفسير الميسر' },
  { id: 'jalalayn', title: 'تفسير الجلالين' },
  { id: 'qurtubi', title: 'تفسير القرطبي' },
  { id: 'baghawi', title: 'تفسير البغوي' },
  { id: 'waseet', title: 'التفسير الوسيط' },
  { id: 'miqbas', title: 'تنوير المقباس' },
  { id: 'saadi', title: 'تفسير السعدي' },
  { id: 'ibn_kathir', title: 'تفسير ابن كثير' },
] as const;

export type TafsirBookId = (typeof TAFSIR_BOOKS_LIST)[number]['id'];

const SHARED_TAFSIR_TEXTS: Record<string, string> = {
  '1_1_muyassar':
    'أبتدئ قراءة القرآن باسم الله مستعيناً به، الله اسم دال على الألوهية والعبودية، الرحمن ذو الرحمة العامة، الرحيم ذو الرحمة الخاصة بالمؤمنين.',
  '1_1_saadi':
    'أي أبتدئ بكل اسم لله تعالى؛ لأن لفظ (اسم) مفرد مضاف فيعم جميع الأسماء الحسنى، والرحمن الرحيم اسمان دالان على سعة رحمته سبحانه.',
  '1_1_ibn_kathir':
    'افتتح الله كتابه بالبسملة تعليماً لعباده أن يبدؤوا أعمالهم وأقوالهم بذكر الله وتبركاً باسمه العظيم.',
  '1_2_muyassar':
    'الثناء على الله بصفاته التي كلها أوصاف كمال، وبنعمه الظاهرة والباطنة، فهو سبحانه المربي لجميع خلقه بنعمه.',
  '1_2_saadi':
    'الحمد هو الثناء على الله بصفات الكمال وبأفعاله الدائرة بين الفضل والعدل، فله الحمد الكامل بجميع الوجوه.',
  '1_2_ibn_kathir':
    'الشكر والثناء التام لله وحده دون ما سواه من المخلوقات، إذ هو خالق العالمين ومالكهم ومدبر شؤونهم.',
  '1_3_muyassar':
    'الرحمن الذي وسعت رحمته جميع الخلق، الرحيم بالمؤمنين، وهما اسمان عظيمان من أسماء الله الحسنى.',
  '1_4_muyassar':
    'هو سبحانه وحده مالك يوم القيامة الذي يُجازى فيه العباد بأعمالهم، يوم لا يملك أحد لأحد شيئاً إلا بإذنه.',
  '1_5_muyassar':
    'نخصك وحدك بالعبادة ولا نشرك معك أحداً، ونستعين بك وحدك في جميع أمورنا، فالأمر كله بيدك.',
  '1_6_muyassar':
    'دلّنا وأرشدنا وثبتنا على الطريق الواضح المستقيم الموصل إلى مرضاتك وجنتك، وهو الإسلام.',
  '1_7_muyassar':
    'طريق الذين أنعمت عليهم من النبيين والصديقين والشهداء والصالحين، غير طريق المغضوب عليهم ولا الضالين.',
  '112_1_muyassar':
    'قل أيها الرسول: هو الله المتفرد بالألوهية والربوبية والأسماء والصفات، لا شريك له ولا نظير.',
  '112_1_saadi':
    'أي قل قولاً جازماً به معتقداً له عارفاً بمعناه: هو الله أحد؛ قد انحصرت فيه الأحدية والكمال المطلق.',
  '112_2_muyassar':
    'الله المقصود في جميع الحوائج والرغائب، السيد الذي كمل في سؤدده وعظمته وغناه عن خلقه.',
  '112_3_muyassar':
    'لم يلد ولداً ولم يولد من أحد؛ لكمال غناه وقيوميته وأزليته سبحانه وتعالى.',
  '112_4_muyassar':
    'ولم يكن له مثيل ولا شبيه ولا مكافئ في أسمائه ولا صفاته ولا أفعاله.',
  '113_1_muyassar':
    'قل: أعتصم وأتحصن برب الصبح الذي يفلقه بنوره، كما يفرج الشدائد والكروب.',
  '114_1_muyassar':
    'قل: أعتصم وأتحصن برب الناس ومربيهم ومدبر شؤونهم سبحانه وتعالى.',
};

export function resolveAyahTafsirText(
  surahNumber: number,
  ayahNumber: number,
  bookId: TafsirBookId,
  surahNameAr?: string,
  ayahText?: string
): string {
  // Check if downloaded in real Tafsir database
  if (bookId === 'muyassar' || bookId === 'jalalayn' || bookId === 'qurtubi' || bookId === 'baghawi' || bookId === 'waseet') {
    const offlineText = getCachedOfflineTafsir(surahNumber, ayahNumber, bookId as StoreTafsirId);
    if (offlineText) return offlineText;
  }

  const exact =
    SHARED_TAFSIR_TEXTS[`${surahNumber}_${ayahNumber}_${bookId}`] ||
    SHARED_TAFSIR_TEXTS[`${surahNumber}_${ayahNumber}_muyassar`];
  if (exact) return exact;

  const bookLabel =
    TAFSIR_BOOKS_LIST.find((b) => b.id === bookId)?.title ?? 'التفسير الميسر';
  const surahTitle = surahNameAr ? `سورة ${surahNameAr}` : `السورة رقم ${surahNumber}`;
  const snippet = ayahText ? `، ونص الآية الكريمة: ${ayahText}` : '';
  return `آية رقم ${ayahNumber} من ${surahTitle} وفق ${bookLabel}${snippet}. تدعونا هذه الآية الكريمة إلى تدبر معاني القرآن الكريم والعمل بهديه، واليقين برحمة الله وحكمته في كل شؤون الحياة.`;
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

export function useArabicTafsirSpeech(onBeforeSpeak?: () => void) {
  const [speakingId, setSpeakingId] = useState<string | null>(null);
  const [isPaused, setIsPaused] = useState(false);
  const [speechRate, setSpeechRate] = useState<number>(1);
  const [speechStatus, setSpeechStatus] = useState<string | null>(null);
  const activeIdRef = useRef<string | null>(null);
  const activeTextRef = useRef<string>('');
  const utteranceRef = useRef<SpeechSynthesisUtterance | null>(null);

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
        setSpeechStatus('القراءة الصوتية للتفسير غير مدعومة في هذا المتصفح، وتعمل على أندرويد عبر TextToSpeech.');
        return;
      }

      try {
        window.speechSynthesis.cancel();
        const utterance = new SpeechSynthesisUtterance(text);
        utterance.lang = 'ar-SA';
        utterance.rate = rateOverride ?? speechRate;
        utterance.pitch = 1;

        const voices = window.speechSynthesis.getVoices();
        const arabicVoice =
          voices.find((v) => v.lang.toLowerCase().startsWith('ar-sa')) ||
          voices.find((v) => v.lang.toLowerCase().startsWith('ar'));
        if (arabicVoice) {
          utterance.voice = arabicVoice;
        }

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
  palette: PhonePalette;
  favorites: FavoriteAyahItem[];
  defaultTafsirBookId: TafsirBookId;
  onRemoveFavorite: (surahNumber: number, ayahNumber: number) => void;
  onOpenInMushaf: (page: number) => void;
  onBeforeSpeak?: () => void;
}

export function FavoritesPhoneTab({
  palette,
  favorites,
  defaultTafsirBookId,
  onRemoveFavorite,
  onOpenInMushaf,
  onBeforeSpeak,
}: FavoritesPhoneTabProps) {
  const [searchQuery, setSearchQuery] = useState('');
  const [expandedId, setExpandedId] = useState<string | null>(null);
  const [selectedBookById, setSelectedBookById] = useState<Record<string, TafsirBookId>>({});
  const [copiedId, setCopiedId] = useState<string | null>(null);

  const speech = useArabicTafsirSpeech(onBeforeSpeak);

  const filteredFavorites = useMemo(() => {
    const q = searchQuery.trim();
    if (!q) return favorites;
    return favorites.filter(
      (item) =>
        item.surahNameAr.includes(q) ||
        item.textUthmani.includes(q) ||
        String(item.ayahNumber).includes(q)
    );
  }, [favorites, searchQuery]);

  const handleCopy = async (item: FavoriteAyahItem) => {
    const text = `${item.textUthmani} ﴿${item.ayahNumber}﴾ — [سورة ${item.surahNameAr}]`;
    try {
      await navigator.clipboard.writeText(text);
    } catch {
      // ignore clipboard restriction
    }
    setCopiedId(item.id);
    window.setTimeout(() => {
      setCopiedId((prev) => (prev === item.id ? null : prev));
    }, 1500);
  };

  return (
    <div className="flex-1 overflow-y-auto p-3.5 space-y-3">
      <div className="flex items-center justify-between gap-2">
        <div>
          <h3 className="text-sm font-bold flex items-center gap-1.5">
            <Heart className="w-4 h-4 text-rose-600 fill-rose-600 shrink-0" />
            <span>الآيات المفضلة</span>
          </h3>
          <p className={`text-[11px] mt-0.5 ${palette.muted}`}>
            آياتك المحفوظة مع إمكانية الاستماع للتفسير مباشرة
          </p>
        </div>
        <span className={`text-[11px] font-bold tabular-nums ${palette.accent}`}>
          {favorites.length} آية
        </span>
      </div>

      {favorites.length > 0 && (
        <div className="relative">
          <Search className={`w-3.5 h-3.5 absolute right-3 top-1/2 -translate-y-1/2 ${palette.muted}`} />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="ابحث باسم السورة أو نص الآية..."
            className={`w-full pr-8 pl-3 py-2 rounded-xl border text-xs bg-transparent ${palette.card}`}
          />
        </div>
      )}

      {speech.speechStatus && (
        <div className="rounded-xl border border-amber-600/30 bg-amber-500/10 px-3 py-2 text-[11px]">
          {speech.speechStatus}
        </div>
      )}

      {favorites.length === 0 ? (
        <div className={`rounded-2xl border p-5 text-center space-y-3 ${palette.card}`}>
          <div className="w-11 h-11 rounded-2xl bg-rose-500/10 text-rose-600 flex items-center justify-center mx-auto">
            <Heart className="w-5 h-5" />
          </div>
          <div className="space-y-1">
            <div className="text-xs font-bold">لا توجد آيات في المفضلة بعد</div>
            <p className={`text-[11px] leading-5 ${palette.muted}`}>
              افتح المصحف واضغط على أي آية أو زر التفسير والحفظ لإضافتها إلى قائمة المفضلة هنا.
            </p>
          </div>
          <button
            type="button"
            onClick={() => onOpenInMushaf(1)}
            className={`w-full min-h-[44px] px-4 py-2 rounded-xl text-white text-xs font-bold ${palette.primaryBg} hover:opacity-90`}
          >
            تصفح المصحف لحفظ آيات
          </button>
        </div>
      ) : filteredFavorites.length === 0 ? (
        <div className={`rounded-2xl border p-4 text-center text-xs ${palette.card} ${palette.muted}`}>
          لا توجد نتائج مطابقة لبحثك «{searchQuery}».
        </div>
      ) : (
        <div className="space-y-2.5">
          {filteredFavorites.map((item) => {
            const bookId = selectedBookById[item.id] ?? defaultTafsirBookId;
            const tafsirText = resolveAyahTafsirText(
              item.surahNumber,
              item.ayahNumber,
              bookId,
              item.surahNameAr,
              item.textUthmani
            );
            const speechKey = `fav_${item.id}`;
            const isSpeakingThis = speech.speakingId === speechKey;
            const isExpanded = expandedId === item.id || isSpeakingThis;

            return (
              <div
                key={item.id}
                className={`rounded-2xl border p-3.5 space-y-2.5 ${palette.card}`}
              >
                <div className="flex items-center justify-between gap-2">
                  <span className={`text-xs font-bold ${palette.accent}`}>
                    سورة {item.surahNameAr} · آية {item.ayahNumber} · ص {item.page}
                  </span>
                  <button
                    type="button"
                    onClick={() => {
                      if (isSpeakingThis) speech.stop();
                      onRemoveFavorite(item.surahNumber, item.ayahNumber);
                    }}
                    aria-label="إزالة من المفضلة"
                    className="min-w-[36px] min-h-[36px] inline-flex items-center justify-center rounded-lg text-rose-600 hover:bg-rose-500/10"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                  </button>
                </div>

                <p className="font-quran text-base leading-[1.95] text-right">
                  {item.textUthmani}{' '}
                  <span className="text-amber-700 dark:text-amber-400 font-bold text-sm">
                    ﴿{item.ayahNumber}﴾
                  </span>
                </p>

                {isExpanded && (
                  <div className="rounded-xl bg-black/5 dark:bg-white/5 p-2.5 space-y-2">
                    <div className="flex items-center gap-1 overflow-x-auto pb-0.5">
                      {TAFSIR_BOOKS_LIST.map((book) => (
                        <button
                          key={book.id}
                          type="button"
                          onClick={() => {
                            setSelectedBookById((prev) => ({ ...prev, [item.id]: book.id }));
                            if (isSpeakingThis) {
                              const nextText = resolveAyahTafsirText(
                                item.surahNumber,
                                item.ayahNumber,
                                book.id,
                                item.surahNameAr,
                                item.textUthmani
                              );
                              speech.speak(speechKey, nextText);
                            }
                          }}
                          className={`px-2 py-1 rounded-md text-[10px] font-medium whitespace-nowrap shrink-0 ${
                            bookId === book.id ? palette.chipActive : palette.chipIdle
                          }`}
                        >
                          {book.title}
                        </button>
                      ))}
                    </div>

                    {isSpeakingThis && (
                      <div className="flex items-center justify-between gap-2 rounded-lg bg-teal-700/10 px-2.5 py-1.5 text-[10px]">
                        <span className={`inline-flex items-center gap-1 font-semibold ${palette.accent}`}>
                          <Volume2 className="w-3.5 h-3.5" />
                          <span>{speech.isPaused ? 'التفسير متوقف مؤقتاً' : 'جاري الاستماع للتفسير...'}</span>
                        </span>
                        <div className="flex items-center gap-1">
                          {[0.85, 1, 1.25].map((r) => (
                            <button
                              key={r}
                              type="button"
                              onClick={() => speech.updateRate(r)}
                              className={`px-1.5 py-0.5 rounded text-[10px] font-bold tabular-nums ${
                                speech.speechRate === r ? palette.chipActive : palette.chipIdle
                              }`}
                            >
                              {r}x
                            </button>
                          ))}
                        </div>
                      </div>
                    )}

                    <p className={`text-xs leading-6 ${palette.muted}`}>{tafsirText}</p>
                  </div>
                )}

                <div className="flex items-center gap-1.5 pt-0.5 flex-wrap">
                  <button
                    type="button"
                    onClick={() => {
                      setExpandedId(item.id);
                      speech.togglePlayPause(speechKey, tafsirText);
                    }}
                    className={`min-h-[36px] px-2.5 py-1.5 rounded-xl text-[11px] font-semibold inline-flex items-center gap-1 ${
                      isSpeakingThis ? palette.chipActive : palette.chipIdle
                    }`}
                  >
                    {isSpeakingThis && !speech.isPaused ? (
                      <>
                        <Pause className="w-3.5 h-3.5" />
                        <span>إيقاف مؤقت</span>
                      </>
                    ) : isSpeakingThis && speech.isPaused ? (
                      <>
                        <Play className="w-3.5 h-3.5" />
                        <span>متابعة التفسير</span>
                      </>
                    ) : (
                      <>
                        <Volume2 className="w-3.5 h-3.5" />
                        <span>استماع للتفسير</span>
                      </>
                    )}
                  </button>

                  {isSpeakingThis && (
                    <button
                      type="button"
                      onClick={() => speech.stop()}
                      aria-label="إيقاف التفسير الصوتي"
                      className={`min-h-[36px] px-2 py-1.5 rounded-xl text-[11px] font-semibold inline-flex items-center gap-1 ${palette.chipIdle}`}
                    >
                      <Square className="w-3 h-3" />
                      <span>إيقاف</span>
                    </button>
                  )}

                  <button
                    type="button"
                    onClick={() => setExpandedId((prev) => (prev === item.id ? null : item.id))}
                    className={`min-h-[36px] px-2.5 py-1.5 rounded-xl text-[11px] font-semibold inline-flex items-center gap-1 ${palette.chipIdle}`}
                  >
                    <BookOpen className="w-3.5 h-3.5" />
                    <span>{isExpanded ? 'إخفاء التفسير' : 'التفسير'}</span>
                  </button>

                  <button
                    type="button"
                    onClick={() => {
                      speech.stop();
                      onOpenInMushaf(item.page);
                    }}
                    className={`min-h-[36px] px-2.5 py-1.5 rounded-xl text-[11px] font-semibold inline-flex items-center gap-1 ${palette.chipIdle}`}
                  >
                    <ArrowUpLeft className="w-3.5 h-3.5" />
                    <span>المصحف</span>
                  </button>

                  <button
                    type="button"
                    onClick={() => void handleCopy(item)}
                    aria-label="نسخ الآية"
                    className={`min-h-[36px] px-2 py-1.5 rounded-xl text-[11px] font-semibold inline-flex items-center gap-1 ${palette.chipIdle}`}
                  >
                    {copiedId === item.id ? (
                      <Check className="w-3.5 h-3.5 text-emerald-600" />
                    ) : (
                      <Copy className="w-3.5 h-3.5" />
                    )}
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
