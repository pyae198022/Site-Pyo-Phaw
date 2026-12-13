package com.agripredict.guide.repository;

import com.agripredict.guide.entity.GuideSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GuideSourceRepository extends JpaRepository<GuideSource, UUID> {

    List<GuideSource> findByCropGuideIdOrderByCreatedAtAsc(UUID cropGuideId);
}
