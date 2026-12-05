package com.agripredict.farmer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

public class FarmCropResponse {

    public UUID id;
    public UUID farmId;
    public UUID cropId;
    public UUID cropVarietyId;
    public String cropName;
    public String varietyName;
    public BigDecimal sownAreaAcres;
    public LocalDate sowingDate;
    public LocalDate harvestDate;
    public String status;
    public Instant createdAt;
    public Instant updatedAt;

    public FarmCropResponse() {
    }

    public FarmCropResponse(UUID id, UUID farmId, UUID cropId, UUID cropVarietyId, String cropName, String varietyName, BigDecimal sownAreaAcres, LocalDate sowingDate, LocalDate harvestDate, String status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.farmId = farmId;
        this.cropId = cropId;
        this.cropVarietyId = cropVarietyId;
        this.cropName = cropName;
        this.varietyName = varietyName;
        this.sownAreaAcres = sownAreaAcres;
        this.sowingDate = sowingDate;
        this.harvestDate = harvestDate;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}