import React, { useState, useEffect } from 'react';
import {
  MapPin, Seedling, Leaf,
  Flower, Tractor, Globe, AlertTriangle,
} from 'lucide-react';
import { humanizeApiError } from '../../services/apiService';
import { useAuth } from '../../context/AuthContext';
import CropCategories from './CropCategories';

// Canonical crop categories — seeded via Flyway V12.
// UUIDs are deterministic (UUIDv5 namespace) based on category names.
const CROP_CATEGORIES = [
  { id: '8d0aa7fa-5489-54ae-9fac-6a6003f394eb', name: 'Cereals', icon: Wheat },
  { id: '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', name: 'Pulses & Legumes', icon: Seedling },
  { id: '6274b431-d6ac-547b-8d80-06b3e4baa1d7', name: 'Oilseeds', icon: Seedling },
  { id: '8e72229b-2118-5f54-b2a6-854d01964e88', name: 'Vegetables & Spices', icon: Leaf },
  { id: '8b6dfcd9-40f9-5053-90e2-3004fe12508e', name: 'Fruits', icon: Flower },
  { id: '680f21c5-957c-50d1-ab0c-cda2beca1e96', name: 'Industrial & Plantation Crops', icon: Tractor },
];

function CategoryIcon({ icon }) {
  const icons = {
    Wheat,
    Seedling,
    Leaf,
    Flower,
    Tractor,
  };
  const IconComp = icons[icon] || Globe;
  return <IconComp className="w-5 h-5" />;
}

export default function OfficialCrops({ onNavigate }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [farmCrops, setFarmCrops] = useState([]);
  const [activePage, setActivePage] = useState('categories');

  const { user: authUser, token } = useAuth();
  setUser(authUser);

  useEffect(() => {
    if (authUser) setUser(authUser);
  }, [authUser]);

  useEffect(() => {
    let active = true;

    // Fetch farmer's farm crops
    const fetchFarmCrops = async () => {
      if (!authUser) return;
      try {
        const farmsRes = await fetch('/api/v1/farms', {
          headers: { Authorization: `Bearer ${token}` },
        });
        if (!farmsRes.ok) {
          const err = await farmsRes.json().catch(() => ({}));
          setError(err.detail || 'Could not load farms');
          return;
        }
        const farms = await farmsRes.json();
        const farmId = Array.isArray(farms) && farms.length > 0 ? farms[0].id : null;
        if (!farmId) {
          setFarmCrops([]);
          setError('No farm found. Register a farm first.');
          return;
        }
        const res = await fetch(`/api/v1/farm-crops/farm/${farmId}`, {
          headers: { Authorization: `Bearer ${token}` },
        });
        if (!res.ok) {
          const err = await res.json().catch(() => ({}));
          setError(err.detail || 'Could not load farm crops');
          return;
        }
        const data = await res.json();
        setFarmCrops(data);
        if (active && data.length === 0) setError('No farm crops registered yet.');
      } catch (e) {
        if (active) setError(humanizeApiError(e));
      }
      if (active) setLoading(false);
    };

    fetchFarmCrops();

    return () => { active = false; };
  }, [authUser]);

  const categories = CROP_CATEGORIES;

  const handleCategorySelect = (category) => {
    setSelectedCategory(category);
    setActivePage('category-detail');
  };

  const handleBackToCategories = () => {
    setSelectedCategory(null);
    setActivePage('categories');
  };

  if (!user) {
    return <div className="min-h-screen flex items-center justify-center">Loading...</div>;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 py-8">
        {/* Category selection bar */}
        {selectedCategory ? (
          <div className="mb-6 p-4 rounded-xl bg-gray-100">
            <div className="flex items-center gap-3">
              <CategoryIcon icon={selectedCategory.icon} />
              <span className="font-medium text-gray-800">{selectedCategory.name}</span>
              <button
                onClick={handleBackToCategories}
                className="ml-auto text-forest-600 hover:text-forest-800 text-sm"
              >
                ← Back
              </button>
            </div>
            <p className="text-xs text-gray-500">{selectedCategory.description}</p>
          </div>
        ) : (
          <CropCategories onSelectCategory={handleCategorySelect} />
        )}

        {/* Farm crops area */}
        {selectedCategory ? (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {loading ? (
              <div className="col-span-2 p-8 text-center">
                <div className="w-8 h-8 border-3 border-forest-200 border-t-forest-600 rounded-full animate-spin mb-3" />
                <p className="text-sm text-gray-500">Loading crops...</p>
              </div>
            ) : error ? (
              <div className="col-span-2 p-6 rounded-xl bg-red-50 border-red-200">
                <AlertTriangle size={24} className="text-amber-400 mb-2" />
                <p className="font-medium text-gray-600">{error}</p>
                <p className="text-sm text-gray-400">{selectedCategory ? selectedCategory.description : ''}</p>
              </div>
            ) : farmCrops.length === 0 ? (
              <div className="p-8 text-center text-gray-400">
                <Globe size={24} className="mb-3 opacity-50" />
                <p>No crops registered for this category yet.</p>
                <p className="text-xs mt-2">Add a crop to your farm to get started.</p>
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-4">
                {farmCrops.map((fc) => (
                  <div
                    key={fc.id}
                    className="glass-card p-5 rounded-xl border border-gray-100/50 hover:border-forest-200 transition-colors"
                  >
                    <div className="flex items-start justify-between">
                      <div className="flex items-center gap-3">
                        <Globe size={20} className="text-forest-400" />
                        <div>
                          <p className="font-medium text-gray-800">{fc.cropName || 'Unknown crop'}</p>
                          <p className="text-xs text-gray-400">{fc.varietyName || 'No variety selected'}</p>
                        </div>
                      </div>
                      <div className="text-right">
                        <p className="font-semibold text-gray-600">{fc.sownAreaAcres?.toFixed(2) || '0'} Acres</p>
                        <p className="text-caption text-xs text-gray-400">Sown</p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        ) : null}

        {/* Action area when no category selected */}
        {!selectedCategory && farmCrops.length === 0 && (
          <div className="mt-8 p-6 rounded-xl bg-white/80 backdrop-blur border border-white/20">
            <h3 className="font-semibold text-gray-900 mb-4">Welcome to Crop Management</h3>
            <p className="text-gray-500">
              Select a crop category above to view official crops and manage your farm
              plantings. Your farm crops will appear here once you register them.
            </p>
          </div>
        )}
      </div>
    </div>
  );
}