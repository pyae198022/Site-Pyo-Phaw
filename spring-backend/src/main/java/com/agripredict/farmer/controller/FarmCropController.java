package com.agripredict.farmer.controller;

import java.util.List;
import java.util.UUID;

import com.agripredict.farmer.dto.FarmCropRequest;
import com.agripredict.farmer.dto.FarmCropResponse;
import com.agripredict.farmer.service.FarmCropService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/farm-crops")
public class FarmCropController {

    private final FarmCropService farmCropService;

    public FarmCropController(FarmCropService farmCropService) {
        this.farmCropService = farmCropService;
    }

    @PostMapping
    @ResponseBody
    public FarmCropResponse create(@RequestBody FarmCropRequest request) {
        return farmCropService.create(request);
    }

    @GetMapping("/farm/{farmId}")
    @ResponseBody
    public List<FarmCropResponse> listByFarm(@PathVariable UUID farmId) {
        return farmCropService.listByFarm(farmId);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public FarmCropResponse get(@PathVariable UUID id) {
        return farmCropService.getById(id);
    }

    @PutMapping("/{id}")
    @ResponseBody
    public FarmCropResponse update(@PathVariable UUID id, @RequestBody FarmCropRequest request) {
        return farmCropService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @ResponseBody
    public FarmCropResponse changeStatus(@PathVariable UUID id, @RequestParam String newStatus) {
        return farmCropService.changeStatus(id, newStatus);
    }
}