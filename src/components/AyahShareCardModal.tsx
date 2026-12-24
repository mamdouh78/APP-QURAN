import { useEffect, useMemo, useRef, useState } from 'react';
import { Check, Copy, Download, Share2, X } from 'lucide-react';

export interface ShareableAyahData {
  textUthmani: string;
  surahLabel: string;
  reflection?: string;
}

type CardThemeId = 'emerald' | 'gold' | 'night';

interface CardThemePalette {
  id: CardThemeId;
  label: string;
  bgStart: string;
  bgEnd: string;
  borderOuter: string;
  borderInner: string;
  accent: string;
  textMain: string;
  textSub: string;
  hashtagBg: string;
  hashtagText: string;
}

const CARD_THEMES: CardThemePalette[] = [
  {
    id: 'emerald',
    label: 'زمردي ملكي',
    bgStart: '#063B32',
    bgEnd: '#031E1A',
    borderOuter: '#D8B25C',
    borderInner: 'rgba(216,178,92,0.45)',
    accent: '#F2CF7E',
    textMain: '#FAF6EC',
    textSub: '#CDE8E1',
    hashtagBg: 'rgba(216,178,92,0.18)',
    hashtagText: '#FDE68A',
  },
  {
    id: 'gold',
    label: 'رقّ ذهبي دافئ',
    bgStart: '#FAF2DF',
    bgEnd: '#EFE0BE',
    borderOuter: '#A77B25',
    borderInner: 'rgba(167,123,37,0.42)',
    accent: '#0A4E42',
    textMain: '#1E241F',
    textSub: '#5A4A2D',
    hashtagBg: 'rgba(10,78,66,0.10)',
    hashtagText: '#0A4E42',
  },
  {
    id: 'night',
    label: 'ليلي هادئ',
    bgStart: '#0E1726',
    bgEnd: '#070C15',
    borderOuter: '#C9A243',
    borderInner: 'rgba(201,162,67,0.40)',
    accent: '#E7C873',
    textMain: '#F8FAFC',
    textSub: '#CBD5E1',
    hashtagBg: 'rgba(201,162,67,0.16)',
    hashtagText: '#FDE68A',
  },
];

const APP_HASHTAG = '#رفيق_القرآن';

function wrapArabicText(
  ctx: CanvasRenderingContext2D,
  text: string,
  maxWidth: number
): string[] {
  const words = text.trim().split(/\s+/).filter(Boolean);
  if (words.length === 0) return [];
  const lines: string[] = [];
  let current = words[0];
  for (let i = 1; i < words.length; i++) {
    const candidate = `${current} ${words[i]}`;
    if (ctx.measureText(candidate).width <= maxWidth) {
      current = candidate;
    } else {
      lines.push(current);
      current = words[i];
    }
  }
  lines.push(current);
  return lines;
}

function drawRoundedRectPath(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  r: number
) {
  ctx.beginPath();
  ctx.moveTo(x + r, y);
  ctx.lineTo(x + w - r, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + r);
  ctx.lineTo(x + w, y + h - r);
  ctx.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
  ctx.lineTo(x + r, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - r);
  ctx.lineTo(x, y + r);
  ctx.quadraticCurveTo(x, y, x + r, y);
  ctx.closePath();
}

function drawIslamicDiamond(
  ctx: CanvasRenderingContext2D,
  cx: number,
  cy: number,
  size: number,
  color: string
) {
  ctx.save();
  ctx.translate(cx, cy);
  ctx.rotate(Math.PI / 4);
  ctx.fillStyle = color;
  ctx.fillRect(-size / 2, -size / 2, size, size);
  ctx.restore();
}

interface AyahShareCardModalProps {
  ayah: ShareableAyahData;
  onClose: () => void;
}

export function AyahShareCardModal({ ayah, onClose }: AyahShareCardModalProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [selectedThemeId, setSelectedThemeId] = useState<CardThemeId>('emerald');
  const [includeReflection, setIncludeReflection] = useState<boolean>(
    Boolean(ayah.reflection)
  );
  const [copied, setCopied] = useState(false);
  const [shareHint, setShareHint] = useState<string | null>(null);

  const theme = useMemo(
    () => CARD_THEMES.find((t) => t.id === selectedThemeId) ?? CARD_THEMES[0],
    [selectedThemeId]
  );

  const formattedTextWithHashtag = useMemo(() => {
    const parts = [`﴿${ayah.textUthmani}﴾`, `— ${ayah.surahLabel}`];
    if (includeReflection && ayah.reflection) {
      parts.push('', ayah.reflection);
    }
    parts.push('', APP_HASHTAG);
    return parts.join('\n');
  }, [ayah, includeReflection]);

  useEffect(() => {
    let cancelled = false;
    const render = async () => {
      try {
        if (document.fonts && document.fonts.ready) {
          await document.fonts.ready;
        }
      } catch {
        // ignore font loading failures
      }
      if (cancelled) return;
      const canvas = canvasRef.current;
      if (!canvas) return;
      const ctx = canvas.getContext('2d');
      if (!ctx) return;

      const W = 1080;
      const H = 1350;
      canvas.width = W;
      canvas.height = H;

      // Background gradient
      const bgGrad = ctx.createLinearGradient(0, 0, W * 0.2, H);
      bgGrad.addColorStop(0, theme.bgStart);
      bgGrad.addColorStop(1, theme.bgEnd);
      ctx.fillStyle = bgGrad;
      ctx.fillRect(0, 0, W, H);

      // Soft radial glow center
      const glow = ctx.createRadialGradient(W / 2, H * 0.45, 60, W / 2, H * 0.45, 560);
      glow.addColorStop(0, 'rgba(216,178,92,0.14)');
      glow.addColorStop(1, 'rgba(216,178,92,0)');
      ctx.fillStyle = glow;
      ctx.fillRect(0, 0, W, H);

      // Subtle Islamic geometric watermark rings & rotated squares
      ctx.save();
      ctx.strokeStyle = theme.borderInner;
      ctx.lineWidth = 2;
      ctx.globalAlpha = 0.22;
      ctx.beginPath();
      ctx.arc(W / 2, H * 0.46, 320, 0, Math.PI * 2);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(W / 2, H * 0.46, 400, 0, Math.PI * 2);
      ctx.stroke();
      for (const deg of [0, 45]) {
        ctx.save();
        ctx.translate(W / 2, H * 0.46);
        ctx.rotate((deg * Math.PI) / 180);
        ctx.strokeRect(-260, -260, 520, 520);
        ctx.restore();
      }
      ctx.restore();

      // Double ornamental frame
      ctx.strokeStyle = theme.borderOuter;
      ctx.lineWidth = 6;
      drawRoundedRectPath(ctx, 48, 48, W - 96, H - 96, 44);
      ctx.stroke();

      ctx.strokeStyle = theme.borderInner;
      ctx.lineWidth = 2.5;
      drawRoundedRectPath(ctx, 70, 70, W - 140, H - 140, 34);
      ctx.stroke();

      // Corner diamond ornaments
      drawIslamicDiamond(ctx, 70, 70, 18, theme.borderOuter);
      drawIslamicDiamond(ctx, W - 70, 70, 18, theme.borderOuter);
      drawIslamicDiamond(ctx, 70, H - 70, 18, theme.borderOuter);
      drawIslamicDiamond(ctx, W - 70, H - 70, 18, theme.borderOuter);

      // Top brand title
      ctx.direction = 'rtl';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillStyle = theme.accent;
      ctx.font = 'bold 58px "Aref Ruqaa", "Amiri", serif';
      ctx.fillText('رفيق القرآن', W / 2, 168);

      // Divider under brand
      ctx.strokeStyle = theme.borderOuter;
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(W / 2 - 140, 222);
      ctx.lineTo(W / 2 - 22, 222);
      ctx.moveTo(W / 2 + 22, 222);
      ctx.lineTo(W / 2 + 140, 222);
      ctx.stroke();
      drawIslamicDiamond(ctx, W / 2, 222, 14, theme.borderOuter);

      // Dynamic Ayah font size based on length
      const cleanedAyah = ayah.textUthmani.replace(/[﴿﴾]/g, '').trim();
      const ayahFull = `﴿ ${cleanedAyah} ﴾`;
      let ayahFontSize = 62;
      if (cleanedAyah.length > 180) ayahFontSize = 44;
      else if (cleanedAyah.length > 120) ayahFontSize = 50;
      else if (cleanedAyah.length > 75) ayahFontSize = 56;

      ctx.font = `bold ${ayahFontSize}px "Amiri Quran", "Amiri", "Scheherazade New", serif`;
      const maxTextWidth = W - 210;
      const ayahLines = wrapArabicText(ctx, ayahFull, maxTextWidth);
      const ayahLineHeight = ayahFontSize * 1.72;

      const showRefl = includeReflection && Boolean(ayah.reflection);
      let reflLines: string[] = [];
      if (showRefl && ayah.reflection) {
        ctx.font = '500 32px "Cairo", "Tajawal", sans-serif';
        reflLines = wrapArabicText(ctx, ayah.reflection, maxTextWidth - 20).slice(0, 3);
      }

      const reflBlockH = reflLines.length > 0 ? 48 + reflLines.length * 48 : 0;
      const contentH = ayahLines.length * ayahLineHeight + 90 + reflBlockH;
      let cursorY = Math.max(300, (H - 220 - contentH) / 2 + 120);

      // Draw Ayah lines
      ctx.fillStyle = theme.textMain;
      ctx.font = `bold ${ayahFontSize}px "Amiri Quran", "Amiri", "Scheherazade New", serif`;
      for (const line of ayahLines) {
        ctx.fillText(line, W / 2, cursorY);
        cursorY += ayahLineHeight;
      }

      // Surah & ayah reference pill
      cursorY += 18;
      ctx.font = 'bold 34px "Cairo", "Tajawal", sans-serif';
      const refText = ayah.surahLabel;
      const refWidth = Math.max(260, ctx.measureText(refText).width + 68);
      ctx.fillStyle = theme.hashtagBg;
      drawRoundedRectPath(ctx, W / 2 - refWidth / 2, cursorY - 28, refWidth, 56, 28);
      ctx.fill();
      ctx.strokeStyle = theme.borderInner;
      ctx.lineWidth = 2;
      ctx.stroke();
      ctx.fillStyle = theme.accent;
      ctx.fillText(refText, W / 2, cursorY + 1);

      // Optional reflection
      if (reflLines.length > 0) {
        cursorY += 86;
        ctx.fillStyle = theme.textSub;
        ctx.font = '500 31px "Cairo", "Tajawal", sans-serif';
        for (const rLine of reflLines) {
          ctx.fillText(rLine, W / 2, cursorY);
          cursorY += 48;
        }
      }

      // Footer divider + App Hashtag pill
      const footerY = H - 150;
      ctx.strokeStyle = theme.borderInner;
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(180, footerY - 56);
      ctx.lineTo(W - 180, footerY - 56);
      ctx.stroke();

      ctx.font = 'bold 34px "Cairo", "Tajawal", sans-serif';
      const hashW = Math.max(280, ctx.measureText(APP_HASHTAG).width + 72);
      ctx.fillStyle = theme.hashtagBg;
      drawRoundedRectPath(ctx, W / 2 - hashW / 2, footerY - 28, hashW, 56, 28);
      ctx.fill();
      ctx.strokeStyle = theme.borderOuter;
      ctx.lineWidth = 2;
      ctx.stroke();
      ctx.fillStyle = theme.hashtagText;
      ctx.fillText(APP_HASHTAG, W / 2, footerY + 2);

      ctx.fillStyle = theme.textSub;
      ctx.globalAlpha = 0.85;
      ctx.font = '600 22px "Cairo", "Tajawal", sans-serif';
      ctx.fillText('تطبيق رفيق القرآن الكريم', W / 2, H - 96);
      ctx.globalAlpha = 1;
    };

    void render();
    return () => {
      cancelled = true;
    };
  }, [ayah, includeReflection, theme]);

  const handleDownloadPng = () => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const url = canvas.toDataURL('image/png');
    const a = document.createElement('a');
    a.href = url;
    a.download = 'rafiq-quran-ayah.png';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setShareHint('تم حفظ الصورة بالهاشتاج #رفيق_القرآن');
    window.setTimeout(() => setShareHint(null), 2600);
  };

  const handleCopyText = async () => {
    try {
      await navigator.clipboard.writeText(formattedTextWithHashtag);
    } catch {
      const ta = document.createElement('textarea');
      ta.value = formattedTextWithHashtag;
      ta.style.position = 'fixed';
      ta.style.opacity = '0';
      document.body.appendChild(ta);
      ta.select();
      document.execCommand('copy');
      document.body.removeChild(ta);
    }
    setCopied(true);
    window.setTimeout(() => setCopied(false), 2000);
  };

  const handleShare = async () => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    if (navigator.share && canvas.toBlob) {
      canvas.toBlob(async (blob) => {
        if (!blob) {
          handleDownloadPng();
          return;
        }
        try {
          const file = new File([blob], 'rafiq-quran-ayah.png', {
            type: 'image/png',
          });
          if (navigator.canShare && navigator.canShare({ files: [file] })) {
            await navigator.share({
              files: [file],
              text: formattedTextWithHashtag,
            });
            return;
          }
          await navigator.share({ text: formattedTextWithHashtag });
        } catch {
          handleDownloadPng();
        }
      }, 'image/png');
    } else {
      handleDownloadPng();
    }
  };

  return (
    <div
      onClick={onClose}
      dir="rtl"
      className="fixed inset-0 z-[70] bg-black/70 backdrop-blur-sm flex items-center justify-center p-3"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="w-full max-w-[380px] max-h-[92vh] overflow-y-auto rounded-3xl bg-[#0B221D] border border-[#D8B25C]/50 text-[#FAF6EC] shadow-2xl p-4 space-y-3"
      >
        <div className="flex items-center justify-between gap-2">
          <div>
            <h3 className="text-sm font-bold text-[#FDE68A]">
              بطاقة مشاركة الآية الكريمة
            </h3>
            <p className="text-[10px] text-[#C8DED9]">
              تتضمن هاشتاج {APP_HASHTAG} أسفل البطاقة تلقائياً
            </p>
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

        {/* Live high-res canvas preview */}
        <div className="rounded-2xl overflow-hidden border border-[#D8B25C]/40 shadow-lg bg-[#031E1A]">
          <canvas
            ref={canvasRef}
            className="w-full h-auto block"
          />
        </div>

        {/* Theme switcher */}
        <div className="grid grid-cols-3 gap-1.5">
          {CARD_THEMES.map((t) => {
            const active = t.id === selectedThemeId;
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => setSelectedThemeId(t.id)}
                className={`py-2 px-2 rounded-xl text-[11px] font-bold border transition-colors ${
                  active
                    ? 'bg-[#D8B25C] text-[#04241E] border-transparent'
                    : 'bg-white/5 text-[#FAF6EC] border-white/15 hover:bg-white/10'
                }`}
              >
                {t.label}
              </button>
            );
          })}
        </div>

        {ayah.reflection && (
          <label className="flex items-center justify-between gap-2 text-xs bg-white/5 rounded-xl px-3 py-2 cursor-pointer">
            <span>تضمين خاطرة التدبر أسفل الآية</span>
            <input
              type="checkbox"
              checked={includeReflection}
              onChange={(e) => setIncludeReflection(e.target.checked)}
              className="w-4 h-4 accent-[#D8B25C]"
            />
          </label>
        )}

        {shareHint && (
          <div className="text-[11px] font-bold text-center text-emerald-300 bg-emerald-950/70 border border-emerald-500/40 rounded-xl py-1.5">
            {shareHint}
          </div>
        )}

        {/* Actions */}
        <div className="grid grid-cols-3 gap-2 pt-0.5">
          <button
            type="button"
            onClick={handleShare}
            className="py-2.5 rounded-xl bg-[#D8B25C] hover:bg-[#E5C16E] text-[#04241E] text-[11px] font-extrabold inline-flex items-center justify-center gap-1"
          >
            <Share2 className="w-3.5 h-3.5" />
            <span>مشاركة</span>
          </button>
          <button
            type="button"
            onClick={handleDownloadPng}
            className="py-2.5 rounded-xl bg-[#0D594B] hover:bg-[#106B5A] text-white text-[11px] font-bold inline-flex items-center justify-center gap-1"
          >
            <Download className="w-3.5 h-3.5" />
            <span>حفظ PNG</span>
          </button>
          <button
            type="button"
            onClick={handleCopyText}
            className="py-2.5 rounded-xl bg-white/10 hover:bg-white/15 text-[#FAF6EC] text-[11px] font-bold inline-flex items-center justify-center gap-1"
          >
            {copied ? (
              <>
                <Check className="w-3.5 h-3.5 text-emerald-300" />
                <span>تم النسخ</span>
              </>
            ) : (
              <>
                <Copy className="w-3.5 h-3.5" />
                <span>نسخ النص</span>
              </>
            )}
          </button>
        </div>
      </div>
    </div>
  );
}
