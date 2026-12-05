package com.agripredict.farmer.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class YieldLevelPredictionRequest extends AgriInputBase {

    @NotNull(message = "Model variant is required")
    private String modelVariant;

    public String getModelVariant() { return modelVariant; }
    public void setModelVariant(String modelVariant) { this.modelVariant = modelVariant; }
}
