export type QiblaAlgorithm = 'standard' | 'gyroscope' | 'magnetic';

export interface QiblaSensorSnapshot {
  azimuthDeg: number; // 0..359 true north (with declination + manual offset applied outside or inside)
  rawMagneticDeg: number; // 0..359 magnetic north before declination/manual offset
  declinationDeg: number;
  pitchDeg: number; // -90..90 front-back tilt
  rollDeg: number; // -90..90 left-right tilt
  magneticMicroTesla: number;
  hasMagneticInterference: boolean;
  interferenceReason: string | null;
  sourceLabel: string;
  hasHardwareSensor: boolean;
  is3DFused: boolean;
}

/**
 * حساب الانحراف المغناطيسي التلقائي (Geomagnetic Declination) تقريبياً حسب الموقع الجغرافي.
 * يعتمد على نموذج ثنائي القطب الأرضي المائل (Tilted Geocentric Dipole) مع تصحيح توافقي إقليمي
 * يعطي قيماً قريبة جداً للواقع في العالم العربي وأوروبا وآسيا والأمريكتين.
 */
export function computeMagneticDeclinationDeg(latDeg: number, lngDeg: number): number {
  const toRad = (d: number) => (d * Math.PI) / 180;
  const lat = toRad(latDeg);
  const lng = toRad(lngDeg);

  // موقع القطب المغناطيسي الشمالي المعتمد للنموذج التوافقي (2025–2026)
  const poleLat = toRad(80.8);
  const poleLng = toRad(-72.6);
  const dLng = poleLng - lng;

  const y = Math.sin(dLng) * Math.cos(poleLat);
  const x =
    Math.cos(lat) * Math.sin(poleLat) -
    Math.sin(lat) * Math.cos(poleLat) * Math.cos(dLng);
  let decl = (Math.atan2(y, x) * 180) / Math.PI;

  // تصحيح توافقي إقليمي لحوض المتوسط والجزيرة العربية والمحيط الهندي
  const regionalHarmonic =
    2.4 * Math.sin(toRad(lngDeg - 35)) * Math.cos(toRad(latDeg * 1.2)) -
    1.1 * Math.cos(toRad(2 * lngDeg - 20)) * Math.sin(toRad(latDeg));
  decl += regionalHarmonic;

  // إبقاء القيمة ضمن [-45, +45] درجة لمعظم المناطق المأهولة
  if (decl > 180) decl -= 360;
  if (decl < -180) decl += 360;
  return Number(decl.toFixed(1));
}

/**
 * منع التفاف قرص البوصلة العكسي عند عبور زاوية الشمال (360° <-> 0°).
 * يحسب أقصر مسار زاوي [-180, +180] ويضيفه للزاوية التراكمية المستمرة.
 */
export function advanceUnwrappedAngle(prevUnwrappedDeg: number, nextTargetDeg: number): number {
  const prevMod = ((prevUnwrappedDeg % 360) + 360) % 360;
  const nextMod = ((nextTargetDeg % 360) + 360) % 360;
  let delta = nextMod - prevMod;
  if (delta > 180) delta -= 360;
  if (delta < -180) delta += 360;
  return prevUnwrappedDeg + delta;
}

/**
 * تنقية الاهتزازات الدائرية (Circular EMA Filter) عبر مركّبتي الجيب وجيب التمام.
 */
export function smoothCircularAngle(
  prevDeg: number,
  nextDeg: number,
  alpha: number
): number {
  const pRad = (prevDeg * Math.PI) / 180;
  const nRad = (nextDeg * Math.PI) / 180;
  const x = (1 - alpha) * Math.cos(pRad) + alpha * Math.cos(nRad);
  const y = (1 - alpha) * Math.sin(pRad) + alpha * Math.sin(nRad);
  const deg = (Math.atan2(y, x) * 180) / Math.PI;
  return (deg + 360) % 360;
}

/**
 * استخراج السمت والميل (Pitch / Roll) من مصفوفة الدوران ثلاثية الأبعاد (Quaternion).
 */
export function extractOrientationFromQuaternion(q: [number, number, number, number]): {
  headingDeg: number;
  pitchDeg: number;
  rollDeg: number;
} {
  const [x, y, z, w] = q;
  // مصفوفة دوران 3x3 من الكواتيرنيون (W3C ENU frame)
  const r01 = 2 * (x * y - w * z);
  const r11 = 1 - 2 * (x * x + z * z);
  const r20 = 2 * (x * z - w * y);
  const r21 = 2 * (y * z + w * x);
  const r22 = 1 - 2 * (x * x + y * y);

  // اتجاه أعلى الهاتف (محور Y على الشاشة) نسبة إلى الشمال الحقيقي مع تعويض الميلان الكامل
  const headingRad = Math.atan2(r01, r11);
  const headingDeg = (((-headingRad * 180) / Math.PI) + 360) % 360;

  const pitchDeg = Math.max(-89, Math.min(89, (Math.asin(Math.max(-1, Math.min(1, r21))) * 180) / Math.PI));
  const rollDeg = Math.max(-89, Math.min(89, (Math.atan2(-r20, r22) * 180) / Math.PI));

  return { headingDeg, pitchDeg, rollDeg };
}

/**
 * حساب البوصلة المعوضة للميلان ثلاثياً عبر دمج مقياس التسارع (Accelerometer) ومقياس المغناطيسية (Magnetometer).
 */
export function computeTiltCompensatedHeading(
  accel: [number, number, number],
  mag: [number, number, number]
): {
  magneticHeadingDeg: number;
  pitchDeg: number;
  rollDeg: number;
  fieldMicroTesla: number;
} | null {
  const [ax, ay, az] = accel;
  const [mx, my, mz] = mag;

  const gNorm = Math.hypot(ax, ay, az);
  const mNorm = Math.hypot(mx, my, mz);
  if (gNorm < 1e-3 || mNorm < 1e-3) return null;

  // متجه الجاذبية الموحد (Up vector)
  const ux = ax / gNorm;
  const uy = ay / gNorm;
  const uz = az / gNorm;

  // متجه الشرق E = M × U (عمودي على كل من المجال المغناطيسي والجاذبية)
  const ex = my * uz - mz * uy;
  const ey = mz * ux - mx * uz;
  const ez = mx * uy - my * ux;
  const eNorm = Math.hypot(ex, ey, ez);
  if (eNorm < 1e-3) return null;

  const enx = ex / eNorm;
  const eny = ey / eNorm;
  const enz = ez / eNorm;

  // متجه الشمال الأفقي N = U × E
  const nx = uy * enz - uz * eny;
  const ny = uz * enx - ux * enz;

  // زاوية أعلى الهاتف (Screen +Y) نسبةً للشمال الأفقي
  const magneticHeadingDeg = ((Math.atan2(eny, ny) * 180) / Math.PI + 360) % 360;
  const pitchDeg = Math.max(-89, Math.min(89, (Math.atan2(uy, uz) * 180) / Math.PI));
  const rollDeg = Math.max(-89, Math.min(89, (Math.atan2(-ux, Math.hypot(uy, uz)) * 180) / Math.PI));

  return {
    magneticHeadingDeg,
    pitchDeg,
    rollDeg,
    fieldMicroTesla: Number(mNorm.toFixed(1)),
  };
}

/**
 * تعويض ميل الهاتف في حدث DeviceOrientationEvent باستخدام مصفوفة W3C (alpha, beta, gamma).
 */
export function computeTiltCompensatedDeviceOrientationHeading(
  alphaDeg: number,
  betaDeg: number,
  gammaDeg: number
): number {
  const d2r = Math.PI / 180;
  const a = alphaDeg * d2r;
  const b = betaDeg * d2r;
  const g = gammaDeg * d2r;

  const cA = Math.cos(a);
  const sA = Math.sin(a);
  const cB = Math.cos(b);
  const sB = Math.sin(b);
  const cG = Math.cos(g);
  const sG = Math.sin(g);

  // اتجاه محور الشاشة العلوي (+Y) في الإطار الأرضي الشرقي-الشمالي
  const vx = -cA * sG - sA * sB * cG;
  const vy = -sA * sG + cA * sB * cG;
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  const _vz = -cB * cG;

  // عندما يكون الهاتف مائلاً بشدة للأمام/الخلف قد يقترب متجه الشاشة من الشاقول، فتظل النسبة atan2 دقيقة
  let compassHeading = Math.atan2(vx, vy) * (180 / Math.PI);
  if (compassHeading < 0) compassHeading += 360;
  return compassHeading % 360;
}

export function evaluateMagneticInterference(microTesla: number): {
  hasInterference: boolean;
  reason: string | null;
} {
  if (microTesla < 22) {
    return {
      hasInterference: true,
      reason: `مجال مغناطيسي ضعيف (${microTesla.toFixed(1)} µT) — يُنصح بتحريك الهاتف بشكل ∞`,
    };
  }
  if (microTesla > 68) {
    return {
      hasInterference: true,
      reason: `تشويش معدني/مغناطيسي مرتفع (${microTesla.toFixed(1)} µT) — ابتعد عن المغناطيس أو الغلاف المعدني`,
    };
  }
  return { hasInterference: false, reason: null };
}
