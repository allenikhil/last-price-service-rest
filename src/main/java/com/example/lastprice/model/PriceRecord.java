
package com.example.lastprice.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Map;

/**
 * Immutable price record.
 */
public final class PriceRecord {
    @NotBlank
    private final String id;

    @NotNull
    private final Instant asOf;

    @NotNull
    private final Map<String, Object> payload;

    @JsonCreator
    public PriceRecord(
            @JsonProperty("id") String id,
            @JsonProperty("asOf") Instant asOf,
            @JsonProperty("payload") Map<String, Object> payload) {
        this.id = id;
        this.asOf = asOf;
        this.payload = payload;
    }

    public String getId() { return id; }
    public Instant getAsOf() { return asOf; }
    public Map<String, Object> getPayload() { return payload; }
}
