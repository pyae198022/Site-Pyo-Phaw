package com.agripredict.farmer.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.Instant;
import java.util.UUID;

/**
 * Crop entity mapped to the crops table (V6 migration).
 * Single table for OFFICIAL and CUSTOM crops.
 * Ownership is enforced via farmerId: NULL for OFFICIAL, NOT NULL for CUSTOM.
 * Category relationship via categoryId foreign key.
 */
@Entity
@Table(name = "crops")
public class Crop {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(name = "farmer_id", nullable = true)
    private UUID farmerId;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "crop_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private CropType cropType;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private CropStatus status = CropStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Crop() {
    }

    private Crop(UUID categoryId, UUID farmerId, String name, CropType cropType, CropStatus status) {
        this.categoryId = categoryId;
        this.farmerId = farmerId;
        this.name = name;
        this.cropType = cropType;
        this.status = status;
    }

    /**
     * Factory method for OFFICIAL crops.
     * Rules:
     * - categoryId is required.
     * - farmerId must be null (passed as null to constructor).
     * - cropType must be OFFICIAL.
     */
    public static Crop official(UUID categoryId, String name, CropStatus status) {
        if (categoryId == null) {
            throw new IllegalArgumentException("categoryId is required for OFFICIAL crop");
        }
        // farmerId is always null for OFFICIAL crops; pass null explicitly
        return new Crop(categoryId, null, name, CropType.OFFICIAL, status);
    }

    /**
     * Factory method for CUSTOM crops.
     * Rules:
     * - categoryId is required.
     * - farmerId is required and cannot be null.
     * - cropType must be CUSTOM.
     */
    public static Crop custom(UUID categoryId, UUID farmerId, String name, CropStatus status) {
        if (categoryId == null) {
            throw new IllegalArgumentException("categoryId is required for CUSTOM crop");
        }
        if (farmerId == null) {
            throw new IllegalArgumentException("farmerId is required for CUSTOM crop and cannot be null");
        }
        return new Crop(categoryId, farmerId, name, CropType.CUSTOM, status);
    }

    /**
     * Get the human-readable ownership status.
     */
    public String getOwnershipStatus() {
        if (cropType == CropType.OFFICIAL) {
            return "OFFICIAL (farmerId is null)";
        } else {
            return "CUSTOM (farmerId: " + farmerId + ")";
        }
    }

    /**
     * Get the crop ID.
     */
    public UUID getId() {
        return id;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public CropStatus getStatus() {
        return status;
    }
}