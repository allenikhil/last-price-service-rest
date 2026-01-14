
package com.example.lastprice.service;

import com.example.lastprice.model.PriceRecord;

import java.util.List;
import java.util.Optional;

public interface PriceService {
    /** Starts a batch and returns a batchId token. */
    String startBatch();

    /** Uploads a chunk for the given batch. Max 1000 records per chunk. */
    void uploadBatchChunk(String batchId, List<PriceRecord> records);

    /** Completes the batch atomically, making all new prices visible at once. */
    void completeBatch(String batchId);

    /** Cancels the batch and discards uploads. */
    void cancelBatch(String batchId);

    /** Returns last committed record for an instrument, if any. */
    Optional<PriceRecord> getLastPrice(String instrumentId);
}
