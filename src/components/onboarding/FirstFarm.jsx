import React, { useEffect, useState } from 'react';
import { ChevronDown, LocateFixed, AlertCircle, CheckCircle2 } from 'lucide-react';
import { fetchRegions, fetchTownships, humanizeApiError } from '../../services/apiService';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';
import { getRegionLabel } from '../../i18n/translations';

function SelectField({ id, label, value, onChange, options, placeholder, disabled }) {
  return (
    <div className="space-y-1.5 min-w-0">
      <label htmlFor={id} className="block text-sm font-semibold text-[#17231b]">
        {label}
      </label>
      <div className="relative">
        <select
          id={id}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className="select-field w-full"
          disabled={disabled}
        >
          <option value="">{placeholder}</option>
          {options.map((opt) => (
            <option key={opt.value} value={opt.value}>{opt.label}</option>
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

export default function FirstFarm({ onComplete }) {
  const [inputs, setInputs] = useState({
    farmName: '',
    areaAcres: '',
    latitude: '',
    longitude: '',
    regionId: '',
    townshipId: '',
  });
  const [regions, setRegions] = useState([]);
  const [townships, setTownships] = useState([]);
  const [loadingRegions, setLoadingRegions] = useState(true);
  const [loadingTownships, setLoadingTownships] = useState(false);
  const [locating, setLocating] = useState(false);
  const [gpsMessage, setGpsMessage] = useState('');
  const [showManualGps, setShowManualGps] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const { token } = useAuth();
  const { t, lang } = useLanguage();

  useEffect(() => {
    let active = true;
    const load = async () => {
      setLoadingRegions(true);
      try {
        const data = await fetchRegions();
        if (active) setRegions(Array.isArray(data) ? data : []);
      } catch (e) {
        if (active) setError(humanizeApiError(e) || 'Could not load regions.');
      } finally {
        if (active) setLoadingRegions(false);
      }
    };
    load();
    return () => { active = false; };
  }, []);

  useEffect(() => {
    let active = true;
    if (!inputs.regionId) {
      return undefined;
    }
    const load = async () => {
      setLoadingTownships(true);
      try {
        const data = await fetchTownships(inputs.regionId);
        if (active) setTownships(Array.isArray(data) ? data : []);
      } catch (e) {
        if (active) {
          setTownships([]);
          setError(humanizeApiError(e) || 'Could not load townships.');
        }
      } finally {
        if (active) setLoadingTownships(false);
      }
    };
    load();
    return () => { active = false; };
  }, [inputs.regionId]);

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setInputs((prev) => ({ ...prev, [name]: value }));
  };

  const handleRegionChange = (value) => {
    setError('');
    if (!value) setTownships([]);
    setInputs((prev) => ({ ...prev, regionId: value, townshipId: '' }));
  };

  const handleDetectLocation = () => {
    if (!navigator.geolocation) {
      setGpsMessage(t.onboarding.locationDenied);
      return;
    }
    setLocating(true);
    setGpsMessage('');
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        setInputs((prev) => ({
          ...prev,
          latitude: coords.latitude.toFixed(5),
          longitude: coords.longitude.toFixed(5),
        }));
        setGpsMessage(t.onboarding.locationFound);
        setLocating(false);
      },
      () => {
        setGpsMessage(t.onboarding.locationDenied);
        setLocating(false);
      },
      { enableHighAccuracy: false, timeout: 12000, maximumAge: 300000 },
    );
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const hasLat = inputs.latitude.trim() !== '';
    const hasLng = inputs.longitude.trim() !== '';
    if (hasLat !== hasLng) {
      setError(t.onboarding.gpsHint);
      return;
    }
    if (!inputs.townshipId) {
      setError(t.onboarding.selectTownship);
      return;
    }
    setSubmitting(true);
    try {
      const response = await fetch('/api/v1/farms', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          name: inputs.farmName,
          townshipId: inputs.townshipId,
          areaAcres: Number(inputs.areaAcres),
          latitude: hasLat ? Number(inputs.latitude) : null,
          longitude: hasLng ? Number(inputs.longitude) : null,
        }),
      });

      if (!response.ok) {
        const errData = await response.json().catch(() => ({}));
        setError(errData.detail || errData.message || humanizeApiError(errData) || 'Failed to create farm.');
        return;
      }

      const farm = await response.json();
      onComplete(farm);
    } catch (err) {
      setError(err.message || 'Failed to create farm.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="surface-card space-y-6 p-6 sm:p-8 w-full"
      aria-labelledby="first-farm-heading"
    >
      <div className="flex items-center gap-3">
        <span className="text-xs font-semibold text-[#1b4d38] shrink-0">
          {t.onboarding.stepLabel} 2 {t.onboarding.of} 2
        </span>
        <div className="h-1 flex-1 rounded-full bg-[#1b4d38]" />
      </div>

      <div>
        <h1 id="first-farm-heading" className="text-2xl font-bold text-[#17231b]">
          {t.onboarding.farmTitle}
        </h1>
        <p className="mt-1.5 text-sm text-[#515e54] leading-relaxed">
          {t.onboarding.farmSubtitle}
        </p>
      </div>

      {error && (
        <div
          role="alert"
          className="flex items-start gap-2.5 rounded-xl border border-[#f4c7c7] bg-[#fef4f4] px-3.5 py-3 text-sm text-[#8d1c1c]"
        >
          <AlertCircle size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
          <span>{error}</span>
        </div>
      )}

      <div className="space-y-4">
        <div className="grid sm:grid-cols-2 gap-4">
          <div>
            <label htmlFor="farmName" className="block text-sm font-semibold text-[#17231b] mb-1.5">
              {t.onboarding.farmName}
            </label>
            <input
              id="farmName"
              type="text"
              value={inputs.farmName}
              onChange={handleInputChange}
              name="farmName"
              required
              className="input-field"
              placeholder={t.onboarding.farmNamePlaceholder}
            />
          </div>

          <div>
            <label htmlFor="areaAcres" className="block text-sm font-semibold text-[#17231b] mb-1.5">
              {t.onboarding.areaAcres}
            </label>
            <input
              id="areaAcres"
              type="number"
              inputMode="decimal"
              step="0.001"
              min="0.001"
              value={inputs.areaAcres}
              onChange={handleInputChange}
              name="areaAcres"
              required
              className="input-field"
              placeholder={t.onboarding.areaPlaceholder}
            />
          </div>
        </div>

        <SelectField
          id="regionId"
          label={t.onboarding.region}
          value={inputs.regionId}
          onChange={handleRegionChange}
          options={regions.map((r) => ({ value: r.id, label: getRegionLabel(r.name, lang) }))}
          placeholder={loadingRegions ? t.onboarding.loadingRegions : t.onboarding.selectRegion}
          disabled={loadingRegions}
        />

        <SelectField
          id="townshipId"
          label={t.onboarding.township}
          value={inputs.townshipId}
          onChange={(v) => setInputs((prev) => ({ ...prev, townshipId: v }))}
          options={townships.map((town) => ({
            value: town.id,
            label: town.nameMm ? `${town.nameMm} (${town.name})` : town.name,
          }))}
          placeholder={
            !inputs.regionId
              ? t.onboarding.selectRegionFirst
              : loadingTownships
                ? t.onboarding.loadingTownships
                : t.onboarding.selectTownship
          }
          disabled={!inputs.regionId || loadingTownships}
        />

        <div className="rounded-xl border border-[#e4e1d8] bg-[#f7f6f2] p-4 space-y-2.5">
          <p className="text-sm font-semibold text-[#17231b]">{t.onboarding.gpsTitle}</p>
          <div className="flex flex-wrap items-center gap-3">
            <button
              type="button"
              onClick={handleDetectLocation}
              disabled={locating}
              className="btn-secondary text-xs py-2 px-3.5"
            >
              <LocateFixed size={15} aria-hidden="true" />
              {locating ? t.onboarding.locating : t.onboarding.useMyLocation}
            </button>
            <button
              type="button"
              onClick={() => setShowManualGps((prev) => !prev)}
              aria-expanded={showManualGps}
              className="text-xs font-semibold text-[#1b4d38] underline underline-offset-4 cursor-pointer py-1"
            >
              {t.onboarding.manualGpsToggle}
            </button>
          </div>

          {gpsMessage && (
            <p className="flex items-center gap-1.5 text-xs font-medium text-[#1b4d38]">
              <CheckCircle2 size={14} className="shrink-0" aria-hidden="true" />
              {gpsMessage}
            </p>
          )}

          {showManualGps && (
            <div className="grid grid-cols-2 gap-3 pt-1">
              <div>
                <label htmlFor="latitude" className="block text-xs font-semibold text-[#515e54] mb-1">
                  {t.onboarding.latitude}
                </label>
                <input
                  id="latitude"
                  type="number"
                  step="any"
                  value={inputs.latitude}
                  onChange={handleInputChange}
                  name="latitude"
                  placeholder="-90 to 90"
                  className="input-field py-2 text-sm"
                />
              </div>
              <div>
                <label htmlFor="longitude" className="block text-xs font-semibold text-[#515e54] mb-1">
                  {t.onboarding.longitude}
                </label>
                <input
                  id="longitude"
                  type="number"
                  step="any"
                  value={inputs.longitude}
                  onChange={handleInputChange}
                  name="longitude"
                  placeholder="-180 to 180"
                  className="input-field py-2 text-sm"
                />
              </div>
              <p className="col-span-2 text-xs text-[#657268]">{t.onboarding.gpsHint}</p>
            </div>
          )}
        </div>
      </div>

      <button
        type="submit"
        disabled={submitting || loadingRegions}
        className="btn-primary w-full"
      >
        {submitting ? t.onboarding.creatingFarm : t.onboarding.registerFarmBtn}
      </button>
    </form>
  );
}
