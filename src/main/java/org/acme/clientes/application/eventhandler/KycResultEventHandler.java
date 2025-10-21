package org.acme.clientes.application.eventhandler;

import java.util.UUID;

/**
 * Porta de entrada para eventos externos (ex.: retorno do Bureau/Provider de KYC).
 * O adapter (Kafka/HTTP) chama estes métodos para acionar casos de uso na aplicação.
 */
public interface KycResultEventHandler {
    void onApproved(UUID customerId, String actor);
    void onRejected(UUID customerId, String actor, String reason);
}