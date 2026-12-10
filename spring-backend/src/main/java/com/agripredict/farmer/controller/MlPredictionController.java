package com.agripredict.farmer.controller;

import com.agripredict.auth.security.CustomUserDetails;
import com.agripredict.farmer.dto.*;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.service.*;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/predictions")
public class MlPredictionController {

    private final PredictionOrchestrationService orchestrationService;
    private final MlPredictionService mlService;
    private final FarmRepository farmRepository;
    private final PredictionHistoryService historyService;

    public MlPredictionController(
            PredictionOrchestrationService orchestrationService,
            MlPredictionService mlService,
            FarmRepository farmRepository,
            PredictionHistoryService historyService) {
        this.orchestrationService = orchestrationService;
        this.mlService = mlService;
        this.farmRepository = farmRepository;
        this.historyService = historyService;
    }

    /**
     * Predict crop type for the authenticated farmer's farm.
     * Verifies farm ownership, assembles inputs from verified sources,
     * resolves weather context, and calls the ML adapter.
     * Authenticated farmer only; farmer ID from request body is ignored.
     */
    @PostMapping("/farms/{farmId}/crop-type")
    public ResponseEntity<CropTypePredictionResponse> predictCropType(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID farmId,
            @Valid @RequestBody CropTypePredictionRequest request) {

        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        CropTypePredictionResponse response = orchestrationService.predictCropType(farmerProfileId, farmId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Predict crop yield (regression) for the authenticated farmer's farm.
     * Verifies farm ownership, assembles inputs from verified sources,
     * resolves weather context, and calls the ML adapter.
     * Rejects guarded baseline variant for normal farmer-facing use.
     * Authenticated farmer only; farmer ID from request body is ignored.
     */
    @PostMapping("/farms/{farmId}/crop-yield")
    public ResponseEntity<CropYieldPredictionResponse> predictCropYield(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID farmId,
            @Valid @RequestBody CropYieldPredictionRequest request) {

        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        CropYieldPredictionResponse response = orchestrationService.predictCropYield(farmerProfileId, farmId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Predict yield level (Low/High) for the authenticated farmer's farm.
     * Verifies farm ownership, assembles inputs from verified sources,
     * resolves weather context, and calls the ML adapter.
     * Rejects guarded baseline variant for normal farmer-facing use.
     * Authenticated farmer only; farmer ID from request body is ignored.
     */
    @PostMapping("/farms/{farmId}/yield-level")
    public ResponseEntity<YieldLevelPredictionResponse> predictYieldLevel(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID farmId,
            @Valid @RequestBody YieldLevelPredictionRequest request) {

        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        YieldLevelPredictionResponse response = orchestrationService.predictYieldLevel(farmerProfileId, farmId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Predict crop type from manually entered inputs (no registered farm
     * required). Persists an input snapshot and, on completion, the result
     * snapshot for the authenticated farmer. Farmer ID from the request body
     * is ignored; a farmer profile is required.
     */
    @PostMapping("/crop-type")
    public ResponseEntity<CropTypePredictionResponse> predictCropTypeFarmless(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CropTypePredictionRequest request) {

        UUID farmerProfileId = requireFarmerProfile(principal);
        CropTypePredictionResponse response =
                orchestrationService.predictCropType(farmerProfileId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Predict crop yield (regression) from manually entered inputs (no
     * registered farm required). Persists input and result snapshots.
     */
    @PostMapping("/crop-yield")
    public ResponseEntity<CropYieldPredictionResponse> predictCropYieldFarmless(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CropYieldPredictionRequest request) {

        UUID farmerProfileId = requireFarmerProfile(principal);
        CropYieldPredictionResponse response =
                orchestrationService.predictCropYield(farmerProfileId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Predict yield level (Low/High) from manually entered inputs (no
     * registered farm required). Persists input and result snapshots.
     */
    @PostMapping("/yield-level")
    public ResponseEntity<YieldLevelPredictionResponse> predictYieldLevelFarmless(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody YieldLevelPredictionRequest request) {

        UUID farmerProfileId = requireFarmerProfile(principal);
        YieldLevelPredictionResponse response =
                orchestrationService.predictYieldLevel(farmerProfileId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Paginated prediction history for the authenticated farmer. The farmer
     * identity comes only from the principal; any client-supplied farmer ID
     * is ignored. Sorted by createdAt descending (id descending as tiebreak).
     */
    @GetMapping("/history")
    public ResponseEntity<PredictionHistoryResponse> getHistory(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        UUID farmerProfileId = requireFarmerProfile(principal);
        return ResponseEntity.ok(historyService.getHistory(farmerProfileId, page, size));
    }

    private UUID requireFarmerProfile(CustomUserDetails principal) {
        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        return farmerProfileId;
    }

    /**
     * Check ML service health/availability.
     * Does not require farm ownership verification.
     */
    @GetMapping("/health")
    public ResponseEntity<Boolean> isMlServiceAvailable() {
        boolean available = orchestrationService.isMlServiceAvailable();
        return ResponseEntity.ok(available);
    }

    /**
     * Retrieve the latest CURRENT_ESTIMATE weather record for a farm.
     * Used by the orchestration layer for weather context.
     * Does not require farm ownership verification beyond farm existence.
     */
    @GetMapping("/farms/{farmId}/weather/current-estimate")
    public ResponseEntity<Optional<WeatherRecord>> getCurrentEstimate(
            @PathVariable UUID farmId) {

        Optional<WeatherRecord> estimate = orchestrationService.resolveCurrentEstimate(farmId);
        return ResponseEntity.ok(estimate);
    }

    /**
     * Retrieve the farm's region name from its township relationship.
     * Used by the orchestration layer for input assembly.
     */
    @GetMapping("/farms/{farmId}/region")
    public ResponseEntity<String> getFarmRegion(@PathVariable UUID farmId) {
        String region = orchestrationService.resolveFarmRegion(farmId);
        return ResponseEntity.ok(region);
    }
}
