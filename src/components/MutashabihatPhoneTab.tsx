import { useMemo, useState } from 'react';
import { BookOpen, ChevronDown, ChevronLeft, GitCompareArrows, Search, Sparkles, Trophy } from 'lucide-react';
import {
  MUTASHABIHAT_CATEGORIES,
  MUTASHABIHAT_GROUPS,
  type MutashabihGroup,
} from '../data/mutashabihatCatalog';
import type { PhonePalette } from './MoreUsefulPanels';
import { MutashabihatQuizPanel } from './MutashabihatQuizPanel';

function normalizeArabicForSearch(input: string): string {
  return input
    .replace(/[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640]/g, '')
    .replace(/[\u0671\u0622\u0623\u0625]/g, 'ا')
    .replace(/ى/g, 'ي')
    .replace(/ة/g, 'ه')
    .trim()
    .toLowerCase();
}

function toArabicDigits(n: number | string): string {
  return String(n).replace(/\d/g, (d) => '٠١٢٣٤٥٦٧٨٩'[Number(d)] ?? d);
}

interface MutashabihatPhoneTabProps {
  palette: PhonePalette;
  onOpenVersePage: (page: number) => void;
}

export function MutashabihatPhoneTab({
  palette,
  onOpenVersePage,
}: MutashabihatPhoneTabProps) {
  const [activeMode, setActiveMode] = useState<'browse' | 'quiz'>('browse');
  const [query, setQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<string>('الكل');
  const [expandedId, setExpandedId] = useState<string | null>(
    MUTASHABIHAT_GROUPS[0]?.id ?? null
  );
  const [visibleCount, setVisibleCount] = useState<number>(40);

  const filteredGroups: MutashabihGroup[] = useMemo(() => {
    const q = normalizeArabicForSearch(query);
    return MUTASHABIHAT_GROUPS.filter((g) => {
      if (selectedCategory !== 'الكل' && g.categoryAr !== selectedCategory) {
        return false;
      }
      if (!q) return true;
      const haystack = normalizeArabicForSearch(
        [
          g.titleAr,
          g.categoryAr,
          g.hintAr,
          ...g.verses.map((v) => `${v.surahNameAr} ${v.ayahNumber} ${v.textUthmani}`),
        ].join(' ')
      );
      return haystack.includes(q);
    });
  }, [query, selectedCategory]);

  return (
    <div className="flex-1 overflow-y-auto p-3.5 space-y-3">
      {/* مقدمة القسم */}
      <div className={`rounded-2xl border p-3.5 space-y-1.5 ${palette.card}`}>
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-xl bg-teal-700/10 dark:bg-teal-400/15 flex items-center justify-center shrink-0">
              <GitCompareArrows className={`w-4 h-4 ${palette.accent}`} />
            </div>
            <div>
              <div className="text-xs font-bold">متشابهات القرآن وضوابط الحفظ</div>
              <div className={`text-[10px] ${palette.muted}`}>
                {toArabicDigits(MUTASHABIHAT_GROUPS.length)} موضوعاً موثقاً برسم مصحف المدينة المنورة
              </div>
            </div>
          </div>
          <span className={`text-[10px] font-bold px-2 py-1 rounded-lg bg-[#C9A243]/15 ${palette.accent}`}>
            حفص عن عاصم
          </span>
        </div>
      </div>

      {/* التبديل بين الفهرس والاختبار السريع */}
      <div className={`grid grid-cols-2 gap-1.5 p-1 rounded-2xl border ${palette.card}`}>
        <button
          type="button"
          onClick={() => setActiveMode('browse')}
          className={`py-2 rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1.5 transition-colors ${
            activeMode === 'browse' ? palette.chipActive : palette.muted
          }`}
        >
          <GitCompareArrows className="w-3.5 h-3.5" />
          <span>فهرس المتشابهات</span>
        </button>
        <button
          type="button"
          onClick={() => setActiveMode('quiz')}
          className={`py-2 rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1.5 transition-colors ${
            activeMode === 'quiz' ? palette.chipActive : palette.muted
          }`}
        >
          <Trophy className="w-3.5 h-3.5" />
          <span>اختبار الحفظ السريع</span>
        </button>
      </div>

      {activeMode === 'quiz' ? (
        <MutashabihatQuizPanel
          palette={palette}
          onOpenVersePage={onOpenVersePage}
        />
      ) : (
        <>
      {/* مربع البحث */}
      <div className="relative">
        <Search className={`w-3.5 h-3.5 absolute right-3 top-1/2 -translate-y-1/2 ${palette.muted}`} />
        <input
          type="text"
          value={query}
          onChange={(e) => {
            setQuery(e.target.value);
            setVisibleCount(40);
          }}
          placeholder="ابحث باسم السورة أو كلمة من الآية المتشابهة..."
          className="w-full pr-8 pl-3 py-2 text-xs rounded-xl border border-[#C9A243]/35 bg-black/5 dark:bg-white/5 focus:outline-none"
        />
      </div>

      {/* تصنيف السور والموضوعات */}
      <div className="flex items-center gap-1.5 overflow-x-auto pb-1">
        {MUTASHABIHAT_CATEGORIES.map((cat) => {
          const active = selectedCategory === cat;
          return (
            <button
              key={cat}
              type="button"
              onClick={() => {
                setSelectedCategory(cat);
                setVisibleCount(40);
              }}
              className={`min-h-[32px] px-2.5 py-1 rounded-lg text-[10px] font-bold whitespace-nowrap shrink-0 transition-colors ${
                active ? palette.chipActive : palette.chipIdle
              }`}
            >
              {cat}
            </button>
          );
        })}
      </div>

      {/* قائمة مجموعات المتشابهات */}
      <div className="space-y-2.5">
        {filteredGroups.length === 0 ? (
          <div className={`rounded-2xl border p-6 text-center space-y-1 ${palette.card}`}>
            <div className="text-xs font-bold">لا توجد نتائج مطابقة</div>
            <div className={`text-[10px] ${palette.muted}`}>
              جرّب البحث بكلمة أخرى أو اختيار تصنيف «الكل»
            </div>
          </div>
        ) : (
          <>
            {filteredGroups.slice(0, visibleCount).map((group) => {
              const isExpanded = expandedId === group.id;
              return (
                <div
                  key={group.id}
                  className={`rounded-2xl border overflow-hidden ${palette.card}`}
                >
                  <button
                    type="button"
                    onClick={() => setExpandedId(isExpanded ? null : group.id)}
                    className="w-full p-3 text-right flex items-start justify-between gap-2 hover:bg-black/[0.03] dark:hover:bg-white/[0.03] transition-colors"
                  >
                    <div className="min-w-0 space-y-1">
                      <div className="flex items-center gap-1.5 flex-wrap">
                        <span className={`text-[9px] font-bold px-2 py-0.5 rounded-md bg-teal-700/10 dark:bg-teal-400/15 ${palette.accent}`}>
                          {group.categoryAr}
                        </span>
                        <span className={`text-[9px] font-bold tabular-nums ${palette.muted}`}>
                          {toArabicDigits(group.verses.length)} مواضع
                        </span>
                      </div>
                      <div className="text-xs font-bold leading-5">{group.titleAr}</div>
                    </div>
                    {isExpanded ? (
                      <ChevronDown className={`w-4 h-4 shrink-0 mt-1 ${palette.muted}`} />
                    ) : (
                      <ChevronLeft className={`w-4 h-4 shrink-0 mt-1 ${palette.muted}`} />
                    )}
                  </button>

                  {isExpanded && (
                    <div className="px-3 pb-3 pt-1 border-t border-[#C9A243]/20 space-y-2.5">
                      {/* ضابط الحفظ */}
                      <div className="rounded-xl bg-[#C9A243]/12 border border-[#C9A243]/30 p-2.5 space-y-1">
                        <div className={`flex items-center gap-1 text-[10px] font-bold ${palette.accent}`}>
                          <Sparkles className="w-3.5 h-3.5 shrink-0" />
                          <span>ضابط التفريق والحفظ</span>
                        </div>
                        <p className="text-[11px] leading-5 opacity-90">{group.hintAr}</p>
                      </div>

                      {/* الآيات المتشابهة بالرسم العثماني */}
                      <div className="space-y-2">
                        {group.verses.map((v) => (
                          <div
                            key={`${group.id}_${v.surahNumber}_${v.ayahNumber}`}
                            className="rounded-xl border border-black/10 dark:border-white/10 bg-black/[0.025] dark:bg-white/[0.03] p-2.5 space-y-2"
                          >
                            <div className="flex items-center justify-between gap-2">
                              <span className={`text-[10px] font-bold ${palette.accent}`}>
                                سورة {v.surahNameAr} · آية {toArabicDigits(v.ayahNumber)}
                              </span>
                              <button
                                type="button"
                                onClick={() => onOpenVersePage(v.page)}
                                className={`px-2 py-1 rounded-lg text-[10px] font-bold text-white inline-flex items-center gap-1 ${palette.primaryBg} hover:opacity-90`}
                              >
                                <BookOpen className="w-3 h-3" />
                                <span>المصحف · ص {toArabicDigits(v.page)}</span>
                              </button>
                            </div>
                            <p className="font-uthmani text-sm leading-7 text-right">
                              {v.textUthmani}
                            </p>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              );
            })}
            {filteredGroups.length > visibleCount && (
              <button
                type="button"
                onClick={() => setVisibleCount((prev) => prev + 40)}
                className={`w-full py-2.5 rounded-xl border border-[#C9A243]/40 text-xs font-bold ${palette.accent} hover:bg-[#C9A243]/10 transition-colors`}
              >
                عرض المزيد (متبقي {toArabicDigits(filteredGroups.length - visibleCount)} موضوعاً)
              </button>
            )}
          </>
        )}
      </div>
        </>
      )}
    </div>
  );
}
