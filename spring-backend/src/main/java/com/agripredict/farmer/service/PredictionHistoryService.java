package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.PredictionHistoryItem;
import com.agripredict.farmer.dto.PredictionHistoryResponse;
import com.agripredict.farmer.entity.Prediction;
import com.agripredict.farmer.repository.PredictionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Farmer-scoped prediction history. The farmer identity always comes from the
 * authenticated principal; no client-supplied farmer ID is ever accepted.
 * Ordering is deterministic: createdAt descending, id descending as tiebreak.
 */
@Service
@Transactional(readOnly = true)
public class PredictionHistoryService {

    static final int DEFAULT_PAGE_SIZE = 10;
    static final int MAX_PAGE_SIZE = 100;

    private final PredictionRepository predictionRepository;
    private final ObjectMapper objectMapper;

    public PredictionHistoryService(PredictionRepository predictionRepository,
                                    ObjectMapper objectMapper) {
        this.predictionRepository = predictionRepository;
        this.objectMapper = objectMapper;
    }

    public PredictionHistoryResponse getHistory(UUID farmerId, int requestedPage, int requestedSize) {
        if (farmerId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        int page = Math.max(requestedPage, 0);
        int size = requestedSize <= 0 ? DEFAULT_PAGE_SIZE : Math.min(requestedSize, MAX_PAGE_SIZE);

        Page<Prediction> result = predictionRepository.findByFarmerId(
                farmerId,
                PageRequest.of(page, size,
                        Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))));

        List<PredictionHistoryItem> items = result.getContent().stream()
                .map(this::toItem)
                .toList();

        return new PredictionHistoryResponse(
                items, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    private PredictionHistoryItem toItem(Prediction prediction) {
        Map<String, Object> input = toMap(prediction.getInputSnapshot());
        Object modelVariant = input != null ? input.get("modelVariant") : null;
        return new PredictionHistoryItem(
                prediction.getId(),
                prediction.getPredictionType(),
                prediction.getStatus(),
                prediction.getFarmId(),
                modelVariant != null ? modelVariant.toString() : null,
                prediction.getCreatedAt(),
                prediction.getCompletedAt(),
                prediction.getRetryCount(),
                prediction.getErrorCode(),
                prediction.getErrorMessage(),
                input,
                toMap(prediction.getResultSnapshot()));
    }

    private Map<String, Object> toMap(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() { });
        } catch (JsonProcessingException e) {
            // Never let one unreadable snapshot break the whole listing.
            return Collections.singletonMap("raw", json);
        }
    }
}
