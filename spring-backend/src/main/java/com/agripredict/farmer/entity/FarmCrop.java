package com.agripredict.farmer.entity;

import com.agripredict.farmer.entity.FarmCropStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "farm_crops")
public class FarmCrop {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_variety_id", nullable = true)
    private CropVariety cropVariety;

    @Column(name = "sown_area_acres", nullable = false, precision = 12, scale = 3)
    private BigDecimal sownAreaAcres;

    @Column(name = "sowing_date")
    private LocalDate sowingDate;

    @Column(name = "harvest_date")
    private LocalDate harvestDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FarmCropStatus status = FarmCropStatus.PLANNED;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public FarmCrop() {
    }

    public FarmCrop(Farm farm, Crop crop, BigDecimal sownAreaAcres) {
        this.farm = farm;
        this.crop = crop;
        this.sownAreaAcres = sownAreaAcres;
        this.status = FarmCropStatus.PLANNED;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Farm getFarm() {
        return farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public Crop getCrop() {
        return crop;
    }

    public void setCrop(Crop crop) {
        this.crop = crop;
    }

    public CropVariety getCropVariety() {
        return cropVariety;
    }

    public void setCropVariety(CropVariety cropVariety) {
        this.cropVariety = cropVariety;
    }

    public BigDecimal getSownAreaAcres() {
        return sownAreaAcres;
    }

    public void setSownAreaAcres(BigDecimal sownAreaAcres) {
        this.sownAreaAcres = sownAreaAcres;
    }

    public LocalDate getSowingDate() {
        return sowingDate;
    }

    public void setSowingDate(LocalDate sowingDate) {
        this.sowingDate = sowingDate;
    }

    public LocalDate getHarvestDate() {
        return harvestDate;
    }

    public void setHarvestDate(LocalDate harvestDate) {
        this.harvestDate = harvestDate;
    }

    public FarmCropStatus getStatus() {
        return status;
    }

    public void setStatus(FarmCropStatus status) {
        this.status = status;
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

    public UUID getFarmId() {
        return farm == null ? null : farm.getId();
    }

    public UUID getCropId() {
        return crop == null ? null : crop.getId();
    }

    public UUID getCropVarietyId() {
        return cropVariety == null ? null : cropVariety.getId();
    }
}