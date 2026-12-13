package com.agripredict.guide.repository;

import com.agripredict.guide.entity.PestDiseaseGuide;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PestDiseaseGuideRepository extends JpaRepository<PestDiseaseGuide, UUID> {

    List<PestDiseaseGuide> findByCropGuideIdOrderBySeverityLevelDescNameAsc(UUID cropGuideId);
}
