import React from 'react';
import { ArrowLeft } from 'lucide-react';

export default function PageHeader({
  title,
  subtitle,
  onBack,
  actions,
}) {
  return (
    <header className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-4 pb-1">
      <div className="flex items-start gap-3 min-w-0">
        {onBack && (
          <button
            type="button"
            onClick={onBack}
            className="mt-0.5 w-10 h-10 rounded-xl bg-white border border-[#e4e1d8] flex items-center justify-center text-[#515e54] hover:bg-[#f1efe8] hover:text-[#17231b] transition-colors shrink-0 cursor-pointer"
            aria-label="Back"
          >
            <ArrowLeft size={18} aria-hidden="true" />
          </button>
        )}
        <div className="min-w-0">
          <h1 className="text-2xl sm:text-[1.875rem] font-bold text-[#17231b]">
            {title}
          </h1>
          {subtitle && (
            <p className="text-sm sm:text-base text-[#515e54] mt-1.5 max-w-2xl leading-relaxed">
              {subtitle}
            </p>
          )}
        </div>
      </div>
      {actions && <div className="flex items-center gap-2 shrink-0">{actions}</div>}
    </header>
  );
}

export function InfoBanner({ icon: Icon, title, children, tone = 'forest', role }) {
  const tones = {
    forest: 'bg-[#f1f6f3] border-[#d3e2d8] text-[#183b2c]',
    harvest: 'bg-[#fbf6ea] border-[#eadbb9] text-[#6d4112]',
    blue: 'bg-[#f2f6fc] border-[#d3e1f5] text-[#1e3a6e]',
    red: 'bg-[#fef4f4] border-[#f4c7c7] text-[#8d1c1c]',
    amber: 'bg-[#fdf8eb] border-[#efe0b3] text-[#724b10]',
  };

  return (
    <div
      role={role}
      className={`flex items-start gap-3 px-4 py-3.5 rounded-xl border text-sm ${tones[tone] || tones.forest}`}
    >
      {Icon && <Icon size={18} className="mt-0.5 shrink-0" aria-hidden="true" />}
      <div className="min-w-0">
        {title && <p className="font-semibold">{title}</p>}
        <div className={`leading-relaxed opacity-90 ${title ? 'mt-0.5' : ''}`}>
          {children}
        </div>
      </div>
    </div>
  );
}

export function ResultsPlaceholder({ title, hint }) {
  return (
    <div className="rounded-2xl border border-[#e4e1d8] bg-white/70 px-6 py-8 text-center">
      <p className="text-sm font-semibold text-[#17231b]">{title}</p>
      <p className="text-sm text-[#515e54] mt-1 max-w-md mx-auto leading-relaxed">{hint}</p>
    </div>
  );
}
