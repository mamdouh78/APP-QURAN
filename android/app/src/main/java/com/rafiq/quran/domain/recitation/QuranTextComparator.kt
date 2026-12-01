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

object QuranTextComparator {

    private val DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val NON_DAGGER_DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u06D6-\\u06ED\\u0640]")
    private val PUNCTUATION_REGEX = Regex("[^\\u0621-\\u064A\\s]")

    private fun canonicalCleanup(input: String): String {
        return input
            .replace('ٱ', 'ا')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace(PUNCTUATION_REGEX, " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun normalizeArabic(input: String): String {
        return canonicalCleanup(input.replace(DIACRITICS_REGEX, ""))
    }

    fun normalizeArabicWithDaggerAlif(input: String): String {
        val expanded = input
            .replace("\u0648\u0670", "ا")
            .replace("\u0649\u0670", "ا")
            .replace('\u0670', 'ا')
            .replace(NON_DAGGER_DIACRITICS_REGEX, "")
        return canonicalCleanup(expanded)
    }

    private fun stripAlPrefix(word: String): String {
        return if (word.startsWith("ال") && word.length > 3) {
            word.substring(2)
        } else if (word.startsWith("بال") || word.startsWith("وال") || word.startsWith("فال") || word.startsWith("كال") || word.startsWith("لال")) {
            if (word.length > 5) word.substring(3) else word
        } else {
            word
        }
    }

    private fun phoneticDistance(a: String, b: String): Int {
        val lenA = a.length
        val lenB = b.length
        val dp = Array(lenA + 1) { IntArray(lenB + 1) }
        for (i in 0..lenA) dp[i][0] = i
        for (j in 0..lenB) dp[0][j] = j
        for (i in 1..lenA) {
            for (j in 1..lenB) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
            }
        }
        return dp[lenA][lenB]
    }

    private fun tokensMatch(expectedWord: String, spokenWord: String): Boolean {
        val e1 = normalizeArabic(expectedWord)
        val e2 = normalizeArabicWithDaggerAlif(expectedWord)
        val s1 = normalizeArabic(spokenWord)
        val s2 = normalizeArabicWithDaggerAlif(spokenWord)
        if (e1.isEmpty() || s1.isEmpty()) return false

        if (e1 == s1 || e2 == s1 || e1 == s2 || e2 == s2) return true

        val stripE1 = stripAlPrefix(e1)
        val stripS1 = stripAlPrefix(s1)
        if (stripE1 == stripS1 && stripE1.length >= 2) return true

        val eWaw = e1.replace(Regex("وه$"), "اه").replace("وت", "ات")
        val sWaw = s1.replace(Regex("وه$"), "اه").replace("وت", "ات")
        if (eWaw == sWaw) return true

        // السماح بفرق حرف واحد في الكلمات القصيرة لمعالجة تفاوت التعرف الصوتي
        if (e1.length <= 5 && phoneticDistance(e1, s1) <= 1) return true
        if (e2.length <= 5 && phoneticDistance(e2, s1) <= 1) return true

        return false
    }

    /**
     * مقارنة حية كلمة بكلمة أثناء التسميع:
     * تُكتب الكلمات المقروءة فقط دون كشف باقي السورة، مع إبراز الكلمات الخاطئة باللون الأحمر وتوضيح الصواب فوراً.
     */
    fun compareLiveWordByWord(
        targets: List<Pair<String, Ayah>>,
        userTranscript: String
    ): LiveRecitationProgress {
        val expectedTokens = mutableListOf<Pair<Int, String>>()
        targets.forEach { (_, ayah) ->
            ayah.textUthmani.trim().split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .forEach { word -> expectedTokens.add(ayah.numberInSurah to word) }
        }

        val spokenTokens = userTranscript.trim()
            .split(Regex("\\s+"))
            .filter { normalizeArabic(it).isNotBlank() }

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

        val liveWords = mutableListOf<LiveWordItem>()
        var expIdx = 0
        var spkIdx = 0
        var outIndex = 0

        while (spkIdx < spokenTokens.size && expIdx < expectedTokens.size) {
            val spkWord = spokenTokens[spkIdx]
            val expWord = expectedTokens[expIdx].second
            val ayahNumber = expectedTokens[expIdx].first

            when {
                tokensMatch(expWord, spkWord) -> {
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
                else -> {
                    val skipOneMatch = expIdx + 1 < expectedTokens.size &&
                        tokensMatch(expectedTokens[expIdx + 1].second, spkWord)
                    val skipTwoMatch = expIdx + 2 < expectedTokens.size &&
                        tokensMatch(expectedTokens[expIdx + 2].second, spkWord)
                    val nextSpkMatchesCurrent = spkIdx + 1 < spokenTokens.size &&
                        tokensMatch(expWord, spokenTokens[spkIdx + 1])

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
            ayah.textUthmani.trim().split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .forEach { word -> expectedTokens.add(ayahIndex to word) }
        }

        val spokenTokens = userTranscript.trim()
            .split(Regex("\\s+"))
            .filter { normalizeArabic(it).isNotBlank() }

        val aligned = alignTokens(
            expected = expectedTokens.map { it.second },
            spoken = spokenTokens
        )

        // توزيع الفروقات على كل آية لعرضها بوضوح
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
        val normExpected = expected.map(::normalizeArabic)
        val normSpoken = spoken.map(::normalizeArabic)

        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) {
            for (j in m - 1 downTo 0) {
                dp[i][j] = if (normExpected[i] == normSpoken[j]) {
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
                normExpected[i] == normSpoken[j] -> {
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

        // دمج أزواج (MISSING + EXTRA) المتجاورة في MISMATCHED لتوضيح الكلمة البديلة والصواب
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
