package com.agripredict.farmer.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class YieldLevelPredictionRequest extends AgriInputBase {

    private String idempotencyKey;

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
}
