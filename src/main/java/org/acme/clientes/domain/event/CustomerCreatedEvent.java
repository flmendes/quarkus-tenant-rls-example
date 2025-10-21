package org.acme.clientes.domain.event;


import java.time.Instant;
import java.util.UUID;

public record CustomerCreatedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID tenantId,
        UUID aggregateId,
        String personType,
        String emailHash // evite PII em claro fora do core
) implements DomainEvent {
    @Override public String type() { return "customer.created"; }
    @Override public int version() { return 1; }
}
