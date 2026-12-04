import React from 'react';
import {
  Award, Target, TrendingUp, CheckCircle2, Sprout,
} from 'lucide-react';
import {
  RadarChart, Radar, PolarGrid, PolarAngleAxis, PolarRadiusAxis, ResponsiveContainer,
} from 'recharts';
import { ModelQualitySection, ImportanceList, pct } from './resultUi';

const COLOR_MAP = {
  forest: { bg: 'bg-forest-50', border: 'border-forest-100', icon: 'text-forest-500', text: 'text-forest-700' },
  blue:   { bg: 'bg-blue-50',   border: 'border-blue-100',   icon: 'text-blue-500',   text: 'text-blue-700' },
  harvest:{ bg: 'bg-amber-50',  border: 'border-amber-100',  icon: 'text-amber-500',  text: 'text-amber-700' },
  earth:  { bg: 'bg-lime-50',   border: 'border-lime-100',   icon: 'text-lime-600',   text: 'text-lime-700' },
};

function MetricBadge({ label, value, icon: Icon, color = 'forest' }) {
  const c = COLOR_MAP[color] || COLOR_MAP.forest;
  const display = pct(value);
  if (display == null) return null;
  return (
    <div className={`metric-card ${c.bg} ${c.border}`}>
      <div className="flex items-center gap-2 mb-1">
        <Icon size={15} className={c.icon} />
        <span className="text-xs font-medium text-gray-500">{label}</span>
      </div>
      <p className={`text-xl font-bold ${c.text}`}>{display}</p>
    </div>
  );
}

export default function CropTypeResults({ result, inputs }) {
  if (!result) return null;

  const { predictedCrop, confidence, topPredictions, featureImportance, modelMetrics } = result;
  const m = modelMetrics || {};
  const accuracy = m.accuracy;
  const f1 = m.f1 != null ? m.f1 : m.f1Score;
  const precision = m.precision;
  const recall = m.recall;
  const confPct = pct(confidence) || '—';
  const alternatives = (topPredictions || []).filter(p => p.crop !== predictedCrop).slice(0, 4);

  const radarData = [
    { metric: 'Accuracy', value: accuracy },
    { metric: 'Precision', value: precision },
    { metric: 'F1', value: f1 },
    { metric: 'Recall', value: recall },
    { metric: 'Confidence', value: confidence },
  ].filter(d => d.value != null);

  const place = [inputs?.region, inputs?.seedingSeason].filter(Boolean).join(', ');

  return (
    <div className="space-y-5 animate-fade-in">
      <div className="glass-card p-6 sm:p-8 bg-gradient-to-br from-forest-50 to-white border-forest-100">
        <p className="text-sm font-medium text-forest-700 mb-2">Recommended crop</p>
        <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-6">
          <div>
            <h2 className="text-3xl sm:text-4xl font-bold text-forest-900 tracking-tight flex items-center gap-2">
              <Sprout size={32} className="text-forest-600 shrink-0" />
              {predictedCrop}
            </h2>
            <p className="text-sm text-gray-600 mt-2 max-w-xl">
              Best match for the conditions you entered
              {place ? ` in ${place}` : ''}.
            </p>
          </div>
          <div className="sm:text-right">
            <p className="text-3xl font-bold tabular-nums text-forest-800">{confPct}</p>
            <p className="text-xs text-gray-500 mt-1">Model confidence in this crop</p>
          </div>
        </div>
      </div>

      {alternatives.length > 0 && (
        <div className="glass-card p-5">
          <h3 className="text-sm font-semibold text-gray-900 mb-1">Other likely crops</h3>
          <p className="text-xs text-gray-500 mb-4">Next-best options from the same prediction.</p>
          <div className="space-y-3">
            {alternatives.map((p) => (
              <div key={p.crop} className="flex items-center gap-3">
                <span className="text-sm font-medium text-gray-700 w-36 sm:w-44 shrink-0 truncate">{p.crop}</span>
                <div className="flex-1 h-2.5 bg-gray-100 rounded-full overflow-hidden">
                  <div
                    className="h-full rounded-full bg-forest-300"
                    style={{ width: `${Math.min(100, Math.max(0, p.probability * 100))}%` }}
                  />
                </div>
                <span className="text-xs font-mono font-semibold text-gray-600 w-12 text-right">
                  {pct(p.probability)}
                </span>
              </div>
            ))}
          </div>
        </div>
      )}

      <div className="glass-card p-5">
        <h3 className="text-sm font-semibold text-gray-900 mb-1">What drove this recommendation</h3>
        <p className="text-xs text-gray-500 mb-4">
          How much each input mattered to the model for this run.
        </p>
        <ImportanceList items={featureImportance} />
      </div>

      <ModelQualitySection
        summary={
          accuracy != null
            ? `Held-out accuracy ${pct(accuracy)}. Open for F1, precision, and recall.`
            : 'Open for classification scores from the backend.'
        }
      >
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 mb-5">
          <MetricBadge label="Accuracy" value={accuracy} icon={Target} color="forest" />
          <MetricBadge label="F1-Score" value={f1} icon={Award} color="blue" />
          <MetricBadge label="Precision" value={precision} icon={CheckCircle2} color="harvest" />
          <MetricBadge label="Recall" value={recall} icon={TrendingUp} color="earth" />
        </div>
        {radarData.length >= 3 && (
          <div className="h-56">
            <ResponsiveContainer width="100%" height="100%">
              <RadarChart data={radarData} cx="50%" cy="50%" outerRadius="75%">
                <PolarGrid stroke="#e5e7eb" />
                <PolarAngleAxis dataKey="metric" tick={{ fontSize: 10, fill: '#6b7280' }} />
                <PolarRadiusAxis angle={90} domain={[0, 1]} tick={{ fontSize: 9, fill: '#9ca3af' }} />
                <Radar dataKey="value" stroke="#2d9f63" fill="#2d9f63" fillOpacity={0.25} strokeWidth={2} />
              </RadarChart>
            </ResponsiveContainer>
          </div>
        )}
      </ModelQualitySection>
    </div>
  );
}
