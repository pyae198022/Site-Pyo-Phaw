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

    List<WeatherRecord> findByFarm_IdOrderByCreatedAtDesc(UUID farmId);

    List<WeatherRecord> findByRegion_Name(String region);

    List<WeatherRecord> findByLocationMethod(WeatherLocation locationMethod);

    List<WeatherRecord> findBySourceAndDataGranularityOrderByCreatedAtDesc(
            WeatherSource source, WeatherDataGranularity granularity);

    Optional<WeatherRecord> findTopByFarm_IdOrderByCreatedAtDesc(UUID farmId);

    List<WeatherRecord> findByFarm_IdAndLocationMethod(
            UUID farmId, WeatherLocation locationMethod);

    List<WeatherRecord> findByRegion_NameAndLocationMethod(
            String region, WeatherLocation locationMethod);

    List<WeatherRecord> findByFarm_IdAndClassification(
            UUID farmId, WeatherDataClassification classification);
}
