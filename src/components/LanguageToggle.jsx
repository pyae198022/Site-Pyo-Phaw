import React from 'react';
import { useLanguage } from '../context/LanguageContext';

export default function LanguageToggle({ variant = 'light', className = '' }) {
  const { lang, setLang } = useLanguage();

  const isDark = variant === 'dark';

  return (
    <div
      className={`inline-flex items-center rounded-xl p-0.5 gap-0.5 ${
        isDark
          ? 'bg-white/10 border border-white/12'
          : 'bg-[#ece9df] border border-[#dfdcd0]'
      } ${className}`}
      role="group"
      aria-label="Language"
    >
      <button
        type="button"
        onClick={() => setLang('my')}
        aria-pressed={lang === 'my'}
        className={`min-h-8 px-2.5 py-1 rounded-[0.6rem] text-xs font-semibold transition-all cursor-pointer ${
          lang === 'my'
            ? isDark
              ? 'bg-white text-[#17231b] shadow-xs'
              : 'bg-white text-[#17231b] shadow-xs'
            : isDark
              ? 'text-white/80 hover:text-white'
              : 'text-[#515e54] hover:text-[#17231b]'
        }`}
      >
        မြန်မာ
      </button>
      <button
        type="button"
        onClick={() => setLang('en')}
        aria-pressed={lang === 'en'}
        className={`min-h-8 px-2.5 py-1 rounded-[0.6rem] text-xs font-semibold transition-all cursor-pointer ${
          lang === 'en'
            ? isDark
              ? 'bg-white text-[#17231b] shadow-xs'
              : 'bg-white text-[#17231b] shadow-xs'
            : isDark
              ? 'text-white/80 hover:text-white'
              : 'text-[#515e54] hover:text-[#17231b]'
        }`}
      >
        EN
      </button>
    </div>
  );
}
