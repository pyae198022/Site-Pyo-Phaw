package com.agripredict.farmer.controller;

import com.agripredict.auth.security.CustomUserDetails;
import com.agripredict.farmer.dto.*;
import com.agripredict.farmer.service.MlPredictionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ml-predictions")
public class MlPredictionController {

    private final MlPredictionService mlPredictionService;

    public MlPredictionController(MlPredictionService mlPredictionService) {
        this.mlPredictionService = mlPredictionService;
    }

    /**
     * Predict crop type from input features.
     * Only the authenticated farmer can access prediction features.
     * Farmer ID from request body is ignored; ownership determined by authenticated principal.
     */
    @PostMapping("/crop-type")
    public ResponseEntity<CropTypePredictionResponse> predictCropType(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CropTypePredictionRequest request) {

        UUID farmerId = principal.getId();

        CropTypePredictionResponse response = mlPredictionService.predictCropType(farmerId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Predict yield level (Low/High) from input features.
     * Only the authenticated farmer can access prediction features.
     */
    @PostMapping("/yield-level")
    public ResponseEntity<YieldLevelPredictionResponse> predictYieldLevel(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody YieldLevelPredictionRequest request) {

        UUID farmerId = principal.getId();

        YieldLevelPredictionResponse response = mlPredictionService.predictYieldLevel(farmerId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Predict crop yield (regression) from input features.
     * Only the authenticated farmer can access prediction features.
     */
    @PostMapping("/crop-yield")
    public ResponseEntity<CropYieldPredictionResponse> predictCropYield(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CropYieldPredictionRequest request) {

        UUID farmerId = principal.getId();

        CropYieldPredictionResponse response = mlPredictionService.predictCropYield(farmerId, request);

        return ResponseEntity.ok(response);
    }
}
