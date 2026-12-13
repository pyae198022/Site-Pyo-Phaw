package com.agripredict.guide.repository;

import com.agripredict.guide.entity.CropGuideStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CropGuideStageRepository extends JpaRepository<CropGuideStage, UUID> {

    List<CropGuideStage> findByCropGuideIdOrderByStageNumberAsc(UUID cropGuideId);

    boolean existsByCropGuideIdAndStageNumber(UUID cropGuideId, Integer stageNumber);
}
