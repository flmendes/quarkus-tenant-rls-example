package org.acme.clientes.application.eventhandler;

import org.acme.clientes.domain.model.aggregate.Customer;

/**
 * Porta de saída para publicação de eventos (Kafka/Outbox no adapter).
 * Implementação concreta fica na camada adapter.
 */
public interface CustomerEventPublisher {
    void publishCreated(Customer customer);
    void publishUpdated(Customer customer, String fieldChanged);
    void publishDeactivated(Customer customer);
}
