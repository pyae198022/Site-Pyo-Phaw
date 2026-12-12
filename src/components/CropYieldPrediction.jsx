import React, { useState, useCallback, useEffect, useRef } from 'react';
import { AlertCircle } from 'lucide-react';
import PredictionForm, { DEFAULT_INPUTS } from './PredictionForm';
import CropYieldResults from './CropYieldResults';
import PageHeader, { InfoBanner, ResultsPlaceholder } from './PageHeader';
import {
  predictCropYield,
  predictYieldLevel,
  fetchHealth,
  humanizeApiError,
  CROP_TYPES,
} from '../services/apiService';
import usePredictionDefaults from '../hooks/usePredictionDefaults';
import { mergePredictionDefaults } from '../services/predictionDefaults';
import { useLanguage } from '../context/LanguageContext';

export default function CropYieldPrediction({ initialCrop = null }) {
  const { t } = useLanguage();
  const [inputs, setInputs] = useState(() => ({
    ...DEFAULT_INPUTS,
    ...(initialCrop && CROP_TYPES.includes(initialCrop) ? { cropType: initialCrop } : {}),
  }));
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
      .then((h) => setAvailability(h.models_loaded?.crop_yield || null))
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
      const regression = await predictCropYield(inputs, modelVariant);
      let level = null;
      try {
        level = await predictYieldLevel(inputs, modelVariant);
      } catch {
        level = null;
      }
      setResult({ ...regression, yieldLevelInfo: level });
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
        title={t.form.yieldPageTitle}
        subtitle={t.form.yieldPageSubtitle}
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
        showCropType={true}
        taskLabel={t.form.submitYield}
        task="crop_yield"
        availability={availability}
        hideVariants
        farmDefaults={farmDefaults}
      />

      <div ref={resultsRef} aria-live="polite">
        {loading && (
          <div className="surface-card p-10 flex flex-col items-center justify-center min-h-[180px]">
            <div className="w-9 h-9 border-3 border-[#efe0b3] border-t-[#b46914] rounded-full animate-spin mb-3" />
            <p className="text-sm font-semibold text-[#17231b]">{t.form.analyzingYield}</p>
          </div>
        )}
        {result && !loading && <CropYieldResults result={result} inputs={inputs} />}
        {!result && !loading && (
          <ResultsPlaceholder
            title={t.form.noYieldResultTitle}
            hint={t.form.noYieldResultHint}
          />
        )}
      </div>
    </div>
  );
}
