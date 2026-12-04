import React, { useEffect, useMemo, useState } from 'react';
import {
  ScatterChart, Scatter, Line, ReferenceLine, CartesianGrid, XAxis, YAxis,
  Tooltip, ResponsiveContainer, Legend, BarChart, Bar, Cell,
} from 'recharts';
import { AlertCircle, Loader2 } from 'lucide-react';
import {
  getCropYieldActualVsPredicted,
  getCropYieldCrossValidation,
  getCropYieldFeatureImportance,
  humanizeApiError,
} from '../services/apiService';

const VARIANT_COLORS = {
  feature_engineering: '#2563eb',
  advanced: '#16a34a',
};

const VARIANT_NAMES = {
  feature_engineering: 'Feature Engineering',
  advanced: 'Advanced-Association',
};

const VARIANT_OPTIONS = [
  { id: 'feature_engineering', name: 'Feature Engineering' },
  { id: 'advanced', name: 'Advanced-Association' },
];

export default function CropYieldEvaluationSection() {
  const [avp, setAvp] = useState(null);
  const [cv, setCv] = useState(null);
  const [fi, setFi] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [avpVariant, setAvpVariant] = useState('feature_engineering');
  const [fiVariant, setFiVariant] = useState('advanced');

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);
    Promise.all([
      getCropYieldActualVsPredicted(avpVariant),
      getCropYieldCrossValidation(),
      getCropYieldFeatureImportance(fiVariant),
    ])
      .then(([avpData, cvData, fiData]) => {
        if (!active) return;
        setAvp(avpData);
        setCv(cvData);
        setFi(fiData);
        setLoading(false);
      })
      .catch((e) => {
        if (!active) return;
        setError(humanizeApiError(e));
        setLoading(false);
      });
    return () => { active = false; };
  }, [avpVariant, fiVariant]);

  const scatterData = useMemo(() => (avp?.points || []).map((p) => ({
    actual: p.actual,
    predicted: p.predicted,
    year: p.year,
    crop_type: p.crop_type,
  })), [avp]);

  const fiData = useMemo(() => (fi?.features || []).map((f) => ({
    name: f.feature,
    importance: f.importance,
    display: f.feature.replaceAll('_', ' '),
  })), [fi]);

  if (loading) {
    return (
      <div className="glass-card p-8 flex flex-col items-center justify-center gap-3">
        <Loader2 size={26} className="text-blue-500 animate-spin" />
        <p className="text-sm text-gray-500">Loading Crop Yield evaluation...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex items-start gap-3 p-4 rounded-xl bg-red-50 border border-red-200">
        <AlertCircle size={18} className="text-red-500 mt-0.5 shrink-0" />
        <div>
          <p className="text-sm font-medium text-red-700">Crop Yield evaluation unavailable</p>
          <p className="text-xs text-red-600 mt-0.5">{error}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-5">
      <div>
        <h3 className="text-lg font-bold text-gray-900">Crop Yield Evaluation</h3>
        <p className="text-xs text-gray-400 mt-1">Real held-out 2023 test set · deployed models</p>
      </div>

      <ActualVsPredicted
        avp={avp}
        scatterData={scatterData}
        variant={avpVariant}
        setVariant={setAvpVariant}
      />

      <CrossValidation cv={cv} />

      <Explainability fi={fi} fiData={fiData} variant={fiVariant} setVariant={setFiVariant} />
    </div>
  );
}

// ─── 1. Actual vs Predicted ────────────────────────────────────────────────

function ActualVsPredicted({ avp, scatterData, variant, setVariant }) {
  const metrics = avp?.metrics || null;

  // Perfect-prediction diagonal (predicted = actual) spanning the data extent.
  const diag = useMemo(() => {
    if (!scatterData.length) return null;
    const xs = scatterData.map((d) => d.actual);
    const ys = scatterData.map((d) => d.predicted);
    const lo = Math.min(0, ...xs, ...ys);
    const hi = Math.max(...xs, ...ys);
    return { x1: lo, y1: lo, x2: hi, y2: hi };
  }, [scatterData]);

  return (
    <div className="glass-card p-5">
      <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
        <div>
          <h4 className="text-sm font-semibold text-gray-800">Actual vs Predicted</h4>
          <p className="text-xs text-gray-400 mt-0.5">
            x = actual Crop Yield · y = predicted Crop Yield · {avp?.n_test ?? '—'} test rows
          </p>
        </div>
        <VariantSelect value={variant} onChange={setVariant} />
      </div>

      {avp?.available === false ? (
        <div className="flex items-start gap-3 p-4 rounded-xl bg-amber-50 border border-amber-200">
          <AlertCircle size={18} className="text-amber-500 mt-0.5 shrink-0" />
          <div>
            <p className="text-sm font-medium text-amber-700">{avp.name} unavailable</p>
            <p className="text-xs text-amber-600 mt-0.5">{avp.reason}</p>
          </div>
        </div>
      ) : (
        <>
          <div className="h-[26rem] w-full">
            <ResponsiveContainer width="100%" height="100%">
              <ScatterChart margin={{ top: 10, right: 20, bottom: 20, left: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis type="number" dataKey="actual" name="Actual" domain={['auto', 'auto']}
                  tick={{ fontSize: 11, fill: '#6b7280' }}
                  label={{ value: 'Actual Crop Yield', position: 'insideBottom', offset: -10, fontSize: 11, fill: '#6b7280' }} />
                <YAxis type="number" dataKey="predicted" name="Predicted" domain={['auto', 'auto']}
                  tick={{ fontSize: 11, fill: '#6b7280' }}
                  label={{ value: 'Predicted Crop Yield', angle: -90, position: 'insideLeft', offset: 12, fontSize: 11, fill: '#6b7280' }} />
                <Tooltip
                  cursor={{ strokeDasharray: '3 3' }}
                  contentStyle={{ borderRadius: '12px', border: '1px solid #e5e7eb', fontSize: '12px' }}
                  formatter={(value, name) => [Number(value).toFixed(3), name === 'actual' ? 'Actual' : 'Predicted']}
                  labelFormatter={(_, payload) => payload?.[0]?.payload?.crop_type || ''}
                />
                <Legend wrapperStyle={{ fontSize: '11px' }} />
                {diag && (
                  <ReferenceLine segment={[{ x: diag.x1, y: diag.y1 }, { x: diag.x2, y: diag.y2 }]}
                    stroke="#9ca3af" strokeDasharray="5 5" />
                )}
                <Scatter name="Actual vs Predicted" data={scatterData}
                  fill={VARIANT_COLORS[variant] || '#2563eb'} fillOpacity={0.55} />
              </ScatterChart>
            </ResponsiveContainer>
          </div>

          {metrics && (
            <div className="mt-4 grid grid-cols-3 gap-3">
              <MetricBox label="R²" value={metrics.r2} />
              <MetricBox label="RMSE" value={metrics.rmse} />
              <MetricBox label="MAE" value={metrics.mae} />
            </div>
          )}
        </>
      )}

      {avp?.note && (
        <p className="text-xs text-gray-500 leading-relaxed mt-3">{avp.note}</p>
      )}
    </div>
  );
}

// ─── 2. Cross-Validation Results ───────────────────────────────────────────

function CrossValidation({ cv }) {
  if (!cv) return null;
  const models = cv.models || [];
  let bestIdx = -1;
  if (models.length) {
    bestIdx = models.reduce((bi, m, i, arr) =>
      (m.r2?.mean ?? -1) > (arr[bi].r2?.mean ?? -1) ? i : bi, 0);
  }

  return (
    <div className="glass-card p-5">
      <h4 className="text-sm font-semibold text-gray-800 mb-1">Cross-Validation Results</h4>
      <p className="text-xs text-gray-400 mb-4">Mean ± standard deviation (Project Book NN reference)</p>

      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b border-gray-200">
              <th className="text-left py-2.5 pr-3 font-semibold text-gray-700">Model</th>
              <th className="text-center py-2.5 px-3 font-semibold text-gray-700">R²</th>
              <th className="text-center py-2.5 px-3 font-semibold text-gray-700">RMSE</th>
              <th className="text-center py-2.5 px-3 font-semibold text-gray-700">MAE</th>
            </tr>
          </thead>
          <tbody>
            {models.map((m, i) => (
              <tr key={m.variant} className="border-b border-gray-50 last:border-0">
                <td className="py-3 pr-3">
                  <span className="font-medium text-gray-700">{m.label}</span>
                  {i === bestIdx && (
                    <span className="ml-2 text-[10px] font-bold text-forest-700 bg-forest-50 px-2 py-0.5 rounded-full">Best</span>
                  )}
                </td>
                <td className="py-3 px-3 text-center font-mono text-gray-600">{fmtStd(m.r2)}</td>
                <td className="py-3 px-3 text-center font-mono text-gray-600">{fmtStd(m.rmse)}</td>
                <td className="py-3 px-3 text-center font-mono text-gray-600">{fmtStd(m.mae)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* RF explicitly not evaluated */}
      <div className="mt-4 p-3 rounded-lg bg-amber-50 border border-amber-100">
        <p className="text-xs text-amber-700 leading-relaxed">
          <span className="font-semibold">Note:</span> The rigorous cross-validation
          results above are the Project Book reference values for the Neural Network
          configurations. The deployed Crop Yield models are Random Forest regressors,
          which were not evaluated with the same rigorous CV procedure, so no Random
          Forest cross-validation rows are reported here.
        </p>
      </div>
    </div>
  );
}

// ─── 3. Model Explainability ───────────────────────────────────────────────

function Explainability({ fi, fiData, variant, setVariant }) {
  return (
    <div className="glass-card p-5">
      <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
        <div>
          <h4 className="text-sm font-semibold text-gray-800">Model Explainability</h4>
          <p className="text-xs text-gray-400 mt-0.5">
            {fi?.type ? `${fi.type} :: native Random Forest feature_importances_` : 'Feature importance'}
          </p>
        </div>
        <VariantSelect value={variant} onChange={setVariant} />
      </div>

      {fi?.available === false ? (
        <div className="flex items-start gap-3 p-4 rounded-xl bg-amber-50 border border-amber-200">
          <AlertCircle size={18} className="text-amber-500 mt-0.5 shrink-0" />
          <div>
            <p className="text-sm font-medium text-amber-700">{fi.name} unavailable</p>
            <p className="text-xs text-amber-600 mt-0.5">{fi.reason}</p>
          </div>
        </div>
      ) : (
        <>
          <div className="h-[22rem] w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={fiData} layout="vertical" margin={{ top: 5, right: 30, bottom: 5, left: 20 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" horizontal={false} />
                <XAxis type="number" tick={{ fontSize: 11, fill: '#6b7280' }} />
                <YAxis type="category" dataKey="display" width={150} tick={{ fontSize: 11, fill: '#374151' }} />
                <Tooltip
                  contentStyle={{ borderRadius: '12px', border: '1px solid #e5e7eb', fontSize: '12px' }}
                  formatter={(value) => [Number(value).toFixed(4), 'Importance']}
                />
                <Bar dataKey="importance" name="Importance" radius={[0, 4, 4, 0]}>
                  {fiData.map((_, i) => (
                    <Cell key={i} fill={(VARIANT_COLORS[variant] || '#2563eb')} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>

          <p className="text-xs text-gray-500 leading-relaxed mt-3">
            Higher importance indicates a stronger contribution to the model&apos;s
            prediction. This measures association, not causation.
          </p>
        </>
      )}
    </div>
  );
}

// ─── Shared helpers ────────────────────────────────────────────────────────

function VariantSelect({ value, onChange }) {
  return (
    <select
      value={value}
      onChange={(e) => onChange(e.target.value)}
      className="px-3 py-2 border border-gray-200 rounded-lg text-sm bg-white focus:ring-2 focus:ring-blue-300 focus:outline-none"
      aria-label="Model variant"
    >
      {VARIANT_OPTIONS.map((v) => (
        <option key={v.id} value={v.id}>{v.name}</option>
      ))}
    </select>
  );
}

function MetricBox({ label, value }) {
  return (
    <div className="p-3 rounded-lg bg-gray-50">
      <p className="text-[11px] text-gray-500">{label}</p>
      <p className="text-lg font-bold font-mono text-gray-900">
        {value == null ? '—' : Number(value).toFixed(4)}
      </p>
    </div>
  );
}

function fmtStd(v) {
  if (!v || v.mean == null) return '—';
  if (v.std == null) return `${v.mean.toFixed(4)}`;
  return `${v.mean.toFixed(4)} ± ${v.std.toFixed(4)}`;
}
