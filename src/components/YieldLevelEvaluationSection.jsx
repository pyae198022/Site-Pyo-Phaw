import React, { useEffect, useMemo, useState } from 'react';
import {
  LineChart, Line, ResponsiveContainer, XAxis, YAxis, Tooltip,
  CartesianGrid, Legend,
} from 'recharts';
import { AlertCircle, Loader2 } from 'lucide-react';
import {
  getYieldLevelRoc,
  getYieldLevelCrossValidation,
  humanizeApiError,
} from '../services/apiService';

const VARIANT_COLORS = {
  feature_engineering: '#2563eb',
  advanced: '#16a34a',
};

const VARIANT_NAMES = {
  feature_engineering: 'Selected-FE MLP',
  advanced: 'Model 3 (Assoc+Seq) MLP',
};

// Project Book reference AUCs (Sections 4.2.2.2 / 4.2.3.3). These are the
// documented values from the completed training runs; the deployed artifacts
// are separate MLP runs and are recomputed live, so both are shown.
const BOOK_AUC = {
  feature_engineering: 0.9604,
  advanced: 0.9690,
};

export default function YieldLevelEvaluationSection() {
  const [feRoc, setFeRoc] = useState(null);
  const [advRoc, setAdvRoc] = useState(null);
  const [cv, setCv] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);
    Promise.all([
      getYieldLevelRoc('feature_engineering'),
      getYieldLevelRoc('advanced'),
      getYieldLevelCrossValidation(42, 5),
    ])
      .then(([fe, adv, cvData]) => {
        if (!active) return;
        setFeRoc(fe);
        setAdvRoc(adv);
        setCv(cvData);
        setLoading(false);
      })
      .catch((e) => {
        if (!active) return;
        setError(humanizeApiError(e));
        setLoading(false);
      });
    return () => { active = false; };
  }, []);

  const chartData = useMemo(() => {
    const fe = feRoc?.curve || {};
    const adv = advRoc?.curve || {};
    const len = Math.max(fe.fpr?.length || 0, adv.fpr?.length || 0);
    if (!len) return [];
    const rows = [];
    for (let i = 0; i < len; i++) {
      rows.push({
        fpr: fe.fpr?.[i] ?? adv.fpr?.[i],
        fe_tpr: fe.tpr?.[i] ?? null,
        adv_tpr: adv.tpr?.[i] ?? null,
      });
    }
    // Sort ascending in FPR so the ROC line draws left-to-right.
    rows.sort((a, b) => a.fpr - b.fpr);
    return rows;
  }, [feRoc, advRoc]);

  if (loading) {
    return (
      <div className="glass-card p-8 flex flex-col items-center justify-center gap-3">
        <Loader2 size={26} className="text-blue-500 animate-spin" />
        <p className="text-sm text-gray-500">Loading Yield Level evaluation...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex items-start gap-3 p-4 rounded-xl bg-red-50 border border-red-200">
        <AlertCircle size={18} className="text-red-500 mt-0.5 shrink-0" />
        <div>
          <p className="text-sm font-medium text-red-700">Yield Level evaluation unavailable</p>
          <p className="text-xs text-red-600 mt-0.5">{error}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-5">
      {/* Header */}
      <div>
        <h3 className="text-lg font-bold text-gray-900">Yield Level — ROC / AUC &amp; Cross-Validation</h3>
        <p className="text-sm font-medium text-gray-500">Crop Yield Level (binary: High / Low)</p>
        <p className="text-xs text-gray-400 mt-1">ROC: 495 test samples · 2023 hold-out · standard binary (pos_label=High)</p>
        <p className="text-xs text-gray-400 mt-0.5">CV: 5-Fold Stratified · 2012–2022 training data only · Accuracy / Precision / Recall / F1 / ROC-AUC (Mean ± Std)</p>
      </div>

      {/* Methodology note */}
      <p className="text-xs text-gray-500 leading-relaxed">
        <span className="font-semibold text-gray-600">Evaluation note:</span> Yield Level is a binary
        classification, so ROC uses the standard binary definition (pos_label=High), not One-vs-Rest
        (which is used only for the 33-class Crop Type task). ROC/AUC curves are computed live from the
        deployed MLP artifacts on the real 2023 hold-out test set; CV re-fits the documented MLP per
        stratified training fold on the 2012–2022 data (2023 excluded). The baseline model is not
        evaluated because its inputs are target-derived leakage (Harvested_Acre, Production_Ton).
      </p>

      {/* ROC summary cards */}
      <div className="grid sm:grid-cols-2 gap-4">
        {[
          { key: 'feature_engineering', roc: feRoc },
          { key: 'advanced', roc: advRoc },
        ].map(({ key, roc }) => (
          <div key={key} className="glass-card p-4">
            <div className="flex items-center gap-2 mb-3">
              <div className="w-3 h-3 rounded-full" style={{ backgroundColor: VARIANT_COLORS[key] }} />
              <span className="text-sm font-semibold text-gray-800">{VARIANT_NAMES[key]}</span>
            </div>
            <div className="grid grid-cols-3 gap-2">
              <Metric label="Test AUC" value={roc?.available ? roc.auc : null} />
              <Metric label="Book AUC" value={BOOK_AUC[key]} />
              <Metric label="Test rows" value={roc?.available ? roc.n_test : null} plain />
            </div>
          </div>
        ))}
      </div>

      {/* ROC chart */}
      <div className="glass-card p-5">
        <h4 className="text-sm font-semibold text-gray-800 mb-4">ROC Curve — High vs Low</h4>
        <div className="h-[26rem] w-full">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={chartData} margin={{ top: 5, right: 20, bottom: 5, left: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
              <XAxis dataKey="fpr" type="number" domain={[0, 1]} tickFormatter={(v) => Number(v).toFixed(1)}
                tick={{ fontSize: 11, fill: '#6b7280' }} label={{ value: 'False Positive Rate', position: 'insideBottom', offset: -5, fontSize: 11, fill: '#6b7280' }} />
              <YAxis type="number" domain={[0, 1]} tickFormatter={(v) => Number(v).toFixed(1)}
                tick={{ fontSize: 11, fill: '#6b7280' }} label={{ value: 'True Positive Rate', angle: -90, position: 'insideLeft', offset: 10, fontSize: 11, fill: '#6b7280' }} />
              <Tooltip contentStyle={{ borderRadius: '12px', border: '1px solid #e5e7eb', fontSize: '12px' }}
                formatter={(value, name) => [Number(value).toFixed(3), name === 'fe_tpr' ? 'Selected-FE TPR' : 'Model 3 TPR']} />
              <Legend wrapperStyle={{ fontSize: '11px' }} />
              <Line type="monotone" dataKey="fe_tpr" name="Selected-FE MLP" stroke={VARIANT_COLORS.feature_engineering}
                strokeWidth={2} dot={false} />
              <Line type="monotone" dataKey="adv_tpr" name="Model 3 (Assoc+Seq)" stroke={VARIANT_COLORS.advanced}
                strokeWidth={2} dot={false} />
            </LineChart>
          </ResponsiveContainer>
        </div>
        <p className="text-xs text-gray-500 mt-3">
          Deployed-test AUC — Selected-FE: {fmtAuc(feRoc?.available ? feRoc.auc : null)} ·
          Model 3: {fmtAuc(advRoc?.available ? advRoc.auc : null)}
        </p>
      </div>

      {/* Cross-validation table */}
      <CrossValidationTable cv={cv} />

      {/* Baseline unavailability note */}
      <div className="flex items-start gap-3 p-4 rounded-xl bg-amber-50 border border-amber-200">
        <AlertCircle size={18} className="text-amber-500 mt-0.5 shrink-0" />
        <div>
          <p className="text-sm font-medium text-amber-700">Baseline not evaluated</p>
          <p className="text-xs text-amber-600 mt-0.5">
            The Baseline MLP's feature set includes Harvested_Acre and Production_Ton, whose ratio
            directly defines Crop_Yield (target leakage), and its artifact is guarded. Its test AUC /
            CV row cannot be computed without fabricating inputs, so it is not reported.
          </p>
        </div>
      </div>
    </div>
  );
}

function Metric({ label, value, plain }) {
  return (
    <div className="p-2 rounded-lg bg-gray-50">
      <p className="text-[11px] text-gray-500">{label}</p>
      <p className={`text-base font-bold font-mono text-gray-900 ${plain ? '' : 'text-base'}`}>
        {value == null ? '—' : plain ? String(value) : Number(value).toFixed(4)}
      </p>
    </div>
  );
}

function CrossValidationTable({ cv }) {
  const rows = cv?.models || [];
  if (!rows.length) {
    return (
      <div className="glass-card p-5">
        <h4 className="text-sm font-semibold text-gray-800 mb-2">Cross-Validation (5-Fold Stratified)</h4>
        <p className="text-xs text-gray-400">No cross-validation data available.</p>
      </div>
    );
  }

  const header = ['Model', 'Accuracy', 'Precision', 'Recall', 'F1-score', 'ROC-AUC'];
  const cellKey = ['accuracy', 'precision', 'recall', 'f1', 'roc_auc'];

  return (
    <div className="glass-card p-5 overflow-x-auto">
      <div className="flex items-center justify-between mb-3">
        <div>
          <h4 className="text-sm font-semibold text-gray-800">Cross-Validation (5-Fold Stratified)</h4>
          <p className="text-xs text-gray-400 mt-0.5">
            Trained on 2012–2022 only (2023 hold-out excluded) · Mean ± Std across folds · re-fitted MLP per fold
          </p>
        </div>
      </div>

      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-gray-200">
            {header.map((h, i) => (
              <th key={i} className={`py-2.5 px-3 font-semibold text-gray-700 ${i === 0 ? 'text-left' : 'text-center'}`}>{h}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((r) => (
            <React.Fragment key={r.variant}>
              <tr className="border-b border-gray-50">
                <td className="py-2.5 px-3 font-medium text-gray-700">
                  <span className="flex items-center gap-2">
                    <span className="w-2.5 h-2.5 rounded-full inline-block" style={{ backgroundColor: VARIANT_COLORS[r.variant] }} />
                    {r.label}
                  </span>
                </td>
                {cellKey.map((k) => (
                  <td key={k} className="py-2.5 px-3 text-center">
                    <span className="font-mono font-semibold text-xs text-gray-800">
                      {fmtMeanStd(r[k])}
                    </span>
                  </td>
                ))}
              </tr>
              <tr className="border-b border-gray-100 bg-gray-50/60">
                <td className="py-2 px-3 pl-8 text-xs text-gray-500">Project Book (Table 4.9)</td>
                {cellKey.map((k) => (
                  <td key={k} className="py-2 px-3 text-center">
                    <span className="font-mono text-[11px] text-gray-400">
                      {fmtRef(r.project_book_reference?.[k])}
                    </span>
                  </td>
                ))}
              </tr>
            </React.Fragment>
          ))}
          {rows.length === 0 && (
            <tr><td colSpan="6" className="py-6 text-center text-sm text-gray-400">No CV rows.</td></tr>
          )}
        </tbody>
      </table>
      <p className="text-[11px] text-gray-400 mt-3">
        CV values are the actual computed results from re-fitting the documented MLP per stratified fold.
        They are compared to, not fitted to, the Project Book reference.
      </p>
    </div>
  );
}

function fmtMeanStd(v) {
  if (!v || v.mean == null) return '—';
  if (Number.isInteger(v.mean) || v.mean >= 10) {
    return `${v.mean.toFixed(2)} ± ${v.std.toFixed(2)}`;
  }
  return `${v.mean.toFixed(4)} ± ${v.std.toFixed(4)}`;
}

function fmtRef(v) {
  if (!Array.isArray(v) || v[0] == null) return '—';
  if (v[0] >= 10) return `${v[0].toFixed(2)} ± ${v[1].toFixed(2)}`;
  return `${v[0].toFixed(4)} ± ${v[1].toFixed(4)}`;
}

function fmtAuc(v) {
  return v == null ? '—' : Number(v).toFixed(4);
}