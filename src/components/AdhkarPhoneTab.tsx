import { useEffect, useState } from 'react';
import { BellRing, CheckCircle2, RotateCcw } from 'lucide-react';

interface DhikrEntry {
  id: string;
  category:
    | 'morning'
    | 'evening'
    | 'after_prayer'
    | 'sleep'
    | 'waking'
    | 'mosque'
    | 'home'
    | 'praise'
    | 'duas'
    | 'quran_duas'
    | 'distress'
    | 'rizq'
    | 'ruqyah';
  text: string;
  ref: string;
  target: number;
}

const CATEGORIES = [
  { id: 'morning', label: 'الصباح' },
  { id: 'evening', label: 'المساء' },
  { id: 'after_prayer', label: 'بعد الصلاة' },
  { id: 'duas', label: 'أدعية نبوية' },
  { id: 'quran_duas', label: 'أدعية قرآنية' },
  { id: 'distress', label: 'الكرب والهم' },
  { id: 'rizq', label: 'الرزق والدين' },
  { id: 'ruqyah', label: 'الرقية والشفاء' },
  { id: 'sleep', label: 'النوم' },
  { id: 'waking', label: 'الاستيقاظ' },
  { id: 'mosque', label: 'المسجد' },
  { id: 'home', label: 'المنزل والسفر' },
  { id: 'praise', label: 'التسبيح' },
] as const;

const ADHKAR: DhikrEntry[] = [
  // أذكار الصباح
  {
    id: 'm1',
    category: 'morning',
    text: 'أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.',
    ref: 'حصن المسلم — مرة واحدة',
    target: 1,
  },
  {
    id: 'm2',
    category: 'morning',
    text: 'اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.',
    ref: 'رواه الترمذي — مرة واحدة',
    target: 1,
  },
  {
    id: 'm3',
    category: 'morning',
    text: 'بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.',
    ref: 'رواه أبو داود والترمذي — 3 مرات',
    target: 3,
  },
  {
    id: 'm4',
    category: 'morning',
    text: 'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.',
    ref: 'رواه مسلم — 3 مرات',
    target: 3,
  },
  // أذكار المساء
  {
    id: 'e1',
    category: 'evening',
    text: 'أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ.',
    ref: 'حصن المسلم — مرة واحدة',
    target: 1,
  },
  {
    id: 'e2',
    category: 'evening',
    text: 'أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.',
    ref: 'رواه مسلم — 3 مرات',
    target: 3,
  },
  {
    id: 'e3',
    category: 'evening',
    text: 'اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ.',
    ref: 'سيد الاستغفار (رواه البخاري) — مرة واحدة',
    target: 1,
  },
  // أذكار بعد الصلاة
  {
    id: 'p1',
    category: 'after_prayer',
    text: 'أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.',
    ref: 'رواه مسلم — 3 مرات',
    target: 3,
  },
  {
    id: 'p2',
    category: 'after_prayer',
    text: 'اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.',
    ref: 'رواه أبو داود — مرة واحدة',
    target: 1,
  },
  // الأدعية النبوية الجامعة
  {
    id: 'd1',
    category: 'duas',
    text: 'رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.',
    ref: 'متفق عليه — 3 مرات',
    target: 3,
  },
  {
    id: 'd2',
    category: 'duas',
    text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى.',
    ref: 'رواه مسلم — مرة واحدة',
    target: 1,
  },
  {
    id: 'd3',
    category: 'duas',
    text: 'اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي.',
    ref: 'رواه مسلم — مرة واحدة',
    target: 1,
  },
  {
    id: 'd4',
    category: 'duas',
    text: 'اللَّهُمَّ يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ.',
    ref: 'رواه الترمذي — 3 مرات',
    target: 3,
  },
  {
    id: 'd5',
    category: 'duas',
    text: 'اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي.',
    ref: 'رواه الترمذي وابن ماجه — 10 مرات',
    target: 10,
  },
  {
    id: 'd6',
    category: 'duas',
    text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْماً نَافِعاً، وَرِزْقاً طَيِّباً، وَعَمَلاً مُتَقَبَّلاً.',
    ref: 'رواه ابن ماجه — بعد الفجر',
    target: 1,
  },
  // أدعية قرآنية مباركة
  {
    id: 'qd1',
    category: 'quran_duas',
    text: 'رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً إِنَّكَ أَنتَ الْوَهَّابُ.',
    ref: 'سورة آل عمران (٨) — مرة واحدة',
    target: 1,
  },
  {
    id: 'qd2',
    category: 'quran_duas',
    text: 'رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَاماً.',
    ref: 'سورة الفرقان (٧٤) — مرة واحدة',
    target: 1,
  },
  {
    id: 'qd3',
    category: 'quran_duas',
    text: 'رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي يَفْقَهُوا قَوْلِي.',
    ref: 'سورة طه (٢٥-٢٨) — مرة واحدة',
    target: 1,
  },
  {
    id: 'qd4',
    category: 'quran_duas',
    text: 'رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيراً.',
    ref: 'الدعاء للوالدين — سورة الإسراء (٢٤)',
    target: 3,
  },
  // دعاء الكرب والهم
  {
    id: 'dis1',
    category: 'distress',
    text: 'لَا إِلَهَ إِلَّا اللَّهُ العَظِيمُ الحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ العَرْشِ العَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الأَرْضِ وَرَبُّ العَرْشِ الكَرِيمِ.',
    ref: 'دعاء الكرب (متفق عليه) — 3 مرات',
    target: 3,
  },
  {
    id: 'dis2',
    category: 'distress',
    text: 'اللَّهُمَّ رَحْمَتَكَ أَرْجُو فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ.',
    ref: 'رواه أبو داود — مرة واحدة',
    target: 1,
  },
  {
    id: 'dis3',
    category: 'distress',
    text: 'لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ.',
    ref: 'دعاء ذي النون عليه السلام — 10 مرات',
    target: 10,
  },
  // الرزق وقضاء الدين
  {
    id: 'rz1',
    category: 'rizq',
    text: 'اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ.',
    ref: 'رواه الترمذي — مرة واحدة',
    target: 1,
  },
  {
    id: 'rz2',
    category: 'rizq',
    text: 'اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَأَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ، وَأَعُوذُ بِكَ مِنْ غَلَبَةِ الدَّيْنِ وَقَهْرِ الرِّجَالِ.',
    ref: 'رواه البخاري — مرة واحدة',
    target: 1,
  },
  {
    id: 'rz3',
    category: 'rizq',
    text: 'اللَّهُمَّ اغْفِرْ لِي، وَارْحَمْنِي، وَاهْدِنِي، وَعَافِنِي، وَارْزُقْنِي.',
    ref: 'رواه مسلم — 3 مرات',
    target: 3,
  },
  // الرقية والشفاء
  {
    id: 'rq1',
    category: 'ruqyah',
    text: 'أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، وَاشْفِ أَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَماً.',
    ref: 'متفق عليه — 3 مرات',
    target: 3,
  },
  {
    id: 'rq2',
    category: 'ruqyah',
    text: 'بِسْمِ اللَّهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ اللَّهُ يَشْفِيكَ.',
    ref: 'رواه مسلم — 3 مرات',
    target: 3,
  },
  {
    id: 'rq3',
    category: 'ruqyah',
    text: 'أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ.',
    ref: 'رواه البخاري — 3 مرات',
    target: 3,
  },
  // النوم والاستيقاظ والمسجد والمنزل والتسبيح
  {
    id: 's1',
    category: 'sleep',
    text: 'بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.',
    ref: 'رواه البخاري — مرة واحدة',
    target: 1,
  },
  {
    id: 's2',
    category: 'sleep',
    text: 'اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.',
    ref: 'رواه أبو داود — مرة واحدة',
    target: 1,
  },
  {
    id: 'w1',
    category: 'waking',
    text: 'الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.',
    ref: 'رواه البخاري — مرة واحدة',
    target: 1,
  },
  {
    id: 'ms1',
    category: 'mosque',
    text: 'بِسْمِ اللَّهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ.',
    ref: 'رواه مسلم (دخول المسجد) — مرة واحدة',
    target: 1,
  },
  {
    id: 'h1',
    category: 'home',
    text: 'سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ.',
    ref: 'دعاء السفر (رواه مسلم) — مرة واحدة',
    target: 1,
  },
  {
    id: 'pr1',
    category: 'praise',
    text: 'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.',
    ref: 'متفق عليه — 100 مرة',
    target: 100,
  },
  {
    id: 'pr2',
    category: 'praise',
    text: 'لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.',
    ref: 'كنز من كنوز الجنة — 100 مرة',
    target: 100,
  },
];

const TASBIH_PHRASES = [
  'سبحان الله',
  'الحمد لله',
  'الله أكبر',
  'لا إله إلا الله',
  'أستغفر الله العظيم',
  'اللهم صلِّ على محمد',
];
const TASBIH_STORAGE_KEY = 'rafiq_tasbih_sim';

const ADHKAR_TODAY_KEY = 'rafiq_adhkar_today_count';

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
  onDailyCountChange?: (count: number) => void;
  onOpenAdhkarReminders?: () => void;
}

export function AdhkarPhoneTab({
  palette,
  onDailyCountChange,
  onOpenAdhkarReminders,
}: Props) {
  const [subTab, setSubTab] = useState<'adhkar' | 'tasbih'>('adhkar');
  const [category, setCategory] = useState<(typeof CATEGORIES)[number]['id']>('morning');
  const [dhikrCounts, setDhikrCounts] = useState<Record<string, number>>({});
  const [todayTotalReads, setTodayTotalReads] = useState<number>(() => {
    try {
      const raw = localStorage.getItem(ADHKAR_TODAY_KEY);
      if (raw) {
        const parsed = JSON.parse(raw) as { date?: string; count?: number };
        if (parsed.date === new Date().toISOString().slice(0, 10)) {
          return parsed.count ?? 0;
        }
      }
    } catch {
      // ignore storage errors
    }
    return 0;
  });

  const [tasbihPhrase, setTasbihPhrase] = useState('سبحان الله');
  const [tasbihCount, setTasbihCount] = useState<number>(() => {
    try {
      const raw = localStorage.getItem(TASBIH_STORAGE_KEY);
      if (raw) return JSON.parse(raw).count ?? 0;
    } catch {
      // ignore storage errors
    }
    return 0;
  });
  const [tasbihGoal, setTasbihGoal] = useState<number>(() => {
    try {
      const raw = localStorage.getItem(TASBIH_STORAGE_KEY);
      if (raw) return JSON.parse(raw).goal ?? 33;
    } catch {
      // ignore storage errors
    }
    return 33;
  });
  const [tasbihTotal, setTasbihTotal] = useState<number>(() => {
    try {
      const raw = localStorage.getItem(TASBIH_STORAGE_KEY);
      if (raw) return JSON.parse(raw).total ?? 0;
    } catch {
      // ignore storage errors
    }
    return 0;
  });

  useEffect(() => {
    try {
      localStorage.setItem(
        TASBIH_STORAGE_KEY,
        JSON.stringify({ count: tasbihCount, goal: tasbihGoal, total: tasbihTotal })
      );
    } catch {
      // ignore storage quota
    }
  }, [tasbihCount, tasbihGoal, tasbihTotal]);

  useEffect(() => {
    try {
      localStorage.setItem(
        ADHKAR_TODAY_KEY,
        JSON.stringify({ date: new Date().toISOString().slice(0, 10), count: todayTotalReads })
      );
    } catch {
      // ignore storage quota
    }
    onDailyCountChange?.(todayTotalReads);
  }, [todayTotalReads, onDailyCountChange]);

  const visibleAdhkar = ADHKAR.filter((item) => item.category === category);

  return (
    <div className="flex-1 overflow-y-auto px-3.5 py-3 space-y-3">
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-1.5">
          {(
            [
              { id: 'adhkar', label: 'حصن المسلم والأدعية' },
              { id: 'tasbih', label: 'المسبحة الإلكترونية' },
            ] as const
          ).map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setSubTab(tab.id)}
              className={`px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap shrink-0 ${
                subTab === tab.id ? palette.chipActive : palette.chipIdle
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
        {onOpenAdhkarReminders ? (
          <button
            type="button"
            onClick={onOpenAdhkarReminders}
            className={`inline-flex items-center gap-1 px-2 py-1 rounded-lg text-[10px] font-bold shrink-0 ${palette.chipIdle}`}
          >
            <BellRing className={`w-3 h-3 ${palette.accent}`} />
            <span>تنبيه الأذكار</span>
          </button>
        ) : (
          <span className={`text-[10px] font-code tabular-nums ${palette.muted}`}>
            {ADHKAR.length} ذكر/دعاء
          </span>
        )}
      </div>

      {subTab === 'adhkar' && (
        <div className="space-y-2.5">
          <div className="flex items-center justify-between gap-1">
            <div className="flex items-center gap-1 overflow-x-auto pb-1">
              {CATEGORIES.map((cat) => (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => setCategory(cat.id)}
                  className={`px-2 py-1 rounded text-[11px] whitespace-nowrap shrink-0 ${
                    category === cat.id ? palette.chipActive : palette.chipIdle
                  }`}
                >
                  {cat.label}
                </button>
              ))}
            </div>
            <button
              type="button"
              onClick={() => setDhikrCounts({})}
              aria-label="تصفير"
              className={`p-1.5 rounded shrink-0 ${palette.chipIdle}`}
            >
              <RotateCcw className="w-3.5 h-3.5" />
            </button>
          </div>

          {visibleAdhkar.map((item) => {
            const done = dhikrCounts[item.id] ?? 0;
            const complete = done >= item.target;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => {
                  if (!complete) {
                    setDhikrCounts((prev) => ({ ...prev, [item.id]: done + 1 }));
                    setTodayTotalReads((c) => c + 1);
                  }
                }}
                className={`w-full text-right rounded-xl p-3 border space-y-2 ${palette.card} ${
                  complete ? 'ring-1 ring-emerald-600/50' : ''
                }`}
              >
                <p className="text-xs leading-6">{item.text}</p>
                <div className="flex items-center justify-between text-[11px]">
                  <span className={palette.muted}>{item.ref}</span>
                  <span className={`inline-flex items-center gap-1 font-code tabular-nums font-bold ${palette.accent}`}>
                    {complete && <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600" />}
                    {done} / {item.target}
                  </span>
                </div>
              </button>
            );
          })}
        </div>
      )}

      {subTab === 'tasbih' && (
        <div className={`rounded-xl p-4 border ${palette.card} flex flex-col items-center space-y-3`}>
          <div className="flex flex-wrap justify-center gap-1.5">
            {TASBIH_PHRASES.map((phrase) => (
              <button
                key={phrase}
                type="button"
                onClick={() => {
                  setTasbihPhrase(phrase);
                  setTasbihCount(0);
                }}
                className={`px-2 py-1 rounded text-[11px] ${
                  tasbihPhrase === phrase ? palette.chipActive : palette.chipIdle
                }`}
              >
                {phrase}
              </button>
            ))}
          </div>

          <button
            type="button"
            onClick={() => {
              setTasbihCount((c) => c + 1);
              setTasbihTotal((t) => t + 1);
              setTodayTotalReads((c) => c + 1);
            }}
            className={`w-36 h-36 rounded-full flex flex-col items-center justify-center text-white shadow-md transition-transform active:scale-95 ${
              tasbihCount >= tasbihGoal ? 'bg-emerald-700' : palette.primaryBg
            }`}
          >
            <span className="text-3xl font-bold font-code tabular-nums">{tasbihCount}</span>
            <span className="text-[11px] opacity-90">الهدف: {tasbihGoal}</span>
          </button>

          <div className={`text-[11px] tabular-nums ${palette.muted}`}>
            الإجمالي المحفوظ: {tasbihTotal}
          </div>

          <div className="flex items-center gap-1.5">
            {[33, 99, 100].map((goal) => (
              <button
                key={goal}
                type="button"
                onClick={() => setTasbihGoal(goal)}
                className={`px-2.5 py-1 rounded text-[11px] font-code tabular-nums ${
                  tasbihGoal === goal ? palette.chipActive : palette.chipIdle
                }`}
              >
                {goal}
              </button>
            ))}
            <button
              type="button"
              onClick={() => setTasbihCount(0)}
              className={`px-2.5 py-1 rounded text-[11px] ${palette.chipIdle}`}
            >
              تصفير
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
