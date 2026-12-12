import React, { useCallback, useEffect, useState } from 'react';
import {
  AlertCircle,
  CheckCircle2,
  ChevronDown,
  LocateFixed,
  Pencil,
  Plus,
  Sprout,
  Trash2,
  MapPin,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import {
  archiveFarm,
  createFarm,
  createFarmCrop,
  CROP_TYPES,
  fetchFarmCrops,
  fetchFarms,
  fetchRegions,
  fetchTownships,
  humanizeApiError,
  OFFICIAL_CROP_IDS,
  updateFarm,
  updateFarmCropStatus,
} from '../services/apiService';
import {
  appendFarmTasks,
  pickActiveFarm,
  setActiveFarmId,
} from '../services/farmStore';
import {
  estimateHarvestDate,
  generateCropCalendarTasks,
} from '../services/cropCalendar';
import { getCropLabel, getRegionLabel } from '../i18n/translations';
import PageHeader from './PageHeader';

const today = () => new Date().toISOString().slice(0, 10);

export default function MyFarms({ onSelectFarm }) {
  const { user } = useAuth();
  const { t, lang } = useLanguage();

  const [farms, setFarms] = useState([]);
  const [activeFarm, setActiveFarm] = useState(null);
  const [loadingFarms, setLoadingFarms] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  // Farm Add / Edit Form
  const [showFarmForm, setShowFarmForm] = useState(false);
  const [editingFarmId, setEditingFarmId] = useState(null);
  const [farmInputs, setFarmInputs] = useState({
    name: '',
    areaAcres: '',
    regionId: '',
    townshipId: '',
    latitude: '',
    longitude: '',
  });
  const [regions, setRegions] = useState([]);
  const [townships, setTownships] = useState([]);
  const [locating, setLocating] = useState(false);
  const [savingFarm, setSavingFarm] = useState(false);
  const [confirmDeleteId, setConfirmDeleteId] = useState(null);

  // Planted Crops for Active Farm
  const [farmCrops, setFarmCrops] = useState([]);
  const [loadingCrops, setLoadingCrops] = useState(false);
  const [showCropForm, setShowCropForm] = useState(false);
  const [cropInputs, setCropInputs] = useState({
    cropName: 'Paddy',
    sownAreaAcres: '',
    sowingDate: today(),
    harvestDate: estimateHarvestDate('Paddy', today()),
    addSchedule: true,
  });
  const [savingCrop, setSavingCrop] = useState(false);

  const loadFarms = useCallback(async () => {
    setLoadingFarms(true);
    setError('');
    try {
      const list = await fetchFarms();
      const safe = Array.isArray(list) ? list : [];
      setFarms(safe);
      const chosen = pickActiveFarm(safe);
      setActiveFarm(chosen);
      if (chosen) {
        setActiveFarmId(chosen.id);
      }
    } catch (err) {
      setError(humanizeApiError(err));
    } finally {
      setLoadingFarms(false);
    }
  }, []);

  useEffect(() => {
    loadFarms();
  }, [loadFarms]);

  useEffect(() => {
    let active = true;
    fetchRegions()
      .then((data) => {
        if (active) setRegions(Array.isArray(data) ? data : []);
      })
      .catch(() => {});
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    let active = true;
    if (!farmInputs.regionId) return undefined;
    fetchTownships(farmInputs.regionId)
      .then((data) => {
        if (active) setTownships(Array.isArray(data) ? data : []);
      })
      .catch(() => {
        if (active) setTownships([]);
      });
    return () => {
      active = false;
    };
  }, [farmInputs.regionId]);

  const loadCropsForFarm = useCallback(async (farmId) => {
    if (!farmId) {
      setFarmCrops([]);
      return;
    }
    setLoadingCrops(true);
    try {
      const list = await fetchFarmCrops(farmId);
      setFarmCrops(Array.isArray(list) ? list : []);
    } catch {
      setFarmCrops([]);
    } finally {
      setLoadingCrops(false);
    }
  }, []);

  useEffect(() => {
    if (activeFarm?.id) {
      loadCropsForFarm(activeFarm.id);
    } else {
      setFarmCrops([]);
    }
  }, [activeFarm?.id, loadCropsForFarm]);

  const handleChooseActive = (farm) => {
    setActiveFarm(farm);
    setActiveFarmId(farm.id);
    setNotice('');
    if (onSelectFarm) onSelectFarm(farm);
  };

  const openNewFarmForm = () => {
    setEditingFarmId(null);
    setFarmInputs({
      name: '',
      areaAcres: '',
      regionId: '',
      townshipId: '',
      latitude: '',
      longitude: '',
    });
    setTownships([]);
    setShowFarmForm(true);
    setError('');
  };

  const openEditFarmForm = (farm) => {
    setEditingFarmId(farm.id);
    setFarmInputs({
      name: farm.name || '',
      areaAcres: farm.areaAcres != null ? String(farm.areaAcres) : '',
      regionId: farm.regionId || '',
      townshipId: farm.townshipId || '',
      latitude: farm.latitude != null ? String(farm.latitude) : '',
      longitude: farm.longitude != null ? String(farm.longitude) : '',
    });
    setShowFarmForm(true);
    setError('');
  };

  const handleDetectGps = () => {
    if (!navigator.geolocation) return;
    setLocating(true);
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        setFarmInputs((prev) => ({
          ...prev,
          latitude: coords.latitude.toFixed(5),
          longitude: coords.longitude.toFixed(5),
        }));
        setLocating(false);
      },
      () => setLocating(false),
      { enableHighAccuracy: false, timeout: 12000, maximumAge: 300000 },
    );
  };

  const handleSaveFarm = async (e) => {
    e.preventDefault();
    setError('');
    setNotice('');
    if (!farmInputs.townshipId) {
      setError(t.onboarding.selectTownship);
      return;
    }
    const hasLat = farmInputs.latitude.trim() !== '';
    const hasLng = farmInputs.longitude.trim() !== '';
    if (hasLat !== hasLng) {
      setError(t.onboarding.gpsHint);
      return;
    }
    setSavingFarm(true);
    try {
      const payload = {
        name: farmInputs.name.trim(),
        townshipId: farmInputs.townshipId,
        areaAcres: Number(farmInputs.areaAcres),
        latitude: hasLat ? Number(farmInputs.latitude) : null,
        longitude: hasLng ? Number(farmInputs.longitude) : null,
      };
      const saved = editingFarmId
        ? await updateFarm(editingFarmId, payload)
        : await createFarm(payload);
      setActiveFarmId(saved.id);
      setShowFarmForm(false);
      setEditingFarmId(null);
      await loadFarms();
    } catch (err) {
      setError(humanizeApiError(err));
    } finally {
      setSavingFarm(false);
    }
  };

  const handleArchiveFarm = async (farmId) => {
    setError('');
    try {
      await archiveFarm(farmId);
      setConfirmDeleteId(null);
      await loadFarms();
    } catch (err) {
      setError(humanizeApiError(err));
    }
  };

  const handleOpenCropForm = () => {
    const start = today();
    setCropInputs({
      cropName: 'Paddy',
      sownAreaAcres: activeFarm?.areaAcres != null ? String(activeFarm.areaAcres) : '1',
      sowingDate: start,
      harvestDate: estimateHarvestDate('Paddy', start),
      addSchedule: true,
    });
    setShowCropForm(true);
  };

  const handleCropChange = (field, value) => {
    setCropInputs((prev) => {
      const next = { ...prev, [field]: value };
      if (field === 'cropName' || field === 'sowingDate') {
        next.harvestDate = estimateHarvestDate(next.cropName, next.sowingDate);
      }
      return next;
    });
  };

  const handleSaveCrop = async (e) => {
    e.preventDefault();
    if (!activeFarm?.id) return;
    const cropId = OFFICIAL_CROP_IDS[cropInputs.cropName];
    if (!cropId) return;

    setSavingCrop(true);
    setError('');
    setNotice('');
    try {
      await createFarmCrop({
        farmId: activeFarm.id,
        cropId,
        sownAreaAcres: Number(cropInputs.sownAreaAcres),
        sowingDate: cropInputs.sowingDate || null,
        harvestDate: cropInputs.harvestDate || null,
      });

      if (cropInputs.addSchedule && cropInputs.sowingDate) {
        const tasks = generateCropCalendarTasks({
          cropName: getCropLabel(cropInputs.cropName, lang),
          farmName: activeFarm.name,
          sowingDate: cropInputs.sowingDate,
          lang,
        });
        appendFarmTasks(user, tasks);
        setNotice(t.farmTools.scheduleAdded);
      }

      setShowCropForm(false);
      await loadCropsForFarm(activeFarm.id);
    } catch (err) {
      setError(humanizeApiError(err));
    } finally {
      setSavingCrop(false);
    }
  };

  const handleAdvanceStatus = async (farmCrop, nextStatus) => {
    try {
      await updateFarmCropStatus(farmCrop.id, nextStatus);
      await loadCropsForFarm(activeFarm.id);
    } catch (err) {
      setError(humanizeApiError(err));
    }
  };

  const statusMeta = (status) => {
    if (status === 'GROWING') {
      return {
        label: t.myFarms.statusGrowing,
        cls: 'bg-[#eff7f1] text-[#184c32] border-[#cde2d2]',
      };
    }
    if (status === 'HARVESTED') {
      return {
        label: t.myFarms.statusHarvested,
        cls: 'bg-[#fdf8eb] text-[#724b10] border-[#efe0b3]',
      };
    }
    return {
      label: t.myFarms.statusPlanned,
      cls: 'bg-[#f2f6fc] text-[#1e3a6e] border-[#d3e1f5]',
    };
  };

  return (
    <div className="page-shell">
      <PageHeader
        title={t.myFarms.title}
        actions={
          <button type="button" onClick={openNewFarmForm} className="btn-primary text-sm">
            <Plus size={16} aria-hidden="true" />
            {t.myFarms.addFarm}
          </button>
        }
      />

      {error && (
        <div
          role="alert"
          className="flex items-start gap-2.5 rounded-xl border border-[#f4c7c7] bg-[#fef4f4] px-4 py-3 text-sm text-[#8d1c1c]"
        >
          <AlertCircle size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
          <span>{error}</span>
        </div>
      )}

      {notice && (
        <p
          role="status"
          className="flex items-center gap-2 rounded-xl border border-[#cde2d2] bg-[#eff7f1] px-4 py-3 text-sm font-semibold text-[#184c32]"
        >
          <CheckCircle2 size={16} className="shrink-0" aria-hidden="true" />
          {notice}
        </p>
      )}

      {showFarmForm && (
        <form onSubmit={handleSaveFarm} className="surface-card p-5 sm:p-6 space-y-4">
          <div className="flex items-center justify-between gap-2">
            <h2 className="text-base font-bold text-[#17231b]">
              {editingFarmId ? t.myFarms.editFarm : t.myFarms.addFarm}
            </h2>
            <button
              type="button"
              onClick={() => setShowFarmForm(false)}
              className="text-xs font-semibold text-[#515e54] hover:text-[#17231b] px-2 py-1 cursor-pointer"
            >
              {t.myFarms.cancel}
            </button>
          </div>

          <div className="grid sm:grid-cols-2 gap-4">
            <label className="block text-sm font-semibold text-[#17231b]">
              {t.onboarding.farmName}
              <input
                type="text"
                required
                value={farmInputs.name}
                onChange={(e) => setFarmInputs((p) => ({ ...p, name: e.target.value }))}
                className="input-field mt-1.5"
                placeholder={t.onboarding.farmNamePlaceholder}
              />
            </label>
            <label className="block text-sm font-semibold text-[#17231b]">
              {t.onboarding.areaAcres}
              <input
                type="number"
                inputMode="decimal"
                step="0.001"
                min="0.001"
                required
                value={farmInputs.areaAcres}
                onChange={(e) => setFarmInputs((p) => ({ ...p, areaAcres: e.target.value }))}
                className="input-field mt-1.5"
                placeholder={t.onboarding.areaPlaceholder}
              />
            </label>
          </div>

          <div className="grid sm:grid-cols-2 gap-4">
            <div className="space-y-1.5">
              <label htmlFor="mf-region" className="block text-sm font-semibold text-[#17231b]">
                {t.onboarding.region}
              </label>
              <div className="relative">
                <select
                  id="mf-region"
                  value={farmInputs.regionId}
                  onChange={(e) => {
                    const val = e.target.value;
                    if (!val) setTownships([]);
                    setFarmInputs((p) => ({ ...p, regionId: val, townshipId: '' }));
                  }}
                  className="select-field"
                >
                  <option value="">{t.onboarding.selectRegion}</option>
                  {regions.map((r) => (
                    <option key={r.id} value={r.id}>
                      {getRegionLabel(r.name, lang)}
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

            <div className="space-y-1.5">
              <label htmlFor="mf-township" className="block text-sm font-semibold text-[#17231b]">
                {t.onboarding.township}
              </label>
              <div className="relative">
                <select
                  id="mf-township"
                  value={farmInputs.townshipId}
                  onChange={(e) => setFarmInputs((p) => ({ ...p, townshipId: e.target.value }))}
                  disabled={!farmInputs.regionId}
                  className="select-field"
                >
                  <option value="">{t.onboarding.selectTownship}</option>
                  {townships.map((town) => (
                    <option key={town.id} value={town.id}>
                      {town.nameMm ? `${town.nameMm} (${town.name})` : town.name}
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
          </div>

          <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
            <button
              type="button"
              onClick={handleDetectGps}
              disabled={locating}
              className="btn-secondary text-xs py-2 px-3.5"
            >
              <LocateFixed size={15} aria-hidden="true" />
              {locating ? t.onboarding.locating : t.onboarding.useMyLocation}
            </button>
            {farmInputs.latitude && farmInputs.longitude && (
              <span className="text-xs font-medium text-[#1b4d38] tabular-nums">
                {farmInputs.latitude}, {farmInputs.longitude}
              </span>
            )}
          </div>

          <button type="submit" disabled={savingFarm} className="btn-primary">
            {savingFarm ? t.onboarding.saving : t.myFarms.saveFarm}
          </button>
        </form>
      )}

      {/* Farms List */}
      {loadingFarms ? (
        <div className="surface-card p-8 text-center text-sm text-[#515e54]">{t.loading}</div>
      ) : farms.length === 0 ? (
        <div className="surface-card p-8 text-center text-sm text-[#515e54]">
          {t.myFarms.noFarms}
        </div>
      ) : (
        <ul className="grid gap-3 sm:grid-cols-2">
          {farms.map((farm) => {
            const isSelected = activeFarm?.id === farm.id;
            const regionText = getRegionLabel(farm.regionName, lang);
            const townshipText = farm.townshipNameMm || farm.townshipName;
            return (
              <li
                key={farm.id}
                className={`surface-card p-4 sm:p-5 flex flex-col justify-between gap-4 transition-colors ${
                  isSelected ? 'border-[#1b4d38] ring-1 ring-[#1b4d38]/20' : ''
                }`}
              >
                <div className="flex items-start justify-between gap-3">
                  <div className="min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <h2 className="text-base sm:text-lg font-bold text-[#17231b] truncate">
                        {farm.name}
                      </h2>
                      {isSelected && (
                        <span className="rounded-full bg-[#eff7f1] border border-[#cde2d2] px-2.5 py-0.5 text-[11px] font-semibold text-[#184c32]">
                          {t.myFarms.activeBadge}
                        </span>
                      )}
                    </div>
                    <p className="mt-1 text-xs sm:text-sm text-[#515e54] flex items-center gap-1">
                      <MapPin size={13} className="shrink-0" aria-hidden="true" />
                      <span className="truncate">
                        {regionText}
                        {townshipText ? ` · ${townshipText}` : ''}
                      </span>
                    </p>
                    <p className="mt-1 text-sm font-semibold text-[#17231b] tabular-nums">
                      {Number(farm.areaAcres).toLocaleString()} {t.form.acresUnit}
                    </p>
                  </div>
                </div>

                <div className="flex flex-wrap items-center justify-between gap-2 pt-3 border-t border-[#ece9df]">
                  {!isSelected ? (
                    <button
                      type="button"
                      onClick={() => handleChooseActive(farm)}
                      className="btn-secondary min-h-9 px-3 py-1.5 text-xs"
                    >
                      {t.myFarms.selectActive}
                    </button>
                  ) : (
                    <span />
                  )}

                  <div className="flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={() => openEditFarmForm(farm)}
                      aria-label={`${t.myFarms.editFarm} ${farm.name}`}
                      className="inline-flex h-9 w-9 items-center justify-center rounded-xl text-[#515e54] hover:bg-[#f1efe8] hover:text-[#17231b] cursor-pointer"
                    >
                      <Pencil size={15} aria-hidden="true" />
                    </button>
                    {farms.length > 1 && (
                      confirmDeleteId === farm.id ? (
                        <button
                          type="button"
                          onClick={() => handleArchiveFarm(farm.id)}
                          className="rounded-xl bg-[#fef4f4] border border-[#f4c7c7] px-2.5 py-1.5 text-xs font-semibold text-[#8d1c1c] cursor-pointer"
                        >
                          {t.myFarms.archiveFarm}
                        </button>
                      ) : (
                        <button
                          type="button"
                          onClick={() => setConfirmDeleteId(farm.id)}
                          aria-label={`${t.myFarms.archiveFarm} ${farm.name}`}
                          className="inline-flex h-9 w-9 items-center justify-center rounded-xl text-[#657268] hover:bg-[#fef4f4] hover:text-[#8d1c1c] cursor-pointer"
                        >
                          <Trash2 size={15} aria-hidden="true" />
                        </button>
                      )
                    )}
                  </div>
                </div>
              </li>
            );
          })}
        </ul>
      )}

      {/* Active Farm's Planted Crops */}
      {activeFarm && (
        <section className="space-y-3 pt-2" aria-labelledby="planted-crops-heading">
          <div className="flex items-center justify-between gap-3">
            <h2 id="planted-crops-heading" className="text-lg font-bold text-[#17231b]">
              {t.myFarms.plantedCropsTitle} · {activeFarm.name}
            </h2>
            <button
              type="button"
              onClick={handleOpenCropForm}
              className="btn-secondary min-h-10 px-3.5 text-xs"
            >
              <Plus size={15} aria-hidden="true" />
              {t.myFarms.addCropBtn}
            </button>
          </div>

          {showCropForm && (
            <form onSubmit={handleSaveCrop} className="surface-card p-5 sm:p-6 space-y-4">
              <div className="flex items-center justify-between gap-2">
                <h3 className="text-base font-bold text-[#17231b]">{t.myFarms.addCropBtn}</h3>
                <button
                  type="button"
                  onClick={() => setShowCropForm(false)}
                  className="text-xs font-semibold text-[#515e54] hover:text-[#17231b] px-2 py-1 cursor-pointer"
                >
                  {t.myFarms.cancel}
                </button>
              </div>

              <div className="grid sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label htmlFor="fc-crop" className="block text-sm font-semibold text-[#17231b]">
                    {t.myFarms.cropLabel}
                  </label>
                  <div className="relative">
                    <select
                      id="fc-crop"
                      value={cropInputs.cropName}
                      onChange={(e) => handleCropChange('cropName', e.target.value)}
                      className="select-field"
                    >
                      {CROP_TYPES.map((c) => (
                        <option key={c} value={c}>
                          {getCropLabel(c, lang)}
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

                <label className="block text-sm font-semibold text-[#17231b]">
                  {t.myFarms.sownAcres}
                  <input
                    type="number"
                    inputMode="decimal"
                    step="0.01"
                    min="0.01"
                    required
                    value={cropInputs.sownAreaAcres}
                    onChange={(e) => handleCropChange('sownAreaAcres', e.target.value)}
                    className="input-field mt-1.5"
                  />
                </label>
              </div>

              <div className="grid sm:grid-cols-2 gap-4">
                <label className="block text-sm font-semibold text-[#17231b]">
                  {t.myFarms.sowingDate}
                  <input
                    type="date"
                    required
                    value={cropInputs.sowingDate}
                    onChange={(e) => handleCropChange('sowingDate', e.target.value)}
                    className="input-field mt-1.5"
                  />
                </label>

                <label className="block text-sm font-semibold text-[#17231b]">
                  {t.myFarms.harvestDate}
                  <input
                    type="date"
                    value={cropInputs.harvestDate}
                    onChange={(e) => handleCropChange('harvestDate', e.target.value)}
                    className="input-field mt-1.5"
                  />
                </label>
              </div>

              <label className="flex items-center gap-2.5 text-sm font-medium text-[#17231b] cursor-pointer py-1">
                <input
                  type="checkbox"
                  checked={cropInputs.addSchedule}
                  onChange={(e) => handleCropChange('addSchedule', e.target.checked)}
                  className="h-4 w-4 accent-[#1b4d38] rounded"
                />
                <span>{t.myFarms.addScheduleToggle}</span>
              </label>

              <button type="submit" disabled={savingCrop} className="btn-primary">
                {savingCrop ? t.onboarding.saving : t.myFarms.saveCropBtn}
              </button>
            </form>
          )}

          {loadingCrops ? (
            <div className="surface-card p-6 text-center text-sm text-[#515e54]">{t.loading}</div>
          ) : farmCrops.length === 0 ? (
            <div className="surface-card p-6 text-sm text-[#515e54]">{t.myFarms.noCrops}</div>
          ) : (
            <ul className="surface-card divide-y divide-[#ece9df]">
              {farmCrops.map((fc) => {
                const badge = statusMeta(fc.status);
                return (
                  <li
                    key={fc.id}
                    className="p-4 sm:px-5 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                  >
                    <div className="flex items-start gap-3 min-w-0">
                      <Sprout size={19} className="mt-1 shrink-0 text-[#1b4d38]" aria-hidden="true" />
                      <div className="min-w-0">
                        <div className="flex flex-wrap items-center gap-2">
                          <p className="text-base font-bold text-[#17231b]">
                            {fc.cropName ? getCropLabel(fc.cropName, lang) : '—'}
                          </p>
                          <span
                            className={`rounded-full border px-2.5 py-0.5 text-[11px] font-semibold ${badge.cls}`}
                          >
                            {badge.label}
                          </span>
                        </div>
                        <p className="mt-0.5 text-xs sm:text-sm text-[#515e54] tabular-nums">
                          {fc.sownAreaAcres} {t.form.acresUnit}
                          {fc.sowingDate ? ` · ${fc.sowingDate}` : ''}
                          {fc.harvestDate ? ` → ${fc.harvestDate}` : ''}
                        </p>
                      </div>
                    </div>

                    <div className="flex items-center gap-2 shrink-0">
                      {fc.status === 'PLANNED' && (
                        <button
                          type="button"
                          onClick={() => handleAdvanceStatus(fc, 'GROWING')}
                          className="btn-secondary min-h-9 px-3 py-1.5 text-xs"
                        >
                          {t.myFarms.markGrowing}
                        </button>
                      )}
                      {fc.status === 'GROWING' && (
                        <button
                          type="button"
                          onClick={() => handleAdvanceStatus(fc, 'HARVESTED')}
                          className="btn-secondary min-h-9 px-3 py-1.5 text-xs"
                        >
                          {t.myFarms.markHarvested}
                        </button>
                      )}
                    </div>
                  </li>
                );
              })}
            </ul>
          )}
        </section>
      )}
    </div>
  );
}
