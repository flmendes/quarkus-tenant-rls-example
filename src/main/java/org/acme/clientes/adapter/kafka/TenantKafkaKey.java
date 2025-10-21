package org.acme.clientes.adapter.kafka;


import java.nio.charset.StandardCharsets;
import java.util.UUID;

public record TenantKafkaKey(UUID tenantId, UUID aggregateId) {
    public static TenantKafkaKey of(UUID tenantId, UUID aggregateId) {
        return new TenantKafkaKey(tenantId, aggregateId);
    }
    public byte[] bytes() {
        return (tenantId + ":" + aggregateId).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String toString() {
        return (tenantId + ":" + aggregateId);
    }
}

