import React, { useState } from 'react';
import { ChevronDown, BarChart3 } from 'lucide-react';

export function humanizeFeature(name) {
  if (!name) return '';
  return String(name)
    .replace(/_/g, ' ')
    .replace(/\bAvg\b/gi, 'Avg')
    .replace(/\bId\b/gi, 'ID');
}

export function pct(value) {
  if (value == null || Number.isNaN(Number(value))) return null;
  const n = Number(value);
  const ratio = n > 1 ? n / 100 : n;
  return `${(ratio * 100).toFixed(1)}%`;
}

export function ModelQualitySection({ summary, children }) {
  const [open, setOpen] = useState(false);
  return (
    <div className="glass-card overflow-hidden">
      <button
        type="button"
        onClick={() => setOpen(v => !v)}
        className="w-full flex items-center gap-3 px-5 py-4 text-left hover:bg-gray-50/80 transition-colors"
        aria-expanded={open}
      >
        <BarChart3 size={16} className="text-gray-400 shrink-0" />
        <div className="min-w-0 flex-1">
          <p className="text-sm font-semibold text-gray-800">Model quality</p>
          <p className="text-xs text-gray-500 mt-0.5">
            {summary || 'Technical scores used for the data-mining report. Hidden by default.'}
          </p>
        </div>
        <ChevronDown
          size={18}
          className={`text-gray-400 shrink-0 transition-transform ${open ? 'rotate-180' : ''}`}
        />
      </button>
      {open && (
        <div className="px-5 pb-5 border-t border-gray-100 pt-4">
          {children}
        </div>
      )}
    </div>
  );
}

export function ImportanceList({ items }) {
  const rows = (items || []).filter(f => f && f.importance != null);
  if (rows.length === 0) {
    return <p className="text-sm text-gray-500">Feature importance is not available for this model.</p>;
  }
  return (
    <div className="space-y-3">
      {rows.map((f) => (
        <div key={f.feature} className="flex items-center gap-3">
          <span className="text-sm font-medium text-gray-700 w-36 sm:w-44 shrink-0 truncate" title={f.feature}>
            {humanizeFeature(f.feature)}
          </span>
          <div className="flex-1 h-2.5 bg-gray-100 rounded-full overflow-hidden">
            <div
              className="h-full rounded-full bg-forest-500"
              style={{ width: `${Math.min(100, Math.max(0, f.importance * 100))}%` }}
            />
          </div>
          <span className="text-xs font-mono font-semibold text-gray-600 w-12 text-right">
            {(f.importance * 100).toFixed(1)}%
          </span>
        </div>
      ))}
    </div>
  );
}
