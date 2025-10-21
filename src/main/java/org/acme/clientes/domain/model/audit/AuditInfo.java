package org.acme.clientes.domain.model.audit;


import java.time.Instant;
import java.util.Objects;

public final class AuditInfo {
    private final String createdBy;
    private final Instant createdAt;
    private final String updatedBy;
    private final Instant updatedAt;

    private AuditInfo(String createdBy, Instant createdAt, String updatedBy, Instant updatedAt) {
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedBy = updatedBy;
        this.updatedAt = updatedAt;
    }

    public static AuditInfo createdBy(String actor) {
        Objects.requireNonNull(actor, "actor");
        return new AuditInfo(actor, Instant.now(), actor, Instant.now());
    }

    public static AuditInfo systemCreated() {
        return createdBy("system");
    }

    public AuditInfo touch(String actor) {
        return new AuditInfo(createdBy, createdAt, actor, Instant.now());
    }

    public String createdBy() { return createdBy; }
    public Instant createdAt() { return createdAt; }
    public String updatedBy() { return updatedBy; }
    public Instant updatedAt() { return updatedAt; }
}

