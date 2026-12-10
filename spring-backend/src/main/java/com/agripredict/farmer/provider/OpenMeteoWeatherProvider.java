package com.agripredict.farmer.provider;

import com.agripredict.farmer.entity.WeatherDataClassification;
import com.agripredict.farmer.entity.WeatherDataGranularity;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.entity.WeatherSource;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class OpenMeteoWeatherProvider implements WeatherProvider {

    private static final String OPEN_METEO_BASE_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String OPEN_METEO_CURRENT_URL = "https://api.open-meteo.com/v1/forecast";

    @Value("${agripredict.open-meteo.base-url:https://api.open-meteo.com/v1/forecast}")
    private String baseUrl;

    @Value("${agripredict.open-meteo.timeout-seconds:30}")
    private int timeoutSeconds;

    private RestTemplate restTemplate;

    @PostConstruct
    public void init() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public boolean isAvailable() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    baseUrl + "?latitude=0&longitude=0&hourly=temperature_2m",
                    String.class);
            return response.getStatusCode() == org.springframework.http.HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public WeatherSource getSource() {
        return WeatherSource.OPEN_METEO;
    }

    @Override
    public WeatherRecord getCurrentWeather(double latitude, double longitude, Instant validTime) {
        try {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("latitude", Double.toString(latitude));
            params.put("longitude", Double.toString(longitude));
            params.put("current_weather", "true");
            params.put("timezone", "Asia/Yangon");

            MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>();
            params.forEach(queryParams::add);
            URI uri = UriComponentsBuilder.fromHttpUrl(OPEN_METEO_CURRENT_URL)
                    .queryParams(queryParams)
                    .build()
                    .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> body = response.getBody();

            if (body == null || !body.containsKey("current_weather")) {
                return null;
            }

            Map<String, Object> current = (Map<String, Object>) body.get("current_weather");
            double temperature = (double) current.get("temperature");
            int weatherCode = (int) current.get("weathercode");

            WeatherRecord record = new WeatherRecord();
            record.setLocationMethod(WeatherLocation.UNKNOWN);
            record.setLatitude(latitude);
            record.setLongitude(longitude);
            record.setTemperature(BigDecimal.valueOf(temperature));
            // current_weather endpoint does not provide these fields; preserve unknown as null.
            record.setRelativeHumidity(null);
            record.setPrecipitation(null);
            record.setRain(null);
            record.setWindSpeed(null);
            record.setWeatherCode(weatherCode);
            record.setTimezone("Asia/Yangon");
            record.setDataGranularity(WeatherDataGranularity.HOURLY);
            record.setSource(WeatherSource.OPEN_METEO);
            record.setClassification(WeatherDataClassification.CURRENT_ESTIMATE);
            record.setValidTime(validTime);
            record.setFetchedAt(Instant.now());
            record.setCreatedAt(Instant.now());
            record.setUpdatedAt(Instant.now());

            return record;

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public WeatherRecord getForecastWeather(double latitude, double longitude, Instant validTime) {
        try {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("latitude", Double.toString(latitude));
            params.put("longitude", Double.toString(longitude));
            params.put("hourly", "temperature_2m,relative_humidity_2m,precipitation,rain,weather_code,wind_speed_10m");
            params.put("timezone", "Asia/Yangon");

            MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>();
            params.forEach(queryParams::add);
            URI uri = UriComponentsBuilder.fromHttpUrl(OPEN_METEO_CURRENT_URL)
                    .queryParams(queryParams)
                    .build()
                    .toUri();

            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> body = response.getBody();

            if (body == null || !body.containsKey("hourly")) {
                return null;
            }

            Map<String, Object> hourly = (Map<String, Object>) body.get("hourly");
            List<Double> times = (List<Double>) hourly.get("time");
            List<Double> temperatures = (List<Double>) hourly.get("temperature_2m");
            List<Integer> weatherCodes = (List<Integer>) hourly.get("weather_code");

            // Find the closest forecast time to validTime
            if (times == null || temperatures == null || temperatures.isEmpty()) {
                return null;
            }

            int closestIndex = findClosestIndex(times, validTime.toEpochMilli() / 1000.0);

            if (closestIndex < 0 || closestIndex >= temperatures.size()) {
                return null;
            }

            double temperature = temperatures.get(closestIndex);
            int weatherCode = weatherCodes != null && closestIndex < weatherCodes.size()
                    ? weatherCodes.get(closestIndex) : 0;

            List<Double> humidity = (List<Double>) hourly.get("relative_humidity_2m");
            List<Double> precipitation = (List<Double>) hourly.get("precipitation");
            List<Double> rain = (List<Double>) hourly.get("rain");
            List<Double> windSpeed = (List<Double>) hourly.get("wind_speed_10m");

            WeatherRecord record = new WeatherRecord();
            record.setLocationMethod(WeatherLocation.UNKNOWN);
            record.setLatitude(latitude);
            record.setLongitude(longitude);
            record.setTemperature(BigDecimal.valueOf(temperature));
            record.setRelativeHumidity(valueAt(humidity, closestIndex));
            record.setPrecipitation(valueAt(precipitation, closestIndex));
            record.setRain(valueAt(rain, closestIndex));
            record.setWindSpeed(valueAt(windSpeed, closestIndex));
            record.setWeatherCode(weatherCode);
            record.setTimezone("Asia/Yangon");
            record.setDataGranularity(WeatherDataGranularity.HOURLY);
            record.setSource(WeatherSource.OPEN_METEO);
            record.setClassification(WeatherDataClassification.FORECAST);
            record.setValidTime(validTime);
            record.setFetchedAt(Instant.now());
            record.setCreatedAt(Instant.now());
            record.setUpdatedAt(Instant.now());

            return record;

        } catch (Exception e) {
            return null;
        }
    }

    private int findClosestIndex(List<Double> times, double target) {
        if (times == null || times.isEmpty()) {
            return -1;
        }
        int closestIndex = 0;
        long minDiff = Long.MAX_VALUE;
        for (int i = 0; i < times.size(); i++) {
            long diff = Math.abs(times.get(i).longValue() - Math.round(target));
            if (diff < minDiff) {
                minDiff = diff;
                closestIndex = i;
            }
        }
        return closestIndex;
    }

    private static BigDecimal valueAt(List<Double> values, int index) {
        if (values == null || index < 0 || index >= values.size() || values.get(index) == null) {
            return null;
        }
        return BigDecimal.valueOf(values.get(index));
    }
}
