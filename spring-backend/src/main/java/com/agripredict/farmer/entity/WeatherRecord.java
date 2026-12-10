package com.agripredict.farmer.entity;

import com.agripredict.farmer.entity.WeatherDataGranularity;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.location.entity.Region;
import com.agripredict.farmer.entity.WeatherSource;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "weather_records")
public class WeatherRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "farm_id")
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "region_id")
    private Region region;

    @Enumerated(EnumType.STRING)
    @Column(name = "location_method", nullable = false, length = 20)
    private WeatherLocation locationMethod;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "temperature", precision = 5, scale = 2)
    private BigDecimal temperature;

    @Column(name = "temperature_min", precision = 5, scale = 2)
    private BigDecimal temperatureMin;

    @Column(name = "temperature_max", precision = 5, scale = 2)
    private BigDecimal temperatureMax;

    @Column(name = "relative_humidity", precision = 5, scale = 2)
    private BigDecimal relativeHumidity;

    @Column(name = "precipitation", precision = 7, scale = 2)
    private BigDecimal precipitation;

    @Column(name = "rain", precision = 7, scale = 2)
    private BigDecimal rain;

    @Column(name = "wind_speed", precision = 5, scale = 2)
    private BigDecimal windSpeed;

    @Column(name = "weather_code")
    private Integer weatherCode;

    @Column(name = "timezone", length = 50)
    private String timezone;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_granularity")
    private WeatherDataGranularity dataGranularity;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", length = 20)
    private WeatherSource source;

    @Column(name = "classification", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private WeatherDataClassification classification;

    public void setClassification(WeatherDataClassification classification) {
        this.classification = classification;
    }

    public WeatherDataClassification getClassification() {
        return classification;
    }

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "snapshot_json", columnDefinition = "jsonb")
    private String snapshotJson;

    @PrePersist
    void buildSnapshotOnPersist() {
        if (snapshotJson == null) {
            snapshotJson = "{\"temperature\":" + num(temperature)
                    + ",\"temperatureMin\":" + num(temperatureMin)
                    + ",\"temperatureMax\":" + num(temperatureMax)
                    + ",\"relativeHumidity\":" + num(relativeHumidity)
                    + ",\"precipitation\":" + num(precipitation)
                    + ",\"rain\":" + num(rain)
                    + ",\"windSpeed\":" + num(windSpeed)
                    + ",\"weatherCode\":" + (weatherCode == null ? "null" : weatherCode.toString())
                    + ",\"latitude\":" + (latitude == null ? "null" : latitude.toString())
                    + ",\"longitude\":" + (longitude == null ? "null" : longitude.toString())
                    + ",\"validTime\":" + (validTime == null ? "null" : "\"" + validTime + "\"")
                    + ",\"source\":" + (source == null ? "null" : "\"" + source + "\"")
                    + ",\"classification\":" + (classification == null ? "null" : "\"" + classification + "\"")
                    + "}";
        }
    }

    private static String num(BigDecimal value) {
        return value == null ? "null" : value.toPlainString();
    }

    /** When the weather data applies. */
    @Column(name = "valid_time")
    private Instant validTime;

    /** When external data was retrieved. */
    @Column(name = "fetched_at")
    private Instant fetchedAt;

    /** When the forecast was issued. */
    @Column(name = "forecast_issue_time")
    private Instant forecastIssueTime;

    /** When a manual observation applies. */
    @Column(name = "observation_time")
    private Instant observationTime;

    /** Historical archive period. */
    @Column(name = "valid_from")
    private Instant validFrom;

    @Column(name = "valid_to")
    private Instant validTo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public WeatherRecord() {
    }

    public WeatherRecord(Farm farm, Region region, WeatherLocation locationMethod, Double latitude, Double longitude) {
        this.farm = farm;
        this.region = region;
        this.locationMethod = locationMethod;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Farm getFarm() {
        return farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public WeatherLocation getLocationMethod() {
        return locationMethod;
    }

    public void setLocationMethod(WeatherLocation locationMethod) {
        this.locationMethod = locationMethod;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public BigDecimal getTemperatureMin() {
        return temperatureMin;
    }

    public void setTemperatureMin(BigDecimal temperatureMin) {
        this.temperatureMin = temperatureMin;
    }

    public BigDecimal getTemperatureMax() {
        return temperatureMax;
    }

    public void setTemperatureMax(BigDecimal temperatureMax) {
        this.temperatureMax = temperatureMax;
    }

    public BigDecimal getRelativeHumidity() {
        return relativeHumidity;
    }

    public void setRelativeHumidity(BigDecimal relativeHumidity) {
        this.relativeHumidity = relativeHumidity;
    }

    public BigDecimal getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(BigDecimal precipitation) {
        this.precipitation = precipitation;
    }

    public BigDecimal getRain() {
        return rain;
    }

    public void setRain(BigDecimal rain) {
        this.rain = rain;
    }

    public BigDecimal getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(BigDecimal windSpeed) {
        this.windSpeed = windSpeed;
    }

    public Integer getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(Integer weatherCode) {
        this.weatherCode = weatherCode;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public WeatherDataGranularity getDataGranularity() {
        return dataGranularity;
    }

    public void setDataGranularity(WeatherDataGranularity dataGranularity) {
        this.dataGranularity = dataGranularity;
    }

    public WeatherSource getSource() {
        return source;
    }

    public void setSource(WeatherSource source) {
        this.source = source;
    }

    public String getSnapshotJson() {
        return snapshotJson;
    }

    public void setSnapshotJson(String snapshotJson) {
        this.snapshotJson = snapshotJson;
    }

    public Instant getValidTime() {
        return validTime;
    }

    public void setValidTime(Instant validTime) {
        this.validTime = validTime;
    }

    public Instant getFetchedAt() {
        return fetchedAt;
    }

    public void setFetchedAt(Instant fetchedAt) {
        this.fetchedAt = fetchedAt;
    }

    public Instant getForecastIssueTime() {
        return forecastIssueTime;
    }

    public void setForecastIssueTime(Instant forecastIssueTime) {
        this.forecastIssueTime = forecastIssueTime;
    }

    public Instant getObservationTime() {
        return observationTime;
    }

    public void setObservationTime(Instant observationTime) {
        this.observationTime = observationTime;
    }

    public Instant getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(Instant validFrom) {
        this.validFrom = validFrom;
    }

    public Instant getValidTo() {
        return validTo;
    }

    public void setValidTo(Instant validTo) {
        this.validTo = validTo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}