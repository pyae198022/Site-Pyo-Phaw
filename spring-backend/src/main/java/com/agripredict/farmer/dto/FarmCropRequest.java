package com.agripredict.farmer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class FarmCropRequest {
    public UUID farmId;
    public UUID cropId;
    public UUID cropVarietyId;
    public BigDecimal sownAreaAcres;
    public LocalDate sowingDate;
    public LocalDate harvestDate;
}