import React, { useState, useCallback, useEffect, useRef } from 'react';
import { AlertCircle } from 'lucide-react';
import PredictionForm, { DEFAULT_INPUTS } from './PredictionForm';
import CropTypeResults from './CropTypeResults';
import PageHeader, { InfoBanner, ResultsPlaceholder } from './PageHeader';
import { predictCropType, fetchHealth, humanizeApiError } from '../services/apiService';
import usePredictionDefaults from '../hooks/usePredictionDefaults';
import { mergePredictionDefaults } from '../services/predictionDefaults';
import { useLanguage } from '../context/LanguageContext';

export default function CropTypePrediction({ onEstimateYield }) {
  const { t } = useLanguage();
  const [inputs, setInputs] = useState({ ...DEFAULT_INPUTS });
  const [modelVariant, setModelVariant] = useState('feature_engineering');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [availability, setAvailability] = useState(null);
  const resultsRef = useRef(null);
  const farmDefaults = usePredictionDefaults();

  useEffect(() => {
    setInputs((prev) => mergePredictionDefaults(prev, farmDefaults));
  }, [farmDefaults]);

  useEffect(() => {
    fetchHealth()
      .then((h) => setAvailability(h.models_loaded?.crop_type || null))
      .catch(() => setAvailability(null));
  }, []);

  useEffect(() => {
    if (result && resultsRef.current) {
      resultsRef.current.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }, [result]);

  const handlePredict = useCallback(async () => {
    setLoading(true);
    setResult(null);
    setError(null);
    try {
      const prediction = await predictCropType(inputs, modelVariant);
      setResult(prediction);
    } catch (e) {
      setError(humanizeApiError(e));
      setResult(null);
    } finally {
      setLoading(false);
    }
  }, [inputs, modelVariant]);

  return (
    <div className="page-shell-wide">
      <PageHeader
        title={t.form.cropPageTitle}
        subtitle={t.form.cropPageSubtitle}
      />

      {error && (
        <InfoBanner icon={AlertCircle} title={t.form.predictionFailed} tone="red" role="alert">
          {error}
        </InfoBanner>
      )}

      <PredictionForm
        inputs={inputs}
        setInputs={setInputs}
        modelVariant={modelVariant}
        setModelVariant={setModelVariant}
        onPredict={handlePredict}
        loading={loading}
        taskLabel={t.form.submitCrop}
        task="crop_type"
        availability={availability}
        hideVariants
        farmDefaults={farmDefaults}
      />

      <div ref={resultsRef} aria-live="polite">
        {loading && (
          <div className="surface-card p-10 flex flex-col items-center justify-center min-h-[180px]">
            <div className="w-9 h-9 border-3 border-[#d8e3db] border-t-[#1b4d38] rounded-full animate-spin mb-3" />
            <p className="text-sm font-semibold text-[#17231b]">{t.form.analyzingCrop}</p>
          </div>
        )}
        {result && !loading && (
          <CropTypeResults
            result={result}
            inputs={inputs}
            onEstimateYield={onEstimateYield}
          />
        )}
        {!result && !loading && (
          <ResultsPlaceholder
            title={t.form.noCropResultTitle}
            hint={t.form.noCropResultHint}
          />
        )}
      </div>
    </div>
  );
}
