package com.agripredict.guide.repository;

import com.agripredict.guide.entity.GuideMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GuideMediaRepository extends JpaRepository<GuideMedia, UUID> {

    List<GuideMedia> findByCropGuideIdOrderByDisplayOrderAscIdAsc(UUID cropGuideId);
}
