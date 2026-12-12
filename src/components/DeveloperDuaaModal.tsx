import React, { useState } from 'react';
import {
  Check,
  Copy,
  Heart,
  Mail,
  MessageCircle,
  PhoneCall,
  Share2,
  Sparkles,
  X,
} from 'lucide-react';
import { AppIcon } from './AppIcon';

interface DeveloperDuaaModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const DEVELOPER_INFO = {
  name: 'ممدوح إدريس صديق',
  title: 'مُعِدّ ومطور تطبيق رفيق القرآن',
  phone: '01021115587',
  internationalPhone: '+201021115587',
  email: 'mamdouhidris78@gmail.com',
  facebookPageName: 'برامج الإدريسي',
  facebookUrl: 'https://facebook.com/Alidrisi.soft',
};

export function DeveloperDuaaModal({ isOpen, onClose }: DeveloperDuaaModalProps) {
  const [copiedPhone, setCopiedPhone] = useState(false);
  const [copiedDuaa, setCopiedDuaa] = useState(false);
  const [amenCount, setAmenCount] = useState(() => {
    try {
      const stored = localStorage.getItem('rafiq_amen_count');
      return stored ? parseInt(stored, 10) : 12;
    } catch {
      return 12;
    }
  });
  const [hasPrayed, setHasPrayed] = useState(false);

  if (!isOpen) return null;

  const handleCopyPhone = async () => {
    try {
      await navigator.clipboard.writeText(DEVELOPER_INFO.phone);
      setCopiedPhone(true);
      setTimeout(() => setCopiedPhone(false), 2400);
    } catch {
      setCopiedPhone(false);
    }
  };

  const fullDuaaText = `﴿ رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ ﴾

اللَّهُمَّ اغْفِرْ لِعَبْدِكَ الْفَقِيرِ إِلَيْكَ مَمْدُوحْ إِدْرِيسْ صِدِّيقْ وَلِوَالِدَيْهِ، وَارْحَمْهُمَا كَمَا رَبَّيَاهُ صَغِيرًا.
اللَّهُمَّ اجْعَلْ هَذَا الْعَمَلَ الْمُبَارَكَ (تطبيق رفيق القرآن) صَدَقَةً جَارِيَةً عَنْهُ وَعَنْ وَالِدَيْهِ إِلَى يَوْمِ الدِّينِ، وَتَقَبَّلْهُ يَا رَبَّنَا بِقَبُولٍ حَسَنٍ.
اللَّهُمَّ بَارِكْ لَهُ فِي عُمُرِهِ وَعَمَلِهِ وَرِزْقِهِ وَأَهْلِهِ وَذُرِّيَّتِهِ، وَفَرِّجْ هَمَّهُ وَاقْضِ حَاجَتَهُ، وَأَسْكِنْهُ وَوَالِدَيْهِ الْفِرْدَوْسَ الأَعْلَىٰ مِنَ الْجَنَّةِ مَعَ النَّبِيِّينَ وَالصِّدِّيقِينَ وَالشُّهَدَاءِ وَالصَّالِحِينَ.. آمِينَ يَا رَبَّ الْعَالَمِينَ.

— مُعِدّ تطبيق رفيق القرآن: ممدوح إدريس صديق (هاتف: 01021115587)`;

  const handleCopyDuaa = async () => {
    try {
      await navigator.clipboard.writeText(fullDuaaText);
      setCopiedDuaa(true);
      setTimeout(() => setCopiedDuaa(false), 2400);
    } catch {
      setCopiedDuaa(false);
    }
  };

  const handleSayAmen = () => {
    if (!hasPrayed) {
      const next = amenCount + 1;
      setAmenCount(next);
      setHasPrayed(true);
      try {
        localStorage.setItem('rafiq_amen_count', next.toString());
      } catch {
        // ignore
      }
    }
  };

  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/65 backdrop-blur-xs animate-in fade-in duration-200"
      onClick={onClose}
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="relative w-full max-w-lg max-h-[92vh] overflow-y-auto rounded-2xl bg-gradient-to-b from-[#FAF6EC] to-[#F3ECE0] dark:from-[#0F1B19] dark:to-[#0B1412] text-slate-800 dark:text-slate-100 border-2 border-[#D4AF37]/50 shadow-2xl p-4 sm:p-5 space-y-4"
      >
        {/* زر الإغلاق العلوي */}
        <button
          type="button"
          onClick={onClose}
          aria-label="إغلاق"
          className="absolute top-3.5 left-3.5 p-1.5 rounded-full bg-black/5 dark:bg-white/10 hover:bg-black/10 dark:hover:bg-white/20 text-slate-600 dark:text-slate-300 transition-colors"
        >
          <X className="w-4 h-4" />
        </button>

        {/* رأس البطاقة: أيقونة التطبيق وهوية المُعِدّ */}
        <div className="flex flex-col items-center text-center pt-1 pb-2">
          <div className="relative mb-2.5">
            <div className="absolute -inset-1 rounded-2xl bg-gradient-to-r from-amber-500/40 via-teal-500/40 to-amber-500/40 blur-xs animate-pulse" />
            <AppIcon className="relative w-16 h-16 rounded-2xl border-2 border-[#D4AF37] shadow-md" />
          </div>

          <div className="inline-flex items-center gap-1.5 px-3 py-0.5 rounded-full bg-amber-500/15 border border-amber-500/30 text-amber-800 dark:text-amber-300 text-xs font-semibold mb-1">
            <Sparkles className="w-3 h-3 text-amber-600 dark:text-amber-400" />
            <span>مُعِدّ ومطور تطبيق رفيق القرآن</span>
          </div>

          <h3 className="font-display text-xl sm:text-2xl font-bold text-teal-900 dark:text-teal-200 tracking-tight">
            {DEVELOPER_INFO.name}
          </h3>
          <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
            الفقير إلى عفو ربه ورضوانه
          </p>
        </div>

        {/* صندوق بيانات الاتصال المباشر المنظم */}
        <div className="rounded-xl p-3 bg-white/80 dark:bg-slate-900/80 border border-[#D4AF37]/35 shadow-xs space-y-2.5">
          <div className="flex items-center justify-between text-xs font-bold text-slate-700 dark:text-slate-200 border-b border-black/5 dark:border-white/5 pb-1.5">
            <span>بيانات التواصل المباشر مع المُعِدّ</span>
            <span className="text-[11px] font-normal text-slate-500 dark:text-slate-400 font-mono">
              مصر (EG)
            </span>
          </div>

          {/* سطر رقم الهاتف مع النسخ */}
          <div className="flex items-center justify-between gap-2 p-2 rounded-lg bg-teal-50/70 dark:bg-teal-950/30 border border-teal-200/60 dark:border-teal-800/40">
            <div className="flex items-center gap-2 min-w-0">
              <div className="w-8 h-8 rounded-lg bg-teal-700 text-white flex items-center justify-center shrink-0">
                <PhoneCall className="w-4 h-4" />
              </div>
              <div className="min-w-0">
                <div className="text-[10px] text-teal-800 dark:text-teal-300 font-medium">
                  رقم الهاتف والموبايل
                </div>
                <div dir="ltr" className="font-mono text-sm font-bold text-slate-900 dark:text-white text-right">
                  {DEVELOPER_INFO.phone}
                </div>
              </div>
            </div>

            <button
              type="button"
              onClick={handleCopyPhone}
              className={`inline-flex items-center gap-1 px-2.5 py-1.5 rounded-lg text-xs font-bold transition-all shrink-0 ${
                copiedPhone
                  ? 'bg-emerald-600 text-white'
                  : 'bg-white dark:bg-slate-800 text-teal-800 dark:text-teal-200 hover:bg-teal-100 dark:hover:bg-teal-900/60 border border-teal-300 dark:border-teal-700'
              }`}
              title="نسخ رقم الهاتف"
            >
              {copiedPhone ? (
                <>
                  <Check className="w-3.5 h-3.5" />
                  <span>تم النسخ</span>
                </>
              ) : (
                <>
                  <Copy className="w-3.5 h-3.5" />
                  <span>نسخ الرقم</span>
                </>
              )}
            </button>
          </div>

          {/* أزرار الإجراء السريع: اتصال، واتساب، بريد */}
          <div className="grid grid-cols-3 gap-2 pt-0.5">
            <a
              href={`tel:${DEVELOPER_INFO.internationalPhone}`}
              className="flex items-center justify-center gap-1.5 py-2 px-2 rounded-lg bg-emerald-700 hover:bg-emerald-800 text-white text-xs font-bold transition-colors text-center shadow-xs"
            >
              <PhoneCall className="w-3.5 h-3.5" />
              <span>اتصال هاتفي</span>
            </a>

            <a
              href={`https://wa.me/201021115587?text=${encodeURIComponent(
                'السلام عليكم ورحمة الله وبركاته، جزاكم الله خيراً على تطبيق رفيق القرآن المبارك.'
              )}`}
              target="_blank"
              rel="noopener noreferrer"
              className="flex items-center justify-center gap-1.5 py-2 px-2 rounded-lg bg-[#25D366] hover:bg-[#20ba59] text-white text-xs font-bold transition-colors text-center shadow-xs"
            >
              <MessageCircle className="w-3.5 h-3.5" />
              <span>واتساب</span>
            </a>

            <a
              href={`mailto:${DEVELOPER_INFO.email}?subject=${encodeURIComponent(
                'تطبيق رفيق القرآن — رسالة إلى معد التطبيق'
              )}`}
              className="flex items-center justify-center gap-1.5 py-2 px-2 rounded-lg bg-slate-700 hover:bg-slate-800 text-white text-xs font-bold transition-colors text-center shadow-xs"
            >
              <Mail className="w-3.5 h-3.5" />
              <span>إيميل</span>
            </a>
          </div>

          <a
            href={DEVELOPER_INFO.facebookUrl}
            target="_blank"
            rel="noopener noreferrer"
            aria-label={DEVELOPER_INFO.facebookPageName}
            className="w-full flex items-center justify-center gap-2.5 py-2.5 px-4 rounded-xl bg-gradient-to-r from-[#1877F2] to-[#0D65D9] hover:from-[#166FE5] hover:to-[#0B59C2] text-white text-sm font-bold transition-all shadow-sm"
          >
            <span className="w-6 h-6 rounded-full bg-white text-[#1877F2] flex items-center justify-center shrink-0 shadow-xs">
              <svg viewBox="0 0 24 24" className="w-4 h-4 fill-current" aria-hidden="true">
                <path d="M13.5 22v-8h2.7l.4-3h-3.1V9.1c0-.9.3-1.5 1.6-1.5h1.6V4.9c-.3 0-1.3-.1-2.4-.1-2.4 0-4 1.4-4 4.1V11H7.7v3h2.6v8h3.2z" />
              </svg>
            </span>
            <span>{DEVELOPER_INFO.facebookPageName}</span>
          </a>
        </div>

        {/* لوحة الدعاء المبارك المنظمة والمزخرفة للمُعِدّ ووالديه */}
        <div className="relative rounded-2xl p-4 sm:p-5 bg-gradient-to-b from-[#0B3D35] via-[#08302A] to-[#05211D] text-amber-50 border-2 border-[#D4AF37]/60 shadow-lg overflow-hidden space-y-3.5">
          {/* زخرفة هندسية إسلامية خفيفة في الخلفية */}
          <div className="absolute inset-0 opacity-10 pointer-events-none bg-[radial-gradient(#D4AF37_1px,transparent_1px)] [background-size:16px_16px]" />

          {/* عنوان لوحة الدعاء */}
          <div className="relative z-10 flex items-center justify-center gap-2 border-b border-[#D4AF37]/35 pb-2">
            <span className="text-amber-400 font-bold text-sm sm:text-base font-display">
              دعاء مبارك لمُعِدّ التطبيق ولوالديه
            </span>
          </div>

          {/* الآية الكريمة بخط المصحف الشريف */}
          <div className="relative z-10 text-center py-1">
            <p className="font-quran text-base sm:text-lg text-amber-200 font-bold leading-relaxed">
              ﴿ رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ ﴾
            </p>
            <span className="text-[11px] text-amber-300/80 font-medium">[سورة إبراهيم: 41]</span>
          </div>

          {/* متن الدعاء الشامل بالمأثور والمشكول */}
          <div className="relative z-10 rounded-xl bg-black/25 p-3.5 border border-[#D4AF37]/30 text-right space-y-2 text-xs sm:text-sm leading-6 sm:leading-7 text-emerald-50 font-amiri">
            <p className="font-semibold text-amber-100">
              اللَّهُمَّ اغْفِرْ لِعَبْدِكَ الْفَقِيرِ إِلَيْكَ{' '}
              <span className="text-amber-300 font-bold underline decoration-amber-500/60">
                مَمْدُوحْ إِدْرِيسْ صِدِّيقْ
              </span>{' '}
              وَلِوَالِدَيْهِ، وَارْحَمْهُمَا كَمَا رَبَّيَاهُ صَغِيرًا.
            </p>
            <p>
              اللَّهُمَّ اجْعَلْ هَذَا الْعَمَلَ الْمُبَارَكَ (تطبيق رفيق القرآن) صَدَقَةً جَارِيَةً
              عَنْهُ وَعَنْ وَالِدَيْهِ إِلَى يَوْمِ الدِّينِ، وَتَقَبَّلْهُ يَا رَبَّنَا بِقَبُولٍ
              حَسَنٍ، وَثَقِّلْ بِهِ مَوَازِينَهُمْ يَوْمَ الْقِيَامَةِ.
            </p>
            <p>
              اللَّهُمَّ بَارِكْ لَهُ فِي عُمُرِهِ وَعَمَلِهِ وَرِزْقِهِ وَأَهْلِهِ وَذُرِّيَّتِهِ،
              وَفَرِّجْ هَمَّهُ وَاقْضِ حَاجَتَهُ، وَأَسْكِنْهُ وَوَالِدَيْهِ الْفِرْدَوْسَ الأَعْلَىٰ
              مِنَ الْجَنَّةِ مَعَ النَّبِيِّينَ وَالصِّدِّيقِينَ وَالشُّهَدَاءِ وَالصَّالِحِينَ..
              آمِينَ يَا رَبَّ الْعَالَمِينَ.
            </p>
          </div>

          {/* تفاعل تأمين الدعاء ومشاركة الدعاء */}
          <div className="relative z-10 flex flex-col sm:flex-row items-center justify-between gap-2 pt-1">
            <button
              type="button"
              onClick={handleSayAmen}
              className={`w-full sm:w-auto flex-1 inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-xl font-bold text-xs sm:text-sm transition-all shadow-md ${
                hasPrayed
                  ? 'bg-amber-400 text-teal-950 ring-2 ring-amber-300'
                  : 'bg-gradient-to-r from-amber-500 to-amber-600 hover:from-amber-400 hover:to-amber-500 text-teal-950 active:scale-95'
              }`}
            >
              <Heart className={`w-4 h-4 ${hasPrayed ? 'fill-rose-700 text-rose-700' : ''}`} />
              <span>
                {hasPrayed ? 'جزاك الله خيراً.. استجاب الله دعاءك' : 'آمِينَ يَا رَبَّ الْعَالَمِينَ'}
              </span>
              <span className="text-[11px] opacity-80 tabular-nums font-mono font-normal">
                ({amenCount})
              </span>
            </button>

            <button
              type="button"
              onClick={handleCopyDuaa}
              className={`w-full sm:w-auto inline-flex items-center justify-center gap-1.5 px-3 py-2.5 rounded-xl text-xs font-semibold border transition-all ${
                copiedDuaa
                  ? 'bg-emerald-600 border-emerald-400 text-white'
                  : 'bg-white/10 hover:bg-white/20 border-white/20 text-amber-100'
              }`}
              title="نسخ ومشاركة بطاقة الدعاء"
            >
              {copiedDuaa ? (
                <>
                  <Check className="w-3.5 h-3.5" />
                  <span>تم نسخ بطاقة الدعاء</span>
                </>
              ) : (
                <>
                  <Share2 className="w-3.5 h-3.5" />
                  <span>مشاركة الدعاء</span>
                </>
              )}
            </button>
          </div>
        </div>

        {/* زر الإغلاق السفلي */}
        <div className="pt-1 flex items-center justify-center">
          <button
            type="button"
            onClick={onClose}
            className="w-full sm:w-1/2 py-2 px-4 rounded-xl bg-slate-200/90 dark:bg-slate-800 text-slate-800 dark:text-slate-200 text-xs font-bold hover:bg-slate-300 dark:hover:bg-slate-700 transition-colors"
          >
            إغلاق
          </button>
        </div>
      </div>
    </div>
  );
}
