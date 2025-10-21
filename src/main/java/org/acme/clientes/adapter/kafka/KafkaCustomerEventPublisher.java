package org.acme.clientes.adapter.kafka;

import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.clientes.application.eventhandler.CustomerEventPublisher;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.model.vo.PersonType;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;

import java.time.Instant;
import java.util.UUID;

@ApplicationScoped
public class KafkaCustomerEventPublisher implements CustomerEventPublisher {

    @Inject @Channel("customer-created")    Emitter<EventEnvelope> createdEmitter;
    @Inject @Channel("customer-updated")    Emitter<EventEnvelope> updatedEmitter;
    @Inject @Channel("customer-deactivated") Emitter<EventEnvelope> deactivatedEmitter;

    @Override
    public void publishCreated(Customer c) {
        var envelope = EventEnvelope.builder()
                .eventId(UUID.randomUUID())
                .occurredAt(Instant.now())
                .tenantId(c.getTenantId())
                .aggregateId(c.getCustomerId())
                .type("customer.created")
                .version(1)
                .put("personType", c.getPersonType().name())
                .put("emailHash", HashingUtils.sha256Base64(c.getEmail().value()))
                .put("kycStatus", c.getKycStatus().name())
                .build();

        createdEmitter.send(withKey(envelope, c.getTenantId(), c.getCustomerId()));
    }

    @Override
    public void publishUpdated(Customer c, String fieldChanged) {
        var envelope = EventEnvelope.builder()
                .eventId(UUID.randomUUID())
                .occurredAt(Instant.now())
                .tenantId(c.getTenantId())
                .aggregateId(c.getCustomerId())
                .type("customer.updated")
                .version(1)
                .put("field", fieldChanged)
                .put("personType", c.getPersonType().name())
                .put("emailHash", HashingUtils.sha256Base64(c.getEmail().value()))
                .build();

        updatedEmitter.send(withKey(envelope, c.getTenantId(), c.getCustomerId()));
    }

    @Override
    public void publishDeactivated(Customer c) {
        var envelope = EventEnvelope.builder()
                .eventId(UUID.randomUUID())
                .occurredAt(Instant.now())
                .tenantId(c.getTenantId())
                .aggregateId(c.getCustomerId())
                .type("customer.deactivated")
                .version(1)
                .put("personType", c.getPersonType() == null ? PersonType.PF.name() : c.getPersonType().name())
                .build();

        deactivatedEmitter.send(withKey(envelope, c.getTenantId(), c.getCustomerId()));
    }

    private Message<EventEnvelope> withKey(
            EventEnvelope env, UUID tenantId, UUID customerId) {

        var key = TenantKafkaKey.of(tenantId, customerId);
        var meta = OutgoingKafkaRecordMetadata.builder().withKey(key.toString()).build();

        return Message.of(env)
                .addMetadata(meta);
    }
}

