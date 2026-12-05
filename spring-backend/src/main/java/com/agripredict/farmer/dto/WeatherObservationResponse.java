package com.agripredict.farmer.dto;

import java.util.UUID;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.entity.WeatherDataClassification;
import com.agripredict.farmer.entity.WeatherDataGranularity;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.farmer.entity.WeatherSource;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Response DTO for weather observations and current estimates.
 * Exposes relevant weather information without serializing JPA entities directly.
 * Relationships are resolved inside the service layer to avoid lazy-loading issues.
 */
public record WeatherObservationResponse(

        UUID id,

        /** The farm this record belongs to (owner implied by authenticated caller). */
        UUID farmId,

        /** Region name from the associated township. */
        String region,

        /** Location method used (FARM_GPS, TOWNSHIP_CENTROID, UNKNOWN, MANUAL). */
        WeatherLocation locationMethod,

        /** Latitude in degrees. Nullable; required for FARM_GPS and MANUAL. */
        Double latitude,

        /** Longitude in degrees. Nullable; required for FARM_GPS and MANUAL. */
        Double longitude,

        /** Temperature in Celsius. */
        BigDecimal temperature,

        /** Relative humidity in percent (0-100). */
        BigDecimal relativeHumidity,

        /** Precipitation in millimeters. */
        BigDecimal precipitation,

        /** Rain amount in millimeters. */
        BigDecimal rain,

        /** Wind speed in km/h. */
        BigDecimal windSpeed,

        /** Weather code. */
        Integer weatherCode,

        /** Timezone identifier. */
        String timezone,

        /** Data granularity (HOURLY, DAILY). */
        WeatherDataGranularity dataGranularity,

        /** Data source (OPEN_METEO, MANUAL). */
        WeatherSource source,

        /** Data classification (MANUAL_OBSERVATION, CURRENT_ESTIMATE, FORECAST, HISTORICAL_MODEL). */
        WeatherDataClassification classification,

        /** Valid time for the weather data. */
        Instant validTime,

        /** When the data was fetched from the source. */
        Instant fetchedAt,

        /** When the forecast was issued. */
        Instant forecastIssueTime,

        /** When a manual observation applies. */
        Instant observationTime,

        /** When the data was created. */
        Instant createdAt

) {
    public static WeatherObservationResponse from(WeatherRecord record) {
        return new WeatherObservationResponse(
                record.getId(),
                record.getFarm() != null ? record.getFarm().getId() : null,
                record.getRegion() != null ? record.getRegion().getName() : null,
                record.getLocationMethod(),
                record.getLatitude(),
                record.getLongitude(),
                record.getTemperature(),
                record.getRelativeHumidity(),
                record.getPrecipitation(),
                record.getRain(),
                record.getWindSpeed(),
                record.getWeatherCode(),
                record.getTimezone(),
                record.getDataGranularity(),
                record.getSource(),
                record.getClassification(),
                record.getValidTime(),
                record.getFetchedAt(),
                record.getForecastIssueTime(),
                record.getObservationTime(),
                record.getCreatedAt()
        );
    }
}
