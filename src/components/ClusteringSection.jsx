import React, { useEffect, useMemo, useState } from 'react';
import {
  AlertCircle, Activity, BarChart3, Layers3, Loader2, MapPin,
  Sprout, Droplets, Database, CheckCircle2,
} from 'lucide-react';
import {
  BarChart, Bar, CartesianGrid, Cell, Line, LineChart, ReferenceLine,
  ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts';
import {
  getClusteringEvaluation,
  getClusteringOptimalK,
  getClusteringOverview,
  getClusteringProfiles,
  humanizeApiError,
} from '../services/apiService';
import { InfoBanner } from './PageHeader';

const CLUSTER_COLORS = ['#2d9f63', '#2563eb', '#e5a03c', '#8b5cf6', '#06b6d4', '#dc2626', '#14b8a6', '#f59e0b'];
const PROFILE_NUMERIC_COLUMNS = [
  'Sown_Acre',
  'Harvested_Acre',
  'Production_Ton',
  'Fertilizer_Import_Value(USD)',
  'Avg_Temperature',
  'Total_Rainfall',
  'Myanmar_GDP_USD',
  'Avg_Humidity',
];

function fmtNumber(value, digits = 2) {
  if (value == null) return '—';
  return Number(value).toLocaleString(undefined, {
    maximumFractionDigits: digits,
    minimumFractionDigits: digits,
  });
}

function fmtCompact(value, digits = 2) {
  if (value == null) return '—';
  return new Intl.NumberFormat(undefined, {
    notation: 'compact',
    maximumFractionDigits: digits,
  }).format(Number(value));
}

function fmtPct(value, digits = 2) {
  if (value == null) return '—';
  return `${Number(value).toFixed(digits)}%`;
}

function fmtScore(value, digits = 4) {
  if (value == null) return '—';
  return Number(value).toFixed(digits);
}

function qualityTone(label) {
  switch (label) {
    case 'Strong':
      return 'bg-forest-50 text-forest-700';
    case 'Fair':
      return 'bg-blue-50 text-blue-700';
    case 'Weak':
      return 'bg-amber-50 text-amber-700';
    case 'Poor':
      return 'bg-red-50 text-red-700';
    default:
      return 'bg-gray-100 text-gray-600';
  }
}

function OverviewCard({ icon: Icon, label, value, hint }) {
  return (
    <div className="metric-card bg-white border border-forest-100">
      <div className="flex items-center gap-2 mb-1">
        <Icon size={15} className="text-forest-500" />
        <span className="text-xs font-medium text-gray-500">{label}</span>
      </div>
      <p className="text-xl font-bold text-gray-800">{value}</p>
      {hint ? <p className="mt-1 text-[11px] text-gray-400">{hint}</p> : null}
    </div>
  );
}

function SectionTitle({ icon: Icon, title, aside }) {
  return (
    <div className="flex items-center justify-between gap-3">
      <h3 className="text-sm font-semibold text-gray-800 flex items-center gap-2">
        <Icon size={16} className="text-forest-500" /> {title}
      </h3>
      {aside}
    </div>
  );
}

export default function ClusteringSection() {
  const [data, setData] = useState(null);
  const [state, setState] = useState('loading');
  const [error, setError] = useState(null);
  const [selectedCluster, setSelectedCluster] = useState(0);
  const [showBookReference, setShowBookReference] = useState(false);

  useEffect(() => {
    let active = true;
    setState('loading');
    setError(null);

    Promise.all([
      getClusteringOverview(),
      getClusteringOptimalK(),
      getClusteringProfiles(),
      getClusteringEvaluation(),
    ])
      .then(([overview, optimalK, profiles, evaluation]) => {
        if (!active) return;
        setData({ overview, optimalK, profiles, evaluation });
        setState('loaded');
      })
      .catch((err) => {
        if (!active) return;
        setError(humanizeApiError(err));
        setState('error');
      });

    return () => {
      active = false;
    };
  }, []);

  const selectedProfile = useMemo(() => {
    return data?.profiles?.profiles?.find((row) => row.cluster_id === selectedCluster) || null;
  }, [data, selectedCluster]);

  if (state === 'loading') {
    return (
      <div className="flex flex-col items-center justify-center py-20 text-gray-500">
        <Loader2 size={32} className="animate-spin text-forest-500 mb-4" />
        <p className="text-sm font-medium">Computing clustering analysis from the dataset...</p>
      </div>
    );
  }

  if (state === 'error') {
    return (
      <InfoBanner icon={AlertCircle} title="Failed to load clustering analysis" tone="red">
        {error}
      </InfoBanner>
    );
  }

  if (!data?.overview || !data?.optimalK || !data?.profiles || !data?.evaluation) {
    return (
      <InfoBanner icon={AlertCircle} title="Clustering analysis is unavailable" tone="amber">
        No clustering results are currently available.
      </InfoBanner>
    );
  }

  const optimalKChart = data.optimalK.results.map((row) => ({
    k: row.k,
    inertia: row.inertia,
    silhouette: row.silhouette_score,
  }));
  const distribution = data.overview.cluster_distribution.map((row) => ({
    ...row,
    label: `Cluster ${row.cluster_id}`,
  }));
  const evaluationRows = data.evaluation.per_cluster.map((row) => ({
    ...row,
    label: `Cluster ${row.cluster_id}`,
  }));
  const bookRef = data.evaluation.project_book_reference;

  return (
    <div className="space-y-5">
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
        <OverviewCard icon={Layers3} label="Selected K" value={data.overview.selected_k} hint="Final K-Means configuration" />
        <OverviewCard icon={Database} label="Records" value={data.overview.total_records.toLocaleString()} hint="Rows in cleaned_data.csv" />
        <OverviewCard icon={BarChart3} label="Clusters" value={data.overview.n_clusters} hint={`Hopkins ${fmtScore(data.overview.hopkins_statistic, 4)}`} />
        <OverviewCard icon={Activity} label="Overall Silhouette" value={fmtScore(data.overview.overall_silhouette, 4)} hint={data.evaluation.overall_quality} />
      </div>

      <div className="glass-card p-5">
        <SectionTitle
          icon={BarChart3}
          title="Optimal K Analysis"
          aside={<span className="text-[11px] font-medium text-gray-500 bg-gray-100 px-2 py-0.5 rounded">K = 2–10</span>}
        />
        <div className="grid lg:grid-cols-2 gap-4 mt-4">
          <div className="rounded-2xl bg-gray-50 p-4">
            <div className="flex items-center justify-between mb-2">
              <h4 className="text-sm font-semibold text-gray-800">Elbow Method</h4>
              <span className="text-[11px] text-gray-500">Inertia / WCSS</span>
            </div>
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={optimalKChart} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                  <XAxis dataKey="k" tick={{ fontSize: 11, fill: '#6b7280' }} axisLine={false} tickLine={false} />
                  <YAxis tick={{ fontSize: 11, fill: '#9ca3af' }} axisLine={false} tickLine={false} width={74} />
                  <Tooltip
                    formatter={(value) => [fmtNumber(value, 3), 'Inertia']}
                    contentStyle={{ borderRadius: '12px', border: '1px solid #e5e7eb', fontSize: '12px' }}
                  />
                  <ReferenceLine x={8} stroke="#dc2626" strokeDasharray="4 4" label={{ value: 'K=8', position: 'insideTopRight', fill: '#dc2626', fontSize: 11 }} />
                  <Line type="monotone" dataKey="inertia" stroke="#2563eb" strokeWidth={2.5} dot={{ r: 3 }} activeDot={{ r: 5 }} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div className="rounded-2xl bg-gray-50 p-4">
            <div className="flex items-center justify-between mb-2">
              <h4 className="text-sm font-semibold text-gray-800">Silhouette Score</h4>
              <span className="text-[11px] text-gray-500">Selected K highlighted</span>
            </div>
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={optimalKChart} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                  <XAxis dataKey="k" tick={{ fontSize: 11, fill: '#6b7280' }} axisLine={false} tickLine={false} />
                  <YAxis tick={{ fontSize: 11, fill: '#9ca3af' }} axisLine={false} tickLine={false} domain={['auto', 'auto']} width={60} />
                  <Tooltip
                    formatter={(value) => [fmtScore(value, 4), 'Silhouette']}
                    contentStyle={{ borderRadius: '12px', border: '1px solid #e5e7eb', fontSize: '12px' }}
                  />
                  <ReferenceLine x={8} stroke="#dc2626" strokeDasharray="4 4" label={{ value: 'K=8', position: 'insideTopRight', fill: '#dc2626', fontSize: 11 }} />
                  <Line type="monotone" dataKey="silhouette" stroke="#2d9f63" strokeWidth={2.5} dot={{ r: 3 }} activeDot={{ r: 5 }} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      </div>

      <div className="grid xl:grid-cols-[1.2fr,0.8fr] gap-5">
        <div className="glass-card p-5">
          <SectionTitle icon={BarChart3} title="Cluster Distribution" />
          <div className="h-72 mt-4">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={distribution}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis dataKey="label" tick={{ fontSize: 11, fill: '#374151' }} axisLine={false} tickLine={false} />
                <YAxis allowDecimals={false} tick={{ fontSize: 11, fill: '#9ca3af' }} axisLine={false} tickLine={false} />
                <Tooltip
                  formatter={(value, _name, item) => [
                    `${Number(value).toLocaleString()} (${fmtPct(item.payload.percentage, 2)})`,
                    'Records',
                  ]}
                  contentStyle={{ borderRadius: '12px', border: '1px solid #e5e7eb', fontSize: '12px' }}
                />
                <Bar dataKey="count" radius={[6, 6, 0, 0]}>
                  {distribution.map((row, index) => (
                    <Cell key={row.cluster_id} fill={CLUSTER_COLORS[index % CLUSTER_COLORS.length]} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="glass-card p-5">
          <SectionTitle icon={Layers3} title="Distribution Summary" />
          <div className="mt-4 space-y-2">
            {distribution.map((row, index) => (
              <button
                key={row.cluster_id}
                type="button"
                onClick={() => setSelectedCluster(row.cluster_id)}
                className={`w-full rounded-xl border px-3 py-2.5 text-left transition-colors ${
                  selectedCluster === row.cluster_id
                    ? 'border-forest-300 bg-forest-50'
                    : 'border-gray-200 bg-white hover:bg-gray-50'
                }`}
              >
                <div className="flex items-center justify-between gap-3">
                  <div className="flex items-center gap-2">
                    <span
                      className="inline-block w-2.5 h-2.5 rounded-full"
                      style={{ backgroundColor: CLUSTER_COLORS[index % CLUSTER_COLORS.length] }}
                    />
                    <span className="text-sm font-semibold text-gray-800">{row.label}</span>
                  </div>
                  <span className="text-sm font-medium text-gray-600">{row.count.toLocaleString()}</span>
                </div>
                <p className="mt-1 text-xs text-gray-500">{fmtPct(row.percentage, 2)} of total records</p>
              </button>
            ))}
          </div>
        </div>
      </div>

      <div className="glass-card p-5">
        <SectionTitle
          icon={Layers3}
          title="Cluster Profiles"
          aside={<span className="text-[11px] font-medium text-gray-500 bg-gray-100 px-2 py-0.5 rounded">Select Cluster 0–7</span>}
        />

        <div className="flex flex-wrap gap-2 mt-4">
          {distribution.map((row) => (
            <button
              key={row.cluster_id}
              type="button"
              onClick={() => setSelectedCluster(row.cluster_id)}
              className={`px-3 py-1.5 rounded-xl text-sm font-medium border transition-colors ${
                selectedCluster === row.cluster_id
                  ? 'bg-forest-600 text-white border-forest-600'
                  : 'bg-white text-gray-600 border-gray-200 hover:bg-gray-50'
              }`}
            >
              Cluster {row.cluster_id}
            </button>
          ))}
        </div>

        {selectedProfile ? (
          <div className="grid xl:grid-cols-[0.9fr,1.1fr] gap-5 mt-5">
            <div className="space-y-4">
              <div className="grid grid-cols-2 gap-3">
                <OverviewCard icon={Database} label="Record Count" value={selectedProfile.count.toLocaleString()} />
                <OverviewCard icon={BarChart3} label="Percentage" value={fmtPct(selectedProfile.percentage, 2)} />
              </div>

              <div className="rounded-2xl bg-gray-50 p-4 space-y-3">
                <div className="flex items-center gap-2">
                  <MapPin size={15} className="text-forest-500" />
                  <h4 className="text-sm font-semibold text-gray-800">Dominant Categorical Profile</h4>
                </div>
                <div className="space-y-2 text-sm">
                  <div className="flex items-start justify-between gap-3">
                    <span className="text-gray-500">Region</span>
                    <span className="text-right font-medium text-gray-800">{selectedProfile.dominant_region || '—'}</span>
                  </div>
                  <div className="flex items-start justify-between gap-3">
                    <span className="text-gray-500">Crop Type</span>
                    <span className="text-right font-medium text-gray-800">{selectedProfile.dominant_crop_type || '—'}</span>
                  </div>
                  <div className="flex items-start justify-between gap-3">
                    <span className="text-gray-500">Soil Type</span>
                    <span className="text-right font-medium text-gray-800">{selectedProfile.dominant_soil_type || '—'}</span>
                  </div>
                  <div className="flex items-start justify-between gap-3">
                    <span className="text-gray-500">Water Source</span>
                    <span className="text-right font-medium text-gray-800">{selectedProfile.dominant_water_source || '—'}</span>
                  </div>
                </div>
              </div>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead>
                  <tr className="text-xs text-gray-500 border-b border-gray-200">
                    <th className="py-2 pr-3 font-medium">Metric</th>
                    <th className="py-2 pr-3 font-medium text-right">Mean</th>
                  </tr>
                </thead>
                <tbody>
                  {PROFILE_NUMERIC_COLUMNS.map((column) => (
                    <tr key={column} className="border-b border-gray-50 last:border-0">
                      <td className="py-2 pr-3 font-medium text-gray-700">{column}</td>
                      <td className="py-2 pr-3 text-right text-gray-600">
                        {column.includes('(USD)') || column.includes('Acre') || column.includes('Ton')
                          ? fmtCompact(selectedProfile.numeric_means?.[column], 2)
                          : fmtNumber(selectedProfile.numeric_means?.[column], 2)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        ) : null}
      </div>

      <div className="glass-card p-5">
        <SectionTitle icon={CheckCircle2} title="Cluster Interpretation" />
        <div className="rounded-2xl bg-gray-50 p-4 mt-4">
          <p className="text-sm text-gray-700 leading-relaxed">
            {selectedProfile?.interpretation_rule || 'No interpretation is available for the selected cluster.'}
          </p>
        </div>
      </div>

      <div className="glass-card p-5">
        <SectionTitle icon={Activity} title="Clustering Evaluation" />
        <div className="grid lg:grid-cols-[0.7fr,1.3fr] gap-5 mt-4">
          <div className="space-y-3">
            <div className="rounded-2xl border border-amber-200 bg-amber-50 p-4">
              <p className="text-xs font-medium text-amber-700">Overall Silhouette</p>
              <p className="text-2xl font-bold text-amber-900 mt-1">{fmtScore(data.evaluation.overall_silhouette, 4)}</p>
              <span className={`inline-flex mt-3 text-[11px] font-medium px-2 py-0.5 rounded ${qualityTone(data.evaluation.overall_quality)}`}>
                {data.evaluation.overall_quality}
              </span>
              <p className="mt-3 text-xs leading-relaxed text-amber-800">{data.evaluation.summary}</p>
              {data.evaluation.discrepancy?.note ? (
                <p className="mt-3 text-[11px] leading-relaxed text-amber-700">
                  Note: {data.evaluation.discrepancy.note}
                </p>
              ) : null}
            </div>
          </div>

          <div className="rounded-2xl bg-gray-50 p-4">
            <h4 className="text-sm font-semibold text-gray-800 mb-3">Per-Cluster Silhouette</h4>
            <div className="h-72">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={evaluationRows}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                  <XAxis dataKey="label" tick={{ fontSize: 11, fill: '#374151' }} axisLine={false} tickLine={false} />
                  <YAxis tick={{ fontSize: 11, fill: '#9ca3af' }} axisLine={false} tickLine={false} domain={['auto', 'auto']} />
                  <Tooltip
                    formatter={(value, _name, item) => [fmtScore(value, 4), `${item.payload.quality}`]}
                    contentStyle={{ borderRadius: '12px', border: '1px solid #e5e7eb', fontSize: '12px' }}
                  />
                  <Bar dataKey="mean_silhouette" radius={[6, 6, 0, 0]}>
                    {evaluationRows.map((row) => (
                      <Cell
                        key={row.cluster_id}
                        fill={row.mean_silhouette < 0 ? '#dc2626' : row.mean_silhouette < 0.35 ? '#f59e0b' : '#2563eb'}
                      />
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>

        <div className="overflow-x-auto mt-4">
          <table className="w-full text-left text-sm">
            <thead>
              <tr className="text-xs text-gray-500 border-b border-gray-200">
                <th className="py-2 pr-3 font-medium">Cluster</th>
                <th className="py-2 pr-3 font-medium text-right">Count</th>
                <th className="py-2 pr-3 font-medium text-right">Silhouette</th>
                <th className="py-2 pr-3 font-medium text-right">Quality</th>
              </tr>
            </thead>
            <tbody>
              {evaluationRows.map((row) => (
                <tr key={row.cluster_id} className="border-b border-gray-50 last:border-0">
                  <td className="py-2 pr-3 font-medium text-gray-700">Cluster {row.cluster_id}</td>
                  <td className="py-2 pr-3 text-right text-gray-600">{row.count.toLocaleString()}</td>
                  <td className="py-2 pr-3 text-right text-gray-600">{fmtScore(row.mean_silhouette, 4)}</td>
                  <td className="py-2 pr-3 text-right">
                    <span className={`inline-flex text-[11px] font-medium px-2 py-0.5 rounded ${qualityTone(row.quality)}`}>
                      {row.quality}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {bookRef ? (
          <div className="mt-5 rounded-2xl border border-gray-200 bg-white p-4">
            <div className="flex items-center justify-between gap-3">
              <p className="text-sm font-semibold text-gray-800">Project Book Reference (Chapter 4.3)</p>
              <button
                type="button"
                onClick={() => setShowBookReference((v) => !v)}
                className="text-xs font-medium text-forest-700 hover:text-forest-800"
              >
                {showBookReference ? 'Hide' : 'Show'}
              </button>
            </div>

            {showBookReference ? (
              <div className="mt-3 space-y-4">
                <div className="rounded-xl bg-gray-50 p-3">
                  <p className="text-xs text-gray-500">Reported overall silhouette</p>
                  <p className="text-lg font-bold text-gray-800 mt-1">{fmtScore(bookRef.overall_silhouette, 4)}</p>
                </div>

                {Array.isArray(bookRef.key_points) && bookRef.key_points.length ? (
                  <div className="text-xs text-gray-600 space-y-1">
                    {bookRef.key_points.map((line, idx) => (
                      <p key={idx} className="leading-relaxed">{line}</p>
                    ))}
                  </div>
                ) : null}

                {Array.isArray(bookRef.per_cluster) && bookRef.per_cluster.length ? (
                  <div className="overflow-x-auto">
                    {bookRef.table_name ? (
                      <p className="text-[11px] text-gray-500 mb-2">{bookRef.table_name}</p>
                    ) : null}
                    <table className="w-full text-left text-sm">
                      <thead>
                        <tr className="text-xs text-gray-500 border-b border-gray-200">
                          <th className="py-2 pr-3 font-medium">Cluster</th>
                          <th className="py-2 pr-3 font-medium text-right">Silhouette</th>
                          <th className="py-2 pr-3 font-medium text-right">Quality</th>
                        </tr>
                      </thead>
                      <tbody>
                        {bookRef.per_cluster.map((row) => (
                          <tr key={row.cluster_id} className="border-b border-gray-50 last:border-0">
                            <td className="py-2 pr-3 font-medium text-gray-700">Cluster {row.cluster_id}</td>
                            <td className="py-2 pr-3 text-right text-gray-600">{fmtScore(row.mean_silhouette, 4)}</td>
                            <td className="py-2 pr-3 text-right">
                              <span className={`inline-flex text-[11px] font-medium px-2 py-0.5 rounded ${qualityTone(row.quality)}`}>
                                {row.quality || '—'}
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                ) : null}
              </div>
            ) : null}
          </div>
        ) : null}
      </div>
    </div>
  );
}
