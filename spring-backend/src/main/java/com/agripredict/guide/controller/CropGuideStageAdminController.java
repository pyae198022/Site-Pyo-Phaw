package com.agripredict.guide.controller;

import com.agripredict.guide.dto.CropGuideStageAdminResponse;
import com.agripredict.guide.dto.CropGuideStageRequest;
import com.agripredict.guide.service.CropGuideAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Admin endpoint for updating an existing cultivation stage by its own id
 * (path layout follows the API contract:
 * {@code PUT /api/v1/admin/crop-guide-stages/{stageId}}).
 * Secured by the {@code /api/v1/admin/** → hasRole("ADMIN")} URL rule.
 */
@RestController
@RequestMapping("/api/v1/admin/crop-guide-stages")
@RequiredArgsConstructor
public class CropGuideStageAdminController {

    private final CropGuideAdminService adminService;

    @PutMapping("/{stageId}")
    public CropGuideStageAdminResponse updateStage(
            @PathVariable UUID stageId, @Valid @RequestBody CropGuideStageRequest request) {
        return adminService.updateStage(stageId, request);
    }
}
