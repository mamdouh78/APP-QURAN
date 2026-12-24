export type MushafEditionId =
  | 'madinah-scanned'
  | 'madinah-digital'
  | 'tajweed-colored'
  | 'warsh'
  | 'qalun'
  | 'shubah'
  | 'dori'
  | 'soosi'
  | 'bazzi'
  | 'qunbul';

export const RIWAYAH_EDITION_SLUGS: Partial<Record<MushafEditionId, string>> = {
  warsh: 'ara-quranwarsh',
  qalun: 'ara-quranqaloon',
  shubah: 'ara-quranshouba',
  dori: 'ara-qurandoori',
  soosi: 'ara-quransoosi',
  bazzi: 'ara-quranbazzi',
  qunbul: 'ara-quranqumbul',
};

export function isRiwayahEdition(edition: MushafEditionId): boolean {
  return Boolean(RIWAYAH_EDITION_SLUGS[edition]);
}

export interface MushafPageAyahItem {
  surahNumber: number;
  surahNameAr: string;
  revelationTypeAr: string;
  numberInSurah: number;
  textUthmani: string;
  textTajweed?: string;
  page: number;
  juz: number;
}

export interface MadinahLineWord {
  text: string;
  surahNumber: number;
  numberInSurah: number;
  isEndMarker: boolean;
}

export interface MadinahPageLine {
  lineNumber: number;
  kind: 'words' | 'surah-header' | 'bismillah' | 'empty';
  surahNumber?: number;
  surahNameAr?: string;
  revelationTypeAr?: string;
  ayahCount?: number;
  words?: MadinahLineWord[];
}

export interface MushafPageLoadResult {
  edition: MushafEditionId;
  ayahs: MushafPageAyahItem[];
  madinahLines: MadinahPageLine[] | null;
}

export interface MushafPageItem {
  pageNumber: number;
  juz: number;
  hizb: number;
  primarySurahNumber: number;
  primarySurahNameAr: string;
  ayahs: MushafPageAyahItem[];
}

export interface SurahDirectoryEntry {
  number: number;
  nameAr: string;
  typeAr: string;
  startPage: number;
  ayahCount: number;
}

export const FULL_SURAH_DIRECTORY: SurahDirectoryEntry[] = [
  { number: 1, nameAr: 'الفاتحة', typeAr: 'مكية', startPage: 1, ayahCount: 7 },
  { number: 2, nameAr: 'البقرة', typeAr: 'مدنية', startPage: 2, ayahCount: 286 },
  { number: 3, nameAr: 'آل عمران', typeAr: 'مدنية', startPage: 50, ayahCount: 200 },
  { number: 4, nameAr: 'النساء', typeAr: 'مدنية', startPage: 77, ayahCount: 176 },
  { number: 5, nameAr: 'المائدة', typeAr: 'مدنية', startPage: 106, ayahCount: 120 },
  { number: 6, nameAr: 'الأنعام', typeAr: 'مكية', startPage: 128, ayahCount: 165 },
  { number: 7, nameAr: 'الأعراف', typeAr: 'مكية', startPage: 151, ayahCount: 206 },
  { number: 8, nameAr: 'الأنفال', typeAr: 'مدنية', startPage: 177, ayahCount: 75 },
  { number: 9, nameAr: 'التوبة', typeAr: 'مدنية', startPage: 187, ayahCount: 129 },
  { number: 10, nameAr: 'يونس', typeAr: 'مكية', startPage: 208, ayahCount: 109 },
  { number: 11, nameAr: 'هود', typeAr: 'مكية', startPage: 221, ayahCount: 123 },
  { number: 12, nameAr: 'يوسف', typeAr: 'مكية', startPage: 235, ayahCount: 111 },
  { number: 13, nameAr: 'الرعد', typeAr: 'مدنية', startPage: 249, ayahCount: 43 },
  { number: 14, nameAr: 'إبراهيم', typeAr: 'مكية', startPage: 255, ayahCount: 52 },
  { number: 15, nameAr: 'الحجر', typeAr: 'مكية', startPage: 262, ayahCount: 99 },
  { number: 16, nameAr: 'النحل', typeAr: 'مكية', startPage: 267, ayahCount: 128 },
  { number: 17, nameAr: 'الإسراء', typeAr: 'مكية', startPage: 282, ayahCount: 111 },
  { number: 18, nameAr: 'الكهف', typeAr: 'مكية', startPage: 293, ayahCount: 110 },
  { number: 19, nameAr: 'مريم', typeAr: 'مكية', startPage: 305, ayahCount: 98 },
  { number: 20, nameAr: 'طه', typeAr: 'مكية', startPage: 312, ayahCount: 135 },
  { number: 21, nameAr: 'الأنبياء', typeAr: 'مكية', startPage: 322, ayahCount: 112 },
  { number: 22, nameAr: 'الحج', typeAr: 'مدنية', startPage: 332, ayahCount: 78 },
  { number: 23, nameAr: 'المؤمنون', typeAr: 'مكية', startPage: 342, ayahCount: 118 },
  { number: 24, nameAr: 'النور', typeAr: 'مدنية', startPage: 350, ayahCount: 64 },
  { number: 25, nameAr: 'الفرقان', typeAr: 'مكية', startPage: 359, ayahCount: 77 },
  { number: 26, nameAr: 'الشعراء', typeAr: 'مكية', startPage: 367, ayahCount: 227 },
  { number: 27, nameAr: 'النمل', typeAr: 'مكية', startPage: 377, ayahCount: 93 },
  { number: 28, nameAr: 'القصص', typeAr: 'مكية', startPage: 385, ayahCount: 88 },
  { number: 29, nameAr: 'العنكبوت', typeAr: 'مكية', startPage: 396, ayahCount: 69 },
  { number: 30, nameAr: 'الروم', typeAr: 'مكية', startPage: 404, ayahCount: 60 },
  { number: 31, nameAr: 'لقمان', typeAr: 'مكية', startPage: 411, ayahCount: 34 },
  { number: 32, nameAr: 'السجدة', typeAr: 'مكية', startPage: 415, ayahCount: 30 },
  { number: 33, nameAr: 'الأحزاب', typeAr: 'مدنية', startPage: 418, ayahCount: 73 },
  { number: 34, nameAr: 'سبأ', typeAr: 'مكية', startPage: 428, ayahCount: 54 },
  { number: 35, nameAr: 'فاطر', typeAr: 'مكية', startPage: 434, ayahCount: 45 },
  { number: 36, nameAr: 'يس', typeAr: 'مكية', startPage: 440, ayahCount: 83 },
  { number: 37, nameAr: 'الصافات', typeAr: 'مكية', startPage: 446, ayahCount: 182 },
  { number: 38, nameAr: 'ص', typeAr: 'مكية', startPage: 453, ayahCount: 88 },
  { number: 39, nameAr: 'الزمر', typeAr: 'مكية', startPage: 458, ayahCount: 75 },
  { number: 40, nameAr: 'غافر', typeAr: 'مكية', startPage: 467, ayahCount: 85 },
  { number: 41, nameAr: 'فصلت', typeAr: 'مكية', startPage: 477, ayahCount: 54 },
  { number: 42, nameAr: 'الشورى', typeAr: 'مكية', startPage: 483, ayahCount: 53 },
  { number: 43, nameAr: 'الزخرف', typeAr: 'مكية', startPage: 489, ayahCount: 89 },
  { number: 44, nameAr: 'الدخان', typeAr: 'مكية', startPage: 496, ayahCount: 59 },
  { number: 45, nameAr: 'الجاثية', typeAr: 'مكية', startPage: 499, ayahCount: 37 },
  { number: 46, nameAr: 'الأحقاف', typeAr: 'مكية', startPage: 502, ayahCount: 35 },
  { number: 47, nameAr: 'محمد', typeAr: 'مدنية', startPage: 507, ayahCount: 38 },
  { number: 48, nameAr: 'الفتح', typeAr: 'مدنية', startPage: 511, ayahCount: 29 },
  { number: 49, nameAr: 'الحجرات', typeAr: 'مدنية', startPage: 515, ayahCount: 18 },
  { number: 50, nameAr: 'ق', typeAr: 'مكية', startPage: 518, ayahCount: 45 },
  { number: 51, nameAr: 'الذاريات', typeAr: 'مكية', startPage: 520, ayahCount: 60 },
  { number: 52, nameAr: 'الطور', typeAr: 'مكية', startPage: 523, ayahCount: 49 },
  { number: 53, nameAr: 'النجم', typeAr: 'مكية', startPage: 526, ayahCount: 62 },
  { number: 54, nameAr: 'القمر', typeAr: 'مكية', startPage: 528, ayahCount: 55 },
  { number: 55, nameAr: 'الرحمن', typeAr: 'مدنية', startPage: 531, ayahCount: 78 },
  { number: 56, nameAr: 'الواقعة', typeAr: 'مكية', startPage: 534, ayahCount: 96 },
  { number: 57, nameAr: 'الحديد', typeAr: 'مدنية', startPage: 537, ayahCount: 29 },
  { number: 58, nameAr: 'المجادلة', typeAr: 'مدنية', startPage: 542, ayahCount: 22 },
  { number: 59, nameAr: 'الحشر', typeAr: 'مدنية', startPage: 545, ayahCount: 24 },
  { number: 60, nameAr: 'الممتحنة', typeAr: 'مدنية', startPage: 549, ayahCount: 13 },
  { number: 61, nameAr: 'الصف', typeAr: 'مدنية', startPage: 551, ayahCount: 14 },
  { number: 62, nameAr: 'الجمعة', typeAr: 'مدنية', startPage: 553, ayahCount: 11 },
  { number: 63, nameAr: 'المنافقون', typeAr: 'مدنية', startPage: 554, ayahCount: 11 },
  { number: 64, nameAr: 'التغابن', typeAr: 'مدنية', startPage: 556, ayahCount: 18 },
  { number: 65, nameAr: 'الطلاق', typeAr: 'مدنية', startPage: 558, ayahCount: 12 },
  { number: 66, nameAr: 'التحريم', typeAr: 'مدنية', startPage: 560, ayahCount: 12 },
  { number: 67, nameAr: 'الملك', typeAr: 'مكية', startPage: 562, ayahCount: 30 },
  { number: 68, nameAr: 'القلم', typeAr: 'مكية', startPage: 564, ayahCount: 52 },
  { number: 69, nameAr: 'الحاقة', typeAr: 'مكية', startPage: 566, ayahCount: 52 },
  { number: 70, nameAr: 'المعارج', typeAr: 'مكية', startPage: 568, ayahCount: 44 },
  { number: 71, nameAr: 'نوح', typeAr: 'مكية', startPage: 570, ayahCount: 28 },
  { number: 72, nameAr: 'الجن', typeAr: 'مكية', startPage: 572, ayahCount: 28 },
  { number: 73, nameAr: 'المزمل', typeAr: 'مكية', startPage: 574, ayahCount: 20 },
  { number: 74, nameAr: 'المدثر', typeAr: 'مكية', startPage: 575, ayahCount: 56 },
  { number: 75, nameAr: 'القيامة', typeAr: 'مكية', startPage: 577, ayahCount: 40 },
  { number: 76, nameAr: 'الإنسان', typeAr: 'مدنية', startPage: 578, ayahCount: 31 },
  { number: 77, nameAr: 'المرسلات', typeAr: 'مكية', startPage: 580, ayahCount: 50 },
  { number: 78, nameAr: 'النبأ', typeAr: 'مكية', startPage: 582, ayahCount: 40 },
  { number: 79, nameAr: 'النازعات', typeAr: 'مكية', startPage: 583, ayahCount: 46 },
  { number: 80, nameAr: 'عبس', typeAr: 'مكية', startPage: 585, ayahCount: 42 },
  { number: 81, nameAr: 'التكوير', typeAr: 'مكية', startPage: 586, ayahCount: 29 },
  { number: 82, nameAr: 'الانفطار', typeAr: 'مكية', startPage: 587, ayahCount: 19 },
  { number: 83, nameAr: 'المطففين', typeAr: 'مكية', startPage: 587, ayahCount: 36 },
  { number: 84, nameAr: 'الانشقاق', typeAr: 'مكية', startPage: 589, ayahCount: 25 },
  { number: 85, nameAr: 'البروج', typeAr: 'مكية', startPage: 590, ayahCount: 22 },
  { number: 86, nameAr: 'الطارق', typeAr: 'مكية', startPage: 591, ayahCount: 17 },
  { number: 87, nameAr: 'الأعلى', typeAr: 'مكية', startPage: 591, ayahCount: 19 },
  { number: 88, nameAr: 'الغاشية', typeAr: 'مكية', startPage: 592, ayahCount: 26 },
  { number: 89, nameAr: 'الفجر', typeAr: 'مكية', startPage: 593, ayahCount: 30 },
  { number: 90, nameAr: 'البلد', typeAr: 'مكية', startPage: 594, ayahCount: 20 },
  { number: 91, nameAr: 'الشمس', typeAr: 'مكية', startPage: 595, ayahCount: 15 },
  { number: 92, nameAr: 'الليل', typeAr: 'مكية', startPage: 595, ayahCount: 21 },
  { number: 93, nameAr: 'الضحى', typeAr: 'مكية', startPage: 596, ayahCount: 11 },
  { number: 94, nameAr: 'الشرح', typeAr: 'مكية', startPage: 596, ayahCount: 8 },
  { number: 95, nameAr: 'التين', typeAr: 'مكية', startPage: 597, ayahCount: 8 },
  { number: 96, nameAr: 'العلق', typeAr: 'مكية', startPage: 597, ayahCount: 19 },
  { number: 97, nameAr: 'القدر', typeAr: 'مكية', startPage: 598, ayahCount: 5 },
  { number: 98, nameAr: 'البينة', typeAr: 'مدنية', startPage: 598, ayahCount: 8 },
  { number: 99, nameAr: 'الزلزلة', typeAr: 'مدنية', startPage: 599, ayahCount: 8 },
  { number: 100, nameAr: 'العاديات', typeAr: 'مكية', startPage: 599, ayahCount: 11 },
  { number: 101, nameAr: 'القارعة', typeAr: 'مكية', startPage: 600, ayahCount: 11 },
  { number: 102, nameAr: 'التكاثر', typeAr: 'مكية', startPage: 600, ayahCount: 8 },
  { number: 103, nameAr: 'العصر', typeAr: 'مكية', startPage: 601, ayahCount: 3 },
  { number: 104, nameAr: 'الهمزة', typeAr: 'مكية', startPage: 601, ayahCount: 9 },
  { number: 105, nameAr: 'الفيل', typeAr: 'مكية', startPage: 601, ayahCount: 5 },
  { number: 106, nameAr: 'قريش', typeAr: 'مكية', startPage: 602, ayahCount: 4 },
  { number: 107, nameAr: 'الماعون', typeAr: 'مكية', startPage: 602, ayahCount: 7 },
  { number: 108, nameAr: 'الكوثر', typeAr: 'مكية', startPage: 602, ayahCount: 3 },
  { number: 109, nameAr: 'الكافرون', typeAr: 'مكية', startPage: 603, ayahCount: 6 },
  { number: 110, nameAr: 'النصر', typeAr: 'مدنية', startPage: 603, ayahCount: 3 },
  { number: 111, nameAr: 'المسد', typeAr: 'مكية', startPage: 603, ayahCount: 5 },
  { number: 112, nameAr: 'الإخلاص', typeAr: 'مكية', startPage: 604, ayahCount: 4 },
  { number: 113, nameAr: 'الفلق', typeAr: 'مكية', startPage: 604, ayahCount: 5 },
  { number: 114, nameAr: 'الناس', typeAr: 'مكية', startPage: 604, ayahCount: 6 },
];

const DB_NAME = 'rafiq_mushaf_db';
const STORE_NAME = 'mushaf_pages';
const DB_VERSION = 1;

function openMushafDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME, { keyPath: 'pageNumber' });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export async function loadCachedMushafPages(): Promise<Record<number, MushafPageItem>> {
  if (typeof indexedDB === 'undefined') return {};
  try {
    const db = await openMushafDb();
    return await new Promise((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readonly');
      const store = tx.objectStore(STORE_NAME);
      const req = store.getAll();
      req.onsuccess = () => {
        const map: Record<number, MushafPageItem> = {};
        for (const item of req.result as MushafPageItem[]) {
          map[item.pageNumber] = item;
        }
        resolve(map);
      };
      req.onerror = () => reject(req.error);
    });
  } catch {
    return {};
  }
}

export async function saveCachedMushafPages(pages: MushafPageItem[]): Promise<void> {
  if (typeof indexedDB === 'undefined') return;
  const db = await openMushafDb();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readwrite');
    const store = tx.objectStore(STORE_NAME);
    store.clear();
    for (const p of pages) {
      store.put(p);
    }
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function clearCachedMushafPages(): Promise<void> {
  if (typeof indexedDB === 'undefined') return;
  const db = await openMushafDb();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readwrite');
    tx.objectStore(STORE_NAME).clear();
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function fetchAndStoreFullMushaf(
  onProgress: (percent: number) => void
): Promise<Record<number, MushafPageItem>> {
  onProgress(15);
  const res = await fetch('https://api.alquran.cloud/v1/quran/quran-uthmani');
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}`);
  }
  onProgress(50);
  const json = await res.json();
  const surahs: Array<{
    number: number;
    name: string;
    revelationType: string;
    ayahs: Array<{
      numberInSurah: number;
      text: string;
      page: number;
      juz: number;
      hizbQuarter?: number;
    }>;
  }> = json?.data?.surahs ?? [];

  if (surahs.length === 0) {
    throw new Error('Empty Quran response');
  }

  const grouped = new Map<number, MushafPageAyahItem[]>();
  for (const s of surahs) {
    const cleanName = s.name.replace(/^سُورَةُ\s+/, '').replace(/^سورة\s+/, '').trim();
    const revType = s.revelationType?.toLowerCase() === 'medinan' ? 'مدنية' : 'مكية';
    for (const a of s.ayahs) {
      const list = grouped.get(a.page) ?? [];
      list.push({
        surahNumber: s.number,
        surahNameAr: cleanName,
        revelationTypeAr: revType,
        numberInSurah: a.numberInSurah,
        textUthmani: stripLeadingBismillah(s.number, a.numberInSurah, a.text),
        page: a.page,
        juz: a.juz,
      });
      grouped.set(a.page, list);
    }
  }

  onProgress(80);
  const pages: MushafPageItem[] = Array.from(grouped.entries())
    .sort((a, b) => a[0] - b[0])
    .map(([pageNumber, ayahs]) => {
      const first = ayahs[0];
      return {
        pageNumber,
        juz: first.juz,
        hizb: Math.min(60, Math.max(1, Math.ceil(pageNumber / 10))),
        primarySurahNumber: first.surahNumber,
        primarySurahNameAr: first.surahNameAr,
        ayahs,
      };
    });

  await saveCachedMushafPages(pages);
  onProgress(100);

  const map: Record<number, MushafPageItem> = {};
  for (const p of pages) {
    map[p.pageNumber] = p;
  }
  return map;
}

const singleSurahMemoryCache = new Map<number, MushafPageAyahItem[]>();
const singlePageMemoryCache = new Map<number, MushafPageAyahItem[]>();

export function stripLeadingBismillah(surahNumber: number, ayahNumber: number, text: string): string {
  if (surahNumber === 1 || surahNumber === 9 || ayahNumber !== 1) return text;
  if (!text) return '';
  // Normalize without tashkeel to detect Bismillah at the start
  const withoutTashkeel = text
    .replace(/[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]/g, '')
    .replace(/\u0671/g, 'ا')
    .trim();

  if (/^بسم\s+الله\s+الرحمن\s+الرحيم/u.test(withoutTashkeel)) {
    // The Bismillah is exactly the first 4 whitespace-separated tokens
    const tokens = text.trim().split(/\s+/);
    if (tokens.length >= 4) {
      const remainder = tokens.slice(4).join(' ').trim();
      if (remainder.length > 0) return remainder;
    }
  }

  // Regex fallback for any ligature or special Uthmani representations
  let cleaned = text
    .replace(/^(?:بِسۡمِ|بِسْمِ|بسم)\s+(?:ٱللَّهِ|ٱللَّهِ|ٱللَّهِ|اللَّهِ|اللَّهِ|الله)\s+(?:ٱلرَّحْمَٰنِ|ٱلرَّحۡمَٰنِ|ٱلرَّحْمَـٰنِ|ٱلرَّحْمَنِ|الرَّحْمَنِ|الرحمن)\s+(?:ٱلرَّحِيمِ|ٱلرَّحِيمِ|ٱلرَّحِیمِ|الرَّحِيمِ|الرحيم)[\sـ]*/u, '');
  return cleaned.trim().length > 0 ? cleaned.trim() : text;
}

export function stripLeadingBismillahIfNeeded(surahNumber: number, ayahNumber: number, text: string): string {
  return stripLeadingBismillah(surahNumber, ayahNumber, text);
}

export async function fetchSurahAyahs(
  surahNumber: number,
  downloadedMushafPages: Record<number, MushafPageItem>
): Promise<MushafPageAyahItem[]> {
  const cachedPages = Object.values(downloadedMushafPages);
  if (cachedPages.length > 0) {
    const fromFullMushaf = cachedPages
      .flatMap((p) => p.ayahs)
      .filter((a) => a.surahNumber === surahNumber)
      .sort((a, b) => a.numberInSurah - b.numberInSurah)
      .map((a) => ({
        ...a,
        textUthmani: stripLeadingBismillahIfNeeded(surahNumber, a.numberInSurah, a.textUthmani),
      }));
    if (fromFullMushaf.length > 0) {
      return fromFullMushaf;
    }
  }

  const memHit = singleSurahMemoryCache.get(surahNumber);
  if (memHit && memHit.length > 0) {
    return memHit;
  }

  const dirEntry = FULL_SURAH_DIRECTORY.find((s) => s.number === surahNumber);
  const res = await fetch(`https://api.alquran.cloud/v1/surah/${surahNumber}/quran-uthmani`);
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}`);
  }
  const json = await res.json();
  const s = json?.data;
  const cleanName =
    (typeof s?.name === 'string'
      ? s.name.replace(/^سُورَةُ\s+/, '').replace(/^سورة\s+/, '').trim()
      : undefined) ||
    dirEntry?.nameAr ||
    `سورة ${surahNumber}`;
  const revType =
    s?.revelationType?.toLowerCase() === 'medinan' ? 'مدنية' : dirEntry?.typeAr ?? 'مكية';

  const rawAyahs: Array<{
    numberInSurah: number;
    text: string;
    page: number;
    juz: number;
  }> = s?.ayahs ?? [];

  const mapped: MushafPageAyahItem[] = rawAyahs.map((a) => ({
    surahNumber,
    surahNameAr: cleanName,
    revelationTypeAr: revType,
    numberInSurah: a.numberInSurah,
    textUthmani: stripLeadingBismillahIfNeeded(surahNumber, a.numberInSurah, a.text),
    page: a.page,
    juz: a.juz,
  }));

  if (mapped.length > 0) {
    singleSurahMemoryCache.set(surahNumber, mapped);
  }
  return mapped;
}

export async function fetchPageAyahs(
  pageNumber: number,
  downloadedMushafPages: Record<number, MushafPageItem>
): Promise<MushafPageAyahItem[]> {
  const safePage = Math.min(604, Math.max(1, pageNumber));
  const localPage = downloadedMushafPages[safePage];
  if (localPage && localPage.ayahs.length > 0) {
    return localPage.ayahs.map((a) => ({
      ...a,
      textUthmani: stripLeadingBismillahIfNeeded(a.surahNumber, a.numberInSurah, a.textUthmani),
    }));
  }

  const memHit = singlePageMemoryCache.get(safePage);
  if (memHit && memHit.length > 0) {
    return memHit;
  }

  const res = await fetch(`https://api.alquran.cloud/v1/page/${safePage}/quran-uthmani`);
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}`);
  }
  const json = await res.json();
  const rawAyahs: Array<{
    numberInSurah: number;
    text: string;
    page: number;
    juz: number;
    surah?: { number?: number; name?: string; revelationType?: string };
  }> = json?.data?.ayahs ?? [];

  const mapped: MushafPageAyahItem[] = rawAyahs.map((a) => {
    const surahNumber = a.surah?.number ?? 1;
    const dirEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === surahNumber);
    const cleanName =
      (typeof a.surah?.name === 'string'
        ? a.surah.name.replace(/^سُورَةُ\s+/, '').replace(/^سورة\s+/, '').trim()
        : undefined) ||
      dirEntry?.nameAr ||
      `سورة ${surahNumber}`;
    const revType =
      a.surah?.revelationType?.toLowerCase() === 'medinan' ? 'مدنية' : dirEntry?.typeAr ?? 'مكية';
    return {
      surahNumber,
      surahNameAr: cleanName,
      revelationTypeAr: revType,
      numberInSurah: a.numberInSurah,
      textUthmani: stripLeadingBismillahIfNeeded(surahNumber, a.numberInSurah, a.text),
      page: a.page ?? safePage,
      juz: a.juz ?? 1,
    };
  });

  if (mapped.length > 0) {
    singlePageMemoryCache.set(safePage, mapped);
  }
  return mapped;
}

export interface TajweedTextSegment {
  text: string;
  rule: 'normal' | 'madd' | 'ghunnah' | 'qalqalah' | 'silent';
  label?: string;
}

const TAJWEED_RULE_REGEX = /\[([a-zA-Z]+)(?::\d+)?\[([^\[\]]*)\]/g;

export function stripTajweedTags(input: string): string {
  if (!input) return '';
  let out = input;
  let guard = 0;
  while (out.includes('[') && guard < 4) {
    out = out.replace(TAJWEED_RULE_REGEX, '$2');
    guard++;
  }
  return out;
}

function mapTajweedCode(code: string): {
  rule: TajweedTextSegment['rule'];
  label: string;
} {
  switch (code) {
    case 'm':
    case 'o':
    case 'p':
    case 'n':
      return { rule: 'madd', label: 'مد' };
    case 'g':
    case 'a':
    case 'f':
    case 'c':
    case 'w':
    case 'i':
      return { rule: 'ghunnah', label: 'غنة / إخفاء / إدغام' };
    case 'q':
      return { rule: 'qalqalah', label: 'قلقلة' };
    case 'h':
    case 's':
    case 'l':
    case 'u':
      return { rule: 'silent', label: 'وصل / لا يُنطق' };
    default:
      return { rule: 'normal', label: '' };
  }
}

export function parseTajweedSegments(input: string): TajweedTextSegment[] {
  if (!input) return [];
  const segments: TajweedTextSegment[] = [];
  let lastIndex = 0;
  const regex = new RegExp(TAJWEED_RULE_REGEX.source, 'g');
  let match: RegExpExecArray | null;

  while ((match = regex.exec(input)) !== null) {
    if (match.index > lastIndex) {
      segments.push({
        text: input.slice(lastIndex, match.index),
        rule: 'normal',
      });
    }
    const mapped = mapTajweedCode(match[1]);
    segments.push({
      text: match[2],
      rule: mapped.rule,
      label: mapped.label,
    });
    lastIndex = regex.lastIndex;
  }

  if (lastIndex < input.length) {
    segments.push({
      text: input.slice(lastIndex),
      rule: 'normal',
    });
  }
  return segments;
}

const madinahPageMemoryCache = new Map<number, { ayahs: MushafPageAyahItem[]; lines: MadinahPageLine[] }>();
const tajweedPageMemoryCache = new Map<number, MushafPageAyahItem[]>();
const riwayahSurahMemoryCache = new Map<string, Map<number, string>>();
const riwayahPageMemoryCache = new Map<string, MushafPageAyahItem[]>();
const inflightPageRequests = new Map<string, Promise<MushafPageLoadResult>>();

async function fetchMadinah15LinePage(
  safePage: number,
  downloadedMushafPages: Record<number, MushafPageItem>
): Promise<{ ayahs: MushafPageAyahItem[]; lines: MadinahPageLine[] | null }> {
  const memHit = madinahPageMemoryCache.get(safePage);
  if (memHit) {
    return { ayahs: memHit.ayahs, lines: memHit.lines };
  }

  try {
    const res = await fetch(
      `https://api.quran.com/api/v4/verses/by_page/${safePage}?words=true&word_fields=text_uthmani,line_number`
    );
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const json = await res.json();
    const verses: Array<{
      verse_key: string;
      verse_number: number;
      juz_number: number;
      page_number: number;
      words: Array<{
        text_uthmani?: string;
        line_number?: number;
        char_type_name?: string;
      }>;
    }> = json?.verses ?? [];

    if (verses.length === 0) throw new Error('Empty Madinah verses');

    const wordsByLine = new Map<number, MadinahLineWord[]>();
    const surahHeaderLines = new Map<number, { surahNumber: number; surahNameAr: string; revelationTypeAr: string; ayahCount: number }>();
    const bismillahLines = new Set<number>();
    const ayahs: MushafPageAyahItem[] = [];

    for (const v of verses) {
      const [sStr] = (v.verse_key ?? '1:1').split(':');
      const surahNumber = Number(sStr) || 1;
      const dirEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === surahNumber);
      const surahNameAr = dirEntry?.nameAr ?? `سورة ${surahNumber}`;
      const revelationTypeAr = dirEntry?.typeAr ?? 'مكية';

      const ayahWords: string[] = [];
      let firstLineForVerse: number | null = null;

      for (const w of v.words ?? []) {
        const lineNum = Number(w.line_number) || 1;
        if (firstLineForVerse === null) firstLineForVerse = lineNum;
        const rawText = (w.text_uthmani ?? '').trim();
        const isEndMarker = w.char_type_name === 'end';
        if (!isEndMarker && rawText) {
          ayahWords.push(rawText);
        }
        const lineArr = wordsByLine.get(lineNum) ?? [];
        lineArr.push({
          text: rawText,
          surahNumber,
          numberInSurah: v.verse_number,
          isEndMarker,
        });
        wordsByLine.set(lineNum, lineArr);
      }

      if (v.verse_number === 1 && firstLineForVerse !== null) {
        if (surahNumber === 1 || surahNumber === 9) {
          const headerLine = Math.max(1, firstLineForVerse - 1);
          if (!wordsByLine.has(headerLine)) {
            surahHeaderLines.set(headerLine, {
              surahNumber,
              surahNameAr,
              revelationTypeAr,
              ayahCount: dirEntry?.ayahCount ?? 0,
            });
          }
        } else {
          const bismLine = firstLineForVerse - 1;
          const headerLine = firstLineForVerse - 2;
          if (headerLine >= 1 && !wordsByLine.has(headerLine)) {
            surahHeaderLines.set(headerLine, {
              surahNumber,
              surahNameAr,
              revelationTypeAr,
              ayahCount: dirEntry?.ayahCount ?? 0,
            });
          }
          if (bismLine >= 1 && !wordsByLine.has(bismLine)) {
            bismillahLines.add(bismLine);
          }
        }
      }

      ayahs.push({
        surahNumber,
        surahNameAr,
        revelationTypeAr,
        numberInSurah: v.verse_number,
        textUthmani: ayahWords.join(' '),
        page: v.page_number ?? safePage,
        juz: v.juz_number ?? 1,
      });
    }

    const totalLines = safePage <= 2 ? 8 : 15;
    const lines: MadinahPageLine[] = [];
    for (let ln = 1; ln <= totalLines; ln++) {
      const header = surahHeaderLines.get(ln);
      if (header) {
        lines.push({
          lineNumber: ln,
          kind: 'surah-header',
          ...header,
        });
      } else if (bismillahLines.has(ln)) {
        lines.push({
          lineNumber: ln,
          kind: 'bismillah',
        });
      } else {
        const wList = wordsByLine.get(ln);
        if (wList && wList.length > 0) {
          lines.push({
            lineNumber: ln,
            kind: 'words',
            words: wList,
          });
        } else {
          lines.push({
            lineNumber: ln,
            kind: 'empty',
          });
        }
      }
    }

    // Trim trailing empty lines on short pages like Al-Fatiha (page 1)
    while (lines.length > 0 && lines[lines.length - 1].kind === 'empty') {
      lines.pop();
    }

    madinahPageMemoryCache.set(safePage, { ayahs, lines });
    if (ayahs.length > 0 && !singlePageMemoryCache.has(safePage)) {
      singlePageMemoryCache.set(safePage, ayahs);
    }
    return { ayahs, lines };
  } catch {
    const fallbackAyahs = await fetchPageAyahs(safePage, downloadedMushafPages);
    return { ayahs: fallbackAyahs, lines: null };
  }
}

async function fetchTajweedPage(
  safePage: number,
  downloadedMushafPages: Record<number, MushafPageItem>
): Promise<MushafPageAyahItem[]> {
  const memHit = tajweedPageMemoryCache.get(safePage);
  if (memHit && memHit.length > 0) return memHit;

  try {
    const res = await fetch(`https://api.alquran.cloud/v1/page/${safePage}/quran-tajweed`);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const json = await res.json();
    const rawAyahs: Array<{
      numberInSurah: number;
      text: string;
      page: number;
      juz: number;
      surah?: { number?: number; name?: string; revelationType?: string };
    }> = json?.data?.ayahs ?? [];

    const mapped: MushafPageAyahItem[] = rawAyahs.map((a) => {
      const surahNumber = a.surah?.number ?? 1;
      const dirEntry = FULL_SURAH_DIRECTORY.find((d) => d.number === surahNumber);
      const cleanName =
        (typeof a.surah?.name === 'string'
          ? a.surah.name.replace(/^سُورَةُ\s+/, '').replace(/^سورة\s+/, '').trim()
          : undefined) ||
        dirEntry?.nameAr ||
        `سورة ${surahNumber}`;
      const revType =
        a.surah?.revelationType?.toLowerCase() === 'medinan' ? 'مدنية' : dirEntry?.typeAr ?? 'مكية';
      const plain = stripLeadingBismillahIfNeeded(
        surahNumber,
        a.numberInSurah,
        stripTajweedTags(a.text)
      );
      return {
        surahNumber,
        surahNameAr: cleanName,
        revelationTypeAr: revType,
        numberInSurah: a.numberInSurah,
        textUthmani: plain,
        textTajweed: a.text,
        page: a.page ?? safePage,
        juz: a.juz ?? 1,
      };
    });

    if (mapped.length > 0) {
      tajweedPageMemoryCache.set(safePage, mapped);
    }
    return mapped;
  } catch {
    return fetchPageAyahs(safePage, downloadedMushafPages);
  }
}

async function fetchRiwayahSurahMap(
  editionSlug: string,
  surahNumber: number
): Promise<Map<number, string>> {
  const cacheKey = `${editionSlug}_${surahNumber}`;
  const cached = riwayahSurahMemoryCache.get(cacheKey);
  if (cached) return cached;

  const res = await fetch(
    `https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/${editionSlug}/${surahNumber}.json`
  );
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  const json = await res.json();
  const chapter: Array<{ verse: number; text: string }> = json?.chapter ?? [];
  const map = new Map<number, string>();
  for (const item of chapter) {
    map.set(item.verse, (item.text ?? '').replace(/\u200f/g, '').trim());
  }
  riwayahSurahMemoryCache.set(cacheKey, map);
  return map;
}

export function getCachedPageByEditionSync(
  pageNumber: number,
  edition: MushafEditionId,
  downloadedMushafPages: Record<number, MushafPageItem>
): MushafPageLoadResult | null {
  const safePage = Math.min(604, Math.max(1, pageNumber));

  if (edition === 'madinah-scanned') {
    const memHit = madinahPageMemoryCache.get(safePage);
    if (memHit && memHit.ayahs.length > 0) {
      return {
        edition,
        ayahs: memHit.ayahs,
        madinahLines: memHit.lines,
      };
    }
    return null;
  }

  if (edition === 'tajweed-colored') {
    const memHit = tajweedPageMemoryCache.get(safePage);
    if (memHit && memHit.length > 0) {
      return {
        edition,
        ayahs: memHit,
        madinahLines: null,
      };
    }
    return null;
  }

  if (isRiwayahEdition(edition)) {
    const riwayahHit = riwayahPageMemoryCache.get(`${edition}_${safePage}`);
    if (riwayahHit && riwayahHit.length > 0) {
      return {
        edition,
        ayahs: riwayahHit,
        madinahLines: null,
      };
    }
    return null;
  }

  const localPage = downloadedMushafPages[safePage];
  if (localPage && localPage.ayahs.length > 0) {
    return {
      edition,
      ayahs: localPage.ayahs.map((a) => ({
        ...a,
        textUthmani: stripLeadingBismillahIfNeeded(a.surahNumber, a.numberInSurah, a.textUthmani),
      })),
      madinahLines: null,
    };
  }

  const singleHit = singlePageMemoryCache.get(safePage);
  if (singleHit && singleHit.length > 0) {
    return {
      edition,
      ayahs: singleHit,
      madinahLines: null,
    };
  }

  return null;
}

export async function fetchPageByEdition(
  pageNumber: number,
  edition: MushafEditionId,
  downloadedMushafPages: Record<number, MushafPageItem>
): Promise<MushafPageLoadResult> {
  const safePage = Math.min(604, Math.max(1, pageNumber));
  const syncHit = getCachedPageByEditionSync(safePage, edition, downloadedMushafPages);
  if (syncHit) return syncHit;

  const inflightKey = `${edition}_${safePage}`;
  const existingPromise = inflightPageRequests.get(inflightKey);
  if (existingPromise) return existingPromise;

  const promise = (async (): Promise<MushafPageLoadResult> => {
    if (edition === 'madinah-scanned') {
      const res = await fetchMadinah15LinePage(safePage, downloadedMushafPages);
      return {
        edition,
        ayahs: res.ayahs,
        madinahLines: res.lines,
      };
    }

    if (edition === 'tajweed-colored') {
      const ayahs = await fetchTajweedPage(safePage, downloadedMushafPages);
      return {
        edition,
        ayahs,
        madinahLines: null,
      };
    }

    const baseAyahs = await fetchPageAyahs(safePage, downloadedMushafPages);

    const riwayahSlug = RIWAYAH_EDITION_SLUGS[edition];
    if (riwayahSlug) {
      const slug = riwayahSlug;
      const distinctSurahs = Array.from(new Set(baseAyahs.map((a) => a.surahNumber)));
      try {
        const surahMaps = new Map<number, Map<number, string>>();
        await Promise.all(
          distinctSurahs.map(async (sNum) => {
            const map = await fetchRiwayahSurahMap(slug, sNum);
            surahMaps.set(sNum, map);
          })
        );
        const replaced = baseAyahs.map((a) => {
          const sMap = surahMaps.get(a.surahNumber);
          const riwayahText = sMap?.get(a.numberInSurah);
          return riwayahText
            ? {
                ...a,
                textUthmani: stripLeadingBismillahIfNeeded(
                  a.surahNumber,
                  a.numberInSurah,
                  riwayahText
                ),
              }
            : a;
        });
        if (replaced.length > 0) {
          riwayahPageMemoryCache.set(`${edition}_${safePage}`, replaced);
        }
        return {
          edition,
          ayahs: replaced,
          madinahLines: null,
        };
      } catch {
        return {
          edition,
          ayahs: baseAyahs,
          madinahLines: null,
        };
      }
    }

    return {
      edition,
      ayahs: baseAyahs,
      madinahLines: null,
    };
  })().finally(() => {
    inflightPageRequests.delete(inflightKey);
  });

  inflightPageRequests.set(inflightKey, promise);
  return promise;
}

export function prefetchAdjacentPagesByEdition(
  pageNumber: number,
  edition: MushafEditionId,
  downloadedMushafPages: Record<number, MushafPageItem>
): void {
  const candidates = [pageNumber + 1, pageNumber + 2, pageNumber - 1, pageNumber - 2]
    .filter((p) => p >= 1 && p <= 604);
  for (const p of candidates) {
    if (!getCachedPageByEditionSync(p, edition, downloadedMushafPages)) {
      void fetchPageByEdition(p, edition, downloadedMushafPages).catch(() => {});
    }
  }
}



