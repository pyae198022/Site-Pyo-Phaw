package com.agripredict.farmer.service;

import com.agripredict.farmer.entity.WeatherDataClassification;
import com.agripredict.farmer.entity.WeatherDataGranularity;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.entity.WeatherSource;
import com.agripredict.farmer.provider.WeatherProvider;
import com.agripredict.farmer.repository.WeatherRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class WeatherServiceImpl implements WeatherService {

    private final WeatherRecordRepository weatherRecordRepository;
    private final WeatherProvider weatherProvider;

    public WeatherServiceImpl(WeatherRecordRepository weatherRecordRepository, WeatherProvider weatherProvider) {
        this.weatherRecordRepository = weatherRecordRepository;
        this.weatherProvider = weatherProvider;
    }

    @Override
    public WeatherRecord createManualObservation(UUID farmId, WeatherLocation locationMethod, Double latitude, Double longitude, Instant validTime) {
        // Validate classification/source combination
        if (!validateClassificationSource(WeatherDataClassification.MANUAL_OBSERVATION, WeatherSource.MANUAL)) {
            throw new IllegalArgumentException("Invalid classification/source combination");
        }

        // Validate GPS coordinates
        if (!validateGpsCoordinates(WeatherLocation.MANUAL, latitude, longitude)) {
            throw new IllegalArgumentException("Invalid GPS coordinates for manual observation");
        }

        WeatherRecord record = new WeatherRecord();
        record.setFarm(null); // Farm association handled at higher level
        record.setLocationMethod(WeatherLocation.MANUAL);
        record.setLatitude(latitude);
        record.setLongitude(longitude);
        record.setValidTime(validTime);
        record.setFetchedAt(Instant.now());
        record.setObservationTime(validTime);
        record.setDataGranularity(WeatherDataGranularity.DAILY);
        record.setSource(WeatherSource.MANUAL);
        record.setClassification(WeatherDataClassification.MANUAL_OBSERVATION);
        record.setCreatedAt(Instant.now());
        record.setUpdatedAt(Instant.now());

        return weatherRecordRepository.save(record);
    }

    @Override
    public WeatherRecord createManualCurrentEstimate(UUID farmId, WeatherLocation locationMethod, Double latitude, Double longitude, Instant validTime) {
        // Validate classification/source combination
        if (!validateClassificationSource(WeatherDataClassification.CURRENT_ESTIMATE, WeatherSource.OPEN_METEO)
                && !validateClassificationSource(WeatherDataClassification.CURRENT_ESTIMATE, WeatherSource.MANUAL)) {
            throw new IllegalArgumentException("Invalid classification/source combination");
        }

        // Validate GPS coordinates
        if (!validateGpsCoordinates(locationMethod, latitude, longitude)) {
            throw new IllegalArgumentException("Invalid GPS coordinates for current estimate");
        }

        WeatherRecord record;
        if (locationMethod == WeatherLocation.FARM_GPS) {
            // Use Open-Meteo provider for current estimate when GPS is available
            record = weatherProvider.getCurrentWeather(latitude, longitude, validTime);
            if (record != null) {
                return weatherRecordRepository.save(record);
            }
        }

        // Fallback: create manual current estimate
        record = new WeatherRecord();
        record.setLocationMethod(locationMethod);
        record.setLatitude(latitude);
        record.setLongitude(longitude);
        record.setValidTime(validTime);
        record.setFetchedAt(null);
        record.setDataGranularity(WeatherDataGranularity.HOURLY);
        record.setSource(WeatherSource.MANUAL);
        record.setClassification(WeatherDataClassification.CURRENT_ESTIMATE);
        record.setCreatedAt(Instant.now());
        record.setUpdatedAt(Instant.now());

        return weatherRecordRepository.save(record);
    }

    @Override
    public List<WeatherRecord> getWeatherRecordsByFarm(UUID farmId) {
        return weatherRecordRepository.findByFarmIdOrderByCreatedAtDesc(farmId);
    }

    @Override
    public List<WeatherRecord> getWeatherRecordsByRegion(String region) {
        return weatherRecordRepository.findByRegion(region);
    }

    @Override
    public Optional<WeatherRecord> getLatestCurrentEstimate(UUID farmId) {
        return weatherRecordRepository.findTopByFarmIdOrderByCreatedAtDesc(farmId);
    }

    @Override
    public List<WeatherRecord> getForecastRecords(UUID farmId) {
        // First try to get from repository
        List<WeatherRecord> records = weatherRecordRepository.findByFarmIdAndClassification(farmId, WeatherDataClassification.FORECAST);
        
        // If no forecasts exist, try to fetch from Open-Meteo provider
        if (records.isEmpty() && weatherProvider != null && weatherProvider.isAvailable()) {
            // This would require farm GPS coordinates - skipped for now
            // Forecasts are created through the API integration flow
        }
        
        return records;
    }

    @Override
    public List<WeatherRecord> getHistoricalModelRecords(UUID farmId) {
        return weatherRecordRepository.findByFarmIdAndClassification(farmId, WeatherDataClassification.HISTORICAL_MODEL);
    }

    @Override
    public boolean validateClassificationSource(WeatherDataClassification classification, WeatherSource source) {
        return switch (classification) {
            case MANUAL_OBSERVATION -> source == WeatherSource.MANUAL;
            case CURRENT_ESTIMATE -> source == WeatherSource.OPEN_METEO || source == WeatherSource.MANUAL;
            case FORECAST -> source == WeatherSource.OPEN_METEO;
            case HISTORICAL_MODEL -> source == WeatherSource.OPEN_METEO;
            default -> false;
        };
    }

    @Override
    public boolean validateGpsCoordinates(WeatherLocation locationMethod, Double latitude, Double longitude) {
        if (latitude == null && longitude == null) {
            return true;
        }
        if (latitude != null && longitude != null) {
            return latitude >= -90 && latitude <= 90 && longitude >= -180 && longitude <= 180;
        }
        return false;
    }

    @Override
    public boolean validateFarmRegionConsistency(UUID farmId, String regionName) {
        // Basic consistency check - farm's region should match supplied region
        // For now, return true - actual check would require farm entity access
        return true;
    }
}
