package org.acme.clientes.application.usecase;

import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clientes.application.eventhandler.CustomerEventPublisher;
import org.acme.clientes.domain.repository.CustomerRepositoryPort;
import org.acme.clientes.domain.service.CustomerDomainService;

import java.util.UUID;

@ApplicationScoped
public class DeactivateCustomer {

    private final CustomerDomainService domainService;
    private final CustomerRepositoryPort repository;
    private final CustomerEventPublisher publisher;

    public DeactivateCustomer(CustomerDomainService domainService,
                              CustomerRepositoryPort repository,
                              CustomerEventPublisher publisher) {
        this.domainService = domainService;
        this.repository = repository;
        this.publisher = publisher;
    }

    public void execute(UUID id, String actor) {
        var c = domainService.deactivate(id, actor);
        repository.update(c);
        publisher.publishDeactivated(c);
    }
}
