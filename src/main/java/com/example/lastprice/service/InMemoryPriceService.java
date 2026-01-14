
package com.example.lastprice.service;

import com.example.lastprice.exception.BadRequestException;
import com.example.lastprice.exception.ConflictException;
import com.example.lastprice.model.PriceRecord;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * In-memory, thread-safe service with atomic commit semantics.
 */
@Service
public class InMemoryPriceService implements PriceService {

    private static final int MAX_CHUNK = 1000;

    /** Atomic view of committed data (read-only map). */
    private final AtomicReference<Map<String, PriceRecord>> committedView =
            new AtomicReference<>(Collections.emptyMap());

    /** Buffer for the currently active batch (if any). */
    private Map<String, PriceRecord> batchBuffer = null;

    /** Active batch id, or null. */
    private String activeBatchId = null;

    /** Simple monitor lock for batch lifecycle ops. */
    private final Object lock = new Object();

    @Override
    public String startBatch() {
        synchronized (lock) {
            if (activeBatchId != null) {
                throw new ConflictException("Another batch is already in progress");
            }
            activeBatchId = java.util.UUID.randomUUID().toString();
            batchBuffer = new java.util.HashMap<>();
            return activeBatchId;
        }
    }

    @Override
    public void uploadBatchChunk(String batchId, java.util.List<PriceRecord> records) {
        java.util.Objects.requireNonNull(batchId, "batchId");
        java.util.Objects.requireNonNull(records, "records");
        if (records.isEmpty()) {
            throw new BadRequestException("records must not be empty");
        }
        if (records.size() > MAX_CHUNK) {
            throw new BadRequestException("Chunk too large: max " + MAX_CHUNK);
        }
        synchronized (lock) {
            ensureActive(batchId);
            for (PriceRecord r : records) {
                validateRecord(r);
                batchBuffer.merge(r.getId(), r, (oldRec, newRec) ->
                        newRec.getAsOf().isAfter(oldRec.getAsOf()) ? newRec : oldRec);
            }
        }
    }

    @Override
    public void completeBatch(String batchId) {
        synchronized (lock) {
            ensureActive(batchId);
            // Build a new view merging committed + buffer, then swap atomically
            Map<String, PriceRecord> oldView = committedView.get();
            Map<String, PriceRecord> newView = new HashMap<>(oldView);
            newView.putAll(batchBuffer);
            committedView.set(java.util.Collections.unmodifiableMap(newView));
            // Clear batch
            batchBuffer = null;
            activeBatchId = null;
        }
    }

    @Override
    public void cancelBatch(String batchId) {
        synchronized (lock) {
            ensureActive(batchId);
            batchBuffer = null;
            activeBatchId = null;
        }
    }

    @Override
    public java.util.Optional<PriceRecord> getLastPrice(String instrumentId) {
        if (instrumentId == null || instrumentId.isBlank()) return java.util.Optional.empty();
        return java.util.Optional.ofNullable(committedView.get().get(instrumentId));
    }

    private void ensureActive(String batchId) {
        if (activeBatchId == null) {
            throw new ConflictException("No active batch");
        }
        if (!java.util.Objects.equals(activeBatchId, batchId)) {
            throw new ConflictException("Invalid batchId or batch already completed/cancelled");
        }
    }

    private void validateRecord(PriceRecord r) {
        if (r == null) throw new BadRequestException("Record cannot be null");
        if (r.getId() == null || r.getId().isBlank()) {
            throw new BadRequestException("id must not be blank");
        }
        if (r.getAsOf() == null) {
            throw new BadRequestException("asOf must not be null");
        }
        if (r.getPayload() == null) {
            throw new BadRequestException("payload must not be null");
        }
    }
}
