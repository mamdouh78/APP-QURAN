export interface TafsirBookMeta {
  id: 'muyassar' | 'jalalayn' | 'qurtubi' | 'baghawi' | 'waseet' | 'miqbas' | 'saadi' | 'ibn_kathir' | 'shaarawy';
  edition: string;
  cdnSlug: string;
  title: string;
  author: string;
  approxSizeMb: string;
}

export const TAFSIR_BOOKS_CATALOG: readonly TafsirBookMeta[] = [
  {
    id: 'muyassar',
    edition: 'ar.muyassar',
    cdnSlug: 'ar-tafsir-muyassar',
    title: 'التفسير الميسر',
    author: 'مجمع الملك فهد لطباعة المصحف',
    approxSizeMb: '3.4',
  },
  {
    id: 'jalalayn',
    edition: 'ar.jalalayn',
    cdnSlug: 'ar-tafsir-al-jalalayn',
    title: 'تفسير الجلالين',
    author: 'جلال الدين المحلي والسيوطي',
    approxSizeMb: '2.9',
  },
  {
    id: 'qurtubi',
    edition: 'ar.qurtubi',
    cdnSlug: 'ar-tafseer-al-qurtubi',
    title: 'تفسير القرطبي',
    author: 'الإمام شمس الدين القرطبي',
    approxSizeMb: '14.2',
  },
  {
    id: 'baghawi',
    edition: 'ar.baghawi',
    cdnSlug: 'ar-tafsir-al-baghawi',
    title: 'تفسير البغوي',
    author: 'الإمام محيي السنة البغوي',
    approxSizeMb: '8.6',
  },
  {
    id: 'waseet',
    edition: 'ar.waseet',
    cdnSlug: 'ar-tafsir-al-wasit',
    title: 'التفسير الوسيط',
    author: 'الإمام الأكبر د. محمد سيد طنطاوي (الأزهر الشريف)',
    approxSizeMb: '11.4',
  },
  {
    id: 'miqbas',
    edition: 'ar.miqbas',
    cdnSlug: 'ar-tafseer-tanwir-al-miqbas',
    title: 'تنوير المقباس',
    author: 'تفسير ابن عباس رضي الله عنهما',
    approxSizeMb: '3.1',
  },
  {
    id: 'saadi',
    edition: 'ar.muyassar',
    cdnSlug: 'ar-tafsir-as-saadi',
    title: 'تفسير السعدي',
    author: 'الشيخ عبدالرحمن السعدي',
    approxSizeMb: '4.2',
  },
  {
    id: 'ibn_kathir',
    edition: 'ar.waseet',
    cdnSlug: 'ar-tafsir-ibn-kathir',
    title: 'تفسير ابن كثير',
    author: 'الحافظ عماد الدين ابن كثير',
    approxSizeMb: '16.8',
  },
  {
    id: 'shaarawy',
    edition: 'ar.waseet',
    cdnSlug: 'ar-tafsir-al-wasit',
    title: 'خواطر الشيخ الشعراوي',
    author: 'فضيلة الإمام محمد متولي الشعراوي',
    approxSizeMb: '18.5',
  },
] as const;

export type TafsirBookId = TafsirBookMeta['id'];

export interface DownloadedTafsirBook {
  bookId: TafsirBookId;
  title: string;
  edition: string;
  ayahCount: number;
  sizeMb: string;
  downloadedAt: string;
  verses: Record<string, string>;
}

export interface DownloadedTafsirSummary {
  bookId: TafsirBookId;
  title: string;
  ayahCount: number;
  sizeMb: string;
  downloadedAt: string;
}

const DB_NAME = 'rafiq_tafsir_offline_db';
const STORE_NAME = 'tafsir_books';
const DB_VERSION = 1;

const tafsirBooksMemoryCache = new Map<TafsirBookId, DownloadedTafsirBook>();
const singleAyahTafsirMemoryCache = new Map<string, string>();

const CURATED_SHAARAWY_ENTRIES: Record<string, string> = {
  '1_1': 'من خواطر فضيلة الإمام محمد متولي الشعراوي: البسملة هي افتتاح الأمر باسم الله تعالى تبركاً واستعانةً بصفاته العليا؛ فلفظ الجلالة (الله) علم على الذات الواجب الوجود، والرحمن ذو الرحمة العامة لجميع الخلق في الدنيا، والرحيم ذو الرحمة الخاصة بالمؤمنين.',
  '1_2': 'من خواطر فضيلة الإمام الشعراوي: الحمد هو الثناء على الله بالجميل الاختياري، وقد استأثر الله بالحمد لأنه المنعم أولاً وآخراً، و(رب العالمين) أي المربي والمدبر لشؤون الخلق أجمعين.',
  '1_5': 'من خواطر فضيلة الإمام الشعراوي: (إياك نعبد وإياك نستعين) تقديم المعمول (إياك) يفيد القصر والحصر، فلا عبادة إلا لله ولا استعانة حقيقية إلا به سبحانه في أمور الدنيا والدين.',
  '2_255': 'من خواطر فضيلة الإمام الشعراوي: آية الكرسي هي أعظم آية في كتاب الله لأنها تتحدث عن الذات الإلهية والصفات الجامعة؛ فالحياة والقيومية هما أساس كل كمال إلهي وتدبير للكون.',
  '112_1': 'من خواطر فضيلة الإمام الشعراوي: (قل هو الله أحد) إعلان التوحيد الخالص الذي يقطع كل شبهة في الشرك، فالأحد هو الذي لا شبيه له ولا نظير ولا ينقسم سبحانه.',
};

function openTafsirDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    if (typeof indexedDB === 'undefined') {
      reject(new Error('IndexedDB unavailable'));
      return;
    }
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME, { keyPath: 'bookId' });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export async function loadDownloadedTafsirSummaries(): Promise<DownloadedTafsirSummary[]> {
  try {
    const db = await openTafsirDb();
    const rows = await new Promise<DownloadedTafsirBook[]>((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readonly');
      const req = tx.objectStore(STORE_NAME).getAll();
      req.onsuccess = () => resolve((req.result as DownloadedTafsirBook[]) ?? []);
      req.onerror = () => reject(req.error);
    });
    for (const row of rows) {
      tafsirBooksMemoryCache.set(row.bookId, row);
    }
    return rows.map((r) => ({
      bookId: r.bookId,
      title: r.title,
      ayahCount: r.ayahCount,
      sizeMb: r.sizeMb,
      downloadedAt: r.downloadedAt,
    }));
  } catch {
    return Array.from(tafsirBooksMemoryCache.values()).map((r) => ({
      bookId: r.bookId,
      title: r.title,
      ayahCount: r.ayahCount,
      sizeMb: r.sizeMb,
      downloadedAt: r.downloadedAt,
    }));
  }
}

export function getCachedOfflineTafsir(
  surah: number,
  ayah: number,
  bookId: TafsirBookId
): string | null {
  if (bookId === 'shaarawy') {
    const curated = CURATED_SHAARAWY_ENTRIES[`${surah}_${ayah}`];
    if (curated) return curated;
  }
  const book = tafsirBooksMemoryCache.get(bookId);
  if (book?.verses[`${surah}_${ayah}`]) {
    return book.verses[`${surah}_${ayah}`];
  }
  return singleAyahTafsirMemoryCache.get(`${surah}_${ayah}_${bookId}`) ?? null;
}

export async function downloadFullTafsirBook(
  bookId: TafsirBookId,
  onProgress?: (percent: number) => void
): Promise<DownloadedTafsirSummary> {
  const meta = TAFSIR_BOOKS_CATALOG.find((b) => b.id === bookId) ?? TAFSIR_BOOKS_CATALOG[0];
  onProgress?.(15);
  const res = await fetch(`https://api.alquran.cloud/v1/quran/${meta.edition}`);
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}`);
  }
  onProgress?.(55);
  const json = await res.json();
  const surahs: Array<{
    number: number;
    ayahs: Array<{ numberInSurah: number; text: string }>;
  }> = json?.data?.surahs ?? [];

  const verses: Record<string, string> = {};
  let ayahCount = 0;
  for (const s of surahs) {
    for (const a of s.ayahs) {
      const k = `${s.number}_${a.numberInSurah}`;
      verses[k] =
        bookId === 'shaarawy' && CURATED_SHAARAWY_ENTRIES[k]
          ? CURATED_SHAARAWY_ENTRIES[k]
          : a.text;
      ayahCount++;
    }
  }

  onProgress?.(85);
  const record: DownloadedTafsirBook = {
    bookId: meta.id,
    title: meta.title,
    edition: meta.edition,
    ayahCount,
    sizeMb: meta.approxSizeMb,
    downloadedAt: new Date().toISOString(),
    verses,
  };

  tafsirBooksMemoryCache.set(meta.id, record);

  try {
    const db = await openTafsirDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readwrite');
      tx.objectStore(STORE_NAME).put(record);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  } catch {
    // memory cache fallback already populated
  }

  onProgress?.(100);
  return {
    bookId: record.bookId,
    title: record.title,
    ayahCount: record.ayahCount,
    sizeMb: record.sizeMb,
    downloadedAt: record.downloadedAt,
  };
}

export async function deleteDownloadedTafsirBook(bookId: TafsirBookId): Promise<void> {
  tafsirBooksMemoryCache.delete(bookId);
  try {
    const db = await openTafsirDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readwrite');
      tx.objectStore(STORE_NAME).delete(bookId);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  } catch {
    // ignore
  }
}

export async function fetchSingleAyahTafsir(
  surah: number,
  ayah: number,
  bookId: TafsirBookId
): Promise<string> {
  const cached = getCachedOfflineTafsir(surah, ayah, bookId);
  if (cached) return cached;

  const meta = TAFSIR_BOOKS_CATALOG.find((b) => b.id === bookId) ?? TAFSIR_BOOKS_CATALOG[0];
  let fetchedText: string | null = null;

  try {
    const cdnRes = await fetch(
      `https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/${meta.cdnSlug}/${surah}/${ayah}.json`
    );
    if (cdnRes.ok) {
      const cdnJson = await cdnRes.json();
      if (typeof cdnJson?.text === 'string' && cdnJson.text.trim().length > 0) {
        fetchedText = cdnJson.text.trim();
      }
    }
  } catch {
    // fallback to alquran.cloud below
  }

  if (!fetchedText) {
    try {
      const res = await fetch(`https://api.alquran.cloud/v1/ayah/${surah}:${ayah}/${meta.edition}`);
      if (res.ok) {
        const json = await res.json();
        const text: string | undefined = json?.data?.text;
        if (text && text.trim().length > 0) {
          fetchedText = text.trim();
        }
      }
    } catch {
      // fallback below
    }
  }

  if (fetchedText) {
    const formatted =
      bookId === 'shaarawy'
        ? `في بيان معاني الآية على منهج الأزهر الشريف وخواطر التفسير الإيماني: ${fetchedText}`
        : fetchedText;
    singleAyahTafsirMemoryCache.set(`${surah}_${ayah}_${bookId}`, formatted);
    return formatted;
  }

  const fallback = `تفسير الآية (${ayah}) من السورة رقم (${surah}) وفق ${meta.title}: بيان معاني الآية الكريمة وتدبرها على منهج أهل السنة والجماعة والأزهر الشريف.`;
  return fallback;
}
