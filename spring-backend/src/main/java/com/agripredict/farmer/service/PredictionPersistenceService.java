package com.agripredict.farmer.service;

import com.agripredict.farmer.entity.Prediction;
import com.agripredict.farmer.enumeration.PredictionStatus;
import com.agripredict.farmer.enumeration.PredictionType;
import com.agripredict.farmer.exception.PredictionConflictException;
import com.agripredict.farmer.repository.PredictionRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Writes prediction attempt rows in their own transactions ({@code REQUIRES_NEW})
 * so that a rollback of the surrounding orchestration transaction can never
 * erase a committed PENDING, SUCCESS, or FAILED record.
 *
 * Lifecycle per (farmer, idempotency key): one row is created PENDING and then
 * transitions to SUCCESS (result snapshot written once) or FAILED (error fields
 * written). A FAILED row can be re-attempted up to its retry limit; input and
 * result snapshots are written exactly once and never overwritten, so history
 * is never lost.
 */
@Service
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class PredictionPersistenceService {

    private final PredictionRepository predictionRepository;

    public PredictionPersistenceService(PredictionRepository predictionRepository) {
        this.predictionRepository = predictionRepository;
    }

    /**
     * Inserts a new PENDING attempt and commits it immediately, before the ML
     * call runs. A unique-constraint violation (racing attempt with the same
     * idempotency key) surfaces as a DataIntegrityViolationException.
     */
    public Prediction beginAttempt(UUID farmerId, UUID farmId, PredictionType predictionType,
                                   String inputSnapshot, UUID idempotencyKey) {
        Prediction prediction = new Prediction(
                null, farmerId, farmId, predictionType, PredictionStatus.PENDING,
                inputSnapshot, idempotencyKey);
        prediction.setStartedAt(Instant.now());
        return predictionRepository.saveAndFlush(prediction);
    }

    /**
     * Re-opens a FAILED (or stale PENDING) attempt for a new trial, enforcing
     * the per-row retry limit. Input snapshot and result snapshot are preserved.
     */
    public Prediction retryAttempt(UUID predictionId) {
        Prediction prediction = load(predictionId);
        if (prediction.getRetryCount() >= prediction.getMaxRetries()) {
            throw new PredictionConflictException(
                    "Retry limit exceeded for prediction " + predictionId +
                            " (max retries: " + prediction.getMaxRetries() + ")");
        }
        prediction.setRetryCount(prediction.getRetryCount() + 1);
        prediction.setStatus(PredictionStatus.PENDING);
        prediction.setStartedAt(Instant.now());
        prediction.setUpdatedAt(Instant.now());
        return predictionRepository.saveAndFlush(prediction);
    }

    /**
     * Marks an attempt SUCCESS and stores the result snapshot exactly once.
     */
    public Prediction markSuccess(UUID predictionId, String resultSnapshot) {
        Prediction prediction = load(predictionId);
        prediction.setStatus(PredictionStatus.SUCCESS);
        prediction.setResultSnapshot(resultSnapshot);
        prediction.setErrorCode(null);
        prediction.setErrorMessage(null);
        prediction.setCompletedAt(Instant.now());
        prediction.setUpdatedAt(Instant.now());
        return predictionRepository.saveAndFlush(prediction);
    }

    /**
     * Marks an attempt FAILED with its error details. Never sets a result
     * snapshot, so a failed prediction can never look successful.
     */
    public Prediction markFailed(UUID predictionId, String errorCode, String errorMessage) {
        Prediction prediction = load(predictionId);
        prediction.setStatus(PredictionStatus.FAILED);
        prediction.setErrorCode(errorCode);
        prediction.setErrorMessage(errorMessage);
        prediction.setCompletedAt(Instant.now());
        prediction.setUpdatedAt(Instant.now());
        return predictionRepository.saveAndFlush(prediction);
    }

    private Prediction load(UUID predictionId) {
        return predictionRepository.findById(predictionId)
                .orElseThrow(() -> new IllegalStateException(
                        "Prediction attempt not found: " + predictionId));
    }
}
