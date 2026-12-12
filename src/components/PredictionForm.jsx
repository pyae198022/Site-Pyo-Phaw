import React, { useId, useState } from 'react';
import {
  RotateCcw,
  AlertTriangle,
  ChevronDown,
  Minus,
  Plus,
  SlidersHorizontal,
} from 'lucide-react';
import {
  REGIONS,
  SOIL_TYPES,
  WATER_SOURCES,
  CROP_TYPES,
  SEEDING_SEASONS,
  MODEL_VARIANTS,
} from '../services/apiService';
import { DEFAULT_INPUTS, mergePredictionDefaults } from '../services/predictionDefaults';
import { useLanguage } from '../context/LanguageContext';
import {
  getCropLabel,
  getRegionLabel,
  getSeasonLabel,
  getSoilLabel,
  getWaterLabel,
} from '../i18n/translations';

const DATASET_RANGES = {
  avgTemperature: { min: 21.06, max: 29.19, unit: '°C' },
  totalRainfall: { min: 270.44, max: 10036.74, unit: 'mm' },
  avgHumidity: { min: 70.05, max: 93, unit: '%' },
  year: { min: 2012, max: 2023, unit: '' },
};

const QUICK_ACRES = [1, 3, 5, 10, 20, 50];

function SelectField({ id, label, value, onChange, options, hint, placeholder }) {
  return (
    <div className="space-y-1.5 min-w-0">
      <div className="flex items-baseline justify-between gap-2">
        <label htmlFor={id} className="block text-sm font-semibold text-[#17231b]">
          {label}
        </label>
        {hint && (
          <span className="text-xs font-medium text-[#1b4d38] truncate" title={hint}>
            {hint}
          </span>
        )}
      </div>
      <div className="relative">
        <select
          id={id}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className="select-field"
        >
          <option value="">{placeholder}</option>
          {options.map((opt) => (
            <option key={opt.value} value={opt.value}>
              {opt.label}
            </option>
          ))}
        </select>
        <ChevronDown
          size={17}
          className="pointer-events-none absolute right-3.5 top-1/2 -translate-y-1/2 text-[#657268]"
          aria-hidden="true"
        />
      </div>
    </div>
  );
}

function SegmentedField({ label, value, onChange, options }) {
  return (
    <fieldset className="space-y-2 min-w-0">
      <legend className="text-sm font-semibold text-[#17231b]">{label}</legend>
      <div className="segment-track w-full">
        {options.map((opt) => {
          const on = value === opt.value;
          return (
            <button
              key={opt.value}
              type="button"
              aria-pressed={on}
              onClick={() => onChange(opt.value)}
              className={`segment-item flex-1 min-w-[6.5rem] ${
                on ? 'segment-item-active' : 'segment-item-inactive'
              }`}
            >
              {opt.label}
            </button>
          );
        })}
      </div>
    </fieldset>
  );
}

function ClimateTile({
  id,
  label,
  value,
  onChange,
  min,
  max,
  step,
  unit,
  typicalKey,
  typicalText,
  outsideText,
}) {
  const typical = typicalKey ? DATASET_RANGES[typicalKey] : null;
  const outside = typical && (value < typical.min || value > typical.max);

  return (
    <div
      className={`rounded-xl border p-3.5 space-y-2.5 min-w-0 ${
        outside ? 'border-[#e6be75] bg-[#fdf9ee]' : 'border-[#e4e1d8] bg-white'
      }`}
    >
      <div className="flex items-center justify-between gap-2">
        <label htmlFor={id} className="text-sm font-medium text-[#17231b]">
          {label}
        </label>
        <div className="flex items-center gap-1 shrink-0">
          <input
            id={`${id}-num`}
            type="number"
            min={min}
            max={max}
            step={step}
            value={value}
            onChange={(e) => onChange(Number(e.target.value))}
            className="w-22 px-2 py-1 text-right text-sm font-mono font-semibold text-[#17231b] bg-[#f7f6f2] border border-[#cfcbb9] rounded-lg focus:outline-none focus:border-[#1b4d38]"
            aria-label={`${label} value`}
          />
          {unit && <span className="text-xs text-[#515e54] w-7">{unit}</span>}
        </div>
      </div>
      <input
        id={id}
        type="range"
        min={min}
        max={max}
        step={step}
        value={Number.isFinite(value) ? value : min}
        onChange={(e) => onChange(Number(e.target.value))}
        className="form-range"
      />
      <div className="flex justify-between gap-2 text-xs text-[#657268]">
        <span>
          {min}
          {unit}
        </span>
        {typical && (
          <span className={outside ? 'text-[#894d14] font-medium' : ''}>
            {outside ? outsideText : typicalText}: {typical.min}–{typical.max}
            {typical.unit}
          </span>
        )}
        <span>
          {max}
          {unit}
        </span>
      </div>
    </div>
  );
}

export default function PredictionForm({
  inputs,
  setInputs,
  modelVariant,
  setModelVariant,
  onPredict,
  loading,
  showCropType = false,
  hideVariants = false,
  taskLabel,
  task = 'crop_type',
  availability = null,
  farmDefaults = null,
}) {
  const uid = useId();
  const { t, lang } = useLanguage();
  const [showWeather, setShowWeather] = useState(false);
  const [validationError, setValidationError] = useState('');

  const handleReset = () => {
    setValidationError('');
    setInputs(
      farmDefaults
        ? mergePredictionDefaults({ ...DEFAULT_INPUTS }, farmDefaults)
        : { ...DEFAULT_INPUTS },
    );
  };

  const updateField = (field, value) => {
    setValidationError('');
    setInputs((prev) => ({ ...prev, [field]: value }));
  };

  const variantOptions = MODEL_VARIANTS[task] || MODEL_VARIANTS.crop_type;
  const chosenVariantUnavailable =
    availability && modelVariant in availability && availability[modelVariant] === false;

  const handleSubmit = (e) => {
    e.preventDefault();
    if (loading || chosenVariantUnavailable) return;

    const missing = [];
    if (!inputs.region) missing.push(t.form.region);
    if (!inputs.soilType) missing.push(t.form.soilType);
    if (showCropType && !inputs.cropType) missing.push(t.form.cropType);
    if (!inputs.waterSource) missing.push(t.form.waterSource);
    if (!inputs.seedingSeason) missing.push(t.form.seedingSeason);

    if (missing.length > 0) {
      setValidationError(`${t.form.missingFields}${missing.join(', ')}`);
      return;
    }

    setValidationError('');
    onPredict();
  };

  const regionOptions = REGIONS.map((r) => ({ value: r, label: getRegionLabel(r, lang) }));
  const soilOptions = SOIL_TYPES.map((s) => ({ value: s, label: getSoilLabel(s, lang) }));
  const cropOptions = CROP_TYPES.map((c) => ({ value: c, label: getCropLabel(c, lang) }));
  const waterOptions = WATER_SOURCES.map((w) => ({ value: w, label: getWaterLabel(w, lang) }));
  const seasonOptions = SEEDING_SEASONS.map((s) => ({ value: s, label: getSeasonLabel(s, lang) }));

  const currentAcres = Number.isFinite(Number(inputs.sownAcre)) ? Number(inputs.sownAcre) : 1;

  const adjustAcres = (delta) => {
    const next = Math.max(0.5, Math.round((currentAcres + delta) * 10) / 10);
    updateField('sownAcre', next);
  };

  return (
    <form onSubmit={handleSubmit} className="surface-card overflow-hidden">
      <div className="p-5 sm:p-7 space-y-6">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div>
            <h2 className="text-base sm:text-lg font-bold text-[#17231b]">
              {t.form.sectionTitle}
            </h2>
            <p className="text-sm text-[#515e54] mt-0.5">{t.form.sectionSubtitle}</p>
          </div>
          <button
            type="button"
            onClick={handleReset}
            className="inline-flex min-h-9 items-center gap-1.5 text-xs font-semibold text-[#515e54] hover:text-[#17231b] px-2.5 py-1.5 rounded-lg hover:bg-[#f1efe8] transition-colors shrink-0 cursor-pointer"
          >
            <RotateCcw size={13} aria-hidden="true" />
            {t.form.resetBtn}
          </button>
        </div>

        {validationError && (
          <div
            role="alert"
            className="flex items-start gap-2.5 rounded-xl border border-[#f4c7c7] bg-[#fef4f4] px-3.5 py-3 text-sm text-[#8d1c1c]"
          >
            <AlertTriangle size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
            <span>{validationError}</span>
          </div>
        )}

        {!hideVariants && (
          <div className="space-y-2">
            <p className="text-xs font-semibold text-[#515e54] uppercase tracking-wide">
              Model variant
            </p>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-3" role="radiogroup" aria-label="Model variant">
              {variantOptions.map((variant) => {
                const available = availability
                  ? availability[variant.id] !== false
                  : !variant.guarded;
                const selected = modelVariant === variant.id;
                const disabled = available === false;
                return (
                  <button
                    key={variant.id}
                    type="button"
                    role="radio"
                    aria-checked={selected}
                    disabled={disabled}
                    onClick={() => setModelVariant(variant.id)}
                    className={`p-4 rounded-xl border text-left transition-all cursor-pointer ${
                      selected
                        ? 'border-[#1b4d38] bg-[#f4f8f5]'
                        : disabled
                          ? 'border-gray-200 bg-gray-50 opacity-60 cursor-not-allowed'
                          : 'border-[#e4e1d8] bg-white hover:border-[#9ba89d]'
                    }`}
                  >
                    <span className="text-sm font-semibold text-[#17231b]">{variant.name}</span>
                    <p className="text-xs text-[#515e54] mt-1">{variant.description}</p>
                  </button>
                );
              })}
            </div>
          </div>
        )}

        {/* Primary Field Details */}
        <div className={`grid gap-4 ${showCropType ? 'sm:grid-cols-2 lg:grid-cols-3' : 'sm:grid-cols-2'}`}>
          <SelectField
            id={`${uid}-region`}
            label={t.form.region}
            value={inputs.region}
            onChange={(v) => updateField('region', v)}
            options={regionOptions}
            placeholder={t.form.selectPlaceholder}
            hint={farmDefaults?.regionHint || null}
          />
          <SelectField
            id={`${uid}-soil`}
            label={t.form.soilType}
            value={inputs.soilType}
            onChange={(v) => updateField('soilType', v)}
            options={soilOptions}
            placeholder={t.form.selectPlaceholder}
          />
          {showCropType && (
            <SelectField
              id={`${uid}-crop`}
              label={t.form.cropType}
              value={inputs.cropType}
              onChange={(v) => updateField('cropType', v)}
              options={cropOptions}
              placeholder={t.form.selectPlaceholder}
            />
          )}
        </div>

        <div className="grid sm:grid-cols-2 gap-5 pt-2 border-t border-[#ece9df]">
          <SegmentedField
            label={t.form.waterSource}
            value={inputs.waterSource}
            onChange={(v) => updateField('waterSource', v)}
            options={waterOptions}
          />
          <SegmentedField
            label={t.form.seedingSeason}
            value={inputs.seedingSeason}
            onChange={(v) => updateField('seedingSeason', v)}
            options={seasonOptions}
          />
        </div>

        {/* Planted Area */}
        <div className="space-y-2.5 pt-2 border-t border-[#ece9df]">
          <div className="flex flex-wrap items-baseline justify-between gap-2">
            <label htmlFor={`${uid}-acre-num`} className="text-sm font-semibold text-[#17231b]">
              {t.form.sownAcre}
            </label>
            <span className="text-xs text-[#657268]">{t.form.sownAcreHint}</span>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <div className="inline-flex items-center rounded-xl border border-[#cfcbb9] bg-white p-0.5">
              <button
                type="button"
                onClick={() => adjustAcres(-1)}
                aria-label="Decrease acres"
                className="flex h-10 w-10 items-center justify-center rounded-lg text-[#515e54] hover:bg-[#f1efe8] hover:text-[#17231b] cursor-pointer"
              >
                <Minus size={16} aria-hidden="true" />
              </button>
              <input
                id={`${uid}-acre-num`}
                type="number"
                inputMode="decimal"
                min={0.1}
                max={1000000}
                step="any"
                value={inputs.sownAcre}
                onChange={(e) => {
                  const val = e.target.value;
                  updateField('sownAcre', val === '' ? '' : Number(val));
                }}
                className="w-20 text-center text-base font-bold tabular-nums text-[#17231b] bg-transparent focus:outline-none"
              />
              <span className="pr-2 text-xs font-medium text-[#515e54]">{t.form.acresUnit}</span>
              <button
                type="button"
                onClick={() => adjustAcres(1)}
                aria-label="Increase acres"
                className="flex h-10 w-10 items-center justify-center rounded-lg text-[#515e54] hover:bg-[#f1efe8] hover:text-[#17231b] cursor-pointer"
              >
                <Plus size={16} aria-hidden="true" />
              </button>
            </div>

            <div className="flex flex-wrap gap-1.5">
              {QUICK_ACRES.map((acre) => {
                const active = Number(inputs.sownAcre) === acre;
                return (
                  <button
                    key={acre}
                    type="button"
                    onClick={() => updateField('sownAcre', acre)}
                    className={`min-h-10 px-3 rounded-xl text-xs sm:text-sm font-semibold transition-colors cursor-pointer ${
                      active
                        ? 'bg-[#1b4d38] text-white'
                        : 'bg-[#f1efe8] text-[#515e54] hover:bg-[#e5e1d5] hover:text-[#17231b]'
                    }`}
                  >
                    {acre} {t.form.acresUnit}
                  </button>
                );
              })}
            </div>
          </div>
        </div>

        {/* Quiet Weather Summary + Optional Adjuster */}
        <div className="rounded-xl bg-[#f7f6f2] border border-[#e4e1d8] p-4 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="min-w-0">
              <p className="text-sm font-semibold text-[#17231b]">{t.form.weatherSectionTitle}</p>
              <p className="text-xs text-[#515e54] mt-0.5 tabular-nums">
                {inputs.avgTemperature}°C · {inputs.totalRainfall} mm · {inputs.avgHumidity}% · {inputs.year}
              </p>
            </div>
            <button
              type="button"
              onClick={() => setShowWeather((prev) => !prev)}
              aria-expanded={showWeather}
              aria-controls={`${uid}-climate-panel`}
              className="btn-secondary min-h-9 px-3 py-1.5 text-xs"
            >
              <SlidersHorizontal size={14} aria-hidden="true" />
              {showWeather ? t.form.hideWeather : t.form.adjustWeather}
            </button>
          </div>

          {showWeather && (
            <div
              id={`${uid}-climate-panel`}
              className="grid sm:grid-cols-2 gap-3 pt-3 border-t border-[#e4e1d8]"
            >
              <ClimateTile
                id={`${uid}-temp`}
                label={t.form.temperature}
                value={inputs.avgTemperature}
                onChange={(v) => updateField('avgTemperature', v)}
                min={10}
                max={45}
                step={0.1}
                unit="°C"
                typicalKey="avgTemperature"
                typicalText={t.form.typical}
                outsideText={t.form.outsideTypical}
              />
              <ClimateTile
                id={`${uid}-rain`}
                label={t.form.rainfall}
                value={inputs.totalRainfall}
                onChange={(v) => updateField('totalRainfall', v)}
                min={0}
                max={15000}
                step={10}
                unit="mm"
                typicalKey="totalRainfall"
                typicalText={t.form.typical}
                outsideText={t.form.outsideTypical}
              />
              <ClimateTile
                id={`${uid}-humidity`}
                label={t.form.humidity}
                value={inputs.avgHumidity}
                onChange={(v) => updateField('avgHumidity', v)}
                min={30}
                max={100}
                step={1}
                unit="%"
                typicalKey="avgHumidity"
                typicalText={t.form.typical}
                outsideText={t.form.outsideTypical}
              />
              <ClimateTile
                id={`${uid}-year`}
                label={t.form.year}
                value={inputs.year}
                onChange={(v) => updateField('year', Math.round(v))}
                min={2000}
                max={2030}
                step={1}
                unit=""
                typicalKey="year"
                typicalText={t.form.typical}
                outsideText={t.form.outsideTypical}
              />
            </div>
          )}
        </div>
      </div>

      <div className="px-5 sm:px-7 py-4 bg-[#f7f6f2] border-t border-[#e4e1d8] flex items-center justify-between gap-4">
        <button
          type="submit"
          disabled={loading || chosenVariantUnavailable}
          className="btn-primary w-full sm:w-auto"
        >
          {loading ? (
            <>
              <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
              {t.form.processing}
            </>
          ) : (
            taskLabel
          )}
        </button>
      </div>
    </form>
  );
}

export { DEFAULT_INPUTS };
