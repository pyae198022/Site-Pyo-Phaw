-- V15__weather_records.sql
-- Weather snapshot records for ML prediction inputs and forecast data

CREATE TABLE IF NOT EXISTS weather_records (
    id              UUID           NOT NULL,
    farm_id         UUID           NULL,
    region_id       UUID           NULL,
    location_method VARCHAR(20)    NOT NULL,
    latitude        DOUBLE PRECISION NULL,
    longitude       DOUBLE PRECISION NULL,
    temperature     NUMERIC(5,2)   NOT NULL,
    temperature_min NUMERIC(5,2) NULL,
    temperature_max NUMERIC(5,2) NULL,
    relative_humidity NUMERIC(5,2) NULL,
    precipitation   NUMERIC(7,2)   NULL,
    rain            NUMERIC(7,2)   NULL,
    wind_speed      NUMERIC(5,2)   NULL,
    weather_code    INTEGER        NULL,
    timezone        VARCHAR(50)    NULL,
    data_granularity VARCHAR(20)   NOT NULL,
    source          VARCHAR(20)    NOT NULL,
    classification  VARCHAR(30)    NOT NULL,
    snapshot_json   JSONB          NOT NULL,
    valid_time      TIMESTAMPTZ    NOT NULL,
    fetched_at      TIMESTAMPTZ    NULL,
    forecast_issue_time TIMESTAMPTZ NULL,
    observation_time TIMESTAMPTZ NULL,
    valid_from      TIMESTAMPTZ    NULL,
    valid_to        TIMESTAMPTZ    NULL,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT pk_weather_records PRIMARY KEY (id),

    CONSTRAINT fk_weather_records_farm_id
        FOREIGN KEY (farm_id) REFERENCES farms (id) ON DELETE SET NULL,

    CONSTRAINT fk_weather_records_region_id
        FOREIGN KEY (region_id) REFERENCES regions (id) ON DELETE SET NULL,

    CONSTRAINT chk_weather_location_method
        CHECK (location_method IN ('FARM_GPS', 'MANUAL', 'TOWNSHIP_CENTROID', 'UNKNOWN')),

    CONSTRAINT chk_weather_gps_pair
        CHECK ((latitude IS NULL AND longitude IS NULL) OR
               (latitude IS NOT NULL AND longitude IS NOT NULL)),

    CONSTRAINT chk_weather_gps_range
        CHECK ((latitude IS NULL AND longitude IS NULL) OR
               (latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180)),

    CONSTRAINT chk_weather_data_granularity
        CHECK (data_granularity IN ('HOURLY', 'DAILY', 'MONTHLY')),

    CONSTRAINT chk_weather_source
        CHECK (source IN ('OPEN_METEO', 'MANUAL')),

    CONSTRAINT chk_weather_classification_source
        CHECK (
            NOT (
                (classification = 'MANUAL_OBSERVATION' AND source = 'OPEN_METEO')
                OR
                (classification = 'HISTORICAL_MODEL' AND source = 'MANUAL')
                OR
                (classification = 'FORECAST' AND source = 'MANUAL')
            )
        ),

    CONSTRAINT chk_weather_fetched_at_forecast
        CHECK (
            (classification = 'CURRENT_ESTIMATE' AND source = 'OPEN_METEO' AND fetched_at IS NOT NULL)
            OR
            (classification = 'FORECAST' AND source = 'OPEN_METEO' AND fetched_at IS NOT NULL)
            OR
            (classification IN ('MANUAL_OBSERVATION', 'HISTORICAL_MODEL') AND fetched_at IS NULL)
        ),

    CONSTRAINT chk_weather_obs_timestamp
        CHECK (
            (classification = 'MANUAL_OBSERVATION' AND observation_time IS NOT NULL)
            OR
            (classification != 'MANUAL_OBSERVATION' AND observation_time IS NULL)
        ),

    CONSTRAINT chk_weather_forecast_issue
        CHECK (
            (classification = 'FORECAST' AND forecast_issue_time IS NOT NULL)
            OR
            (classification != 'FORECAST' AND forecast_issue_time IS NULL)
        ),

    CONSTRAINT chk_weather_current_estimate
        CHECK (classification != 'CURRENT_ESTIMATE' OR valid_time IS NOT NULL),

    CONSTRAINT chk_weather_historical_dates
        CHECK (
            (classification = 'HISTORICAL_MODEL' AND valid_from IS NOT NULL AND valid_to IS NOT NULL AND valid_from < valid_to)
            OR
            (classification != 'HISTORICAL_MODEL' AND valid_from IS NULL AND valid_to IS NULL)
        ),

    CONSTRAINT chk_weather_relative_humidity
        CHECK (relative_humidity IS NULL OR (relative_humidity BETWEEN 0 AND 100)),

    CONSTRAINT chk_weather_precipitation_non_negative
        CHECK (precipitation IS NULL OR precipitation >= 0),

    CONSTRAINT chk_weather_rain_non_negative
        CHECK (rain IS NULL OR rain >= 0),

    CONSTRAINT chk_weather_wind_speed_nonnegative
        CHECK (wind_speed IS NULL OR wind_speed >= 0),

    CONSTRAINT chk_temp_order
        CHECK (temperature_min IS NULL OR temperature_max IS NULL OR temperature_min <= temperature_max)
);

-- Partial unique indexes (5)

CREATE UNIQUE INDEX idx_weather_manual_obs_farm
ON weather_records (farm_id, valid_time, classification)
WHERE classification = 'MANUAL_OBSERVATION' AND farm_id IS NOT NULL;

CREATE UNIQUE INDEX idx_weather_current_est_farm
ON weather_records (farm_id, fetched_at, classification)
WHERE classification = 'CURRENT_ESTIMATE' AND farm_id IS NOT NULL AND fetched_at IS NOT NULL;

CREATE UNIQUE INDEX idx_weather_manual_current_farm
ON weather_records (farm_id, valid_time, classification)
WHERE classification = 'CURRENT_ESTIMATE' AND farm_id IS NOT NULL AND fetched_at IS NULL;

CREATE UNIQUE INDEX idx_weather_forecast_unique
ON weather_records (farm_id, valid_time, data_granularity, source, fetched_at)
WHERE farm_id IS NOT NULL AND classification = 'FORECAST';

CREATE UNIQUE INDEX idx_weather_historical_unique
ON weather_records (farm_id, valid_time, classification)
WHERE farm_id IS NOT NULL AND classification = 'HISTORICAL_MODEL';

-- Regular indexes (8)

CREATE INDEX IF NOT EXISTS idx_weather_records_farm_id ON weather_records (farm_id);
CREATE INDEX IF NOT EXISTS idx_weather_records_region_id ON weather_records (region_id);
CREATE INDEX IF NOT EXISTS idx_weather_records_location_method ON weather_records (location_method);
CREATE INDEX IF NOT EXISTS idx_weather_records_source ON weather_records (source);
CREATE INDEX IF NOT EXISTS idx_weather_records_data_granularity ON weather_records (data_granularity);
CREATE INDEX IF NOT EXISTS idx_weather_records_valid_time ON weather_records (valid_time);
CREATE INDEX IF NOT EXISTS idx_weather_records_valid_from_to ON weather_records (valid_from, valid_to);
CREATE INDEX IF NOT EXISTS idx_weather_records_gps ON weather_records (latitude, longitude)
    WHERE latitude IS NOT NULL AND longitude IS NOT NULL;
