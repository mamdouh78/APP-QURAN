import {
  findMuezzinById,
  LOCAL_FALLBACK_ADHAN_URL,
  MUEZZINS,
  MuezzinVoice,
} from './prayerNotificationManager';

const DB_NAME = 'rafiq_muezzin_offline_db';
const DB_VERSION = 1;
const STORE_NAME = 'muezzin_audio';
const MIN_VALID_MP3_BYTES = 8192;

interface CachedMuezzinRecord {
  id: string;
  audioUrl: string;
  sizeBytes: number;
  blob: Blob;
  savedAt: number;
}

export type MuezzinDownloadPhase = 'idle' | 'downloading' | 'downloaded' | 'failed';

export interface MuezzinDownloadState {
  phase: MuezzinDownloadPhase;
  progress: number;
  sizeBytes?: number;
  errorMessage?: string;
}

const inflightDownloads = new Map<string, Promise<MuezzinDownloadState>>();
const objectUrlCache = new Map<string, { audioUrl: string; objectUrl: string }>();

function openMuezzinDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    if (typeof indexedDB === 'undefined') {
      reject(new Error('IndexedDB غير متاح'));
      return;
    }
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME, { keyPath: 'id' });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error ?? new Error('تعذر فتح قاعدة التخزين'));
  });
}

async function isValidMp3Blob(blob: Blob): Promise<boolean> {
  if (!blob || blob.size < MIN_VALID_MP3_BYTES) return false;
  try {
    const head = new Uint8Array(await blob.slice(0, 16).arrayBuffer());
    if (head.length < 4) return false;
    const isId3 = head[0] === 0x49 && head[1] === 0x44 && head[2] === 0x33;
    const isMpegSync = head[0] === 0xff && (head[1] & 0xe0) === 0xe0;
    return isId3 || isMpegSync;
  } catch {
    return false;
  }
}

async function readRecord(voiceId: string): Promise<CachedMuezzinRecord | null> {
  try {
    const db = await openMuezzinDb();
    return await new Promise((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readonly');
      const store = tx.objectStore(STORE_NAME);
      const req = store.get(voiceId);
      req.onsuccess = () => resolve((req.result as CachedMuezzinRecord | undefined) ?? null);
      req.onerror = () => reject(req.error);
    });
  } catch {
    return null;
  }
}

async function writeRecord(record: CachedMuezzinRecord): Promise<void> {
  const db = await openMuezzinDb();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readwrite');
    const store = tx.objectStore(STORE_NAME);
    const req = store.put(record);
    req.onsuccess = () => resolve();
    req.onerror = () => reject(req.error ?? new Error('تعذر حفظ الملف'));
  });
}

async function deleteRecord(voiceId: string): Promise<void> {
  try {
    const prevObj = objectUrlCache.get(voiceId);
    if (prevObj) {
      URL.revokeObjectURL(prevObj.objectUrl);
      objectUrlCache.delete(voiceId);
    }
    const db = await openMuezzinDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readwrite');
      const req = tx.objectStore(STORE_NAME).delete(voiceId);
      req.onsuccess = () => resolve();
      req.onerror = () => reject(req.error);
    });
  } catch {
    // ignore cleanup failure
  }
}

export async function scanCachedMuezzins(): Promise<Record<string, MuezzinDownloadState>> {
  const result: Record<string, MuezzinDownloadState> = {
    short_takbir: { phase: 'downloaded', progress: 100 },
  };
  try {
    const db = await openMuezzinDb();
    const records = await new Promise<CachedMuezzinRecord[]>((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readonly');
      const req = tx.objectStore(STORE_NAME).getAll();
      req.onsuccess = () => resolve((req.result as CachedMuezzinRecord[] | undefined) ?? []);
      req.onerror = () => reject(req.error);
    });

    for (const rec of records) {
      const voice = MUEZZINS.find((m) => m.id === rec.id);
      if (!voice || rec.audioUrl !== voice.audioUrl || !(await isValidMp3Blob(rec.blob))) {
        await deleteRecord(rec.id);
        continue;
      }
      if (!objectUrlCache.has(rec.id)) {
        const objectUrl = URL.createObjectURL(rec.blob);
        objectUrlCache.set(rec.id, { audioUrl: rec.audioUrl, objectUrl });
      }
      result[rec.id] = {
        phase: 'downloaded',
        progress: 100,
        sizeBytes: rec.sizeBytes,
      };
    }
  } catch {
    // IndexedDB unavailable in restricted environment
  }
  return result;
}

export function peekCachedMuezzinObjectUrl(voiceId: string): string | null {
  const voice = findMuezzinById(voiceId);
  if (voice.id === 'short_takbir') {
    return LOCAL_FALLBACK_ADHAN_URL;
  }
  const existing = objectUrlCache.get(voice.id);
  if (existing && existing.audioUrl === voice.audioUrl) {
    return existing.objectUrl;
  }
  return null;
}

export async function getCachedMuezzinObjectUrl(voiceId: string): Promise<string | null> {
  const voice = findMuezzinById(voiceId);
  if (voice.id === 'short_takbir') {
    return LOCAL_FALLBACK_ADHAN_URL;
  }

  const existing = objectUrlCache.get(voice.id);
  if (existing && existing.audioUrl === voice.audioUrl) {
    return existing.objectUrl;
  }

  const record = await readRecord(voice.id);
  if (!record || record.audioUrl !== voice.audioUrl) {
    return null;
  }
  if (!(await isValidMp3Blob(record.blob))) {
    await deleteRecord(voice.id);
    return null;
  }

  const objectUrl = URL.createObjectURL(record.blob);
  objectUrlCache.set(voice.id, { audioUrl: voice.audioUrl, objectUrl });
  return objectUrl;
}

export async function downloadMuezzinOffline(
  voice: MuezzinVoice,
  onProgress?: (state: MuezzinDownloadState) => void,
  forceRedownload = false
): Promise<MuezzinDownloadState> {
  if (voice.id === 'short_takbir') {
    const ready: MuezzinDownloadState = { phase: 'downloaded', progress: 100 };
    onProgress?.(ready);
    return ready;
  }

  if (!forceRedownload) {
    const existing = await readRecord(voice.id);
    if (existing && existing.audioUrl === voice.audioUrl && (await isValidMp3Blob(existing.blob))) {
      const doneState: MuezzinDownloadState = {
        phase: 'downloaded',
        progress: 100,
        sizeBytes: existing.sizeBytes,
      };
      onProgress?.(doneState);
      return doneState;
    }
  }

  const currentInflight = inflightDownloads.get(voice.id);
  if (currentInflight) {
    return currentInflight;
  }

  const task = (async (): Promise<MuezzinDownloadState> => {
    onProgress?.({ phase: 'downloading', progress: 5 });
    try {
      const response = await fetch(voice.audioUrl, { mode: 'cors', cache: 'no-cache' });
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }

      const contentLengthHeader = response.headers.get('content-length');
      const totalBytes = contentLengthHeader ? Number.parseInt(contentLengthHeader, 10) : 0;

      let blob: Blob;
      if (response.body) {
        const reader = response.body.getReader();
        const chunks: BlobPart[] = [];
        let received = 0;
        while (true) {
          const { done, value } = await reader.read();
          if (done) break;
          if (value) {
            chunks.push(value);
            received += value.byteLength;
            const pct =
              totalBytes > 0
                ? Math.min(95, Math.max(8, Math.round((received / totalBytes) * 100)))
                : Math.min(90, 15 + Math.round(received / 25_000));
            onProgress?.({ phase: 'downloading', progress: pct, sizeBytes: received });
          }
        }
        blob = new Blob(chunks, { type: 'audio/mpeg' });
      } else {
        blob = await response.blob();
      }

      if (!(await isValidMp3Blob(blob))) {
        throw new Error('ملف الصوت غير مكتمل أو تالف');
      }

      const prevObj = objectUrlCache.get(voice.id);
      if (prevObj) {
        URL.revokeObjectURL(prevObj.objectUrl);
        objectUrlCache.delete(voice.id);
      }

      await writeRecord({
        id: voice.id,
        audioUrl: voice.audioUrl,
        sizeBytes: blob.size,
        blob,
        savedAt: Date.now(),
      });

      const doneState: MuezzinDownloadState = {
        phase: 'downloaded',
        progress: 100,
        sizeBytes: blob.size,
      };
      onProgress?.(doneState);
      return doneState;
    } catch (err) {
      const failState: MuezzinDownloadState = {
        phase: 'failed',
        progress: 0,
        errorMessage: err instanceof Error ? err.message : 'تعذر التحميل — تحقق من الإنترنت',
      };
      onProgress?.(failState);
      return failState;
    } finally {
      inflightDownloads.delete(voice.id);
    }
  })();

  inflightDownloads.set(voice.id, task);
  return task;
}

export async function preCacheMuezzinIds(
  muezzinIds: string[],
  onStateChange?: (voiceId: string, state: MuezzinDownloadState) => void
): Promise<void> {
  const uniqueVoices = Array.from(new Set(muezzinIds.map((id) => findMuezzinById(id).id))).map((id) =>
    findMuezzinById(id)
  );
  for (const voice of uniqueVoices) {
    await downloadMuezzinOffline(voice, (state) => {
      onStateChange?.(voice.id, state);
    });
  }
}

export async function resolveBestMuezzinAudioSrc(
  voice: MuezzinVoice
): Promise<{ src: string; isOfflineCached: boolean }> {
  if (voice.id === 'short_takbir') {
    return { src: LOCAL_FALLBACK_ADHAN_URL, isOfflineCached: true };
  }
  const cachedObjUrl = await getCachedMuezzinObjectUrl(voice.id);
  if (cachedObjUrl) {
    return { src: cachedObjUrl, isOfflineCached: true };
  }
  return { src: voice.audioUrl, isOfflineCached: false };
}

export function formatMuezzinSizeKb(sizeBytes?: number): string | null {
  if (!sizeBytes || sizeBytes <= 0) return null;
  if (sizeBytes >= 1024 * 1024) {
    return `${(sizeBytes / (1024 * 1024)).toFixed(1)} MB`;
  }
  return `${Math.max(1, Math.round(sizeBytes / 1024))} KB`;
}
