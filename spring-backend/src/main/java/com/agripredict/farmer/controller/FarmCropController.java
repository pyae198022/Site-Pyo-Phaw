package com.agripredict.farmer.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import com.agripredict.farmer.dto.FarmCropRequest;
import com.agripredict.farmer.dto.FarmCropResponse;
import com.agripredict.farmer.service.FarmCropService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.agripredict.auth.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/farm-crops")
public class FarmCropController {

    private final FarmCropService farmCropService;

    public FarmCropController(FarmCropService farmCropService) {
        this.farmCropService = farmCropService;
    }

    @PostMapping
    public ResponseEntity<FarmCropResponse> create(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody FarmCropRequest request) {
        FarmCropResponse created = farmCropService.create(principal, request);
        return ResponseEntity.created(URI.create("/api/v1/farm-crops/" + created.id)).body(created);
    }

    @GetMapping("/farm/{farmId}")
    @ResponseBody
    public List<FarmCropResponse> listByFarm(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID farmId) {
        return farmCropService.listByFarm(principal, farmId);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public FarmCropResponse get(@AuthenticationPrincipal CustomUserDetails principal,
                                @PathVariable UUID id) {
        return farmCropService.getById(principal, id);
    }

    @PutMapping("/{id}")
    @ResponseBody
    public FarmCropResponse update(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id, @RequestBody FarmCropRequest request) {
        return farmCropService.update(principal, id, request);
    }

    @PatchMapping("/{id}/status")
    @ResponseBody
    public FarmCropResponse changeStatus(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id, @RequestParam String newStatus) {
        return farmCropService.changeStatus(principal, id, newStatus);
    }
}