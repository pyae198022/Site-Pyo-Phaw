import React, { useCallback, useEffect, useState } from 'react';
import { Newspaper, RefreshCw, Tag, AlertCircle, ExternalLink, Wheat } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { fetchNews } from '../services/newsService';
import PageHeader from './PageHeader';

function formatPrice(value, unit, lang) {
  const num = typeof value === 'number' ? value : Number(value);
  if (Number.isNaN(num)) return String(value ?? '');
  const formatted = num.toLocaleString(lang === 'my' ? 'my-MM' : 'en-US');
  return unit ? `${formatted} ${unit}` : formatted;
}

function priceGroup(key, label) {
  const k = (key || label || '').toLowerCase();
  if (/fertili|urea|dap|ပြောင်း|မြေဩဇာ/.test(k)) return 'fertilizer';
  if (/rice|paddy|ဆန်/.test(k)) return 'rice';
  if (/fuel|petrol|diesel|octane|crude|ဆီ/.test(k)) return 'fuel';
  return 'other';
}

function relativeDate(iso, lang) {
  if (!iso) return '';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return '';
  if (lang === 'my') {
    return d.toLocaleDateString('my-MM', { year: 'numeric', month: 'short', day: 'numeric' });
  }
  return d.toLocaleDateString('en-GB', { year: 'numeric', month: 'short', day: 'numeric' });
}

export function NewsList({ articles, limit, lang }) {
  const items = limit ? articles.slice(0, limit) : articles;
  if (!items.length) return null;
  return (
    <ul className="space-y-3">
      {items.map((a) => (
        <li key={a.url} className="border-b border-[#ece9df] last:border-0 pb-3 last:pb-0">
          <a
            href={a.url}
            target="_blank"
            rel="noopener noreferrer"
            className="group block"
          >
            <div className="flex items-start gap-2">
              <p className="flex-1 text-[15px] font-semibold text-[#17231b] leading-snug group-hover:text-[#1b4d38]">
                {a.title}
              </p>
              <ExternalLink size={14} className="mt-1 shrink-0 text-[#9aa39c] group-hover:text-[#1b4d38]" aria-hidden="true" />
            </div>
            {a.summary && (
              <p className="mt-1 text-sm text-[#515e54] leading-relaxed line-clamp-2">{a.summary}</p>
            )}
            <p className="mt-1.5 flex flex-wrap items-center gap-x-2 text-xs text-[#657268]">
              <span>{a.source}</span>
              {a.publishedAt && <span aria-hidden="true">·</span>}
              {a.publishedAt && <time dateTime={a.publishedAt}>{relativeDate(a.publishedAt, lang)}</time>}
            </p>
          </a>
        </li>
      ))}
    </ul>
  );
}

export function PriceBoard({ prices, lang, t, limit = 12 }) {
  const items = prices.slice(0, limit);
  if (!items.length) return null;
  const groups = { fertilizer: [], rice: [], fuel: [], other: [] };
  for (const p of items) groups[priceGroup(p.key, p.label)].push(p);

  const groupMeta = [
    { id: 'fertilizer', label: t.news.groups.fertilizer },
    { id: 'rice', label: t.news.groups.rice },
    { id: 'fuel', label: t.news.groups.fuel },
    { id: 'other', label: t.news.groups.other },
  ].filter((g) => groups[g.id].length);

  return (
    <div className="space-y-4">
      {groupMeta.map(({ id, label }) => (
        <div key={id}>
          <h3 className="text-sm font-bold text-[#1b4d38] mb-2 flex items-center gap-1.5">
            <Tag size={13} aria-hidden="true" />
            {label}
          </h3>
          <ul className="divide-y divide-[#ece9df]">
            {groups[id].map((p, i) => (
              <li key={`${p.key || p.label}-${i}`} className="py-2.5 flex items-start justify-between gap-3">
                <div className="min-w-0">
                  <p className="text-sm font-medium text-[#17231b]">{p.label}</p>
                  <p className="text-xs text-[#657268] mt-0.5">
                    {[p.location, p.observedOn].filter(Boolean).join(' · ')}
                  </p>
                </div>
                <div className="text-right shrink-0">
                  <p className="text-sm font-bold text-[#17231b] tabular-nums">
                    {formatPrice(p.value, p.unit, lang)}
                  </p>
                  {p.source && (
                    <p className="text-[11px] text-[#657268] mt-0.5">{p.source}</p>
                  )}
                </div>
              </li>
            ))}
          </ul>
        </div>
      ))}
    </div>
  );
}

export function NewsCardPreview({ onNavigate, limit = 3 }) {
  const { t, lang } = useLanguage();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const payload = await fetchNews();
        if (!cancelled) setData(payload);
      } catch {
        if (!cancelled) setData({ articles: [], prices: [], errors: ['fetch'] });
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  const articles = data?.articles || [];

  return (
    <section aria-labelledby="news-card-title" className="surface-card p-5">
      <div className="flex items-start justify-between gap-3 mb-3">
        <div className="flex items-center gap-2.5 min-w-0">
          <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#e8f0eb] text-[#1b4d38]">
            <Newspaper size={18} aria-hidden="true" />
          </span>
          <div className="min-w-0">
            <h2 id="news-card-title" className="text-base font-bold text-[#17231b] truncate">
              {t.news.cardTitle}
            </h2>
            <p className="text-xs text-[#657268] truncate">{t.news.cardSubtitle}</p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => onNavigate?.('news')}
          className="btn-secondary shrink-0 min-h-9 px-3 py-1.5 text-xs"
        >
          {t.news.seeAll}
        </button>
      </div>

      {loading && (
        <div className="space-y-2" aria-busy="true">
          <div className="skeleton h-4 w-3/4 rounded" />
          <div className="skeleton h-4 w-1/2 rounded" />
          <div className="skeleton h-4 w-2/3 rounded" />
        </div>
      )}

      {!loading && !articles.length && (
        <p className="text-sm text-[#515e54]">{t.news.empty}</p>
      )}

      {!loading && articles.length > 0 && (
        <NewsList articles={articles} limit={limit} lang={lang} />
      )}
    </section>
  );
}

export default function NewsPage() {
  const { t, lang } = useLanguage();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState('');

  const load = useCallback(async ({ refresh = false } = {}) => {
    if (refresh) setRefreshing(true);
    setError('');
    try {
      const payload = await fetchNews({ refresh });
      setData(payload);
      if (payload?.errors?.length) setError(t.news.partialError);
    } catch {
      setError(t.news.loadError);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, [t]);

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const articles = data?.articles || [];
  const prices = data?.prices || [];

  return (
    <div className="page-shell">
      <PageHeader
        title={t.news.pageTitle}
        subtitle={t.news.pageSubtitle}
        actions={
          <button
            type="button"
            onClick={() => load({ refresh: true })}
            disabled={refreshing || loading}
            className="btn-secondary min-h-10 px-3.5 py-2 text-sm inline-flex items-center gap-2"
          >
            <RefreshCw size={15} className={refreshing ? 'animate-spin' : ''} aria-hidden="true" />
            {t.news.refresh}
          </button>
        }
      />

      {error && (
        <div role="alert" className="flex items-start gap-2.5 rounded-xl border border-[#f4c7c7] bg-[#fef4f4] px-3.5 py-3 text-sm text-[#8d1c1c]">
          <AlertCircle size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
          <span>{error}</span>
        </div>
      )}

      {loading && (
        <div className="space-y-3" aria-busy="true">
          <div className="skeleton h-28 w-full rounded-2xl" />
          <div className="skeleton h-40 w-full rounded-2xl" />
        </div>
      )}

      {!loading && (
        <div className="grid gap-5 lg:grid-cols-2 items-start">
          <section aria-labelledby="news-articles-title" className="surface-card p-5">
            <h2 id="news-articles-title" className="text-lg font-bold text-[#17231b] mb-4 flex items-center gap-2">
              <Newspaper size={18} className="text-[#1b4d38]" aria-hidden="true" />
              {t.news.articlesTitle}
            </h2>
            {articles.length ? (
              <NewsList articles={articles} lang={lang} />
            ) : (
              <p className="text-sm text-[#515e54]">{t.news.empty}</p>
            )}
          </section>

          <section aria-labelledby="news-prices-title" className="surface-card p-5">
            <h2 id="news-prices-title" className="text-lg font-bold text-[#17231b] mb-4 flex items-center gap-2">
              <Wheat size={18} className="text-[#b45309]" aria-hidden="true" />
              {t.news.pricesTitle}
            </h2>
            {prices.length ? (
              <PriceBoard prices={prices} lang={lang} t={t} limit={16} />
            ) : (
              <p className="text-sm text-[#515e54]">{t.news.pricesEmpty}</p>
            )}
            <p className="mt-4 pt-3 border-t border-[#ece9df] text-[11px] leading-relaxed text-[#657268]">
              {t.news.priceDisclaimer}
            </p>
          </section>
        </div>
      )}

      {data?.sources && (
        <p className="text-xs text-[#657268] flex flex-wrap gap-x-3 gap-y-1">
          <a href={data.sources.voa} target="_blank" rel="noopener noreferrer" className="underline underline-offset-2 hover:text-[#1b4d38]">
            VOA လယ်ယာစီးပွား
          </a>
          <a href={data.sources.mei} target="_blank" rel="noopener noreferrer" className="underline underline-offset-2 hover:text-[#1b4d38]">
            MEI Price Desk
          </a>
        </p>
      )}
    </div>
  );
}
