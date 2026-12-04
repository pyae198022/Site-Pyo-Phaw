import React from 'react';
import { ArrowUpDown, Target, Gauge } from 'lucide-react';
import { ModelQualitySection, ImportanceList, pct } from './resultUi';

const LEVEL_CONFIG = {
  Low: { bg: 'bg-amber-50', border: 'border-amber-200', text: 'text-amber-800', label: 'Low yield' },
  High: { bg: 'bg-forest-50', border: 'border-forest-200', text: 'text-forest-800', label: 'High yield' },
};

const REG_COLOR_MAP = {
  forest: { bg: 'bg-forest-50', border: 'border-forest-100', icon: 'text-forest-500', text: 'text-forest-700' },
  harvest:{ bg: 'bg-amber-50',  border: 'border-amber-100',  icon: 'text-amber-500',  text: 'text-amber-700' },
  red:    { bg: 'bg-red-50',    border: 'border-red-100',    icon: 'text-red-500',    text: 'text-red-700' },
};

function RegressionMetricCard({ label, value, icon: Icon, color, hint }) {
  if (value == null) return null;
  const c = REG_COLOR_MAP[color] || REG_COLOR_MAP.forest;
  return (
    <div className={`metric-card ${c.bg} ${c.border}`}>
      <div className="flex items-center gap-2 mb-1">
        <Icon size={15} className={c.icon} />
        <span className="text-xs font-medium text-gray-500">{label}</span>
      </div>
      <p className={`text-xl font-bold ${c.text}`}>{value}</p>
      {hint && <p className="text-[11px] text-gray-400 mt-1">{hint}</p>}
    </div>
  );
}

function formatProb(v) {
  if (v == null || Number.isNaN(Number(v))) return '—';
  return pct(v);
}

export default function CropYieldResults({ result, inputs }) {
  if (!result) return null;

  const {
    predictedYield, featureImportance, modelMetrics, yieldLevelInfo,
  } = result;

  const m = modelMetrics || {};
  const r2 = m.r2 != null ? m.r2 : m.r2Score;
  const rmse = m.rmse;
  const mae = m.mae;

  const level = yieldLevelInfo && yieldLevelInfo.predictedLevel ? yieldLevelInfo.predictedLevel : null;
  const levelConf = LEVEL_CONFIG[level];
  const acres = Number(inputs?.sownAcre);
  const perAcre = Number.isFinite(acres) && acres > 0
    ? Number(predictedYield) / acres
    : null;

  return (
    <div className="space-y-5 animate-fade-in">
      <div className={`glass-card p-6 sm:p-8 ${levelConf ? `${levelConf.bg} ${levelConf.border} border` : ''}`}>
        <p className="text-sm font-medium text-forest-700 mb-2">Predicted production</p>
        <div className="flex flex-col lg:flex-row lg:items-end lg:justify-between gap-6">
          <div>
            <div className="flex items-baseline gap-2">
              <h2 className="text-3xl sm:text-4xl font-bold text-gray-900 tabular-nums tracking-tight">
                {Number(predictedYield).toFixed(2)}
              </h2>
              <span className="text-lg font-medium text-gray-500">tons</span>
            </div>
            <p className="text-sm text-gray-600 mt-2">
              {inputs?.cropType || 'Crop'} in {inputs?.region || 'the selected region'}
              {Number.isFinite(acres) ? ` on ${acres.toLocaleString()} acres` : ''}.
              {perAcre != null && (
                <> About {perAcre.toFixed(3)} tons per acre.</>
              )}
            </p>
          </div>
          {levelConf ? (
            <div className={`px-4 py-3 rounded-xl bg-white/80 border ${levelConf.border} min-w-[10rem]`}>
              <p className={`text-lg font-bold ${levelConf.text}`}>{levelConf.label}</p>
              {yieldLevelInfo && (
                <p className="text-xs text-gray-500 mt-1">
                  Chance of high {formatProb(yieldLevelInfo.probabilityHigh)} · low {formatProb(yieldLevelInfo.probabilityLow)}
                </p>
              )}
            </div>
          ) : (
            <p className="text-xs text-gray-500">Yield-level (low/high) model was not available for this run.</p>
          )}
        </div>
      </div>

      <div className="glass-card p-5">
        <h3 className="text-sm font-semibold text-gray-900 mb-1">What drove this estimate</h3>
        <p className="text-xs text-gray-500 mb-4">
          How much each input mattered to the yield model for this run.
        </p>
        <ImportanceList items={featureImportance} />
      </div>

      <ModelQualitySection
        summary={
          r2 != null
            ? `R² ${Number(r2).toFixed(3)}. Open for RMSE and MAE.`
            : 'Open for regression scores from the backend.'
        }
      >
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          <RegressionMetricCard
            label="R² Score"
            value={r2 == null ? null : Number(r2).toFixed(3)}
            icon={Target}
            color="forest"
            hint="Closer to 1 is a better fit"
          />
          <RegressionMetricCard
            label="RMSE"
            value={rmse == null ? null : Number(rmse).toFixed(2)}
            icon={ArrowUpDown}
            color="red"
            hint="Lower error is better"
          />
          <RegressionMetricCard
            label="MAE"
            value={mae == null ? null : Number(mae).toFixed(2)}
            icon={Gauge}
            color="harvest"
            hint="Lower error is better"
          />
        </div>
      </ModelQualitySection>
    </div>
  );
}
