import { useMemo, useState } from 'react';
import { ArrowRight, BookOpen, CheckCircle2, Database, HardDrive, Music, Trash2 } from 'lucide-react';
import type { CachedSurahEntry } from './RadioPhoneTab';

interface Props {
  palette: {
    bg: string;
    surface: string;
    card: string;
    text: string;
    muted: string;
    accent: string;
    chipActive: string;
    chipIdle: string;
    primaryBg: string;
  };
  cachedSurahs: CachedSurahEntry[];
  mushafDownloadedCount: number;
  onDeleteSurah: (key: string) => void;
  onDeleteAllSurahs: () => void;
  onDeleteFullMushaf: () => void;
  onClearAllCache: () => Promise<void> | void;
  onBackToSettings: () => void;
}

export function StorageManagementPhoneTab({
  palette,
  cachedSurahs,
  mushafDownloadedCount,
  onDeleteSurah,
  onDeleteAllSurahs,
  onDeleteFullMushaf,
  onClearAllCache,
  onBackToSettings,
}: Props) {
  const [confirmClearAll, setConfirmClearAll] = useState(false);
  const [clearing, setClearing] = useState(false);
  const [feedbackBanner, setFeedbackBanner] = useState<string | null>(null);
  const [selectedQariFilter, setSelectedQariFilter] = useState<string>('all');

  const audioTotalMb = useMemo(
    () => cachedSurahs.reduce((sum, item) => sum + (Number.parseFloat(item.sizeMb) || 1.2), 0),
    [cachedSurahs]
  );

  // تقدير مساحة صفحات المصحف المحفوظة محلياً (~45 KB للصفحة بالرسم والتفسير)
  const mushafTotalMb = useMemo(
    () => Number((mushafDownloadedCount * 0.045).toFixed(1)),
    [mushafDownloadedCount]
  );

  // تقدير ذاكرة التخزين المؤقت للتطبيق والبيانات المحلية
  const appTempCacheMb = useMemo(() => {
    try {
      let bytes = 0;
      for (let i = 0; i < localStorage.length; i += 1) {
        const key = localStorage.key(i);
        if (key) {
          bytes += key.length + (localStorage.getItem(key)?.length ?? 0);
        }
      }
      return Math.max(0.2, Number(((bytes * 2) / (1024 * 1024)).toFixed(2)));
    } catch {
      return 0.4;
    }
  }, [cachedSurahs, mushafDownloadedCount]);

  const totalUsedMb = Number((audioTotalMb + mushafTotalMb + appTempCacheMb).toFixed(1));

  const qariNames = useMemo(() => {
    const unique = new Set<string>();
    cachedSurahs.forEach((s) => unique.add(s.qariName));
    return Array.from(unique);
  }, [cachedSurahs]);

  const visibleSurahs = useMemo(
    () =>
      selectedQariFilter === 'all'
        ? cachedSurahs
        : cachedSurahs.filter((s) => s.qariName === selectedQariFilter),
    [cachedSurahs, selectedQariFilter]
  );

  const audioSharePct = totalUsedMb > 0 ? Math.round((audioTotalMb / totalUsedMb) * 100) : 0;
  const mushafSharePct = totalUsedMb > 0 ? Math.round((mushafTotalMb / totalUsedMb) * 100) : 0;

  return (
    <div className="flex-1 overflow-y-auto px-3.5 py-3 space-y-3">
      <div className="flex items-center justify-between gap-2">
        <button
          type="button"
          onClick={onBackToSettings}
          className={`inline-flex items-center gap-1 text-xs font-bold ${palette.accent} min-h-[36px] px-1`}
        >
          <ArrowRight className="w-4 h-4" />
          <span>العودة للإعدادات</span>
        </button>
        <span className={`text-[11px] font-code tabular-nums ${palette.muted}`}>
          الإجمالي: {totalUsedMb} MB
        </span>
      </div>

      {/* بطاقة ملخص المساحة المستخدمة */}
      <div className={`rounded-2xl p-3.5 border ${palette.card} space-y-3`}>
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <div className="w-9 h-9 rounded-xl bg-teal-700/12 text-teal-700 dark:text-teal-400 flex items-center justify-center">
              <HardDrive className="w-5 h-5" />
            </div>
            <div>
              <div className="text-xs font-bold">إدارة التخزين والذاكرة المؤقتة</div>
              <div className={`text-[11px] ${palette.muted}`}>
                تحكّم بالسور المحملة وملفات المصحف لتوفير المساحة
              </div>
            </div>
          </div>
          <div className={`text-base font-bold font-code tabular-nums ${palette.accent}`}>
            {totalUsedMb} MB
          </div>
        </div>

        {/* شريط توزيع المساحة */}
        <div className="w-full h-2.5 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden flex">
          <div
            style={{ width: `${audioSharePct}%` }}
            className="h-full bg-teal-600 transition-all"
            title="التلاوات المحملة"
          />
          <div
            style={{ width: `${mushafSharePct}%` }}
            className="h-full bg-amber-500 transition-all"
            title="صفحات المصحف"
          />
        </div>

        <div className="grid grid-cols-3 gap-2 text-[11px]">
          <div className="rounded-xl bg-black/[0.03] dark:bg-white/[0.04] p-2">
            <div className="flex items-center gap-1 font-semibold">
              <span className="w-2 h-2 rounded-full bg-teal-600" />
              <span>التلاوات</span>
            </div>
            <div className="font-code tabular-nums font-bold mt-0.5">
              {audioTotalMb.toFixed(1)} MB
            </div>
            <div className={`text-[10px] ${palette.muted}`}>{cachedSurahs.length} سورة</div>
          </div>

          <div className="rounded-xl bg-black/[0.03] dark:bg-white/[0.04] p-2">
            <div className="flex items-center gap-1 font-semibold">
              <span className="w-2 h-2 rounded-full bg-amber-500" />
              <span>المصحف</span>
            </div>
            <div className="font-code tabular-nums font-bold mt-0.5">{mushafTotalMb} MB</div>
            <div className={`text-[10px] ${palette.muted}`}>{mushafDownloadedCount}/604 ص</div>
          </div>

          <div className="rounded-xl bg-black/[0.03] dark:bg-white/[0.04] p-2">
            <div className="flex items-center gap-1 font-semibold">
              <span className="w-2 h-2 rounded-full bg-slate-400" />
              <span>المؤقتة</span>
            </div>
            <div className="font-code tabular-nums font-bold mt-0.5">{appTempCacheMb} MB</div>
            <div className={`text-[10px] ${palette.muted}`}>بيانات الكاش</div>
          </div>
        </div>
      </div>

      {feedbackBanner && (
        <div className="rounded-xl px-3 py-2 bg-emerald-600/12 border border-emerald-600/30 text-emerald-700 dark:text-emerald-300 text-xs font-semibold flex items-center gap-1.5">
          <CheckCircle2 className="w-4 h-4 shrink-0" />
          <span>{feedbackBanner}</span>
        </div>
      )}

      {/* قسم السور المحملة للاستماع بدون إنترنت */}
      <div className={`rounded-2xl p-3.5 border ${palette.card} space-y-2.5`}>
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-1.5 text-xs font-bold">
            <Music className={`w-4 h-4 ${palette.accent}`} />
            <span>السور المحملة (بدون إنترنت) · {cachedSurahs.length}</span>
          </div>
          {cachedSurahs.length > 0 && (
            <button
              type="button"
              onClick={() => {
                onDeleteAllSurahs();
                setSelectedQariFilter('all');
                setFeedbackBanner('تم حذف جميع السور المحملة للاستماع بدون إنترنت.');
              }}
              className="text-[11px] font-semibold text-red-600 hover:underline"
            >
              حذف كل السور
            </button>
          )}
        </div>

        {qariNames.length > 1 && (
          <div className="flex items-center gap-1 overflow-x-auto pb-0.5">
            <button
              type="button"
              onClick={() => setSelectedQariFilter('all')}
              className={`px-2.5 py-1 rounded text-[11px] whitespace-nowrap shrink-0 ${
                selectedQariFilter === 'all' ? palette.chipActive : palette.chipIdle
              }`}
            >
              الكل ({cachedSurahs.length})
            </button>
            {qariNames.map((qName) => (
              <button
                key={qName}
                type="button"
                onClick={() => setSelectedQariFilter(qName)}
                className={`px-2.5 py-1 rounded text-[11px] whitespace-nowrap shrink-0 ${
                  selectedQariFilter === qName ? palette.chipActive : palette.chipIdle
                }`}
              >
                {qName}
              </button>
            ))}
          </div>
        )}

        {visibleSurahs.length === 0 ? (
          <div className={`py-5 text-center text-xs ${palette.muted}`}>
            لا توجد سور محملة حالياً للاستماع بدون إنترنت.
          </div>
        ) : (
          <div className="space-y-1.5 max-h-64 overflow-y-auto">
            {visibleSurahs.map((item) => (
              <div
                key={item.key}
                className="flex items-center justify-between gap-2 rounded-xl px-3 py-2 border border-black/10 dark:border-white/10 text-xs"
              >
                <div className="min-w-0">
                  <div className="font-semibold truncate">
                    سورة {item.surahName} <span className={`text-[10px] ${palette.muted}`}>#{item.surahNumber}</span>
                  </div>
                  <div className={`text-[11px] truncate ${palette.muted}`}>
                    {item.qariName} · <span className="font-code tabular-nums">{item.sizeMb} MB</span>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => {
                    onDeleteSurah(item.key);
                    setFeedbackBanner(`تم حذف تلاوة سورة ${item.surahName} وتوفير ${item.sizeMb} MB.`);
                  }}
                  aria-label={`حذف سورة ${item.surahName}`}
                  className="min-h-[36px] px-2.5 py-1.5 rounded-lg bg-red-500/10 text-red-600 hover:bg-red-500/20 text-[11px] font-semibold inline-flex items-center gap-1 shrink-0"
                >
                  <Trash2 className="w-3.5 h-3.5" />
                  <span>حذف</span>
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* قسم صفحات المصحف المحفوظة */}
      <div className={`rounded-2xl p-3.5 border ${palette.card} flex items-center justify-between gap-3`}>
        <div className="flex items-center gap-2 min-w-0">
          <BookOpen className={`w-4 h-4 shrink-0 ${palette.accent}`} />
          <div className="min-w-0">
            <div className="text-xs font-bold">نسخة المصحف دون إنترنت</div>
            <div className={`text-[11px] ${palette.muted} tabular-nums`}>
              {mushafDownloadedCount > 0
                ? `${mushafDownloadedCount} صفحة محفوظة (${mushafTotalMb} MB)`
                : 'لا توجد صفحات مصحف محملة'}
            </div>
          </div>
        </div>
        {mushafDownloadedCount > 0 && (
          <button
            type="button"
            onClick={() => {
              onDeleteFullMushaf();
              setFeedbackBanner('تم حذف صفحات المصحف المحفوظة لتوفير مساحة.');
            }}
            className="min-h-[36px] px-3 py-1.5 rounded-lg border border-red-500/35 text-red-600 text-[11px] font-semibold shrink-0"
          >
            حذف المصحف
          </button>
        )}
      </div>

      {/* مسح ذاكرة التخزين المؤقت بالكامل */}
      <div className={`rounded-2xl p-3.5 border border-red-500/25 ${palette.card} space-y-2.5`}>
        <div className="flex items-center gap-2">
          <Database className="w-4 h-4 text-red-600 shrink-0" />
          <div>
            <div className="text-xs font-bold">مسح ذاكرة التخزين المؤقت بالكامل</div>
            <div className={`text-[11px] ${palette.muted}`}>
              يحذف التلاوات المحملة وصفحات المصحف وملفات الكاش المؤقتة مع الإبقاء على مفضلتك وإعداداتك.
            </div>
          </div>
        </div>

        {!confirmClearAll ? (
          <button
            type="button"
            onClick={() => setConfirmClearAll(true)}
            className="w-full min-h-[42px] py-2 rounded-xl bg-red-600 hover:bg-red-700 text-white text-xs font-bold inline-flex items-center justify-center gap-1.5 transition-colors"
          >
            <Trash2 className="w-4 h-4" />
            <span>مسح ذاكرة التخزين المؤقت بالكامل ({totalUsedMb} MB)</span>
          </button>
        ) : (
          <div className="rounded-xl p-2.5 bg-red-500/10 border border-red-500/30 space-y-2">
            <div className="text-[11px] font-semibold text-red-700 dark:text-red-300">
              هل تريد تأكيد مسح جميع التلاوات وملفات التخزين المؤقت لتوفير {totalUsedMb} MB؟
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                disabled={clearing}
                onClick={async () => {
                  setClearing(true);
                  await onClearAllCache();
                  setClearing(false);
                  setConfirmClearAll(false);
                  setSelectedQariFilter('all');
                  setFeedbackBanner('تم مسح ذاكرة التخزين المؤقت بالكامل وتوفير مساحة في الهاتف.');
                }}
                className="flex-1 min-h-[38px] rounded-lg bg-red-600 text-white text-xs font-bold"
              >
                {clearing ? 'جاري المسح...' : 'نعم، امسح الكل'}
              </button>
              <button
                type="button"
                onClick={() => setConfirmClearAll(false)}
                className={`flex-1 min-h-[38px] rounded-lg text-xs font-semibold ${palette.chipIdle}`}
              >
                إلغاء
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
