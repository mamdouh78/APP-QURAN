import { useMemo, useState } from 'react';
import {
  Pause,
  Play,
  Radio,
  RefreshCw,
  Shuffle,
  SkipBack,
  SkipForward,
  Wifi,
  WifiOff,
} from 'lucide-react';

export interface CachedSurahEntry {
  key: string;
  qariName: string;
  surahName: string;
  surahNumber: number;
  sizeMb: string;
}

export type StationGroup = 'all' | 'official' | 'reciters' | 'tafsir';

export interface LiveStationItem {
  id: string;
  name: string;
  desc: string;
  group: Exclude<StationGroup, 'all'>;
  streamUrls: string[];
}

export type RadioConnectionState =
  | 'جاهز للتشغيل'
  | 'متصل'
  | 'جاري إعادة الاتصال'
  | 'لا يوجد إنترنت'
  | 'تعذر الاتصال';

export const LIVE_RADIO_STATIONS: LiveStationItem[] = [
  {
    id: 'cairo',
    name: 'إذاعة القرآن الكريم — القاهرة',
    desc: 'بث رسمي متواصل وبرامج قرآنية',
    group: 'official',
    streamUrls: [
      'https://stream.radiojar.com/8s5u5tpdtwzuv',
      'https://n0e.radiojar.com/8s5u5tpdtwzuv',
      'https://qurango.net/radio/mix',
    ],
  },
  {
    id: 'saudi',
    name: 'إذاعة القرآن الكريم — السعودية',
    desc: 'البث الرسمي من المملكة العربية السعودية',
    group: 'official',
    streamUrls: [
      'https://stream.radiojar.com/4wqre23fytzuv',
      'https://stream.radiojar.com/0tpy1h0kxtzuv',
      'https://qurango.net/radio/saud_alshuraim',
    ],
  },
  {
    id: 'makkah',
    name: 'إذاعة الحرم المكي الشريف',
    desc: 'تلاوات أئمة المسجد الحرام على مدار الساعة',
    group: 'official',
    streamUrls: [
      'https://qurango.net/radio/abdullah_aljohany',
      'https://qurango.net/radio/saud_alshuraim',
      'https://backup.qurango.net/radio/abdullah_aljohany',
    ],
  },
  {
    id: 'madinah',
    name: 'إذاعة المسجد النبوي الشريف',
    desc: 'تلاوات أئمة المسجد النبوي الشريف',
    group: 'official',
    streamUrls: [
      'https://qurango.net/radio/ali_alhuthaifi',
      'https://qurango.net/radio/abdulmohsen_alqasim',
      'https://backup.qurango.net/radio/abdulmohsen_alqasim',
    ],
  },
  {
    id: 'alafasy',
    name: 'إذاعة الشيخ مشاري العفاسي',
    desc: 'تلاوات برواية حفص على مدار الساعة',
    group: 'reciters',
    streamUrls: ['https://qurango.net/radio/mishary_alafasi'],
  },
  {
    id: 'abdulbasit',
    name: 'إذاعة عبد الباسط عبد الصمد',
    desc: 'المصحف المجود والمرتل',
    group: 'reciters',
    streamUrls: [
      'https://qurango.net/radio/abdulbasit_abdulsamad_mojawwad',
      'https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad',
    ],
  },
  {
    id: 'minshawi',
    name: 'إذاعة محمد صديق المنشاوي',
    desc: 'تلاوات خاشعة ومجودة',
    group: 'reciters',
    streamUrls: [
      'https://qurango.net/radio/mohammed_siddiq_alminshawi',
      'https://backup.qurango.net/radio/mohammed_siddiq_alminshawi',
    ],
  },
  {
    id: 'husary',
    name: 'إذاعة محمود خليل الحصري',
    desc: 'تلاوات تعليمية متواصلة',
    group: 'reciters',
    streamUrls: [
      'https://qurango.net/radio/mahmoud_khalil_alhussary',
      'https://backup.qurango.net/radio/mahmoud_khalil_alhussary',
    ],
  },
  {
    id: 'maher',
    name: 'إذاعة ماهر المعيقلي',
    desc: 'تلاوات المسجد الحرام',
    group: 'reciters',
    streamUrls: [
      'https://qurango.net/radio/maher',
      'https://backup.qurango.net/radio/maher',
    ],
  },
  {
    id: 'sudais',
    name: 'إذاعة عبد الرحمن السديس',
    desc: 'تلاوات مختارة متواصلة',
    group: 'reciters',
    streamUrls: ['https://qurango.net/radio/abdulrahman_alsudaes'],
  },
  {
    id: 'dosari',
    name: 'إذاعة ياسر الدوسري',
    desc: 'تلاوات مؤثرة متواصلة',
    group: 'reciters',
    streamUrls: ['https://qurango.net/radio/yasser_aldosari'],
  },
  {
    id: 'qatami',
    name: 'إذاعة ناصر القطامي',
    desc: 'تلاوات هادئة ومرتلة',
    group: 'reciters',
    streamUrls: [
      'https://qurango.net/radio/nasser_alqatami',
      'https://backup.qurango.net/radio/nasser_alqatami',
    ],
  },
  {
    id: 'tafsir',
    name: 'إذاعة التفسير المختصر للقرآن',
    desc: 'تلاوة الآيات مع بيان معانيها',
    group: 'tafsir',
    streamUrls: [
      'https://qurango.net/radio/tafseer',
      'https://backup.qurango.net/radio/mukhtasartafsir',
    ],
  },
  {
    id: 'sakinah',
    name: 'إذاعة تلاوات الخشوع والسكينة',
    desc: 'تلاوات قصيرة للتدبر',
    group: 'tafsir',
    streamUrls: [
      'https://qurango.net/radio/sakeenah',
      'https://qurango.net/radio/mix',
      'https://backup.qurango.net/radio/sakeenah',
    ],
  },
];

interface Props {
  cachedSurahs: CachedSurahEntry[];
  selectedStationId: string;
  isPlayingLive: boolean;
  connState: RadioConnectionState;
  linkAttempt: number;
  errorNote: string | null;
  onSelectAndPlayStation: (station: LiveStationItem) => void;
  onToggleLivePlay: () => void;
  onRefreshLink: () => void;
  onPlayOfflineTrack: (entry: CachedSurahEntry) => void;
  onPauseAllAudio: () => void;
  palette: {
    bg: string;
    surface: string;
    card: string;
    text: string;
    muted: string;
    accent: string;
    chipActive: string;
    chipIdle: string;
  };
}

export function RadioPhoneTab({
  cachedSurahs,
  selectedStationId,
  isPlayingLive,
  connState,
  linkAttempt,
  errorNote,
  onSelectAndPlayStation,
  onToggleLivePlay,
  onRefreshLink,
  onPlayOfflineTrack,
  onPauseAllAudio,
  palette,
}: Props) {
  const [subTab, setSubTab] = useState<'live' | 'offline'>('live');
  const [groupFilter, setGroupFilter] = useState<StationGroup>('all');

  const [offlineOrder, setOfflineOrder] = useState<'sequential' | 'shuffle'>('sequential');
  const [offlineStationIdx, setOfflineStationIdx] = useState(0);
  const [offlineTrackIdx, setOfflineTrackIdx] = useState(0);
  const [isPlayingOffline, setIsPlayingOffline] = useState(false);

  const visibleLiveStations = useMemo(
    () =>
      groupFilter === 'all'
        ? LIVE_RADIO_STATIONS
        : LIVE_RADIO_STATIONS.filter((s) => s.group === groupFilter),
    [groupFilter]
  );

  const activeLive =
    LIVE_RADIO_STATIONS.find((s) => s.id === selectedStationId) ?? LIVE_RADIO_STATIONS[0];

  const offlineStations = useMemo(() => {
    if (cachedSurahs.length === 0) return [];
    const groups = new Map<string, CachedSurahEntry[]>();
    cachedSurahs.forEach((item) => {
      const list = groups.get(item.qariName) ?? [];
      list.push(item);
      groups.set(item.qariName, list);
    });
    const list = [
      {
        id: 'all',
        title: 'محطة التلاوات المحفوظة',
        tracks: cachedSurahs,
      },
    ];
    groups.forEach((tracks, qariName) => {
      list.push({
        id: `qari_${qariName}`,
        title: `محطة ${qariName}`,
        tracks,
      });
    });
    return list;
  }, [cachedSurahs]);

  const activeOfflineStation = offlineStations[offlineStationIdx % Math.max(1, offlineStations.length)];
  const activeOfflineTrack =
    activeOfflineStation?.tracks[offlineTrackIdx % Math.max(1, activeOfflineStation.tracks.length)];

  const handlePrevStation = () => {
    if (subTab === 'live') {
      const idx = visibleLiveStations.findIndex((s) => s.id === activeLive.id);
      const prevIdx = idx <= 0 ? visibleLiveStations.length - 1 : idx - 1;
      const prev = visibleLiveStations[prevIdx];
      setIsPlayingOffline(false);
      onSelectAndPlayStation(prev);
    } else if (offlineStations.length > 0) {
      const prevIdx = offlineStationIdx <= 0 ? offlineStations.length - 1 : offlineStationIdx - 1;
      const prevStation = offlineStations[prevIdx];
      setOfflineStationIdx(prevIdx);
      setOfflineTrackIdx(0);
      setIsPlayingOffline(true);
      if (prevStation?.tracks[0]) {
        onPlayOfflineTrack(prevStation.tracks[0]);
      }
    }
  };

  const handleNextStation = () => {
    if (subTab === 'live') {
      const idx = visibleLiveStations.findIndex((s) => s.id === activeLive.id);
      const next = visibleLiveStations[(idx + 1) % visibleLiveStations.length];
      setIsPlayingOffline(false);
      onSelectAndPlayStation(next);
    } else if (offlineStations.length > 0) {
      const nextIdx = (offlineStationIdx + 1) % offlineStations.length;
      const nextStation = offlineStations[nextIdx];
      setOfflineStationIdx(nextIdx);
      setOfflineTrackIdx(0);
      setIsPlayingOffline(true);
      if (nextStation?.tracks[0]) {
        onPlayOfflineTrack(nextStation.tracks[0]);
      }
    }
  };

  return (
    <div className="flex-1 overflow-y-auto px-3.5 py-3 space-y-3">
      <div className="flex items-center gap-1.5">
        <button
          type="button"
          onClick={() => setSubTab('live')}
          className={`px-3 py-1.5 rounded-lg text-xs font-medium ${
            subTab === 'live' ? palette.chipActive : palette.chipIdle
          }`}
        >
          إذاعات القرآن ({LIVE_RADIO_STATIONS.length})
        </button>
        <button
          type="button"
          onClick={() => setSubTab('offline')}
          className={`px-3 py-1.5 rounded-lg text-xs font-medium ${
            subTab === 'offline' ? palette.chipActive : palette.chipIdle
          }`}
        >
          محطات بدون نت ({cachedSurahs.length})
        </button>
      </div>

      {subTab === 'live' ? (
        <div className="space-y-3">
          <div className={`rounded-xl p-3.5 border ${palette.card} space-y-2.5`}>
            <div className="flex items-center justify-between text-[11px]">
              <span
                className={`inline-flex items-center gap-1 font-semibold ${
                  connState === 'متصل'
                    ? 'text-emerald-600'
                    : connState === 'جاري إعادة الاتصال'
                    ? 'text-amber-600'
                    : connState === 'جاهز للتشغيل'
                    ? palette.muted
                    : 'text-red-600'
                }`}
              >
                {connState === 'لا يوجد إنترنت' || connState === 'تعذر الاتصال' ? (
                  <WifiOff className="w-3.5 h-3.5" />
                ) : connState === 'جاري إعادة الاتصال' ? (
                  <RefreshCw className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <Wifi className="w-3.5 h-3.5" />
                )}
                <span>{connState}</span>
              </span>
              <span className={`font-code tabular-nums ${palette.muted}`}>
                رابط #{linkAttempt} · موحد مع الواجهة
              </span>
            </div>

            <div>
              <div className="text-xs font-bold">{activeLive.name}</div>
              <div className={`text-[11px] ${palette.muted}`}>{activeLive.desc}</div>
              {errorNote && (
                <div className="mt-1 text-[11px] text-amber-700 dark:text-amber-400">
                  {errorNote}
                </div>
              )}
            </div>

            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={handlePrevStation}
                className={`px-2.5 py-2 rounded-lg text-[11px] font-medium inline-flex items-center gap-1 ${palette.chipIdle}`}
              >
                <SkipBack className="w-3.5 h-3.5" />
                <span>السابقة</span>
              </button>
              <button
                type="button"
                onClick={() => {
                  setIsPlayingOffline(false);
                  onToggleLivePlay();
                }}
                className="flex-1 py-2 rounded-lg bg-teal-700 hover:bg-teal-600 text-white text-xs font-bold inline-flex items-center justify-center gap-1.5 shadow-sm"
              >
                {isPlayingLive ? <Pause className="w-4 h-4" /> : <Play className="w-4 h-4" />}
                <span>{isPlayingLive ? 'إيقاف' : 'تشغيل'}</span>
              </button>
              <button
                type="button"
                onClick={handleNextStation}
                className={`px-2.5 py-2 rounded-lg text-[11px] font-medium inline-flex items-center gap-1 ${palette.chipIdle}`}
              >
                <span>التالية</span>
                <SkipForward className="w-3.5 h-3.5" />
              </button>
              <button
                type="button"
                onClick={() => {
                  setIsPlayingOffline(false);
                  onRefreshLink();
                }}
                aria-label="تحديث الرابط"
                className={`p-2 rounded-lg ${palette.chipIdle}`}
              >
                <RefreshCw className="w-3.5 h-3.5" />
              </button>
            </div>
          </div>

          <div className="flex items-center gap-1 overflow-x-auto pb-0.5">
            {(
              [
                { id: 'all', label: 'الكل' },
                { id: 'official', label: 'إذاعات رسمية' },
                { id: 'reciters', label: 'أعلام القراء' },
                { id: 'tafsir', label: 'التفسير والخشوع' },
              ] as const
            ).map((grp) => (
              <button
                key={grp.id}
                type="button"
                onClick={() => setGroupFilter(grp.id)}
                className={`px-2.5 py-1 rounded text-[11px] whitespace-nowrap shrink-0 ${
                  groupFilter === grp.id ? palette.chipActive : palette.chipIdle
                }`}
              >
                {grp.label}
              </button>
            ))}
          </div>

          <div className="space-y-2">
            {visibleLiveStations.map((station) => {
              const isSelected = station.id === activeLive.id;
              return (
                <button
                  key={station.id}
                  type="button"
                  onClick={() => {
                    setIsPlayingOffline(false);
                    onSelectAndPlayStation(station);
                  }}
                  className={`w-full text-right rounded-xl p-3 border flex items-center justify-between text-xs ${
                    palette.card
                  } ${isSelected ? 'ring-1 ring-teal-600/60' : ''}`}
                >
                  <div>
                    <div className="font-semibold flex items-center gap-1.5">
                      <span>{station.name}</span>
                      {isSelected && isPlayingLive && (
                        <span className="text-[10px] font-bold text-emerald-600">• يعمل الآن</span>
                      )}
                    </div>
                    <div className={`text-[11px] ${palette.muted}`}>{station.desc}</div>
                  </div>
                  <Radio
                    className={`w-4 h-4 shrink-0 ${isSelected ? palette.accent : palette.muted}`}
                  />
                </button>
              );
            })}
          </div>
        </div>
      ) : (
        <div className="space-y-3">
          <div className={`rounded-xl p-3.5 border ${palette.card} space-y-2.5`}>
            <div className="flex items-center justify-between text-xs">
              <span className="font-bold">نمط التشغيل</span>
              <div className="flex items-center gap-1">
                <button
                  type="button"
                  onClick={() => setOfflineOrder('sequential')}
                  className={`px-2 py-1 rounded text-[11px] ${
                    offlineOrder === 'sequential' ? palette.chipActive : palette.chipIdle
                  }`}
                >
                  بالترتيب
                </button>
                <button
                  type="button"
                  onClick={() => setOfflineOrder('shuffle')}
                  className={`px-2 py-1 rounded text-[11px] inline-flex items-center gap-1 ${
                    offlineOrder === 'shuffle' ? palette.chipActive : palette.chipIdle
                  }`}
                >
                  <Shuffle className="w-3 h-3" />
                  <span>عشوائي</span>
                </button>
              </div>
            </div>

            {activeOfflineTrack && (
              <div className={`text-[11px] ${palette.accent}`}>
                {isPlayingOffline ? 'قيد التشغيل:' : 'جاهز:'} سورة {activeOfflineTrack.surahName} —{' '}
                {activeOfflineTrack.qariName}
              </div>
            )}

            <div className="flex items-center gap-2">
              <button
                type="button"
                disabled={offlineStations.length === 0}
                onClick={() => {
                  if (isPlayingOffline) {
                    setIsPlayingOffline(false);
                    onPauseAllAudio();
                  } else if (activeOfflineTrack) {
                    setIsPlayingOffline(true);
                    onPlayOfflineTrack(activeOfflineTrack);
                  }
                }}
                className="flex-1 py-1.5 rounded-lg bg-teal-700 text-white text-xs font-medium inline-flex items-center justify-center gap-1 disabled:opacity-50"
              >
                {isPlayingOffline ? <Pause className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5" />}
                <span>{isPlayingOffline ? 'إيقاف' : 'تشغيل المحطة'}</span>
              </button>
              <button
                type="button"
                disabled={offlineStations.length <= 1}
                onClick={handleNextStation}
                className={`px-3 py-1.5 rounded-lg text-xs inline-flex items-center gap-1 disabled:opacity-50 ${palette.chipIdle}`}
              >
                <SkipForward className="w-3.5 h-3.5" />
                <span>المحطة التالية</span>
              </button>
            </div>
          </div>

          {offlineStations.length === 0 ? (
            <div className={`rounded-xl p-4 border ${palette.card} text-center text-xs ${palette.muted}`}>
              لا توجد سور محفوظة بعد. حمّل سورة أو مكتبة شيخ من تبويب المصحف لتظهر هنا.
            </div>
          ) : (
            <div className="space-y-2">
              {offlineStations.map((st, idx) => (
                <button
                  key={st.id}
                  type="button"
                  onClick={() => {
                    setOfflineStationIdx(idx);
                    const trackIndex =
                      offlineOrder === 'shuffle' && st.tracks.length > 1
                        ? Math.floor(Math.random() * st.tracks.length)
                        : 0;
                    setOfflineTrackIdx(trackIndex);
                    setIsPlayingOffline(true);
                    if (st.tracks[trackIndex]) {
                      onPlayOfflineTrack(st.tracks[trackIndex]);
                    }
                  }}
                  className={`w-full text-right rounded-xl p-3 border flex items-center justify-between text-xs ${
                    palette.card
                  } ${idx === offlineStationIdx % offlineStations.length ? 'ring-1 ring-teal-600/60' : ''}`}
                >
                  <div>
                    <div className="font-semibold">{st.title}</div>
                    <div className={`text-[11px] tabular-nums ${palette.muted}`}>
                      {st.tracks.length} تلاوة محفوظة
                    </div>
                  </div>
                  <SkipForward
                    onClick={(e) => {
                      e.stopPropagation();
                      const nextTrackIdx =
                        offlineOrder === 'shuffle' && st.tracks.length > 1
                          ? Math.floor(Math.random() * st.tracks.length)
                          : (offlineTrackIdx + 1) % st.tracks.length;
                      setOfflineStationIdx(idx);
                      setOfflineTrackIdx(nextTrackIdx);
                      setIsPlayingOffline(true);
                      if (st.tracks[nextTrackIdx]) {
                        onPlayOfflineTrack(st.tracks[nextTrackIdx]);
                      }
                    }}
                    className={`w-4 h-4 ${palette.accent}`}
                  />
                </button>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
