package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.CropVariety;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CropVarietyRepository extends JpaRepository<CropVariety, UUID> {

    List<CropVariety> findAllByCropIdOrderByName(UUID cropId);

    List<CropVariety> findAllByCropIdAndStatusOrderByName(UUID cropId, String status);

    boolean existsByCropIdAndNameIgnoreCase(UUID cropId, String name);

    @Query("SELECT COUNT(v) > 0 FROM CropVariety v WHERE v.cropId = :cropId AND LOWER(v.name) = LOWER(:name) AND v.id != :id")
    boolean existsByCropIdAndNameIgnoreCaseAndIdNot(UUID cropId, String name, UUID id);

    @Query(value = "SELECT COUNT(fc) > 0 FROM farm_crops fc WHERE fc.crop_variety_id = :varietyId AND fc.crop_id = :cropId", nativeQuery = true)
    boolean existsByFarmCropVarietyIdAndCropId(UUID varietyId, UUID cropId);

    Optional<CropVariety> findById(UUID id);

    List<CropVariety> findAllByStatusOrderByName(String status);
}