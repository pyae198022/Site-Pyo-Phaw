import React, { useState, useCallback, useEffect, useRef } from 'react';
import { Sprout, Zap, AlertCircle } from 'lucide-react';
import PredictionForm, { DEFAULT_INPUTS } from './PredictionForm';
import CropTypeResults from './CropTypeResults';
import PageHeader, { InfoBanner, ResultsPlaceholder } from './PageHeader';
import { predictCropType, fetchHealth, humanizeApiError } from '../services/apiService';
import usePredictionDefaults from '../hooks/usePredictionDefaults';
import { mergePredictionDefaults } from '../services/predictionDefaults';

export default function CropTypePrediction() {
  const [inputs, setInputs] = useState({ ...DEFAULT_INPUTS });
  const [modelVariant, setModelVariant] = useState('feature_engineering');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [availability, setAvailability] = useState(null);
  const resultsRef = useRef(null);
  const farmDefaults = usePredictionDefaults();

  useEffect(() => {
    setInputs(prev => mergePredictionDefaults(prev, farmDefaults));
  }, [farmDefaults]);

  useEffect(() => {
    fetchHealth()
      .then(h => setAvailability(h.models_loaded?.crop_type || null))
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
        icon={Sprout}
        title="Crop advice · သင့်ဒေသအတွက် သင့်တော်သောသီးနှံ"
        subtitle="Tell us about your field and we’ll suggest crops that may suit your growing conditions."
        gradient="from-forest-500 to-earth-500"
      />

      <InfoBanner icon={Zap} title="A simple guide" tone="forest">
        Choose your location, soil and growing season. The recommendation is a guide based on available farm data.
      </InfoBanner>

      {error && (
        <InfoBanner icon={AlertCircle} title="Prediction failed" tone="red">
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
        taskLabel="See crop suggestions"
        task="crop_type"
        availability={availability}
        hideVariants
        farmDefaults={farmDefaults}
      />

      <div ref={resultsRef} aria-live="polite">
        {loading && (
          <div className="glass-card p-10 flex flex-col items-center justify-center min-h-[200px]">
            <div className="w-12 h-12 border-4 border-forest-200 border-t-forest-600 rounded-full animate-spin mb-4" />
            <p className="text-sm font-medium text-gray-600">Analyzing conditions...</p>
            <p className="text-xs text-gray-400 mt-1">Running {modelVariant.replaceAll('_', ' ')} model</p>
          </div>
        )}
          {result && !loading && <CropTypeResults result={result} inputs={inputs} />}
        {!result && !loading && (
          <ResultsPlaceholder
            title="No prediction yet"
            hint="Choose your field conditions above, then tap the green button to see crop suggestions."
          />
        )}
      </div>
    </div>
  );
}
