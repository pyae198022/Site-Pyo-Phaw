import React, { useCallback, useEffect, useState } from 'react';
import {
  BookOpen,
  Search,
  AlertCircle,
  RefreshCw,
  ChevronLeft,
  ChevronRight,
  Sprout,
  MapPin,
  CalendarDays,
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import {
  fetchCropGuides,
  fetchCrops,
  fetchMyCrops,
  fetchRegions,
} from '../services/apiService';
import { getCropLabel, getRegionLabel } from '../i18n/translations';
import PageHeader from './PageHeader';

const SEASONS = ['RAINY', 'SUMMER', 'WINTER'];

function useDebounced(value, delay) {
  const [debounced, setDebounced] = useState(value);
  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delay);
    return () => clearTimeout(timer);
  }, [value, delay]);
  return debounced;
}

function formatDate(iso, lang) {
  if (!iso) return '';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return '';
  return d.toLocaleDateString(lang === 'my' ? 'my-MM' : 'en-GB', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function GuideCard({ guide, lang, t, onOpen }) {
  const seasonLabel = t.cropGuides.seasons[guide.season] || guide.season || '';
  const regionLabel = guide.regionId
    ? getRegionLabel(guide.regionName, lang)
    : t.cropGuides.generalRegion;
  const difficulty = t.cropGuides.difficultyLevels[guide.difficultyLevel] || guide.difficultyLevel;

  return (
    <li className="surface-card p-5 flex flex-col">
      <div className="flex items-start gap-3.5">
        <span className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-[#e8f0eb] text-[#1b4d38]">
          <Sprout size={20} aria-hidden="true" />
        </span>
        <div className="min-w-0 flex-1">
          <p className="text-xs font-semibold text-[#1b4d38]">
            {getCropLabel(guide.cropName, lang)}
          </p>
          <h2 className="mt-0.5 text-base font-bold text-[#17231b] leading-snug">{guide.title}</h2>
        </div>
      </div>

      {guide.description && (
        <p className="mt-3 text-sm text-[#515e54] leading-relaxed line-clamp-2">
          {guide.description}
        </p>
      )}

      <div className="mt-3 flex flex-wrap gap-x-4 gap-y-1.5 text-xs text-[#657268]">
        {seasonLabel && (
          <span className="inline-flex items-center gap-1">
            <CalendarDays size={13} aria-hidden="true" />
            {seasonLabel}
          </span>
        )}
        <span className="inline-flex items-center gap-1">
          <MapPin size={13} aria-hidden="true" />
          {regionLabel}
        </span>
        {difficulty && <span>{difficulty}</span>}
        {guide.publishedAt && (
          <time dateTime={guide.publishedAt}>
            {t.cropGuides.publishedAt} {formatDate(guide.publishedAt, lang)}
          </time>
        )}
      </div>

      <div className="mt-4 pt-3 border-t border-[#ece9df] flex justify-end">
        <button
          type="button"
          onClick={() => onOpen?.(guide.id)}
          className="btn-secondary min-h-9 px-3.5 py-1.5 text-sm inline-flex items-center gap-1.5 cursor-pointer"
        >
          <BookOpen size={15} aria-hidden="true" />
          {t.cropGuides.viewGuide}
        </button>
      </div>
    </li>
  );
}

export function GuidesCardPreview({ onNavigate, limit = 3 }) {
  const { t, lang } = useLanguage();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const payload = await fetchCropGuides({ page: 0, size: limit, lang });
        if (!cancelled) setItems(payload?.items || []);
      } catch {
        if (!cancelled) setItems([]);
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [lang]);

  return (
    <section aria-labelledby="guides-card-title" className="surface-card p-5">
      <div className="flex items-start justify-between gap-3 mb-3">
        <div className="flex items-center gap-2.5 min-w-0">
          <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#e8f0eb] text-[#1b4d38]">
            <BookOpen size={18} aria-hidden="true" />
          </span>
          <div className="min-w-0">
            <h2 id="guides-card-title" className="text-base font-bold text-[#17231b] truncate">
              {t.cropGuides.pageTitle}
            </h2>
            <p className="text-xs text-[#657268] truncate">{t.cropGuides.pageSubtitle}</p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => onNavigate?.('cropGuides')}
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

      {!loading && !items.length && (
        <p className="text-sm text-[#515e54]">{t.cropGuides.empty}</p>
      )}

      {!loading && items.length > 0 && (
        <ul className="space-y-3">
          {items.map((g) => (
            <li key={g.id} className="border-b border-[#ece9df] last:border-0 pb-3 last:pb-0">
              <button
                type="button"
                onClick={() => onNavigate?.('cropGuides')}
                className="group text-left w-full cursor-pointer"
              >
                <p className="text-[15px] font-semibold text-[#17231b] leading-snug group-hover:text-[#1b4d38]">
                  {g.title}
                </p>
                <p className="mt-1 text-xs text-[#657268]">
                  {getCropLabel(g.cropName, lang)}
                  {g.season && ` · ${t.cropGuides.seasons[g.season] || g.season}`}
                </p>
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

export default function CropGuidesPage({ onOpenGuide }) {
  const { t, lang } = useLanguage();
  const [search, setSearch] = useState('');
  const debouncedSearch = useDebounced(search, 350);
  const [cropId, setCropId] = useState('');
  const [season, setSeason] = useState('');
  const [regionId, setRegionId] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [crops, setCrops] = useState([]);
  const [regions, setRegions] = useState([]);
  const [myCrops, setMyCrops] = useState([]);
  const [myGuides, setMyGuides] = useState(null);

  const size = 10;

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const [cropList, regionList] = await Promise.all([fetchCrops(), fetchRegions()]);
        if (!cancelled) {
          setCrops(Array.isArray(cropList) ? cropList : []);
          setRegions(Array.isArray(regionList) ? regionList : []);
        }
      } catch {
        // Filter options are non-critical; list still works without them.
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const list = await fetchMyCrops();
        if (!cancelled) setMyCrops(Array.isArray(list) ? list : []);
      } catch {
        // Personalization is non-critical; the plain list still works.
        if (!cancelled) setMyCrops([]);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    if (myCrops.length === 0) {
      setMyGuides([]);
      return undefined;
    }
    let cancelled = false;
    (async () => {
      try {
        const payload = await fetchCropGuides({
          page: 0,
          size: 50,
          cropIds: myCrops.map((c) => c.cropId),
          lang,
        });
        if (!cancelled) setMyGuides(payload?.items || []);
      } catch {
        if (!cancelled) setMyGuides([]);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [myCrops, lang]);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const payload = await fetchCropGuides({
        page,
        size,
        search: debouncedSearch,
        cropId,
        season,
        regionId,
        lang,
      });
      setData(payload);
    } catch {
      setError(t.cropGuides.loadError);
    } finally {
      setLoading(false);
    }
  }, [page, debouncedSearch, cropId, season, regionId, lang, t]);

  useEffect(() => {
    load();
  }, [load]);

  const resetAnd = (setter) => (value) => {
    setter(value);
    setPage(0);
  };

  const totalPages = data?.totalPages || 0;
  const items = data?.items || [];

  const selectClass =
    'min-h-10 rounded-xl border border-[#e4e1d8] bg-white px-3 text-sm text-[#17231b] focus:outline-none focus:ring-2 focus:ring-[#1b4d38]/20 cursor-pointer';

  return (
    <div className="page-shell">
      <PageHeader
        title={t.cropGuides.pageTitle}
        subtitle={t.cropGuides.pageSubtitle}
        actions={
          <button
            type="button"
            onClick={load}
            disabled={loading}
            className="btn-secondary min-h-10 px-3.5 py-2 text-sm inline-flex items-center gap-2"
          >
            <RefreshCw size={15} className={loading ? 'animate-spin' : ''} aria-hidden="true" />
            {t.cropGuides.refresh}
          </button>
        }
      />

      {myCrops.length > 0 && (
        <section aria-labelledby="my-crops-title" className="surface-card p-4 space-y-3">
          <div className="flex items-center gap-2.5">
            <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#e8f0eb] text-[#1b4d38]">
              <Sprout size={18} aria-hidden="true" />
            </span>
            <div className="min-w-0">
              <h2 id="my-crops-title" className="text-base font-bold text-[#17231b]">
                {t.cropGuides.myCropsTitle}
              </h2>
              <p className="text-xs text-[#657268]">{t.cropGuides.myCropsSubtitle}</p>
            </div>
          </div>
          <ul className="flex flex-wrap gap-2">
            {myCrops.map((c) => {
              const active = cropId === c.cropId;
              return (
                <li key={c.cropId}>
                  <button
                    type="button"
                    aria-pressed={active}
                    onClick={() => resetAnd(setCropId)(active ? '' : c.cropId)}
                    className={
                      'min-h-9 rounded-full border px-3.5 py-1.5 text-sm inline-flex items-center gap-1.5 cursor-pointer transition-colors ' +
                      (active
                        ? 'border-[#1b4d38] bg-[#1b4d38] text-white'
                        : 'border-[#e4e1d8] bg-white text-[#17231b] hover:border-[#1b4d38]/40')
                    }
                  >
                    {getCropLabel(c.name, lang)}
                    <span
                      className={
                        'rounded-full px-1.5 py-0.5 text-[10px] font-semibold ' +
                        (active
                          ? 'bg-white/20 text-white'
                          : c.planted
                            ? 'bg-[#e8f0eb] text-[#1b4d38]'
                            : 'bg-[#eef2f7] text-[#44546a]')
                      }
                    >
                      {c.planted ? t.cropGuides.badgePlanted : t.cropGuides.badgeProfile}
                    </span>
                  </button>
                </li>
              );
            })}
            {cropId && (
              <li>
                <button
                  type="button"
                  onClick={() => resetAnd(setCropId)('')}
                  className="min-h-9 rounded-full border border-dashed border-[#c9c4b8] bg-transparent px-3.5 py-1.5 text-sm text-[#657268] inline-flex items-center cursor-pointer hover:border-[#1b4d38]/40 hover:text-[#1b4d38]"
                >
                  {t.cropGuides.allCrops} ×
                </button>
              </li>
            )}
          </ul>
        </section>
      )}

      {myGuides && myGuides.length > 0 && (
        <section aria-labelledby="my-guides-title" className="space-y-3">
          <h2 id="my-guides-title" className="text-base font-bold text-[#17231b]">
            {t.cropGuides.myGuidesTitle}
          </h2>
          <ul className="grid gap-4 sm:grid-cols-2">
            {myGuides.slice(0, 4).map((g) => (
              <GuideCard key={g.id} guide={g} lang={lang} t={t} onOpen={onOpenGuide} />
            ))}
          </ul>
        </section>
      )}

      <div className="surface-card p-4 space-y-3">
        <div className="relative">
          <Search
            size={16}
            className="absolute left-3.5 top-1/2 -translate-y-1/2 text-[#9aa39c]"
            aria-hidden="true"
          />
          <input
            type="search"
            value={search}
            onChange={(e) => resetAnd(setSearch)(e.target.value)}
            placeholder={t.cropGuides.searchPlaceholder}
            aria-label={t.cropGuides.searchPlaceholder}
            className="w-full min-h-11 rounded-xl border border-[#e4e1d8] bg-white pl-10 pr-3.5 text-sm text-[#17231b] placeholder:text-[#9aa39c] focus:outline-none focus:ring-2 focus:ring-[#1b4d38]/20"
          />
        </div>
        <div className="grid gap-3 sm:grid-cols-3">
          <label className="flex flex-col gap-1">
            <span className="text-xs font-semibold text-[#657268]">{t.cropGuides.filterCrop}</span>
            <select
              value={cropId}
              onChange={(e) => resetAnd(setCropId)(e.target.value)}
              className={selectClass}
            >
              <option value="">{t.cropGuides.allCrops}</option>
              {crops.map((c) => (
                <option key={c.id} value={c.id}>
                  {getCropLabel(c.name, lang)}
                </option>
              ))}
            </select>
          </label>
          <label className="flex flex-col gap-1">
            <span className="text-xs font-semibold text-[#657268]">
              {t.cropGuides.filterSeason}
            </span>
            <select
              value={season}
              onChange={(e) => resetAnd(setSeason)(e.target.value)}
              className={selectClass}
            >
              <option value="">{t.cropGuides.allSeasons}</option>
              {SEASONS.map((s) => (
                <option key={s} value={s}>
                  {t.cropGuides.seasons[s]}
                </option>
              ))}
            </select>
          </label>
          <label className="flex flex-col gap-1">
            <span className="text-xs font-semibold text-[#657268]">
              {t.cropGuides.filterRegion}
            </span>
            <select
              value={regionId}
              onChange={(e) => resetAnd(setRegionId)(e.target.value)}
              className={selectClass}
            >
              <option value="">{t.cropGuides.allRegions}</option>
              {regions.map((r) => (
                <option key={r.id} value={r.id}>
                  {getRegionLabel(r.name, lang)}
                </option>
              ))}
            </select>
          </label>
        </div>
      </div>

      {error && (
        <div role="alert" className="flex items-start gap-2.5 rounded-xl border border-[#f4c7c7] bg-[#fef4f4] px-3.5 py-3 text-sm text-[#8d1c1c]">
          <AlertCircle size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
          <span>{error}</span>
        </div>
      )}

      {loading && (
        <div className="grid gap-4 sm:grid-cols-2" aria-busy="true">
          <div className="skeleton h-44 w-full rounded-2xl" />
          <div className="skeleton h-44 w-full rounded-2xl" />
        </div>
      )}

      {!loading && !error && items.length === 0 && (
        <div className="rounded-2xl border border-[#e4e1d8] bg-white/70 px-6 py-8 text-center">
          <p className="text-sm font-semibold text-[#17231b]">{t.cropGuides.empty}</p>
        </div>
      )}

      {!loading && items.length > 0 && (
        <ul className="grid gap-4 sm:grid-cols-2">
          {items.map((g) => (
            <GuideCard
              key={g.id}
              guide={g}
              lang={lang}
              t={t}
              onOpen={onOpenGuide}
            />
          ))}
        </ul>
      )}

      {!loading && totalPages > 1 && (
        <nav
          aria-label={t.cropGuides.pageLabel}
          className="flex items-center justify-between gap-3"
        >
          <button
            type="button"
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            disabled={page <= 0}
            className="btn-secondary min-h-10 px-3.5 py-2 text-sm inline-flex items-center gap-1.5 disabled:opacity-40 cursor-pointer disabled:cursor-not-allowed"
          >
            <ChevronLeft size={15} aria-hidden="true" />
            {t.cropGuides.prev}
          </button>
          <p className="text-sm text-[#515e54] tabular-nums">
            {t.cropGuides.pageLabel} {page + 1} {t.cropGuides.of} {totalPages}
          </p>
          <button
            type="button"
            onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
            disabled={page >= totalPages - 1}
            className="btn-secondary min-h-10 px-3.5 py-2 text-sm inline-flex items-center gap-1.5 disabled:opacity-40 cursor-pointer disabled:cursor-not-allowed"
          >
            {t.cropGuides.next}
            <ChevronRight size={15} aria-hidden="true" />
          </button>
        </nav>
      )}
    </div>
  );
}
