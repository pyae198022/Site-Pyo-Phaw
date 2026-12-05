package com.agripredict.farmer.controller;

import com.agripredict.farmer.dto.CropVarietyRequest;
import com.agripredict.farmer.dto.CropVarietyResponse;
import com.agripredict.farmer.entity.CropVariety;
import com.agripredict.farmer.service.CropVarietyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/crop-varieties")
@RequiredArgsConstructor
public class CropVarietyController {

    private final CropVarietyService varietyService;

    @GetMapping
    public List<CropVarietyResponse> listVarieties(
            @RequestParam(required = false) UUID cropId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String role) {
        return varietyService.listVarieties(cropId, status, role);
    }

    @GetMapping("/{id}")
    public CropVarietyResponse getVarietyById(@PathVariable UUID id) {
        return varietyService.getVarietyById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CropVarietyResponse createVariety(@Valid @RequestBody CropVarietyRequest request) {
        return varietyService.createCropVariety(request, null);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public CropVarietyResponse updateVariety(@PathVariable UUID id, @Valid @RequestBody CropVarietyRequest request) {
        return varietyService.updateCropVariety(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    public CropVarietyResponse changeVarietyStatus(@PathVariable UUID id, @RequestParam String status) {
        return varietyService.changeVarietyStatus(id, status);
    }
}