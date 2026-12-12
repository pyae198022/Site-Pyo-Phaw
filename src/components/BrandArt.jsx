import React from 'react';

/**
 * Custom geometric rice-stalk emblem used as the brand mark across the app.
 */
export function BrandMark({ className = 'w-9 h-9', variant = 'solid' }) {
  const isLight = variant === 'light';
  return (
    <svg
      viewBox="0 0 36 36"
      fill="none"
      className={className}
      aria-hidden="true"
    >
      <rect
        width="36"
        height="36"
        rx="10"
        fill={isLight ? '#FFFFFF' : '#1B4D38'}
      />
      <path
        d="M18 27V11"
        stroke={isLight ? '#1B4D38' : '#F3C15B'}
        strokeWidth="2.2"
        strokeLinecap="round"
      />
      <path
        d="M18 22C14 21.5 11.5 18.8 11 15C14.8 15.2 17.5 17.8 18 22Z"
        fill={isLight ? '#1B4D38' : '#A7D7B8'}
      />
      <path
        d="M18 17.5C22 17 24.5 14.3 25 10.5C21.2 10.7 18.5 13.3 18 17.5Z"
        fill={isLight ? '#D98A1E' : '#F3C15B'}
      />
      <circle
        cx="18"
        cy="9"
        r="2"
        fill={isLight ? '#1B4D38' : '#F3C15B'}
      />
    </svg>
  );
}

/**
 * Editorial Myanmar rice-field horizon artwork for authentication and welcome screens.
 */
export function RiceTerraceIllustration({ className = 'w-full h-auto' }) {
  return (
    <svg
      viewBox="0 0 480 320"
      fill="none"
      className={className}
      aria-hidden="true"
    >
      {/* Warm sun */}
      <circle cx="360" cy="86" r="38" fill="#F3C15B" fillOpacity="0.92" />
      <circle cx="360" cy="86" r="56" stroke="#F3C15B" strokeOpacity="0.24" strokeWidth="1.5" />

      {/* Distant mountain ridges */}
      <path
        d="M0 198L92 148L178 182L284 128L382 172L480 138V320H0V198Z"
        fill="#1E5840"
      />
      <path
        d="M0 225C88 202 154 206 238 222C322 238 394 214 480 196V320H0V225Z"
        fill="#174633"
      />

      {/* Cultivated paddy terraces */}
      <path
        d="M0 250C120 232 220 264 335 248C405 238 446 244 480 250V320H0V250Z"
        fill="#246147"
      />
      <path
        d="M0 278C105 268 200 288 310 274C385 265 438 274 480 282V320H0V278Z"
        fill="#123828"
      />

      {/* Fine paddy contour lines */}
      <path
        d="M24 264C120 254 210 274 316 262"
        stroke="#82D3A5"
        strokeOpacity="0.32"
        strokeWidth="1.5"
        strokeLinecap="round"
      />
      <path
        d="M150 294C250 286 346 298 446 290"
        stroke="#F3C15B"
        strokeOpacity="0.3"
        strokeWidth="1.5"
        strokeLinecap="round"
      />
    </svg>
  );
}

/**
 * Subtle horizon SVG behind the dashboard weather card — adds depth without clutter.
 */
export function WeatherSkyArt({ isRain = false }) {
  return (
    <svg
      viewBox="0 0 260 180"
      fill="none"
      className="w-full h-full opacity-90"
      aria-hidden="true"
    >
      <circle cx="182" cy="58" r="28" fill={isRain ? '#94B8A8' : '#F3C15B'} fillOpacity="0.88" />
      <circle cx="182" cy="58" r="44" stroke="#FFFFFF" strokeOpacity="0.12" strokeWidth="1" />
      <path
        d="M20 144C76 118 124 128 176 112C212 101 236 108 256 116V176H20V144Z"
        fill="#FFFFFF"
        fillOpacity="0.07"
      />
      <path
        d="M0 162C66 146 132 164 202 146C226 140 246 144 260 148V180H0V162Z"
        fill="#FFFFFF"
        fillOpacity="0.09"
      />
      {isRain && (
        <g stroke="#B8E0D2" strokeWidth="1.8" strokeLinecap="round" strokeOpacity="0.65">
          <line x1="158" y1="100" x2="152" y2="116" />
          <line x1="178" y1="104" x2="172" y2="120" />
          <line x1="198" y1="100" x2="192" y2="116" />
        </g>
      )}
    </svg>
  );
}
