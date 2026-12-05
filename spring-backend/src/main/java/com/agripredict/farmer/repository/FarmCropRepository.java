package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.FarmCrop;
import com.agripredict.farmer.entity.FarmCropStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FarmCropRepository extends JpaRepository<FarmCrop, UUID> {

    List<FarmCrop> findByFarmIdOrderByCreatedAtDesc(UUID farmId);

    List<FarmCrop> findByFarmIdAndStatus(UUID farmId, FarmCropStatus status);

    List<FarmCrop> findByCropId(UUID cropId);

    List<FarmCrop> findByCropIdAndStatus(UUID cropId, FarmCropStatus status);

    List<FarmCrop> findByCropVarietyIdAndCropId(UUID cropVarietyId, UUID cropId);

    List<FarmCrop> findByFarmIdAndCropId(UUID farmId, UUID cropId);

    Optional<FarmCrop> findByFarmIdAndCropIdAndStatus(
            UUID farmId, UUID cropId, FarmCropStatus status);

    boolean existsByFarmIdAndCropId(UUID farmId, UUID cropId);

    boolean existsByFarmIdAndCropIdAndStatus(
            UUID farmId, UUID cropId, FarmCropStatus status);

    @Query("SELECT COUNT(f) > 0 FROM FarmCrop f WHERE f.farm.id = :farmId AND f.crop.id = :cropId AND f.sownAreaAcres >= :minArea")
    boolean existsByFarmIdAndCropIdAndMinArea(
            UUID farmId, UUID cropId, BigDecimal minArea);
}