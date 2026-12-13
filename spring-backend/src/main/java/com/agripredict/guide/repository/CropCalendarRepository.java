package com.agripredict.guide.repository;

import com.agripredict.guide.entity.CropCalendar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CropCalendarRepository extends JpaRepository<CropCalendar, UUID> {

    List<CropCalendar> findByCropGuideIdOrderByStartMonthAscEndMonthAsc(UUID cropGuideId);
}
