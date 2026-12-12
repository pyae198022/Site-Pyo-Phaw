/**
 * Evaluates current & daily Open-Meteo forecast data to produce
 * concise, actionable farm to-do recommendations and score user tasks.
 */

export function analyzeWeatherConditions(weather) {
  const current = weather?.current;
  if (!current) return null;

  const temp = Number(current.temperature_2m ?? 28);
  const humidity = Number(current.relative_humidity_2m ?? 60);
  const precipitation = Number(current.precipitation ?? 0);
  const wind = Number(current.wind_speed_10m ?? 0);
  const weatherCode = Number(current.weather_code ?? 0);
  const tempMax = Number(weather?.daily?.temperature_2m_max?.[0] ?? temp);
  const rainChance = Number(weather?.daily?.precipitation_probability_max?.[0] ?? 0);

  const isStorm = weatherCode >= 95;
  const isRainingNow = precipitation >= 0.5 || (weatherCode >= 51 && weatherCode <= 82);
  const isRainLikely = isStorm || isRainingNow || rainChance >= 60;
  const isWindy = wind >= 20;
  const isHotDry = tempMax >= 34 || (temp >= 31 && humidity < 55 && rainChance < 25);
  const isHighHumidity = humidity >= 80 && !isRainLikely;
  const isClearDry = weatherCode <= 2 && rainChance < 25 && humidity < 72 && !isWindy;

  return {
    temp,
    tempMax,
    humidity,
    precipitation,
    wind,
    weatherCode,
    rainChance,
    isStorm,
    isRainingNow,
    isRainLikely,
    isWindy,
    isHotDry,
    isHighHumidity,
    isClearDry,
  };
}

/**
 * Returns up to 3 concise weather-driven action IDs with priority tone:
 * tone: 'do' | 'good' | 'avoid'
 */
export function getWeatherTodoItems(weather) {
  const cond = analyzeWeatherConditions(weather);
  if (!cond) return [];

  const items = [];

  if (cond.isRainLikely) {
    items.push({ id: 'checkDrainage', tone: 'do' });
    items.push({ id: 'delaySpraying', tone: 'avoid' });
    items.push({ id: 'protectHarvest', tone: 'do' });
    return items.slice(0, 3);
  }

  if (cond.isWindy) {
    items.push({ id: 'avoidWindSpray', tone: 'avoid' });
    items.push({ id: 'checkSupports', tone: 'do' });
  } else {
    items.push({ id: 'goodForSprayFertilize', tone: 'good' });
  }

  if (cond.isHotDry) {
    items.push({ id: 'waterEarlyOrEvening', tone: 'do' });
  } else if (cond.isHighHumidity) {
    items.push({ id: 'inspectPestsFungus', tone: 'do' });
  } else if (cond.isClearDry) {
    items.push({ id: 'goodForSunDrying', tone: 'good' });
  } else {
    items.push({ id: 'weedingFieldWork', tone: 'good' });
  }

  if (items.length < 3 && !cond.isWindy) {
    items.push({ id: 'weedingFieldWork', tone: 'good' });
  }

  // Deduplicate by id while preserving order
  const seen = new Set();
  return items.filter((item) => {
    if (seen.has(item.id)) return false;
    seen.add(item.id);
    return true;
  }).slice(0, 3);
}

const SPRAY_KEYWORDS = /spray|pesticide|herbicide|fungicide|fertil|urea|ဆေး|ပိုးသတ်|မြေသြဇာ|ပေါင်းသတ်/i;
const WATER_KEYWORDS = /water|irrigat|pump|ရေလောင်း|ရေသွင်း/i;
const HARVEST_DRY_KEYWORDS = /harvest|dry|sun|thresh|ရိတ်|နေလှန်း|ခြွေ/i;

/**
 * Rates a user's saved farm task against today's (or that date's) weather.
 * Returns 'good' | 'caution' | 'delay' | null
 */
export function getTaskWeatherStatus(task, weather) {
  const cond = analyzeWeatherConditions(weather);
  if (!cond || !task) return null;

  const title = `${task.title || ''} ${task.crop || ''}`;
  const dailyTimes = weather?.daily?.time || [];
  const dayIdx = task.date ? dailyTimes.indexOf(task.date) : 0;
  const targetIdx = dayIdx >= 0 ? dayIdx : 0;
  const targetRainChance = Number(
    weather?.daily?.precipitation_probability_max?.[targetIdx] ?? cond.rainChance,
  );
  const rainRisk = (targetIdx === 0 && cond.isRainingNow) || targetRainChance >= 60;

  if (SPRAY_KEYWORDS.test(title)) {
    if (rainRisk || (targetIdx === 0 && cond.isWindy)) return 'delay';
    return 'good';
  }
  if (HARVEST_DRY_KEYWORDS.test(title)) {
    if (rainRisk) return 'delay';
    return 'good';
  }
  if (WATER_KEYWORDS.test(title)) {
    if (rainRisk) return 'caution';
    return 'good';
  }

  if (rainRisk) return 'caution';
  return 'good';
}
