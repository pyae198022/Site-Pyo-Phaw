import React, { useState } from 'react';
import { AlertCircle, ArrowRight } from 'lucide-react';
import { humanizeApiError } from '../../services/apiService';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';

export default function ProfileCompletion({ onComplete }) {
  const { user, token } = useAuth();
  const { t } = useLanguage();
  const [inputs, setInputs] = useState({
    fullName: '',
    phoneNumber: user?.phone || '',
    addressLine1: '',
    addressLine2: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setInputs((prev) => ({ ...prev, [name]: value }));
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
        setError(errData.detail || errData.message || humanizeApiError(errData));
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
    <form
      onSubmit={handleSubmit}
      className="surface-card space-y-6 p-6 sm:p-8 w-full"
      aria-labelledby="profile-heading"
    >
      <div className="flex items-center gap-3">
        <span className="text-xs font-semibold text-[#1b4d38] shrink-0">
          {t.onboarding.stepLabel} 1 {t.onboarding.of} 2
        </span>
        <div className="h-1 flex-1 rounded-full bg-[#ece9df] overflow-hidden">
          <div className="h-full w-1/2 rounded-full bg-[#1b4d38]" />
        </div>
      </div>

      <div>
        <h1 id="profile-heading" className="text-2xl font-bold text-[#17231b]">
          {t.onboarding.profileTitle}
        </h1>
        <p className="mt-1.5 text-sm text-[#515e54] leading-relaxed">
          {t.onboarding.profileSubtitle}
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
        <div>
          <label htmlFor="fullName" className="block text-sm font-semibold text-[#17231b] mb-1.5">
            {t.onboarding.fullName}
          </label>
          <input
            id="fullName"
            type="text"
            autoComplete="name"
            value={inputs.fullName}
            onChange={handleInputChange}
            name="fullName"
            required
            className="input-field"
            placeholder={t.onboarding.fullNamePlaceholder}
          />
        </div>

        <div>
          <label htmlFor="phoneNumber" className="block text-sm font-semibold text-[#17231b] mb-1.5">
            {t.onboarding.phoneNumber}
          </label>
          <input
            id="phoneNumber"
            type="tel"
            inputMode="tel"
            autoComplete="tel"
            value={inputs.phoneNumber}
            onChange={handleInputChange}
            name="phoneNumber"
            required
            className="input-field"
            placeholder="09 123 456 789"
          />
        </div>

        <div>
          <label htmlFor="addressLine1" className="block text-sm font-semibold text-[#17231b] mb-1.5">
            {t.onboarding.villageAddress}
          </label>
          <input
            id="addressLine1"
            type="text"
            autoComplete="address-line1"
            value={inputs.addressLine1}
            onChange={handleInputChange}
            name="addressLine1"
            className="input-field"
            placeholder={t.onboarding.villagePlaceholder}
          />
        </div>

        <div>
          <label htmlFor="addressLine2" className="block text-sm font-medium text-[#515e54] mb-1.5">
            {t.onboarding.extraAddress}
          </label>
          <input
            id="addressLine2"
            type="text"
            autoComplete="address-line2"
            value={inputs.addressLine2}
            onChange={handleInputChange}
            name="addressLine2"
            className="input-field"
          />
        </div>
      </div>

      <button type="submit" disabled={submitting} className="btn-primary w-full">
        {submitting ? t.onboarding.saving : (
          <>
            {t.onboarding.saveContinue}
            <ArrowRight size={17} aria-hidden="true" />
          </>
        )}
      </button>
    </form>
  );
}
