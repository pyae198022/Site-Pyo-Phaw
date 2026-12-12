import React from 'react';
import { CheckCircle2, TrendingUp } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { getCropLabel, getRegionLabel } from '../i18n/translations';

export default function CropYieldResults({ result, inputs }) {
  const { t, lang } = useLanguage();
  if (!result) return null;

  const acres = Number(inputs?.sownAcre);
  const perAcre = Number.isFinite(acres) && acres > 0 ? Number(result.predictedYield) / acres : null;
  const yieldLevel = result.yieldLevelInfo?.predictedLevel || null;
  const isHighYield = yieldLevel && yieldLevel.toLowerCase() === 'high';

  return (
    <section className="space-y-3 animate-fade-in" aria-live="polite">
      <div className="surface-card overflow-hidden">
        <div className="h-1.5 bg-[#d98a1e]" />
        <div className="p-6 sm:p-7 space-y-5">
          <p className="text-xs font-semibold uppercase tracking-wider text-[#9c5710]">
            {t.results.yieldBadge}
          </p>

          <div>
            <p className="text-sm text-[#515e54]">
              {t.results.possibleProduction}{' '}
              <strong className="font-semibold text-[#17231b]">
                {inputs?.cropType ? getCropLabel(inputs.cropType, lang) : ''}
              </strong>
            </p>

            <div className="mt-2 flex flex-wrap items-baseline gap-2">
              <h2 className="text-4xl sm:text-5xl font-bold tracking-tight tabular-nums text-[#17231b]">
                {Number(result.predictedYield).toFixed(1)}
              </h2>
              <span className="text-lg font-semibold text-[#9c5710]">{t.results.tonsUnit}</span>
            </div>

            <p className="mt-1.5 text-sm text-[#515e54]">
              {inputs?.region ? getRegionLabel(inputs.region, lang) : ''}
              {Number.isFinite(acres) ? ` · ${acres.toLocaleString()} ${t.form.acresUnit}` : ''}
            </p>
          </div>

          {(perAcre != null || yieldLevel) && (
            <div className="grid sm:grid-cols-2 gap-3 pt-4 border-t border-[#ece9df]">
              {perAcre != null && (
                <div className="rounded-xl bg-[#f7f6f2] px-4 py-3">
                  <p className="text-xs font-medium text-[#515e54]">{t.results.perAcreLabel}</p>
                  <p className="mt-1 text-xl font-bold tabular-nums text-[#17231b]">
                    {perAcre.toFixed(2)}{' '}
                    <span className="text-xs font-semibold text-[#515e54]">
                      {t.results.tonsPerAcre}
                    </span>
                  </p>
                </div>
              )}

              {yieldLevel && (
                <div className="rounded-xl bg-[#f7f6f2] px-4 py-3">
                  <p className="text-xs font-medium text-[#515e54]">{t.results.yieldLevelLabel}</p>
                  <p
                    className={`mt-1.5 inline-flex items-center gap-1.5 text-sm font-bold ${
                      isHighYield ? 'text-[#1b4d38]' : 'text-[#9c5710]'
                    }`}
                  >
                    {isHighYield ? (
                      <CheckCircle2 size={16} aria-hidden="true" />
                    ) : (
                      <TrendingUp size={16} aria-hidden="true" />
                    )}
                    {isHighYield ? t.results.yieldHigh : t.results.yieldLow}
                  </p>
                </div>
              )}
            </div>
          )}
        </div>
      </div>

      <p className="text-xs sm:text-sm leading-relaxed text-[#515e54] px-1">
        {t.results.yieldNote}
      </p>
    </section>
  );
}
