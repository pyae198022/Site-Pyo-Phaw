import React, { useState } from 'react';
import { humanizeApiError } from '../../services/apiService';
import { useAuth } from '../../context/AuthContext';

export default function ProfileCompletion({ onComplete, onNavigate }) {
  const [inputs, setInputs] = useState({
    fullName: '',
    phoneNumber: '',
    addressLine1: '',
    addressLine2: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const { user, token } = useAuth();

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setInputs({ ...inputs, [name]: value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const response = await fetch('/api/v1/farmer/profile', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          fullName: inputs.fullName,
          phoneNumber: inputs.phoneNumber,
          addressLine1: inputs.addressLine1,
          addressLine2: inputs.addressLine2,
        }),
      });

      if (!response.ok) {
        const errData = await response.json().catch(() => ({}));
        setError(
          errData.detail || errData.message || humanizeApiError(errData)
        );
        setSubmitting(false);
        return;
      }

      const profile = await response.json();
      setSubmitting(false);
      onComplete(profile);
    } catch (err) {
      setError(err.message || 'Failed to save profile.');
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-6 p-6 sm:p-8 rounded-2xl bg-white/90 backdrop-blur border border-white/20 max-w-md w-full mx-auto">
      <h2 className="text-2xl font-bold text-gray-900">Complete Your Profile</h2>

      {error && (
        <div className="bg-red-100 border-red-400 text-red-700 px-4 py-3 rounded-md text-sm mb-4">
          {error}
        </div>
      )}

      <p className="text-sm text-gray-500 mb-6">
        Tell us about yourself so we can provide better crop predictions for your farm.
      </p>

      <div className="grid sm:grid-cols-2 gap-4">
        <div>
          <label htmlFor="fullName" className="block text-sm font-medium text-gray-500 mb-1">
            Full name
          </label>
          <input
            id="fullName"
            type="text"
            value={inputs.fullName}
            onChange={handleInputChange}
            name="fullName"
            required
            className="w-full px-4 py-3 rounded-xl border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            placeholder="Enter your full name"
          />
        </div>

        <div>
          <label htmlFor="phoneNumber" className="block text-sm font-medium text-gray-500 mb-1">
            Phone number
          </label>
          <input
            id="phoneNumber"
            type="tel"
            value={inputs.phoneNumber}
            onChange={handleInputChange}
            name="phoneNumber"
            required
            className="w-full px-4 py-3 rounded-xl border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            placeholder="+95 9 XX XXXXXXX"
          />
        </div>
      </div>

      <div>
        <label htmlFor="addressLine1" className="block text-sm font-medium text-gray-500 mb-1">
          Address line 1
        </label>
        <input
          id="addressLine1"
          type="text"
          value={inputs.addressLine1}
          onChange={handleInputChange}
          name="addressLine1"
          className="w-full px-4 py-3 rounded-xl border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
          placeholder="Street address, village, etc."
        />

        <div className="mt-3">
          <label htmlFor="addressLine2" className="block text-sm font-medium text-gray-500 mb-1">
            Address line 2 (optional)
          </label>
          <input
            id="addressLine2"
            type="text"
            value={inputs.addressLine2}
            onChange={handleInputChange}
            name="addressLine2"
            className="w-full px-4 py-3 rounded-xl border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            placeholder="Apartment, suite, etc."
          />
        </div>
      </div>

      <div>
        <button
          type="submit"
          disabled={submitting}
          className="w-full py-3 rounded-xl font-medium transition-colors disabled:opacity-60 cursor-not-allowed bg-forest-100 text-forest-700 border-forest-200"
        >
          {submitting ? 'Saving...' : 'Complete Profile'}
        </button>
      </div>
    </form>
  );
}