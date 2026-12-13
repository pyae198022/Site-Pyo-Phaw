// ============================================================================
// Agricultural Decision Support - Real API Service
//
// Local development: calls use relative /api -> Vite dev proxy -> :8000.
// Production (Vercel): uses VITE_API_BASE_URL env var -> Render FastAPI backend.
// Spring Boot (auth/farms/predictions): VITE_SPRING_API_BASE_URL, or
// origin-relative /api/v1 (dev proxy / same-origin reverse proxy).
//
// No mock, random, or fabricated prediction logic exists here.
// ============================================================================

const RAW_BASE = import.meta.env.VITE_API_BASE_URL;
const API_BASE = RAW_BASE ? RAW_BASE.replace(/\/$/, '') : '/api';
const RAW_SPRING_BASE = import.meta.env.VITE_SPRING_API_BASE_URL;
const SPRING_BASE = RAW_SPRING_BASE ? RAW_SPRING_BASE.replace(/\/$/, '') : '';

// ── Authentication token (set by AuthContext) ───────────────────────────────

let authToken = null;

export const setAuthToken = (token) => {
  authToken = token;
};

// ─── API error helper ───────────────────────────────────────────────────────

// ─── Real dataset/model vocabulary (matches backend schemas & trained data) ─

export const REGIONS = [
  'Ayeyarwady', 'Bago', 'Chin', 'Kachin', 'Kayah',
  'Kayin', 'Magway', 'Mandalay', 'Mon', 'Nay Pyi Taw',
  'Rakhine', 'Sagaing', 'Shan', 'Tanintharyi', 'Yangon',
];

export const SOIL_TYPES = [
  'Acrisols / Ferralsols / Red Earth',
  'Acrisols / Red-Brown Lateritic',
  'Cambisols / Fluvisols / Loam',
  'Cambisols / Mountainous Soil',
  'Ferralsols / Gleysols / Lateritic',
  'Ferralsols / Plinthosols / Lateritic',
  'Fluvisols / Gleysols / Alluvial',
  'Gleysols / Alluvial / Mountainous',
  'Luvisols / Cambisols / Savanna',
  'Luvisols / Red Earth',
  'Regosols / Luvisols / Sandy Savanna',
];

export const WATER_SOURCES = ['Irrigation', 'Rainfed'];

export const SEEDING_SEASONS = ['Rainy', 'Summer', 'Winter'];

export const CROP_TYPES = [
  'Beteleaves', 'Betelnut', 'Bocatepe(Cow Pea)', 'Butter Bean',
  'Chillie', 'Coffee', 'Garlic', 'Gram(Chick pea)',
  'Groundnut(Rain)', 'Groundnut(Winter)', 'Maize', 'Matpe(Blackgram)',
  'Onion', 'Paddy', 'Panauk(Krishna mung)', 'Peboke(Soy bean)',
  'Pebyugale(Duffin bean)', 'Pedisein(Greengram)', 'Pegya(Lima bean)',
  'Pegyi(Lablab bean)', 'Pelun(Cow pea)', 'Pesingon(Pigeon pea)',
  'Peyin(Rice bean)', 'Plantain', 'Potato', 'Sadawpe(Garden pea)',
  'Sesamum(Early)', 'Sesamum(Late)', 'Sesamum(Summer)', 'Sugarcane',
  'Sunflower', 'Tea', 'Wheat',
];

// Yield level is binary: Low / High (as trained).
export const YIELD_LEVELS = ['Low', 'High'];

// ─── Model variants + availability (source of truth: backend registry) ──────
// The `available` flags are refreshed from GET /api/health at runtime. The
// defaults here mirror the trained artifacts and are only a fallback until the
// health call resolves.

// FEATURE_ENGINEERING is the only supported model variant for farmer-facing
// predictions. Baseline and advanced are guarded/unavailable per the project
// requirements (target-leakage inputs, missing models).
export const MODEL_VARIANTS = {
  crop_type: [
    { id: 'feature_engineering', name: 'Feature Engineering', description: 'Optimized selected features with scaling', color: '#2563eb', bgColor: '#eff6ff' },
  ],
  yield_level: [
    { id: 'feature_engineering', name: 'Feature Engineering', description: 'Optimized selected features with scaling', color: '#2563eb', bgColor: '#eff6ff' },
  ],
  crop_yield: [
    { id: 'feature_engineering', name: 'Feature Engineering', description: 'Optimized selected features with scaling', color: '#2563eb', bgColor: '#eff6ff' },
  ],
};

// ─── API error helper ───────────────────────────────────────────────────────

export function humanizeApiError(error) {
  if (!error) return 'Unknown error occurred.';
  if (error.__status) {
    const status = error.__status;
    if (status === 422) {
      // FastAPI validation error detail: [{ loc, msg }]
      const detail = error.detail;
      if (Array.isArray(detail)) {
        const msgs = detail.map((d) => `${d.loc?.join(' > ')}: ${d.msg}`).join('; ');
        return `Please fix the input: ${msgs}`;
      }
      return `Invalid input (${status}): ${String(detail)}`;
    }
    if (status === 503) return String(error.detail || error.message || 'Model unavailable / required data unavailable.');
    if (status >= 500) return 'Prediction service error. Please try again later.';
    return String(error.detail || error.message || `Request failed (${status}).`);
  }
  if (error.__network) return 'Cannot connect to ML backend.';
  return error.message || 'Request failed.';
}

async function request(path, options = {}, absolute = false) {
  const headers = {
    'Content-Type': 'application/json',
    ...(authToken && { Authorization: `Bearer ${authToken}` }),
    ...(options.headers || {}),
  };

  const url = absolute ? `${SPRING_BASE}${path}` : `${API_BASE}${path}`;

  let response;
  try {
    response = await fetch(url, { ...options, headers });
  } catch (e) {
    const err = new Error('Cannot connect to ML backend.');
    err.__network = true;
    throw err;
  }

  let body = null;
  const raw = await response.text();
  if (raw) {
    try {
      body = JSON.parse(raw);
    } catch {
      body = raw;
    }
  }

  if (!response.ok) {
    const err = new Error(
      typeof body === 'string' ? body : (body && (body.detail || body.message)) || `Request failed (${response.status}).`
    );
    err.__status = response.status;
    err.detail = typeof body === 'object' && body !== null ? body.detail : body;
    err.status = response.status;
    throw err;
  }
  return body;
}

// ─── Frontend camelCase inputs -> Spring Boot prediction API (camelCase) ─────
// Predictions are routed through Spring Boot so every attempt is authenticated,
// validated, and persisted (input/result snapshots, history, idempotency).

function toSpringRequest(inputs) {
  return {
    region: inputs.region,
    year: Number(inputs.year),
    cropType: inputs.cropType,
    sownAcre: Number(inputs.sownAcre),
    soilType: inputs.soilType,
    avgTemperature: Number(inputs.avgTemperature),
    totalRainfall: Number(inputs.totalRainfall),
    avgHumidity: Number(inputs.avgHumidity),
    waterSource: inputs.waterSource,
    seedingSeason: inputs.seedingSeason,
  };
}

// ─── Health / availability ──────────────────────────────────────────────────

export async function fetchHealth() {
  return request('/health');
}

// ─── Crop Type Prediction ───────────────────────────────────────────────────

export async function predictCropType(inputs, modelVariant = 'feature_engineering') {
  const payload = { ...toSpringRequest(inputs), modelVariant };
  return request('/api/v1/predictions/crop-type', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  }, true);
}

// ─── Crop Yield Prediction ──────────────────────────────────────────────────

export async function predictCropYield(inputs, modelVariant = 'feature_engineering') {
  const payload = { ...toSpringRequest(inputs), modelVariant };
  return request('/api/v1/predictions/crop-yield', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  }, true);
}

// ─── Yield Level Prediction (binary Low/High) ───────────────────────────────

export async function predictYieldLevel(inputs, modelVariant = 'feature_engineering') {
  const payload = { ...toSpringRequest(inputs), modelVariant };
  return request('/api/v1/predictions/yield-level', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  }, true);
}

// ─── Prediction History ─────────────────────────────────────────────────────
// Paginated, authenticated, farmer-scoped. Never cached (changes on every run).

export async function fetchPredictionHistory(page = 0, size = 10) {
  return request(`/api/v1/predictions/history?page=${page}&size=${size}`, {}, true);
}

// ─── Read-only GET dedup cache ──────────────────────────────────────────────
// Predictions and health are always fresh. Read-only lookups (historical trends,
// model comparison) return stable data, so we reuse the in-flight/result promise
// to avoid redundant network calls (e.g. React StrictMode double-invocation and
// Dashboard remounts on navigation).

const _getCache = new Map();

function cachedGet(key, loader) {
  if (_getCache.has(key)) return _getCache.get(key);
  const promise = loader().catch(err => {
    _getCache.delete(key);
    throw err;
  });
  _getCache.set(key, promise);
  return promise;
}

// ─── Model Comparison ───────────────────────────────────────────────────────

export function getModelComparison(inputs, task = 'crop_type') {
  const params = new URLSearchParams({
    task,
    region: inputs.region,
    year: String(inputs.year),
    crop_type: inputs.cropType,
    sown_acre: String(inputs.sownAcre),
    soil_type: inputs.soilType,
    avg_temperature: String(inputs.avgTemperature),
    total_rainfall: String(inputs.totalRainfall),
    avg_humidity: String(inputs.avgHumidity),
    water_source: inputs.waterSource,
    seeding_season: inputs.seedingSeason,
  });
  const key = `/compare?${params.toString()}`;
  return cachedGet(key, () => request(key));
}

// ─── Historical Trends ──────────────────────────────────────────────────────
// Returns real historical values from the backend dataset. Surfaces errors and
// never fabricates values.

export function getHistoricalTrends(region, cropType) {
  const params = new URLSearchParams({ region, crop_type: cropType });
  const key = `/historical?${params.toString()}`;
  return cachedGet(key, () => request(`/historical?${params.toString()}`));
}

// ─── Historical Overview ─────────────────────────────────────────────────────
// Returns real per-crop historical yield series for a region plus the available
// year range. Surfaces errors and never fabricates values.

export function getHistoricalOverview(region) {
  const params = new URLSearchParams({ region });
  const key = `/historical/overview?${params.toString()}`;
  return cachedGet(key, () => request(`/historical/overview?${params.toString()}`));
}

// ─── Data Statistics ─────────────────────────────────────────────────────────
// Returns descriptive statistics computed from the real backend dataset. Stable
// read-only data, so we reuse the dedup cache.

export function getDataStatistics() {
  const key = '/stats';
  return cachedGet(key, () => request(key));
}

// ─── Descriptive Mining (Association Rules) ───────────────────────────────────
// Surfaces the repository's existing association-rule mining outputs (real CSV
// data) and the availability of other descriptive-mining components.

export function getDescriptiveMining() {
  const key = '/descriptive-mining';
  return cachedGet(key, () => request(key));
}

// ─── Clustering Analysis ─────────────────────────────────────────────────────

export function getClusteringOverview() {
  const key = '/clustering/overview';
  return cachedGet(key, () => request(key));
}

export function getClusteringOptimalK() {
  const key = '/clustering/optimal-k';
  return cachedGet(key, () => request(key));
}

export function getClusteringProfiles() {
  const key = '/clustering/profiles';
  return cachedGet(key, () => request(key));
}

export function getClusteringEvaluation() {
  const key = '/clustering/evaluation';
  return cachedGet(key, () => request(key));
}

// ─── Chapter 4 ROC / AUC Evaluation (Crop Type) ──────────────────────────────
// Returns REAL per-class AUC + test support read from the Chapter 4 result files
// and the real one-vs-rest ROC curve points recomputed from the deployed model
// artifacts. `variant` is 'baseline' or 'feature_engineering'.

export function getRocEvaluation(variant = 'feature_engineering') {
  const params = new URLSearchParams({ variant });
  const key = `/evaluation/roc?${params.toString()}`;
  return cachedGet(key, () => request(`/evaluation/roc?${params.toString()}`));
}

// ─── Crop Yield Evaluation (Actual vs Predicted / CV / Explainability) ────
// Returns REAL data computed from the deployed crop_yield models on the held-out
// 2023 test set. Unavailable variants are reported, never fabricated.

export function getCropYieldActualVsPredicted(variant = 'feature_engineering') {
  const params = new URLSearchParams({ variant });
  const key = `/evaluation/crop-yield/actual-vs-predicted?${params.toString()}`;
  return cachedGet(key, () => request(key));
}

export function getCropYieldCrossValidation() {
  const key = '/evaluation/crop-yield/cross-validation';
  return cachedGet(key, () => request(key));
}

export function getCropYieldFeatureImportance(variant = 'feature_engineering') {
  const params = new URLSearchParams({ variant });
  const key = `/evaluation/crop-yield/feature-importance?${params.toString()}`;
  return cachedGet(key, () => request(key));
}

// ─── Crop Yield Level Evaluation (binary ROC/AUC + 5-Fold Stratified CV) ────
// Returns REAL binary ROC/AUC (2023 test set) and 5-Fold Stratified CV
// (2012-2022 training data only) computed from the yield_level MLPs.
// Baseline is guarded (target-leakage inputs) and reported unavailable.

export function getYieldLevelRoc(variant = 'feature_engineering') {
  const params = new URLSearchParams({ variant });
  const key = `/evaluation/yield-level/roc?${params.toString()}`;
  return cachedGet(key, () => request(key));
}

export function getYieldLevelRocAvailable() {
  const key = '/evaluation/yield-level/roc/available';
  return cachedGet(key, () => request(key));
}

export function getYieldLevelCrossValidation(randomSeed = 42, nSplits = 5) {
  const params = new URLSearchParams({ random_seed: String(randomSeed), n_splits: String(nSplits) });
  const key = `/evaluation/yield-level/cross-validation?${params.toString()}`;
  return cachedGet(key, () => request(key));
}

// ─── Farms (Spring Boot) ────────────────────────────────────────────────────

export async function fetchFarms() {
  return request('/api/v1/farms', {}, true);
}

export async function createFarm(body) {
  return request('/api/v1/farms', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  }, true);
}

export async function updateFarm(farmId, body) {
  return request(`/api/v1/farms/${farmId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  }, true);
}

export async function archiveFarm(farmId) {
  return request(`/api/v1/farms/${farmId}`, {
    method: 'DELETE',
  }, true);
}

// ─── Locations (Spring Boot) ────────────────────────────────────────────────

export async function fetchRegions() {
  return request('/api/v1/locations/regions', {}, true);
}

export async function fetchTownships(regionId) {
  const params = new URLSearchParams({ regionId });
  return request(`/api/v1/locations/townships?${params.toString()}`, {}, true);
}

// ─── Official Crop IDs (from V13__official_crop_seeds.sql) ───────────────────

export const OFFICIAL_CROP_IDS = {
  Paddy: 'e6712fb2-d9bd-58f0-8e31-b9bec2d92b71',
  Maize: '482f1f87-b804-567a-82d1-a8894b0557ca',
  Wheat: 'ac212bbc-badc-5a74-8367-b1fcd9c0bbdd',
  'Bocatepe(Cow Pea)': '020ee87d-6c6c-5a5d-b3ce-7ff244cbe1a2',
  'Butter Bean': '4760071f-a0f2-5309-8ad8-7b5832ec7507',
  'Gram(Chick pea)': 'c134b35f-3684-562c-8273-7fafbbfd1757',
  'Matpe(Blackgram)': '3305fea5-90bc-523b-aa4b-4515fda6073d',
  'Panauk(Krishna mung)': '3686ca1d-c62c-5d4d-be01-8e71743bcc95',
  'Pebyugale(Duffin bean)': 'f171e2b0-5ee6-5382-8a4f-642a026aad81',
  'Pedisein(Greengram)': '3ca23352-6a51-51b6-b0c7-39c6e686384d',
  'Pegya(Lima bean)': '91732505-e5a5-57a0-b5af-45fa719f4f6c',
  'Pegyi(Lablab bean)': 'd66016c5-eb2f-5b44-a3d9-0b0324eb58b9',
  'Pelun(Cow pea)': '194fd7b8-9756-5a3d-a737-a711715b0548',
  'Pesingon(Pigeon pea)': '0c29aa00-6b87-51b7-9788-05f82c7db834',
  'Peyin(Rice bean)': '80050357-daa7-5d52-a66f-148a2696a8c8',
  'Sadawpe(Garden pea)': 'f2eb08c3-ddee-5b64-8bee-59310b9b3472',
  'Groundnut(Rain)': 'b1880a6b-56ec-5790-9379-65c59ec34548',
  'Groundnut(Winter)': '98cbbd03-051d-5b68-823a-e13277978d7a',
  'Peboke(Soy bean)': 'b9d6cf11-ad73-5691-a570-63af181994b7',
  'Sesamum(Early)': 'ccd7c7c3-f586-5b11-9661-bb11eff1a067',
  'Sesamum(Late)': 'c80ce781-1240-51c4-8b38-d20671b3383b',
  'Sesamum(Summer)': '3dd0e9df-d3da-503b-9c56-ecf9d0f38d2b',
  Sunflower: '64325a24-c132-59f3-adc2-0061de684bf4',
  Chillie: '2cac46f6-bb25-5ab4-9ce7-e501c18b37a6',
  Garlic: '9c196fa4-81b2-52f0-b2c8-4f09d0c67fe8',
  Onion: '2e9c2347-11d1-527b-8b8f-86d85a4d1054',
  Potato: '89f5df6e-e021-5d76-8b03-6cd9037d2996',
  Plantain: '3228755a-8ca9-5580-b1b2-074611727471',
  Beteleaves: '56a957f9-7ae8-5960-be63-607c7e466a5a',
  Betelnut: '9467dd3f-7bd9-524b-8428-05351dbbc5a7',
  Coffee: '2272087e-fc31-5037-ac54-a2076f8aea48',
  Sugarcane: '9e36e018-09bf-506f-88f7-374384a99416',
  Tea: '97c4e9d7-0eef-506d-8234-cc36dd0599ae',
};

// ─── Crop Management (Spring Boot) ──────────────────────────────────────────

export async function fetchCropCategories() {
  return request('/api/v1/locations/regions', {}, true);
}

export async function fetchOfficialCrops(categoryId) {
  const params = new URLSearchParams();
  if (categoryId) params.append('categoryId', categoryId);
  return request(`/api/v1/crop-varieties?${params.toString()}`, {}, true);
}

export async function fetchCropVarieties(cropId) {
  const params = new URLSearchParams();
  if (cropId) params.append('cropId', cropId);
  return request(`/api/v1/crop-varieties?${params.toString()}`, {}, true);
}

export async function createCropVariety(cropId, name, description) {
  return request('/api/v1/crop-varieties', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ cropId, name, description }),
  }, true);
}

export async function fetchFarmCrops(farmId) {
  return request(`/api/v1/farm-crops/farm/${farmId}`, {}, true);
}

export async function createFarmCrop(body) {
  return request('/api/v1/farm-crops', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  }, true);
}

export async function updateFarmCropStatus(id, newStatus) {
  const params = new URLSearchParams({ newStatus });
  return request(`/api/v1/farm-crops/${id}/status?${params.toString()}`, {
    method: 'PATCH',
  }, true);
}

// ─── Cultivation Guides (Spring Boot) ───────────────────────────────────────

/** Active OFFICIAL crops — used for the guide list crop filter. */
export async function fetchCrops() {
  return request('/api/v1/crops', {}, true);
}

/**
 * The signed-in farmer's own crops: planting crops (PLANNED/GROWING on
 * their farms) plus active profile (custom) crops. Powers the
 * personalized "my crops" section of the guides page.
 */
export async function fetchMyCrops() {
  return request('/api/v1/my/crops', {}, true);
}

/**
 * Paged, published-only cultivation guide search.
 * Server localizes text Myanmar-first (lang=my default) with English fallback.
 * `cropIds` (array) restricts results to a set of crops — used for the
 * personalized "guides for my crops" section.
 */
export async function fetchCropGuides({
  page = 0,
  size = 10,
  search = '',
  cropId = '',
  season = '',
  regionId = '',
  lang = 'my',
  cropIds = null,
} = {}) {
  const params = new URLSearchParams();
  params.set('page', String(page));
  params.set('size', String(size));
  params.set('lang', lang);
  if (search) params.set('search', search);
  if (cropId) params.set('cropId', cropId);
  if (season) params.set('season', season);
  if (regionId) params.set('regionId', regionId);
  if (Array.isArray(cropIds) && cropIds.length > 0) {
    params.set('cropIds', cropIds.join(','));
  }
  return request(`/api/v1/crop-guides?${params.toString()}`, {}, true);
}

/** Full guide detail (overview, stages, calendar, fertilizers, pests, media, sources). */
export async function fetchCropGuide(guideId, lang = 'my') {
  return request(`/api/v1/crop-guides/${guideId}?lang=${encodeURIComponent(lang)}`, {}, true);
}

export async function fetchCropGuideStages(guideId, lang = 'my') {
  return request(`/api/v1/crop-guides/${guideId}/stages?lang=${encodeURIComponent(lang)}`, {}, true);
}

export async function fetchCropGuideCalendar(guideId, lang = 'my') {
  return request(`/api/v1/crop-guides/${guideId}/calendar?lang=${encodeURIComponent(lang)}`, {}, true);
}

export async function fetchCropGuidePests(guideId, lang = 'my') {
  return request(`/api/v1/crop-guides/${guideId}/pests?lang=${encodeURIComponent(lang)}`, {}, true);
}

export async function fetchCropGuideFertilizers(guideId, lang = 'my') {
  return request(`/api/v1/crop-guides/${guideId}/fertilizers?lang=${encodeURIComponent(lang)}`, {}, true);
}
