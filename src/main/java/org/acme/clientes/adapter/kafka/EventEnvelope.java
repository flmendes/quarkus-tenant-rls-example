package org.acme.clientes.adapter.kafka;


import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
public final class EventEnvelope {

    public final UUID eventId;
    public final Instant occurredAt;
    public final UUID tenantId;
    public final UUID aggregateId;
    public final String type;
    public final int version;

    private final Map<String, Object> data;

    private EventEnvelope(UUID eventId, Instant occurredAt, UUID tenantId, UUID aggregateId,
                          String type, int version, Map<String, Object> data) {
        this.eventId = eventId;
        this.occurredAt = occurredAt;
        this.tenantId = tenantId;
        this.aggregateId = aggregateId;
        this.type = type;
        this.version = version;
        this.data = Collections.unmodifiableMap(new LinkedHashMap<>(data));
    }

    @JsonAnyGetter
    public Map<String, Object> getData() { return data; }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private UUID eventId;
        private Instant occurredAt;
        private UUID tenantId;
        private UUID aggregateId;
        private String type;
        private int version = 1;
        private final Map<String, Object> data = new LinkedHashMap<>();

        public Builder eventId(UUID v) { this.eventId = v; return this; }
        public Builder occurredAt(Instant v) { this.occurredAt = v; return this; }
        public Builder tenantId(UUID v) { this.tenantId = v; return this; }
        public Builder aggregateId(UUID v) { this.aggregateId = v; return this; }
        public Builder type(String v) { this.type = v; return this; }
        public Builder version(int v) { this.version = v; return this; }
        public Builder put(String k, Object v) { if (v != null) data.put(k, v); return this; }

        public EventEnvelope build() {
            Objects.requireNonNull(eventId, "eventId");
            Objects.requireNonNull(occurredAt, "occurredAt");
            Objects.requireNonNull(tenantId, "tenantId");
            Objects.requireNonNull(aggregateId, "aggregateId");
            Objects.requireNonNull(type, "type");
            return new EventEnvelope(eventId, occurredAt, tenantId, aggregateId, type, version, data);
        }
    }
}
