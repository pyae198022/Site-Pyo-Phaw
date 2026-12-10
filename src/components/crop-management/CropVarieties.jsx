import React, { useState, useEffect } from 'react';
import {
  AlertTriangle,
  Globe,
  ArrowLeft,
} from 'lucide-react';
import { humanizeApiError } from '../../services/apiService';
import { useAuth } from '../../context/AuthContext';
import { CropCategories } from './CropCategories';

export default function CropVarieties({ onNavigate }) {
  const { user, token } = useAuth();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedCrop, setSelectedCrop] = useState(null);
  const [varieties, setVarieties] = useState([]);
  const [activePage, setActivePage] = useState('select');

  useEffect(() => {
    if (!user) return;

    const loadVarieties = async () => {
      try {
        // Fetch varieties for the selected crop
        if (selectedCrop) {
          const res = await fetch(
            `/api/v1/crop-varieties?cropId=${selectedCrop.id}`,
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            setError(err.detail || 'Could not load varieties');
            return;
          }
          const data = await res.json();
          setVarieties(data);
        }
      } catch (e) {
        setError(humanizeApiError(e));
      }
      setLoading(false);
    };

    loadVarieties();
  }, [user, selectedCrop]);

  const handleCropSelect = (crop) => {
    setSelectedCrop(crop);
    setActivePage('varieties');
    // Reset varieties when switching crops
    setVarieties([]);
  };

  const handleBack = () => {
    setSelectedCrop(null);
    setActivePage('categories');
    setVarieties([]);
  };

  if (!user) {
    return <div className="min-h-screen flex items-center justify-center">Loading...</div>;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 py-8">
        {/* Crop selection */}
        {activePage === 'categories' ? (
          <CropCategories onSelectCategory={handleCropSelect} />
        ) : null}

        {/* Varieties area */}
        {activePage === 'varieties' ? (
          <div>
            {selectedCrop ? (
              <div className="mb-6">
                <p className="text-sm text-gray-500">
                  Varieties for: <span className="font-medium text-gray-800">
                    {selectedCrop.name}
                  </span>
                </p>
              </div>
            ) : null}

            {loading ? (
              <div className="p-8 text-center">
                <div className="w-8 h-8 border-3 border-forest-200 border-t-forest-600 rounded-full animate-spin mb-3" />
                <p className="text-sm text-gray-500">Loading varieties...</p>
              </div>
            ) : error ? (
              <div className="p-6 rounded-xl bg-red-50 border-red-200">
                <AlertTriangle size={24} className="text-amber-400 mb-2" />
                <p className="font-medium text-gray-600">{error}</p>
              </div>
            ) : varieties.length === 0 ? (
              <div className="p-6 text-center text-gray-400">
                <Globe size={24} className="mb-3 opacity-50" />
                <p>No varieties found for this crop.</p>
                <p className="text-xs mt-2">This crop may not have varieties registered.</p>
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-3">
                {varieties.map((v) => (
                  <div
                    key={v.id}
                    className="p-3 rounded-xl bg-white hover:bg-forest-50 border border-forest-100 transition-colors cursor-pointer"
                    onClick={() => onNavigate('farm-crop')}
                  >
                    <span className="w-2.5 h-2.5 rounded-full" style={{ backgroundColor: '#2563eb' }} />
                    <span className="ml-2 text-sm font-medium text-gray-800">{v.name}</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        ) : null}

        {/* Back button */}
        {activePage !== 'categories' && (
          <button
            onClick={handleBack}
            className="mt-4 inline-flex items-center gap-2 text-forest-600 hover:text-forest-800 text-sm"
          >
            <ArrowLeft size={14} className="ml-1" />
            Back to crop selection
          </button>
        )}

        {/* Crop navigation area at bottom */}
        <div className="mt-8 pt-6 border-t border-gray-100/50">
          <p className="text-sm text-gray-500">Farmer-facing crop management</p>
        </div>
      </div>
    </div>
  );
}