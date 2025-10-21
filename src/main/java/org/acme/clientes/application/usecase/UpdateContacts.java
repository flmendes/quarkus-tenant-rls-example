package org.acme.clientes.application.usecase;


import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clientes.application.eventhandler.CustomerEventPublisher;
import org.acme.clientes.application.mapper.CustomerMapper;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.repository.CustomerRepositoryPort;
import org.acme.clientes.domain.service.CustomerDomainService;

import java.util.UUID;

@ApplicationScoped
public class UpdateContacts {

    private final CustomerDomainService domainService;
    private final CustomerRepositoryPort repository;
    private final CustomerEventPublisher publisher;

    public UpdateContacts(CustomerDomainService domainService,
                          CustomerRepositoryPort repository,
                          CustomerEventPublisher publisher) {
        this.domainService = domainService;
        this.repository = repository;
        this.publisher = publisher;
    }

    public Customer execute(UUID id, String email, String phoneE164, String actor) {
        var c = domainService.updateContacts(
                id,
                CustomerMapper.toEmail(email),
                CustomerMapper.toPhone(phoneE164),
                actor
        );
        repository.update(c);
        publisher.publishUpdated(c, "contacts");
        return c;
    }
}

