import { useMemo, useState } from 'react';
import {
  BookOpen,
  CheckCircle2,
  RefreshCw,
  Sparkles,
  Trophy,
  XCircle,
} from 'lucide-react';
import {
  MUTASHABIHAT_GROUPS,
  type MutashabihGroup,
  type MutashabihVerseRef,
} from '../data/mutashabihatCatalog';
import type { PhonePalette } from './MoreUsefulPanels';

const QUIZ_STORAGE_KEY = 'rafiq_mutashabihat_quiz_v1';

interface QuizStats {
  answered: number;
  correct: number;
  streak: number;
  bestStreak: number;
  weakGroupIds: string[];
}

function loadQuizStats(): QuizStats {
  try {
    const raw = localStorage.getItem(QUIZ_STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as Partial<QuizStats>;
      return {
        answered: Number(parsed.answered) || 0,
        correct: Number(parsed.correct) || 0,
        streak: Number(parsed.streak) || 0,
        bestStreak: Number(parsed.bestStreak) || 0,
        weakGroupIds: Array.isArray(parsed.weakGroupIds)
          ? parsed.weakGroupIds
          : [],
      };
    }
  } catch {
    // ignore storage errors
  }
  return { answered: 0, correct: 0, streak: 0, bestStreak: 0, weakGroupIds: [] };
}

function saveQuizStats(stats: QuizStats) {
  try {
    localStorage.setItem(QUIZ_STORAGE_KEY, JSON.stringify(stats));
  } catch {
    // ignore storage errors
  }
}

function toArabicDigits(n: number | string): string {
  return String(n).replace(/\d/g, (d) => '٠١٢٣٤٥٦٧٨٩'[Number(d)] ?? d);
}

interface QuizQuestion {
  group: MutashabihGroup;
  targetVerse: MutashabihVerseRef;
  mode: 'surah' | 'verse';
  promptText: string;
  options: Array<{ id: string; label: string; isCorrect: boolean }>;
}

function shuffle<T>(items: T[]): T[] {
  const copy = [...items];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

function generateQuestion(
  groupsPool: MutashabihGroup[],
  excludeGroupId?: string
): QuizQuestion {
  const candidates = groupsPool.filter(
    (g) => g.verses.length >= 2 && g.id !== excludeGroupId
  );
  const pool = candidates.length > 0 ? candidates : MUTASHABIHAT_GROUPS;
  const group = pool[Math.floor(Math.random() * pool.length)] ?? pool[0];
  const targetVerse =
    group.verses[Math.floor(Math.random() * group.verses.length)] ??
    group.verses[0];

  const distinctSurahs = new Set(group.verses.map((v) => v.surahNameAr));
  const useVerseMode = distinctSurahs.size >= 2 && Math.random() > 0.45;

  if (useVerseMode) {
    const uniqueBySurah: MutashabihVerseRef[] = [];
    const seen = new Set<string>();
    for (const v of group.verses) {
      if (!seen.has(v.surahNameAr)) {
        seen.add(v.surahNameAr);
        uniqueBySurah.push(v);
      }
    }
    const chosen = shuffle(uniqueBySurah).slice(0, 4);
    const actualTarget = chosen[0];
    return {
      group,
      targetVerse: actualTarget,
      mode: 'verse',
      promptText: `أيّ من الآيات المتشابهة التالية وردت في سورة ${actualTarget.surahNameAr}؟`,
      options: shuffle(
        chosen.map((v, idx) => ({
          id: `${v.surahNumber}_${v.ayahNumber}_${idx}`,
          label: v.textUthmani,
          isCorrect:
            v.surahNumber === actualTarget.surahNumber &&
            v.ayahNumber === actualTarget.ayahNumber,
        }))
      ),
    };
  }

  // Surah identification question
  const distractors = new Set<string>();
  const allSurahNames = MUTASHABIHAT_GROUPS.flatMap((g) =>
    g.verses.map((v) => v.surahNameAr)
  );
  let guard = 0;
  while (distractors.size < 3 && guard < 80) {
    guard++;
    const pick = allSurahNames[Math.floor(Math.random() * allSurahNames.length)];
    if (pick && pick !== targetVerse.surahNameAr) {
      distractors.add(pick);
    }
  }
  const options = shuffle([
    {
      id: `correct_${targetVerse.surahNumber}`,
      label: `سورة ${targetVerse.surahNameAr}`,
      isCorrect: true,
    },
    ...Array.from(distractors).map((name, i) => ({
      id: `wrong_${i}_${name}`,
      label: `سورة ${name}`,
      isCorrect: false,
    })),
  ]);

  return {
    group,
    targetVerse,
    mode: 'surah',
    promptText: 'في أي سورة ورد هذا الموضع من الآيات المتشابهة؟',
    options,
  };
}

interface MutashabihatQuizPanelProps {
  palette: PhonePalette;
  onOpenVersePage: (page: number) => void;
}

export function MutashabihatQuizPanel({
  palette,
  onOpenVersePage,
}: MutashabihatQuizPanelProps) {
  const [stats, setStats] = useState<QuizStats>(() => loadQuizStats());
  const [reviewWeakOnly, setReviewWeakOnly] = useState(false);
  const [question, setQuestion] = useState<QuizQuestion>(() =>
    generateQuestion(MUTASHABIHAT_GROUPS)
  );
  const [selectedOptionId, setSelectedOptionId] = useState<string | null>(null);

  const weakGroups = useMemo(
    () =>
      MUTASHABIHAT_GROUPS.filter((g) => stats.weakGroupIds.includes(g.id)),
    [stats.weakGroupIds]
  );

  const accuracy =
    stats.answered > 0 ? Math.round((stats.correct / stats.answered) * 100) : 0;

  const isAnswered = selectedOptionId !== null;
  const selectedOpt = question.options.find((o) => o.id === selectedOptionId);
  const isCorrectAnswer = Boolean(selectedOpt?.isCorrect);

  const handleSelectOption = (optionId: string, isCorrect: boolean) => {
    if (selectedOptionId !== null) return;
    setSelectedOptionId(optionId);
    setStats((prev) => {
      const nextStreak = isCorrect ? prev.streak + 1 : 0;
      const nextWeak = isCorrect
        ? prev.weakGroupIds.filter((id) => id !== question.group.id)
        : Array.from(new Set([question.group.id, ...prev.weakGroupIds])).slice(
            0,
            25
          );
      const updated: QuizStats = {
        answered: prev.answered + 1,
        correct: prev.correct + (isCorrect ? 1 : 0),
        streak: nextStreak,
        bestStreak: Math.max(prev.bestStreak, nextStreak),
        weakGroupIds: nextWeak,
      };
      saveQuizStats(updated);
      return updated;
    });
  };

  const handleNextQuestion = (forceWeak?: boolean) => {
    const useWeak = forceWeak ?? reviewWeakOnly;
    const pool =
      useWeak && weakGroups.length > 0 ? weakGroups : MUTASHABIHAT_GROUPS;
    setSelectedOptionId(null);
    setQuestion(generateQuestion(pool, question.group.id));
  };

  const handleResetStats = () => {
    const empty: QuizStats = {
      answered: 0,
      correct: 0,
      streak: 0,
      bestStreak: 0,
      weakGroupIds: [],
    };
    setStats(empty);
    saveQuizStats(empty);
    setReviewWeakOnly(false);
    setSelectedOptionId(null);
    setQuestion(generateQuestion(MUTASHABIHAT_GROUPS));
  };

  return (
    <div className="space-y-3">
      {/* شريط الإحصائيات */}
      <div className="grid grid-cols-3 gap-2">
        <div className={`rounded-xl border p-2.5 text-center ${palette.card}`}>
          <div className={`text-[10px] ${palette.muted}`}>الدقة</div>
          <div className={`text-sm font-bold tabular-nums ${palette.accent}`}>
            {toArabicDigits(accuracy)}%
          </div>
        </div>
        <div className={`rounded-xl border p-2.5 text-center ${palette.card}`}>
          <div className={`text-[10px] ${palette.muted}`}>الإجابات الصحيحة</div>
          <div className={`text-sm font-bold tabular-nums ${palette.accent}`}>
            {toArabicDigits(stats.correct)} / {toArabicDigits(stats.answered)}
          </div>
        </div>
        <div className={`rounded-xl border p-2.5 text-center ${palette.card}`}>
          <div className={`text-[10px] ${palette.muted}`}>أفضل سلسلة</div>
          <div className={`text-sm font-bold tabular-nums inline-flex items-center gap-1 ${palette.accent}`}>
            <Trophy className="w-3.5 h-3.5" />
            <span>{toArabicDigits(stats.bestStreak)}</span>
          </div>
        </div>
      </div>

      {/* فلتر مراجعة الأخطاء فقط */}
      {weakGroups.length > 0 && (
        <div className="flex items-center justify-between gap-2">
          <button
            type="button"
            onClick={() => {
              const next = !reviewWeakOnly;
              setReviewWeakOnly(next);
              handleNextQuestion(next);
            }}
            className={`flex-1 py-2 px-3 rounded-xl text-[11px] font-bold border transition-colors ${
              reviewWeakOnly
                ? `${palette.chipActive} border-transparent`
                : 'border-amber-500/45 bg-amber-500/10 text-amber-800 dark:text-amber-300'
            }`}
          >
            مراجعة المواضع الصعبة ({toArabicDigits(weakGroups.length)})
          </button>
          <button
            type="button"
            onClick={handleResetStats}
            className={`py-2 px-2.5 rounded-xl text-[10px] font-semibold border border-[#C9A243]/35 ${palette.muted}`}
          >
            تصفير
          </button>
        </div>
      )}

      {/* بطاقة السؤال */}
      <div className={`rounded-2xl border p-3.5 space-y-3 ${palette.card}`}>
        <div className="flex items-center justify-between gap-2">
          <span className={`text-[10px] font-bold px-2 py-0.5 rounded-md bg-teal-700/10 dark:bg-teal-400/15 ${palette.accent}`}>
            {question.group.categoryAr}
          </span>
          <span className={`text-[10px] font-semibold ${palette.muted}`}>
            سلسلة حالية: {toArabicDigits(stats.streak)}
          </span>
        </div>

        <div className="text-xs font-bold leading-5">{question.promptText}</div>

        {question.mode === 'surah' ? (
          <div className="rounded-xl bg-[#C9A243]/10 border border-[#C9A243]/35 p-3">
            <p className="font-uthmani text-base leading-8 text-center">
              ﴿{question.targetVerse.textUthmani}﴾
            </p>
          </div>
        ) : (
          <div className="rounded-xl bg-[#C9A243]/10 border border-[#C9A243]/35 p-2.5 text-center">
            <div className="text-[11px] font-bold">موضوع المتشابه: {question.group.titleAr}</div>
          </div>
        )}

        {/* الاختيارات */}
        <div className="space-y-2">
          {question.options.map((opt) => {
            const isSelected = selectedOptionId === opt.id;
            let stateClasses = `${palette.chipIdle} border border-[#C9A243]/25 hover:border-[#C9A243]/60`;
            if (isAnswered) {
              if (opt.isCorrect) {
                stateClasses =
                  'bg-emerald-600/20 border-2 border-emerald-500 text-emerald-800 dark:text-emerald-200';
              } else if (isSelected && !opt.isCorrect) {
                stateClasses =
                  'bg-rose-600/18 border-2 border-rose-500 text-rose-800 dark:text-rose-200';
              } else {
                stateClasses = 'opacity-55 border border-black/10 dark:border-white/10';
              }
            }

            return (
              <button
                key={opt.id}
                type="button"
                disabled={isAnswered}
                onClick={() => handleSelectOption(opt.id, opt.isCorrect)}
                className={`w-full p-2.5 rounded-xl text-right flex items-center justify-between gap-2 transition-colors ${stateClasses}`}
              >
                <span
                  className={
                    question.mode === 'verse'
                      ? 'font-uthmani text-sm leading-7 flex-1'
                      : 'text-xs font-bold flex-1'
                  }
                >
                  {opt.label}
                </span>
                {isAnswered && opt.isCorrect && (
                  <CheckCircle2 className="w-4 h-4 text-emerald-500 shrink-0" />
                )}
                {isAnswered && isSelected && !opt.isCorrect && (
                  <XCircle className="w-4 h-4 text-rose-500 shrink-0" />
                )}
              </button>
            );
          })}
        </div>

        {/* التوضيح وضابط الحفظ بعد الإجابة */}
        {isAnswered && (
          <div className="space-y-2.5 pt-1 border-t border-[#C9A243]/20">
            <div
              className={`rounded-xl p-2.5 text-[11px] font-bold flex items-center gap-2 ${
                isCorrectAnswer
                  ? 'bg-emerald-600/15 text-emerald-700 dark:text-emerald-300'
                  : 'bg-rose-600/15 text-rose-700 dark:text-rose-300'
              }`}
            >
              {isCorrectAnswer ? (
                <>
                  <CheckCircle2 className="w-4 h-4 shrink-0" />
                  <span>
                    إجابة صحيحة! أحسنت — سورة {question.targetVerse.surahNameAr} آية{' '}
                    {toArabicDigits(question.targetVerse.ayahNumber)}
                  </span>
                </>
              ) : (
                <>
                  <XCircle className="w-4 h-4 shrink-0" />
                  <span>
                    الصواب: سورة {question.targetVerse.surahNameAr} · آية{' '}
                    {toArabicDigits(question.targetVerse.ayahNumber)}
                  </span>
                </>
              )}
            </div>

            <div className="rounded-xl bg-[#C9A243]/12 border border-[#C9A243]/35 p-2.5 space-y-1">
              <div className={`flex items-center gap-1 text-[10px] font-bold ${palette.accent}`}>
                <Sparkles className="w-3.5 h-3.5" />
                <span>ضابط التفريق والحفظ</span>
              </div>
              <p className="text-[11px] leading-5">{question.group.hintAr}</p>
            </div>

            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => handleNextQuestion()}
                className={`flex-1 min-h-[38px] rounded-xl ${palette.primaryBg} text-white text-xs font-bold inline-flex items-center justify-center gap-1.5`}
              >
                <RefreshCw className="w-3.5 h-3.5" />
                <span>السؤال التالي</span>
              </button>
              <button
                type="button"
                onClick={() => onOpenVersePage(question.targetVerse.page)}
                className={`min-h-[38px] px-3 rounded-xl border border-[#C9A243]/40 text-xs font-bold inline-flex items-center gap-1 ${palette.accent}`}
              >
                <BookOpen className="w-3.5 h-3.5" />
                <span>ص {toArabicDigits(question.targetVerse.page)}</span>
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
