package com.agripredict.farmer.dto;

public class FeatureImportance {
    private String feature;
    private Double importance;

    public String getFeature() { return feature; }
    public void setFeature(String feature) { this.feature = feature; }

    public Double getImportance() { return importance; }
    public void setImportance(Double importance) { this.importance = importance; }
}
