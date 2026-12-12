import React, { useCallback, useEffect, useState } from 'react';
import {
  History,
  RefreshCw,
  ChevronLeft,
  ChevronRight,
  Inbox,
  AlertCircle,
  Sprout,
  Wheat,
  CheckCircle2,
  Clock,
  XCircle,
} from 'lucide-react';
import { fetchPredictionHistory, humanizeApiError } from '../services/apiService';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { getCropLabel, getRegionLabel } from '../i18n/translations';
import PageHeader from './PageHeader';

const PAGE_SIZE = 10;

function formatDate(value, lang) {
  if (!value) return '—';
  try {
    return new Date(value).toLocaleDateString(lang === 'my' ? 'my-MM' : 'en', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  } catch {
    return value;
  }
}

export default function PredictionHistory() {
  const { token } = useAuth();
  const { t, lang } = useLanguage();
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

  const getStatusMeta = (status) => {
    if (status === 'SUCCESS') {
      return {
        label: t.history.statusSuccess,
        cls: 'bg-emerald-50 text-emerald-800 border-emerald-200',
        Icon: CheckCircle2,
      };
    }
    if (status === 'FAILED') {
      return {
        label: t.history.statusFailed,
        cls: 'bg-red-50 text-red-800 border-red-200',
        Icon: XCircle,
      };
    }
    return {
      label: t.history.statusPending,
      cls: 'bg-amber-50 text-amber-800 border-amber-200',
      Icon: Clock,
    };
  };

  const renderResultSummary = (item) => {
    const result = item.resultSnapshot;
    if (!result) return '—';
    if (result.predictedCrop) {
      const confidence =
        typeof result.confidence === 'number'
          ? ` · ${Math.round(result.confidence > 1 ? result.confidence : result.confidence * 100)}%`
          : '';
      return `${getCropLabel(result.predictedCrop, lang)}${confidence}`;
    }
    if (result.predictedYield != null) {
      return `${Number(result.predictedYield).toFixed(1)} ${t.results.tonsUnit}`;
    }
    if (result.predictedLevel) return result.predictedLevel;
    return '—';
  };

  return (
    <div className="page-shell">
      <PageHeader
        icon={History}
        title={t.history.title}
        subtitle={
          totalElements > 0
            ? `${totalElements} ${t.history.countSuffix}`
            : t.history.subtitleEmpty
        }
        gradient="from-[#5b3b30] to-[#87553f]"
        actions={
          <button
            type="button"
            onClick={() => load(page)}
            disabled={loading}
            className="btn-secondary inline-flex items-center gap-2 text-sm py-2.5 px-4"
          >
            <RefreshCw size={16} className={loading ? 'animate-spin' : ''} aria-hidden="true" />
            {t.history.refresh}
          </button>
        }
      />

      {error && (
        <div
          role="alert"
          className="flex items-start gap-3 rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
        >
          <AlertCircle size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <p>{error}</p>
        </div>
      )}

      {loading && !data && (
        <div className="glass-card p-10 text-center text-base font-medium text-gray-700">
          {t.history.loading}
        </div>
      )}

      {!loading && !error && items.length === 0 && (
        <div className="glass-card p-10 sm:p-12 text-center">
          <div className="w-14 h-14 mx-auto rounded-2xl bg-[#f4f6ef] text-gray-500 flex items-center justify-center">
            <Inbox size={26} aria-hidden="true" />
          </div>
          <h2 className="mt-4 text-lg font-bold text-gray-900">{t.history.emptyTitle}</h2>
          <p className="mt-1.5 text-sm text-gray-600 max-w-md mx-auto leading-relaxed">
            {t.history.emptyBody}
          </p>
        </div>
      )}

      {items.length > 0 && (
        <div className="space-y-4">
          <ul className="space-y-3">
            {items.map((item) => {
              const isCrop = item.predictionType === 'CROP_RECOMMENDATION';
              const TypeIcon = isCrop ? Sprout : Wheat;
              const statusMeta = getStatusMeta(item.status);
              const StatusIcon = statusMeta.Icon;
              const input = item.inputSnapshot || {};
              const contextParts = [
                input.region ? getRegionLabel(input.region, lang) : null,
                input.cropType && !isCrop ? getCropLabel(input.cropType, lang) : null,
                input.sownAcre != null ? `${input.sownAcre} ${t.history.acres}` : null,
              ].filter(Boolean);

              return (
                <li
                  key={item.id}
                  className="glass-card p-4 sm:p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
                >
                  <div className="flex items-start gap-3.5 min-w-0">
                    <span
                      className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl ${
                        isCrop ? 'bg-[#e7f3eb] text-[#164b36]' : 'bg-[#fdf1d6] text-[#8c4f0d]'
                      }`}
                      aria-hidden="true"
                    >
                      <TypeIcon size={22} />
                    </span>
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="text-xs font-bold text-gray-600">
                          {isCrop ? t.history.cropRec : t.history.yieldPred}
                        </span>
                        <span
                          className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold border ${statusMeta.cls}`}
                        >
                          <StatusIcon size={12} aria-hidden="true" />
                          {statusMeta.label}
                        </span>
                      </div>

                      <p className="mt-1 text-lg font-bold text-gray-900">
                        {renderResultSummary(item)}
                      </p>

                      {contextParts.length > 0 && (
                        <p className="mt-1 text-xs sm:text-sm text-gray-600">
                          {contextParts.join(' · ')}
                        </p>
                      )}

                      {item.status === 'FAILED' && item.errorMessage && (
                        <p className="mt-1 text-xs text-red-700">{item.errorMessage}</p>
                      )}
                    </div>
                  </div>

                  <p className="text-xs font-medium text-gray-600 sm:text-right shrink-0">
                    {formatDate(item.createdAt, lang)}
                  </p>
                </li>
              );
            })}
          </ul>

          <div className="glass-card flex items-center justify-between px-4 sm:px-5 py-3.5">
            <p className="text-sm font-medium text-gray-700">
              {t.history.page} {((data && data.page) ?? 0) + 1} {t.history.of}{' '}
              {Math.max(totalPages, 1)}
            </p>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => setPage((p) => Math.max(p - 1, 0))}
                disabled={loading || page === 0}
                className="inline-flex min-h-11 items-center gap-1 px-3.5 rounded-xl border border-[#cfd5c7] bg-white text-sm font-semibold text-gray-800 hover:bg-gray-50 disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer"
              >
                <ChevronLeft size={16} aria-hidden="true" />
                {t.history.prev}
              </button>
              <button
                type="button"
                onClick={() => setPage((p) => Math.min(p + 1, totalPages - 1))}
                disabled={loading || page >= totalPages - 1}
                className="inline-flex min-h-11 items-center gap-1 px-3.5 rounded-xl border border-[#cfd5c7] bg-white text-sm font-semibold text-gray-800 hover:bg-gray-50 disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer"
              >
                {t.history.next}
                <ChevronRight size={16} aria-hidden="true" />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
