package com.agripredict.farmer.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Request DTO for manual weather observations and current estimates.
 * Validation constraints ensure data integrity per classification rules.
 * GPS pair validation: both null or both present.
 */
public class WeatherObservationRequest {

    @NotBlank(message = "Region is required")
    @Size(max = 100, message = "Region must be at most 100 characters")
    private String region;

    @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
    @DecimalMax(value = "90.0", message = "Latitude must be at most 90")
    @Digits(integer = 3, fraction = 7, message = "Latitude must have at most 3 integer and 7 decimal digits")
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
    @DecimalMax(value = "180.0", message = "Longitude must be at most 180")
    @Digits(integer = 3, fraction = 7, message = "Longitude must have at most 3 integer and 7 decimal digits")
    private BigDecimal longitude;

    @NotNull(message = "Temperature is required")
    @Digits(integer = 3, fraction = 2, message = "Temperature must have at most 3 integer and 2 decimal digits")
    private BigDecimal temperature;

    @Digits(integer = 3, fraction = 2, message = "Relative humidity must have at most 3 integer and 2 decimal digits")
    @DecimalMin(value = "0.0", message = "Relative humidity must be at least 0.0")
    @DecimalMax(value = "100.0", message = "Relative humidity must be at most 100.0")
    private BigDecimal relativeHumidity;

    @Digits(integer = 4, fraction = 2, message = "Precipitation must have at most 4 integer and 2 decimal digits")
    @DecimalMin(value = "0.0", message = "Precipitation must be at least 0.0")
    private BigDecimal precipitation;

    @Digits(integer = 4, fraction = 2, message = "Rain must have at most 4 integer and 2 decimal digits")
    @DecimalMin(value = "0.0", message = "Rain must be at least 0.0")
    private BigDecimal rain;

    @Digits(integer = 3, fraction = 2, message = "Wind speed must have at most 3 integer and 2 decimal digits")
    @DecimalMin(value = "0.0", message = "Wind speed must be at least 0.0")
    private BigDecimal windSpeed;

    @Size(max = 10, message = "Weather code must be at most 10 characters")
    private String weatherCode;

    @Size(max = 50, message = "Timezone must be at most 50 characters")
    private String timezone;

    @NotNull(message = "Valid time is required")
    private Instant validTime;

    public boolean isGpsPairValid() {
        return (latitude == null) == (longitude == null);
    }

    // Getters and setters for all fields
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }

    public BigDecimal getRelativeHumidity() { return relativeHumidity; }
    public void setRelativeHumidity(BigDecimal relativeHumidity) { this.relativeHumidity = relativeHumidity; }

    public BigDecimal getPrecipitation() { return precipitation; }
    public void setPrecipitation(BigDecimal precipitation) { this.precipitation = precipitation; }

    public BigDecimal getRain() { return rain; }
    public void setRain(BigDecimal rain) { this.rain = rain; }

    public BigDecimal getWindSpeed() { return windSpeed; }
    public void setWindSpeed(BigDecimal windSpeed) { this.windSpeed = windSpeed; }

    public String getWeatherCode() { return weatherCode; }
    public void setWeatherCode(String weatherCode) { this.weatherCode = weatherCode; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public Instant getValidTime() { return validTime; }
    public void setValidTime(Instant validTime) { this.validTime = validTime; }
}
