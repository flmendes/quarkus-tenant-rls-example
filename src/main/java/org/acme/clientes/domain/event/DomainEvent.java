package org.acme.clientes.domain.event;

import java.time.Instant;
import java.util.UUID;

public sealed interface DomainEvent permits CustomerCreatedEvent, CustomerUpdatedEvent, CustomerDeactivatedEvent {
    UUID eventId();
    Instant occurredAt();
    UUID tenantId();
    UUID aggregateId();
    String type();
    int version();
}

