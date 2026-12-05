package com.agripredict.farmer.dto;

import java.time.Instant;
import java.util.UUID;

public class CropVarietyResponse {

    private UUID id;
    private UUID cropId;
    private String name;
    private String description;
    private String status;
    private String cropType;
    private Instant createdAt;
    private Instant updatedAt;

    public CropVarietyResponse() {
    }

    public CropVarietyResponse(UUID id, UUID cropId, String name, String description, String status, String cropType, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.cropId = cropId;
        this.name = name;
        this.description = description;
        this.status = status;
        this.cropType = cropType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCropType() {
        return cropType;
    }

    public void setCropType(String cropType) {
        this.cropType = cropType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}