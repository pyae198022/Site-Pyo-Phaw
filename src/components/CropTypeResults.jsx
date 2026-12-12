import React from 'react';
import { ArrowRight, Sprout } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { getCropLabel, getRegionLabel, getSeasonLabel } from '../i18n/translations';

export default function CropTypeResults({ result, inputs, onEstimateYield }) {
  const { t, lang } = useLanguage();
  if (!result) return null;

  const place = [
    inputs?.region ? getRegionLabel(inputs.region, lang) : null,
    inputs?.seedingSeason ? getSeasonLabel(inputs.seedingSeason, lang) : null,
  ]
    .filter(Boolean)
    .join(' · ');

  const alternatives = (result.topPredictions || [])
    .filter((item) => item.crop !== result.predictedCrop)
    .slice(0, 3);

  const rawConfidence =
    typeof result.confidence === 'number'
      ? result.confidence
      : typeof result.topPredictions?.[0]?.probability === 'number'
        ? result.topPredictions[0].probability
        : null;
  const confidencePct =
    rawConfidence != null ? Math.round(rawConfidence > 1 ? rawConfidence : rawConfidence * 100) : null;

  return (
    <section className="space-y-3 animate-fade-in" aria-live="polite">
      <div className="surface-card overflow-hidden">
        <div className="h-1.5 bg-[#1b4d38]" />
        <div className="p-6 sm:p-7 space-y-5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <p className="text-xs font-semibold uppercase tracking-wider text-[#1b4d38]">
              {t.results.cropBadge}
            </p>
            {confidencePct != null && (
              <span className="inline-flex items-center rounded-full bg-[#f1f6f3] px-3 py-1 text-xs font-semibold text-[#1b4d38] tabular-nums">
                {confidencePct >= 60 ? t.results.strongMatch : t.results.goodMatch} · {confidencePct}%
              </span>
            )}
          </div>

          <div className="flex items-start gap-4">
            <Sprout size={28} className="mt-1 shrink-0 text-[#1b4d38]" aria-hidden="true" />
            <div className="min-w-0">
              <h2 className="text-2xl sm:text-3xl font-bold text-[#17231b]">
                {getCropLabel(result.predictedCrop, lang)}
              </h2>
              <p className="mt-1 text-sm text-[#515e54]">
                {t.results.cropSuitability}
                {place ? ` · ${place}` : ''}.
              </p>
            </div>
          </div>

          {alternatives.length > 0 && (
            <div className="pt-4 border-t border-[#ece9df]">
              <p className="text-xs font-semibold text-[#515e54]">{t.results.otherCrops}</p>
              <div className="mt-2 flex flex-wrap gap-2">
                {alternatives.map((item) => (
                  <span
                    key={item.crop}
                    className="rounded-lg bg-[#f7f6f2] border border-[#e4e1d8] px-3 py-1.5 text-sm font-medium text-[#17231b]"
                  >
                    {getCropLabel(item.crop, lang)}
                  </span>
                ))}
              </div>
            </div>
          )}

          {onEstimateYield && result.predictedCrop && (
            <div className="pt-2">
              <button
                type="button"
                onClick={() => onEstimateYield(result.predictedCrop)}
                className="btn-primary text-sm"
              >
                {t.results.checkYieldForCrop}
                <ArrowRight size={16} aria-hidden="true" />
              </button>
            </div>
          )}
        </div>
      </div>

      <p className="text-xs sm:text-sm leading-relaxed text-[#515e54] px-1">
        {t.results.cropNote}
      </p>
    </section>
  );
}
