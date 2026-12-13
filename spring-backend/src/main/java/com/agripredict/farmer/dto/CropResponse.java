package com.agripredict.farmer.dto;

import java.util.UUID;

/**
 * Minimal crop lookup row for the official crop list endpoint.
 * Intentionally exposes only what list/filter UIs need.
 */
public record CropResponse(
        UUID id,
        String name,
        UUID categoryId) {
}
