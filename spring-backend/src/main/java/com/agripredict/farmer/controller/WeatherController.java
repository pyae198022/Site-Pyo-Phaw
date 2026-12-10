package com.agripredict.farmer.controller;

import com.agripredict.auth.security.CustomUserDetails;
import com.agripredict.farmer.dto.WeatherObservationRequest;
import com.agripredict.farmer.dto.WeatherObservationResponse;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.WeatherLocation;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.service.WeatherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/weather")
public class WeatherController {

    private final WeatherService weatherService;
    private final FarmRepository farmRepository;

    public WeatherController(WeatherService weatherService, FarmRepository farmRepository) {
        this.weatherService = weatherService;
        this.farmRepository = farmRepository;
    }

    private UUID getFarmerProfileId(CustomUserDetails principal) {
        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Farmer profile not found for authenticated user");
        }
        return farmerProfileId;
    }

    private List<UUID> getFarmerFarmIds(CustomUserDetails principal) {
        UUID farmerProfileId = getFarmerProfileId(principal);
        List<Farm> farms = farmRepository.findByFarmerId(farmerProfileId);
        if (farms.isEmpty()) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "No farms found for authenticated farmer");
        }
        return farms.stream().map(Farm::getId).collect(Collectors.toList());
    }

    private UUID getPrimaryFarmId(CustomUserDetails principal) {
        return getFarmerFarmIds(principal).get(0);
    }

    /**
     * Create a manual weather observation.
     * Classification: MANUAL_OBSERVATION + MANUAL
     * fetched_at is set to NULL
     */
    @PostMapping("/observations")
    public ResponseEntity<WeatherObservationResponse> createObservation(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody WeatherObservationRequest request) {

        UUID farmId = getPrimaryFarmId(principal);

        WeatherRecord record = weatherService.createManualObservation(
                farmId,
                WeatherLocation.FARM_GPS,
                request);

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
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody WeatherObservationRequest request) {

        UUID farmId = getPrimaryFarmId(principal);

        WeatherRecord record = weatherService.createManualCurrentEstimate(
                farmId,
                WeatherLocation.FARM_GPS,
                request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(WeatherObservationResponse.from(record));
    }

    /**
     * Retrieve weather records for the authenticated farmer's farm.
     */
    @GetMapping("/farm")
    public ResponseEntity<List<WeatherObservationResponse>> getByFarm(
            @AuthenticationPrincipal CustomUserDetails principal) {

        List<UUID> farmIds = getFarmerFarmIds(principal);

        List<WeatherRecord> records = farmIds.stream()
                .flatMap(farmId -> weatherService.getWeatherRecordsByFarm(farmId).stream())
                .collect(Collectors.toList());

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
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam String region) {

        List<UUID> farmIds = getFarmerFarmIds(principal);

        List<WeatherRecord> records = weatherService.getWeatherRecordsByRegion(region);

        // Filter to only show records from the farmer's farms
        return ResponseEntity.ok(
                records.stream()
                        .filter(r -> farmIds.contains(r.getFarm().getId()))
                        .map(WeatherObservationResponse::from)
                        .toList()
        );
    }

    /**
     * Retrieve the latest current estimate for the authenticated farmer's farm.
     */
    @GetMapping("/farm/latest-current-estimate")
    public ResponseEntity<WeatherObservationResponse> getLatestCurrentEstimate(
            @AuthenticationPrincipal CustomUserDetails principal) {

        UUID farmId = getPrimaryFarmId(principal);

        Optional<WeatherRecord> record = weatherService.getLatestCurrentEstimate(farmId);

        return record.map(value -> ResponseEntity.ok(
                WeatherObservationResponse.from(value)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Retrieve forecast records for the authenticated farmer's farm.
     */
    @GetMapping("/forecasts")
    public ResponseEntity<List<WeatherObservationResponse>> getForecasts(
            @AuthenticationPrincipal CustomUserDetails principal) {

        List<UUID> farmIds = getFarmerFarmIds(principal);

        List<WeatherRecord> records = farmIds.stream()
                .flatMap(farmId -> weatherService.getForecastRecords(farmId).stream())
                .collect(Collectors.toList());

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
            @AuthenticationPrincipal CustomUserDetails principal) {

        List<UUID> farmIds = getFarmerFarmIds(principal);

        List<WeatherRecord> records = farmIds.stream()
                .flatMap(farmId -> weatherService.getHistoricalModelRecords(farmId).stream())
                .collect(Collectors.toList());

        return ResponseEntity.ok(
                records.stream()
                        .map(WeatherObservationResponse::from)
                        .toList()
        );
    }
}
