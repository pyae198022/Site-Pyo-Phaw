package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.WeatherDataClassification;
import com.agripredict.farmer.entity.WeatherDataGranularity;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.entity.WeatherSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WeatherRecordRepository extends JpaRepository<WeatherRecord, UUID> {

    List<WeatherRecord> findByFarmIdOrderByCreatedAtDesc(UUID farmId);

    List<WeatherRecord> findByRegion(String region);

    List<WeatherRecord> findByLocationMethod(WeatherLocation locationMethod);

    List<WeatherRecord> findBySourceAndDataGranularityOrderByCreatedAtDesc(
            WeatherSource source, WeatherDataGranularity granularity);

    Optional<WeatherRecord> findTopByFarmIdOrderByCreatedAtDesc(UUID farmId);

    List<WeatherRecord> findByFarmIdAndLocationMethod(
            UUID farmId, WeatherLocation locationMethod);

    List<WeatherRecord> findByRegionAndLocationMethod(
            String region, WeatherLocation locationMethod);

    List<WeatherRecord> findByFarmIdAndClassification(
            UUID farmId, WeatherDataClassification classification);
}
