package com.agripredict.farmer.dto;

import java.util.List;
import java.util.Map;

public class YieldLevelPredictionResponse {
    private String predictedLevel;
    private Double probabilityLow;
    private Double probabilityHigh;
    private List<FeatureImportance> featureImportance;
    private Map<String, Object> modelMetrics;

    public String getPredictedLevel() { return predictedLevel; }
    public void setPredictedLevel(String predictedLevel) { this.predictedLevel = predictedLevel; }

    public Double getProbabilityLow() { return probabilityLow; }
    public void setProbabilityLow(Double probabilityLow) { this.probabilityLow = probabilityLow; }

    public Double getProbabilityHigh() { return probabilityHigh; }
    public void setProbabilityHigh(Double probabilityHigh) { this.probabilityHigh = probabilityHigh; }

    public List<FeatureImportance> getFeatureImportance() { return featureImportance; }
    public void setFeatureImportance(List<FeatureImportance> featureImportance) { this.featureImportance = featureImportance; }

    public Map<String, Object> getModelMetrics() { return modelMetrics; }
    public void setModelMetrics(Map<String, Object> modelMetrics) { this.modelMetrics = modelMetrics; }
}
