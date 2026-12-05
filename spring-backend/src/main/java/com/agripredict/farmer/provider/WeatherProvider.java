package com.agripredict.farmer.provider;

import com.agripredict.farmer.entity.WeatherDataClassification;
import com.agripredict.farmer.entity.WeatherDataGranularity;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.entity.WeatherSource;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface WeatherProvider {

    /**
     * Get current weather data for given coordinates.
     * Returns null if data cannot be retrieved.
     */
    WeatherRecord getCurrentWeather(double latitude, double longitude, Instant validTime);

    /**
     * Get forecast weather data for given coordinates and valid time.
     * Returns null if data cannot be retrieved.
     */
    WeatherRecord getForecastWeather(double latitude, double longitude, Instant validTime);

    /**
     * Check if the provider is available and configured.
     */
    boolean isAvailable();

    /**
     * Get the provider source type.
     */
    WeatherSource getSource();
}
