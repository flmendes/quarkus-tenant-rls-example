package org.acme.clientes.domain.event;

import java.time.Instant;
import java.util.UUID;

public record CustomerDeactivatedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID tenantId,
        UUID aggregateId
) implements DomainEvent {
    @Override public String type() { return "customer.deactivated"; }
    @Override public int version() { return 1; }
}
