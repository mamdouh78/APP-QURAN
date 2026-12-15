import { useEffect, useMemo, useRef, useState } from 'react';
import {
  AlertCircle,
  Award,
  BookOpen,
  Check,
  CheckCircle2,
  ChevronLeft,
  ChevronRight,
  Eye,
  EyeOff,
  HelpCircle,
  ListFilter,
  Loader2,
  Mic,
  MicOff,
  RefreshCw,
  Search,
  Sparkles,
  Volume2,
} from 'lucide-react';
import {
  fetchPageByEdition,
  fetchPageAyahs,
  fetchSurahAyahs,
  FULL_SURAH_DIRECTORY,
  MadinahPageLine,
  MushafPageAyahItem,
  MushafPageItem,
} from '../utils/mushafStore';
import {
  compareLiveWordByWord,
  compareRecitationSession,
  pickBestTranscriptHypothesis,
  RecitationSessionSummary,
} from '../utils/quranComparator';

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

interface Props {
  surahs: SurahItem[];
  downloadedMushafPages: Record<number, MushafPageItem>;
  palette: {
    bg: string;
    surface: string;
    card: string;
    text: string;
    muted: string;
    accent: string;
    chipActive: string;
    chipIdle: string;
  };
}

type RecitationViewMode = 'mushaf' | 'detailed';
type TargetMode = 'page' | 'surah' | 'range';

interface SpeechRecognitionAlternativeLike {
  transcript: string;
}

interface SpeechRecognitionResultLike {
  isFinal: boolean;
  length: number;
  [index: number]: SpeechRecognitionAlternativeLike;
}

interface SpeechRecognitionEventLike {
  resultIndex: number;
  results: ArrayLike<SpeechRecognitionResultLike>;
}

interface SpeechRecognitionLike {
  lang: string;
  interimResults: boolean;
  continuous: boolean;
  maxAlternatives?: number;
  onresult: ((ev: SpeechRecognitionEventLike) => void) | null;
  onerror: ((ev: { error: string }) => void) | null;
  onend: (() => void) | null;
  start: () => void;
  stop: () => void;
}

const toArabicIndic = (n: number | string) =>
  String(n).replace(/\d/g, (d) => '٠١٢٣٤٥٦٧٨٩'[Number(d)]);

export function RecitationPhoneTab({ surahs, downloadedMushafPages, palette }: Props) {
  // وضع العرض: الافتراضي هو "صفحة المصحف (الحفظ الغيبي كـ تطبيق قيام)"
  const [viewMode, setViewMode] = useState<RecitationViewMode>('mushaf');
  const [targetMode, setTargetMode] = useState<TargetMode>('page');

  // الافتراضي صفحة ٥٢٦ (سورة النجم) تماماً كما في صورة المستخدم المرفقة
  const [selectedPage, setSelectedPage] = useState<number>(526);
  const [selectedSurahNum, setSelectedSurahNum] = useState<number>(53);
  const [startAyah, setStartAyah] = useState<number>(1);
  const [endAyah, setEndAyah] = useState<number>(62);

  const [madinahLines, setMadinahLines] = useState<MadinahPageLine[] | null>(null);
  const [loadingPage, setLoadingPage] = useState<boolean>(false);
  const [loadError, setLoadError] = useState<string | null>(null);

  const [finalTranscript, setFinalTranscript] = useState<string>('');
  const [interimTranscript, setInterimTranscript] = useState<string>('');
  const [isListening, setIsListening] = useState<boolean>(false);
  const [micLevel, setMicLevel] = useState<number>(0);
  const [micNote, setMicNote] = useState<string | null>(null);

  const [revealedHints, setRevealedHints] = useState<Set<string>>(new Set());
  const [hideText, setHideText] = useState<boolean>(true);
  const [activeHintToast, setActiveHintToast] = useState<string | null>(null);
  const [summary, setSummary] = useState<RecitationSessionSummary | null>(null);

  const [showSurahModal, setShowSurahModal] = useState<boolean>(false);
  const [surahSearch, setSurahSearch] = useState<string>('');
  const [showTypingBox, setShowTypingBox] = useState<boolean>(false);

  const [loadedSurahAyahs, setLoadedSurahAyahs] = useState<Record<number, AyahItem[]>>(() => {
    const map: Record<number, AyahItem[]> = {};
    for (const s of surahs) {
      map[s.number] = s.ayahs;
    }
    return map;
  });
  const [loadedPageAyahs, setLoadedPageAyahs] = useState<Record<number, MushafPageAyahItem[]>>({});

  const recognitionRef = useRef<SpeechRecognitionLike | null>(null);
  const continuousActiveRef = useRef(false);
  const restartTimerRef = useRef<number | null>(null);
  const micStreamRef = useRef<MediaStream | null>(null);
  const audioCtxRef = useRef<AudioContext | null>(null);
  const meterFrameRef = useRef<number | null>(null);

  const targetAyahsRef = useRef<Array<{ surahName: string; numberInSurah: number; text: string }>>([]);
  const revealedCountRef = useRef(0);

  const selectedSurahEntry = useMemo(
    () => FULL_SURAH_DIRECTORY.find((s) => s.number === selectedSurahNum) ?? FULL_SURAH_DIRECTORY[52],
    [selectedSurahNum]
  );

  const currentPrimarySurah = useMemo(() => {
    if (targetMode === 'page') {
      const pageData = loadedPageAyahs[selectedPage];
      if (pageData && pageData.length > 0) {
        return pageData[0].surahNameAr;
      }
      const dirEntry = FULL_SURAH_DIRECTORY.find((s) => s.startPage === selectedPage) ??
        FULL_SURAH_DIRECTORY.slice().reverse().find((s) => s.startPage <= selectedPage);
      return dirEntry?.nameAr ?? selectedSurahEntry.nameAr;
    }
    return selectedSurahEntry.nameAr;
  }, [targetMode, loadedPageAyahs, selectedPage, selectedSurahEntry.nameAr]);

  const currentJuz = useMemo(() => {
    const pAyahs = loadedPageAyahs[selectedPage];
    if (pAyahs && pAyahs.length > 0) return pAyahs[0].juz;
    return Math.min(30, Math.max(1, Math.ceil(selectedPage / 20)));
  }, [loadedPageAyahs, selectedPage]);

  // تحميل الصفحة بخطوط المدينة المنورة الـ ١٥ أو بالآيات
  useEffect(() => {
    let cancelled = false;
    setLoadingPage(true);
    setLoadError(null);

    if (targetMode === 'page') {
      void fetchPageByEdition(selectedPage, 'madinah-scanned', downloadedMushafPages)
        .then((res) => {
          if (cancelled) return;
          setMadinahLines(res.madinahLines);
          if (res.ayahs.length > 0) {
            setLoadedPageAyahs((prev) => ({ ...prev, [selectedPage]: res.ayahs }));
            const firstAyah = res.ayahs[0];
            if (firstAyah) {
              setSelectedSurahNum(firstAyah.surahNumber);
            }
          }
        })
        .catch(() => {
          if (cancelled) return;
          // Fallback to fetchPageAyahs
          return fetchPageAyahs(selectedPage, downloadedMushafPages).then((items) => {
            if (cancelled) return;
            setLoadedPageAyahs((prev) => ({ ...prev, [selectedPage]: items }));
            setMadinahLines(null);
          });
        })
        .catch(() => {
          if (!cancelled) {
            setLoadError('تعذر جلب بيانات هذه الصفحة الآن. تأكد من الاتصال بالإنترنت.');
          }
        })
        .finally(() => {
          if (!cancelled) setLoadingPage(false);
        });
    } else {
      // وضع السورة
      void fetchSurahAyahs(selectedSurahNum, downloadedMushafPages)
        .then((items) => {
          if (cancelled) return;
          const mapped: AyahItem[] = items.map((a) => ({
            numberInSurah: a.numberInSurah,
            text: a.textUthmani,
            page: a.page,
            juz: a.juz,
          }));
          setLoadedSurahAyahs((prev) => ({ ...prev, [selectedSurahNum]: mapped }));
          setMadinahLines(null);
        })
        .catch(() => {
          if (!cancelled) {
            setLoadError('تعذر جلب آيات هذه السورة الآن. تأكد من الاتصال.');
          }
        })
        .finally(() => {
          if (!cancelled) setLoadingPage(false);
        });
    }

    return () => {
      cancelled = true;
    };
  }, [selectedPage, selectedSurahNum, targetMode, downloadedMushafPages]);

  // قائمة الآيات المستهدفة للجلسة
  const targetAyahs = useMemo(() => {
    if (targetMode === 'page') {
      const pageAyahs = loadedPageAyahs[selectedPage];
      if (pageAyahs && pageAyahs.length > 0) {
        return pageAyahs.map((a) => ({
          surahName: a.surahNameAr,
          numberInSurah: a.numberInSurah,
          text: a.textUthmani,
        }));
      }
      return surahs.flatMap((surah) =>
        surah.ayahs
          .filter((a) => a.page === selectedPage)
          .map((a) => ({
            surahName: surah.name,
            numberInSurah: a.numberInSurah,
            text: a.text,
          }))
      );
    }

    const ayahs = loadedSurahAyahs[selectedSurahNum] ?? [];
    if (targetMode === 'range') {
      const s = Math.max(1, startAyah);
      const e = Math.max(s, endAyah);
      return ayahs
        .filter((a) => a.numberInSurah >= s && a.numberInSurah <= e)
        .map((a) => ({
          surahName: selectedSurahEntry.nameAr,
          numberInSurah: a.numberInSurah,
          text: a.text,
        }));
    }

    return ayahs.map((a) => ({
      surahName: selectedSurahEntry.nameAr,
      numberInSurah: a.numberInSurah,
      text: a.text,
    }));
  }, [
    targetMode,
    loadedPageAyahs,
    selectedPage,
    surahs,
    loadedSurahAyahs,
    selectedSurahNum,
    startAyah,
    endAyah,
    selectedSurahEntry.nameAr,
  ]);
  targetAyahsRef.current = targetAyahs;

  const combinedTranscript = useMemo(() => {
    return [finalTranscript.trim(), interimTranscript.trim()].filter(Boolean).join(' ');
  }, [finalTranscript, interimTranscript]);

  const liveProgress = useMemo(
    () => compareLiveWordByWord(targetAyahs, combinedTranscript),
    [targetAyahs, combinedTranscript]
  );
  revealedCountRef.current = liveProgress.revealedCount;

  const expectedWordsList = useMemo(
    () => targetAyahs.flatMap((a) => a.text.trim().split(/\s+/).filter(Boolean)),
    [targetAyahs]
  );

  // حساب مؤشر الكلمة المسمّعة لكل آية في الصفحة
  const ayahWordBounds = useMemo(() => {
    let wordCursor = 0;
    return targetAyahs.map((ayah) => {
      const words = ayah.text.trim().split(/\s+/).filter(Boolean);
      const start = wordCursor;
      const end = wordCursor + words.length;
      wordCursor = end;
      return {
        surahName: ayah.surahName,
        numberInSurah: ayah.numberInSurah,
        start,
        end,
        wordCount: words.length,
        words,
      };
    });
  }, [targetAyahs]);

  // إدارة الميكروفون
  const stopMicMeter = () => {
    if (meterFrameRef.current !== null) {
      cancelAnimationFrame(meterFrameRef.current);
      meterFrameRef.current = null;
    }
    micStreamRef.current?.getTracks().forEach((t) => t.stop());
    micStreamRef.current = null;
    void audioCtxRef.current?.close().catch(() => undefined);
    audioCtxRef.current = null;
    setMicLevel(0);
  };

  useEffect(() => {
    return () => {
      continuousActiveRef.current = false;
      if (restartTimerRef.current !== null) {
        window.clearTimeout(restartTimerRef.current);
      }
      recognitionRef.current?.stop();
      stopMicMeter();
    };
  }, []);

  const startMicMeter = async () => {
    try {
      if (!navigator.mediaDevices?.getUserMedia) return;
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      micStreamRef.current = stream;
      const AudioCtx =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      if (!AudioCtx) return;
      const ctx = new AudioCtx();
      audioCtxRef.current = ctx;
      const source = ctx.createMediaStreamSource(stream);
      const analyser = ctx.createAnalyser();
      analyser.fftSize = 256;
      source.connect(analyser);
      const data = new Uint8Array(analyser.frequencyBinCount);

      const tick = () => {
        if (!continuousActiveRef.current) return;
        analyser.getByteFrequencyData(data);
        let sum = 0;
        for (let i = 0; i < data.length; i++) sum += data[i];
        const avg = sum / Math.max(1, data.length);
        setMicLevel(Math.min(100, Math.round((avg / 90) * 100)));
        meterFrameRef.current = requestAnimationFrame(tick);
      };
      meterFrameRef.current = requestAnimationFrame(tick);
    } catch {
      // preview iframe restrictions
    }
  };

  const startRecognitionInstance = () => {
    const win = window as unknown as {
      SpeechRecognition?: new () => SpeechRecognitionLike;
      webkitSpeechRecognition?: new () => SpeechRecognitionLike;
    };
    const RecognitionCtor = win.SpeechRecognition || win.webkitSpeechRecognition;

    if (!RecognitionCtor) {
      continuousActiveRef.current = false;
      setIsListening(false);
      setMicNote(
        'المتصفح لا يدعم Web Speech في نافذة المعاينة؛ استخدم أزرار التسميع بالأسفل للتجربة الفورية (ويعمل الميكروفون بالأندرويد مباشرة).'
      );
      return;
    }

    const recognition = new RecognitionCtor();
    recognition.lang = 'ar-SA';
    recognition.interimResults = true;
    recognition.continuous = true;
    recognition.maxAlternatives = 3;

    let committedSegmentsCount = 0;

    recognition.onresult = (event) => {
      let sessionInterim = '';
      const newFinals: string[] = [];

      for (let i = 0; i < event.results.length; i++) {
        const res = event.results[i];
        if (res.isFinal) {
          if (i >= committedSegmentsCount) {
            const alts: string[] = [];
            for (let a = 0; a < Math.min(3, res.length || 1); a++) {
              const t = (res[a]?.transcript ?? '').trim();
              if (t) alts.push(t);
            }
            const chosen = pickBestTranscriptHypothesis(
              targetAyahsRef.current,
              alts,
              revealedCountRef.current
            );
            if (chosen) newFinals.push(chosen);
            committedSegmentsCount = i + 1;
          }
        } else {
          const chunk = (res[0]?.transcript ?? '').trim();
          if (chunk) sessionInterim += `${chunk} `;
        }
      }

      if (newFinals.length > 0) {
        const delta = newFinals.join(' ');
        setFinalTranscript((prev) => [prev.trim(), delta].filter(Boolean).join(' '));
      }
      setInterimTranscript(sessionInterim.trim());
    };

    recognition.onerror = (ev) => {
      if (continuousActiveRef.current && (ev.error === 'no-speech' || ev.error === 'aborted')) {
        return;
      }
      continuousActiveRef.current = false;
      setIsListening(false);
      stopMicMeter();
      setMicNote(
        ev.error === 'not-allowed' || ev.error === 'service-not-allowed'
          ? 'تم تقييد إذن الميكروفون في المعاينة؛ استخدم أزرار التسميع الفوري بالأسفل (وفي تطبيق الهاتف يعمل الميكروفون الرسمي مباشرة).'
          : 'تعذر تشغيل الصوت في المتصفح؛ استخدم أزرار التسميع الفوري أدناه.'
      );
    };

    recognition.onend = () => {
      setInterimTranscript('');
      if (continuousActiveRef.current) {
        restartTimerRef.current = window.setTimeout(() => {
          if (continuousActiveRef.current) {
            startRecognitionInstance();
          }
        }, 100);
      } else {
        setIsListening(false);
        stopMicMeter();
      }
    };

    recognitionRef.current = recognition;
    try {
      recognition.start();
      setIsListening(true);
      setMicNote('الميكروفون نشط الآن — اتلُ الآيات غيباً وستظهر الكلمات في صفحة المصحف فور نطقها...');
    } catch {
      continuousActiveRef.current = false;
      setIsListening(false);
      stopMicMeter();
      setMicNote('استخدم أزرار التجربة السريعة بالأسفل لكشف الكلمات والآيات فوراً.');
    }
  };

  const handleToggleMic = () => {
    if (isListening) {
      continuousActiveRef.current = false;
      if (restartTimerRef.current !== null) {
        window.clearTimeout(restartTimerRef.current);
      }
      recognitionRef.current?.stop();
      stopMicMeter();
      setIsListening(false);
      if (interimTranscript.trim()) {
        setFinalTranscript((prev) =>
          [prev.trim(), interimTranscript.trim()].filter(Boolean).join(' ')
        );
      }
      setInterimTranscript('');
      return;
    }
    continuousActiveRef.current = true;
    void startMicMeter();
    startRecognitionInstance();
  };

  // أزرار المساعدة والمحاكاة الفورية
  const handleSimulateNextWord = (withMistake = false) => {
    const nextIdx = liveProgress.revealedCount;
    if (nextIdx >= expectedWordsList.length) return;
    const correctWord = expectedWordsList[nextIdx];
    const spoken = withMistake ? 'خطأ' : correctWord;
    setFinalTranscript((prev) => [prev.trim(), spoken].filter(Boolean).join(' '));
  };

  const handleSimulateNextAyah = () => {
    const startIdx = liveProgress.revealedCount;
    if (startIdx >= expectedWordsList.length) return;
    let count = 0;
    for (const ay of targetAyahs) {
      const words = ay.text.trim().split(/\s+/).filter(Boolean);
      const endCount = count + words.length;
      if (endCount > startIdx) {
        const remainingInAyah = words.slice(Math.max(0, startIdx - count));
        if (remainingInAyah.length > 0) {
          setFinalTranscript((prev) =>
            [prev.trim(), remainingInAyah.join(' ')].filter(Boolean).join(' ')
          );
        }
        return;
      }
      count = endCount;
    }
  };

  // كشف أو إخفاء آية محددة عند الضغط على رمز رقمها في الصفحة دون إفساد التسلسل الصوتي
  const handleAyahMarkerClick = (surahNumber: number, ayahNumber: number) => {
    const key = `${surahNumber}_${ayahNumber}`;
    setRevealedHints((prev) => {
      const next = new Set(prev);
      if (next.has(key)) {
        next.delete(key);
        setActiveHintToast(`تم إخفاء الآية ${toArabicIndic(ayahNumber)} مجدداً للاختبار`);
      } else {
        next.add(key);
        const target = ayahWordBounds.find((b) => b.numberInSurah === ayahNumber);
        const preview = target ? `«${target.words.slice(0, 3).join(' ')}...»` : '';
        setActiveHintToast(`تم كشف الآية ${toArabicIndic(ayahNumber)} ${preview}`.trim());
      }
      return next;
    });
    setTimeout(() => setActiveHintToast(null), 3200);
  };

  const handleReset = () => {
    continuousActiveRef.current = false;
    if (restartTimerRef.current !== null) {
      window.clearTimeout(restartTimerRef.current);
    }
    recognitionRef.current?.stop();
    stopMicMeter();
    setIsListening(false);
    setFinalTranscript('');
    setInterimTranscript('');
    setRevealedHints(new Set());
    setSummary(null);
    setMicNote(null);
  };

  const handleEvaluate = () => {
    if (!combinedTranscript.trim() || targetAyahs.length === 0) return;
    setSummary(compareRecitationSession(targetAyahs, combinedTranscript));
  };

  const handlePrevPage = () => {
    if (selectedPage > 1) {
      setSelectedPage((p) => p - 1);
      handleReset();
    }
  };

  const handleNextPage = () => {
    if (selectedPage < 604) {
      setSelectedPage((p) => p + 1);
      handleReset();
    }
  };

  const filteredSurahs = useMemo(() => {
    const q = surahSearch.trim();
    if (!q) return FULL_SURAH_DIRECTORY;
    return FULL_SURAH_DIRECTORY.filter(
      (s) => s.nameAr.includes(q) || String(s.number) === q
    );
  }, [surahSearch]);

  // حساب مؤشر الكلمات المتتابع لصفحة الـ ١٥ سطراً
  let madinahRunningWordIndex = 0;

  return (
    <div
      className="flex-1 flex flex-col h-full overflow-hidden bg-slate-950 text-slate-100"
      data-theme-accent={palette.accent}
    >
      {/* الشريط العلوي الأنيق للتسميع (سورة، صفحة، نطاق، تبديل العرض) */}
      <div className="px-3 py-2 bg-slate-900 border-b border-slate-800 space-y-1.5 shrink-0">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-1.5">
            {targetMode === 'page' && (
              <>
                <button
                  type="button"
                  onClick={handleNextPage}
                  disabled={selectedPage >= 604}
                  title="الصفحة التالية"
                  className="p-1 rounded-lg bg-slate-800 text-slate-300 hover:text-white disabled:opacity-30"
                >
                  <ChevronRight className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  onClick={handlePrevPage}
                  disabled={selectedPage <= 1}
                  title="الصفحة السابقة"
                  className="p-1 rounded-lg bg-slate-800 text-slate-300 hover:text-white disabled:opacity-30"
                >
                  <ChevronLeft className="w-4 h-4" />
                </button>
              </>
            )}

            <button
              type="button"
              onClick={() => setShowSurahModal(true)}
              className="px-2.5 py-1 rounded-lg bg-emerald-950/60 border border-emerald-500/40 text-emerald-300 text-xs font-bold flex items-center gap-1.5 hover:bg-emerald-900/60"
            >
              <span>سورة {currentPrimarySurah}</span>
              <span className="text-[10px] text-emerald-400 font-normal">
                {targetMode === 'page'
                  ? `· صـ ${toArabicIndic(selectedPage)}`
                  : targetMode === 'range'
                  ? `· ${toArabicIndic(startAyah)}–${toArabicIndic(endAyah)}`
                  : `· كاملة`}
              </span>
              <ChevronRight className="w-3 h-3 rotate-90 opacity-70" />
            </button>
          </div>

          {/* أزرار التبديل والتحكم */}
          <div className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={() => setHideText((v) => !v)}
              className={`px-2 py-1 rounded-lg text-[11px] font-semibold flex items-center gap-1 border transition ${
                hideText
                  ? 'bg-slate-800 text-slate-300 border-slate-700 hover:text-white'
                  : 'bg-emerald-600/20 text-emerald-300 border-emerald-500/40'
              }`}
              title={hideText ? 'إظهار الآيات للمراجعة' : 'إخفاء الآيات للاختبار'}
            >
              {hideText ? <Eye className="w-3.5 h-3.5" /> : <EyeOff className="w-3.5 h-3.5" />}
              <span>{hideText ? 'إظهار' : 'إخفاء'}</span>
            </button>

            <button
              type="button"
              onClick={() => setViewMode((m) => (m === 'mushaf' ? 'detailed' : 'mushaf'))}
              className={`px-2 py-1 rounded-lg text-[11px] font-semibold flex items-center gap-1 transition ${
                viewMode === 'mushaf'
                  ? 'bg-amber-500/20 text-amber-300 border border-amber-500/40'
                  : 'bg-slate-800 text-slate-300 hover:text-white'
              }`}
              title="التبديل بين مصحف التسميع الغيبي ولوحة التحليل"
            >
              {viewMode === 'mushaf' ? (
                <>
                  <BookOpen className="w-3.5 h-3.5 text-amber-400" />
                  <span>المصحف</span>
                </>
              ) : (
                <>
                  <ListFilter className="w-3.5 h-3.5 text-emerald-400" />
                  <span>تحليل</span>
                </>
              )}
            </button>

            <button
              type="button"
              onClick={handleReset}
              title="إعادة التسميع من البداية"
              className="p-1.5 rounded-lg bg-slate-800 text-slate-300 hover:text-white"
            >
              <RefreshCw className="w-3.5 h-3.5" />
            </button>
          </div>
        </div>

        {/* شريط تحديد نوع النطاق: صفحة من المصحف / سورة كاملة / من آية إلى آية */}
        <div className="flex items-center justify-between gap-2 text-[11px]">
          <div className="flex items-center gap-1 bg-slate-950/80 p-0.5 rounded-lg border border-slate-800">
            {(
              [
                { id: 'page', label: 'صفحة' },
                { id: 'surah', label: 'سورة كاملة' },
                { id: 'range', label: 'تحديد الآيات' },
              ] as Array<{ id: TargetMode; label: string }>
            ).map((opt) => (
              <button
                key={opt.id}
                type="button"
                onClick={() => {
                  setTargetMode(opt.id);
                  if (opt.id === 'surah') {
                    setStartAyah(1);
                    setEndAyah(selectedSurahEntry.ayahCount);
                  }
                  handleReset();
                }}
                className={`px-2 py-1 rounded-md font-semibold transition ${
                  targetMode === opt.id
                    ? 'bg-emerald-600 text-white shadow-sm'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                {opt.label}
              </button>
            ))}
          </div>

          {targetMode !== 'page' && (
            <div className="flex items-center gap-1.5">
              <label className="flex items-center gap-1 text-slate-400">
                <span>من</span>
                <select
                  value={startAyah}
                  onChange={(e) => {
                    const nextStart = Number(e.target.value);
                    const nextEnd = Math.max(nextStart, endAyah);
                    setStartAyah(nextStart);
                    setEndAyah(nextEnd);
                    setTargetMode(
                      nextStart === 1 && nextEnd === selectedSurahEntry.ayahCount
                        ? 'surah'
                        : 'range'
                    );
                    handleReset();
                  }}
                  className="bg-slate-800 text-emerald-300 border border-slate-700 rounded-md px-1.5 py-0.5 text-[11px] font-bold"
                >
                  {Array.from({ length: selectedSurahEntry.ayahCount }, (_, idx) => idx + 1).map(
                    (num) => (
                      <option key={num} value={num}>
                        {toArabicIndic(num)}
                      </option>
                    )
                  )}
                </select>
              </label>

              <label className="flex items-center gap-1 text-slate-400">
                <span>إلى</span>
                <select
                  value={endAyah}
                  onChange={(e) => {
                    const nextEnd = Number(e.target.value);
                    setEndAyah(nextEnd);
                    setTargetMode(
                      startAyah === 1 && nextEnd === selectedSurahEntry.ayahCount
                        ? 'surah'
                        : 'range'
                    );
                    handleReset();
                  }}
                  className="bg-slate-800 text-emerald-300 border border-slate-700 rounded-md px-1.5 py-0.5 text-[11px] font-bold"
                >
                  {Array.from(
                    { length: Math.max(1, selectedSurahEntry.ayahCount - startAyah + 1) },
                    (_, idx) => startAyah + idx
                  ).map((num) => (
                    <option key={num} value={num}>
                      {toArabicIndic(num)}
                    </option>
                  ))}
                </select>
              </label>
            </div>
          )}
        </div>
      </div>

      {/* تنبيه كشف آية سريع إذا وُجد */}
      {activeHintToast && (
        <div className="bg-amber-500/20 border-b border-amber-500/30 text-amber-300 px-3 py-1 text-center text-xs font-semibold flex items-center justify-center gap-1.5 animate-fadeIn">
          <Sparkles className="w-3.5 h-3.5" />
          <span>{activeHintToast}</span>
        </div>
      )}

      {/* مساحة العرض الرئيسية */}
      <div className="flex-1 overflow-y-auto px-2 py-2 flex flex-col items-center">
        {loadingPage ? (
          <div className="py-24 flex flex-col items-center justify-center gap-2 text-xs text-emerald-400">
            <Loader2 className="w-7 h-7 animate-spin text-emerald-500" />
            <span>جاري تجهيز صفحة التسميع {toArabicIndic(selectedPage)}...</span>
          </div>
        ) : loadError ? (
          <div className="py-16 text-center text-xs text-red-400 px-4 space-y-2">
            <p>{loadError}</p>
            <button
              type="button"
              onClick={() => setSelectedPage(526)}
              className="px-3 py-1.5 bg-emerald-600 text-white rounded-lg text-xs"
            >
              العودة لسورة النجم (صفحة ٥٢٦)
            </button>
          </div>
        ) : viewMode === 'mushaf' ? (
          /* =======================================================================
             وضع صفحة المصحف الغيبي (مصحف الحفظ كـ تطبيق قيام تماماً)
             ======================================================================= */
          <div className="w-full max-w-[420px] mx-auto bg-[#FAF7EE] text-[#1D242B] dark:bg-[#131B1E] dark:text-[#EAE6D9] rounded-2xl border-2 border-[#C9A243]/60 shadow-xl overflow-hidden flex flex-col my-1 transition-colors">
            {/* إطار الترويسة العلوية للمصحف: الجزء والصفحة/النطاق والسورة */}
            <div className="px-3 py-1.5 border-b border-[#C9A243]/30 bg-gradient-to-r from-[#C9A243]/15 via-transparent to-[#C9A243]/15 flex items-center justify-between text-[11px] font-amiri font-bold text-[#8F6B29] dark:text-[#E2C376]">
              <span>
                {targetMode === 'page'
                  ? `الجزء ${toArabicIndic(currentJuz)}`
                  : `${toArabicIndic(targetAyahs.length)} آية`}
              </span>
              <span className="text-[12px] bg-[#C9A243]/20 px-2 py-0.5 rounded-full border border-[#C9A243]/30">
                {targetMode === 'page'
                  ? `صفحة ${toArabicIndic(selectedPage)}`
                  : targetMode === 'range'
                  ? `الآيات ${toArabicIndic(startAyah)}–${toArabicIndic(endAyah)}`
                  : 'السورة كاملة'}
              </span>
              <span>سورة {currentPrimarySurah}</span>
            </div>

            {/* صفحة المصحف الـ ١٥ سطراً أو النص المقروء */}
            <div
              dir="rtl"
              className="p-3.5 font-quran select-none flex-1 flex flex-col justify-between min-h-[460px] text-[15px] leading-[2.15]"
            >
              {madinahLines && madinahLines.length > 0 ? (
                /* عرض الـ ١٥ سطراً لمصحف المدينة المنورة */
                <div className="space-y-[3px] flex flex-col justify-between h-full">
                  {madinahLines.map((line) => {
                    if (line.kind === 'surah-header') {
                      return (
                        <div
                          key={line.lineNumber}
                          className="my-1 rounded-xl border border-[#C9A243] bg-gradient-to-l from-[#C9A243]/25 via-[#0B4F44]/15 to-[#C9A243]/25 px-2.5 py-1 text-center shadow-sm"
                        >
                          <div className="flex items-center justify-between text-[11px] font-amiri font-bold text-[#8F6B29] dark:text-[#F3DF9D]">
                            <span className="text-amber-600 dark:text-amber-400">❁ ❁</span>
                            <span className="text-sm font-bold text-emerald-800 dark:text-emerald-300">
                              سُورَةُ {line.surahNameAr} ({toArabicIndic(line.ayahCount ?? 0)} آية)
                            </span>
                            <span className="text-amber-600 dark:text-amber-400">❁ ❁</span>
                          </div>
                        </div>
                      );
                    }

                    if (line.kind === 'bismillah') {
                      return (
                        <div
                          key={line.lineNumber}
                          className="text-center font-uthmani font-bold text-[16px] py-1 text-slate-800 dark:text-amber-100"
                        >
                          بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ
                        </div>
                      );
                    }

                    if (line.kind === 'empty' || !line.words) {
                      return <div key={line.lineNumber} className="h-4" />;
                    }

                    const isShortPage = selectedPage <= 2;

                    return (
                      <div
                        key={line.lineNumber}
                        className={`flex items-center w-full whitespace-nowrap leading-[2.1] ${
                          isShortPage ? 'justify-center gap-2' : 'justify-between gap-[2px]'
                        }`}
                      >
                        {line.words.map((w, wIdx) => {
                          const ayahKey = `${w.surahNumber}_${w.numberInSurah}`;
                          if (w.isEndMarker) {
                            // رمز رقم الآية: يظل ظاهراً دائماً كالمصحف تماماً!
                            const isAyahCompleted =
                              madinahRunningWordIndex > 0 &&
                              liveProgress.revealedCount >= madinahRunningWordIndex;
                            const isAyahHinted = revealedHints.has(ayahKey);

                            return (
                              <button
                                key={`${line.lineNumber}_${wIdx}`}
                                type="button"
                                onClick={() => handleAyahMarkerClick(w.surahNumber, w.numberInSurah)}
                                title={`الآية ${w.numberInSurah} - اضغط للكشف أو الإخفاء`}
                                className={`inline-flex items-center justify-center font-uthmani font-bold text-[13px] px-1 py-0.5 rounded-full transition-all cursor-pointer ${
                                  isAyahCompleted
                                    ? 'text-emerald-700 dark:text-emerald-300 bg-emerald-500/20 ring-1 ring-emerald-500/40 shadow-sm'
                                    : isAyahHinted
                                    ? 'text-amber-600 dark:text-amber-300 bg-amber-500/20 ring-1 ring-amber-500/40'
                                    : 'text-[#8F6B29] dark:text-[#C9A243] bg-black/5 dark:bg-white/5 hover:bg-[#C9A243]/20 ring-1 ring-[#C9A243]/30'
                                }`}
                              >
                                {'\uFD3F'}
                                {toArabicIndic(w.numberInSurah)}
                                {'\uFD3E'}
                              </button>
                            );
                          }

                          // كلمة من كلمات الآية
                          const thisWordIndex = madinahRunningWordIndex++;
                          const isRevealed =
                            thisWordIndex < liveProgress.revealedCount ||
                            revealedHints.has(ayahKey) ||
                            !hideText;
                          const isActiveWord =
                            thisWordIndex === liveProgress.revealedCount - 1 && isListening;
                          const isNextTarget =
                            thisWordIndex === liveProgress.revealedCount && isListening;

                          const liveToken =
                            thisWordIndex < liveProgress.liveWords.length
                              ? liveProgress.liveWords[thisWordIndex]
                              : null;
                          const isMismatched = liveToken?.status === 'MISMATCHED';

                          return (
                            <span
                              key={`${line.lineNumber}_${wIdx}`}
                              className="relative inline-block transition-opacity duration-200"
                            >
                              {isRevealed ? (
                                <span
                                  className={`px-[1px] rounded ${
                                    isMismatched
                                      ? 'bg-red-100 dark:bg-red-950/70 text-red-600 dark:text-red-400 font-bold border-b border-red-500'
                                      : 'text-slate-900 dark:text-slate-100 font-medium'
                                  }`}
                                >
                                  {w.text}
                                  {isActiveWord && (
                                    <span
                                      className="inline-block w-1.5 h-3.5 bg-emerald-500 mx-0.5 rounded-sm animate-pulse align-middle"
                                      title="موضع التلاوة الحالي"
                                    />
                                  )}
                                </span>
                              ) : (
                                /* الكلمة غير المقروءة تظل مخفية تماماً ولكنها تحتفظ بحجمها الطبيعي لضبط مواقع أرقام الآيات! */
                                <span
                                  className={`select-none pointer-events-none px-[1px] ${
                                    isNextTarget
                                      ? 'opacity-25 border-b border-dashed border-emerald-500 text-emerald-600'
                                      : 'opacity-0'
                                  }`}
                                  aria-hidden="true"
                                >
                                  {w.text}
                                </span>
                              )}
                            </span>
                          );
                        })}
                      </div>
                    );
                  })}
                </div>
              ) : (
                /* وضع السورة الكاملة أو نطاق الآيات المحدد */
                <div className="space-y-2">
                  {targetMode !== 'page' && (
                    <div className="rounded-xl border border-[#C9A243] bg-gradient-to-l from-[#C9A243]/20 via-[#0B4F44]/10 to-[#C9A243]/20 px-2.5 py-1 text-center text-xs font-amiri font-bold text-emerald-800 dark:text-emerald-300">
                      ❁ سُورَةُ {selectedSurahEntry.nameAr} ·{' '}
                      {targetMode === 'range'
                        ? `من الآية ${toArabicIndic(startAyah)} إلى ${toArabicIndic(endAyah)}`
                        : `كاملة (${toArabicIndic(targetAyahs.length)} آية)`}{' '}
                      ❁
                    </div>
                  )}
                  <div className="leading-[2.35] text-justify space-y-1">
                    {targetAyahs.map((ayah) => {
                      const bound = ayahWordBounds.find((b) => b.numberInSurah === ayah.numberInSurah);
                      const words = ayah.text.trim().split(/\s+/).filter(Boolean);
                      const ayahKey = `${selectedSurahNum}_${ayah.numberInSurah}`;
                      const isAyahCompleted = Boolean(
                        bound && liveProgress.revealedCount >= bound.end
                      );
                      const isAyahHinted = revealedHints.has(ayahKey);

                      return (
                        <span key={`${ayah.surahName}_${ayah.numberInSurah}`} className="inline">
                          {words.map((word, wordIdx) => {
                            const currentAbsIdx = (bound?.start ?? 0) + wordIdx;
                            const isRevealed =
                              currentAbsIdx < liveProgress.revealedCount ||
                              isAyahHinted ||
                              !hideText;
                            const isActive =
                              currentAbsIdx === liveProgress.revealedCount - 1 && isListening;

                            return isRevealed ? (
                              <span
                                key={wordIdx}
                                className="text-slate-900 dark:text-slate-100 font-medium px-0.5"
                              >
                                {word}
                                {isActive && (
                                  <span className="inline-block w-1.5 h-3.5 bg-emerald-500 mx-0.5 rounded-sm animate-pulse align-middle" />
                                )}
                                {' '}
                              </span>
                            ) : (
                              <span
                                key={wordIdx}
                                className="opacity-0 select-none pointer-events-none px-0.5"
                                aria-hidden="true"
                              >
                                {word}{' '}
                              </span>
                            );
                          })}

                          {/* رقم الآية ظاهر دائماً */}
                          <button
                            type="button"
                            onClick={() => handleAyahMarkerClick(selectedSurahNum, ayah.numberInSurah)}
                            className={`inline-flex items-center justify-center font-uthmani font-bold text-xs px-1 py-0.5 mx-0.5 rounded-full transition ${
                              isAyahCompleted
                                ? 'text-emerald-700 dark:text-emerald-300 bg-emerald-500/20'
                                : isAyahHinted
                                ? 'text-amber-600 dark:text-amber-300 bg-amber-500/20'
                                : 'text-[#8F6B29] dark:text-[#C9A243] bg-black/5 dark:bg-white/5 hover:bg-amber-500/20'
                            }`}
                          >
                            {'\uFD3F'}
                            {toArabicIndic(ayah.numberInSurah)}
                            {'\uFD3E'}
                          </button>
                          {' '}
                        </span>
                      );
                    })}
                  </div>
                </div>
              )}
            </div>

            {/* شريط الإحصائية في أسفل الصفحة */}
            <div className="px-3 py-1.5 border-t border-[#C9A243]/30 bg-[#C9A243]/10 flex items-center justify-between text-[11px] font-bold text-[#8F6B29] dark:text-[#E2C376]">
              <div className="flex items-center gap-1.5">
                <span>تم تسميع:</span>
                <span className="text-emerald-700 dark:text-emerald-400 font-bold tabular-nums">
                  {toArabicIndic(liveProgress.revealedCount)} / {toArabicIndic(liveProgress.totalExpectedWords)} كلمة
                </span>
              </div>
              {liveProgress.errorCount > 0 && (
                <div className="text-red-600 dark:text-red-400 font-semibold">
                  {toArabicIndic(liveProgress.errorCount)} أخطاء
                </div>
              )}
              {liveProgress.isCompleted && (
                <div className="text-emerald-600 dark:text-emerald-400 font-bold flex items-center gap-1">
                  <Check className="w-3.5 h-3.5" />
                  <span>اكتملت الصفحة</span>
                </div>
              )}
            </div>
          </div>
        ) : (
          /* =======================================================================
             الوضع التحليلي التفصيلي (TarteelView الإحصائي والمقارنة الكاملة)
             ======================================================================= */
          <div className="w-full max-w-[420px] mx-auto space-y-3">
            <div className="rounded-xl p-3 bg-slate-900 border border-slate-800 space-y-2">
              <div className="flex items-center justify-between text-xs font-bold text-emerald-400">
                <span>المقارنة المباشرة كلمة بكلمة</span>
                <span className="tabular-nums">
                  {liveProgress.revealedCount} / {liveProgress.totalExpectedWords} كلمة
                </span>
              </div>

              {liveProgress.liveWords.length === 0 ? (
                <p className="text-xs text-slate-400 leading-relaxed">
                  الصفحة مخفية — ابدأ التلاوة بالصوت أو الكتابة، وسيظهر تقييم الكلمات ومقارنة الأخطاء هنا لحظياً.
                </p>
              ) : (
                <p dir="rtl" className="font-quran text-[16px] leading-[2.2] text-justify">
                  {liveProgress.liveWords.map((w, idx) => (
                    <span key={w.index}>
                      {idx > 0 && ' '}
                      {w.status === 'MATCHED' ? (
                        <span className="px-1 rounded bg-emerald-500/20 text-emerald-300 font-semibold">
                          {w.expectedWord}
                        </span>
                      ) : w.status === 'MISMATCHED' ? (
                        <span className="inline-flex items-baseline gap-1 px-1.5 rounded bg-red-950/60 border border-red-500/50">
                          <span className="line-through text-red-400 text-[14px]">
                            {w.spokenWord}
                          </span>
                          <span className="font-bold text-emerald-300 text-[15px]">
                            (الصواب: {w.expectedWord})
                          </span>
                        </span>
                      ) : w.status === 'MISSING' ? (
                        <span className="px-1.5 rounded bg-red-950/50 border border-red-500/40 text-red-300 font-bold text-[14px]">
                          [ناقص: {w.expectedWord}]
                        </span>
                      ) : (
                        <span className="px-1 rounded bg-red-950/30 border border-red-500/30 text-red-400 line-through text-[14px]">
                          [زائد: {w.spokenWord}]
                        </span>
                      )}
                    </span>
                  ))}
                </p>
              )}
            </div>

            {/* ملخص التقييم إذا طُلب */}
            {summary && (
              <div className="rounded-xl p-3 bg-emerald-950/40 border border-emerald-500/30 space-y-2">
                <div className="flex items-center justify-between text-xs font-bold">
                  <span className="text-emerald-300 flex items-center gap-1.5">
                    <CheckCircle2 className="w-4 h-4 text-emerald-400" />
                    <span>ملخص جلسة التسميع</span>
                  </span>
                  <span className="text-emerald-400 font-bold tabular-nums">
                    التطابق: {summary.accuracyPercent}%
                  </span>
                </div>
                <p className="text-xs text-slate-300">
                  صحيح: {summary.matchedWords} من {summary.totalExpectedWords} · غير مطابق:{' '}
                  {summary.mismatchedWords} · ناقص: {summary.missingWords}
                </p>
              </div>
            )}
          </div>
        )}
      </div>

      {/* لوحة التحكم السفلية العائمة للتسميع الصوتي */}
      <div className="p-3 bg-slate-900 border-t border-slate-800 space-y-2 shrink-0">
        {/* شريط الإدخال ومستوى الصوت وملاحظة الميكروفون */}
        {isListening && (
          <div className="space-y-1">
            <div className="flex items-center justify-between text-[11px] text-emerald-400">
              <span className="flex items-center gap-1.5">
                <span className="w-2 h-2 rounded-full bg-red-500 animate-ping" />
                <span>جاري الاستماع لتلاوتك العطرة...</span>
              </span>
              <span className="tabular-nums">{micLevel}%</span>
            </div>
            <div className="w-full h-1.5 rounded-full bg-slate-800 overflow-hidden">
              <div
                className="h-full bg-gradient-to-r from-emerald-500 via-teal-400 to-amber-400 transition-all duration-75"
                style={{ width: `${Math.max(12, micLevel)}%` }}
              />
            </div>
          </div>
        )}

        {micNote && (
          <p className="text-[11px] text-amber-300/90 text-center leading-4 bg-amber-500/10 py-1 px-2 rounded-lg border border-amber-500/20">
            {micNote}
          </p>
        )}

        {/* خانة الكتابة اليدوية (مخفية اختيارياً) */}
        {showTypingBox && (
          <div className="space-y-1">
            <textarea
              rows={2}
              value={combinedTranscript}
              onChange={(e) => {
                setInterimTranscript('');
                setFinalTranscript(e.target.value);
              }}
              placeholder="اكتب التلاوة هنا كلمة بكلمة لمقارنتها فوراً مع الآيات..."
              className="w-full rounded-xl border border-slate-700 bg-slate-950 p-2 text-xs text-slate-100 placeholder-slate-500 focus:outline-none focus:ring-1 focus:ring-emerald-500"
            />
          </div>
        )}

        {/* أزرار التجربة السريعة والمحاكاة في نافذة المعاينة */}
        <div className="grid grid-cols-4 gap-1.5 text-[11px]">
          <button
            type="button"
            onClick={() => handleSimulateNextWord(false)}
            disabled={liveProgress.revealedCount >= expectedWordsList.length}
            className="py-1 px-1.5 rounded-lg bg-slate-800 text-slate-200 hover:bg-slate-700 border border-slate-700 flex items-center justify-center gap-1 disabled:opacity-40"
            title="نطق الكلمة التالية"
          >
            <Volume2 className="w-3 h-3 text-emerald-400 shrink-0" />
            <span className="truncate">نطق كلمة</span>
          </button>

          <button
            type="button"
            onClick={handleSimulateNextAyah}
            disabled={liveProgress.revealedCount >= expectedWordsList.length}
            className="py-1 px-1.5 rounded-lg bg-slate-800 text-slate-200 hover:bg-slate-700 border border-slate-700 flex items-center justify-center gap-1 disabled:opacity-40"
            title="نطق آية كاملة"
          >
            <Sparkles className="w-3 h-3 text-amber-400 shrink-0" />
            <span className="truncate">نطق آية</span>
          </button>

          <button
            type="button"
            onClick={() => handleSimulateNextWord(true)}
            disabled={liveProgress.revealedCount >= expectedWordsList.length}
            className="py-1 px-1.5 rounded-lg bg-red-950/40 text-red-300 hover:bg-red-900/40 border border-red-500/30 flex items-center justify-center gap-1 disabled:opacity-40"
            title="تجربة خطأ لمشاهدة التلوين بالأحمر والتصحيح"
          >
            <AlertCircle className="w-3 h-3 text-red-400 shrink-0" />
            <span className="truncate">تجربة خطأ</span>
          </button>

          <button
            type="button"
            onClick={() => setShowTypingBox((b) => !b)}
            className={`py-1 px-1.5 rounded-lg border text-center transition truncate ${
              showTypingBox
                ? 'bg-emerald-600/20 text-emerald-300 border-emerald-500'
                : 'bg-slate-800 text-slate-300 border-slate-700'
            }`}
          >
            {showTypingBox ? 'إخفاء الكتابة' : 'كتابة نص'}
          </button>
        </div>

        {/* الزر الرئيسي الأوسط للميكروفون والتسميع */}
        <div className="flex items-center justify-center gap-3 pt-1">
          <button
            type="button"
            onClick={handleSimulateNextAyah}
            className="px-3 py-2 rounded-xl bg-slate-800 hover:bg-slate-750 text-slate-300 hover:text-white text-xs font-semibold flex items-center gap-1.5 border border-slate-700"
            title="كشف آية تالية كمساعدة"
          >
            <HelpCircle className="w-4 h-4 text-amber-400" />
            <span>كشف آية</span>
          </button>

          {/* زر الميكروفون الدائري المميز */}
          <button
            type="button"
            onClick={handleToggleMic}
            className={`px-5 py-2.5 rounded-full font-bold text-xs flex items-center gap-2 shadow-lg transition-all transform active:scale-95 ${
              isListening
                ? 'bg-gradient-to-r from-red-600 to-rose-600 text-white ring-4 ring-red-500/30 animate-pulse'
                : 'bg-gradient-to-r from-emerald-600 via-teal-600 to-emerald-700 text-white hover:brightness-110 shadow-emerald-950/50'
            }`}
          >
            {isListening ? (
              <>
                <MicOff className="w-4 h-4" />
                <span>إيقاف التسميع</span>
              </>
            ) : (
              <>
                <Mic className="w-4 h-4" />
                <span>ابدأ التسميع بالصوت</span>
              </>
            )}
          </button>

          <button
            type="button"
            onClick={handleEvaluate}
            disabled={!combinedTranscript.trim()}
            className="px-3 py-2 rounded-xl bg-slate-800 hover:bg-slate-750 text-slate-300 hover:text-white text-xs font-semibold flex items-center gap-1.5 border border-slate-700 disabled:opacity-40"
            title="عرض التقييم النهائي"
          >
            <Award className="w-4 h-4 text-emerald-400" />
            <span>تقييم</span>
          </button>
        </div>
      </div>

      {/* نافذة اختيار السورة أو الصفحة */}
      {showSurahModal && (
        <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-sm flex items-center justify-center p-3 animate-fadeIn">
          <div className="w-full max-w-sm bg-slate-900 border border-slate-800 rounded-2xl p-4 space-y-3 max-h-[85vh] flex flex-col">
            <div className="flex items-center justify-between pb-2 border-b border-slate-800">
              <h3 className="text-sm font-bold text-emerald-400">
                اختر السورة أو الصفحة للتسميع
              </h3>
              <button
                type="button"
                onClick={() => setShowSurahModal(false)}
                className="text-xs text-slate-400 hover:text-white px-2 py-1"
              >
                ✕
              </button>
            </div>

            {/* زر سريع لتجربة سورة النجم (صفحة ٥٢٦ كما بالصورة) */}
            <button
              type="button"
              onClick={() => {
                setSelectedPage(526);
                setSelectedSurahNum(53);
                setStartAyah(1);
                setEndAyah(62);
                setTargetMode('page');
                setShowSurahModal(false);
                handleReset();
              }}
              className="w-full p-2.5 rounded-xl bg-gradient-to-l from-amber-500/20 via-emerald-500/20 to-teal-500/20 border border-amber-500/40 text-right flex items-center justify-between"
            >
              <div>
                <div className="text-xs font-bold text-amber-300">
                  سورة النجم (صفحة ٥٢٦) — كما في الصورة المرفقة
                </div>
                <div className="text-[10px] text-slate-400">
                  تسميع غيبي بصفحة المصحف المخفية مع بقاء أرقام الآيات
                </div>
              </div>
              <Sparkles className="w-4 h-4 text-amber-400 shrink-0" />
            </button>

            {/* حقل البحث */}
            <div className="relative">
              <Search className="w-3.5 h-3.5 absolute right-2.5 top-2.5 text-slate-400" />
              <input
                type="text"
                value={surahSearch}
                onChange={(e) => setSurahSearch(e.target.value)}
                placeholder="ابحث باسم السورة أو رقمها (١-١١٤)..."
                className="w-full pr-8 pl-3 py-2 text-xs rounded-xl bg-slate-950 border border-slate-800 text-slate-100 placeholder-slate-500 focus:outline-none focus:ring-1 focus:ring-emerald-500"
              />
            </div>

            {/* قائمة السور مع رقم الصفحة */}
            <div className="flex-1 overflow-y-auto space-y-1 divide-y divide-slate-800/40">
              {filteredSurahs.map((s) => (
                <button
                  key={s.number}
                  type="button"
                  onClick={() => {
                    setSelectedPage(s.startPage);
                    setSelectedSurahNum(s.number);
                    setStartAyah(1);
                    setEndAyah(s.ayahCount);
                    if (targetMode === 'range') {
                      setTargetMode('surah');
                    }
                    setShowSurahModal(false);
                    handleReset();
                  }}
                  className={`w-full p-2 text-right rounded-lg flex items-center justify-between text-xs transition ${
                    selectedSurahNum === s.number
                      ? 'bg-emerald-600/20 text-emerald-300 font-bold'
                      : 'hover:bg-slate-800 text-slate-200'
                  }`}
                >
                  <div className="flex items-center gap-2">
                    <span className="w-6 text-center text-slate-400 text-[11px] tabular-nums">
                      {toArabicIndic(s.number)}
                    </span>
                    <span>سورة {s.nameAr}</span>
                    <span className="text-[10px] text-slate-400">({toArabicIndic(s.ayahCount)} آية)</span>
                  </div>
                  <span className="text-[11px] text-amber-400/80 font-mono">
                    صـ {toArabicIndic(s.startPage)}
                  </span>
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
