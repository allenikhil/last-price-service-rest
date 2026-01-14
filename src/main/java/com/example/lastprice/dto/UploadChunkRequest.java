
package com.example.lastprice.dto;

import com.example.lastprice.model.PriceRecord;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class UploadChunkRequest {
    @NotEmpty
    private List<PriceRecord> records;

    public UploadChunkRequest() {}

    public UploadChunkRequest(List<PriceRecord> records) { this.records = records; }

    public List<PriceRecord> getRecords() { return records; }
    public void setRecords(List<PriceRecord> records) { this.records = records; }
}
