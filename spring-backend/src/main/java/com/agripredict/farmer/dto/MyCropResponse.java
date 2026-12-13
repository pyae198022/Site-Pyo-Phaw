package com.agripredict.farmer.dto;

import java.util.UUID;

/**
 * A crop belonging to the authenticated farmer: planted on one of their
 * farms (PLANNED/GROWING) and/or added by them as a profile (custom) crop.
 *
 * <p>Powers the personalized "my crops" section of the cultivation-guides
 * page so the UI can surface guides for the crops the farmer actually
 * grows.</p>
 */
public record MyCropResponse(
        UUID cropId,
        String name,
        boolean planted,
        boolean profileCrop) {
}
