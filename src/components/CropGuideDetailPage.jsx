import React, { useCallback, useEffect, useState } from 'react';
import {
  AlertCircle,
  BookOpen,
  CalendarDays,
  Info,
  Lightbulb,
  RefreshCw,
  ListOrdered,
  Bug,
  FlaskConical,
  Image as ImageIcon,
  Library,
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { fetchCropGuide } from '../services/apiService';
import { getCropLabel, getRegionLabel } from '../i18n/translations';
import PageHeader, { InfoBanner } from './PageHeader';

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

function SectionCard({ id, icon: Icon, title, children }) {
  return (
    <section aria-labelledby={id} className="surface-card p-5">
      <h2 id={id} className="text-lg font-bold text-[#17231b] mb-4 flex items-center gap-2">
        <Icon size={18} className="text-[#1b4d38]" aria-hidden="true" />
        {title}
      </h2>
      {children}
    </section>
  );
}

function MetaItem({ label, value }) {
  return (
    <div>
      <dt className="text-xs font-semibold text-[#657268]">{label}</dt>
      <dd className="mt-0.5 text-sm font-medium text-[#17231b]">{value || '—'}</dd>
    </div>
  );
}

export default function CropGuideDetailPage({ guideId, onBack }) {
  const { t, lang } = useLanguage();
  const [guide, setGuide] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const payload = await fetchCropGuide(guideId, lang);
      setGuide(payload);
    } catch {
      setError(t.cropGuides.loadError);
    } finally {
      setLoading(false);
    }
  }, [guideId, lang, t]);

  useEffect(() => {
    load();
  }, [load]);

  if (loading) {
    return (
      <div className="page-shell" aria-busy="true">
        <div className="skeleton h-9 w-2/3 rounded" />
        <div className="skeleton h-40 w-full rounded-2xl" />
        <div className="skeleton h-52 w-full rounded-2xl" />
      </div>
    );
  }

  if (error || !guide) {
    return (
      <div className="page-shell">
        <PageHeader title={t.cropGuides.pageTitle} onBack={onBack} />
        <div role="alert" className="flex items-start gap-2.5 rounded-xl border border-[#f4c7c7] bg-[#fef4f4] px-3.5 py-3 text-sm text-[#8d1c1c]">
          <AlertCircle size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
          <span>{error || t.cropGuides.loadError}</span>
        </div>
        <div>
          <button type="button" onClick={onBack} className="btn-secondary">
            {t.cropGuides.backToList}
          </button>
        </div>
      </div>
    );
  }

  const seasonLabel = guide.season ? t.cropGuides.seasons[guide.season] || guide.season : '';
  const regionLabel = guide.regionId
    ? getRegionLabel(guide.regionName, lang)
    : t.cropGuides.generalRegion;
  const difficulty = t.cropGuides.difficultyLevels[guide.difficultyLevel] || guide.difficultyLevel;

  const monthLabel = (m) => t.cropGuides.months[m - 1] || String(m);
  const monthRange = (start, end) =>
    start === end
      ? monthLabel(start)
      : `${monthLabel(start)} ${t.cropGuides.monthRange} ${monthLabel(end)}`;

  const stages = [...(guide.stages || [])].sort((a, b) => a.stageNumber - b.stageNumber);

  return (
    <div className="page-shell">
      <PageHeader
        title={guide.title}
        subtitle={`${getCropLabel(guide.cropName, lang)} · ${seasonLabel} · ${regionLabel}`}
        onBack={onBack}
        actions={
          <button
            type="button"
            onClick={load}
            disabled={loading}
            className="btn-secondary min-h-10 px-3.5 py-2 text-sm inline-flex items-center gap-2"
          >
            <RefreshCw size={15} aria-hidden="true" />
            {t.cropGuides.refresh}
          </button>
        }
      />

      <InfoBanner icon={Info} tone="amber" role="note">
        {t.cropGuides.disclaimer}
      </InfoBanner>

      <SectionCard id="guide-overview" icon={BookOpen} title={t.cropGuides.overview}>
        {guide.description && (
          <p className="text-sm leading-relaxed text-[#515e54]">{guide.description}</p>
        )}
        <dl className="mt-4 grid gap-x-6 gap-y-3 sm:grid-cols-3">
          <MetaItem label={t.cropGuides.crop} value={getCropLabel(guide.cropName, lang)} />
          <MetaItem label={t.cropGuides.season} value={seasonLabel} />
          <MetaItem label={t.cropGuides.region} value={regionLabel} />
          <MetaItem label={t.cropGuides.difficulty} value={difficulty} />
          <MetaItem
            label={t.cropGuides.publishedAt}
            value={guide.publishedAt ? formatDate(guide.publishedAt, lang) : ''}
          />
          <MetaItem
            label={t.cropGuides.stages}
            value={
              stages.length
                ? `${stages.length} ${t.cropGuides.stagesCount}`
                : ''
            }
          />
        </dl>
      </SectionCard>

      <InfoBanner icon={Lightbulb} tone="forest">
        <p className="font-semibold">{t.cropGuides.tipsTitle}</p>
        <ul className="mt-1 list-disc pl-5 space-y-0.5">
          <li>{t.cropGuides.tipSoil}</li>
          <li>{t.cropGuides.tipPest}</li>
          <li>{t.cropGuides.tipLocal}</li>
          <li>{t.cropGuides.tipPesticide}</li>
        </ul>
      </InfoBanner>

      {stages.length > 0 && (
        <SectionCard id="guide-stages" icon={ListOrdered} title={t.cropGuides.stages}>
          <ol className="space-y-4">
            {stages.map((stage) => (
              <li key={stage.id} className="flex gap-3.5">
                <span
                  className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#1b4d38] text-sm font-bold text-white tabular-nums"
                  aria-hidden="true"
                >
                  {stage.stageNumber}
                </span>
                <div className="min-w-0 flex-1 rounded-xl border border-[#e4e1d8] bg-[#faf9f5] p-3.5">
                  <div className="flex flex-wrap items-baseline justify-between gap-x-3 gap-y-1">
                    <p className="text-sm font-bold text-[#17231b]">{stage.stageName}</p>
                    {stage.recommendedDurationDays != null && (
                      <span className="text-xs text-[#657268]">
                        {stage.recommendedDurationDays} {t.cropGuides.days}
                      </span>
                    )}
                  </div>
                  {stage.description && (
                    <p className="mt-1.5 text-sm text-[#515e54] leading-relaxed">
                      {stage.description}
                    </p>
                  )}
                  {stage.recommendedActions && (
                    <p className="mt-2 text-sm text-[#183b2c] leading-relaxed">
                      <span className="font-semibold">{t.cropGuides.stageActions}:{' '}</span>
                      {stage.recommendedActions}
                    </p>
                  )}
                  {stage.warningNotes && (
                    <p className="mt-2 text-sm text-[#8d1c1c] leading-relaxed">
                      <span className="font-semibold">{t.cropGuides.stageWarning}:{' '}</span>
                      {stage.warningNotes}
                    </p>
                  )}
                </div>
              </li>
            ))}
          </ol>
        </SectionCard>
      )}

      {(guide.calendar || []).length > 0 && (
        <SectionCard id="guide-calendar" icon={CalendarDays} title={t.cropGuides.calendar}>
          <ul className="divide-y divide-[#ece9df]">
            {guide.calendar.map((row) => (
              <li key={row.id} className="py-3 flex flex-wrap items-start justify-between gap-x-4 gap-y-1">
                <div className="min-w-0">
                  <p className="text-sm font-semibold text-[#17231b]">{row.activityName}</p>
                  {row.description && (
                    <p className="mt-0.5 text-sm text-[#515e54] leading-relaxed">
                      {row.description}
                    </p>
                  )}
                </div>
                <span className="shrink-0 rounded-lg bg-[#f1f6f3] px-2.5 py-1 text-xs font-semibold text-[#1b4d38] tabular-nums">
                  {monthRange(row.startMonth, row.endMonth)}
                </span>
              </li>
            ))}
          </ul>
        </SectionCard>
      )}

      {(guide.fertilizers || []).length > 0 && (
        <SectionCard id="guide-fertilizers" icon={FlaskConical} title={t.cropGuides.fertilizers}>
          <ul className="space-y-3">
            {guide.fertilizers.map((f) => (
              <li key={f.id} className="rounded-xl border border-[#e4e1d8] bg-[#faf9f5] p-3.5">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <p className="text-sm font-bold text-[#17231b]">{f.fertilizerName}</p>
                  <span className="rounded-full bg-[#e8f0eb] px-2.5 py-0.5 text-xs font-semibold text-[#1b4d38]">
                    {t.cropGuides.fertilizerTypes[f.fertilizerType] || f.fertilizerType}
                  </span>
                </div>
                <dl className="mt-2 grid gap-x-4 gap-y-1.5 sm:grid-cols-2 text-sm">
                  {f.growthStage && (
                    <div className="flex gap-1.5">
                      <dt className="font-semibold text-[#657268]">
                        {t.cropGuides.growthStage}:
                      </dt>
                      <dd className="text-[#17231b]">{f.growthStage}</dd>
                    </div>
                  )}
                  {f.applicationMethod && (
                    <div className="flex gap-1.5">
                      <dt className="font-semibold text-[#657268]">
                        {t.cropGuides.applicationMethod}:
                      </dt>
                      <dd className="text-[#17231b]">{f.applicationMethod}</dd>
                    </div>
                  )}
                  {f.dosageGuidance && (
                    <div className="flex gap-1.5 sm:col-span-2">
                      <dt className="font-semibold text-[#657268]">{t.cropGuides.dosage}:</dt>
                      <dd className="text-[#17231b]">{f.dosageGuidance}</dd>
                    </div>
                  )}
                </dl>
                {f.warningNotes && (
                  <p className="mt-2 text-xs leading-relaxed text-[#724b10]">
                    <span className="font-semibold">{t.cropGuides.fertilizerNotes}:{' '}</span>
                    {f.warningNotes}
                  </p>
                )}
              </li>
            ))}
          </ul>
        </SectionCard>
      )}

      {(guide.pests || []).length > 0 && (
        <SectionCard id="guide-pests" icon={Bug} title={t.cropGuides.pests}>
          <ul className="space-y-3">
            {guide.pests.map((p) => (
              <li key={p.id} className="rounded-xl border border-[#e4e1d8] bg-[#faf9f5] p-3.5">
                <div className="flex flex-wrap items-center gap-2">
                  <p className="text-sm font-bold text-[#17231b]">{p.name}</p>
                  <span className="rounded-full bg-[#f2f6fc] px-2.5 py-0.5 text-xs font-semibold text-[#1e3a6e]">
                    {t.cropGuides.pestTypes[p.type] || p.type}
                  </span>
                  <span className="rounded-full bg-[#fdf8eb] px-2.5 py-0.5 text-xs font-semibold text-[#724b10]">
                    {t.cropGuides.severities[p.severityLevel] || p.severityLevel}
                  </span>
                </div>
                <div className="mt-2 space-y-1.5 text-sm">
                  {p.symptoms && (
                    <p className="text-[#515e54] leading-relaxed">
                      <span className="font-semibold text-[#17231b]">
                        {t.cropGuides.symptoms}:{' '}
                      </span>
                      {p.symptoms}
                    </p>
                  )}
                  {p.preventionMethods && (
                    <p className="text-[#515e54] leading-relaxed">
                      <span className="font-semibold text-[#17231b]">
                        {t.cropGuides.prevention}:{' '}
                      </span>
                      {p.preventionMethods}
                    </p>
                  )}
                  {p.treatmentMethods && (
                    <p className="text-[#515e54] leading-relaxed">
                      <span className="font-semibold text-[#17231b]">
                        {t.cropGuides.treatment}:{' '}
                      </span>
                      {p.treatmentMethods}
                    </p>
                  )}
                  {p.pesticideGuidance && (
                    <p className="text-[#8d1c1c] leading-relaxed">
                      <span className="font-semibold">
                        {t.cropGuides.pesticideGuidance}:{' '}
                      </span>
                      {p.pesticideGuidance}
                    </p>
                  )}
                </div>
              </li>
            ))}
          </ul>
        </SectionCard>
      )}

      {(guide.media || []).length > 0 && (
        <SectionCard id="guide-media" icon={ImageIcon} title={t.cropGuides.media}>
          <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {guide.media
              .slice()
              .sort((a, b) => a.displayOrder - b.displayOrder)
              .map((m) => (
                <li key={m.id}>
                  <figure>
                    <img
                      src={m.mediaUrl}
                      alt={m.caption || guide.title}
                      loading="lazy"
                      className="w-full aspect-video rounded-xl border border-[#e4e1d8] object-cover"
                      onError={(e) => {
                        e.currentTarget.style.display = 'none';
                      }}
                    />
                    {m.caption && (
                      <figcaption className="mt-1.5 text-xs text-[#657268]">{m.caption}</figcaption>
                    )}
                  </figure>
                </li>
              ))}
          </ul>
        </SectionCard>
      )}

      {(guide.sources || []).length > 0 && (
        <SectionCard id="guide-sources" icon={Library} title={t.cropGuides.sources}>
          <ul className="space-y-2.5">
            {guide.sources.map((s) => (
              <li key={s.id} className="text-sm">
                {s.sourceUrl ? (
                  <a
                    href={s.sourceUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="font-semibold text-[#1b4d38] hover:underline underline-offset-2"
                  >
                    {s.documentTitle || s.organizationName}
                  </a>
                ) : (
                  <span className="font-semibold text-[#17231b]">
                    {s.documentTitle || s.organizationName}
                  </span>
                )}
                <p className="text-[#657268] mt-0.5">
                  {[s.organizationName, s.publicationYear].filter(Boolean).join(' · ')}
                </p>
                {s.referenceNotes && (
                  <p className="text-[#515e54] mt-0.5 leading-relaxed">{s.referenceNotes}</p>
                )}
              </li>
            ))}
          </ul>
        </SectionCard>
      )}
    </div>
  );
}
