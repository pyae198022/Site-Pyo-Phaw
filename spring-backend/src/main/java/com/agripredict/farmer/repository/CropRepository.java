package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.entity.CropType;
import com.agripredict.farmer.entity.CropStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CropRepository extends JpaRepository<Crop, UUID> {

    List<Crop> findAllByCropType(CropType cropType);

    List<Crop> findAllByCropTypeAndStatus(CropType cropType, CropStatus status);

    List<Crop> findAllByCategoryId(UUID categoryId);

    List<Crop> findAllByFarmerId(UUID farmerId);

    List<Crop> findAllByStatus(CropStatus status);

    boolean existsByNameIgnoreCaseAndFarmerIdAndCropType(String name, UUID farmerId, CropType cropType);

    boolean existsByNameIgnoreCaseAndCategoryIdAndCropType(String name, UUID categoryId, CropType cropType);

    Optional<Crop> findByNameIgnoreCaseAndCategoryIdAndCropType(String name, UUID categoryId, CropType cropType);
}