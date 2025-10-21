package org.acme.clientes.adapter.kafka;


import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.scheduler.Scheduled;
import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;


@ApplicationScoped
public class OutboxDispatcher {

    @Inject OutboxEventRepository repo;
    @Inject ObjectMapper mapper;

    @Channel("customer-created")     Emitter<EventEnvelope> createdEmitter;
    @Channel("customer-updated")     Emitter<EventEnvelope> updatedEmitter;
    @Channel("customer-deactivated") Emitter<EventEnvelope> deactivatedEmitter;

    // Ajuste conforme sua necessidade
    private static final int BATCH_SIZE = 200;

    @PostConstruct
    void init() {
        // noop
    }

    @Scheduled(every = "5s") // roda a cada 5s
    @Transactional
    public void pollAndDispatch() {
        var batch = repo.findPendingBatch(BATCH_SIZE);
        for (var e : batch) {
            try {
                // payload_json já está no formato do EventEnvelope (ou similar)
                var env = mapper.readValue(e.payloadJson, EventEnvelope.class);

                var key = TenantKafkaKey.of(e.tenantId, e.aggregateId).toString();
                var meta = OutgoingKafkaRecordMetadata.builder().withKey(key).build();

                switch (e.eventType) {
                    case "customer.created"      -> createdEmitter.send(Message.of(env).addMetadata(meta));
                    case "customer.updated"      -> updatedEmitter.send(Message.of(env).addMetadata(meta));
                    case "customer.deactivated"  -> deactivatedEmitter.send(Message.of(env).addMetadata(meta));
                    default -> {
                        // opcional: mover para DLT interna
                    }
                }
                repo.markProcessed(e);
            } catch (Exception ex) {
                // log e segue pro próximo; o registro ficará pendente para nova tentativa
            }
        }
    }
}
