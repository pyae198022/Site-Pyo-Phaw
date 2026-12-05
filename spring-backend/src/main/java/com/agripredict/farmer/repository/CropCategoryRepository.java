package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.CropCategory;
import com.agripredict.farmer.entity.CropCategoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CropCategoryRepository extends JpaRepository<CropCategory, UUID> {

    Optional<CropCategory> findByName(String name);

    boolean existsByName(String name);

    List<CropCategory> findAllByStatusOrderByName(CropCategoryStatus status);
}