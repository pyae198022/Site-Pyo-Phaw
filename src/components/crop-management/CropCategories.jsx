import React, { useState, useEffect } from 'react';
import {
  MapPin, Wheat, Seedling, Leaf,
  Flower, Tractor,
} from 'lucide-react';
import { humanizeApiError } from '../../services/apiService';
import { useAuth } from '../../context/AuthContext';

// Canonical crop categories — seeded via Flyway V12.
// UUIDs are deterministic (UUIDv5 namespace) based on category names.
// These are backend‑seeded; the frontend references the known mapping.
const CROP_CATEGORIES = [
  {
    id: '8d0aa7fa-5489-54ae-9fac-6a6003f394eb',
    name: 'Cereals',
    description: 'Rice, maize, wheat and other grain crops',
    icon: Wheat,
    color: 'text-gold-600',
    bgColor: 'bg-gold-50',
  },
  {
    id: '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156',
    name: 'Pulses & Legumes',
    description: 'Beans, peas, grams and pulses',
    icon: Seedling,
    color: 'text-green-600',
    bgColor: 'bg-green-50',
  },
  {
    id: '6274b431-d6ac-547b-8d80-06b3e4baa1d7',
    name: 'Oilseeds',
    description: 'Groundnut, sesame, sunflower and oil crops',
    icon: Seedling,
    color: 'text-orange-600',
    bgColor: 'bg-orange-50',
  },
  {
    id: '8e72229b-2118-5f54-b2a6-854d01964e88',
    name: 'Vegetables & Spices',
    description: 'Chillie, garlic, onion, potato and spices',
    icon: Leaf,
    color: 'text-green-600',
    bgColor: 'bg-green-50',
  },
  {
    id: '8b6dfcd9-40f9-5053-90e2-3004fe12508e',
    name: 'Fruits',
    description: 'Plantain, and other fruit crops',
    icon: Flower,
    color: 'text-purple-600',
    bgColor: 'bg-purple-50',
  },
  {
    id: '680f21c5-957c-50d1-ab0c-cda2beca1e96',
    name: 'Industrial & Plantation Crops',
    description: 'Beteleaves, betelnut, coffee, sugarcane and tea',
    icon: Tractor,
    color: 'text-brown-600',
    bgColor: 'bg-brown-50',
  },
];

function CategoryCard({ category }) {
  return (
    <div
      key={category.id}
      className={`p-4 rounded-xl cursor-pointer hover:shadow-lg transition-all group border-gray-200`}
      style={{ background: category.bgColor, color: category.color }}
      onClick={() => category.onSelect(category)}
    >
      <div className={`w-10 h-10 rounded-xl mb-3 flex items-center justify-center`}>
        <category.icon size={20} />
      </div>
      <h3 className="font-semibold text-gray-800">{category.name}</h3>
      <p className="text-xs text-gray-500 line-clamp-2">{category.description}</p>
    </div>
  );
}

export default function CropCategories({ onSelectCategory }) {
  const [error, setError] = useState('');

  return (
    <div className="space-y-6 p-6 sm:p-8 rounded-2xl bg-white/90 backdrop-blur border border-white/20 max-w-2xl w-full mx-auto">
      <h2 className="text-2xl font-bold text-gray-900">Crop Categories</h2>

      {error && (
        <div className="bg-red-100 border-red-400 text-red-700 px-4 py-3 rounded-md text-sm mb-4">
          {error}
        </div>
      )}

      <p className="text-sm text-gray-500 mb-6">
        Six canonical categories managed by the application. Official crops are
        assigned to one of these categories; custom crops must also reference a
        valid category.
      </p>

      <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-3 gap-4">
        {CROP_CATEGORIES.map((cat) => (
          <CategoryCard
            key={cat.id}
            category={{ onSelect: onSelectCategory, ...cat }}
          />
        ))}
      </div>
    </div>
  );
}