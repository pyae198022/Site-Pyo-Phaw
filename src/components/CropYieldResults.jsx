import React, { useState } from 'react';
import { CheckCircle2, TrendingUp } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { getCropLabel, getRegionLabel } from '../i18n/translations';
import { convertTonsToLocalUnit } from '../services/myanmarUnits';

export default function CropYieldResults({ result, inputs }) {
  const { t, lang } = useLanguage();
  const [unitPrice, setUnitPrice] = useState('');

  if (!result) return null;

  const acres = Number(inputs?.sownAcre);
  const totalTons = Number(result.predictedYield);
  const perAcre = Number.isFinite(acres) && acres > 0 ? totalTons / acres : null;
  const yieldLevel = result.yieldLevelInfo?.predictedLevel || null;
  const isHighYield = yieldLevel && yieldLevel.toLowerCase() === 'high';

  const localUnit = convertTonsToLocalUnit(totalTons, inputs?.cropType, acres);
  const unitLabel =
    localUnit?.unitType === 'baskets' ? t.results.basketsUnit : t.results.vissUnit;
  const priceLabel =
    localUnit?.unitType === 'baskets' ? t.results.pricePerBasket : t.results.pricePerViss;

  const numericPrice = Number(unitPrice);
  const estimatedRevenue =
    localUnit && Number.isFinite(numericPrice) && numericPrice > 0
      ? localUnit.quantity * numericPrice
      : null;
  const revenuePerAcre =
    estimatedRevenue != null && Number.isFinite(acres) && acres > 0
      ? estimatedRevenue / acres
      : null;

  return (
    <section className="surface-card overflow-hidden animate-fade-in" aria-live="polite">
      <div className="h-1.5 bg-[#d98a1e]" />
      <div className="p-6 sm:p-7 space-y-5">
        <p className="text-xs font-semibold uppercase tracking-wider text-[#9c5710]">
          {t.results.yieldBadge}
        </p>

        <div>
          {inputs?.cropType && (
            <p className="text-sm font-semibold text-[#17231b]">
              {getCropLabel(inputs.cropType, lang)}
            </p>
          )}

          <div className="mt-1.5 flex flex-wrap items-baseline gap-2.5">
            <h2 className="text-4xl sm:text-5xl font-bold tracking-tight tabular-nums text-[#17231b]">
              {totalTons.toFixed(1)}
            </h2>
            <span className="text-lg font-semibold text-[#9c5710]">{t.results.tonsUnit}</span>
            {localUnit && (
              <span className="text-base sm:text-lg font-semibold text-[#515e54] tabular-nums">
                (≈ {Math.round(localUnit.quantity).toLocaleString()} {unitLabel})
              </span>
            )}
          </div>

          <p className="mt-1.5 text-sm text-[#515e54]">
            {inputs?.region ? getRegionLabel(inputs.region, lang) : ''}
            {Number.isFinite(acres) ? ` · ${acres.toLocaleString()} ${t.form.acresUnit}` : ''}
          </p>
        </div>

        <div className="grid sm:grid-cols-3 gap-3 pt-4 border-t border-[#ece9df]">
          {perAcre != null && (
            <div className="rounded-xl bg-[#f7f6f2] px-4 py-3">
              <p className="text-xs font-medium text-[#515e54]">{t.results.perAcreLabel}</p>
              <p className="mt-1 text-lg sm:text-xl font-bold tabular-nums text-[#17231b]">
                {perAcre.toFixed(2)}{' '}
                <span className="text-xs font-semibold text-[#515e54]">
                  {t.results.tonsPerAcre}
                </span>
              </p>
            </div>
          )}

          {localUnit?.perAcreQuantity != null && (
            <div className="rounded-xl bg-[#f7f6f2] px-4 py-3">
              <p className="text-xs font-medium text-[#515e54]">{t.results.localUnitLabel}</p>
              <p className="mt-1 text-lg sm:text-xl font-bold tabular-nums text-[#17231b]">
                {Math.round(localUnit.perAcreQuantity).toLocaleString()}{' '}
                <span className="text-xs font-semibold text-[#515e54]">
                  {unitLabel} {t.results.perAcreShort}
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

        {/* Quick Local Revenue Estimator */}
        {localUnit && (
          <div className="rounded-xl border border-[#e4e1d8] bg-[#f7f6f2] p-4 space-y-3">
            <p className="text-xs font-semibold text-[#515e54]">{t.results.revenueTitle}</p>
            <div className="grid sm:grid-cols-2 gap-4 items-end">
              <label className="block text-xs font-semibold text-[#17231b]">
                {priceLabel}
                <input
                  type="number"
                  inputMode="numeric"
                  min="0"
                  step="any"
                  value={unitPrice}
                  onChange={(e) => setUnitPrice(e.target.value)}
                  placeholder="0"
                  className="input-field mt-1.5"
                />
              </label>

              {estimatedRevenue != null && (
                <div className="flex flex-wrap items-baseline justify-between gap-2 rounded-xl bg-white border border-[#e4e1d8] px-4 py-3">
                  <div>
                    <p className="text-xs text-[#515e54]">{t.results.estimatedRevenue}</p>
                    <p className="text-lg sm:text-xl font-bold tabular-nums text-[#1b4d38]">
                      {Math.round(estimatedRevenue).toLocaleString()} {t.farmTools.mmk}
                    </p>
                  </div>
                  {revenuePerAcre != null && (
                    <p className="text-xs font-semibold text-[#515e54] tabular-nums">
                      {Math.round(revenuePerAcre).toLocaleString()} {t.farmTools.mmk}{' '}
                      {t.results.perAcreShort}
                    </p>
                  )}
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </section>
  );
}
