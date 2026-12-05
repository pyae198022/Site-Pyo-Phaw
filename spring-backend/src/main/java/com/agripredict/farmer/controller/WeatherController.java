package com.agripredict.farmer.controller;

import com.agripredict.farmer.dto.WeatherObservationRequest;
import com.agripredict.farmer.dto.WeatherObservationResponse;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.service.WeatherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * Create a manual weather observation.
     * Classification: MANUAL_OBSERVATION + MANUAL
     * fetched_at is set to NULL
     */
    @PostMapping("/observations")
    public ResponseEntity<WeatherObservationResponse> createObservation(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody WeatherObservationRequest request) {

        UUID farmerId = ((com.agripredict.auth.security.CustomUserDetails) principal).getId();

        double latitude = request.getLatitude() != null ? request.getLatitude().doubleValue() : null;
        double longitude = request.getLongitude() != null ? request.getLongitude().doubleValue() : null;
        WeatherRecord record = weatherService.createManualObservation(
                farmerId,
                WeatherLocation.FARM_GPS,
                latitude,
                longitude,
                request.getValidTime());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(WeatherObservationResponse.from(record));
    }

    /**
     * Create a manual current estimate.
     * Classification: CURRENT_ESTIMATE + MANUAL
     * fetched_at is set to the current instant
     * OPEN_METEO source is NOT allowed via public endpoint.
     */
    @PostMapping("/current-estimates")
    public ResponseEntity<WeatherObservationResponse> createCurrentEstimate(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody WeatherObservationRequest request) {

        UUID farmerId = ((com.agripredict.auth.security.CustomUserDetails) principal).getId();

        double latitude = request.getLatitude() != null ? request.getLatitude().doubleValue() : null;
        double longitude = request.getLongitude() != null ? request.getLongitude().doubleValue() : null;
        WeatherRecord record = weatherService.createManualCurrentEstimate(
                farmerId,
                WeatherLocation.FARM_GPS,
                latitude,
                longitude,
                request.getValidTime());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(WeatherObservationResponse.from(record));
    }

    /**
     * Retrieve weather records for the authenticated farmer's farm.
     */
    @GetMapping("/farm")
    public ResponseEntity<List<WeatherObservationResponse>> getByFarm(
            @AuthenticationPrincipal UserDetails principal) {

        UUID farmerId = ((com.agripredict.auth.security.CustomUserDetails) principal).getId();

        List<WeatherRecord> records = weatherService.getWeatherRecordsByFarm(farmerId);

        return ResponseEntity.ok(
                records.stream()
                        .map(WeatherObservationResponse::from)
                        .toList()
        );
    }

    /**
     * Retrieve weather records for a region.
     * Only records belonging to the authenticated farmer's farms are exposed.
     */
    @GetMapping("/region")
    public ResponseEntity<List<WeatherObservationResponse>> getByRegion(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam String region) {

        UUID farmerId = ((com.agripredict.auth.security.CustomUserDetails) principal).getId();

        List<WeatherRecord> records = weatherService.getWeatherRecordsByRegion(region);

        // Filter to only show records from the farmer's farms
        return ResponseEntity.ok(
                records.stream()
                        .filter(r -> farmerId.equals(r.getFarm().getId()))
                        .map(WeatherObservationResponse::from)
                        .toList()
        );
    }

    /**
     * Retrieve the latest current estimate for the authenticated farmer's farm.
     */
    @GetMapping("/farm/latest-current-estimate")
    public ResponseEntity<WeatherObservationResponse> getLatestCurrentEstimate(
            @AuthenticationPrincipal UserDetails principal) {

        UUID farmerId = ((com.agripredict.auth.security.CustomUserDetails) principal).getId();

        Optional<WeatherRecord> record = weatherService.getLatestCurrentEstimate(farmerId);

        return record.map(value -> ResponseEntity.ok(
                WeatherObservationResponse.from(value)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Retrieve forecast records for the authenticated farmer's farm.
     */
    @GetMapping("/forecasts")
    public ResponseEntity<List<WeatherObservationResponse>> getForecasts(
            @AuthenticationPrincipal UserDetails principal) {

        UUID farmerId = ((com.agripredict.auth.security.CustomUserDetails) principal).getId();

        List<WeatherRecord> records = weatherService.getForecastRecords(farmerId);

        return ResponseEntity.ok(
                records.stream()
                        .map(WeatherObservationResponse::from)
                        .toList()
        );
    }

    /**
     * Retrieve historical model records for the authenticated farmer's farm.
     */
    @GetMapping("/historical")
    public ResponseEntity<List<WeatherObservationResponse>> getHistoricalRecords(
            @AuthenticationPrincipal UserDetails principal) {

        UUID farmerId = ((com.agripredict.auth.security.CustomUserDetails) principal).getId();

        List<WeatherRecord> records = weatherService.getHistoricalModelRecords(farmerId);

        return ResponseEntity.ok(
                records.stream()
                        .map(WeatherObservationResponse::from)
                        .toList()
        );
    }
}
