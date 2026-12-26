import { useEffect, useMemo, useState } from 'react';
import {
  CheckCircle2,
  Circle,
  MoonStar,
  RotateCcw,
  Sparkles,
  BookOpenCheck,
} from 'lucide-react';

type PaletteLike = {
  card: string;
  text: string;
  muted: string;
  accent: string;
  primaryBg: string;
  chipActive: string;
  chipIdle: string;
};

const CHECKLIST_STORAGE_KEY = 'rafiq_rajab_shaban_checklist_v1';

interface PrepItem {
  id: string;
  title: string;
  subtitle: string;
}

const PREP_ITEMS: PrepItem[] = [
  {
    id: 'mon_thu',
    title: 'صيام الإثنين والخميس ما استطعت',
    subtitle: 'سنة ثابتة عن النبي ﷺ تعوّد النفس على الصيام قبل رمضان',
  },
  {
    id: 'white_days',
    title: 'صيام الأيام البيض (١٣، ١٤، ١٥)',
    subtitle: 'ثلاثة أيام من كل شهر هجري كصيام الدهر',
  },
  {
    id: 'daily_wird',
    title: 'تهيئة الورد اليومي وخطة الختمة',
    subtitle: 'تثبيت مقدار قراءة يومي يسهل الاستمرار عليه في رمضان',
  },
  {
    id: 'qada_fasts',
    title: 'قضاء ما فات من صيام رمضان الماضي',
    subtitle: 'إبراء الذمة قبل دخول شهر رمضان المبارك',
  },
  {
    id: 'charity',
    title: 'صدقة أو مساهمة في إطعام الطعام',
    subtitle: 'توسعة على المحتاجين وتهيئة لإكثار الخير في رمضان',
  },
  {
    id: 'adhkar',
    title: 'المواظبة على أذكار الصباح والمساء',
    subtitle: 'حفظ للقلب واللسان وتعويد على دوام الذكر',
  },
  {
    id: 'istighfar',
    title: 'التوبة والاستغفار وتصفية القلوب',
    subtitle: 'الابتعاد عن الخصومات وطلب العفو والرضا',
  },
  {
    id: 'memorize',
    title: 'مراجعة أو حفظ سورة للقيام والتراويح',
    subtitle: 'مراجعة جزء أو سور مختارة لتثبيت القراءة في الصلاة',
  },
];

function toArabicDigits(value: number): string {
  return String(value).replace(/\d/g, (d) => '٠١٢٣٤٥٦٧٨٩'[Number(d)]);
}

function getHijriMonthAndDay(date: Date): { month: number; day: number; year: number } | null {
  try {
    const parts = new Intl.DateTimeFormat('en-u-ca-islamic-umalqura', {
      year: 'numeric',
      month: 'numeric',
      day: 'numeric',
    }).formatToParts(date);
    const month = Number(parts.find((p) => p.type === 'month')?.value);
    const day = Number(parts.find((p) => p.type === 'day')?.value);
    const year = Number(parts.find((p) => p.type === 'year')?.value);
    if (!Number.isFinite(month) || !Number.isFinite(day) || !Number.isFinite(year)) return null;
    return { month, day, year };
  } catch {
    return null;
  }
}

export function RajabShabanPanel({ palette }: { palette: PaletteLike }) {
  const todayHijri = useMemo(() => getHijriMonthAndDay(new Date()), []);
  const defaultTab: 'rajab' | 'shaban' = todayHijri?.month === 8 ? 'shaban' : 'rajab';
  const [activeTab, setActiveTab] = useState<'rajab' | 'shaban'>(defaultTab);
  const [checkedIds, setCheckedIds] = useState<string[]>(() => {
    try {
      const raw = localStorage.getItem(CHECKLIST_STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (Array.isArray(parsed)) return parsed.filter((x) => typeof x === 'string');
      }
    } catch {
      // ignore storage errors
    }
    return [];
  });

  useEffect(() => {
    try {
      localStorage.setItem(CHECKLIST_STORAGE_KEY, JSON.stringify(checkedIds));
    } catch {
      // ignore storage errors
    }
  }, [checkedIds]);

  const daysUntilRamadan = useMemo(() => {
    const start = new Date();
    start.setHours(12, 0, 0, 0);
    const nowParts = getHijriMonthAndDay(start);
    if (nowParts?.month === 9) return 0;
    for (let offset = 1; offset <= 360; offset += 1) {
      const probe = new Date(start.getTime() + offset * 86400000);
      const p = getHijriMonthAndDay(probe);
      if (p && p.month === 9 && p.day === 1) {
        return offset;
      }
    }
    return null;
  }, []);

  const currentSeasonBadge = useMemo(() => {
    if (!todayHijri) return 'الاستعداد لرمضان';
    if (todayHijri.month === 7) return 'نحن في شهر رجب المبارك';
    if (todayHijri.month === 8) return 'نحن في شهر شعبان المبارك';
    if (todayHijri.month === 9) return 'رمضان مبارك — تقبل الله طاعتكم';
    return 'الاستعداد لموسم الطاعات';
  }, [todayHijri]);

  const progressPct = Math.round((checkedIds.length / PREP_ITEMS.length) * 100);

  const toggleItem = (id: string) => {
    setCheckedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  };

  return (
    <div className={`rounded-2xl border p-3.5 space-y-3 ${palette.card}`}>
      {/* Header */}
      <div className="flex items-start justify-between gap-2">
        <div className="flex items-center gap-2 min-w-0">
          <div className={`w-9 h-9 rounded-xl ${palette.primaryBg} text-white flex items-center justify-center shrink-0`}>
            <MoonStar className="w-5 h-5" />
          </div>
          <div className="min-w-0">
            <div className="text-xs font-bold leading-tight">
              نفحات رجب وشعبان والاستعداد لرمضان
            </div>
            <div className={`text-[10px] mt-0.5 ${palette.muted}`}>{currentSeasonBadge}</div>
          </div>
        </div>

        {daysUntilRamadan !== null && (
          <div className="shrink-0 rounded-xl bg-[#C9A243]/15 border border-[#C9A243]/30 px-2.5 py-1 text-center">
            {daysUntilRamadan === 0 ? (
              <div className={`text-[10px] font-bold ${palette.accent}`}>رمضان الآن</div>
            ) : (
              <>
                <div className={`text-xs font-bold tabular-nums leading-tight ${palette.accent}`}>
                  {toArabicDigits(daysUntilRamadan)}
                </div>
                <div className={`text-[9px] leading-tight ${palette.muted}`}>يوماً لرمضان</div>
              </>
            )}
          </div>
        )}
      </div>

      {/* Rajab / Shaban tabs */}
      <div className="grid grid-cols-2 gap-1.5">
        <button
          type="button"
          onClick={() => setActiveTab('rajab')}
          className={`py-2 px-2 rounded-xl text-[11px] font-bold border transition cursor-pointer ${
            activeTab === 'rajab'
              ? `${palette.chipActive} border-transparent`
              : `${palette.chipIdle} border-black/10`
          }`}
        >
          شهر رجب (الحرام)
        </button>
        <button
          type="button"
          onClick={() => setActiveTab('shaban')}
          className={`py-2 px-2 rounded-xl text-[11px] font-bold border transition cursor-pointer ${
            activeTab === 'shaban'
              ? `${palette.chipActive} border-transparent`
              : `${palette.chipIdle} border-black/10`
          }`}
        >
          شهر شعبان (رفع الأعمال)
        </button>
      </div>

      {/* Authentic Sunni content */}
      {activeTab === 'rajab' ? (
        <div className="rounded-xl bg-black/[0.03] dark:bg-white/[0.05] p-3 space-y-2 text-[11px] leading-relaxed">
          <div className="flex items-center gap-1.5 font-bold">
            <Sparkles className={`w-3.5 h-3.5 ${palette.accent}`} />
            <span>فضل شهر رجب عند أهل السنة والجماعة</span>
          </div>
          <p className="font-semibold text-[11px] leading-6">
            قال تعالى: ﴿إِنَّ عِدَّةَ الشُّهُورِ عِندَ اللَّهِ اثْنَا عَشَرَ شَهْرًا فِي كِتَابِ اللَّهِ يَوْمَ خَلَقَ السَّمَاوَاتِ وَالْأَرْضَ مِنْهَا أَرْبَعَةٌ حُرُمٌ﴾{' '}
            <span className={`text-[10px] font-normal ${palette.muted}`}>(التوبة: ٣٦)</span>
          </p>
          <ul className={`list-disc pr-4 space-y-1 text-[10.5px] ${palette.muted}`}>
            <li>هو أحد الأشهر الحرم الأربعة التي يعظّم الله شأنها وينهى فيها عن الظلم والمعاصي.</li>
            <li>يُستحب فيه الإكثار من التوبة والاستغفار، والصيام المشروع كالإثنين والخميس والأيام البيض (١٣، ١٤، ١٥).</li>
            <li>فرصة مبكرة لترتيب ورد القرآن الكريم وقضاء ما فات من صيام رمضان الماضي.</li>
          </ul>
          <div className={`rounded-lg border border-amber-500/25 bg-amber-500/10 px-2.5 py-1.5 text-[10px] ${palette.text}`}>
            <span className="font-bold">تنبيه علمي موثق: </span>
            لم يثبت تخصيص رجب بصيام أو صلاة معينة بحديث صحيح؛ ودعاء «اللهم بارك لنا في رجب وشعبان وبلغنا رمضان» معناه حسنٌ للدعاء، لكنه لم يثبت مرفوعاً بسند صحيح عن النبي ﷺ.
          </div>
        </div>
      ) : (
        <div className="rounded-xl bg-black/[0.03] dark:bg-white/[0.05] p-3 space-y-2 text-[11px] leading-relaxed">
          <div className="flex items-center gap-1.5 font-bold">
            <BookOpenCheck className={`w-3.5 h-3.5 ${palette.accent}`} />
            <span>فضل شهر شعبان والاستعداد المباشر لرمضان</span>
          </div>
          <p className="font-semibold text-[11px] leading-6">
            عن أسامة بن زيد رضي الله عنهما قال: قلت يا رسول الله لم أرك تصوم شهراً من الشهور ما تصوم من شعبان؟ قال:{' '}
            «ذَلِكَ شَهْرٌ يَغْفُلُ النَّاسُ عَنْهُ بَيْنَ رَجَبٍ وَرَمَضَانَ، وَهُوَ شَهْرٌ تُرْفَعُ فِيهِ الأَعْمَالُ إِلَى رَبِّ الْعَالَمِينَ، فَأُحِبُّ أَنْ يُرْفَعَ عَمَلِي وَأَنَا صَائِمٌ»{' '}
            <span className={`text-[10px] font-normal ${palette.muted}`}>(رواه النسائي)</span>
          </p>
          <ul className={`list-disc pr-4 space-y-1 text-[10.5px] ${palette.muted}`}>
            <li>يُسن الإكثار من الصيام في شعبان لمن قدر عليه، مع تجنب صيام يوم الشك لآخر يوم منه.</li>
            <li>شهر التمهيد القريب لرمضان: تصفية القلوب، إتمام القضاء، وتكثيف الورد القرآني والصدقة.</li>
            <li>المحافظة على صيام الأيام البيض (١٣، ١٤، ١٥) وسنة الإثنين والخميس.</li>
          </ul>
          <div className={`rounded-lg border border-amber-500/25 bg-amber-500/10 px-2.5 py-1.5 text-[10px] ${palette.text}`}>
            <span className="font-bold">توجيه وسطي: </span>
            يُغتنم شعبان بالطاعات الثابتة والصفح وكثرة الاستغفار دون تخصيص ليلة النصف بعبادات مخترعة أو بدع غير ثابتة.
          </div>
        </div>
      )}

      {/* Checklist progress */}
      <div className="space-y-2 pt-1 border-t border-black/10 dark:border-white/10">
        <div className="flex items-center justify-between gap-2">
          <div>
            <div className="text-[11px] font-bold">خطة الاستعداد العملية لرمضان</div>
            <div className={`text-[10px] ${palette.muted}`}>
              تم إنجاز {toArabicDigits(checkedIds.length)} من {toArabicDigits(PREP_ITEMS.length)} أعمال ({toArabicDigits(progressPct)}%)
            </div>
          </div>
          {checkedIds.length > 0 && (
            <button
              type="button"
              onClick={() => setCheckedIds([])}
              className={`inline-flex items-center gap-1 rounded-lg border border-black/15 dark:border-white/15 px-2 py-1 text-[10px] font-semibold ${palette.muted} hover:opacity-80 cursor-pointer`}
            >
              <RotateCcw className="w-3 h-3" />
              <span>إعادة</span>
            </button>
          )}
        </div>

        <div className="w-full h-2 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden">
          <div
            className={`h-full rounded-full ${palette.primaryBg} transition-all duration-300`}
            style={{ width: `${progressPct}%` }}
          />
        </div>

        <div className="space-y-1.5">
          {PREP_ITEMS.map((item) => {
            const done = checkedIds.includes(item.id);
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => toggleItem(item.id)}
                className={`w-full flex items-start gap-2 rounded-xl border p-2.5 text-right transition cursor-pointer ${
                  done
                    ? 'border-emerald-600/35 bg-emerald-600/10'
                    : 'border-black/10 dark:border-white/10 hover:bg-black/[0.03] dark:hover:bg-white/[0.04]'
                }`}
              >
                {done ? (
                  <CheckCircle2 className="w-4 h-4 text-emerald-600 dark:text-emerald-400 shrink-0 mt-0.5" />
                ) : (
                  <Circle className={`w-4 h-4 shrink-0 mt-0.5 ${palette.muted}`} />
                )}
                <div className="min-w-0 flex-1">
                  <div className={`text-[11px] font-bold leading-tight ${done ? 'line-through opacity-75' : ''}`}>
                    {item.title}
                  </div>
                  <div className={`text-[9.5px] mt-0.5 leading-snug ${palette.muted}`}>
                    {item.subtitle}
                  </div>
                </div>
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
}
