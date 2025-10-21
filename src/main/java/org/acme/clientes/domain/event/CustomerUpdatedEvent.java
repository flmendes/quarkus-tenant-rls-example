package org.acme.clientes.domain.event;


import java.time.Instant;
import java.util.UUID;

public record CustomerUpdatedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID tenantId,
        UUID aggregateId,
        String field // ex.: "contacts" | "addresses" | "kyc"
) implements DomainEvent {
    @Override public String type() { return "customer.updated"; }
    @Override public int version() { return 1; }
}

