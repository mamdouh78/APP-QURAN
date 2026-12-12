import fs from 'fs';
import path from 'path';

const filePath = path.resolve('android/app/src/main/java/com/rafiq/quran/ui/mushaf/MushafScreen.kt');
let content = fs.readFileSync(filePath, 'utf8');

// Normalize line endings to \n
content = content.replace(/\r\n/g, '\n');

// 1. Remove maxLines and overflow from Surah name Text
content = content.replace(
  `                                 Text(
                                     text = "سورة \${currentPageData.primarySurahNameAr} · ص \${state.currentPage} ▾",
                                     style = MaterialTheme.typography.titleSmall,
                                     fontWeight = FontWeight.Bold,
                                     color = MaterialTheme.colorScheme.onSurface,
                                     maxLines = 1,
                                     overflow = TextOverflow.Ellipsis
                                 )`,
  `                                 Text(
                                     text = "سورة \${currentPageData.primarySurahNameAr} · ص \${state.currentPage} ▾",
                                     style = MaterialTheme.typography.titleSmall,
                                     fontWeight = FontWeight.Bold,
                                     color = MaterialTheme.colorScheme.onSurface
                                 )`
);

// Also try flexible regex replacement for Surah name Text just in case
content = content.replace(
  /Text\(\s*text = "سورة \$\{currentPageData\.primarySurahNameAr\} · ص \$\{state\.currentPage\} ▾",\s*style = MaterialTheme\.typography\.titleSmall,\s*fontWeight = FontWeight\.Bold,\s*color = MaterialTheme\.colorScheme\.onSurface,\s*maxLines = 1,\s*overflow = TextOverflow\.Ellipsis\s*\)/g,
  `Text(\n                                     text = "سورة \${currentPageData.primarySurahNameAr} · ص \${state.currentPage} ▾",\n                                     style = MaterialTheme.typography.titleSmall,\n                                     fontWeight = FontWeight.Bold,\n                                     color = MaterialTheme.colorScheme.onSurface\n                                 )`
);

// 2. Remove "صفحة كاملة" surface button
const surfacePattern = /Surface\(\s*shape = RoundedCornerShape\(8\.dp\),\s*color = if \(\(state\.zoomScale - 1f\)\.absoluteValue < 0\.04f\) \{\s*MaterialTheme\.colorScheme\.primaryContainer\.copy\(alpha = 0\.7f\)\s*\} else \{\s*MaterialTheme\.colorScheme\.surfaceVariant\.copy\(alpha = 0\.6f\)\s*\},\s*modifier = Modifier\s*\.clip\(RoundedCornerShape\(8\.dp\)\)\s*\.clickable \{\s*bumpControlsTimer\(\)\s*viewModel\.resetZoom\(\)\s*\}\s*\) \{\s*Text\(\s*text = "صفحة كاملة",[\s\S]*?\}\s*\}/g;

content = content.replace(surfacePattern, '');

fs.writeFileSync(filePath, content, 'utf8');
console.log('Successfully updated MushafScreen.kt');
