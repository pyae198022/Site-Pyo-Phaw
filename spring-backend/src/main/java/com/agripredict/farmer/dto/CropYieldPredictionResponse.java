package com.agripredict.farmer.dto;

import java.util.List;
import java.util.Map;

public class CropYieldPredictionResponse {
    private Double predictedYield;
    private List<FeatureImportance> featureImportance;
    private Map<String, Object> modelMetrics;

    public Double getPredictedYield() { return predictedYield; }
    public void setPredictedYield(Double predictedYield) { this.predictedYield = predictedYield; }

    public List<FeatureImportance> getFeatureImportance() { return featureImportance; }
    public void setFeatureImportance(List<FeatureImportance> featureImportance) { this.featureImportance = featureImportance; }

    public Map<String, Object> getModelMetrics() { return modelMetrics; }
    public void setModelMetrics(Map<String, Object> modelMetrics) { this.modelMetrics = modelMetrics; }
}
