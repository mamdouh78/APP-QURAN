import mushafImg from '../assets/images/icon_mushaf_realistic_1797487544784.jpg';
import recitationImg from '../assets/images/icon_recitation_realistic_1797487545569.jpg';
import prayerImg from '../assets/images/icon_prayer_realistic_1797487545714.jpg';
import adhkarImg from '../assets/images/icon_adhkar_realistic_1797487545907.jpg';
import radioImg from '../assets/images/icon_radio_realistic_1797487545456.jpg';
import booksImg from '../assets/images/icon_books_realistic_1797487545996.jpg';

export type HomeSectionId =
  | 'mushaf'
  | 'recitation'
  | 'prayer'
  | 'adhkar'
  | 'radio'
  | 'books'
  | 'mutashabihat'
  | 'asma'
  | 'calendar'
  | 'stats'
  | 'reminder'
  | 'settings';

const REALISTIC_SECTION_IMAGES: Partial<Record<HomeSectionId, string>> = {
  mushaf: mushafImg,
  recitation: recitationImg,
  prayer: prayerImg,
  adhkar: adhkarImg,
  radio: radioImg,
  books: booksImg,
};

export function SectionArtwork({ id, className = 'w-[52px] h-[52px]' }: { id: HomeSectionId; className?: string }) {
  const realisticSrc = REALISTIC_SECTION_IMAGES[id];
  if (realisticSrc) {
    return (
      <img
        src={realisticSrc}
        alt=""
        width={52}
        height={52}
        decoding="async"
        loading="lazy"
        referrerPolicy="no-referrer"
        className={`${className} object-cover select-none`}
        draggable={false}
      />
    );
  }

  switch (id) {
    case 'mutashabihat':
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <defs>
            <radialGradient id="studioCreamMut" cx="50%" cy="38%" r="65%">
              <stop offset="0%" stopColor="#FAF2DC" />
              <stop offset="100%" stopColor="#DFCCA4" />
            </radialGradient>
            <linearGradient id="pageLeft3d" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#FFFDF5" />
              <stop offset="100%" stopColor="#EBDCBA" />
            </linearGradient>
            <linearGradient id="emeraldMetalMut" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#1A826E" />
              <stop offset="100%" stopColor="#074439" />
            </linearGradient>
            <linearGradient id="gold3dMut" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#FCE08B" />
              <stop offset="100%" stopColor="#AE7C1A" />
            </linearGradient>
          </defs>
          <rect width="48" height="48" fill="url(#studioCreamMut)" />
          {/* ظل خفيف */}
          <ellipse cx="24" cy="39" rx="16" ry="3.2" fill="#5A431E" fillOpacity="0.18" />
          {/* بطاقة يسرى ويمنى بتأثير ثلاثي الأبعاد */}
          <rect x="6.5" y="13" width="15.5" height="22" rx="2.2" fill="#063F34" />
          <rect x="6.5" y="12" width="15.5" height="21.5" rx="2.2" fill="url(#pageLeft3d)" stroke="#0B5D4E" strokeWidth="1.2" />
          <rect x="26" y="13" width="15.5" height="22" rx="2.2" fill="#063F34" />
          <rect x="26" y="12" width="15.5" height="21.5" rx="2.2" fill="url(#pageLeft3d)" stroke="#0B5D4E" strokeWidth="1.2" />
          <path d="M10 17.5 H18.5 M29.5 17.5 H38 M10 27.5 H18.5 M29.5 27.5 H38" stroke="#C59328" strokeWidth="2" strokeLinecap="round" />
          <path d="M10 22.5 H18.5 M29.5 22.5 H38" stroke="#0B5D4E" strokeWidth="1.5" strokeLinecap="round" />
          {/* ميدالية الربط الوسطى */}
          <circle cx="24" cy="23.8" r="6" fill="#06382E" fillOpacity="0.25" />
          <circle cx="24" cy="23" r="5.6" fill="url(#emeraldMetalMut)" stroke="url(#gold3dMut)" strokeWidth="1.2" />
          <path d="M21.4 21.8 H26.6 M25 20.3 L26.6 21.8 L25 23.3 M26.6 24.4 H21.4 M23 22.9 L21.4 24.4 L23 25.9" stroke="#FCE08B" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" fill="none" />
        </svg>
      );
    case 'asma':
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <defs>
            <radialGradient id="studioCreamAsma" cx="50%" cy="38%" r="65%">
              <stop offset="0%" stopColor="#FAF2DC" />
              <stop offset="100%" stopColor="#E1CEAA" />
            </radialGradient>
            <linearGradient id="goldRing3d" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#FFE8A3" />
              <stop offset="50%" stopColor="#D4A438" />
              <stop offset="100%" stopColor="#8F6111" />
            </linearGradient>
            <radialGradient id="rubyGem3d" cx="38%" cy="34%" r="65%">
              <stop offset="0%" stopColor="#F16A78" />
              <stop offset="55%" stopColor="#BD2639" />
              <stop offset="100%" stopColor="#6D0F1C" />
            </radialGradient>
          </defs>
          <rect width="48" height="48" fill="url(#studioCreamAsma)" />
          <ellipse cx="24" cy="39.5" rx="13" ry="2.8" fill="#5A431E" fillOpacity="0.18" />
          <circle cx="24" cy="24" r="16.5" fill="#FFFDF7" fillOpacity="0.45" stroke="url(#goldRing3d)" strokeWidth="2.4" />
          <circle cx="24" cy="24" r="13.5" fill="none" stroke="#B68522" strokeOpacity="0.35" strokeWidth="0.9" />
          <path d="M24 36 C24 36 12.2 28.5 12.2 20 C12.2 16.1 15.2 13.4 18.7 13.4 C21.2 13.4 23.1 14.8 24 16.9 C24.9 14.8 26.8 13.4 29.3 13.4 C32.8 13.4 35.8 16.1 35.8 20 C35.8 28.5 24 36 24 36 Z" fill="#5E0B15" transform="translate(0 1)" />
          <path d="M24 35.2 C24 35.2 12.2 27.7 12.2 19.2 C12.2 15.3 15.2 12.6 18.7 12.6 C21.2 12.6 23.1 14 24 16.1 C24.9 14 26.8 12.6 29.3 12.6 C32.8 12.6 35.8 15.3 35.8 19.2 C35.8 27.7 24 35.2 24 35.2 Z" fill="url(#rubyGem3d)" />
          {/* لمعة زجاجية ثلاثية الأبعاد */}
          <ellipse cx="18.2" cy="18.2" rx="2.6" ry="1.5" transform="rotate(-28 18.2 18.2)" fill="#FFFFFF" fillOpacity="0.6" />
        </svg>
      );
    case 'calendar':
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <defs>
            <radialGradient id="studioCreamCal" cx="50%" cy="38%" r="65%">
              <stop offset="0%" stopColor="#FAF2DC" />
              <stop offset="100%" stopColor="#DFCCA4" />
            </radialGradient>
            <linearGradient id="calHeader3d" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#17826E" />
              <stop offset="100%" stopColor="#074338" />
            </linearGradient>
            <linearGradient id="calPaper3d" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#FFFFFF" />
              <stop offset="100%" stopColor="#EDE2C8" />
            </linearGradient>
            <linearGradient id="calGold3d" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#FCE08B" />
              <stop offset="100%" stopColor="#A67414" />
            </linearGradient>
          </defs>
          <rect width="48" height="48" fill="url(#studioCreamCal)" />
          <ellipse cx="24" cy="40.2" rx="15" ry="2.8" fill="#5A431E" fillOpacity="0.2" />
          <rect x="8.5" y="13.5" width="31" height="26" rx="4" fill="#06392E" />
          <rect x="8.5" y="12.5" width="31" height="25.5" rx="4" fill="url(#calPaper3d)" stroke="#0B5D4E" strokeWidth="1.2" />
          <path d="M8.5 16.5 C8.5 14.3 10.3 12.5 12.5 12.5 H35.5 C37.7 12.5 39.5 14.3 39.5 16.5 V20.5 H8.5 Z" fill="url(#calHeader3d)" />
          <path d="M16 9.5 V15 M32 9.5 V15" stroke="url(#calGold3d)" strokeWidth="2.8" strokeLinecap="round" />
          <path d="M25.5 23.8 C22.5 23.8 20.5 26.3 20.5 29.3 C20.5 32.3 22.5 34.8 25.5 34.8 C22.5 35.8 17.5 33.6 17.5 29.3 C17.5 25 22.5 22.8 25.5 23.8 Z" fill="url(#calGold3d)" />
          <path d="M29.2 26.2 L30 28.2 L32.2 28.4 L30.5 29.8 L31 32 L29.2 30.8 L27.4 32 L27.9 29.8 L26.2 28.4 L28.4 28.2 Z" fill="url(#calHeader3d)" />
        </svg>
      );
    case 'stats':
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <defs>
            <radialGradient id="studioCreamStats" cx="50%" cy="38%" r="65%">
              <stop offset="0%" stopColor="#FAF2DC" />
              <stop offset="100%" stopColor="#DFCCA4" />
            </radialGradient>
            <linearGradient id="bar1Grad" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#9ED5C3" />
              <stop offset="100%" stopColor="#4A9C84" />
            </linearGradient>
            <linearGradient id="bar2Grad" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#26A288" />
              <stop offset="100%" stopColor="#0D6957" />
            </linearGradient>
            <linearGradient id="bar3Grad" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#147F6A" />
              <stop offset="100%" stopColor="#074439" />
            </linearGradient>
            <linearGradient id="barGoldGrad" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#FCE08B" />
              <stop offset="100%" stopColor="#A67414" />
            </linearGradient>
          </defs>
          <rect width="48" height="48" fill="url(#studioCreamStats)" />
          <ellipse cx="25" cy="39.5" rx="16" ry="2.8" fill="#5A431E" fillOpacity="0.18" />
          <rect x="10.5" y="26.5" width="5.5" height="10.5" rx="1.5" fill="url(#bar1Grad)" />
          <rect x="18.2" y="21" width="5.5" height="16" rx="1.5" fill="url(#bar2Grad)" />
          <rect x="25.9" y="15.5" width="5.5" height="21.5" rx="1.5" fill="url(#bar3Grad)" />
          <rect x="33.6" y="11" width="5.5" height="26" rx="1.5" fill="url(#barGoldGrad)" />
          <path d="M11 22 L19.5 16.5 L27.5 12 L36.5 8.5 M31.8 8.2 L36.8 8.3 L36.6 13.2" stroke="#9B6B12" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" fill="none" />
          <path d="M8.5 37.2 H41" stroke="#08483C" strokeWidth="2" strokeLinecap="round" />
        </svg>
      );
    case 'reminder':
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <defs>
            <radialGradient id="studioCreamRem" cx="50%" cy="38%" r="65%">
              <stop offset="0%" stopColor="#FAF2DC" />
              <stop offset="100%" stopColor="#DFCCA4" />
            </radialGradient>
            <linearGradient id="brassBellGrad" x1="0.15" y1="0" x2="0.85" y2="1">
              <stop offset="0%" stopColor="#FFF0B8" />
              <stop offset="45%" stopColor="#E1B243" />
              <stop offset="100%" stopColor="#94620E" />
            </linearGradient>
            <linearGradient id="emeraldMetalRem" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#19826E" />
              <stop offset="100%" stopColor="#074237" />
            </linearGradient>
          </defs>
          <rect width="48" height="48" fill="url(#studioCreamRem)" />
          <ellipse cx="24" cy="39.5" rx="13" ry="2.6" fill="#5A431E" fillOpacity="0.18" />
          <path d="M11 16 C9.3 19.5 9.3 23.8 11 27.3 M37 16 C38.7 19.5 38.7 23.8 37 27.3" stroke="#0B5D4E" strokeWidth="2" strokeLinecap="round" fill="none" />
          <circle cx="24" cy="9.5" r="2.6" fill="url(#emeraldMetalRem)" />
          <path d="M20.5 32 C20.5 35 22 36.8 24 36.8 C26 36.8 27.5 35 27.5 32 Z" fill="url(#emeraldMetalRem)" />
          <path d="M24 10.5 C18.2 10.5 14.2 15 14.2 20.5 V27.5 L11 31.8 H37 L33.8 27.5 V20.5 C33.8 15 29.8 10.5 24 10.5 Z" fill="url(#brassBellGrad)" stroke="#8B5C0C" strokeWidth="0.7" />
          <path d="M18 19 C18 15.5 19.8 13.3 22 12.6" stroke="#FFF9DF" strokeWidth="2" strokeLinecap="round" fill="none" />
        </svg>
      );
    case 'settings':
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <defs>
            <radialGradient id="studioCreamSet" cx="50%" cy="38%" r="65%">
              <stop offset="0%" stopColor="#FAF2DC" />
              <stop offset="100%" stopColor="#DFCCA4" />
            </radialGradient>
            <linearGradient id="gearMetal3d" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#1A826E" />
              <stop offset="100%" stopColor="#074338" />
            </linearGradient>
            <linearGradient id="gearGold3d" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="#FCE08B" />
              <stop offset="100%" stopColor="#A67414" />
            </linearGradient>
          </defs>
          <rect width="48" height="48" fill="url(#studioCreamSet)" />
          <ellipse cx="24" cy="40.2" rx="13" ry="2.6" fill="#5A431E" fillOpacity="0.2" />
          <path
            d="M21.5 9.5 L26.5 9.5 L27.3 13 C28.5 13.4 29.6 13.9 30.6 14.6 L33.8 12.7 L37.3 16.2 L35.4 19.4 C36.1 20.4 36.6 21.5 37 22.7 L40.5 23.5 L40.5 28.5 L37 29.3 C36.6 30.5 36.1 31.6 35.4 32.6 L37.3 35.8 L33.8 39.3 L30.6 37.4 C29.6 38.1 28.5 38.6 27.3 39 L26.5 42.5 L21.5 42.5 L20.7 39 C19.5 38.6 18.4 38.1 17.4 37.4 L14.2 39.3 L10.7 35.8 L12.6 32.6 C11.9 31.6 11.4 30.5 11 29.3 L7.5 28.5 L7.5 23.5 L11 22.7 C11.4 21.5 11.9 20.4 12.6 19.4 L10.7 16.2 L14.2 12.7 L17.4 14.6 C18.4 13.9 19.5 13.4 20.7 13 Z"
            fill="#06392E"
          />
          <path
            d="M21.5 8.5 L26.5 8.5 L27.3 12 C28.5 12.4 29.6 12.9 30.6 13.6 L33.8 11.7 L37.3 15.2 L35.4 18.4 C36.1 19.4 36.6 20.5 37 21.7 L40.5 22.5 L40.5 27.5 L37 28.3 C36.6 29.5 36.1 30.6 35.4 31.6 L37.3 34.8 L33.8 38.3 L30.6 36.4 C29.6 37.1 28.5 37.6 27.3 38 L26.5 41.5 L21.5 41.5 L20.7 38 C19.5 37.6 18.4 37.1 17.4 36.4 L14.2 38.3 L10.7 34.8 L12.6 31.6 C11.9 30.6 11.4 29.5 11 28.3 L7.5 27.5 L7.5 22.5 L11 21.7 C11.4 20.5 11.9 19.4 12.6 18.4 L10.7 15.2 L14.2 11.7 L17.4 13.6 C18.4 12.9 19.5 12.4 20.7 12 Z"
            fill="url(#gearMetal3d)"
          />
          <circle cx="24" cy="25" r="7.4" fill="url(#gearGold3d)" />
          <circle cx="24" cy="25" r="3.6" fill="#074338" />
        </svg>
      );
  }
}
