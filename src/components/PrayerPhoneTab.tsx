import { useEffect, useMemo, useRef, useState } from 'react';
import {
  AlertTriangle,
  BellRing,
  Check,
  CheckCircle2,
  ChevronDown,
  CloudDownload,
  Compass,
  Loader2,
  LocateFixed,
  MapPin,
  Play,
  RefreshCw,
  Search,
  SlidersHorizontal,
  Square,
  Volume2,
  X,
} from 'lucide-react';
import {
  advanceUnwrappedAngle,
  computeMagneticDeclinationDeg,
  computeTiltCompensatedDeviceOrientationHeading,
  computeTiltCompensatedHeading,
  evaluateMagneticInterference,
  extractOrientationFromQuaternion,
  QiblaAlgorithm,
  smoothCircularAngle,
} from '../utils/qiblaSensorFusion';
import {
  ADHAN_STORAGE_KEYS,
  AdhanPrayerId,
  CALCULATION_METHODS,
  CalcMethodId,
  calculatePrayerStatus,
  formatCountdownSeconds,
  formatTime12h,
  GEO_DIRECTORY,
  GeoLocationEntry,
  getWebNotificationPermission,
  isWebNotificationSupported,
  findMuezzinById,
  loadSavedPrayerPrefs,
  LOCAL_FALLBACK_ADHAN_URL,
  MUEZZINS,
  nearestGeoArea,
  requestWebNotificationPermission,
  resolveMuezzinForPrayer,
  SavedPrayerPrefs,
  savePrayerPrefs,
  searchGeoDirectory,
} from '../utils/prayerNotificationManager';
import {
  downloadMuezzinOffline,
  formatMuezzinSizeKb,
  MuezzinDownloadState,
  peekCachedMuezzinObjectUrl,
  preCacheMuezzinIds,
  resolveBestMuezzinAudioSrc,
  scanCachedMuezzins,
} from '../utils/muezzinAudioCache';
import { prepareAudioForLoudPlayback } from '../utils/webAudioBoost';

const MANUAL_OFFSET_STORAGE_KEY = 'rafiq_qibla_manual_offset';

function loadSavedManualOffset(): number {
  try {
    const raw = localStorage.getItem(MANUAL_OFFSET_STORAGE_KEY);
    if (raw !== null) {
      const parsed = Number.parseFloat(raw);
      if (Number.isFinite(parsed)) {
        return Math.max(-30, Math.min(30, parsed));
      }
    }
  } catch {
    // ignore
  }
  return 0;
}

function computeQiblaDeg(lat: number, lng: number): number {
  const phiK = (21.422487 * Math.PI) / 180;
  const lamK = (39.826206 * Math.PI) / 180;
  const phi = (lat * Math.PI) / 180;
  const lam = (lng * Math.PI) / 180;
  const dLam = lamK - lam;
  const y = Math.sin(dLam) * Math.cos(phiK);
  const x = Math.cos(phi) * Math.sin(phiK) - Math.sin(phi) * Math.cos(phiK) * Math.cos(dLam);
  const deg = (Math.atan2(y, x) * 180) / Math.PI;
  return Math.round((deg + 360) % 360);
}

function computeDistanceToKaabaKm(lat: number, lng: number): number {
  const R = 6371;
  const dLat = ((21.422487 - lat) * Math.PI) / 180;
  const dLng = ((39.826206 - lng) * Math.PI) / 180;
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos((lat * Math.PI) / 180) *
      Math.cos((21.422487 * Math.PI) / 180) *
      Math.sin(dLng / 2) ** 2;
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return Number((R * c).toFixed(1));
}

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
  };
  showNextPrayerNotif: boolean;
  onToggleNextPrayerNotif: (v: boolean) => void;
  onPrayerPrefsChange?: () => void;
  onTriggerAdhanHeadsUp: (
    prayerName: string,
    timeText: string,
    muezzinName: string,
    audioUrl?: string,
    mode?: 'in-app' | 'lockscreen'
  ) => void;
}

export function PrayerPhoneTab({
  palette,
  showNextPrayerNotif,
  onToggleNextPrayerNotif,
  onPrayerPrefsChange,
  onTriggerAdhanHeadsUp,
}: Props) {
  const [subTab, setSubTab] = useState<'times' | 'qibla' | 'settings'>('times');
  const [prefs, setPrefs] = useState<SavedPrayerPrefs>(() => loadSavedPrayerPrefs());
  const [shortTakbirs, setShortTakbirs] = useState<boolean>(() => {
    try {
      return localStorage.getItem(ADHAN_STORAGE_KEYS.SHORT_TAKBIRS) === 'true';
    } catch {
      return false;
    }
  });
  const [flipToSilence, setFlipToSilence] = useState<boolean>(() => {
    try {
      const raw = localStorage.getItem(ADHAN_STORAGE_KEYS.FLIP_TO_SILENCE);
      return raw !== null ? raw === 'true' : true;
    } catch {
      return true;
    }
  });
  const [flashWithAdhan, setFlashWithAdhan] = useState<boolean>(() => {
    try {
      const raw = localStorage.getItem(ADHAN_STORAGE_KEYS.FLASH_WITH_ADHAN);
      return raw !== null ? raw === 'true' : true;
    } catch {
      return true;
    }
  });
  const [vibrateWithAdhan, setVibrateWithAdhan] = useState<boolean>(() => {
    try {
      const raw = localStorage.getItem(ADHAN_STORAGE_KEYS.VIBRATE_WITH_ADHAN);
      return raw !== null ? raw === 'true' : true;
    } catch {
      return true;
    }
  });
  const [locatingGps, setLocatingGps] = useState(false);
  const [locationMsg, setLocationMsg] = useState<string | null>(null);
  const [locationSearch, setLocationSearch] = useState('');
  const [searchMatches, setSearchMatches] = useState<GeoLocationEntry[]>([]);

  const [deviceHeading, setDeviceHeading] = useState(136);
  const [sensorActive, setSensorActive] = useState(false);
  const [sensorSourceLabel, setSensorSourceLabel] = useState('جاهز للمستشعر ثلاثي الأبعاد');
  const [is3DFused, setIs3DFused] = useState(true);
  const [qiblaAlgorithm, setQiblaAlgorithm] = useState<QiblaAlgorithm>('standard');
  const [calibrationTaps, setCalibrationTaps] = useState(0);
  const [showCalibrationModal, setShowCalibrationModal] = useState(false);
  const [nowMs, setNowMs] = useState<number>(() => Date.now());
  const [alarmCountdown, setAlarmCountdown] = useState<number | null>(null);
  const [compassSimAuto, setCompassSimAuto] = useState(false);
  const [magneticMicroTesla, setMagneticMicroTesla] = useState(45.4);
  const [pitchDeg, setPitchDeg] = useState(1.2);
  const [rollDeg, setRollDeg] = useState(-0.8);
  const [autoDeclination, setAutoDeclination] = useState(true);
  const [manualOffsetDeg, setManualOffsetDeg] = useState<number>(() => loadSavedManualOffset());
  const [previewPlayingId, setPreviewPlayingId] = useState<string | null>(null);
  const [muezzinPickerTarget, setMuezzinPickerTarget] = useState<AdhanPrayerId | 'all' | null>(null);
  const [muezzinSearchQuery, setMuezzinSearchQuery] = useState('');
  const [muezzinDownloadStates, setMuezzinDownloadStates] = useState<
    Record<string, MuezzinDownloadState>
  >({
    short_takbir: { phase: 'downloaded', progress: 100 },
  });
  const [browserPerm, setBrowserPerm] = useState(() => getWebNotificationPermission());

  const adhanAudioRef = useRef<HTMLAudioElement | null>(null);
  const compassDialRef = useRef<HTMLDivElement | null>(null);
  const dialDraggingRef = useRef(false);
  const headingRef = useRef(deviceHeading);
  const unwrappedHeadingRef = useRef(136);
  const unwrappedNeedleRef = useRef(0);

  const city = useMemo(
    () => ({
      id: prefs.cityId,
      name:
        prefs.areaNameAr === prefs.governorateNameAr
          ? prefs.areaNameAr
          : `${prefs.areaNameAr}، ${prefs.governorateNameAr}`,
      fullName: `${prefs.countryNameAr} · ${prefs.governorateNameAr} · ${prefs.areaNameAr}`,
      lat: prefs.lat,
      lng: prefs.lng,
    }),
    [prefs]
  );

  const countries = useMemo(
    () => Array.from(new Set(GEO_DIRECTORY.map((g) => g.countryAr))),
    []
  );
  const governorates = useMemo(
    () =>
      Array.from(
        new Set(
          GEO_DIRECTORY.filter((g) => g.countryAr === prefs.countryNameAr).map((g) => g.governorateAr)
        )
      ),
    [prefs.countryNameAr]
  );
  const areas = useMemo(
    () =>
      GEO_DIRECTORY.filter(
        (g) => g.countryAr === prefs.countryNameAr && g.governorateAr === prefs.governorateNameAr
      ),
    [prefs.countryNameAr, prefs.governorateNameAr]
  );

  const declinationDeg = useMemo(
    () => (autoDeclination ? computeMagneticDeclinationDeg(city.lat, city.lng) : 0),
    [autoDeclination, city.lat, city.lng]
  );

  useEffect(() => {
    try {
      localStorage.setItem(MANUAL_OFFSET_STORAGE_KEY, String(manualOffsetDeg));
    } catch {
      // ignore
    }
  }, [manualOffsetDeg]);

  const onPrayerPrefsChangeRef = useRef(onPrayerPrefsChange);
  onPrayerPrefsChangeRef.current = onPrayerPrefsChange;
  const isFirstPrefsEffectRef = useRef(true);

  useEffect(() => {
    savePrayerPrefs(prefs);
    try {
      localStorage.setItem(ADHAN_STORAGE_KEYS.SHORT_TAKBIRS, String(shortTakbirs));
      localStorage.setItem(ADHAN_STORAGE_KEYS.FLIP_TO_SILENCE, String(flipToSilence));
      localStorage.setItem(ADHAN_STORAGE_KEYS.FLASH_WITH_ADHAN, String(flashWithAdhan));
      localStorage.setItem(ADHAN_STORAGE_KEYS.VIBRATE_WITH_ADHAN, String(vibrateWithAdhan));
    } catch {
      // ignore
    }
    if (isFirstPrefsEffectRef.current) {
      isFirstPrefsEffectRef.current = false;
      return;
    }
    onPrayerPrefsChangeRef.current?.();
  }, [prefs, shortTakbirs, flipToSilence, flashWithAdhan, vibrateWithAdhan]);

  const previewCutoffTimerRef = useRef<number | null>(null);
  const previewWatchdogTimerRef = useRef<number | null>(null);
  const previewSessionTokenRef = useRef(0);

  useEffect(() => {
    let cancelled = false;
    scanCachedMuezzins()
      .then((scanned) => {
        if (cancelled) return;
        setMuezzinDownloadStates((prev) => ({ ...scanned, ...prev }));
        const configuredIds = shortTakbirs
          ? ['short_takbir']
          : Object.values(prefs.prayerMuezzinIds);
        return preCacheMuezzinIds(configuredIds, (voiceId, state) => {
          if (!cancelled) {
            setMuezzinDownloadStates((prev) => ({ ...prev, [voiceId]: state }));
          }
        });
      })
      .catch(() => {});

    return () => {
      cancelled = true;
      if (previewWatchdogTimerRef.current !== null) {
        window.clearTimeout(previewWatchdogTimerRef.current);
      }
      if (previewCutoffTimerRef.current !== null) {
        window.clearTimeout(previewCutoffTimerRef.current);
      }
      adhanAudioRef.current?.pause();
    };
  }, []);

  useEffect(() => {
    headingRef.current = deviceHeading;
  }, [deviceHeading]);

  useEffect(() => {
    const timer = window.setInterval(() => {
      setNowMs(Date.now());
    }, 1000);
    return () => window.clearInterval(timer);
  }, []);

  const stopPreviewAudio = () => {
    previewSessionTokenRef.current += 1;
    if (previewWatchdogTimerRef.current !== null) {
      window.clearTimeout(previewWatchdogTimerRef.current);
      previewWatchdogTimerRef.current = null;
    }
    if (previewCutoffTimerRef.current !== null) {
      window.clearTimeout(previewCutoffTimerRef.current);
      previewCutoffTimerRef.current = null;
    }
    if (adhanAudioRef.current) {
      adhanAudioRef.current.onended = null;
      adhanAudioRef.current.onerror = null;
      adhanAudioRef.current.oncanplay = null;
      adhanAudioRef.current.onplaying = null;
      adhanAudioRef.current.ontimeupdate = null;
      adhanAudioRef.current.pause();
      adhanAudioRef.current.currentTime = 0;
    }
    setPreviewPlayingId(null);
  };

  const togglePreviewAudio = (voiceId: string) => {
    const voice = findMuezzinById(voiceId);
    if (previewPlayingId === voice.id) {
      stopPreviewAudio();
      return;
    }
    stopPreviewAudio();
    const token = previewSessionTokenRef.current;
    const audio = adhanAudioRef.current ?? new Audio();
    adhanAudioRef.current = audio;
    audio.volume = 1.0;
    audio.preload = 'auto';

    let fallbackAttempted = false;
    const isShortTakbir = voice.id === 'short_takbir';
    const syncCachedSrc = isShortTakbir
      ? LOCAL_FALLBACK_ADHAN_URL
      : peekCachedMuezzinObjectUrl(voice.id);

    const clearWatchdog = () => {
      if (previewWatchdogTimerRef.current !== null) {
        window.clearTimeout(previewWatchdogTimerRef.current);
        previewWatchdogTimerRef.current = null;
      }
    };

    const startSource = (src: string, isOfflineSource: boolean) => {
      if (previewSessionTokenRef.current !== token) return;
      clearWatchdog();
      audio.pause();
      prepareAudioForLoudPlayback(audio, src, 'adhan');
      audio.src = src;
      audio.currentTime = 0;
      audio.oncanplay = () => clearWatchdog();
      audio.onplaying = () => clearWatchdog();
      audio.onended = () => {
        if (previewSessionTokenRef.current === token) {
          stopPreviewAudio();
        }
      };
      audio.onerror = () => {
        if (previewSessionTokenRef.current !== token) return;
        if (!isOfflineSource && !fallbackAttempted && src !== LOCAL_FALLBACK_ADHAN_URL) {
          fallbackAttempted = true;
          startSource(LOCAL_FALLBACK_ADHAN_URL, true);
        } else {
          stopPreviewAudio();
        }
      };

      if (!isOfflineSource && src !== LOCAL_FALLBACK_ADHAN_URL) {
        previewWatchdogTimerRef.current = window.setTimeout(() => {
          if (previewSessionTokenRef.current === token && !fallbackAttempted && audio.readyState < 2) {
            fallbackAttempted = true;
            startSource(LOCAL_FALLBACK_ADHAN_URL, true);
          }
        }, 4500);
      }

      if (isShortTakbir) {
        audio.ontimeupdate = () => {
          if (audio.currentTime >= 21.15) {
            stopPreviewAudio();
          }
        };
        if (previewCutoffTimerRef.current !== null) {
          window.clearTimeout(previewCutoffTimerRef.current);
        }
        previewCutoffTimerRef.current = window.setTimeout(() => {
          if (previewSessionTokenRef.current === token) {
            stopPreviewAudio();
          }
        }, 24000);
      } else {
        audio.ontimeupdate = null;
      }

      audio.play().catch(() => {
        if (previewSessionTokenRef.current !== token) return;
        if (!isOfflineSource && !fallbackAttempted && src !== LOCAL_FALLBACK_ADHAN_URL) {
          fallbackAttempted = true;
          startSource(LOCAL_FALLBACK_ADHAN_URL, true);
        } else {
          stopPreviewAudio();
        }
      });
    };

    setPreviewPlayingId(voice.id);
    if (syncCachedSrc) {
      startSource(syncCachedSrc, true);
      return;
    }

    void resolveBestMuezzinAudioSrc(voice).then(({ src, isOfflineCached }) => {
      if (previewSessionTokenRef.current !== token) return;
      startSource(src, isOfflineCached);
    });
  };

  const triggerMuezzinDownload = (voiceId: string, forceRedownload = false) => {
    const voice = findMuezzinById(voiceId);
    void downloadMuezzinOffline(
      voice,
      (state) => {
        setMuezzinDownloadStates((prev) => ({ ...prev, [voice.id]: state }));
      },
      forceRedownload
    );
  };

  const openMuezzinPicker = (target: AdhanPrayerId | 'all') => {
    setMuezzinSearchQuery('');
    setMuezzinPickerTarget(target);
  };

  const closeMuezzinPicker = () => {
    stopPreviewAudio();
    setMuezzinPickerTarget(null);
  };

  const selectMuezzinForTarget = (voiceId: string, target: AdhanPrayerId | 'all') => {
    triggerMuezzinDownload(voiceId, false);
    if (target === 'all') {
      setPrefs((prev) => ({
        ...prev,
        muezzinId: voiceId,
        prayerMuezzinIds: {
          fajr: voiceId,
          dhuhr: voiceId,
          asr: voiceId,
          maghrib: voiceId,
          isha: voiceId,
        },
      }));
    } else {
      setPrefs((prev) => ({
        ...prev,
        muezzinId: voiceId,
        prayerMuezzinIds: { ...prev.prayerMuezzinIds, [target]: voiceId },
      }));
    }
  };

  const applyGeoArea = (entry: GeoLocationEntry, mode: 'gps' | 'manual' = 'manual') => {
    setPrefs((prev) => ({
      ...prev,
      cityId: entry.id,
      locationMode: mode,
      countryNameAr: entry.countryAr,
      governorateNameAr: entry.governorateAr,
      areaNameAr: entry.areaAr,
      lat: entry.lat,
      lng: entry.lng,
      tzOffsetHours: entry.tzOffsetHours,
      calcMethod: entry.recommendedMethod,
    }));
    setLocationMsg(`تم ضبط الموقع: ${entry.countryAr} · ${entry.governorateAr} · ${entry.areaAr}`);
  };

  const requestAutoGpsLocation = () => {
    if (typeof navigator === 'undefined' || !navigator.geolocation) {
      setLocationMsg('المتصفح لا يدعم تحديد الموقع تلقائياً — اختر البلد والمحافظة يدوياً.');
      return;
    }
    setLocatingGps(true);
    setLocationMsg('جاري تحديد موقعك الجغرافي عبر GPS...');
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        const { latitude, longitude } = pos.coords;
        const nearest = nearestGeoArea(latitude, longitude);
        const tzHours = -new Date().getTimezoneOffset() / 60;
        try {
          const resp = await fetch(
            `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${latitude}&lon=${longitude}&accept-language=ar`
          );
          if (resp.ok) {
            const data = (await resp.json()) as {
              address?: {
                country?: string;
                state?: string;
                province?: string;
                governorate?: string;
                city?: string;
                town?: string;
                suburb?: string;
                neighbourhood?: string;
                country_code?: string;
              };
            };
            const addr = data.address ?? {};
            const countryAr = addr.country || nearest.countryAr;
            const governorateAr = addr.state || addr.governorate || addr.province || addr.city || nearest.governorateAr;
            const areaAr = addr.neighbourhood || addr.suburb || addr.town || addr.city || governorateAr;
            const code = (addr.country_code || '').toUpperCase();
            const methodId: CalcMethodId =
              code === 'EG'
                ? 'EGYPTIAN'
                : ['SA', 'AE', 'KW', 'QA', 'BH', 'OM', 'YE'].includes(code)
                ? 'UMM_AL_QURA'
                : ['US', 'CA'].includes(code)
                ? 'ISNA'
                : nearest.recommendedMethod;
            applyGeoArea(
              {
                id: `gps_${latitude.toFixed(3)}_${longitude.toFixed(3)}`,
                countryAr,
                governorateAr,
                areaAr,
                lat: latitude,
                lng: longitude,
                tzOffsetHours: tzHours,
                recommendedMethod: methodId,
              },
              'gps'
            );
            setLocatingGps(false);
            return;
          }
        } catch {
          // fallback to nearest directory entry
        }
        applyGeoArea({ ...nearest, lat: latitude, lng: longitude, tzOffsetHours: tzHours }, 'gps');
        setLocatingGps(false);
      },
      () => {
        setLocatingGps(false);
        setLocationMsg('تعذر الوصول إلى GPS (تحقق من إذن الموقع) — يمكنك الاختيار يدوياً بالبلد والمحافظة والمنطقة.');
      },
      { enableHighAccuracy: true, timeout: 9000, maximumAge: 60000 }
    );
  };

  useEffect(() => {
    const q = locationSearch.trim();
    if (!q) {
      setSearchMatches([]);
      return;
    }
    const local = searchGeoDirectory(q);
    setSearchMatches(local);
    if (q.length < 3) return;
    const handle = window.setTimeout(async () => {
      try {
        const resp = await fetch(
          `https://nominatim.openstreetmap.org/search?format=jsonv2&addressdetails=1&accept-language=ar&limit=5&q=${encodeURIComponent(q)}`
        );
        if (!resp.ok) return;
        const rows = (await resp.json()) as Array<{
          lat: string;
          lon: string;
          display_name: string;
          address?: {
            country?: string;
            state?: string;
            city?: string;
            town?: string;
            suburb?: string;
            country_code?: string;
          };
        }>;
        const remote: GeoLocationEntry[] = rows.flatMap((r, i) => {
          const lat = Number.parseFloat(r.lat);
          const lng = Number.parseFloat(r.lon);
          if (!Number.isFinite(lat) || !Number.isFinite(lng) || lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            return [];
          }
          const addr = r.address ?? {};
          const countryAr = addr.country || 'موقع مخصص';
          const governorateAr = addr.state || addr.city || countryAr;
          const areaAr = addr.suburb || addr.town || addr.city || r.display_name.split(',')[0] || q;
          const code = (addr.country_code || '').toUpperCase();
          const recommendedMethod: CalcMethodId =
            code === 'EG'
              ? 'EGYPTIAN'
              : ['SA', 'AE', 'KW', 'QA', 'BH', 'OM', 'YE'].includes(code)
              ? 'UMM_AL_QURA'
              : ['US', 'CA'].includes(code)
              ? 'ISNA'
              : 'MWL';
          return [{
            id: `search_${i}_${lat.toFixed(3)}`,
            countryAr,
            governorateAr,
            areaAr,
            lat,
            lng,
            tzOffsetHours: Math.round(lng / 15),
            recommendedMethod,
          }];
        });
        const merged = [...local];
        remote.forEach((item) => {
          if (
            !merged.some(
              (m) =>
                m.countryAr === item.countryAr &&
                m.governorateAr === item.governorateAr &&
                m.areaAr === item.areaAr
            )
          ) {
            merged.push(item);
          }
        });
        setSearchMatches(merged.slice(0, 12));
      } catch {
        // keep local matches
      }
    }, 350);
    return () => window.clearTimeout(handle);
  }, [locationSearch]);

  const alarmTriggerRef = useRef({
    prefs,
    shortTakbirs,
    onTriggerAdhanHeadsUp,
    nextPrayer: null as ReturnType<typeof calculatePrayerStatus>['nextPrayer'] | null,
    nextPrayerTimeText: '',
  });

  // محاكاة جدولة AlarmManager إطلاق PrayerAlarmReceiver بعد 3 ثوانٍ لإصدار إشعار الأذان المنفرد وتشغيل الصوت
  useEffect(() => {
    if (alarmCountdown === null) return;
    if (alarmCountdown <= 0) {
      const latest = alarmTriggerRef.current;
      const target = latest.nextPrayer ?? calculatePrayerStatus(latest.prefs).nextPrayer;
      const m = resolveMuezzinForPrayer(target.id, latest.prefs, latest.shortTakbirs);
      latest.onTriggerAdhanHeadsUp(
        target.nameAr,
        latest.nextPrayerTimeText || formatTime12h(target.timeHm),
        m.name,
        m.audioUrl,
        'in-app'
      );
      setAlarmCountdown(null);
      return;
    }
    const id = window.setTimeout(() => {
      setAlarmCountdown((c) => (c !== null ? c - 1 : null));
    }, 1000);
    return () => window.clearTimeout(id);
  }, [alarmCountdown]);

  // محاكاة الدوران ثلاثي الأبعاد لاختبار منع التفاف القرص عند عبور 360° وتجاوب ميزان التسوية
  useEffect(() => {
    if (subTab !== 'qibla' || !compassSimAuto) return;
    const id = window.setInterval(() => {
      const t = Date.now();
      setDeviceHeading((h) => (h + 2.5) % 360);
      setMagneticMicroTesla(Number((45.2 + Math.sin(t / 650) * 1.6).toFixed(1)));
      setPitchDeg(Number((Math.sin(t / 900) * 3.2).toFixed(1)));
      setRollDeg(Number((Math.cos(t / 1100) * 2.8).toFixed(1)));
      setSensorSourceLabel('محاكاة الدمج ثلاثي الأبعاد');
      setIs3DFused(true);
    }, 45);
    return () => window.clearInterval(id);
  }, [subTab, compassSimAuto]);

  // الاستماع لحساسات القبلة ثلاثية الأبعاد: AbsoluteOrientationSensor + Magnetometer/Accelerometer + DeviceOrientation 3D Matrix + DeviceMotion
  useEffect(() => {
    if (subTab !== 'qibla') return;
    let smoothed = headingRef.current;
    let disposed = false;
    const emaAlpha =
      qiblaAlgorithm === 'gyroscope' ? 0.28 : qiblaAlgorithm === 'magnetic' ? 0.14 : 0.2;

    const latestAccel: [number, number, number] = [0, 0, 9.81];
    let hasAccel = false;
    let hasAbsSensorReading = false;
    let hasMagAccelReading = false;

    const applyHeadingSample = (
      rawHeadingDeg: number,
      isMagneticHeading: boolean,
      source: string,
      fused3D: boolean,
      tiltPitch?: number,
      tiltRoll?: number,
      fieldUt?: number
    ) => {
      if (disposed || !Number.isFinite(rawHeadingDeg)) return;
      const declCorrection = isMagneticHeading && autoDeclination ? declinationDeg : 0;
      const corrected = (rawHeadingDeg + declCorrection + 720) % 360;
      smoothed = smoothCircularAngle(smoothed, corrected, emaAlpha);
      setCompassSimAuto(false);
      setSensorActive(true);
      setSensorSourceLabel(source);
      setIs3DFused(fused3D);
      setDeviceHeading(Math.round(smoothed));
      if (typeof tiltPitch === 'number' && Number.isFinite(tiltPitch)) {
        setPitchDeg(Number(tiltPitch.toFixed(1)));
      }
      if (typeof tiltRoll === 'number' && Number.isFinite(tiltRoll)) {
        setRollDeg(Number(tiltRoll.toFixed(1)));
      }
      if (typeof fieldUt === 'number' && Number.isFinite(fieldUt)) {
        setMagneticMicroTesla(Number(fieldUt.toFixed(1)));
      }
    };

    // ١) محاولة تشغيل AbsoluteOrientationSensor (الدمج الكامل: جيروسكوب + مغناطيسية + تسارع)
    type GenericSensor = {
      quaternion?: [number, number, number, number];
      x?: number;
      y?: number;
      z?: number;
      start: () => void;
      stop: () => void;
      addEventListener: (ev: string, cb: () => void) => void;
    };
    const winAny = window as unknown as {
      AbsoluteOrientationSensor?: new (opts?: { frequency?: number; referenceFrame?: string }) => GenericSensor;
      Magnetometer?: new (opts?: { frequency?: number }) => GenericSensor;
      Accelerometer?: new (opts?: { frequency?: number }) => GenericSensor;
    };

    const activeSensors: GenericSensor[] = [];

    if (qiblaAlgorithm !== 'magnetic' && winAny.AbsoluteOrientationSensor) {
      try {
        const absSensor = new winAny.AbsoluteOrientationSensor({ frequency: 30, referenceFrame: 'device' });
        absSensor.addEventListener('reading', () => {
          if (!absSensor.quaternion) return;
          const res = extractOrientationFromQuaternion(absSensor.quaternion);
          hasAbsSensorReading = true;
          applyHeadingSample(
            res.headingDeg,
            false,
            'دمج 3D (AbsoluteOrientation)',
            true,
            res.pitchDeg,
            res.rollDeg
          );
        });
        absSensor.start();
        activeSensors.push(absSensor);
      } catch {
        // fallback cleanly
      }
    }

    // ٢) تشغيل Accelerometer + Magnetometer لحساب الشمال المعوض للميلان وقيمة المجال (µT)
    if (winAny.Accelerometer && winAny.Magnetometer) {
      try {
        const accel = new winAny.Accelerometer({ frequency: 25 });
        const mag = new winAny.Magnetometer({ frequency: 25 });
        accel.addEventListener('reading', () => {
          if (typeof accel.x === 'number' && typeof accel.y === 'number' && typeof accel.z === 'number') {
            latestAccel[0] = accel.x;
            latestAccel[1] = accel.y;
            latestAccel[2] = accel.z;
            hasAccel = true;
          }
        });
        mag.addEventListener('reading', () => {
          if (typeof mag.x !== 'number' || typeof mag.y !== 'number' || typeof mag.z !== 'number') return;
          const mNorm = Math.hypot(mag.x, mag.y, mag.z);
          setMagneticMicroTesla(Number(mNorm.toFixed(1)));
          if (hasAbsSensorReading && qiblaAlgorithm !== 'magnetic') return;
          const fused = computeTiltCompensatedHeading(
            hasAccel ? latestAccel : [0, 0, 9.81],
            [mag.x, mag.y, mag.z]
          );
          if (fused) {
            hasMagAccelReading = true;
            applyHeadingSample(
              fused.magneticHeadingDeg,
              true,
              'المغناطيسية + التسارع (3D)',
              true,
              fused.pitchDeg,
              fused.rollDeg,
              fused.fieldMicroTesla
            );
          }
        });
        accel.start();
        mag.start();
        activeSensors.push(accel, mag);
      } catch {
        // fallback cleanly
      }
    }

    // ٣) Fallback قياسي على الهواتف (DeviceOrientationEvent مع مصفوفة W3C alpha/beta/gamma + DeviceMotion للجاذبية)
    const handleOrientation = (ev: Event) => {
      if (hasAbsSensorReading || (hasMagAccelReading && qiblaAlgorithm === 'magnetic')) return;
      const e = ev as DeviceOrientationEvent & { webkitCompassHeading?: number; absolute?: boolean };
      const beta = typeof e.beta === 'number' && Number.isFinite(e.beta) ? e.beta : 0;
      const gamma = typeof e.gamma === 'number' && Number.isFinite(e.gamma) ? e.gamma : 0;
      const pitchVal = Math.max(-89, Math.min(89, beta));
      const rollVal = Math.max(-89, Math.min(89, gamma));

      let heading: number | null = null;
      let isMag = false;
      if (typeof e.webkitCompassHeading === 'number' && !Number.isNaN(e.webkitCompassHeading)) {
        heading = e.webkitCompassHeading;
        isMag = true;
      } else if (typeof e.alpha === 'number' && !Number.isNaN(e.alpha)) {
        heading = computeTiltCompensatedDeviceOrientationHeading(e.alpha, beta, gamma);
        isMag = !e.absolute;
      }
      if (heading === null) return;
      applyHeadingSample(
        heading,
        isMag,
        e.absolute ? 'مستشعر مطلق (3D Tilt)' : 'البوصلة المعوضة للميل',
        true,
        pitchVal,
        rollVal
      );
    };

    const handleMotion = (ev: DeviceMotionEvent) => {
      const g = ev.accelerationIncludingGravity;
      if (!g || g.x === null || g.y === null || g.z === null) return;
      const norm = Math.hypot(g.x, g.y, g.z);
      if (norm < 1) return;
      const p = Math.max(-89, Math.min(89, (Math.atan2(g.y, g.z) * 180) / Math.PI));
      const r = Math.max(-89, Math.min(89, (Math.atan2(-g.x, Math.hypot(g.y, g.z)) * 180) / Math.PI));
      setPitchDeg(Number(p.toFixed(1)));
      setRollDeg(Number(r.toFixed(1)));
    };

    window.addEventListener('deviceorientationabsolute', handleOrientation as EventListener, true);
    window.addEventListener('deviceorientation', handleOrientation as EventListener, true);
    window.addEventListener('devicemotion', handleMotion, true);

    return () => {
      disposed = true;
      activeSensors.forEach((s) => {
        try {
          s.stop();
        } catch {
          // ignore
        }
      });
      window.removeEventListener('deviceorientationabsolute', handleOrientation as EventListener, true);
      window.removeEventListener('deviceorientation', handleOrientation as EventListener, true);
      window.removeEventListener('devicemotion', handleMotion, true);
    };
  }, [subTab, qiblaAlgorithm, autoDeclination, declinationDeg]);

  const requestCompassPermission = async () => {
    const DevOrient = window.DeviceOrientationEvent as unknown as {
      requestPermission?: () => Promise<'granted' | 'denied'>;
    };
    if (DevOrient && typeof DevOrient.requestPermission === 'function') {
      try {
        const res = await DevOrient.requestPermission();
        if (res === 'granted') {
          setSensorActive(true);
          setCompassSimAuto(false);
        }
      } catch {
        setCompassSimAuto(true);
      }
    } else {
      setCompassSimAuto((prev) => !prev);
    }
  };

  const updateHeadingFromDialPointer = (clientX: number, clientY: number) => {
    const el = compassDialRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const cx = rect.left + rect.width / 2;
    const cy = rect.top + rect.height / 2;
    const deg = (Math.atan2(clientX - cx, -(clientY - cy)) * 180) / Math.PI;
    const nextHeading = (qiblaBearing - deg + 720) % 360;
    setCompassSimAuto(false);
    setDeviceHeading(Math.round(nextHeading));
  };

  const qiblaBearing = useMemo(() => computeQiblaDeg(city.lat, city.lng), [city]);
  const kaabaDistanceKm = useMemo(
    () => computeDistanceToKaabaKm(city.lat, city.lng),
    [city]
  );

  // تطبيق الضبط اليدوي عند استخدام التوجيه اليدوي أو السحب للمعايرة الفورية
  const effectiveHeading = (deviceHeading + manualOffsetDeg + 360) % 360;
  const needleRotation = (qiblaBearing - effectiveHeading + 360) % 360;

  // منع التفاف القرص والمؤشر العكسي عند عبور زاوية الشمال (360° <-> 0°)
  unwrappedHeadingRef.current = advanceUnwrappedAngle(unwrappedHeadingRef.current, effectiveHeading);
  unwrappedNeedleRef.current = advanceUnwrappedAngle(unwrappedNeedleRef.current, needleRotation);
  const dialCssRotation = -unwrappedHeadingRef.current;
  const needleCssRotation = unwrappedNeedleRef.current;

  const deltaNorth = Math.min(needleRotation, 360 - needleRotation);
  const isAligned = deltaNorth <= 5;
  const interference = useMemo(
    () => evaluateMagneticInterference(magneticMicroTesla),
    [magneticMicroTesla]
  );
  const tiltMagnitude = Math.hypot(pitchDeg, rollDeg);
  const isLevelFlat = tiltMagnitude <= 4.5;
  const bubbleOffsetX = Math.max(-18, Math.min(18, (rollDeg / 25) * 18));
  const bubbleOffsetY = Math.max(-18, Math.min(18, (pitchDeg / 25) * 18));

  const dayEpochKey = useMemo(() => {
    const d = new Date(nowMs);
    return `${d.getFullYear()}-${d.getMonth()}-${d.getDate()}`;
  }, [nowMs]);

  const scheduleCacheRef = useRef<{
    prefs: SavedPrayerPrefs | null;
    dayKey: string;
    status: ReturnType<typeof calculatePrayerStatus> | null;
  }>({ prefs: null, dayKey: '', status: null });

  const baseStatus = useMemo(() => {
    const cached = scheduleCacheRef.current;
    if (
      cached.status &&
      cached.prefs === prefs &&
      cached.dayKey === dayEpochKey &&
      nowMs < cached.status.nextPrayer.timeEpochMs
    ) {
      return cached.status;
    }
    const fresh = calculatePrayerStatus(prefs, prefs.manualOffsets.dhuhr, new Date(nowMs));
    scheduleCacheRef.current = { prefs, dayKey: dayEpochKey, status: fresh };
    return fresh;
  }, [prefs, dayEpochKey, nowMs]);

  const liveStatus = useMemo(() => {
    const secondsLeft = Math.max(0, Math.floor((baseStatus.nextPrayer.timeEpochMs - nowMs) / 1000));
    return {
      ...baseStatus,
      secondsLeft,
      formattedCountdown: formatCountdownSeconds(secondsLeft),
    };
  }, [baseStatus, nowMs]);

  alarmTriggerRef.current = {
    prefs,
    shortTakbirs,
    onTriggerAdhanHeadsUp,
    nextPrayer: liveStatus.nextPrayer,
    nextPrayerTimeText: liveStatus.nextPrayerTimeText,
  };

  const methodTitle =
    CALCULATION_METHODS.find((m) => m.id === prefs.calcMethod)?.titleAr ?? CALCULATION_METHODS[2].titleAr;

  return (
    <div className="relative flex-1 flex flex-col overflow-hidden">
      <div className="flex-1 overflow-y-auto px-3.5 py-3 space-y-3">
        {/* بطاقة الصلاة التالية والموقع الجغرافي */}
        <div className="rounded-2xl p-4 bg-teal-700/15 border border-teal-700/25 space-y-1.5">
          <div className="flex items-center justify-between gap-2 text-[11px]">
            <span className="inline-flex items-center gap-1 font-medium min-w-0 truncate">
              <MapPin className="w-3.5 h-3.5 text-teal-700 dark:text-teal-400 shrink-0" />
              <span className="truncate">{city.fullName}</span>
            </span>
            <div className="flex items-center gap-1.5 shrink-0">
              <button
                type="button"
                onClick={() => setSubTab('settings')}
                className="text-[10px] font-semibold text-teal-700 dark:text-teal-300 hover:underline"
              >
                تغيير المكان
              </button>
              <button
                type="button"
                onClick={requestAutoGpsLocation}
                disabled={locatingGps}
                title="تحديد الموقع تلقائياً (GPS)"
                className="p-1 rounded-lg bg-teal-700/15 text-teal-700 dark:text-teal-300 hover:bg-teal-700/25 disabled:opacity-60"
              >
                {locatingGps ? (
                  <Loader2 className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <LocateFixed className="w-3.5 h-3.5" />
                )}
              </button>
            </div>
          </div>
          <div className="text-sm font-bold">
            الصلاة التالية: صلاة {liveStatus.nextPrayer.nameAr} ({liveStatus.nextPrayerTimeText})
          </div>
          <div className="flex items-baseline justify-between gap-2">
            <div className={`text-2xl font-bold font-code tabular-nums ${palette.accent}`}>
              {liveStatus.formattedCountdown}
            </div>
            <span className={`text-[10px] ${palette.muted}`}>
              {methodTitle} · {prefs.locationMode === 'gps' ? 'تلقائي GPS' : 'يدوي'}
            </span>
          </div>
          {showNextPrayerNotif && (
            <div className="text-[10px] px-2 py-0.5 rounded-full bg-emerald-600/15 text-emerald-700 dark:text-emerald-400 font-semibold border border-emerald-600/25 inline-block">
              🔔 الإشعار الدائم مثبت على الموبايل
            </div>
          )}
        </div>

        {/* التبويبات الداخلية */}
        <div className="flex items-center gap-1.5">
          {(
            [
              { id: 'times', label: 'المواقيت' },
              { id: 'qibla', label: 'القبلة' },
              { id: 'settings', label: 'الأذان والمكان' },
            ] as const
          ).map((t) => (
            <button
              key={t.id}
              type="button"
              onClick={() => setSubTab(t.id)}
              className={`px-2.5 py-1 rounded-md text-[11px] font-medium ${
                subTab === t.id ? palette.chipActive : palette.chipIdle
              }`}
            >
              {t.label}
            </button>
          ))}
        </div>

        {subTab === 'times' && (
          <div className="space-y-2">
            {liveStatus.dailyTimes.map((p) => {
              const isAdhan = p.id !== 'sunrise';
              const pid = p.id as AdhanPrayerId;
              const enabled = isAdhan ? prefs.enabledPrayers[pid] !== false : false;
              const assignedVoice = isAdhan
                ? resolveMuezzinForPrayer(p.id, prefs, shortTakbirs)
                : null;
              const isPreviewing = assignedVoice ? previewPlayingId === assignedVoice.id : false;

              return (
                <div
                  key={p.id}
                  className={`rounded-xl px-3 py-2.5 border space-y-1.5 text-xs ${
                    palette.card
                  } ${p.isNext ? 'ring-1 ring-teal-600/60' : ''}`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-semibold">{p.nameAr}</span>
                    <div className="flex items-center gap-2">
                      <span className={`font-code tabular-nums font-bold ${p.isNext ? palette.accent : ''}`}>
                        {p.timeHm}
                      </span>
                      {isAdhan && (
                        <input
                          type="checkbox"
                          checked={enabled}
                          onChange={(e) =>
                            setPrefs((prev) => ({
                              ...prev,
                              enabledPrayers: { ...prev.enabledPrayers, [pid]: e.target.checked },
                            }))
                          }
                          aria-label={`تفعيل أذان ${p.nameAr}`}
                          className="accent-teal-700"
                        />
                      )}
                    </div>
                  </div>

                  {isAdhan && assignedVoice && (
                    <div className="flex items-center gap-1.5 pt-1 border-t border-black/10">
                      <button
                        type="button"
                        disabled={shortTakbirs}
                        onClick={() => openMuezzinPicker(pid)}
                        className={`flex-1 min-w-0 flex items-center justify-between gap-1.5 px-2 py-1 rounded-lg border border-black/10 text-[10px] transition-colors ${
                          shortTakbirs ? 'opacity-50 cursor-not-allowed' : 'hover:border-teal-600/40'
                        }`}
                      >
                        <span className="flex items-center gap-1 min-w-0">
                          <Volume2 className={`w-3.5 h-3.5 shrink-0 ${palette.accent}`} />
                          <span className="truncate font-medium">{assignedVoice.name}</span>
                        </span>
                        <span className={`inline-flex items-center gap-0.5 shrink-0 font-bold ${palette.accent}`}>
                          <span>معاينة</span>
                          <ChevronDown className="w-3 h-3" />
                        </span>
                      </button>
                      {(() => {
                        const dl = muezzinDownloadStates[assignedVoice.id];
                        const isOfflineReady =
                          assignedVoice.id === 'short_takbir' || dl?.phase === 'downloaded';
                        const isDownloading = dl?.phase === 'downloading';

                        if (isDownloading) {
                          return (
                            <span
                              title={`جاري التحميل (${dl?.progress ?? 0}%)`}
                              className={`inline-flex items-center gap-0.5 text-[9px] font-bold shrink-0 ${palette.accent}`}
                            >
                              <Loader2 className="w-3 h-3 animate-spin" />
                              <span className="tabular-nums">{dl?.progress ?? 0}%</span>
                            </span>
                          );
                        }
                        if (isOfflineReady) {
                          return (
                            <span
                              title="محفوظ ويعمل بدون إنترنت"
                              className="inline-flex items-center text-emerald-600 dark:text-emerald-400 shrink-0 p-1"
                            >
                              <CheckCircle2 className="w-3.5 h-3.5" />
                            </span>
                          );
                        }
                        return (
                          <button
                            type="button"
                            onClick={() => triggerMuezzinDownload(assignedVoice.id, true)}
                            title="تحميل للتشغيل بدون إنترنت"
                            className={`p-1.5 rounded-lg border border-black/10 shrink-0 ${
                              dl?.phase === 'failed'
                                ? 'text-rose-600 border-rose-500/40'
                                : palette.accent
                            }`}
                          >
                            <CloudDownload className="w-3 h-3" />
                          </button>
                        );
                      })()}
                      <button
                        type="button"
                        onClick={() => togglePreviewAudio(assignedVoice.id)}
                        title={isPreviewing ? 'إيقاف المعاينة' : 'استماع لصوت المؤذن'}
                        className={`p-1.5 rounded-lg border border-black/10 ${
                          isPreviewing ? 'text-rose-600 border-rose-500/40 bg-rose-500/10' : palette.accent
                        }`}
                      >
                        {isPreviewing ? <Square className="w-3 h-3" /> : <Play className="w-3 h-3" />}
                      </button>
                    </div>
                  )}
                </div>
              );
            })}

            <div className="space-y-2 pt-1">
              <div className="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => {
                    stopPreviewAudio();
                    const m = resolveMuezzinForPrayer(liveStatus.nextPrayer.id, prefs, shortTakbirs);
                    onTriggerAdhanHeadsUp(
                      liveStatus.nextPrayer.nameAr,
                      liveStatus.nextPrayerTimeText,
                      m.name,
                      m.audioUrl,
                      'in-app'
                    );
                  }}
                  className="py-2 px-2 rounded-xl bg-emerald-600 text-white text-[11px] font-medium inline-flex items-center justify-center gap-1 hover:bg-emerald-700 transition-colors"
                >
                  <BellRing className="w-3.5 h-3.5" />
                  <span>إشعار الأذان (والتطبيق مفتوح)</span>
                </button>
                <button
                  type="button"
                  onClick={() => {
                    stopPreviewAudio();
                    const m = resolveMuezzinForPrayer(liveStatus.nextPrayer.id, prefs, shortTakbirs);
                    onTriggerAdhanHeadsUp(
                      liveStatus.nextPrayer.nameAr,
                      liveStatus.nextPrayerTimeText,
                      m.name,
                      m.audioUrl,
                      'lockscreen'
                    );
                  }}
                  className="py-2 px-2 rounded-xl bg-teal-700 text-white text-[11px] font-medium inline-flex items-center justify-center gap-1 hover:bg-teal-800 transition-colors"
                >
                  <BellRing className="w-3.5 h-3.5" />
                  <span>شاشة الأذان (فوق القفل)</span>
                </button>
              </div>
              <button
                type="button"
                onClick={() => setAlarmCountdown(3)}
                disabled={alarmCountdown !== null}
                className="w-full py-2 px-3 rounded-xl border border-emerald-600/40 text-emerald-700 dark:text-emerald-400 text-[11px] font-bold inline-flex items-center justify-center gap-1.5 hover:bg-emerald-500/10 disabled:opacity-60 transition-colors"
              >
                <BellRing className="w-3.5 h-3.5" />
                <span>
                  {alarmCountdown !== null
                    ? `منبه الأذان سينطلق خلال ${alarmCountdown} ث...`
                    : 'تجربة دخول وقت الصلاة والأذان تلقائياً بعد 3 ثوانٍ'}
                </span>
              </button>
            </div>
          </div>
        )}

        {subTab === 'qibla' && (
          <div className="space-y-2.5">
            {/* خريطة مسار القبلة نحو الكعبة المشرفة */}
            <div className={`rounded-2xl overflow-hidden border ${palette.card}`}>
              <div className="relative h-24 bg-gradient-to-br from-[#EDE9D5] via-[#DCE7D8] to-[#CBE2E8] dark:from-slate-800 dark:via-slate-800 dark:to-teal-950 p-3 flex flex-col justify-between">
                <svg
                  viewBox="0 0 320 96"
                  className="absolute inset-0 w-full h-full pointer-events-none opacity-85"
                  preserveAspectRatio="none"
                >
                  {/* تمثيل البحر الأحمر ومسار خط القبلة الجيوديسي */}
                  <path
                    d="M125 0 C145 25, 165 55, 195 96 L228 96 C198 52, 175 22, 152 0 Z"
                    fill="#3B8296"
                    opacity="0.35"
                  />
                  <line
                    x1="82"
                    y1="14"
                    x2="232"
                    y2="80"
                    stroke="#059669"
                    strokeWidth="2.5"
                    strokeDasharray="6 4"
                  />
                  <circle cx="82" cy="14" r="5" fill="#059669" />
                  <rect x="225" y="72" width="14" height="14" rx="2.5" fill="#0F172A" stroke="#D97706" strokeWidth="1.5" />
                  <line x1="225" y1="76" x2="239" y2="76" stroke="#FBBF24" strokeWidth="1.8" />
                </svg>

                <div className="relative z-10 flex items-center justify-between text-[11px]">
                  <span className="px-2 py-0.5 rounded-md bg-white/85 dark:bg-slate-900/85 font-bold shadow-xs">
                    {city.name} ← الكعبة
                  </span>
                  <span
                    className={`px-2 py-0.5 rounded-md text-white text-[10px] font-semibold ${
                      interference.hasInterference ? 'bg-amber-600/95' : 'bg-emerald-600/90'
                    }`}
                  >
                    {sensorActive
                      ? sensorSourceLabel
                      : compassSimAuto
                        ? 'محاكاة 3D نشطة'
                        : `${magneticMicroTesla} µT · ${is3DFused ? '3D' : '2D'}`}
                  </span>
                </div>

                <div className="relative z-10 flex items-center justify-between text-xs font-bold tabular-nums">
                  <span className="px-2 py-0.5 rounded bg-white/85 dark:bg-slate-900/85">
                    {qiblaBearing}° · انحراف {declinationDeg >= 0 ? `+${declinationDeg}` : declinationDeg}°
                  </span>
                  <span className="px-2 py-0.5 rounded bg-white/85 dark:bg-slate-900/85">
                    {kaabaDistanceKm} كم
                  </span>
                </div>
              </div>
            </div>

            {interference.hasInterference && (
              <div className="rounded-xl px-3 py-2 bg-amber-500/15 border border-amber-500/40 text-amber-800 dark:text-amber-300 text-[11px] flex items-center justify-between gap-2">
                <div className="flex items-center gap-1.5 min-w-0">
                  <AlertTriangle className="w-4 h-4 shrink-0" />
                  <span className="truncate">{interference.reason}</span>
                </div>
                <button
                  type="button"
                  onClick={() => setShowCalibrationModal(true)}
                  className="font-bold underline shrink-0"
                >
                  معايرة
                </button>
              </div>
            )}

            {/* البوصلة الدائرية ثلاثية الأبعاد + ميزان التسوية الحي */}
            <div className={`rounded-2xl p-4 border ${palette.card} flex flex-col items-center space-y-2.5`}>
              <div className="w-full flex items-center justify-between gap-2">
                <div className="text-xs font-bold flex items-center gap-1.5 min-w-0">
                  <Compass className={`w-4 h-4 shrink-0 ${isAligned ? 'text-emerald-600' : palette.accent}`} />
                  <span className={`truncate ${isAligned ? 'text-emerald-600 dark:text-emerald-400' : ''}`}>
                    {isAligned ? 'أنت متجه نحو القبلة الشريفة ✓' : 'أدر البوصلة أو الهاتف نحو الكعبة'}
                  </span>
                </div>

                {/* ميزان التسوية الحي المصغّر */}
                <div className="flex items-center gap-1.5 shrink-0" title="ميزان التسوية الحي">
                  <div
                    className={`relative w-8 h-8 rounded-full border-2 flex items-center justify-center ${
                      isLevelFlat
                        ? 'border-emerald-500 bg-emerald-500/10'
                        : 'border-amber-500/70 bg-amber-500/10'
                    }`}
                  >
                    <div className="w-2.5 h-2.5 rounded-full border border-dashed border-current opacity-35" />
                    <div
                      style={{
                        transform: `translate(${bubbleOffsetX * 0.45}px, ${bubbleOffsetY * 0.45}px)`,
                      }}
                      className={`absolute w-2.5 h-2.5 rounded-full transition-transform duration-75 ${
                        isLevelFlat ? 'bg-emerald-600' : 'bg-amber-600'
                      }`}
                    />
                  </div>
                  <span className={`text-[10px] font-code tabular-nums ${isLevelFlat ? 'text-emerald-600' : palette.muted}`}>
                    {isLevelFlat ? 'مستوٍ' : `${tiltMagnitude.toFixed(0)}°`}
                  </span>
                </div>
              </div>

              <div className={`text-[11px] tabular-nums text-center ${palette.muted}`}>
                القبلة: {qiblaBearing}° · اتجاهك: {Math.round(effectiveHeading)}° · {magneticMicroTesla} µT
                {manualOffsetDeg !== 0 ? ` · ضبط ${manualOffsetDeg > 0 ? `+${manualOffsetDeg}` : manualOffsetDeg}°` : ''}
              </div>

              <div
                ref={compassDialRef}
                onPointerDown={(e) => {
                  dialDraggingRef.current = true;
                  e.currentTarget.setPointerCapture(e.pointerId);
                  updateHeadingFromDialPointer(e.clientX, e.clientY);
                }}
                onPointerMove={(e) => {
                  if (!dialDraggingRef.current) return;
                  updateHeadingFromDialPointer(e.clientX, e.clientY);
                }}
                onPointerUp={() => {
                  dialDraggingRef.current = false;
                }}
                onPointerCancel={() => {
                  dialDraggingRef.current = false;
                }}
                className={`relative w-52 h-52 cursor-grab active:cursor-grabbing touch-none select-none rounded-full transition-shadow ${
                  isAligned ? 'shadow-[0_0_24px_rgba(16,185,129,0.35)]' : ''
                }`}
              >
                <svg viewBox="0 0 220 220" className="w-full h-full">
                  <defs>
                    <radialGradient id="compassFace" cx="50%" cy="50%" r="50%">
                      <stop offset="0%" stopColor={isAligned ? '#ECFDF5' : '#FAF6EB'} />
                      <stop offset="85%" stopColor={isAligned ? '#D1FAE5' : '#EFE6CF'} />
                      <stop offset="100%" stopColor={isAligned ? '#A7F3D0' : '#D9C79E'} />
                    </radialGradient>
                  </defs>

                  {/* قرص البوصلة وإطاره الذهبي */}
                  <circle
                    cx="110"
                    cy="110"
                    r="103"
                    fill="url(#compassFace)"
                    stroke={isAligned ? '#10B981' : '#B4832E'}
                    strokeWidth="4"
                  />
                  <circle
                    cx="110"
                    cy="110"
                    r="91"
                    fill="none"
                    stroke={isAligned ? '#059669' : '#B4832E'}
                    strokeWidth="1"
                    opacity="0.35"
                  />

                  {/* قرص التدريجات والجهات الأصلية (ش، شر، ج، غ) يدور بتراكم مستمر لمنع الالتفاف العكسي عند 360° */}
                  <g
                    style={{
                      transform: `rotate(${dialCssRotation}deg)`,
                      transformOrigin: '110px 110px',
                      transition: dialDraggingRef.current ? 'none' : 'transform 130ms ease-out',
                    }}
                  >
                    {Array.from({ length: 72 }, (_, idx) => {
                      const deg = idx * 5;
                      const isCardinal = deg % 90 === 0;
                      const isMajor = deg % 30 === 0;
                      const rad = ((deg - 90) * Math.PI) / 180;
                      const rOut = 97;
                      const rIn = isCardinal ? 83 : isMajor ? 87 : 92;
                      return (
                        <line
                          key={deg}
                          x1={110 + Math.cos(rad) * rIn}
                          y1={110 + Math.sin(rad) * rIn}
                          x2={110 + Math.cos(rad) * rOut}
                          y2={110 + Math.sin(rad) * rOut}
                          stroke={deg === 0 ? '#DC2626' : isMajor ? '#926018' : '#78716C'}
                          strokeWidth={isCardinal ? 2.6 : isMajor ? 1.7 : 0.9}
                          opacity={isMajor ? 0.95 : 0.45}
                        />
                      );
                    })}

                    {/* زخرفة نجمة إسلامية ثمانية في المنتصف */}
                    <rect
                      x="70"
                      y="70"
                      width="80"
                      height="80"
                      fill="none"
                      stroke="#B4832E"
                      strokeWidth="1.2"
                      opacity="0.22"
                    />
                    <rect
                      x="70"
                      y="70"
                      width="80"
                      height="80"
                      fill="none"
                      stroke="#B4832E"
                      strokeWidth="1.2"
                      opacity="0.22"
                      transform="rotate(45 110 110)"
                    />

                    {/* تسميات الجهات الأربع */}
                    <text x="110" y="34" textAnchor="middle" fontSize="12" fontWeight="bold" fill="#DC2626">
                      ش
                    </text>
                    <text x="186" y="114" textAnchor="middle" fontSize="11" fontWeight="bold" fill="#57534E">
                      شر
                    </text>
                    <text x="110" y="194" textAnchor="middle" fontSize="11" fontWeight="bold" fill="#57534E">
                      ج
                    </text>
                    <text x="34" y="114" textAnchor="middle" fontSize="11" fontWeight="bold" fill="#57534E">
                      غ
                    </text>
                  </g>

                  {/* علامة رأس الهاتف الثابتة أعلى الدائرة */}
                  <polygon points="110,4 104,14 116,14" fill={isAligned ? '#059669' : '#D97706'} />

                  {/* مؤشر اتجاه القبلة الدوار ومجسم الكعبة (بتراكم زاوي يمنع الالتفاف العكسي) */}
                  <g
                    style={{
                      transform: `rotate(${needleCssRotation}deg)`,
                      transformOrigin: '110px 110px',
                      transition: dialDraggingRef.current ? 'none' : 'transform 130ms ease-out',
                    }}
                  >
                    {/* خط ذيل المؤشر */}
                    <line
                      x1="110"
                      y1="110"
                      x2="110"
                      y2="162"
                      stroke="#64748B"
                      strokeWidth="2.5"
                      strokeLinecap="round"
                      opacity="0.55"
                    />
                    {/* السهم الأمامي نحو الكعبة */}
                    <polygon
                      points="110,42 99,110 110,100 121,110"
                      fill={isAligned ? '#059669' : '#0F766E'}
                    />
                    {/* مجسم الكعبة المشرفة */}
                    <g transform="translate(100, 17)">
                      <rect
                        x="0"
                        y="0"
                        width="20"
                        height="20"
                        rx="3.5"
                        fill="#0F172A"
                        stroke="#D97706"
                        strokeWidth="1.5"
                      />
                      <rect x="0.5" y="5" width="19" height="3.2" fill="#FBBF24" />
                    </g>
                  </g>

                  {/* محور المنتصف */}
                  <circle cx="110" cy="110" r="8" fill={isAligned ? '#059669' : '#B4832E'} />
                  <circle cx="110" cy="110" r="3.5" fill="#FFFFFF" />
                </svg>
              </div>

              <div className="w-full">
                <div className="flex justify-between text-[10px] mb-1">
                  <span>اسحب البوصلة أو حرّك المؤشر لتوجيه الهاتف</span>
                  <span className="font-code tabular-nums">{Math.round(effectiveHeading)}°</span>
                </div>
                <input
                  type="range"
                  min={0}
                  max={359}
                  value={deviceHeading}
                  onChange={(e) => {
                    setCompassSimAuto(false);
                    setDeviceHeading(Number(e.target.value));
                  }}
                  className="w-full accent-teal-700"
                />
              </div>

              <div className="w-full grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => void requestCompassPermission()}
                  className={`py-1.5 px-2 rounded-xl border text-[11px] font-semibold transition-colors ${
                    compassSimAuto || sensorActive
                      ? 'border-emerald-600 bg-emerald-600/15 text-emerald-700 dark:text-emerald-400'
                      : 'border-black/15 hover:bg-black/5'
                  }`}
                >
                  {compassSimAuto ? 'إيقاف محاكاة الدوران' : 'تفعيل المستشعر / المحاكاة'}
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setCompassSimAuto(false);
                    setDeviceHeading((qiblaBearing - manualOffsetDeg + 360) % 360);
                  }}
                  className="py-1.5 px-2 rounded-xl border border-teal-700/35 text-teal-800 dark:text-teal-300 text-[11px] font-semibold hover:bg-teal-500/10 transition-colors"
                >
                  محاذاة للقبلة ({qiblaBearing}°)
                </button>
              </div>

              <button
                type="button"
                onClick={() => setShowCalibrationModal(true)}
                className="w-full py-2.5 rounded-xl border border-emerald-600/40 text-emerald-700 dark:text-emerald-400 text-xs font-bold hover:bg-emerald-500/10 transition-colors inline-flex items-center justify-center gap-1.5"
              >
                <SlidersHorizontal className="w-3.5 h-3.5" />
                <span>معايرة القبلة وميزان التسوية والضبط اليدوي</span>
              </button>
            </div>
          </div>
        )}

        {subTab === 'settings' && (
          <div className="space-y-2.5">
            {/* تحديد المكان الجغرافي: تلقائي GPS أو اختيار البلد/المحافظة/المنطقة أو بحث */}
            <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5`}>
              <div className="flex items-center justify-between gap-2">
                <span className="text-[11px] font-bold">تحديد المكان الجغرافي</span>
                <span className={`text-[10px] ${palette.accent} truncate`}>{city.fullName}</span>
              </div>

              <div className="grid grid-cols-2 gap-1.5">
                <button
                  type="button"
                  onClick={() => {
                    setPrefs((prev) => ({ ...prev, locationMode: 'gps' }));
                    requestAutoGpsLocation();
                  }}
                  className={`py-1.5 px-2 rounded-lg text-[11px] font-semibold inline-flex items-center justify-center gap-1 ${
                    prefs.locationMode === 'gps' ? palette.chipActive : palette.chipIdle
                  }`}
                >
                  <LocateFixed className="w-3.5 h-3.5" />
                  <span>تلقائي (GPS)</span>
                </button>
                <button
                  type="button"
                  onClick={() => setPrefs((prev) => ({ ...prev, locationMode: 'manual' }))}
                  className={`py-1.5 px-2 rounded-lg text-[11px] font-semibold inline-flex items-center justify-center gap-1 ${
                    prefs.locationMode === 'manual' ? palette.chipActive : palette.chipIdle
                  }`}
                >
                  <MapPin className="w-3.5 h-3.5" />
                  <span>البلد / المحافظة / المنطقة</span>
                </button>
              </div>

              {prefs.locationMode === 'gps' ? (
                <button
                  type="button"
                  onClick={requestAutoGpsLocation}
                  disabled={locatingGps}
                  className="w-full py-2 px-3 rounded-xl bg-teal-700 text-white text-[11px] font-bold inline-flex items-center justify-center gap-1.5 hover:bg-teal-800 disabled:opacity-60"
                >
                  {locatingGps ? (
                    <Loader2 className="w-3.5 h-3.5 animate-spin" />
                  ) : (
                    <LocateFixed className="w-3.5 h-3.5" />
                  )}
                  <span>تحديث وجلب الموقع الحالي عبر GPS الآن</span>
                </button>
              ) : (
                <div className="space-y-2">
                  {/* بحث بالاسم عن المنطقة أو المحافظة أو البلد */}
                  <div className="relative">
                    <Search className="w-3.5 h-3.5 opacity-60 absolute right-2.5 top-2.5 pointer-events-none" />
                    <input
                      type="text"
                      value={locationSearch}
                      onChange={(e) => setLocationSearch(e.target.value)}
                      placeholder="ابحث باسم المنطقة أو المحافظة أو البلد..."
                      className="w-full pr-8 pl-7 py-1.5 text-[11px] rounded-lg border border-black/15 bg-transparent"
                    />
                    {locationSearch && (
                      <button
                        type="button"
                        onClick={() => {
                          setLocationSearch('');
                          setSearchMatches([]);
                        }}
                        className="absolute left-2 top-2 opacity-60 hover:opacity-100"
                      >
                        <X className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </div>

                  {locationSearch.trim() && searchMatches.length > 0 && (
                    <div className="max-h-32 overflow-y-auto space-y-1 border border-black/10 rounded-lg p-1.5">
                      {searchMatches.map((item) => (
                        <button
                          key={item.id}
                          type="button"
                          onClick={() => {
                            applyGeoArea(item, 'manual');
                            setLocationSearch('');
                            setSearchMatches([]);
                          }}
                          className="w-full text-right px-2 py-1 rounded text-[11px] hover:bg-teal-700/10"
                        >
                          📍 {item.areaAr}، {item.governorateAr}، {item.countryAr}
                        </button>
                      ))}
                    </div>
                  )}

                  {/* القوائم المتدرجة: البلد -> المحافظة -> المنطقة */}
                  <div className="grid grid-cols-1 gap-1.5 text-[11px]">
                    <select
                      value={prefs.countryNameAr}
                      onChange={(e) => {
                        const nextCountry = e.target.value;
                        const firstInCountry =
                          GEO_DIRECTORY.find((g) => g.countryAr === nextCountry) ?? GEO_DIRECTORY[0];
                        applyGeoArea(firstInCountry, 'manual');
                      }}
                      className="w-full px-2 py-1.5 rounded-lg border border-black/15 bg-transparent"
                    >
                      {countries.map((c) => (
                        <option key={c} value={c} className="text-slate-900">
                          البلد: {c}
                        </option>
                      ))}
                    </select>

                    <select
                      value={prefs.governorateNameAr}
                      onChange={(e) => {
                        const nextGov = e.target.value;
                        const firstInGov = GEO_DIRECTORY.find(
                          (g) => g.countryAr === prefs.countryNameAr && g.governorateAr === nextGov
                        );
                        if (firstInGov) applyGeoArea(firstInGov, 'manual');
                      }}
                      className="w-full px-2 py-1.5 rounded-lg border border-black/15 bg-transparent"
                    >
                      {governorates.map((g) => (
                        <option key={g} value={g} className="text-slate-900">
                          المحافظة: {g}
                        </option>
                      ))}
                    </select>

                    <select
                      value={prefs.cityId}
                      onChange={(e) => {
                        const chosen = areas.find((a) => a.id === e.target.value);
                        if (chosen) applyGeoArea(chosen, 'manual');
                      }}
                      className="w-full px-2 py-1.5 rounded-lg border border-black/15 bg-transparent"
                    >
                      {areas.map((a) => (
                        <option key={a.id} value={a.id} className="text-slate-900">
                          المنطقة / المدينة: {a.areaAr}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>
              )}

              {locationMsg && (
                <div className="text-[10px] font-medium text-emerald-700 dark:text-emerald-400">
                  {locationMsg}
                </div>
              )}

              <div className="pt-1 border-t border-black/10 space-y-1">
                <div className="text-[10px] font-bold opacity-80">طريقة الحساب المعتمدة</div>
                <select
                  value={prefs.calcMethod}
                  onChange={(e) =>
                    setPrefs((prev) => ({ ...prev, calcMethod: e.target.value as CalcMethodId }))
                  }
                  className="w-full px-2 py-1.5 text-[11px] rounded border border-black/15 bg-transparent"
                >
                  {CALCULATION_METHODS.map((m) => (
                    <option key={m.id} value={m.id} className="text-slate-900">
                      {m.titleAr}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {/* تخصيص صوت المؤذن لكل صلاة + ضبط الدقائق */}
            <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5`}>
              <div className="flex items-center justify-between gap-2">
                <div className="min-w-0">
                  <div className="text-[11px] font-bold">صوت المؤذن لكل صلاة ({MUEZZINS.length} صوتاً)</div>
                  <div className={`text-[10px] ${palette.muted}`}>
                    عند اختيار أي مؤذن يتم تحميله تلقائياً ليعمل بدون إنترنت
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => openMuezzinPicker('all')}
                  className="shrink-0 inline-flex items-center gap-1 text-[10px] px-2 py-1.5 rounded-lg border border-teal-700/40 bg-teal-600/10 text-teal-800 dark:text-teal-300 font-bold"
                >
                  <Volume2 className="w-3 h-3" />
                  <span>معاينة وتعميم</span>
                </button>
              </div>

              <div className="space-y-2">
                {(
                  [
                    { id: 'fajr', label: 'صلاة الفجر' },
                    { id: 'dhuhr', label: 'صلاة الظهر' },
                    { id: 'asr', label: 'صلاة العصر' },
                    { id: 'maghrib', label: 'صلاة المغرب' },
                    { id: 'isha', label: 'صلاة العشاء' },
                  ] as const
                ).map((pr) => {
                  const voiceId = prefs.prayerMuezzinIds[pr.id];
                  const selectedVoice = findMuezzinById(voiceId);
                  const offset = prefs.manualOffsets[pr.id] ?? 0;
                  const isPreview = previewPlayingId === voiceId;

                  return (
                    <div
                      key={pr.id}
                      className="rounded-lg p-2 border border-black/10 space-y-1.5"
                    >
                      <div className="flex items-center justify-between text-[11px]">
                        <span className="font-bold">{pr.label}</span>
                        <div className="flex items-center gap-1.5">
                          <button
                            type="button"
                            onClick={() =>
                              setPrefs((prev) => ({
                                ...prev,
                                manualOffsets: {
                                  ...prev.manualOffsets,
                                  [pr.id]: Math.max(-30, (prev.manualOffsets[pr.id] ?? 0) - 1),
                                },
                              }))
                            }
                            className={`px-1.5 py-0.5 rounded text-[10px] ${palette.chipIdle}`}
                          >
                            -
                          </button>
                          <span className="font-code tabular-nums text-[10px] min-w-[28px] text-center">
                            {offset > 0 ? `+${offset}` : offset} د
                          </span>
                          <button
                            type="button"
                            onClick={() =>
                              setPrefs((prev) => ({
                                ...prev,
                                manualOffsets: {
                                  ...prev.manualOffsets,
                                  [pr.id]: Math.min(30, (prev.manualOffsets[pr.id] ?? 0) + 1),
                                },
                              }))
                            }
                            className={`px-1.5 py-0.5 rounded text-[10px] ${palette.chipIdle}`}
                          >
                            +
                          </button>
                        </div>
                      </div>

                      <div className="flex items-center gap-1.5">
                        <button
                          type="button"
                          onClick={() => openMuezzinPicker(pr.id)}
                          className="flex-1 min-w-0 flex items-center justify-between gap-1.5 px-2 py-1.5 rounded-lg border border-black/15 text-right hover:border-teal-600/50 transition-colors"
                        >
                          <div className="min-w-0">
                            <div className="text-[10px] font-bold truncate">{selectedVoice.name}</div>
                            {(() => {
                              const dl = muezzinDownloadStates[selectedVoice.id];
                              const isOfflineReady =
                                selectedVoice.id === 'short_takbir' || dl?.phase === 'downloaded';
                              const isDownloading = dl?.phase === 'downloading';
                              const isFailed = dl?.phase === 'failed';
                              return (
                                <div
                                  className={`text-[9px] truncate ${
                                    isOfflineReady
                                      ? 'text-emerald-600 dark:text-emerald-400 font-semibold'
                                      : isDownloading
                                        ? `${palette.accent} font-semibold`
                                        : isFailed
                                          ? 'text-rose-600 font-semibold'
                                          : palette.muted
                                  }`}
                                >
                                  {isOfflineReady
                                    ? '✓ محفوظ ويعمل بدون إنترنت'
                                    : isDownloading
                                      ? `جاري التحميل بدون نت (${dl?.progress ?? 0}%)...`
                                      : isFailed
                                        ? 'تعذر التحميل — اضغط زر التحميل'
                                        : selectedVoice.desc}
                                </div>
                              );
                            })()}
                          </div>
                          <span className={`inline-flex items-center gap-0.5 shrink-0 text-[9px] font-bold px-1.5 py-0.5 rounded bg-teal-600/10 ${palette.accent}`}>
                            <span>تغيير</span>
                            <ChevronDown className="w-3 h-3" />
                          </span>
                        </button>
                        {(() => {
                          const dl = muezzinDownloadStates[selectedVoice.id];
                          const isOfflineReady =
                            selectedVoice.id === 'short_takbir' || dl?.phase === 'downloaded';
                          const isDownloading = dl?.phase === 'downloading';
                          if (isDownloading) {
                            return (
                              <span className={`px-1.5 py-1.5 text-[10px] shrink-0 ${palette.accent}`}>
                                <Loader2 className="w-3.5 h-3.5 animate-spin" />
                              </span>
                            );
                          }
                          if (!isOfflineReady) {
                            return (
                              <button
                                type="button"
                                onClick={() => triggerMuezzinDownload(selectedVoice.id, true)}
                                title="تحميل للتشغيل بدون إنترنت"
                                className={`p-1.5 rounded-lg border border-black/15 shrink-0 ${
                                  dl?.phase === 'failed'
                                    ? 'text-rose-600 border-rose-500/40'
                                    : palette.accent
                                }`}
                              >
                                <CloudDownload className="w-3.5 h-3.5" />
                              </button>
                            );
                          }
                          return null;
                        })()}
                        <button
                          type="button"
                          onClick={() => togglePreviewAudio(voiceId)}
                          className={`px-2 py-1.5 rounded-lg border border-black/15 text-[10px] font-semibold inline-flex items-center gap-1 shrink-0 ${
                            isPreview ? 'text-rose-600 border-rose-500/40 bg-rose-500/10' : palette.accent
                          }`}
                        >
                          {isPreview ? <Square className="w-3 h-3" /> : <Play className="w-3 h-3" />}
                          <span>{isPreview ? 'إيقاف' : 'استماع'}</span>
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            </div>

            <div className={`rounded-xl p-3 border ${palette.card} space-y-2.5 text-xs`}>
              <div className="flex items-center justify-between gap-2">
                <div className="min-w-0 pr-1">
                  <div className="font-semibold text-teal-700 dark:text-teal-400">
                    إشعار دائم على الموبايل بميعاد الصلاة والوقت المتبقي
                  </div>
                  <div className={`text-[10px] ${palette.muted}`}>
                    شريط إشعار دائم وعد تنازلي مستمر يوضح كم متبقي على الصلاة القادمة
                  </div>
                </div>
                <input
                  type="checkbox"
                  checked={showNextPrayerNotif}
                  onChange={(e) => onToggleNextPrayerNotif(e.target.checked)}
                  className="accent-teal-700"
                />
              </div>

              {isWebNotificationSupported() && (
                <div className="pt-1 flex items-center justify-between text-[11px] border-t border-black/10">
                  <span className={palette.muted}>
                    {browserPerm === 'granted'
                      ? '✓ إشعارات النظام مثبتة على شاشة القفل'
                      : 'تفعيل إشعارات الهاتف / المتصفح'}
                  </span>
                  {browserPerm !== 'granted' && (
                    <button
                      type="button"
                      onClick={async () => {
                        const granted = await requestWebNotificationPermission();
                        setBrowserPerm(granted ? 'granted' : 'denied');
                      }}
                      className="px-2 py-1 rounded bg-teal-700 text-white font-bold text-[10px]"
                    >
                      طلب الإذن 🔔
                    </button>
                  )}
                </div>
              )}

              <label className="flex items-center justify-between gap-2 cursor-pointer pt-1 border-t border-black/10">
                <span>التكبيرات (٤ تكبيرات فقط)</span>
                <input
                  type="checkbox"
                  checked={shortTakbirs}
                  onChange={(e) => setShortTakbirs(e.target.checked)}
                  className="accent-teal-700"
                />
              </label>
              <label className="flex items-center justify-between gap-2 cursor-pointer">
                <span>إيقاف الأذان بقلب الهاتف (Face Down)</span>
                <input
                  type="checkbox"
                  checked={flipToSilence}
                  onChange={(e) => setFlipToSilence(e.target.checked)}
                  className="accent-teal-700"
                />
              </label>
              <label className="flex items-center justify-between gap-2 cursor-pointer">
                <span>تشغيل الفلاش مع الأذان 🔦</span>
                <input
                  type="checkbox"
                  checked={flashWithAdhan}
                  onChange={(e) => setFlashWithAdhan(e.target.checked)}
                  className="accent-teal-700"
                />
              </label>
              <label className="flex items-center justify-between gap-2 cursor-pointer">
                <span>تشغيل الاهتزاز (Vibration) مع الأذان 📳</span>
                <input
                  type="checkbox"
                  checked={vibrateWithAdhan}
                  onChange={(e) => setVibrateWithAdhan(e.target.checked)}
                  className="accent-teal-700"
                />
              </label>
            </div>
          </div>
        )}
      </div>

      {/* نافذة «معالجة ومعايرة القبلة» المتقدمة: ميزان التسوية الحي، كاشف التشويش µT، الانحراف المغناطيسي، والضبط اليدوي ±30° */}
      {showCalibrationModal && (
        <div
          onClick={() => setShowCalibrationModal(false)}
          className="absolute inset-0 z-30 bg-black/55 flex flex-col justify-end"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className={`${palette.surface} rounded-t-3xl p-4 space-y-3 border-t border-black/10 max-h-[88%] overflow-y-auto`}
          >
            <div className="flex items-center justify-between">
              <button
                type="button"
                onClick={() => setShowCalibrationModal(false)}
                className="min-w-[36px] min-h-[36px] p-1 rounded-lg hover:bg-black/5 flex items-center justify-center"
                aria-label="إغلاق"
              >
                <X className="w-4 h-4" />
              </button>
              <span className="text-sm font-bold">معالجة ومعايرة القبلة</span>
              <span className={`text-[10px] font-semibold ${palette.accent}`}>3D Fusion</span>
            </div>

            {/* ١) ميزان التسوية الحي + كاشف التشويش المغناطيسي (µT) */}
            <div className="grid grid-cols-2 gap-2">
              <div className={`rounded-2xl p-3 border ${palette.card} flex items-center gap-2.5`}>
                <div
                  className={`relative w-12 h-12 rounded-full border-2 flex items-center justify-center shrink-0 ${
                    isLevelFlat
                      ? 'border-emerald-500 bg-emerald-500/10'
                      : 'border-amber-500/70 bg-amber-500/10'
                  }`}
                >
                  <div className="w-4 h-4 rounded-full border border-dashed border-current opacity-40" />
                  <div
                    style={{
                      transform: `translate(${bubbleOffsetX}px, ${bubbleOffsetY}px)`,
                    }}
                    className={`absolute w-3.5 h-3.5 rounded-full transition-transform duration-75 shadow-xs ${
                      isLevelFlat ? 'bg-emerald-600' : 'bg-amber-600'
                    }`}
                  />
                </div>
                <div className="min-w-0">
                  <div className="text-[11px] font-bold">ميزان التسوية</div>
                  <div
                    className={`text-[10px] font-semibold ${
                      isLevelFlat ? 'text-emerald-600' : 'text-amber-600'
                    }`}
                  >
                    {isLevelFlat ? 'متوازن ✓' : `ميل ${tiltMagnitude.toFixed(1)}°`}
                  </div>
                  <div className={`text-[9px] font-code tabular-nums ${palette.muted}`}>
                    P {pitchDeg}° · R {rollDeg}°
                  </div>
                </div>
              </div>

              <div className={`rounded-2xl p-3 border ${palette.card} flex flex-col justify-between`}>
                <div className="flex items-center justify-between gap-1">
                  <span className="text-[11px] font-bold">المجال المغناطيسي</span>
                  {interference.hasInterference ? (
                    <AlertTriangle className="w-3.5 h-3.5 text-amber-500 shrink-0" />
                  ) : (
                    <CheckCircle2 className="w-3.5 h-3.5 text-emerald-500 shrink-0" />
                  )}
                </div>
                <div
                  className={`text-sm font-bold font-code tabular-nums ${
                    interference.hasInterference ? 'text-amber-600' : 'text-emerald-600'
                  }`}
                >
                  {magneticMicroTesla} µT
                </div>
                <div className={`text-[10px] truncate ${palette.muted}`}>
                  {interference.hasInterference ? 'تشويش محتمل — حرّك ∞' : 'طبيعي (٢٢–٦٨ µT)'}
                </div>
              </div>
            </div>

            {/* ٢) الانحراف المغناطيسي التلقائي حسب الموقع */}
            <label className={`rounded-xl px-3 py-2 border ${palette.card} flex items-center justify-between gap-2 text-xs cursor-pointer`}>
              <div>
                <div className="font-bold">تصحيح الانحراف المغناطيسي التلقائي</div>
                <div className={`text-[10px] ${palette.muted} tabular-nums`}>
                  انحراف {city.name}: {declinationDeg >= 0 ? `+${declinationDeg}°` : `${declinationDeg}°`} نحو الشمال الحقيقي
                </div>
              </div>
              <input
                type="checkbox"
                checked={autoDeclination}
                onChange={(e) => setAutoDeclination(e.target.checked)}
                className="accent-teal-700"
              />
            </label>

            {/* ٣) أداة الضبط اليدوي الدقيق (±30°) المحفوظة تلقائياً */}
            <div className={`rounded-2xl p-3 border ${palette.card} space-y-2`}>
              <div className="flex items-center justify-between text-xs">
                <span className="font-bold">ضبط يدوي دقيق (±30° · محفوظ تلقائياً)</span>
                <div className="flex items-center gap-2">
                  <span className={`font-code tabular-nums font-bold ${palette.accent}`}>
                    {manualOffsetDeg > 0 ? `+${manualOffsetDeg}°` : `${manualOffsetDeg}°`}
                  </span>
                  {manualOffsetDeg !== 0 && (
                    <button
                      type="button"
                      onClick={() => setManualOffsetDeg(0)}
                      className="text-[10px] text-emerald-600 hover:underline font-semibold"
                    >
                      تصفير
                    </button>
                  )}
                </div>
              </div>

              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => setManualOffsetDeg((v) => Math.max(-30, Number((v - 0.5).toFixed(1))))}
                  className={`min-w-[36px] min-h-[34px] rounded-lg text-xs font-bold ${palette.chipIdle}`}
                >
                  -0.5°
                </button>
                <input
                  type="range"
                  min={-30}
                  max={30}
                  step={0.5}
                  value={manualOffsetDeg}
                  onChange={(e) => setManualOffsetDeg(Number(e.target.value))}
                  className="flex-1 accent-teal-700"
                />
                <button
                  type="button"
                  onClick={() => setManualOffsetDeg((v) => Math.min(30, Number((v + 0.5).toFixed(1))))}
                  className={`min-w-[36px] min-h-[34px] rounded-lg text-xs font-bold ${palette.chipIdle}`}
                >
                  +0.5°
                </button>
              </div>
            </div>

            {/* ٤) المعايرة بالضغط وحركة ∞ + اختيار الخوارزمية */}
            <div className="flex items-center justify-between text-xs">
              <span className="font-semibold">تثبيت الاتجاه وإعادة المعايرة (∞)</span>
              <button
                type="button"
                onClick={() => setCalibrationTaps(0)}
                className="inline-flex items-center gap-1 text-emerald-600 font-medium"
              >
                <RefreshCw className="w-3.5 h-3.5" />
                <span>تصفير</span>
              </button>
            </div>

            <button
              type="button"
              onClick={() => {
                setCalibrationTaps((c) => c + 1);
                setDeviceHeading((qiblaBearing - manualOffsetDeg + 360) % 360);
              }}
              className="w-full py-2.5 rounded-xl bg-emerald-600 text-white text-sm font-bold hover:bg-emerald-700 transition-colors"
            >
              إضغط للمعايرة ({calibrationTaps})
            </button>

            <div className="grid grid-cols-3 gap-2">
              {(
                [
                  { id: 'standard', label: 'الدمج الثلاثي (3D)' },
                  { id: 'gyroscope', label: 'الجيروسكوب الدقيق' },
                  { id: 'magnetic', label: 'مغناطيسية + تسارع' },
                ] as const
              ).map((alg) => {
                const active = qiblaAlgorithm === alg.id;
                return (
                  <button
                    key={alg.id}
                    type="button"
                    onClick={() => setQiblaAlgorithm(alg.id)}
                    className={`py-2.5 px-1.5 rounded-xl border text-[11px] font-bold text-center transition-colors ${
                      active
                        ? 'border-emerald-600 bg-emerald-600/10 text-emerald-700 dark:text-emerald-400'
                        : 'border-black/10 opacity-75'
                    }`}
                  >
                    {alg.label}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}
      {muezzinPickerTarget !== null && (() => {
        const prayerLabels: { id: AdhanPrayerId | 'all'; label: string }[] = [
          { id: 'fajr', label: 'الفجر' },
          { id: 'dhuhr', label: 'الظهر' },
          { id: 'asr', label: 'العصر' },
          { id: 'maghrib', label: 'المغرب' },
          { id: 'isha', label: 'العشاء' },
          { id: 'all', label: 'تعميم الكل' },
        ];
        const q = muezzinSearchQuery.trim().toLowerCase();
        const filteredVoices = MUEZZINS.filter(
          (m) =>
            !q ||
            m.name.toLowerCase().includes(q) ||
            m.desc.toLowerCase().includes(q)
        );
        const currentSelectedId =
          muezzinPickerTarget === 'all'
            ? (Object.values(prefs.prayerMuezzinIds).every((v) => v === prefs.muezzinId)
                ? prefs.muezzinId
                : '')
            : prefs.prayerMuezzinIds[muezzinPickerTarget];
        const currentTargetVoice = findMuezzinById(currentSelectedId);
        const activeLabel =
          prayerLabels.find((p) => p.id === muezzinPickerTarget)?.label ?? 'الأذان';

        return (
          <div className="fixed inset-0 z-50 bg-black/50 flex items-end sm:items-center justify-center p-2">
            <div
              className={`w-full max-w-md rounded-2xl ${palette.surface} ${palette.text} border border-black/15 shadow-2xl flex flex-col max-h-[85vh] overflow-hidden`}
            >
              {/* رأس النافذة */}
              <div className="flex items-center justify-between gap-2 p-3.5 border-b border-black/10">
                <div className="min-w-0">
                  <div className="text-sm font-bold flex items-center gap-1.5">
                    <Volume2 className={`w-4 h-4 shrink-0 ${palette.accent}`} />
                    <span>معاينة واختيار صوت المؤذن</span>
                  </div>
                  <div className={`text-[10px] ${palette.muted}`}>
                    {muezzinPickerTarget === 'all'
                      ? 'استمع للأصوات ثم اضغط اختيار لتعميمه على جميع الصلوات'
                      : `التوقيت المحدد: صلاة ${activeLabel} — استمع للمعاينة قبل الاختيار`}
                  </div>
                </div>
                <button
                  type="button"
                  onClick={closeMuezzinPicker}
                  className="p-1.5 rounded-lg border border-black/10 hover:bg-black/5"
                  aria-label="إغلاق"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>

              {/* شريط التبديل بين مواقيت الصلاة */}
              <div className="px-3.5 pt-2.5 pb-2 border-b border-black/10 space-y-2">
                <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5">
                  {prayerLabels.map((item) => {
                    const active = muezzinPickerTarget === item.id;
                    return (
                      <button
                        key={item.id}
                        type="button"
                        onClick={() => setMuezzinPickerTarget(item.id)}
                        className={`shrink-0 px-2.5 py-1 rounded-lg text-[10px] font-bold transition-colors ${
                          active ? palette.chipActive : palette.chipIdle
                        }`}
                      >
                        {item.label}
                      </button>
                    );
                  })}
                </div>

                {/* بحث داخل أصوات المؤذنين */}
                <div className="relative">
                  <Search className={`w-3.5 h-3.5 absolute right-2.5 top-2.5 ${palette.muted}`} />
                  <input
                    type="text"
                    value={muezzinSearchQuery}
                    onChange={(e) => setMuezzinSearchQuery(e.target.value)}
                    placeholder="ابحث باسم المؤذن أو المدينة (مكة، القاهرة، العفاسي...)"
                    className="w-full pr-8 pl-2.5 py-1.5 text-[11px] rounded-lg border border-black/15 bg-transparent focus:outline-none focus:border-teal-600"
                  />
                </div>
              </div>

              {/* قائمة أصوات المؤذنين مع زر معاينة مستقل قبل الاختيار */}
              <div className="flex-1 overflow-y-auto p-3 space-y-2">
                {filteredVoices.length === 0 ? (
                  <div className={`text-center py-6 text-xs ${palette.muted}`}>
                    لا توجد أصوات مطابقة للبحث
                  </div>
                ) : (
                  filteredVoices.map((voice) => {
                    const isSelected = currentSelectedId === voice.id;
                    const isPreviewing = previewPlayingId === voice.id;
                    const dl = muezzinDownloadStates[voice.id];
                    const isOfflineReady =
                      voice.id === 'short_takbir' || dl?.phase === 'downloaded';
                    const isDownloading = dl?.phase === 'downloading';
                    const isFailed = dl?.phase === 'failed';
                    const sizeText = formatMuezzinSizeKb(dl?.sizeBytes);

                    return (
                      <div
                        key={voice.id}
                        className={`rounded-xl p-2.5 border transition-all flex items-center justify-between gap-2 ${
                          isPreviewing
                            ? 'border-rose-500/60 bg-rose-500/5'
                            : isSelected
                              ? 'border-teal-600 bg-teal-600/10'
                              : `${palette.card} border-black/10`
                        }`}
                      >
                        <div className="min-w-0 flex-1">
                          <div className="flex items-center gap-1.5 flex-wrap">
                            <span className="text-xs font-bold">{voice.name}</span>
                            {isSelected && (
                              <span className="inline-flex items-center gap-0.5 px-1.5 py-0.5 rounded bg-teal-600 text-white text-[9px] font-bold">
                                <Check className="w-2.5 h-2.5" />
                                <span>مختار</span>
                              </span>
                            )}
                            {isPreviewing && (
                              <span className="inline-flex items-center gap-1 px-1.5 py-0.5 rounded bg-rose-600 text-white text-[9px] font-bold">
                                <Volume2 className="w-2.5 h-2.5" />
                                <span>جاري المعاينة...</span>
                              </span>
                            )}
                          </div>
                          <div
                            className={`text-[10px] mt-0.5 ${
                              isDownloading
                                ? `${palette.accent} font-semibold`
                                : isOfflineReady
                                  ? 'text-emerald-600 dark:text-emerald-400 font-semibold'
                                  : isFailed
                                    ? 'text-rose-600 font-semibold'
                                    : palette.muted
                            }`}
                          >
                            {isDownloading
                              ? `جاري التحميل للحفظ بدون إنترنت (${dl?.progress ?? 0}%)...`
                              : isOfflineReady
                                ? `✓ محفوظ ويعمل بدون إنترنت${sizeText ? ` · ${sizeText}` : ''}`
                                : isFailed
                                  ? 'تعذر التحميل — اضغط تحميل لإعادة المحاولة'
                                  : voice.desc}
                          </div>
                        </div>

                        <div className="flex items-center gap-1.5 shrink-0">
                          {isDownloading ? (
                            <span className={`p-1.5 ${palette.accent}`}>
                              <Loader2 className="w-3.5 h-3.5 animate-spin" />
                            </span>
                          ) : !isOfflineReady ? (
                            <button
                              type="button"
                              onClick={() => triggerMuezzinDownload(voice.id, true)}
                              title="تحميل للتشغيل بدون إنترنت"
                              className={`p-1.5 rounded-lg border transition-colors ${
                                isFailed
                                  ? 'text-rose-600 border-rose-500/40'
                                  : 'border-black/15 hover:border-teal-600/50'
                              }`}
                            >
                              <CloudDownload className="w-3.5 h-3.5" />
                            </button>
                          ) : null}

                          <button
                            type="button"
                            onClick={() => togglePreviewAudio(voice.id)}
                            className={`px-2 py-1.5 rounded-lg border text-[10px] font-bold inline-flex items-center gap-1 transition-colors ${
                              isPreviewing
                                ? 'bg-rose-600 text-white border-rose-600'
                                : 'border-black/15 hover:border-teal-600/50'
                            }`}
                          >
                            {isPreviewing ? (
                              <>
                                <Square className="w-3 h-3" />
                                <span>إيقاف</span>
                              </>
                            ) : (
                              <>
                                <Play className="w-3 h-3" />
                                <span>معاينة</span>
                              </>
                            )}
                          </button>

                          <button
                            type="button"
                            onClick={() => selectMuezzinForTarget(voice.id, muezzinPickerTarget)}
                            className={`px-2.5 py-1.5 rounded-lg text-[10px] font-bold inline-flex items-center gap-1 transition-colors ${
                              isSelected
                                ? 'bg-teal-700 text-white'
                                : 'bg-emerald-600 hover:bg-emerald-700 text-white'
                            }`}
                          >
                            {isSelected ? (
                              <>
                                <Check className="w-3 h-3" />
                                <span>مُختار</span>
                              </>
                            ) : (
                              <span>{muezzinPickerTarget === 'all' ? 'تعميم' : 'اختيار'}</span>
                            )}
                          </button>
                        </div>
                      </div>
                    );
                  })
                )}
              </div>

              {/* تذييل النافذة */}
              <div className="p-3 border-t border-black/10 flex items-center justify-between gap-2">
                {muezzinPickerTarget !== 'all' ? (
                  <button
                    type="button"
                    onClick={() => selectMuezzinForTarget(currentTargetVoice.id, 'all')}
                    className="flex-1 py-2 px-3 rounded-xl border border-teal-700/40 text-teal-800 dark:text-teal-300 text-[11px] font-bold truncate"
                  >
                    تعميم ({currentTargetVoice.name}) على الكل
                  </button>
                ) : (
                  <div className={`text-[10px] ${palette.muted} flex-1`}>
                    اختر أي صوت لتطبيقه على الصلوات الخمس
                  </div>
                )}
                <button
                  type="button"
                  onClick={closeMuezzinPicker}
                  className="px-4 py-2 rounded-xl bg-teal-700 text-white text-xs font-bold"
                >
                  تم
                </button>
              </div>
            </div>
          </div>
        );
      })()}
    </div>
  );
}
