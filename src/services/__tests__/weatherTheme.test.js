import { describe, expect, it } from 'vitest';
import {
  getConditionTheme,
  getTemperatureTheme,
  TEMPERATURE_LEVELS,
} from '../weatherTheme';

describe('getTemperatureTheme', () => {
  it('classifies temperatures into the four heat levels', () => {
    expect(getTemperatureTheme(5).key).toBe('cold');
    expect(getTemperatureTheme(12).key).toBe('cold');
    expect(getTemperatureTheme(13).key).toBe('mild');
    expect(getTemperatureTheme(26).key).toBe('mild');
    expect(getTemperatureTheme(27).key).toBe('warm');
    expect(getTemperatureTheme(34).key).toBe('warm');
    expect(getTemperatureTheme(35).key).toBe('hot');
    expect(getTemperatureTheme(42).key).toBe('hot');
  });

  it('returns theme tokens, never hardcoded hex values', () => {
    for (const level of TEMPERATURE_LEVELS) {
      expect(level.color).toMatch(/^var\(--color-temp-[a-z]+\)$/);
    }
    expect(getTemperatureTheme(30).color).toBe('var(--color-temp-warm)');
  });

  it('falls back to mild for missing or invalid input', () => {
    expect(getTemperatureTheme(undefined).key).toBe('mild');
    expect(getTemperatureTheme(null).key).toBe('mild');
    expect(getTemperatureTheme('hot').key).toBe('mild');
    expect(getTemperatureTheme(NaN).key).toBe('mild');
  });

  it('accepts numeric strings from API payloads', () => {
    expect(getTemperatureTheme('36').key).toBe('hot');
  });
});

describe('getConditionTheme', () => {
  it('maps WMO weather codes to condition colours', () => {
    expect(getConditionTheme(0).key).toBe('clear');
    expect(getConditionTheme(1).key).toBe('clear');
    expect(getConditionTheme(3).key).toBe('cloud');
    expect(getConditionTheme(45).key).toBe('cloud');
    expect(getConditionTheme(61).key).toBe('rain');
    expect(getConditionTheme(81).key).toBe('rain');
    expect(getConditionTheme(71).key).toBe('snow');
    expect(getConditionTheme(85).key).toBe('snow');
    expect(getConditionTheme(95).key).toBe('storm');
    expect(getConditionTheme(99).key).toBe('storm');
  });

  it('uses the night tint for clear skies after dark', () => {
    expect(getConditionTheme(0, true).key).toBe('clear');
    expect(getConditionTheme(0, false).key).toBe('night');
    expect(getConditionTheme(1, false).color).toBe('var(--color-cond-night)');
  });

  it('returns theme tokens and safe fallbacks', () => {
    expect(getConditionTheme(61).color).toBe('var(--color-cond-rain)');
    expect(getConditionTheme(undefined).key).toBe('cloud');
    expect(getConditionTheme('bad').key).toBe('cloud');
  });
});
