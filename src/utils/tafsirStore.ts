export interface TafsirBookMeta {
  id: 'muyassar' | 'jalalayn' | 'qurtubi' | 'baghawi' | 'waseet' | 'miqbas';
  edition: string;
  title: string;
  author: string;
  approxSizeMb: string;
}

export const TAFSIR_BOOKS_CATALOG: readonly TafsirBookMeta[] = [
  {
    id: 'muyassar',
    edition: 'ar.muyassar',
    title: 'التفسير الميسر',
    author: 'مجمع الملك فهد لطباعة المصحف',
    approxSizeMb: '3.4',
  },
  {
    id: 'jalalayn',
    edition: 'ar.jalalayn',
    title: 'تفسير الجلالين',
    author: 'جلال الدين المحلي والسيوطي',
    approxSizeMb: '2.9',
  },
  {
    id: 'qurtubi',
    edition: 'ar.qurtubi',
    title: 'تفسير القرطبي',
    author: 'الإمام شمس الدين القرطبي',
    approxSizeMb: '14.2',
  },
  {
    id: 'baghawi',
    edition: 'ar.baghawi',
    title: 'تفسير البغوي',
    author: 'الإمام محيي السنة البغوي',
    approxSizeMb: '8.6',
  },
  {
    id: 'waseet',
    edition: 'ar.waseet',
    title: 'التفسير الوسيط',
    author: 'محمد سيد طنطاوي',
    approxSizeMb: '11.4',
  },
  {
    id: 'miqbas',
    edition: 'ar.miqbas',
    title: 'تنوير المقباس',
    author: 'تفسير ابن عباس رضي الله عنهما',
    approxSizeMb: '3.1',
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
  verses: Record<string, string>; // key: `${surah}_${ayah}`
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
  if (typeof indexedDB === 'undefined') return [];
  try {
    const db = await openTafsirDb();
    return await new Promise((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readonly');
      const store = tx.objectStore(STORE_NAME);
      const req = store.getAll();
      req.onsuccess = () => {
        const rows = (req.result as DownloadedTafsirBook[]) || [];
        const summaries: DownloadedTafsirSummary[] = [];
        for (const row of rows) {
          tafsirBooksMemoryCache.set(row.bookId, row);
          summaries.push({
            bookId: row.bookId,
            title: row.title,
            ayahCount: row.ayahCount,
            sizeMb: row.sizeMb,
            downloadedAt: row.downloadedAt,
          });
        }
        resolve(summaries);
      };
      req.onerror = () => reject(req.error);
    });
  } catch {
    return [];
  }
}

export function getCachedOfflineTafsir(
  surahNumber: number,
  ayahNumber: number,
  bookId: TafsirBookId
): string | null {
  const key = `${surahNumber}_${ayahNumber}`;
  const book = tafsirBooksMemoryCache.get(bookId);
  if (book?.verses[key]) {
    return book.verses[key];
  }
  const singleKey = `${bookId}_${key}`;
  return singleAyahTafsirMemoryCache.get(singleKey) ?? null;
}

export async function downloadFullTafsirBook(
  bookId: TafsirBookId,
  onProgress: (percent: number) => void
): Promise<DownloadedTafsirSummary> {
  const meta = TAFSIR_BOOKS_CATALOG.find((b) => b.id === bookId) ?? TAFSIR_BOOKS_CATALOG[0];
  onProgress(12);
  const res = await fetch(`https://api.alquran.cloud/v1/quran/${meta.edition}`);
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}`);
  }
  onProgress(55);
  const json = await res.json();
  const surahs: Array<{
    number: number;
    ayahs: Array<{ numberInSurah: number; text: string }>;
  }> = json?.data?.surahs ?? [];

  if (surahs.length === 0) {
    throw new Error('Empty Tafsir response');
  }

  const verses: Record<string, string> = {};
  let totalChars = 0;
  let count = 0;
  for (const s of surahs) {
    for (const a of s.ayahs) {
      const k = `${s.number}_${a.numberInSurah}`;
      const clean = (a.text || '').trim();
      if (clean) {
        verses[k] = clean;
        totalChars += clean.length;
        count += 1;
      }
    }
  }

  onProgress(85);
  const approxMb = Math.max(0.8, (totalChars * 2) / (1024 * 1024)).toFixed(1);
  const record: DownloadedTafsirBook = {
    bookId: meta.id,
    title: meta.title,
    edition: meta.edition,
    ayahCount: count,
    sizeMb: approxMb,
    downloadedAt: new Date().toISOString(),
    verses,
  };

  tafsirBooksMemoryCache.set(meta.id, record);

  const db = await openTafsirDb();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readwrite');
    tx.objectStore(STORE_NAME).put(record);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });

  onProgress(100);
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
  if (typeof indexedDB === 'undefined') return;
  const db = await openTafsirDb();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readwrite');
    tx.objectStore(STORE_NAME).delete(bookId);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function clearAllDownloadedTafsirs(): Promise<void> {
  tafsirBooksMemoryCache.clear();
  if (typeof indexedDB === 'undefined') return;
  const db = await openTafsirDb();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readwrite');
    tx.objectStore(STORE_NAME).clear();
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function fetchSingleAyahTafsir(
  surahNumber: number,
  ayahNumber: number,
  bookId: TafsirBookId
): Promise<string | null> {
  const cached = getCachedOfflineTafsir(surahNumber, ayahNumber, bookId);
  if (cached) return cached;

  const meta = TAFSIR_BOOKS_CATALOG.find((b) => b.id === bookId) ?? TAFSIR_BOOKS_CATALOG[0];
  try {
    const res = await fetch(
      `https://api.alquran.cloud/v1/ayah/${surahNumber}:${ayahNumber}/${meta.edition}`
    );
    if (!res.ok) return null;
    const json = await res.json();
    const text = typeof json?.data?.text === 'string' ? json.data.text.trim() : '';
    if (text) {
      singleAyahTafsirMemoryCache.set(`${bookId}_${surahNumber}_${ayahNumber}`, text);
      return text;
    }
    return null;
  } catch {
    return null;
  }
}
