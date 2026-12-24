import { BookOpen, Compass, Smartphone, X } from 'lucide-react';
import { AppIcon } from './AppIcon';

interface AndroidWidgetPreviewModalProps {
  nextPrayerName: string;
  nextPrayerTime: string;
  countdownText: string;
  savedSurahName: string;
  savedPage: number;
  dailyAyahText: string;
  dailyAyahSurah: string;
  onOpenMushaf: () => void;
  onOpenPrayer: () => void;
  onClose: () => void;
}

export function AndroidWidgetPreviewModal({
  nextPrayerName,
  nextPrayerTime,
  countdownText,
  savedSurahName,
  savedPage,
  dailyAyahText,
  dailyAyahSurah,
  onOpenMushaf,
  onOpenPrayer,
  onClose,
}: AndroidWidgetPreviewModalProps) {
  return (
    <div
      onClick={onClose}
      dir="rtl"
      className="fixed inset-0 z-[70] bg-black/70 backdrop-blur-sm flex items-center justify-center p-4"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="w-full max-w-[380px] rounded-3xl bg-slate-900 border border-[#D8B25C]/45 text-white shadow-2xl p-4 space-y-4"
      >
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <Smartphone className="w-4 h-4 text-[#D8B25C]" />
            <div>
              <h3 className="text-sm font-bold text-[#FDE68A]">
                معاينة ويدجت الشاشة الرئيسية
              </h3>
              <p className="text-[10px] text-slate-300">
                متاح على الأندرويد بالضغط المطوّل على الشاشة الرئيسية ← الأدوات المصغّرة
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="إغلاق"
            className="w-8 h-8 rounded-xl bg-white/10 hover:bg-white/20 flex items-center justify-center"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Mock phone wallpaper stage holding the real widget design */}
        <div className="rounded-2xl p-4 bg-gradient-to-br from-[#0F2C27] via-[#0B1F1D] to-[#1A2938] border border-white/10 space-y-3">
          <div className="text-[10px] text-center text-white/60">
            الشاشة الرئيسية للهاتف (مقاس ٤×٢)
          </div>

          {/* The Android Widget */}
          <div className="rounded-[22px] bg-gradient-to-br from-[#074238] to-[#04241E] border-[1.5px] border-[#D8B25C]/75 p-3.5 shadow-[0_14px_30px_rgba(0,0,0,0.45)] space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <AppIcon className="w-7 h-7 rounded-lg border border-[#D8B25C]/60" />
                <span className="font-ruqaa text-base text-[#FAF6EC] leading-none">
                  رفيق القرآن
                </span>
              </div>
              <button
                type="button"
                onClick={() => {
                  onClose();
                  onOpenPrayer();
                }}
                className="inline-flex items-center gap-1 rounded-full bg-[#D8B25C]/20 border border-[#D8B25C]/55 px-2.5 py-1 text-[10px] font-bold text-[#FDE68A]"
              >
                <Compass className="w-3 h-3" />
                <span>
                  {nextPrayerName} {nextPrayerTime} · {countdownText}
                </span>
              </button>
            </div>

            <div className="rounded-xl bg-black/25 border border-[#D8B25C]/25 px-3 py-2 text-center space-y-0.5">
              <p className="font-uthmani text-[13px] leading-6 text-[#FAF6EC] line-clamp-2">
                ﴿{dailyAyahText}﴾
              </p>
              <div className="text-[9.5px] font-semibold text-[#FDE68A]">
                {dailyAyahSurah}
              </div>
            </div>

            <div className="flex items-center justify-between gap-2 pt-0.5">
              <span className="text-[10.5px] text-[#C8DED9] font-medium">
                آخر موضع: سورة {savedSurahName} · ص {savedPage}
              </span>
              <button
                type="button"
                onClick={() => {
                  onClose();
                  onOpenMushaf();
                }}
                className="inline-flex items-center gap-1 rounded-lg bg-[#D8B25C] hover:bg-[#E5C16E] text-[#04241E] px-2.5 py-1 text-[10px] font-extrabold"
              >
                <BookOpen className="w-3 h-3" />
                <span>متابعة القراءة</span>
              </button>
            </div>
          </div>

          <div className="grid grid-cols-4 gap-2 pt-1 opacity-45">
            {[1, 2, 3, 4].map((i) => (
              <div key={i} className="h-9 rounded-xl bg-white/10" />
            ))}
          </div>
        </div>

        <button
          type="button"
          onClick={onClose}
          className="w-full py-2.5 rounded-xl bg-[#D8B25C] text-[#04241E] text-xs font-extrabold"
        >
          حسناً
        </button>
      </div>
    </div>
  );
}
