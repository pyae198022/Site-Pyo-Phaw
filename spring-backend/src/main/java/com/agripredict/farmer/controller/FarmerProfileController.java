package com.agripredict.farmer.controller;

import com.agripredict.auth.security.CustomUserDetails;
import com.agripredict.farmer.dto.FarmerProfileRequest;
import com.agripredict.farmer.dto.FarmerProfileResponse;
import com.agripredict.farmer.service.FarmerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Farmer profile endpoints. Access is restricted to the FARMER role in
 * {@code SecurityConfig}; the owner is always the authenticated principal.
 */
@RestController
@RequestMapping("/api/v1/farmer/profile")
public class FarmerProfileController {

    private final FarmerProfileService farmerProfileService;

    public FarmerProfileController(FarmerProfileService farmerProfileService) {
        this.farmerProfileService = farmerProfileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FarmerProfileResponse create(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody FarmerProfileRequest request) {
        return farmerProfileService.create(principal.getId(), request);
    }

    @GetMapping
    public FarmerProfileResponse get(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return farmerProfileService.get(principal.getId());
    }

    @PutMapping
    public FarmerProfileResponse update(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody FarmerProfileRequest request) {
        return farmerProfileService.update(principal.getId(), request);
    }
}
