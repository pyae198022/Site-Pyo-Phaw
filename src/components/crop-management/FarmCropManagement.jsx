import React, { useState, useEffect } from 'react';
import {
  MapPin, Layer, Droplets, Thermometer, CloudRain,
  Calendar, Maximize2, RotateCcw, AlertTriangle, Sprout, ChevronDown,
} from 'lucide-react';
import { humanizeApiError } from '../../services/apiService';
import { useAuth } from '../../context/AuthContext';
import { REGIONS, SOIL_TYPES, WATER_SOURCES, SEEDING_SEASONS } from '../../services/apiService';

function SelectField({ id, label, icon: Icon, value, onChange, options }) {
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
          className="select-field"
          title={value}
        >
          <option value="">Select {label}</option>
          {options.map(opt => (
            <option key={opt} value={opt}>{opt}</option>
          ))}
        </select>
        <ChevronDown size={16} className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-gray-400" aria-hidden="true" />
      </div>
    </div>
  );
}

function Chip({ label, color, bgColor }) {
  return (
    <span
      className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-medium text-${color}-800 bg-${bgColor}-50`}
    >
      <span className="w-1.5 h-1.5 rounded-full" style={{ backgroundColor: color }} />
      {label}
    </span>
  );
}

export default function FarmCropManagement({ onComplete }) {
  const [inputs, setInputs] = useState({
    farmId: '',
    cropId: '',
    cropVarietyId: '',
    sownAreaAcres: '',
    sowingDate: '',
    harvestDate: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [cropsByCategory, setCropsByCategory] = useState([]);
  const [loadingCrops, setLoadingCrops] = useState(false);
  const [loadingVarieties, setLoadingVarieties] = useState(false);
  const [selectedVariety, setSelectedVariety] = useState(null);
  const [varieties, setVarieties] = useState([]);
  const { user, token } = useAuth();

  // Load categories on mount
  useEffect(() => {
    // Set the known canonical categories
    const knownCategories = [
      { id: '8d0aa7fa-5489-54ae-9fac-6a6003f394eb', name: 'Cereals' },
      { id: '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', name: 'Pulses & Legumes' },
      { id: '6274b431-d6ac-547b-8d80-06b3e4baa1d7', name: 'Oilseeds' },
      { id: '8e72229b-2118-5f54-b2a6-854d01964e88', name: 'Vegetables & Spices' },
      { id: '8b6dfcd9-40f9-5053-90e2-3004fe12508e', name: 'Fruits' },
      { id: '680f21c5-957c-50d1-ab0c-cda2beca1e96', name: 'Industrial & Plantation Crops' },
    ];
    setCategories(knownCategories);
    setSelectedCategory(knownCategories[0]);
  }, [user]);

  // Load crops for the selected category
  useEffect(() => {
    let active = true;

    const loadCrops = async () => {
      if (!selectedCategory || !user) return;

      setLoadingCrops(true);
      try {
        // Note: There's no API to fetch crops by category directly.
        // We fetch the farmer's farm crops and filter client-side.
        const res = await fetch('/api/v1/farm-crops/farm', {
          headers: { Authorization: `Bearer ${token}` },
        });

        if (!res.ok && active) {
          const err = await res.json().catch(() => ({}));
          setError(err.detail || 'Could not load farm crops');
          setLoadingCrops(false);
          return;
        }

        const data = await res.json();
        if (active) setFarmCrops(data);
      } catch (e) {
        if (active) setError(humanizeApiError(e));
      }
      if (active) setLoadingCrops(false);
    };

    loadCrops();

    return () => { active = false; };
  }, [selectedCategory, user]);

  const [farmCrops, setFarmCrops] = useState([]);

  // Change variety for a crop
  const handleVarietyChange = (cropId, varietyId) => {
    // Client-side tracking of variety selection
    setSelectedVariety({ cropId, varietyId });
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setInputs({ ...inputs, [name]: value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);

    // Validate required fields
    if (!inputs.farmId) {
      setError('Farm ID is required.');
      setSubmitting(false);
      return;
    }
    if (!inputs.cropId) {
      setError('Crop is required.');
      setSubmitting(false);
      return;
    }
    if (!inputs.cropVarietyId) {
      setError('Variety is required.');
      setSubmitting(false);
      return;
    }

    try {
      const request = {
        farmId: inputs.farmId,
        cropId: inputs.cropId,
        cropVarietyId: inputs.cropVarietyId,
        sownAreaAcres: inputs.sownAreaAcres ? parseFloat(inputs.sownAreaAcres) : null,
        sowingDate: inputs.sowingDate || null,
        harvestDate: inputs.harvestDate || null,
      };

      const res = await fetch('/api/v1/farm-crops', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify(request),
      });

      if (!res.ok) {
        const errData = await res.json().catch(() => ({}));
        setError(
          errData.detail || errData.message || humanizeApiError(errData)
        );
        setSubmitting(false);
        return;
      }

      const farmCrop = await res.json();
      setSubmitting(false);
      if (onComplete) onComplete(farmCrop);
    } catch (err) {
      setError(err.message || 'Failed to create farm crop record.');
      setSubmitting(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="space-y-6 p-6 sm:p-8 rounded-2xl bg-white/90 backdrop-blur border border-white/20 max-w-md w-full mx-auto"
    >
      <h2 className="text-2xl font-bold text-gray-900">
        Add Crop to Farm
      </h2>

      {error && (
        <div className="bg-red-100 border-red-400 text-red-700 px-4 py-3 rounded-md text-sm mb-4">
          {error}
        </div>
      )}

      <p className="text-sm text-gray-500 mb-6">
        Register a crop planting on one of your farms. Select the farm, crop,
        and variety from the options below.
      </p>

      {/* Category selection */}
      {categories.length > 0 ? (
        <div className="grid sm:grid-cols-2 gap-3 mb-4">
          {categories.map((cat) => (
            <button
              key={cat.id}
              type="button"
              role="radio"
              aria-checked={selectedCategory?.id === cat.id}
              onClick={() => setSelectedCategory(cat)}
              className={`px-3 py-1 rounded-md border text-sm font-medium transition-colors ${
                selectedCategory?.id === cat.id
                  ? 'border-forest-500 bg-forest-50 text-forest-700'
                  : 'border-gray-300 bg-white hover:border-forest-200'
              }`}
            >
              {cat.name}
            </button>
          ))}
        </div>
      ) : null}

      {/* crops by category (client-side filtered) */}
      {selectedCategory && loadingCrops && (
        <div className="mb-4 p-3 rounded-xl bg-gray-50 text-sm text-gray-500">
          <p>Loading crops for {selectedCategory.name}...</p>
        </div>
      )}

      {/* Farm crops list (farmer's registered crops) */}
      {farmCrops.length > 0 ? (
        <div className="space-y-3 mb-6">
          {farmCrops.map((fc) => (
            <div
              key={fc.id}
              className="p-3 rounded-xl bg-gray-50 border border-gray-100/50 hover:border-forest-200 transition-colors"
            >
              <p className="font-medium text-gray-700">{fc.cropName || 'Unknown crop'}</p>
              <p className="text-xs text-gray-400">
                Variety: {fc.varietyName || 'None'} | Area: {fc.sownAreaAcres?.toFixed(2) || '0'} Acres
              </p>
            </div>
          ))}
        </div>
      ) : null}

      {/* Crop selection section */}
      {selectedCategory ? (
        <div className="mb-6">
          <p className="text-sm text-gray-500 mb-2">
            Select a crop from category <span className="font-medium text-gray-800">
              {selectedCategory.name}
            </span>
          </p>
          <SelectField
            id="crop"
            label="Crop"
            icon={Sprout}
            value={inputs.cropId || ''}
            onChange={v => {
              setInputs({ ...inputs, cropId: v });
              // Load varieties for this crop
              setVarieties([]);
              if (v) {
                loadVarietiesForCrop(v);
              }
            }}
            options={[]} // Will be populated dynamically
          />
        </div>
      ) : null}

      {/* Variety selection */}
      {selectedVariety ? (
        <div className="mb-6">
          <p className="text-sm text-gray-500 mb-2">
            Select a variety for {selectedVariety.cropName || 'the crop'}:
          </p>
          <div className="grid grid-cols-2 gap-2">
            {varieties.map((v) => (
              <button
                key={v.id}
                type="button"
                role="radio"
                aria-checked={selectedVariety.varietyId === v.id}
                onClick={() => {
                  handleVarietyChange(selectedVariety.cropId, v.id);
                  setInputs({
                    ...inputs,
                    cropVarietyId: v.id,
                  });
                }}
                className={`px-3 py-1 rounded-md border text-xs font-medium transition-colors ${
                  selectedVariety.varietyId === v.id
                    ? 'border-forest-500 bg-forest-50 text-forest-700'
                    : 'border-gray-300 bg-white hover:border-forest-200'
                }`}
              >
                {v.name}
              </button>
            ))}
          </div>
        </div>
      ) : null}

      {/* Farm ID - fetched from user profile or provided */}
      <div>
        <p className="text-sm text-gray-500 mb-2">
          Farm ID (from authentication)
        </p>
        <input
          type="hidden"
          name="farmId"
          value={inputs.farmId}
          onChange={handleInputChange}
          className="w-full px-3 py-2 rounded-md border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors disabled:opacity-50 cursor-not-allowed"
          readOnly
        />
      </div>

      {/* Sown area */}
      <div>
        <label htmlFor="sownAreaAcres" className="block text-sm font-medium text-gray-500 mb-1">
          Sown Area (Acres)
        </label>
        <input
          id="sownAreaAcres"
          type="number"
          step="any"
          name="sownAreaAcres"
          value={inputs.sownAreaAcres || ''}
          onChange={handleInputChange}
          className="w-full px-3 py-2 rounded-md border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
          placeholder="e.g. 2.5"
        />
      </div>

      {/* Sowing date */}
      <div>
        <label htmlFor="sowingDate" className="block text-sm font-medium text-gray-500 mb-1">
          Sowing Date
        </label>
        <input
          id="sowingDate"
          type="date"
          name="sowingDate"
          value={inputs.sowingDate || ''}
          onChange={handleInputChange}
          className="w-full px-3 py-2 rounded-md border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
        />
      </div>

      {/* Harvest date */}
      <div>
        <label htmlFor="harvestDate" className="block text-sm font-medium text-gray-500 mb-1">
          Expected Harvest Date
        </label>
        <input
          id="harvestDate"
          type="date"
          name="harvestDate"
          value={inputs.harvestDate || ''}
          onChange={handleInputChange}
          className="w-full px-3 py-2 rounded-md border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
        />
      </div>

      <div>
        <button
          type="submit"
          disabled={submitting}
          className={`w-full py-3 rounded-xl font-medium transition-colors disabled:opacity-60 cursor-not-allowed bg-forest-600 text-white hover:bg-forest-700:focus-visible:ring-forest-500`}
        >
          {submitting ? 'Saving...' : 'Add Crop to Farm'}
        </button>
      </div>
    </form>
  );
}