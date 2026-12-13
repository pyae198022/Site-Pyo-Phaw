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

    List<FarmCrop> findByFarm_IdOrderByCreatedAtDesc(UUID farmId);

    List<FarmCrop> findByFarm_IdAndStatus(UUID farmId, FarmCropStatus status);

    /** All planting-status rows across a set of farms (used by "my crops"). */
    List<FarmCrop> findByFarm_IdInAndStatusIn(
            java.util.Collection<UUID> farmIds,
            java.util.Collection<FarmCropStatus> statuses);

    List<FarmCrop> findByCrop_Id(UUID cropId);

    List<FarmCrop> findByCrop_IdAndStatus(UUID cropId, FarmCropStatus status);

    List<FarmCrop> findByCropVariety_IdAndCrop_Id(UUID cropVarietyId, UUID cropId);

    List<FarmCrop> findByFarm_IdAndCrop_Id(UUID farmId, UUID cropId);

    Optional<FarmCrop> findByFarm_IdAndCrop_IdAndStatus(
            UUID farmId, UUID cropId, FarmCropStatus status);

    boolean existsByFarm_IdAndCrop_Id(UUID farmId, UUID cropId);

    boolean existsByFarm_IdAndCrop_IdAndStatus(
            UUID farmId, UUID cropId, FarmCropStatus status);

    @Query("SELECT COUNT(f) > 0 FROM FarmCrop f WHERE f.farm.id = :farmId AND f.crop.id = :cropId AND f.sownAreaAcres >= :minArea")
    boolean existsByFarmIdAndCropIdAndMinArea(
            UUID farmId, UUID cropId, BigDecimal minArea);
}