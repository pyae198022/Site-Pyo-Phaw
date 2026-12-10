import React, { useEffect, useState } from 'react';
import { MapPin, Layers, Droplets, Calendar, ChevronDown } from 'lucide-react';
import { fetchRegions, fetchTownships, humanizeApiError } from '../../services/apiService';
import { useAuth } from '../../context/AuthContext';
import { SOIL_TYPES, WATER_SOURCES, SEEDING_SEASONS } from '../../services/apiService';

function SelectField({ id, label, icon: Icon, value, onChange, options, placeholder, disabled }) {
  return (
    <div className="space-y-1.5 min-w-0">
      <label htmlFor={id} className="flex items-center gap-1.5 text-xs font-semibold text-gray-500 uppercase tracking-wide">
        <Icon size={13} className="text-forest-600" aria-hidden="true" />
        {label}
      </label>
      <div className="relative">
        <select
          id={id}
          value={value}
          onChange={e => onChange(e.target.value)}
          className="select-field w-full"
          title={value}
          disabled={disabled}
        >
          <option value="">{placeholder || `Select ${label}`}</option>
          {options.map(opt => (
            <option key={opt.value} value={opt.value}>{opt.label}</option>
          ))}
        </select>
        <ChevronDown size={16} className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-gray-400" aria-hidden="true" />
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
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const { token } = useAuth();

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
      setTownships([]);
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
    setInputs(prev => ({ ...prev, [name]: value }));
  };

  const handleRegionChange = (value) => {
    setError('');
    setInputs(prev => ({ ...prev, regionId: value, townshipId: '' }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const hasLat = inputs.latitude.trim() !== '';
    const hasLng = inputs.longitude.trim() !== '';
    if (hasLat !== hasLng) {
      setError('Latitude and longitude must both be provided or both be omitted.');
      return;
    }
    if (!inputs.townshipId) {
      setError('Please select a township.');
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
    <form onSubmit={handleSubmit} className="space-y-6 p-6 sm:p-8 rounded-2xl bg-white/90 backdrop-blur border border-white/20 max-w-md w-full mx-auto">
      <h2 className="text-2xl font-bold text-gray-900">Register Your First Farm</h2>

      {error && (
        <div className="bg-red-100 border-red-400 text-red-700 px-4 py-3 rounded-md text-sm mb-4">
          {error}
        </div>
      )}

      <p className="text-sm text-gray-500 mb-6">
        Provide your farm details. Region and township are loaded from the system location data.
      </p>

      <div className="grid sm:grid-cols-2 gap-4">
        <div>
          <label htmlFor="farmName" className="block text-sm font-medium text-gray-500 mb-1">
            Farm name
          </label>
          <input
            id="farmName"
            type="text"
            value={inputs.farmName}
            onChange={handleInputChange}
            name="farmName"
            required
            className="w-full px-4 py-3 rounded-xl border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            placeholder="e.g. Mandalay Farm"
          />
        </div>

        <div>
          <label htmlFor="areaAcres" className="block text-sm font-medium text-gray-500 mb-1">
            Area (Acres)
          </label>
          <input
            id="areaAcres"
            type="number"
            step="0.001"
            min="0.001"
            value={inputs.areaAcres}
            onChange={handleInputChange}
            name="areaAcres"
            required
            className="w-full px-4 py-3 rounded-xl border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            placeholder="e.g. 5.5"
          />
        </div>
      </div>

      <div className="space-y-1.5 min-w-0">
        <p className="flex items-center gap-1.5 text-xs font-semibold text-gray-500 uppercase tracking-wide">
          <MapPin size={13} className="text-forest-600" aria-hidden="true" />
          GPS Coordinates (optional)
        </p>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label htmlFor="latitude" className="block text-xs font-medium text-gray-500 mb-1">Latitude</label>
            <input
              id="latitude"
              type="number"
              step="any"
              value={inputs.latitude}
              onChange={handleInputChange}
              name="latitude"
              placeholder="-90 to 90"
              className="w-full px-3 py-2 rounded-md border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            />
          </div>
          <div>
            <label htmlFor="longitude" className="block text-xs font-medium text-gray-500 mb-1">Longitude</label>
            <input
              id="longitude"
              type="number"
              step="any"
              value={inputs.longitude}
              onChange={handleInputChange}
              name="longitude"
              placeholder="-180 to 180"
              className="w-full px-3 py-2 rounded-md border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            />
          </div>
        </div>
        <p className="text-xs text-gray-400 mt-1">Provide both or neither.</p>
      </div>

      <SelectField
        id="regionId"
        label="Region"
        icon={MapPin}
        value={inputs.regionId}
        onChange={handleRegionChange}
        options={regions.map(r => ({ value: r.id, label: r.name }))}
        placeholder={loadingRegions ? 'Loading regions...' : 'Select region'}
        disabled={loadingRegions}
      />

      <SelectField
        id="townshipId"
        label="Township"
        icon={MapPin}
        value={inputs.townshipId}
        onChange={(v) => setInputs(prev => ({ ...prev, townshipId: v }))}
        options={townships.map(t => ({ value: t.id, label: t.nameMm ? `${t.name} (${t.nameMm})` : t.name }))}
        placeholder={!inputs.regionId ? 'Select a region first' : (loadingTownships ? 'Loading townships...' : 'Select township')}
        disabled={!inputs.regionId || loadingTownships}
      />

      <button
        type="submit"
        disabled={submitting || loadingRegions}
        className="w-full py-3 rounded-xl font-medium transition-colors disabled:opacity-60 cursor-not-allowed bg-forest-600 text-white hover:bg-forest-700"
      >
        {submitting ? 'Creating...' : 'Register Farm'}
      </button>
    </form>
  );
}
