package com.agripredict.guide.repository;

import com.agripredict.guide.entity.FertilizerGuide;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FertilizerGuideRepository extends JpaRepository<FertilizerGuide, UUID> {

    List<FertilizerGuide> findByCropGuideIdOrderByGrowthStageAscFertilizerNameAsc(UUID cropGuideId);
}
