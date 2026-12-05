package com.agripredict.farmer.controller;

import com.agripredict.auth.security.CustomUserDetails;
import com.agripredict.farmer.dto.FarmRequest;
import com.agripredict.farmer.dto.FarmResponse;
import com.agripredict.farmer.entity.FarmStatus;
import com.agripredict.farmer.service.FarmService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Farm endpoints. Access is restricted to the FARMER role in
 * {@code SecurityConfig}; the owner is always the authenticated principal and
 * is never accepted from the request.
 */
@RestController
@RequestMapping("/api/v1/farms")
public class FarmController {

    private static final String FARMS_PATH = "/api/v1/farms/";

    private final FarmService farmService;

    public FarmController(FarmService farmService) {
        this.farmService = farmService;
    }

    @PostMapping
    public ResponseEntity<FarmResponse> create(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody FarmRequest request) {
        FarmResponse response = farmService.create(principal.getId(), request);
        return ResponseEntity
                .created(URI.create(FARMS_PATH + response.id()))
                .body(response);
    }

    @GetMapping
    public List<FarmResponse> list(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(defaultValue = "ACTIVE") FarmStatus status) {
        return farmService.list(principal.getId(), status);
    }

    @GetMapping("/{farmId}")
    public FarmResponse get(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID farmId) {
        return farmService.get(principal.getId(), farmId);
    }

    @PutMapping("/{farmId}")
    public FarmResponse update(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID farmId,
            @Valid @RequestBody FarmRequest request) {
        return farmService.update(principal.getId(), farmId, request);
    }

    @DeleteMapping("/{farmId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID farmId) {
        farmService.archive(principal.getId(), farmId);
    }
}
