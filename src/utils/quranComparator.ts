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

interface NormalizedTokenForms {
  base: string;
  dagger: string;
  waw: string;
  noAl: string;
  hamzaFree: string;
}

const ISTIADHA_WORDS = ['اعوذ', 'بالله', 'من', 'الشيطان', 'الرجيم'];
const ISTIADHA_ALT_WORDS = ['اعوذ', 'بالله', 'السميع', 'العليم', 'من', 'الشيطان', 'الرجيم'];
const BASMALA_WORDS = ['بسم', 'الله', 'الرحمن', 'الرحيم'];

const ORTHOGRAPHIC_ALIASES: Record<string, string> = {
  الرحمن: 'الرحمان',
  رحمن: 'رحمان',
  ابرهم: 'ابراهيم',
  ابرهيم: 'ابراهيم',
  اسمعيل: 'اسماعيل',
  اسحق: 'اسحاق',
  هرون: 'هارون',
  سليمن: 'سليمان',
  لقمن: 'لقمان',
  عمرن: 'عمران',
  سموت: 'سماوات',
  السموت: 'السماوات',
  صلوه: 'صلاه',
  الصلوه: 'الصلاه',
  زكوه: 'زكاه',
  الزكوه: 'الزكاه',
  حيوه: 'حياه',
  الحيوه: 'الحياه',
  غدوه: 'غداه',
  مشكوه: 'مشكاه',
  نجوه: 'نجاه',
  منوه: 'مناه',
  الربوا: 'الربا',
  ربوا: 'ربا',
  اوليك: 'اولئك',
  اولائك: 'اولئك',
  ملئكه: 'ملائكه',
  الملئكه: 'الملائكه',
  قرءان: 'قران',
  القرءان: 'القران',
  باسم: 'بسم',
  تبرك: 'تبارك',
  سبحن: 'سبحان',
  العلمين: 'العالمين',
  علمين: 'عالمين',
  ملك: 'مالك',
  ملكي: 'مالكي',
  يأيها: 'ياايها',
  يايها: 'ياايها',
  هاانتم: 'هانتم',
  هؤلاء: 'هولا',
  هاؤلاء: 'هولا',
  ذلك: 'ذالك',
  لكن: 'لاكن',
  الذي: 'الذين',
};

function expandUthmaniLetters(input: string): string {
  return input
    .replace(/\u06E5/g, 'و') // واو صغيرة
    .replace(/\u06E6/g, 'ي') // ياء صغيرة
    .replace(/\u06DC|\u06DF|\u06E0|\u06E1/g, '');
}

function canonicalCleanup(input: string): string {
  return expandUthmaniLetters(input)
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
  const withoutMarks = expandUthmaniLetters(input).replace(/[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]/g, '');
  return canonicalCleanup(withoutMarks);
}

export function normalizeArabicWithDaggerAlif(input: string): string {
  const expanded = expandUthmaniLetters(input)
    .replace(/\u0648\u0670/g, 'ا')
    .replace(/\u0649\u0670/g, 'ا')
    .replace(/\u0670/g, 'ا')
    .replace(/[\u064B-\u065F\u06D6-\u06ED\u0640]/g, '');
  return canonicalCleanup(expanded);
}

function stripAlPrefix(word: string): string {
  if (word.startsWith('ال') && word.length > 3) return word.slice(2);
  if (
    (word.startsWith('بال') ||
      word.startsWith('وال') ||
      word.startsWith('فال') ||
      word.startsWith('كال') ||
      word.startsWith('لال')) &&
    word.length > 5
  ) {
    return word.slice(3);
  }
  return word;
}

function buildForms(word: string): NormalizedTokenForms {
  const baseRaw = normalizeArabic(word);
  const base = ORTHOGRAPHIC_ALIASES[baseRaw] ?? baseRaw;
  const daggerRaw = normalizeArabicWithDaggerAlif(word);
  const dagger = ORTHOGRAPHIC_ALIASES[daggerRaw] ?? daggerRaw;
  const waw = base
    .replace(/وه$/, 'اه')
    .replace(/وت/g, 'ات')
    .replace(/وا$/, 'و');
  const noAl = stripAlPrefix(base);
  const hamzaFree = base.replace(/ء/g, '');
  return { base, dagger, waw, noAl, hamzaFree };
}

function editDistanceAtMostOne(a: string, b: string): boolean {
  const la = a.length;
  const lb = b.length;
  if (Math.abs(la - lb) > 1) return false;
  if (a === b) return true;

  let i = 0;
  let j = 0;
  let diffs = 0;
  while (i < la && j < lb) {
    if (a[i] === b[j]) {
      i++;
      j++;
    } else {
      diffs++;
      if (diffs > 1) return false;
      if (la > lb) {
        i++;
      } else if (lb > la) {
        j++;
      } else {
        i++;
        j++;
      }
    }
  }
  if (i < la || j < lb) diffs++;
  return diffs <= 1;
}

function formsMatch(e: NormalizedTokenForms, s: NormalizedTokenForms): boolean {
  if (!e.base || !s.base) return false;
  if (
    e.base === s.base ||
    e.dagger === s.base ||
    e.base === s.dagger ||
    e.dagger === s.dagger
  ) {
    return true;
  }
  if (e.waw === s.waw || e.waw === s.base || e.base === s.waw) return true;
  if (e.hamzaFree === s.hamzaFree && e.hamzaFree.length >= 2) return true;
  if (e.noAl === s.noAl && e.noAl.length >= 3) return true;

  if (e.base.length >= 2 && e.base.length <= 5 && editDistanceAtMostOne(e.base, s.base)) {
    return true;
  }
  if (e.dagger.length >= 2 && e.dagger.length <= 5 && editDistanceAtMostOne(e.dagger, s.base)) {
    return true;
  }
  return false;
}

export function tokensMatch(expectedWord: string, spokenWord: string): boolean {
  return formsMatch(buildForms(expectedWord), buildForms(spokenWord));
}

function startsWithSequence(tokens: string[], seq: string[]): boolean {
  if (tokens.length < seq.length) return false;
  for (let i = 0; i < seq.length; i++) {
    const n = normalizeArabic(tokens[i]);
    if (n !== seq[i] && buildForms(tokens[i]).base !== seq[i]) return false;
  }
  return true;
}

function stripLeadingRecitationOpeners(
  spokenTokens: string[],
  expectedWords: string[]
): string[] {
  let cursor = 0;
  const remaining = () => spokenTokens.slice(cursor);

  const expectedStartsWithIstiadha = startsWithSequence(expectedWords, ['اعوذ', 'بالله']);
  if (!expectedStartsWithIstiadha) {
    if (startsWithSequence(remaining(), ISTIADHA_ALT_WORDS)) {
      cursor += ISTIADHA_ALT_WORDS.length;
    } else if (startsWithSequence(remaining(), ISTIADHA_WORDS)) {
      cursor += ISTIADHA_WORDS.length;
    }
  }

  const expectedStartsWithBasmala = startsWithSequence(expectedWords, BASMALA_WORDS);
  if (!expectedStartsWithBasmala && startsWithSequence(remaining(), BASMALA_WORDS)) {
    cursor += BASMALA_WORDS.length;
  }

  return cursor > 0 ? spokenTokens.slice(cursor) : spokenTokens;
}

function alignTokens(expected: string[], spoken: string[]): RecitedWordDiff[] {
  const n = expected.length;
  const m = spoken.length;
  const expForms = expected.map(buildForms);
  const spkForms = spoken.map(buildForms);

  const dp: number[][] = Array.from({ length: n + 1 }, () => Array(m + 1).fill(0));
  for (let i = n - 1; i >= 0; i--) {
    for (let j = m - 1; j >= 0; j--) {
      dp[i][j] = formsMatch(expForms[i], spkForms[j])
        ? 1 + dp[i + 1][j + 1]
        : Math.max(dp[i + 1][j], dp[i][j + 1]);
    }
  }

  const raw: RecitedWordDiff[] = [];
  let i = 0;
  let j = 0;
  while (i < n && j < m) {
    if (formsMatch(expForms[i], spkForms[j])) {
      raw.push({ expectedWord: expected[i], spokenWord: spoken[j], status: 'MATCHED' });
      i++;
      j++;
    } else if (j + 1 < m && tokensMatch(expected[i], `${spoken[j]}${spoken[j + 1]}`)) {
      raw.push({
        expectedWord: expected[i],
        spokenWord: `${spoken[j]} ${spoken[j + 1]}`,
        status: 'MATCHED',
      });
      i++;
      j += 2;
    } else if (i + 1 < n && tokensMatch(`${expected[i]}${expected[i + 1]}`, spoken[j])) {
      raw.push({ expectedWord: expected[i], spokenWord: spoken[j], status: 'MATCHED' });
      raw.push({ expectedWord: expected[i + 1], spokenWord: spoken[j], status: 'MATCHED' });
      i += 2;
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

  const rawSpoken = userTranscript
    .trim()
    .split(/\s+/)
    .filter((w) => normalizeArabic(w).length > 0);
  const spokenTokens = stripLeadingRecitationOpeners(
    rawSpoken,
    expectedTokens.map((t) => t.word)
  );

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

export function pickBestTranscriptHypothesis(
  targets: Array<{ surahName: string; numberInSurah: number; text: string }>,
  candidates: string[],
  alreadyRevealedCount = 0
): string {
  const clean = candidates.map((c) => c.trim()).filter(Boolean);
  if (clean.length <= 1 || targets.length === 0) return clean[0] ?? '';

  const expectedWords = targets.flatMap((t) => t.text.trim().split(/\s+/).filter(Boolean));
  const windowWords = expectedWords.slice(
    Math.max(0, alreadyRevealedCount),
    Math.min(expectedWords.length, alreadyRevealedCount + 40)
  );
  if (windowWords.length === 0) return clean[0];

  const windowForms = windowWords.map(buildForms);
  let best = clean[0];
  let bestScore = -1;

  for (const candidate of clean) {
    const tokens = candidate.split(/\s+/).filter((w) => normalizeArabic(w).length > 0);
    if (tokens.length === 0) continue;
    let score = 0;
    let wCursor = 0;
    for (const tok of tokens) {
      const sf = buildForms(tok);
      const lookaheadEnd = Math.min(windowForms.length, wCursor + 5);
      for (let k = wCursor; k < lookaheadEnd; k++) {
        if (formsMatch(windowForms[k], sf)) {
          score += k === wCursor ? 3 : 2;
          wCursor = k + 1;
          break;
        }
      }
    }
    if (score > bestScore) {
      bestScore = score;
      best = candidate;
    }
  }
  return best;
}

export function compareLiveWordByWord(
  targets: Array<{ surahName: string; numberInSurah: number; text: string }>,
  userTranscript: string
): LiveRecitationProgress {
  const expectedTokens: Array<{ ayahNumber: number; word: string; forms: NormalizedTokenForms }> = [];
  for (const item of targets) {
    item.text
      .trim()
      .split(/\s+/)
      .filter(Boolean)
      .forEach((word) =>
        expectedTokens.push({
          ayahNumber: item.numberInSurah,
          word,
          forms: buildForms(word),
        })
      );
  }

  const rawSpoken = userTranscript
    .trim()
    .split(/\s+/)
    .filter((w) => normalizeArabic(w).length > 0);
  const spokenTokens = stripLeadingRecitationOpeners(
    rawSpoken,
    expectedTokens.map((t) => t.word)
  );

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

  const spokenForms = spokenTokens.map(buildForms);
  const liveWords: LiveWordItem[] = [];
  let expIdx = 0;
  let spkIdx = 0;
  let outIdx = 0;

  while (spkIdx < spokenTokens.length && expIdx < expectedTokens.length) {
    const spkWord = spokenTokens[spkIdx];
    const expToken = expectedTokens[expIdx];

    if (formsMatch(expToken.forms, spokenForms[spkIdx])) {
      liveWords.push({
        index: outIdx++,
        status: 'MATCHED',
        expectedWord: expToken.word,
        spokenWord: spkWord,
        ayahNumber: expToken.ayahNumber,
      });
      expIdx++;
      spkIdx++;
    } else if (
      spkIdx + 1 < spokenTokens.length &&
      tokensMatch(expToken.word, `${spkWord}${spokenTokens[spkIdx + 1]}`)
    ) {
      liveWords.push({
        index: outIdx++,
        status: 'MATCHED',
        expectedWord: expToken.word,
        spokenWord: `${spkWord} ${spokenTokens[spkIdx + 1]}`,
        ayahNumber: expToken.ayahNumber,
      });
      expIdx++;
      spkIdx += 2;
    } else if (
      expIdx + 1 < expectedTokens.length &&
      tokensMatch(`${expToken.word}${expectedTokens[expIdx + 1].word}`, spkWord)
    ) {
      liveWords.push({
        index: outIdx++,
        status: 'MATCHED',
        expectedWord: expToken.word,
        spokenWord: spkWord,
        ayahNumber: expToken.ayahNumber,
      });
      liveWords.push({
        index: outIdx++,
        status: 'MATCHED',
        expectedWord: expectedTokens[expIdx + 1].word,
        spokenWord: spkWord,
        ayahNumber: expectedTokens[expIdx + 1].ayahNumber,
      });
      expIdx += 2;
      spkIdx++;
    } else {
      const skipOneMatch =
        expIdx + 1 < expectedTokens.length &&
        formsMatch(expectedTokens[expIdx + 1].forms, spokenForms[spkIdx]);
      const skipTwoMatch =
        expIdx + 2 < expectedTokens.length &&
        formsMatch(expectedTokens[expIdx + 2].forms, spokenForms[spkIdx]);
      const nextSpkMatchesCurrent =
        spkIdx + 1 < spokenTokens.length &&
        formsMatch(expToken.forms, spokenForms[spkIdx + 1]);

      if (skipOneMatch || skipTwoMatch) {
        liveWords.push({
          index: outIdx++,
          status: 'MISSING',
          expectedWord: expToken.word,
          spokenWord: null,
          ayahNumber: expToken.ayahNumber,
        });
        expIdx++;
      } else if (nextSpkMatchesCurrent) {
        liveWords.push({
          index: outIdx++,
          status: 'EXTRA',
          expectedWord: null,
          spokenWord: spkWord,
          ayahNumber: expToken.ayahNumber,
        });
        spkIdx++;
      } else {
        liveWords.push({
          index: outIdx++,
          status: 'MISMATCHED',
          expectedWord: expToken.word,
          spokenWord: spkWord,
          ayahNumber: expToken.ayahNumber,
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
