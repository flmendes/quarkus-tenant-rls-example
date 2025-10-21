package org.acme.clientes.adapter.kafka;


import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class OutboxEventRepository implements PanacheRepositoryBase<OutboxEventEntity, UUID> {

    public List<OutboxEventEntity> findPendingBatch(int limit) {
        return getEntityManager().createQuery("""
            SELECT e FROM OutboxEventEntity e
            WHERE e.processedAt IS NULL
            ORDER BY e.createdAt ASC
            """, OutboxEventEntity.class)
                .setMaxResults(limit)
                .getResultList();
    }

    @Transactional
    public void markProcessed(OutboxEventEntity e) {
        e.processedAt = Instant.now();
        getEntityManager().merge(e);
    }
}

