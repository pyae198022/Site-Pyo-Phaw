// Shared prediction form defaults and the prefill merge rule.
// Kept outside components so PredictionForm, usePredictionDefaults, and the
// prediction pages can share them without import cycles.

export const DEFAULT_INPUTS = {
  region: 'Mandalay',
  soilType: 'Acrisols / Ferralsols / Red Earth',
  waterSource: 'Rainfed',
  seedingSeason: 'Rainy',
  avgTemperature: 28,
  totalRainfall: 1000,
  avgHumidity: 80,
  year: 2023,
  sownAcre: 200,
  cropType: 'Paddy',
};

// Fills only fields the user has not touched (still at their default value),
// so prefills from usePredictionDefaults never overwrite edits. Starting from
// DEFAULT_INPUTS (as "Clear changes" does) fills every provided default.
export function mergePredictionDefaults(prev, defaults) {
  if (!defaults) return prev;

  let next = null;
  const apply = (key, value) => {
    if (value == null) return;
    if (prev[key] !== DEFAULT_INPUTS[key]) return;
    if (prev[key] === value) return;
    if (!next) next = { ...prev };
    next[key] = value;
  };

  apply('region', defaults.region);
  apply('sownAcre', defaults.sownAcre);
  apply('avgTemperature', defaults.avgTemperature);
  apply('totalRainfall', defaults.totalRainfall);
  apply('avgHumidity', defaults.avgHumidity);

  return next ?? prev;
}
