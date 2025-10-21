package org.acme.clientes.application.usecase;


import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clientes.application.eventhandler.CustomerEventPublisher;
import org.acme.clientes.domain.model.KycStatus;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.repository.CustomerRepositoryPort;
import org.acme.clientes.domain.service.CustomerDomainService;

import java.util.UUID;

@ApplicationScoped
public class SetKycStatus {

    private final CustomerDomainService domainService;
    private final CustomerRepositoryPort repository;
    private final CustomerEventPublisher publisher;

    public SetKycStatus(CustomerDomainService domainService,
                        CustomerRepositoryPort repository,
                        CustomerEventPublisher publisher) {
        this.domainService = domainService;
        this.repository = repository;
        this.publisher = publisher;
    }

    public Customer execute(UUID id, KycStatus status, String actor) {
        var c = domainService.setKyc(id, status, actor);
        repository.update(c);
        publisher.publishUpdated(c, "kyc");
        return c;
    }
}

