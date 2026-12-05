package com.agripredict.farmer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import java.math.BigDecimal;

public class AgriInputBase {

    @NotBlank(message = "Region is required")
    private String region;

    @NotNull(message = "Year is required")
    @DecimalMin(value = "2010", message = "Year must be at least 2010")
    @DecimalMax(value = "2030", message = "Year must be at most 2030")
    private Integer year;

    @NotBlank(message = "Crop type is required")
    private String cropType;

    @NotNull(message = "Sown area is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Area must be greater than zero")
    private BigDecimal sownAcre;

    @NotBlank(message = "Soil type is required")
    private String soilType;

    @NotNull(message = "Average temperature is required")
    @DecimalMin(value = "-10.0", message = "Temperature must be at least -10")
    @DecimalMax(value = "60.0", message = "Temperature must be at most 60")
    private BigDecimal avgTemperature;

    @NotNull(message = "Total rainfall is required")
    @DecimalMin(value = "0.0", message = "Rainfall must be at least 0.0")
    @DecimalMax(value = "20000.0", message = "Rainfall must be at most 20000.0")
    private BigDecimal totalRainfall;

    @NotNull(message = "Average humidity is required")
    @DecimalMin(value = "0.0", message = "Humidity must be at least 0.0")
    @DecimalMax(value = "100.0", message = "Humidity must be at most 100.0")
    private BigDecimal avgHumidity;

    @NotBlank(message = "Water source is required")
    private String waterSource;

    @NotBlank(message = "Seeding season is required")
    private String seedingSeason;

    @NotNull(message = "Model variant is required")
    private String modelVariant;

    // Getters and setters
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }

    public BigDecimal getSownAcre() { return sownAcre; }
    public void setSownAcre(BigDecimal sownAcre) { this.sownAcre = sownAcre; }

    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }

    public BigDecimal getAvgTemperature() { return avgTemperature; }
    public void setAvgTemperature(BigDecimal avgTemperature) { this.avgTemperature = avgTemperature; }

    public BigDecimal getTotalRainfall() { return totalRainfall; }
    public void setTotalRainfall(BigDecimal totalRainfall) { this.totalRainfall = totalRainfall; }

    public BigDecimal getAvgHumidity() { return avgHumidity; }
    public void setAvgHumidity(BigDecimal avgHumidity) { this.avgHumidity = avgHumidity; }

    public String getWaterSource() { return waterSource; }
    public void setWaterSource(String waterSource) { this.waterSource = waterSource; }

    public String getSeedingSeason() { return seedingSeason; }
    public void setSeedingSeason(String seedingSeason) { this.seedingSeason = seedingSeason; }

    public String getModelVariant() { return modelVariant; }
    public void setModelVariant(String modelVariant) { this.modelVariant = modelVariant; }

    public boolean isValid() {
        return region != null && year != null && cropType != null &&
               sownAcre != null && soilType != null && avgTemperature != null &&
               totalRainfall != null && avgHumidity != null && waterSource != null &&
               seedingSeason != null && modelVariant != null;
    }
}
