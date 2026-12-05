package com.agripredict.farmer.dto;

import jakarta.validation.constraints.*;
import java.util.UUID;

public class CropVarietyRequest {

    @NotNull(message = "cropId is required")
    private UUID cropId;

    @NotBlank(message = "name is required")
    @Size(max = 150, message = "name must not exceed 150 characters")
    private String name;

    @Size(max = 255, message = "description must not exceed 255 characters")
    private String description;

    public CropVarietyRequest() {
    }

    public UUID getCropId() {
        return cropId;
    }

    public void setCropId(UUID cropId) {
        this.cropId = cropId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}