import fs from 'fs';
import path from 'path';

const mushafScreenPath = path.resolve('android/app/src/main/java/com/rafiq/quran/ui/mushaf/MushafScreen.kt');
let content = fs.readFileSync(mushafScreenPath, 'utf8');
content = content.replace(/\r\n/g, '\n');

// 1. Optimize HorizontalPager: beyondViewportPageCount = 1, snapAnimationSpec = tween(durationMillis = 180), remove conflicting pointerInput(controlsVisible)
const oldPagerConfig = `        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 2,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(1),
                snapAnimationSpec = spring(dampingRatio = 0.92f, stiffness = 620f)
            ),
            userScrollEnabled = true,
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .pointerInput(controlsVisible) {
                    detectTapGestures(
                        onTap = {
                            if (!controlsVisible) {
                                revealControls()
                            } else {
                                viewModel.hideControls()
                            }
                        }
                    )
                }`;

const newPagerConfig = `        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(1),
                snapAnimationSpec = tween(durationMillis = 180)
            ),
            userScrollEnabled = true,
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()`;

if (content.includes(oldPagerConfig)) {
  content = content.replace(oldPagerConfig, newPagerConfig);
  console.log('Successfully updated HorizontalPager configuration');
} else {
  console.log('Old HorizontalPager config pattern not matched directly, attempting regex replacement');
  content = content.replace(
    /beyondViewportPageCount = 2,\s*flingBehavior = PagerDefaults\.flingBehavior\(\s*state = pagerState,\s*pagerSnapDistance = PagerSnapDistance\.atMost\(1\),\s*snapAnimationSpec = spring\(dampingRatio = 0\.92f, stiffness = 620f\)\s*\),\s*userScrollEnabled = true,\s*modifier = Modifier\s*\.fillMaxSize\(\)\s*\.displayCutoutPadding\(\)\s*\.pointerInput\(controlsVisible\)\s*\{\s*detectTapGestures\(\s*onTap = \{\s*if \(!controlsVisible\) \{\s*revealControls\(\)\s*\} else \{\s*viewModel\.hideControls\(\)\s*\}\s*\}\s*\)\s*\}/,
    `beyondViewportPageCount = 1,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(1),
                snapAnimationSpec = tween(durationMillis = 180)
            ),
            userScrollEnabled = true,
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()`
  );
}

// 2. Fix MADINAH_SCANNED word clicking so double tap opens quick actions and single tap toggles controls
const oldClickableInMadinah = `                                                            .clickable {
                                                                val matchAyah = pageData.ayahs.firstOrNull {
                                                                    it.surahNumber == w.surahNumber &&
                                                                        it.numberInSurah == w.ayahNumber
                                                                }
                                                                if (matchAyah != null) {
                                                                    onSelectAyahForQuickActions(matchAyah)
                                                                } else {
                                                                    onAyahOptionsRequested()
                                                                }
                                                            }`;

const newDoubleTapInMadinah = `                                                            .pointerInput(w.surahNumber, w.ayahNumber, controlsVisible) {
                                                                detectTapGestures(
                                                                    onTap = {
                                                                        if (!controlsVisible) onRevealControls() else onHideControls()
                                                                    },
                                                                    onDoubleTap = {
                                                                        val matchAyah = pageData.ayahs.firstOrNull {
                                                                            it.surahNumber == w.surahNumber &&
                                                                                it.numberInSurah == w.ayahNumber
                                                                        }
                                                                        if (matchAyah != null) {
                                                                            onSelectAyahForQuickActions(matchAyah)
                                                                        } else {
                                                                            onAyahOptionsRequested()
                                                                        }
                                                                    }
                                                                )
                                                            }`;

if (content.includes(oldClickableInMadinah)) {
  content = content.replace(oldClickableInMadinah, newDoubleTapInMadinah);
  console.log('Successfully updated MADINAH_SCANNED double tap gesture');
} else {
  console.log('Could not find oldClickableInMadinah, attempting regex');
  content = content.replace(
    /\.clickable \{\s*val matchAyah = pageData\.ayahs\.firstOrNull \{\s*it\.surahNumber == w\.surahNumber &&\s*it\.numberInSurah == w\.ayahNumber\s*\}\s*if \(matchAyah != null\) \{\s*onSelectAyahForQuickActions\(matchAyah\)\s*\} else \{\s*onAyahOptionsRequested\(\)\s*\}\s*\}/,
    `.pointerInput(w.surahNumber, w.ayahNumber, controlsVisible) {
                                                                detectTapGestures(
                                                                    onTap = {
                                                                        if (!controlsVisible) onRevealControls() else onHideControls()
                                                                    },
                                                                    onDoubleTap = {
                                                                        val matchAyah = pageData.ayahs.firstOrNull {
                                                                            it.surahNumber == w.surahNumber &&
                                                                                it.numberInSurah == w.ayahNumber
                                                                        }
                                                                        if (matchAyah != null) {
                                                                            onSelectAyahForQuickActions(matchAyah)
                                                                        } else {
                                                                            onAyahOptionsRequested()
                                                                        }
                                                                    }
                                                                )
                                                            }`
  );
}

// 3. Add floating side navigation buttons for fast page flipping on left & right
const floatingSideNavCode = `
        // أزرار التنقل الجانبية السريعة بلمسة واحدة
        if (state.currentPage > 1) {
            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                tonalElevation = 3.dp,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .clickable {
                        bumpControlsTimer()
                        viewModel.jumpToPage(state.currentPage - 1)
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "الصفحة السابقة",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (state.currentPage < 604) {
            Surface(
                shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                tonalElevation = 3.dp,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .clickable {
                        bumpControlsTimer()
                        viewModel.jumpToPage(state.currentPage + 1)
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "الصفحة التالية",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
`;

// Insert floating side nav before the top floating controls
const targetTopBar = '// الشريط العلوي العائم';
if (content.includes(targetTopBar) && !content.includes('أزرار التنقل الجانبية السريعة')) {
  content = content.replace(targetTopBar, `${floatingSideNavCode}\n        ${targetTopBar}`);
  console.log('Successfully inserted floating side navigation in MushafScreen.kt');
}

fs.writeFileSync(mushafScreenPath, content, 'utf8');
console.log('Done updating MushafScreen.kt');
