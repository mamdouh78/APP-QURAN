export type WordMatchStatus = 'MATCHED' | 'MISMATCHED' | 'MISSING' | 'EXTRA';

export interface RecitedWordDiff {
  expectedWord: string | null;
  spokenWord: string | null;
  status: WordMatchStatus;
}

export interface AyahComparisonResult {
  surahNameAr: string;
  ayahNumber: number;
  wordDiffs: RecitedWordDiff[];
  isFullyMatched: boolean;
}

export interface RecitationSessionSummary {
  totalExpectedWords: number;
  matchedWords: number;
  mismatchedWords: number;
  missingWords: number;
  extraWords: number;
  accuracyPercent: number;
  ayahResults: AyahComparisonResult[];
}

function canonicalCleanup(input: string): string {
  return input
    .replace(/[ٱأإآ]/g, 'ا')
    .replace(/ى/g, 'ي')
    .replace(/ة/g, 'ه')
    .replace(/ؤ/g, 'و')
    .replace(/ئ/g, 'ي')
    .replace(/[^\u0621-\u064A\s]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

export function normalizeArabic(input: string): string {
  const withoutMarks = input.replace(/[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]/g, '');
  return canonicalCleanup(withoutMarks);
}

export function normalizeArabicWithDaggerAlif(input: string): string {
  const expanded = input
    .replace(/\u0648\u0670/g, 'ا')
    .replace(/\u0649\u0670/g, 'ا')
    .replace(/\u0670/g, 'ا')
    .replace(/[\u064B-\u065F\u06D6-\u06ED\u0640]/g, '');
  return canonicalCleanup(expanded);
}

function tokensMatch(expectedWord: string, spokenWord: string): boolean {
  const e1 = normalizeArabic(expectedWord);
  const e2 = normalizeArabicWithDaggerAlif(expectedWord);
  const s1 = normalizeArabic(spokenWord);
  const s2 = normalizeArabicWithDaggerAlif(spokenWord);
  if (!e1 || !s1) return false;
  if (e1 === s1 || e2 === s1 || e1 === s2 || e2 === s2) return true;
  // معالجة التهجئة المصحفية الشهيرة مثل (صلوة/صلاة، زكوة/زكاة، حيوة/حياة)
  const eWaw = e1.replace(/وه$/, 'اه').replace(/وت/, 'ات');
  const sWaw = s1.replace(/وه$/, 'اه').replace(/وت/, 'ات');
  return eWaw === sWaw;
}

function alignTokens(expected: string[], spoken: string[]): RecitedWordDiff[] {
  const n = expected.length;
  const m = spoken.length;

  const dp: number[][] = Array.from({ length: n + 1 }, () => Array(m + 1).fill(0));
  for (let i = n - 1; i >= 0; i--) {
    for (let j = m - 1; j >= 0; j--) {
      dp[i][j] = tokensMatch(expected[i], spoken[j])
        ? 1 + dp[i + 1][j + 1]
        : Math.max(dp[i + 1][j], dp[i][j + 1]);
    }
  }

  const raw: RecitedWordDiff[] = [];
  let i = 0;
  let j = 0;
  while (i < n && j < m) {
    if (tokensMatch(expected[i], spoken[j])) {
      raw.push({ expectedWord: expected[i], spokenWord: spoken[j], status: 'MATCHED' });
      i++;
      j++;
    } else if (dp[i + 1][j] >= dp[i][j + 1]) {
      raw.push({ expectedWord: expected[i], spokenWord: null, status: 'MISSING' });
      i++;
    } else {
      raw.push({ expectedWord: null, spokenWord: spoken[j], status: 'EXTRA' });
      j++;
    }
  }
  while (i < n) {
    raw.push({ expectedWord: expected[i], spokenWord: null, status: 'MISSING' });
    i++;
  }
  while (j < m) {
    raw.push({ expectedWord: null, spokenWord: spoken[j], status: 'EXTRA' });
    j++;
  }

  const merged: RecitedWordDiff[] = [];
  let idx = 0;
  while (idx < raw.length) {
    const curr = raw[idx];
    const next = raw[idx + 1];
    if (curr.status === 'MISSING' && next?.status === 'EXTRA') {
      merged.push({
        expectedWord: curr.expectedWord,
        spokenWord: next.spokenWord,
        status: 'MISMATCHED',
      });
      idx += 2;
    } else if (curr.status === 'EXTRA' && next?.status === 'MISSING') {
      merged.push({
        expectedWord: next.expectedWord,
        spokenWord: curr.spokenWord,
        status: 'MISMATCHED',
      });
      idx += 2;
    } else {
      merged.push(curr);
      idx += 1;
    }
  }
  return merged;
}

export function compareRecitationSession(
  targets: Array<{ surahName: string; numberInSurah: number; text: string }>,
  userTranscript: string
): RecitationSessionSummary {
  const expectedTokens: Array<{ ayahIdx: number; word: string }> = [];
  targets.forEach((item, ayahIdx) => {
    item.text
      .trim()
      .split(/\s+/)
      .filter(Boolean)
      .forEach((word) => expectedTokens.push({ ayahIdx, word }));
  });

  const spokenTokens = userTranscript
    .trim()
    .split(/\s+/)
    .filter((w) => normalizeArabic(w).length > 0);

  const aligned = alignTokens(
    expectedTokens.map((t) => t.word),
    spokenTokens
  );

  const perAyah: RecitedWordDiff[][] = targets.map(() => []);
  let cursor = 0;
  for (const diff of aligned) {
    if (diff.status === 'EXTRA') {
      const targetIdx = Math.max(0, Math.min(targets.length - 1, cursor - 1));
      if (targets.length > 0) perAyah[targetIdx].push(diff);
    } else {
      const ayahIdx = expectedTokens[cursor]?.ayahIdx ?? 0;
      if (perAyah[ayahIdx]) perAyah[ayahIdx].push(diff);
      cursor++;
    }
  }

  const ayahResults: AyahComparisonResult[] = targets.map((t, index) => {
    const diffs = perAyah[index];
    return {
      surahNameAr: t.surahName,
      ayahNumber: t.numberInSurah,
      wordDiffs: diffs,
      isFullyMatched: diffs.length > 0 && diffs.every((d) => d.status === 'MATCHED'),
    };
  });

  const matchedWords = aligned.filter((d) => d.status === 'MATCHED').length;
  const mismatchedWords = aligned.filter((d) => d.status === 'MISMATCHED').length;
  const missingWords = aligned.filter((d) => d.status === 'MISSING').length;
  const extraWords = aligned.filter((d) => d.status === 'EXTRA').length;
  const denom = Math.max(1, expectedTokens.length);

  return {
    totalExpectedWords: expectedTokens.length,
    matchedWords,
    mismatchedWords,
    missingWords,
    extraWords,
    accuracyPercent: Math.min(100, Math.max(0, Math.round((matchedWords * 100) / denom))),
    ayahResults,
  };
}

export interface LiveWordItem {
  index: number;
  status: WordMatchStatus;
  expectedWord: string | null;
  spokenWord: string | null;
  ayahNumber: number | null;
}

export interface LiveRecitationProgress {
  totalExpectedWords: number;
  revealedCount: number;
  matchedCount: number;
  errorCount: number;
  liveWords: LiveWordItem[];
  isCompleted: boolean;
}

export function compareLiveWordByWord(
  targets: Array<{ surahName: string; numberInSurah: number; text: string }>,
  userTranscript: string
): LiveRecitationProgress {
  const expectedTokens: Array<{ ayahNumber: number; word: string }> = [];
  for (const item of targets) {
    item.text
      .trim()
      .split(/\s+/)
      .filter(Boolean)
      .forEach((word) => expectedTokens.push({ ayahNumber: item.numberInSurah, word }));
  }

  const spokenTokens = userTranscript
    .trim()
    .split(/\s+/)
    .filter((w) => normalizeArabic(w).length > 0);

  if (spokenTokens.length === 0 || expectedTokens.length === 0) {
    return {
      totalExpectedWords: expectedTokens.length,
      revealedCount: 0,
      matchedCount: 0,
      errorCount: 0,
      liveWords: [],
      isCompleted: false,
    };
  }

  const liveWords: LiveWordItem[] = [];
  let expIdx = 0;
  let spkIdx = 0;
  let outIdx = 0;

  while (spkIdx < spokenTokens.length && expIdx < expectedTokens.length) {
    const spkWord = spokenTokens[spkIdx];
    const expWord = expectedTokens[expIdx].word;

    if (tokensMatch(expWord, spkWord)) {
      liveWords.push({
        index: outIdx++,
        status: 'MATCHED',
        expectedWord: expWord,
        spokenWord: spkWord,
        ayahNumber: expectedTokens[expIdx].ayahNumber,
      });
      expIdx++;
      spkIdx++;
    } else if (
      spkIdx + 1 < spokenTokens.length &&
      tokensMatch(expWord, `${spkWord}${spokenTokens[spkIdx + 1]}`)
    ) {
      // معالجة حالات النداء المركب مثل «يا أيها» مقابل «يأيها» في الرسم العثماني
      liveWords.push({
        index: outIdx++,
        status: 'MATCHED',
        expectedWord: expWord,
        spokenWord: `${spkWord} ${spokenTokens[spkIdx + 1]}`,
        ayahNumber: expectedTokens[expIdx].ayahNumber,
      });
      expIdx++;
      spkIdx += 2;
    } else {
      const skipOneMatch = expIdx + 1 < expectedTokens.length && tokensMatch(expectedTokens[expIdx + 1].word, spkWord);
      const skipTwoMatch = expIdx + 2 < expectedTokens.length && tokensMatch(expectedTokens[expIdx + 2].word, spkWord);
      const nextSpkMatchesCurrent = spkIdx + 1 < spokenTokens.length && tokensMatch(expWord, spokenTokens[spkIdx + 1]);

      if (skipOneMatch || skipTwoMatch) {
        liveWords.push({
          index: outIdx++,
          status: 'MISSING',
          expectedWord: expWord,
          spokenWord: null,
          ayahNumber: expectedTokens[expIdx].ayahNumber,
        });
        expIdx++;
      } else if (nextSpkMatchesCurrent) {
        liveWords.push({
          index: outIdx++,
          status: 'EXTRA',
          expectedWord: null,
          spokenWord: spkWord,
          ayahNumber: expectedTokens[expIdx].ayahNumber,
        });
        spkIdx++;
      } else {
        liveWords.push({
          index: outIdx++,
          status: 'MISMATCHED',
          expectedWord: expWord,
          spokenWord: spkWord,
          ayahNumber: expectedTokens[expIdx].ayahNumber,
        });
        expIdx++;
        spkIdx++;
      }
    }
  }

  while (spkIdx < spokenTokens.length) {
    liveWords.push({
      index: outIdx++,
      status: 'EXTRA',
      expectedWord: null,
      spokenWord: spokenTokens[spkIdx],
      ayahNumber: expectedTokens[expectedTokens.length - 1]?.ayahNumber ?? null,
    });
    spkIdx++;
  }

  const matchedCount = liveWords.filter((w) => w.status === 'MATCHED').length;
  const errorCount = liveWords.filter((w) => w.status !== 'MATCHED').length;

  return {
    totalExpectedWords: expectedTokens.length,
    revealedCount: Math.min(expIdx, expectedTokens.length),
    matchedCount,
    errorCount,
    liveWords,
    isCompleted: expIdx >= expectedTokens.length,
  };
}
