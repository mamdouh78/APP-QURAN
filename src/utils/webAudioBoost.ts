type BoostProfile = 'reciter' | 'adhan';

interface BoostedAudioEntry {
  gainNode: GainNode;
  profile: BoostProfile;
}

let sharedAudioCtx: AudioContext | null = null;
const attachedElements = new WeakMap<HTMLAudioElement, BoostedAudioEntry>();

export function isDesktopElectron(): boolean {
  if (typeof window === 'undefined') return false;
  const w = window as unknown as { rafiqDesktop?: { isElectron?: boolean } };
  return Boolean(w.rafiqDesktop?.isElectron) || navigator.userAgent.includes('Electron');
}

function isSameOriginOrBlob(url: string): boolean {
  if (!url) return false;
  if (url.startsWith('blob:') || url.startsWith('/') || url.startsWith('./')) return true;
  if (typeof window !== 'undefined' && url.startsWith(window.location.origin)) return true;
  return false;
}

/**
 * تهيئة عنصر الصوت قبل تعيين src ليقبل تكبير الصوت عبر Web Audio API
 * في نسخة الكمبيوتر (.exe) أو الروابط المحلية.
 */
export function prepareAudioForLoudPlayback(
  audio: HTMLAudioElement,
  nextSrc: string,
  profile: BoostProfile
): void {
  audio.volume = 1.0;

  const canAttachWebAudio = isDesktopElectron() || isSameOriginOrBlob(nextSrc);
  if (!canAttachWebAudio) {
    return;
  }

  if (isDesktopElectron() && !isSameOriginOrBlob(nextSrc)) {
    audio.crossOrigin = 'anonymous';
  } else {
    audio.removeAttribute('crossorigin');
  }

  try {
    const existing = attachedElements.get(audio);
    const targetGain = profile === 'adhan' ? 1.25 : 1.15;

    if (existing) {
      existing.profile = profile;
      existing.gainNode.gain.value = targetGain;
      if (sharedAudioCtx?.state === 'suspended') {
        void sharedAudioCtx.resume().catch(() => undefined);
      }
      return;
    }

    const AudioCtx =
      window.AudioContext ||
      (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return;

    const ctx = sharedAudioCtx ?? new AudioCtx();
    sharedAudioCtx = ctx;
    if (ctx.state === 'suspended') {
      void ctx.resume().catch(() => undefined);
    }

    const source = ctx.createMediaElementSource(audio);

    // تنقية الترددات المنخفضة جداً والهمهمة مع تنعيم الخروشة الرقمية في التسجيلات المضغوطة
    const highpass = ctx.createBiquadFilter();
    highpass.type = 'highpass';
    highpass.frequency.value = 75;
    highpass.Q.value = 0.7;

    const lowpass = ctx.createBiquadFilter();
    lowpass.type = 'lowpass';
    lowpass.frequency.value = profile === 'adhan' ? 11500 : 14500;
    lowpass.Q.value = 0.7;

    const gainNode = ctx.createGain();
    gainNode.gain.value = targetGain;

    // محدّد قمم حقيقي لمنع أي تشويش أو تكسير في الصوت فوق -1.5 dBFS
    const limiter = ctx.createDynamicsCompressor();
    limiter.threshold.value = -1.5;
    limiter.knee.value = 0;
    limiter.ratio.value = 20;
    limiter.attack.value = 0.003;
    limiter.release.value = 0.18;

    source.connect(highpass);
    highpass.connect(lowpass);
    lowpass.connect(gainNode);
    gainNode.connect(limiter);
    limiter.connect(ctx.destination);

    attachedElements.set(audio, { gainNode, profile });
  } catch {
    // إذا تعذر Web Audio لسبب ما يبقى عنصر الصوت يعمل بالمستوى الطبيعي النقي
  }
}
