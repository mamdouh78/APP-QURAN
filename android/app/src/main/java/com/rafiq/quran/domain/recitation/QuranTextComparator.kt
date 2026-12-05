package com.rafiq.quran.domain.recitation

import com.rafiq.quran.data.model.Ayah

enum class WordMatchStatus {
    MATCHED,
    MISMATCHED,
    MISSING,
    EXTRA
}

data class RecitedWordDiff(
    val expectedWord: String?,
    val spokenWord: String?,
    val status: WordMatchStatus
)

data class AyahComparisonResult(
    val surahNameAr: String,
    val ayahNumber: Int,
    val originalText: String,
    val wordDiffs: List<RecitedWordDiff>,
    val isFullyMatched: Boolean
)

data class RecitationSessionSummary(
    val totalExpectedWords: Int,
    val matchedWords: Int,
    val mismatchedWords: Int,
    val missingWords: Int,
    val extraWords: Int,
    val accuracyPercent: Int,
    val ayahResults: List<AyahComparisonResult>
)

data class LiveWordItem(
    val index: Int,
    val status: WordMatchStatus,
    val expectedWord: String?,
    val spokenWord: String?,
    val ayahNumber: Int?
)

data class LiveRecitationProgress(
    val totalExpectedWords: Int,
    val revealedCount: Int,
    val matchedCount: Int,
    val errorCount: Int,
    val liveWords: List<LiveWordItem>,
    val isCompleted: Boolean
)

private data class NormalizedTokenForms(
    val base: String,
    val dagger: String,
    val waw: String,
    val noAl: String,
    val hamzaFree: String
)

object QuranTextComparator {

    private val DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val NON_DAGGER_DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u06D6-\\u06ED\\u0640]")
    private val PUNCTUATION_REGEX = Regex("[^\\u0621-\\u064A\\s]")
    private val WHITESPACE_REGEX = Regex("\\s+")

    private val ISTIADHA_WORDS = listOf("اعوذ", "بالله", "من", "الشيطان", "الرجيم")
    private val ISTIADHA_ALT_WORDS = listOf("اعوذ", "بالله", "السميع", "العليم", "من", "الشيطان", "الرجيم")
    private val BASMALA_WORDS = listOf("بسم", "الله", "الرحمن", "الرحيم")

    private val ORTHOGRAPHIC_ALIASES = mapOf(
        "الرحمن" to "الرحمان",
        "رحمن" to "رحمان",
        "ابرهم" to "ابراهيم",
        "ابرهيم" to "ابراهيم",
        "اسمعيل" to "اسماعيل",
        "اسحق" to "اسحاق",
        "هرون" to "هارون",
        "سليمن" to "سليمان",
        "لقمن" to "لقمان",
        "عمرن" to "عمران",
        "سموت" to "سماوات",
        "السموت" to "السماوات",
        "صلوه" to "صلاه",
        "الصلوه" to "الصلاه",
        "زكوه" to "زكاه",
        "الزكوه" to "الزكاه",
        "حيوه" to "حياه",
        "الحيوه" to "الحياه",
        "غدوه" to "غداه",
        "مشكوه" to "مشكاه",
        "نجوه" to "نجاه",
        "منوه" to "مناه",
        "الربوا" to "الربا",
        "ربوا" to "ربا",
        "اوليك" to "اولئك",
        "اولائك" to "اولئك",
        "ملئكه" to "ملائكه",
        "الملئكه" to "الملائكه",
        "قرءان" to "قران",
        "القرءان" to "القران",
        "باسم" to "بسم",
        "تبرك" to "تبارك",
        "سبحن" to "سبحان",
        "العلمين" to "العالمين",
        "علمين" to "عالمين",
        "ملك" to "مالك",
        "ملكي" to "مالكي",
        "يأيها" to "ياايها",
        "يايها" to "ياايها",
        "هاانتم" to "هانتم",
        "هؤلاء" to "هولا",
        "هاؤلاء" to "هولا",
        "ذلك" to "ذالك",
        "لكن" to "لاكن",
        "الذي" to "الذين"
    )

    private fun expandUthmaniLetters(input: String): String {
        return input
            .replace('\u06E5', 'و') // واو صغيرة في الرسم العثماني
            .replace('\u06E6', 'ي') // ياء صغيرة في الرسم العثماني
            .replace("\u06DC", "")
            .replace("\u06DF", "")
            .replace("\u06E0", "")
            .replace("\u06E1", "")
    }

    private fun canonicalCleanup(input: String): String {
        return expandUthmaniLetters(input)
            .replace('ٱ', 'ا')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace(PUNCTUATION_REGEX, " ")
            .replace(WHITESPACE_REGEX, " ")
            .trim()
    }

    fun normalizeArabic(input: String): String {
        val noMarks = expandUthmaniLetters(input).replace(DIACRITICS_REGEX, "")
        return canonicalCleanup(noMarks)
    }

    fun normalizeArabicWithDaggerAlif(input: String): String {
        val expanded = expandUthmaniLetters(input)
            .replace("\u0648\u0670", "ا")
            .replace("\u0649\u0670", "ا")
            .replace('\u0670', 'ا')
            .replace(NON_DAGGER_DIACRITICS_REGEX, "")
        return canonicalCleanup(expanded)
    }

    private fun stripAlPrefix(word: String): String {
        return if (word.startsWith("ال") && word.length > 3) {
            word.substring(2)
        } else if (
            word.startsWith("بال") ||
            word.startsWith("وال") ||
            word.startsWith("فال") ||
            word.startsWith("كال") ||
            word.startsWith("لال")
        ) {
            if (word.length > 5) word.substring(3) else word
        } else {
            word
        }
    }

    private fun buildForms(word: String): NormalizedTokenForms {
        val baseRaw = normalizeArabic(word)
        val base = ORTHOGRAPHIC_ALIASES[baseRaw] ?: baseRaw
        val daggerRaw = normalizeArabicWithDaggerAlif(word)
        val dagger = ORTHOGRAPHIC_ALIASES[daggerRaw] ?: daggerRaw
        val waw = base
            .replace(Regex("وه$"), "اه")
            .replace("وت", "ات")
            .replace(Regex("وا$"), "و")
        val noAl = stripAlPrefix(base)
        val hamzaFree = base.replace("ء", "")
        return NormalizedTokenForms(
            base = base,
            dagger = dagger,
            waw = waw,
            noAl = noAl,
            hamzaFree = hamzaFree
        )
    }

    private fun editDistanceAtMostOne(a: String, b: String): Boolean {
        val la = a.length
        val lb = b.length
        if (kotlin.math.abs(la - lb) > 1) return false
        if (a == b) return true

        var i = 0
        var j = 0
        var diffs = 0
        while (i < la && j < lb) {
            if (a[i] == b[j]) {
                i++
                j++
            } else {
                diffs++
                if (diffs > 1) return false
                when {
                    la > lb -> i++
                    lb > la -> j++
                    else -> {
                        i++
                        j++
                    }
                }
            }
        }
        if (i < la || j < lb) diffs++
        return diffs <= 1
    }

    private fun formsMatch(e: NormalizedTokenForms, s: NormalizedTokenForms): Boolean {
        if (e.base.isEmpty() || s.base.isEmpty()) return false
        if (
            e.base == s.base ||
            e.dagger == s.base ||
            e.base == s.dagger ||
            e.dagger == s.dagger
        ) {
            return true
        }
        if (e.waw == s.waw || e.waw == s.base || e.base == s.waw) return true
        if (e.hamzaFree == s.hamzaFree && e.hamzaFree.length >= 2) return true
        if (e.noAl == s.noAl && e.noAl.length >= 3) return true

        if (e.base.length in 2..5 && editDistanceAtMostOne(e.base, s.base)) return true
        if (e.dagger.length in 2..5 && editDistanceAtMostOne(e.dagger, s.base)) return true
        return false
    }

    private fun tokensMatch(expectedWord: String, spokenWord: String): Boolean {
        return formsMatch(buildForms(expectedWord), buildForms(spokenWord))
    }

    private fun startsWithSequence(tokens: List<String>, fromIndex: Int, seq: List<String>): Boolean {
        if (fromIndex + seq.size > tokens.size) return false
        for (i in seq.indices) {
            val norm = normalizeArabic(tokens[fromIndex + i])
            val aliased = ORTHOGRAPHIC_ALIASES[norm] ?: norm
            if (norm != seq[i] && aliased != seq[i]) return false
        }
        return true
    }

    private fun stripLeadingOpeners(
        spokenTokens: List<String>,
        expectedWords: List<String>
    ): List<String> {
        var cursor = 0
        val expectedHasIstiadha = startsWithSequence(expectedWords, 0, listOf("اعوذ", "بالله"))
        if (!expectedHasIstiadha) {
            when {
                startsWithSequence(spokenTokens, cursor, ISTIADHA_ALT_WORDS) -> cursor += ISTIADHA_ALT_WORDS.size
                startsWithSequence(spokenTokens, cursor, ISTIADHA_WORDS) -> cursor += ISTIADHA_WORDS.size
            }
        }

        val expectedHasBasmala = startsWithSequence(expectedWords, 0, BASMALA_WORDS)
        if (!expectedHasBasmala && startsWithSequence(spokenTokens, cursor, BASMALA_WORDS)) {
            cursor += BASMALA_WORDS.size
        }

        return if (cursor > 0) spokenTokens.drop(cursor) else spokenTokens
    }

    /**
     * اختيار أنسب فرضية من مخرجات التعرف الصوتي المتعددة بناءً على الكلمات المتوقعة الحالية في التلاوة.
     */
    fun pickBestHypothesis(
        targets: List<Pair<String, Ayah>>,
        candidates: List<String>,
        alreadyRevealedCount: Int = 0
    ): String {
        val clean = candidates.map { it.trim() }.filter { it.isNotEmpty() }
        if (clean.size <= 1 || targets.isEmpty()) return clean.firstOrNull().orEmpty()

        val expectedWords = targets.flatMap { (_, ayah) ->
            ayah.textUthmani.trim().split(WHITESPACE_REGEX).filter { it.isNotBlank() }
        }
        val windowStart = alreadyRevealedCount.coerceIn(0, expectedWords.size)
        val windowEnd = (windowStart + 40).coerceAtMost(expectedWords.size)
        val windowForms = expectedWords.subList(windowStart, windowEnd).map(::buildForms)
        if (windowForms.isEmpty()) return clean.first()

        var best = clean.first()
        var bestScore = -1

        for (candidate in clean) {
            val tokens = candidate.split(WHITESPACE_REGEX).filter { normalizeArabic(it).isNotBlank() }
            if (tokens.isEmpty()) continue
            var score = 0
            var wCursor = 0
            for (tok in tokens) {
                val sf = buildForms(tok)
                val end = (wCursor + 5).coerceAtMost(windowForms.size)
                for (k in wCursor until end) {
                    if (formsMatch(windowForms[k], sf)) {
                        score += if (k == wCursor) 3 else 2
                        wCursor = k + 1
                        break
                    }
                }
            }
            if (score > bestScore) {
                bestScore = score
                best = candidate
            }
        }
        return best
    }

    /**
     * مقارنة حية كلمة بكلمة أثناء التسميع:
     * تُكتب الكلمات المقروءة فقط دون كشف باقي السورة، مع إبراز الكلمات الخاطئة باللون الأحمر وتوضيح الصواب فوراً.
     */
    fun compareLiveWordByWord(
        targets: List<Pair<String, Ayah>>,
        userTranscript: String
    ): LiveRecitationProgress {
        val expectedTokens = mutableListOf<Triple<Int, String, NormalizedTokenForms>>()
        targets.forEach { (_, ayah) ->
            ayah.textUthmani.trim().split(WHITESPACE_REGEX)
                .filter { it.isNotBlank() }
                .forEach { word -> expectedTokens.add(Triple(ayah.numberInSurah, word, buildForms(word))) }
        }

        val rawSpoken = userTranscript.trim()
            .split(WHITESPACE_REGEX)
            .filter { normalizeArabic(it).isNotBlank() }
        val spokenTokens = stripLeadingOpeners(rawSpoken, expectedTokens.map { it.second })

        if (spokenTokens.isEmpty() || expectedTokens.isEmpty()) {
            return LiveRecitationProgress(
                totalExpectedWords = expectedTokens.size,
                revealedCount = 0,
                matchedCount = 0,
                errorCount = 0,
                liveWords = emptyList(),
                isCompleted = false
            )
        }

        val spokenForms = spokenTokens.map(::buildForms)
        val liveWords = mutableListOf<LiveWordItem>()
        var expIdx = 0
        var spkIdx = 0
        var outIndex = 0

        while (spkIdx < spokenTokens.size && expIdx < expectedTokens.size) {
            val spkWord = spokenTokens[spkIdx]
            val (ayahNumber, expWord, expForms) = expectedTokens[expIdx]

            when {
                formsMatch(expForms, spokenForms[spkIdx]) -> {
                    liveWords.add(
                        LiveWordItem(
                            index = outIndex++,
                            status = WordMatchStatus.MATCHED,
                            expectedWord = expWord,
                            spokenWord = spkWord,
                            ayahNumber = ayahNumber
                        )
                    )
                    expIdx++
                    spkIdx++
                }
                spkIdx + 1 < spokenTokens.size &&
                    tokensMatch(expWord, "$spkWord${spokenTokens[spkIdx + 1]}") -> {
                    liveWords.add(
                        LiveWordItem(
                            index = outIndex++,
                            status = WordMatchStatus.MATCHED,
                            expectedWord = expWord,
                            spokenWord = "$spkWord ${spokenTokens[spkIdx + 1]}",
                            ayahNumber = ayahNumber
                        )
                    )
                    expIdx++
                    spkIdx += 2
                }
                expIdx + 1 < expectedTokens.size &&
                    tokensMatch("$expWord${expectedTokens[expIdx + 1].second}", spkWord) -> {
                    liveWords.add(
                        LiveWordItem(
                            index = outIndex++,
                            status = WordMatchStatus.MATCHED,
                            expectedWord = expWord,
                            spokenWord = spkWord,
                            ayahNumber = ayahNumber
                        )
                    )
                    liveWords.add(
                        LiveWordItem(
                            index = outIndex++,
                            status = WordMatchStatus.MATCHED,
                            expectedWord = expectedTokens[expIdx + 1].second,
                            spokenWord = spkWord,
                            ayahNumber = expectedTokens[expIdx + 1].first
                        )
                    )
                    expIdx += 2
                    spkIdx++
                }
                else -> {
                    val skipOneMatch = expIdx + 1 < expectedTokens.size &&
                        formsMatch(expectedTokens[expIdx + 1].third, spokenForms[spkIdx])
                    val skipTwoMatch = expIdx + 2 < expectedTokens.size &&
                        formsMatch(expectedTokens[expIdx + 2].third, spokenForms[spkIdx])
                    val nextSpkMatchesCurrent = spkIdx + 1 < spokenTokens.size &&
                        formsMatch(expForms, spokenForms[spkIdx + 1])

                    when {
                        skipOneMatch || skipTwoMatch -> {
                            liveWords.add(
                                LiveWordItem(
                                    index = outIndex++,
                                    status = WordMatchStatus.MISSING,
                                    expectedWord = expWord,
                                    spokenWord = null,
                                    ayahNumber = ayahNumber
                                )
                            )
                            expIdx++
                        }
                        nextSpkMatchesCurrent -> {
                            liveWords.add(
                                LiveWordItem(
                                    index = outIndex++,
                                    status = WordMatchStatus.EXTRA,
                                    expectedWord = null,
                                    spokenWord = spkWord,
                                    ayahNumber = ayahNumber
                                )
                            )
                            spkIdx++
                        }
                        else -> {
                            liveWords.add(
                                LiveWordItem(
                                    index = outIndex++,
                                    status = WordMatchStatus.MISMATCHED,
                                    expectedWord = expWord,
                                    spokenWord = spkWord,
                                    ayahNumber = ayahNumber
                                )
                            )
                            expIdx++
                            spkIdx++
                        }
                    }
                }
            }
        }

        while (spkIdx < spokenTokens.size) {
            liveWords.add(
                LiveWordItem(
                    index = outIndex++,
                    status = WordMatchStatus.EXTRA,
                    expectedWord = null,
                    spokenWord = spokenTokens[spkIdx],
                    ayahNumber = expectedTokens.lastOrNull()?.first
                )
            )
            spkIdx++
        }

        val matchedCount = liveWords.count { it.status == WordMatchStatus.MATCHED }
        val errorCount = liveWords.count { it.status != WordMatchStatus.MATCHED }

        return LiveRecitationProgress(
            totalExpectedWords = expectedTokens.size,
            revealedCount = expIdx.coerceAtMost(expectedTokens.size),
            matchedCount = matchedCount,
            errorCount = errorCount,
            liveWords = liveWords,
            isCompleted = expIdx >= expectedTokens.size
        )
    }

    fun compareSession(
        targets: List<Pair<String, Ayah>>,
        userTranscript: String
    ): RecitationSessionSummary {
        val expectedTokens = mutableListOf<Pair<Int, String>>()
        targets.forEachIndexed { ayahIndex, (_, ayah) ->
            ayah.textUthmani.trim().split(WHITESPACE_REGEX)
                .filter { it.isNotBlank() }
                .forEach { word -> expectedTokens.add(ayahIndex to word) }
        }

        val rawSpoken = userTranscript.trim()
            .split(WHITESPACE_REGEX)
            .filter { normalizeArabic(it).isNotBlank() }
        val spokenTokens = stripLeadingOpeners(rawSpoken, expectedTokens.map { it.second })

        val aligned = alignTokens(
            expected = expectedTokens.map { it.second },
            spoken = spokenTokens
        )

        val perAyahDiffs = MutableList(targets.size) { mutableListOf<RecitedWordDiff>() }
        var expectedCursor = 0

        for (diff in aligned) {
            if (diff.status == WordMatchStatus.EXTRA) {
                val targetIndex = (expectedCursor - 1).coerceIn(0, (targets.size - 1).coerceAtLeast(0))
                if (targets.isNotEmpty()) {
                    perAyahDiffs[targetIndex].add(diff)
                }
            } else {
                val ayahIndex = expectedTokens.getOrNull(expectedCursor)?.first ?: 0
                if (ayahIndex in perAyahDiffs.indices) {
                    perAyahDiffs[ayahIndex].add(diff)
                }
                expectedCursor++
            }
        }

        val ayahResults = targets.mapIndexed { index, (surahName, ayah) ->
            val diffs = perAyahDiffs[index]
            val allMatched = diffs.isNotEmpty() && diffs.all { it.status == WordMatchStatus.MATCHED }
            AyahComparisonResult(
                surahNameAr = surahName,
                ayahNumber = ayah.numberInSurah,
                originalText = ayah.textUthmani,
                wordDiffs = diffs,
                isFullyMatched = allMatched
            )
        }

        val matchedCount = aligned.count { it.status == WordMatchStatus.MATCHED }
        val mismatchedCount = aligned.count { it.status == WordMatchStatus.MISMATCHED }
        val missingCount = aligned.count { it.status == WordMatchStatus.MISSING }
        val extraCount = aligned.count { it.status == WordMatchStatus.EXTRA }
        val totalExpected = expectedTokens.size.coerceAtLeast(1)
        val accuracy = ((matchedCount * 100.0) / totalExpected).toInt().coerceIn(0, 100)

        return RecitationSessionSummary(
            totalExpectedWords = expectedTokens.size,
            matchedWords = matchedCount,
            mismatchedWords = mismatchedCount,
            missingWords = missingCount,
            extraWords = extraCount,
            accuracyPercent = accuracy,
            ayahResults = ayahResults
        )
    }

    private fun alignTokens(
        expected: List<String>,
        spoken: List<String>
    ): List<RecitedWordDiff> {
        val n = expected.size
        val m = spoken.size
        val expForms = expected.map(::buildForms)
        val spkForms = spoken.map(::buildForms)

        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) {
            for (j in m - 1 downTo 0) {
                dp[i][j] = if (formsMatch(expForms[i], spkForms[j])) {
                    1 + dp[i + 1][j + 1]
                } else {
                    maxOf(dp[i + 1][j], dp[i][j + 1])
                }
            }
        }

        val rawOps = mutableListOf<RecitedWordDiff>()
        var i = 0
        var j = 0
        while (i < n && j < m) {
            when {
                formsMatch(expForms[i], spkForms[j]) -> {
                    rawOps.add(
                        RecitedWordDiff(
                            expectedWord = expected[i],
                            spokenWord = spoken[j],
                            status = WordMatchStatus.MATCHED
                        )
                    )
                    i++
                    j++
                }
                j + 1 < m && tokensMatch(expected[i], "${spoken[j]}${spoken[j + 1]}") -> {
                    rawOps.add(
                        RecitedWordDiff(
                            expectedWord = expected[i],
                            spokenWord = "${spoken[j]} ${spoken[j + 1]}",
                            status = WordMatchStatus.MATCHED
                        )
                    )
                    i++
                    j += 2
                }
                i + 1 < n && tokensMatch("${expected[i]}${expected[i + 1]}", spoken[j]) -> {
                    rawOps.add(RecitedWordDiff(expected[i], spoken[j], WordMatchStatus.MATCHED))
                    rawOps.add(RecitedWordDiff(expected[i + 1], spoken[j], WordMatchStatus.MATCHED))
                    i += 2
                    j++
                }
                dp[i + 1][j] >= dp[i][j + 1] -> {
                    rawOps.add(
                        RecitedWordDiff(
                            expectedWord = expected[i],
                            spokenWord = null,
                            status = WordMatchStatus.MISSING
                        )
                    )
                    i++
                }
                else -> {
                    rawOps.add(
                        RecitedWordDiff(
                            expectedWord = null,
                            spokenWord = spoken[j],
                            status = WordMatchStatus.EXTRA
                        )
                    )
                    j++
                }
            }
        }
        while (i < n) {
            rawOps.add(RecitedWordDiff(expected[i], null, WordMatchStatus.MISSING))
            i++
        }
        while (j < m) {
            rawOps.add(RecitedWordDiff(null, spoken[j], WordMatchStatus.EXTRA))
            j++
        }

        val merged = mutableListOf<RecitedWordDiff>()
        var idx = 0
        while (idx < rawOps.size) {
            val curr = rawOps[idx]
            val next = rawOps.getOrNull(idx + 1)
            if (curr.status == WordMatchStatus.MISSING && next?.status == WordMatchStatus.EXTRA) {
                merged.add(
                    RecitedWordDiff(
                        expectedWord = curr.expectedWord,
                        spokenWord = next.spokenWord,
                        status = WordMatchStatus.MISMATCHED
                    )
                )
                idx += 2
            } else if (curr.status == WordMatchStatus.EXTRA && next?.status == WordMatchStatus.MISSING) {
                merged.add(
                    RecitedWordDiff(
                        expectedWord = next.expectedWord,
                        spokenWord = curr.spokenWord,
                        status = WordMatchStatus.MISMATCHED
                    )
                )
                idx += 2
            } else {
                merged.add(curr)
                idx += 1
            }
        }
        return merged
    }
}
