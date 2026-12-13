/**
 * Colour themes for the dashboard weather & temperature card.
 *
 * Colours are returned as CSS custom properties emitted by the Tailwind
 * `@theme` block in src/index.css, so the card always matches the design
 * tokens instead of hardcoded hex values.
 *
 * Contrast: every accent listed here is ≥ 4.5:1 against the card surface
 * (forest-900, #13432e).
 */

export const TEMPERATURE_LEVELS = [
  { key: 'cold', max: 12, color: 'var(--color-temp-cold)' },
  { key: 'mild', max: 26, color: 'var(--color-temp-mild)' },
  { key: 'warm', max: 34, color: 'var(--color-temp-warm)' },
  { key: 'hot', max: Infinity, color: 'var(--color-temp-hot)' },
];

const DEFAULT_LEVEL = TEMPERATURE_LEVELS[1];

/**
 * Maps a temperature in °C to a heat level for card colouring.
 * Non-numeric input falls back to the "mild" level so the card never
 * renders an unstyled or broken value.
 * @param {number|string} celsius
 * @returns {{key: string, color: string}}
 */
export function getTemperatureTheme(celsius) {
  const value = celsius == null || celsius === '' ? NaN : Number(celsius);
  if (!Number.isFinite(value)) return DEFAULT_LEVEL;
  return TEMPERATURE_LEVELS.find((level) => value <= level.max) || DEFAULT_LEVEL;
}

const CONDITION_THEMES = {
  clear: 'var(--color-cond-clear)',
  night: 'var(--color-cond-night)',
  cloud: 'var(--color-cond-cloud)',
  rain: 'var(--color-cond-rain)',
  storm: 'var(--color-cond-storm)',
  snow: 'var(--color-cond-snow)',
};

/**
 * Maps an Open-Meteo (WMO) weather code to a condition colour theme.
 * @param {number|string} code
 * @param {boolean} [isDay=true]
 * @returns {{key: string, color: string}}
 */
export function getConditionTheme(code, isDay = true) {
  const value = code == null || code === '' ? NaN : Number(code);
  let key;

  if (!Number.isFinite(value)) {
    key = 'cloud';
  } else if (value >= 95) {
    key = 'storm';
  } else if ((value >= 71 && value <= 77) || value === 85 || value === 86) {
    key = 'snow';
  } else if ((value >= 51 && value <= 67) || (value >= 80 && value <= 82)) {
    key = 'rain';
  } else if (value === 45 || value === 48) {
    key = 'cloud';
  } else if (value <= 1) {
    key = isDay ? 'clear' : 'night';
  } else {
    key = 'cloud';
  }

  return { key, color: CONDITION_THEMES[key] };
}
