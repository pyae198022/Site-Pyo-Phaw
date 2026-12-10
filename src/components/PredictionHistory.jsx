import React, { useCallback, useEffect, useState } from 'react';
import {
  History,
  RefreshCw,
  ChevronLeft,
  ChevronRight,
  Inbox,
  AlertCircle,
} from 'lucide-react';
import { fetchPredictionHistory, humanizeApiError } from '../services/apiService';
import { useAuth } from '../context/AuthContext';

const PAGE_SIZE = 10;

const TYPE_LABELS = {
  CROP_RECOMMENDATION: 'Crop Recommendation',
  YIELD_PREDICTION: 'Yield Prediction',
};

const STATUS_STYLES = {
  SUCCESS: 'bg-emerald-100 text-emerald-700',
  FAILED: 'bg-red-100 text-red-700',
  PENDING: 'bg-amber-100 text-amber-700',
};

function resultSummary(item) {
  const result = item.resultSnapshot;
  if (!result) return '—';
  if (result.predictedCrop) {
    const confidence =
      typeof result.confidence === 'number'
        ? ` · ${Math.round(result.confidence * 100)}%`
        : '';
    return `${result.predictedCrop}${confidence}`;
  }
  if (result.predictedYield != null) return `${result.predictedYield}`;
  if (result.predictedLevel) return `${result.predictedLevel}`;
  return '—';
}

function formatDate(value) {
  if (!value) return '—';
  try {
    return new Date(value).toLocaleString();
  } catch (e) {
    return value;
  }
}

export default function PredictionHistory() {
  const { token } = useAuth();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);

  const load = useCallback(
    async (targetPage) => {
      if (!token) {
        setError('Please sign in again to view your prediction history.');
        setData(null);
        setLoading(false);
        return;
      }
      setLoading(true);
      setError('');
      try {
        const result = await fetchPredictionHistory(targetPage, PAGE_SIZE);
        setData(result);
      } catch (err) {
        setError(humanizeApiError(err));
      } finally {
        setLoading(false);
      }
    },
    [token],
  );

  useEffect(() => {
    load(page);
  }, [page, load]);

  const items = (data && data.items) || [];
  const totalPages = (data && data.totalPages) || 0;
  const totalElements = (data && data.totalElements) || 0;

  return (
    <div className="p-6 lg:p-8 space-y-6 max-w-6xl">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-forest-100 text-forest-700 flex items-center justify-center">
            <History size={20} aria-hidden="true" />
          </div>
          <div>
            <h1 className="text-xl font-bold text-forest-900">Prediction History</h1>
            <p className="text-sm text-gray-500">
              {totalElements > 0
                ? `${totalElements} prediction${totalElements === 1 ? '' : 's'} recorded`
                : 'Your past crop and yield predictions'}
            </p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => load(page)}
          disabled={loading}
          className="inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium bg-forest-700 text-white hover:bg-forest-800 transition-colors disabled:opacity-50"
        >
          <RefreshCw size={16} className={loading ? 'animate-spin' : ''} aria-hidden="true" />
          Refresh
        </button>
      </div>

      {error && (
        <div className="flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          <AlertCircle size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <p>{error}</p>
        </div>
      )}

      {loading && !data && (
        <div className="rounded-2xl bg-white border border-gray-200 p-10 text-center text-sm text-gray-500">
          Loading predictions…
        </div>
      )}

      {!loading && !error && items.length === 0 && (
        <div className="rounded-2xl bg-white border border-gray-200 p-12 text-center">
          <div className="w-12 h-12 mx-auto rounded-full bg-gray-100 text-gray-400 flex items-center justify-center">
            <Inbox size={24} aria-hidden="true" />
          </div>
          <h2 className="mt-4 text-base font-semibold text-gray-700">No predictions yet</h2>
          <p className="mt-1 text-sm text-gray-500">
            Run a crop or yield prediction and it will appear here with its inputs and result.
          </p>
        </div>
      )}

      {items.length > 0 && (
        <div className="rounded-2xl bg-white border border-gray-200 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-gray-50 text-[11px] uppercase tracking-wider text-gray-500">
                <tr>
                  <th className="px-4 py-3 font-semibold">Type</th>
                  <th className="px-4 py-3 font-semibold">Status</th>
                  <th className="px-4 py-3 font-semibold">Model</th>
                  <th className="px-4 py-3 font-semibold">Result</th>
                  <th className="px-4 py-3 font-semibold">Created</th>
                  <th className="px-4 py-3 font-semibold text-right">Retries</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {items.map((item) => (
                  <tr key={item.id} className="hover:bg-gray-50/70">
                    <td className="px-4 py-3 font-medium text-forest-800 whitespace-nowrap">
                      {TYPE_LABELS[item.predictionType] || item.predictionType}
                    </td>
                    <td className="px-4 py-3">
                      <span
                        className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                          STATUS_STYLES[item.status] || 'bg-gray-100 text-gray-600'
                        }`}
                      >
                        {item.status}
                      </span>
                      {item.status === 'FAILED' && item.errorMessage && (
                        <p className="mt-1 max-w-[16rem] truncate text-xs text-red-600" title={item.errorMessage}>
                          {item.errorMessage}
                        </p>
                      )}
                    </td>
                    <td className="px-4 py-3 text-gray-600 whitespace-nowrap">
                      {item.modelVariant || '—'}
                    </td>
                    <td className="px-4 py-3 text-gray-800 font-medium whitespace-nowrap">
                      {resultSummary(item)}
                    </td>
                    <td className="px-4 py-3 text-gray-500 whitespace-nowrap">
                      {formatDate(item.createdAt)}
                    </td>
                    <td className="px-4 py-3 text-gray-500 text-right">{item.retryCount}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="flex items-center justify-between border-t border-gray-100 px-4 py-3">
            <p className="text-xs text-gray-500">
              Page {(data && data.page) + 1 || 1} of {Math.max(totalPages, 1)}
            </p>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => setPage((p) => Math.max(p - 1, 0))}
                disabled={loading || page === 0}
                className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg border border-gray-200 text-sm font-medium text-gray-600 hover:bg-gray-50 disabled:opacity-40 disabled:cursor-not-allowed"
              >
                <ChevronLeft size={16} aria-hidden="true" />
                Previous
              </button>
              <button
                type="button"
                onClick={() => setPage((p) => Math.min(p + 1, totalPages - 1))}
                disabled={loading || page >= totalPages - 1}
                className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg border border-gray-200 text-sm font-medium text-gray-600 hover:bg-gray-50 disabled:opacity-40 disabled:cursor-not-allowed"
              >
                Next
                <ChevronRight size={16} aria-hidden="true" />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
