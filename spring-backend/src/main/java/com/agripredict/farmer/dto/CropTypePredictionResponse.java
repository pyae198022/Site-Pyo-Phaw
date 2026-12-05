package com.agripredict.farmer.dto;

import java.util.List;
import java.util.Map;

public class CropTypePredictionResponse {
    private String predictedCrop;
    private Double confidence;
    private List<Map<String, Object>> topPredictions;
    private List<FeatureImportance> featureImportance;
    private Map<String, Object> modelMetrics;

    public String getPredictedCrop() { return predictedCrop; }
    public void setPredictedCrop(String predictedCrop) { this.predictedCrop = predictedCrop; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public List<Map<String, Object>> getTopPredictions() { return topPredictions; }
    public void setTopPredictions(List<Map<String, Object>> topPredictions) { this.topPredictions = topPredictions; }

    public List<FeatureImportance> getFeatureImportance() { return featureImportance; }
    public void setFeatureImportance(List<FeatureImportance> featureImportance) { this.featureImportance = featureImportance; }

    public Map<String, Object> getModelMetrics() { return modelMetrics; }
    public void setModelMetrics(Map<String, Object> modelMetrics) { this.modelMetrics = modelMetrics; }
}
