package com.agripredict.farmer.service;

import com.agripredict.farmer.entity.WeatherDataClassification;
import com.agripredict.farmer.entity.WeatherDataGranularity;
import com.agripredict.farmer.dto.WeatherObservationRequest;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.entity.WeatherSource;
import com.agripredict.farmer.repository.WeatherRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WeatherService {

    /**
     * Create a manual weather observation.
     * Only MANUAL_OBSERVATION + MANUAL classification/source combination is valid.
     * fetched_at is set to NULL for manual records.
     */
    WeatherRecord createManualObservation(UUID farmId, WeatherLocation locationMethod, WeatherObservationRequest request);

    /**
     * Create a manual current estimate.
     * Only CURRENT_ESTIMATE + OPEN_METEO or CURRENT_ESTIMATE + MANUAL are valid.
     * fetched_at is set to the current instant for API-retrieved estimates.
     */
    WeatherRecord createManualCurrentEstimate(UUID farmId, WeatherLocation locationMethod, WeatherObservationRequest request);

    /**
     * Retrieve weather records for a farm, ordered by creation date descending.
     */
    List<WeatherRecord> getWeatherRecordsByFarm(UUID farmId);

    /**
     * Retrieve weather records for a region.
     */
    List<WeatherRecord> getWeatherRecordsByRegion(String region);

    /**
     * Retrieve the latest current estimate for a farm.
     */
    Optional<WeatherRecord> getLatestCurrentEstimate(UUID farmId);

    /**
     * Retrieve forecast records for a farm.
     * Multiple forecast runs for the same valid_time are preserved.
     */
    List<WeatherRecord> getForecastRecords(UUID farmId);

    /**
     * Retrieve historical model records for a farm.
     */
    List<WeatherRecord> getHistoricalModelRecords(UUID farmId);

    /**
     * Validate classification/source combination.
     */
    boolean validateClassificationSource(WeatherDataClassification classification, WeatherSource source);

    /**
     * Validate GPS coordinates based on location method.
     */
    boolean validateGpsCoordinates(WeatherLocation locationMethod, Double latitude, Double longitude);

    /**
     * Validate farm and region consistency.
     */
    boolean validateFarmRegionConsistency(UUID farmId, String regionName);
}
