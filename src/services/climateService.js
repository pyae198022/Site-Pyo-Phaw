// Annual climate normals for a location, used to prefill prediction inputs
// with values that match the training dataset's semantics ( yearly mean
// temperature, yearly rainfall total, yearly mean humidity ).

const ARCHIVE_URL = 'https://archive-api.open-meteo.com/v1/archive';
const GEOCODING_URL = 'https://geocoding-api.open-meteo.com/v1/search';

// Read-only GET dedup: React StrictMode double-invokes effects.
const _cache = new Map();

function cached(key, loader) {
  if (_cache.has(key)) return _cache.get(key);
  const promise = loader().catch((err) => {
    _cache.delete(key);
    throw err;
  });
  _cache.set(key, promise);
  return promise;
}

// Resolves map coordinates for a place name. Prefers matches inside Myanmar.
export function geocodeByName(name) {
  const key = `geo:${name}`;
  return cached(key, async () => {
    const params = new URLSearchParams({
      name,
      count: '5',
      language: 'en',
      format: 'json',
    });
    const response = await fetch(`${GEOCODING_URL}?${params}`);
    if (!response.ok) return null;
    const data = await response.json();
    const results = Array.isArray(data?.results) ? data.results : [];
    const hit = results.find((r) => r.country_code === 'MM') || results[0];
    return hit ? { latitude: hit.latitude, longitude: hit.longitude } : null;
  });
}

const mean = (values) => {
  const valid = values.filter((v) => Number.isFinite(v));
  return valid.length ? valid.reduce((a, b) => a + b, 0) / valid.length : null;
};

const sum = (values) => {
  const valid = values.filter((v) => Number.isFinite(v));
  return valid.length ? valid.reduce((a, b) => a + b, 0) : null;
};

// Yearly climate statistics for a coordinate pair (ERA5 reanalysis).
// Returns { avgTemperature, totalRainfall, avgHumidity } or null.
export function fetchAnnualClimate(coords, year) {
  const key = `climate:${coords.latitude}:${coords.longitude}:${year}`;
  return cached(key, async () => {
    const params = new URLSearchParams({
      latitude: String(coords.latitude),
      longitude: String(coords.longitude),
      start_date: `${year}-01-01`,
      end_date: `${year}-12-31`,
      daily: 'temperature_2m_mean,precipitation_sum,relative_humidity_2m_mean',
      timezone: 'auto',
    });
    const response = await fetch(`${ARCHIVE_URL}?${params}`);
    if (!response.ok) return null;
    const data = await response.json();
    const daily = data?.daily;
    if (!daily?.time?.length) return null;

    const avgTemperature = mean(daily.temperature_2m_mean || []);
    const totalRainfall = sum(daily.precipitation_sum || []);
    const avgHumidity = mean(daily.relative_humidity_2m_mean || []);
    if (avgTemperature == null || totalRainfall == null || avgHumidity == null) {
      return null;
    }

    return {
      avgTemperature: Math.round(avgTemperature * 10) / 10,
      totalRainfall: Math.round(totalRainfall),
      avgHumidity: Math.round(avgHumidity),
    };
  });
}
