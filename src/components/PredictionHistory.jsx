import React, { useCallback, useEffect, useState } from 'react';
import {
  RefreshCw,
  ChevronLeft,
  ChevronRight,
  AlertCircle,
  Sprout,
  Wheat,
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
        cls: 'bg-[#eff7f1] text-[#184c32] border-[#cde2d2]',
      };
    }
    if (status === 'FAILED') {
      return {
        label: t.history.statusFailed,
        cls: 'bg-[#fef4f4] text-[#8d1c1c] border-[#f4c7c7]',
      };
    }
    return {
      label: t.history.statusPending,
      cls: 'bg-[#fdf8eb] text-[#724b10] border-[#efe0b3]',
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
        title={t.history.title}
        subtitle={
          totalElements > 0 ? `${totalElements} ${t.history.countSuffix}` : t.history.subtitleEmpty
        }
        actions={
          <button
            type="button"
            onClick={() => load(page)}
            disabled={loading}
            className="btn-secondary"
          >
            <RefreshCw size={15} className={loading ? 'animate-spin' : ''} aria-hidden="true" />
            {t.history.refresh}
          </button>
        }
      />

      {error && (
        <div
          role="alert"
          className="flex items-start gap-2.5 rounded-xl border border-[#f4c7c7] bg-[#fef4f4] px-4 py-3 text-sm text-[#8d1c1c]"
        >
          <AlertCircle size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
          <p>{error}</p>
        </div>
      )}

      {loading && !data && (
        <div className="surface-card p-10 text-center text-sm font-medium text-[#515e54]">
          {t.history.loading}
        </div>
      )}

      {!loading && !error && items.length === 0 && (
        <div className="surface-card p-10 text-center">
          <p className="text-base font-semibold text-[#515e54]">{t.history.emptyTitle}</p>
        </div>
      )}

      {items.length > 0 && (
        <div className="space-y-4">
          <ul className="surface-card divide-y divide-[#ece9df]">
            {items.map((item) => {
              const isCrop = item.predictionType === 'CROP_RECOMMENDATION';
              const TypeIcon = isCrop ? Sprout : Wheat;
              const statusMeta = getStatusMeta(item.status);
              const input = item.inputSnapshot || {};
              const contextParts = [
                input.region ? getRegionLabel(input.region, lang) : null,
                input.cropType && !isCrop ? getCropLabel(input.cropType, lang) : null,
                input.sownAcre != null ? `${input.sownAcre} ${t.history.acres}` : null,
              ].filter(Boolean);

              return (
                <li
                  key={item.id}
                  className="p-4 sm:px-6 sm:py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                >
                  <div className="flex items-start gap-3.5 min-w-0">
                    <TypeIcon
                      size={20}
                      className={`mt-1 shrink-0 ${isCrop ? 'text-[#1b4d38]' : 'text-[#b46914]'}`}
                      aria-hidden="true"
                    />
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="text-xs font-medium text-[#515e54]">
                          {isCrop ? t.history.cropRec : t.history.yieldPred}
                        </span>
                        <span
                          className={`inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-semibold border ${statusMeta.cls}`}
                        >
                          {statusMeta.label}
                        </span>
                      </div>

                      <p className="mt-0.5 text-base sm:text-lg font-bold text-[#17231b]">
                        {renderResultSummary(item)}
                      </p>

                      {contextParts.length > 0 && (
                        <p className="mt-0.5 text-xs sm:text-sm text-[#515e54]">
                          {contextParts.join(' · ')}
                        </p>
                      )}

                      {item.status === 'FAILED' && item.errorMessage && (
                        <p className="mt-1 text-xs text-[#8d1c1c]">{item.errorMessage}</p>
                      )}
                    </div>
                  </div>

                  <p className="text-xs font-medium text-[#657268] sm:text-right shrink-0">
                    {formatDate(item.createdAt, lang)}
                  </p>
                </li>
              );
            })}
          </ul>

          <div className="flex items-center justify-between px-1">
            <p className="text-sm font-medium text-[#515e54]">
              {t.history.page} {((data && data.page) ?? 0) + 1} {t.history.of}{' '}
              {Math.max(totalPages, 1)}
            </p>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => setPage((p) => Math.max(p - 1, 0))}
                disabled={loading || page === 0}
                className="btn-secondary min-h-10 px-3 py-1.5 text-xs disabled:opacity-40"
              >
                <ChevronLeft size={15} aria-hidden="true" />
                {t.history.prev}
              </button>
              <button
                type="button"
                onClick={() => setPage((p) => Math.min(p + 1, totalPages - 1))}
                disabled={loading || page >= totalPages - 1}
                className="btn-secondary min-h-10 px-3 py-1.5 text-xs disabled:opacity-40"
              >
                {t.history.next}
                <ChevronRight size={15} aria-hidden="true" />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
