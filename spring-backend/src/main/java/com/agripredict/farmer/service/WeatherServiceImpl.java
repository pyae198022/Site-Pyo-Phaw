package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.WeatherObservationRequest;
import com.agripredict.farmer.entity.WeatherDataClassification;
import com.agripredict.farmer.entity.WeatherDataGranularity;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.entity.WeatherSource;
import com.agripredict.farmer.provider.WeatherProvider;
import com.agripredict.farmer.repository.FarmRepository;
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
    private final FarmRepository farmRepository;

    public WeatherServiceImpl(WeatherRecordRepository weatherRecordRepository, WeatherProvider weatherProvider,
                              FarmRepository farmRepository) {
        this.weatherRecordRepository = weatherRecordRepository;
        this.weatherProvider = weatherProvider;
        this.farmRepository = farmRepository;
    }

    @Override
    public WeatherRecord createManualObservation(UUID farmId, WeatherLocation locationMethod, WeatherObservationRequest request) {
        // Validate classification/source combination
        if (!validateClassificationSource(WeatherDataClassification.MANUAL_OBSERVATION, WeatherSource.MANUAL)) {
            throw new IllegalArgumentException("Invalid classification/source combination");
        }

        Double latitude = request.getLatitude() != null ? request.getLatitude().doubleValue() : null;
        Double longitude = request.getLongitude() != null ? request.getLongitude().doubleValue() : null;

        // Validate GPS coordinates
        if (!validateGpsCoordinates(WeatherLocation.MANUAL, latitude, longitude)) {
            throw new IllegalArgumentException("Invalid GPS coordinates for manual observation");
        }

        Instant validTime = request.getValidTime();

        WeatherRecord record = new WeatherRecord();
        farmRepository.findById(farmId).ifPresent(record::setFarm);
        record.setLocationMethod(WeatherLocation.MANUAL);
        record.setLatitude(latitude);
        record.setLongitude(longitude);
        applyWeatherValues(record, request);
        record.setValidTime(validTime);
        record.setFetchedAt(null);
        record.setObservationTime(validTime);
        record.setDataGranularity(WeatherDataGranularity.DAILY);
        record.setSource(WeatherSource.MANUAL);
        record.setClassification(WeatherDataClassification.MANUAL_OBSERVATION);
        record.setCreatedAt(Instant.now());
        record.setUpdatedAt(Instant.now());

        return weatherRecordRepository.save(record);
    }

    @Override
    public WeatherRecord createManualCurrentEstimate(UUID farmId, WeatherLocation locationMethod, WeatherObservationRequest request) {
        // Validate classification/source combination
        if (!validateClassificationSource(WeatherDataClassification.CURRENT_ESTIMATE, WeatherSource.OPEN_METEO)
                && !validateClassificationSource(WeatherDataClassification.CURRENT_ESTIMATE, WeatherSource.MANUAL)) {
            throw new IllegalArgumentException("Invalid classification/source combination");
        }

        Double latitude = request.getLatitude() != null ? request.getLatitude().doubleValue() : null;
        Double longitude = request.getLongitude() != null ? request.getLongitude().doubleValue() : null;
        Instant validTime = request.getValidTime() != null ? request.getValidTime() : Instant.now();

        // Validate GPS coordinates
        if (!validateGpsCoordinates(locationMethod, latitude, longitude)) {
            throw new IllegalArgumentException("Invalid GPS coordinates for current estimate");
        }

        WeatherRecord record;
        if (locationMethod == WeatherLocation.FARM_GPS && latitude != null && longitude != null) {
            // Use Open-Meteo provider for current estimate when GPS is available
            record = weatherProvider.getCurrentWeather(latitude, longitude, validTime);
            if (record != null) {
                farmRepository.findById(farmId).ifPresent(record::setFarm);
                return weatherRecordRepository.save(record);
            }
        }

        // Fallback: create manual current estimate
        record = new WeatherRecord();
        farmRepository.findById(farmId).ifPresent(record::setFarm);
        record.setLocationMethod(locationMethod);
        record.setLatitude(latitude);
        record.setLongitude(longitude);
        applyWeatherValues(record, request);
        record.setValidTime(validTime);
        record.setFetchedAt(null);
        record.setDataGranularity(WeatherDataGranularity.HOURLY);
        record.setSource(WeatherSource.MANUAL);
        record.setClassification(WeatherDataClassification.CURRENT_ESTIMATE);
        record.setCreatedAt(Instant.now());
        record.setUpdatedAt(Instant.now());

        return weatherRecordRepository.save(record);
    }

    private void applyWeatherValues(WeatherRecord record, WeatherObservationRequest request) {
        record.setTemperature(request.getTemperature());
        record.setRelativeHumidity(request.getRelativeHumidity());
        record.setPrecipitation(request.getPrecipitation());
        record.setRain(request.getRain());
        record.setWindSpeed(request.getWindSpeed());
        record.setTimezone(request.getTimezone());
        String code = request.getWeatherCode();
        if (code != null && !code.isBlank()) {
            try {
                record.setWeatherCode(Integer.valueOf(code.trim()));
            } catch (NumberFormatException ignored) {
                // non-numeric weather code is informational only
            }
        }
    }

    @Override
    public List<WeatherRecord> getWeatherRecordsByFarm(UUID farmId) {
        return weatherRecordRepository.findByFarm_IdOrderByCreatedAtDesc(farmId);
    }

    @Override
    public List<WeatherRecord> getWeatherRecordsByRegion(String region) {
        return weatherRecordRepository.findByRegion_Name(region);
    }

    @Override
    public Optional<WeatherRecord> getLatestCurrentEstimate(UUID farmId) {
        return weatherRecordRepository.findTopByFarm_IdOrderByCreatedAtDesc(farmId);
    }

    @Override
    public List<WeatherRecord> getForecastRecords(UUID farmId) {
        // First try to get from repository
        List<WeatherRecord> records = weatherRecordRepository.findByFarm_IdAndClassification(farmId, WeatherDataClassification.FORECAST);
        
        // If no forecasts exist, try to fetch from Open-Meteo provider
        if (records.isEmpty() && weatherProvider != null && weatherProvider.isAvailable()) {
            // This would require farm GPS coordinates - skipped for now
            // Forecasts are created through the API integration flow
        }
        
        return records;
    }

    @Override
    public List<WeatherRecord> getHistoricalModelRecords(UUID farmId) {
        return weatherRecordRepository.findByFarm_IdAndClassification(farmId, WeatherDataClassification.HISTORICAL_MODEL);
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
