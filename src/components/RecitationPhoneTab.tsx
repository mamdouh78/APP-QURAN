import { useEffect, useMemo, useRef, useState } from 'react';
import {
  CheckCircle2,
  Eye,
  EyeOff,
  Loader2,
  Mic,
  MicOff,
  RefreshCw,
  Search,
  Volume2,
} from 'lucide-react';
import {
  fetchPageAyahs,
  fetchSurahAyahs,
  FULL_SURAH_DIRECTORY,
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

type TargetMode = 'surah' | 'range' | 'page';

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

export function RecitationPhoneTab({ surahs, downloadedMushafPages, palette }: Props) {
  const [targetMode, setTargetMode] = useState<TargetMode>('surah');
  const [surahSearch, setSurahSearch] = useState('');
  const [selectedSurahNum, setSelectedSurahNum] = useState<number>(112);
  const [startAyah, setStartAyah] = useState<number>(1);
  const [endAyah, setEndAyah] = useState<number>(4);
  const [selectedPage, setSelectedPage] = useState<number>(604);
  const [hideText, setHideText] = useState<boolean>(true);
  const [finalTranscript, setFinalTranscript] = useState<string>('');
  const [interimTranscript, setInterimTranscript] = useState<string>('');
  const [isListening, setIsListening] = useState<boolean>(false);
  const [micNote, setMicNote] = useState<string | null>(null);
  const [summary, setSummary] = useState<RecitationSessionSummary | null>(null);

  const [loadedSurahAyahs, setLoadedSurahAyahs] = useState<Record<number, AyahItem[]>>(() => {
    const map: Record<number, AyahItem[]> = {};
    for (const s of surahs) {
      map[s.number] = s.ayahs;
    }
    return map;
  });
  const [loadedPageAyahs, setLoadedPageAyahs] = useState<
    Record<number, Array<{ surahName: string; numberInSurah: number; text: string }>>
  >({});
  const [loadingSurah, setLoadingSurah] = useState(false);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [micLevel, setMicLevel] = useState(0);

  const recognitionRef = useRef<SpeechRecognitionLike | null>(null);
  const continuousActiveRef = useRef(false);
  const restartTimerRef = useRef<number | null>(null);
  const micStreamRef = useRef<MediaStream | null>(null);
  const audioCtxRef = useRef<AudioContext | null>(null);
  const meterFrameRef = useRef<number | null>(null);
  const loadedSurahRef = useRef(loadedSurahAyahs);
  const loadedPageRef = useRef(loadedPageAyahs);
  const targetAyahsRef = useRef<Array<{ surahName: string; numberInSurah: number; text: string }>>([]);
  const revealedCountRef = useRef(0);
  loadedSurahRef.current = loadedSurahAyahs;
  loadedPageRef.current = loadedPageAyahs;

  const filteredDirectory = useMemo(() => {
    const q = surahSearch.trim();
    if (!q) return FULL_SURAH_DIRECTORY;
    return FULL_SURAH_DIRECTORY.filter(
      (s) => s.nameAr.includes(q) || String(s.number) === q
    );
  }, [surahSearch]);

  const selectedSurahEntry = useMemo(
    () =>
      FULL_SURAH_DIRECTORY.find((s) => s.number === selectedSurahNum) ??
      FULL_SURAH_DIRECTORY[111],
    [selectedSurahNum]
  );

  // تحميل آيات أي سورة أو أي صفحة (١–٦٠٤) للتسميع
  useEffect(() => {
    let cancelled = false;

    if (targetMode === 'page') {
      const downloaded = downloadedMushafPages[selectedPage];
      if (downloaded && downloaded.ayahs.length > 0) {
        setLoadError(null);
        setLoadingSurah(false);
        return;
      }
      if (loadedPageRef.current[selectedPage]?.length) {
        setLoadError(null);
        setLoadingSurah(false);
        return;
      }
      setLoadingSurah(true);
      setLoadError(null);
      void fetchPageAyahs(selectedPage, downloadedMushafPages)
        .then((items) => {
          if (cancelled) return;
          setLoadedPageAyahs((prev) => ({
            ...prev,
            [selectedPage]: items.map((a) => ({
              surahName: a.surahNameAr,
              numberInSurah: a.numberInSurah,
              text: a.textUthmani,
            })),
          }));
        })
        .catch(() => {
          if (!cancelled) {
            setLoadError('تعذر جلب آيات هذه الصفحة الآن، تأكد من الاتصال بالإنترنت.');
          }
        })
        .finally(() => {
          if (!cancelled) setLoadingSurah(false);
        });
      return () => {
        cancelled = true;
      };
    }

    const existing = loadedSurahRef.current[selectedSurahNum];
    if (existing && existing.length > 0 && Object.keys(downloadedMushafPages).length === 0) {
      setLoadError(null);
      setLoadingSurah(false);
      return;
    }

    setLoadingSurah(true);
    setLoadError(null);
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
      })
      .catch(() => {
        if (!cancelled) {
          setLoadError('تعذر جلب آيات هذه السورة الآن، تأكد من الاتصال أو نزّل المصحف الكامل.');
        }
      })
      .finally(() => {
        if (!cancelled) setLoadingSurah(false);
      });

    return () => {
      cancelled = true;
    };
  }, [selectedSurahNum, selectedPage, targetMode, downloadedMushafPages]);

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

  const targetAyahs = useMemo(() => {
    if (targetMode === 'page') {
      const downloadedPage = downloadedMushafPages[selectedPage];
      if (downloadedPage && downloadedPage.ayahs.length > 0) {
        return downloadedPage.ayahs.map((a) => ({
          surahName: a.surahNameAr,
          numberInSurah: a.numberInSurah,
          text: a.textUthmani,
        }));
      }
      if (loadedPageAyahs[selectedPage]?.length) {
        return loadedPageAyahs[selectedPage];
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
    downloadedMushafPages,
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

  // مقارنة حية كلمة بكلمة أثناء التسميع
  const liveProgress = useMemo(
    () => compareLiveWordByWord(targetAyahs, combinedTranscript),
    [targetAyahs, combinedTranscript]
  );
  revealedCountRef.current = liveProgress.revealedCount;

  const expectedWordsList = useMemo(
    () =>
      targetAyahs.flatMap((a) =>
        a.text
          .trim()
          .split(/\s+/)
          .filter(Boolean)
      ),
    [targetAyahs]
  );

  const startMicMeter = async () => {
    try {
      if (!navigator.mediaDevices?.getUserMedia) return;
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      micStreamRef.current = stream;
      const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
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
      // ignore if preview iframe blocks getUserMedia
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
      setMicNote('متصفح المعاينة لا يدعم Web Speech؛ استخدم الكتابة الحية أو أزرار التسميع بالأسفل (وفي أندرويد يعمل الميكروفون الأصلي مباشرة).');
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
          ? 'تم تقييد إذن الميكروفون في نافذة المعاينة؛ استخدم الكتابة الحية أو أزرار الاختبار بالأسفل (وفي أندرويد يعمل الميكروفون مباشرة).'
          : 'تعذر تشغيل التعرف الصوتي في المتصفح؛ استخدم الكتابة الحية أو أزرار التسميع بالأسفل.'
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
      setMicNote('الميكروفون نشط الآن — اقرأ وسنكتب كل كلمة فور نطقها مع تلوين الأخطاء بالأحمر...');
    } catch {
      continuousActiveRef.current = false;
      setIsListening(false);
      stopMicMeter();
      setMicNote('اضغط داخل خانة الكتابة أو استخدم أزرار التسميع بالأسفل للتجربة كلمة بكلمة.');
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
        setFinalTranscript((prev) => [prev.trim(), interimTranscript.trim()].filter(Boolean).join(' '));
      }
      setInterimTranscript('');
      return;
    }
    continuousActiveRef.current = true;
    void startMicMeter();
    startRecognitionInstance();
  };

  // أزرار مساعدة لتجربة التسميع كلمة بكلمة أو آية كاملة
  const handleSimulateNextWord = (withMistake: boolean) => {
    const nextIdx = liveProgress.revealedCount;
    if (nextIdx >= expectedWordsList.length) return;
    const correctWord = expectedWordsList[nextIdx];
    const spoken = withMistake ? 'كلمة' : correctWord;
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

  const handleEvaluate = () => {
    if (!combinedTranscript.trim() || targetAyahs.length === 0) return;
    setSummary(compareRecitationSession(targetAyahs, combinedTranscript));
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
    setSummary(null);
    setMicNote(null);
  };

  return (
    <div className="flex-1 overflow-y-auto px-3.5 py-3 space-y-3">
      {/* تحديد السورة أو النطاق */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5`}>
        <div className="flex items-center justify-between">
          <span className="text-xs font-bold">تسميع القرآن (١١٤ سورة)</span>
          <button
            type="button"
            onClick={() => setHideText((h) => !h)}
            className={`inline-flex items-center gap-1 text-[11px] font-medium ${palette.accent}`}
          >
            {hideText ? <Eye className="w-3.5 h-3.5" /> : <EyeOff className="w-3.5 h-3.5" />}
            <span>{hideText ? 'إظهار الآيات' : 'إخفاء الآيات'}</span>
          </button>
        </div>

        <div className="flex items-center gap-1.5">
          {(
            [
              { id: 'surah', label: 'سورة' },
              { id: 'range', label: 'نطاق آيات' },
              { id: 'page', label: 'صفحة' },
            ] as const
          ).map((mode) => (
            <button
              key={mode.id}
              type="button"
              onClick={() => {
                setTargetMode(mode.id);
                handleReset();
              }}
              className={`px-2.5 py-1 rounded-md text-[11px] font-medium ${
                targetMode === mode.id ? palette.chipActive : palette.chipIdle
              }`}
            >
              {mode.label}
            </button>
          ))}
        </div>

        {targetMode !== 'page' ? (
          <div className="space-y-2">
            <div className="relative">
              <Search className="w-3.5 h-3.5 absolute right-2.5 top-2 opacity-50" />
              <input
                type="text"
                value={surahSearch}
                onChange={(e) => setSurahSearch(e.target.value)}
                placeholder="ابحث باسم السورة أو رقمها (١-١١٤)..."
                className="w-full pr-8 pl-2 py-1.5 text-[11px] rounded-lg border border-black/15 bg-transparent focus:outline-none focus:ring-1 focus:ring-teal-600"
              />
            </div>

            <select
              aria-label="قائمة السور"
              value={selectedSurahNum}
              onChange={(e) => {
                const num = Number(e.target.value);
                const entry = FULL_SURAH_DIRECTORY.find((s) => s.number === num);
                setSelectedSurahNum(num);
                setStartAyah(1);
                setEndAyah(entry?.ayahCount ?? 7);
                setTargetMode('surah');
                handleReset();
              }}
              className="w-full px-2.5 py-2 rounded-lg border border-black/20 dark:border-white/20 bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 text-xs font-semibold"
            >
              {filteredDirectory.map((s) => (
                <option key={s.number} value={s.number} className="text-slate-900 bg-white">
                  {s.number}. سورة {s.nameAr} ({s.ayahCount} آية)
                </option>
              ))}
            </select>

            <div className="grid grid-cols-2 gap-2 text-[11px]">
              <label className="flex flex-col gap-1">
                <span className={palette.muted}>من الآية:</span>
                <select
                  value={startAyah}
                  onChange={(e) => {
                    const nextStart = Number(e.target.value) || 1;
                    const nextEnd = Math.max(nextStart, endAyah);
                    setStartAyah(nextStart);
                    setEndAyah(nextEnd);
                    setTargetMode(
                      nextStart === 1 && nextEnd === selectedSurahEntry.ayahCount ? 'surah' : 'range'
                    );
                    handleReset();
                  }}
                  className="w-full px-2 py-1.5 rounded-lg border border-black/20 dark:border-white/20 bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 text-xs font-semibold tabular-nums"
                >
                  {Array.from({ length: selectedSurahEntry.ayahCount }, (_, idx) => idx + 1).map(
                    (num) => (
                      <option key={num} value={num} className="text-slate-900 bg-white">
                        الآية {num}
                      </option>
                    )
                  )}
                </select>
              </label>

              <label className="flex flex-col gap-1">
                <span className={palette.muted}>إلى الآية:</span>
                <select
                  value={endAyah}
                  onChange={(e) => {
                    const nextEnd = Math.max(startAyah, Number(e.target.value) || startAyah);
                    setEndAyah(nextEnd);
                    setTargetMode(
                      startAyah === 1 && nextEnd === selectedSurahEntry.ayahCount ? 'surah' : 'range'
                    );
                    handleReset();
                  }}
                  className="w-full px-2 py-1.5 rounded-lg border border-black/20 dark:border-white/20 bg-white dark:bg-slate-900 text-slate-900 dark:text-slate-100 text-xs font-semibold tabular-nums"
                >
                  {Array.from(
                    { length: Math.max(1, selectedSurahEntry.ayahCount - startAyah + 1) },
                    (_, idx) => startAyah + idx
                  ).map((num) => (
                    <option key={num} value={num} className="text-slate-900 bg-white">
                      الآية {num}
                    </option>
                  ))}
                </select>
              </label>
            </div>
          </div>
        ) : (
          <div className="flex items-center gap-2 text-xs">
            <span>رقم الصفحة (١–٦٠٤):</span>
            <input
              type="number"
              min={1}
              max={604}
              value={selectedPage}
              onChange={(e) => {
                setSelectedPage(Math.min(604, Math.max(1, Number(e.target.value) || 1)));
                handleReset();
              }}
              className="w-20 px-2 py-1 rounded border border-black/15 bg-transparent text-center tabular-nums"
            />
          </div>
        )}

        {loadingSurah && (
          <div className="flex items-center gap-1.5 text-[11px] text-teal-700 dark:text-teal-400">
            <Loader2 className="w-3.5 h-3.5 animate-spin" />
            <span>جاري تحميل آيات سورة {selectedSurahEntry.nameAr}...</span>
          </div>
        )}
        {loadError && <p className="text-[11px] text-red-600">{loadError}</p>}
      </div>

      {/* إظهار الآيات فقط إذا ضغط المستخدم "إظهار الآيات" */}
      {!hideText && targetAyahs.length > 0 && (
        <div className={`rounded-xl p-3 border ${palette.card} space-y-1.5 max-h-40 overflow-y-auto`}>
          {targetAyahs.map((item) => (
            <p key={`${item.surahName}_${item.numberInSurah}`} className="font-quran text-base leading-relaxed">
              {item.text} <span className={`text-xs ${palette.accent}`}>﴿{item.numberInSurah}﴾</span>
            </p>
          ))}
        </div>
      )}

      {/* لوحة TarteelView التفاعلية كلمة بكلمة أثناء التسميع */}
      <div className={`rounded-xl p-3 border border-teal-700/40 ${palette.card} space-y-2`}>
        <div className="flex items-center justify-between text-xs font-bold">
          <span>
            TarteelView ·{' '}
            {targetMode === 'page' ? `صفحة ${selectedPage}` : selectedSurahEntry.nameAr}
          </span>
          <span className={`tabular-nums text-[11px] ${palette.accent}`}>
            {liveProgress.revealedCount} / {liveProgress.totalExpectedWords} كلمة
            {liveProgress.errorCount > 0 ? ` · أخطاء ${liveProgress.errorCount}` : ''}
          </span>
        </div>

        {liveProgress.liveWords.length === 0 ? (
          <p className={`text-[11px] leading-5 ${palette.muted}`}>
            النص مخفي تماماً — ابدأ التلاوة بالميكروفون أو الكتابة، وستُكتب كل كلمة هنا فور نطقها مع تلوين الأخطاء باللون الأحمر وتوضيح الصواب.
          </p>
        ) : (
          <p dir="rtl" className="font-quran text-[18px] leading-[2.25] text-justify">
            {liveProgress.liveWords.map((w, idx) => (
              <span key={w.index}>
                {idx > 0 && ' '}
                {w.status === 'MATCHED' ? (
                  <span className="px-1 rounded bg-emerald-100/80 text-emerald-800 font-semibold">
                    {w.expectedWord}
                  </span>
                ) : w.status === 'MISMATCHED' ? (
                  <span className="inline-flex items-baseline gap-1 px-1.5 rounded bg-red-100 border border-red-400">
                    <span className="line-through text-red-600 text-[15px]">{w.spokenWord}</span>
                    <span className="font-bold text-red-800 text-[16px]">
                      (الصواب: {w.expectedWord})
                    </span>
                  </span>
                ) : w.status === 'MISSING' ? (
                  <span className="px-1.5 rounded bg-red-100 border border-red-400 text-red-700 font-bold text-[15px]">
                    [ناقص: {w.expectedWord}]
                  </span>
                ) : (
                  <span className="px-1 rounded bg-red-50 border border-red-300 text-red-600 line-through text-[15px]">
                    [زائد: {w.spokenWord}]
                  </span>
                )}
              </span>
            ))}
          </p>
        )}
      </div>

      {/* الميكروفون وإدخال التلاوة المباشر */}
      <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5`}>
        <div className="flex items-center justify-between gap-2">
          <span className="text-xs font-bold">الميكروفون أو الكتابة المباشرة</span>
          <button
            type="button"
            onClick={handleToggleMic}
            className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-[11px] font-medium text-white ${
              isListening ? 'bg-red-600' : 'bg-teal-700'
            }`}
          >
            {isListening ? <MicOff className="w-3.5 h-3.5" /> : <Mic className="w-3.5 h-3.5" />}
            <span>{isListening ? 'إيقاف الاستماع' : 'ابدأ التسميع بالصوت'}</span>
          </button>
        </div>

        {isListening && (
          <div className="w-full h-1.5 rounded-full bg-slate-200 dark:bg-slate-800 overflow-hidden">
            <div
              className="h-full bg-emerald-600 transition-all duration-75"
              style={{ width: `${Math.max(10, micLevel)}%` }}
            />
          </div>
        )}

        {micNote && <p className={`text-[11px] leading-4 ${palette.muted}`}>{micNote}</p>}

        <textarea
          rows={2}
          value={combinedTranscript}
          onChange={(e) => {
            setInterimTranscript('');
            setFinalTranscript(e.target.value);
          }}
          placeholder="اتلُ بصوتك أو اكتب التلاوة هنا كلمة بكلمة..."
          className="w-full rounded-lg border border-black/15 bg-transparent p-2 text-xs leading-relaxed focus:outline-none focus:ring-1 focus:ring-teal-600"
        />

        {/* أزرار اختبار سريعة لكلمة صحيحة أو آية كاملة أو كلمة خاطئة لإظهار التصحيح الأحمر مباشرة */}
        <div className="grid grid-cols-3 gap-1.5 text-[11px]">
          <button
            type="button"
            onClick={() => handleSimulateNextWord(false)}
            disabled={expectedWordsList.length === 0 || liveProgress.revealedCount >= expectedWordsList.length}
            className={`py-1.5 px-1.5 rounded-lg inline-flex items-center justify-center gap-1 ${palette.chipIdle} disabled:opacity-40`}
          >
            <Volume2 className="w-3 h-3 shrink-0" />
            <span className="truncate">نطق كلمة</span>
          </button>
          <button
            type="button"
            onClick={handleSimulateNextAyah}
            disabled={expectedWordsList.length === 0 || liveProgress.revealedCount >= expectedWordsList.length}
            className={`py-1.5 px-1.5 rounded-lg inline-flex items-center justify-center gap-1 ${palette.chipIdle} disabled:opacity-40`}
          >
            <span className="truncate">نطق آية</span>
          </button>
          <button
            type="button"
            onClick={() => handleSimulateNextWord(true)}
            disabled={expectedWordsList.length === 0 || liveProgress.revealedCount >= expectedWordsList.length}
            className="py-1.5 px-1.5 rounded-lg bg-red-600/10 text-red-700 dark:text-red-400 border border-red-600/30 disabled:opacity-40 truncate"
          >
            تجربة خطأ
          </button>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={handleEvaluate}
            disabled={!combinedTranscript.trim()}
            className="flex-1 py-1.5 rounded-lg bg-teal-700 text-white text-xs font-medium hover:bg-teal-800 transition-colors disabled:opacity-40"
          >
            ملخص التسميع
          </button>
          <button
            type="button"
            onClick={handleReset}
            aria-label="إعادة"
            className={`px-2.5 py-1.5 rounded-lg text-xs ${palette.chipIdle}`}
          >
            <RefreshCw className="w-3.5 h-3.5" />
          </button>
        </div>
      </div>

      {/* نتيجة التقييم الشاملة */}
      {summary && (
        <div className="space-y-2.5 pb-2">
          <div className="rounded-xl p-3 bg-teal-700/10 border border-teal-700/30">
            <div className="flex items-center justify-between text-xs font-bold">
              <span>ملخص التسميع</span>
              <span className="text-teal-700 dark:text-teal-400 tabular-nums">
                التطابق {summary.accuracyPercent}%
              </span>
            </div>
            <div className={`text-[11px] mt-1 tabular-nums ${palette.muted}`}>
              صحيح: {summary.matchedWords}/{summary.totalExpectedWords} · أخطاء بالأحمر:{' '}
              {summary.mismatchedWords} · ناقص: {summary.missingWords}
            </div>
          </div>

          {summary.ayahResults.map((res) => (
            <div
              key={`${res.surahNameAr}_${res.ayahNumber}`}
              className={`rounded-xl p-3 border ${palette.card} space-y-2`}
            >
              <div className="flex items-center justify-between text-[11px]">
                <span className="font-semibold">
                  سورة {res.surahNameAr} · آية {res.ayahNumber}
                </span>
                <span
                  className={`inline-flex items-center gap-1 ${
                    res.isFullyMatched ? 'text-emerald-600' : 'text-red-600'
                  }`}
                >
                  {res.isFullyMatched && <CheckCircle2 className="w-3 h-3" />}
                  <span>{res.isFullyMatched ? 'مطابقة تامة' : 'تحتاج مراجعة'}</span>
                </span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
