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
