package org.acme.clientes.application.usecase;



import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clientes.application.dto.AddressDTO;
import org.acme.clientes.application.eventhandler.CustomerEventPublisher;
import org.acme.clientes.application.mapper.CustomerMapper;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.repository.CustomerRepositoryPort;
import org.acme.clientes.domain.service.CustomerDomainService;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ReplaceAddresses {

    private final CustomerDomainService domainService;
    private final CustomerRepositoryPort repository;
    private final CustomerEventPublisher publisher;

    public ReplaceAddresses(CustomerDomainService domainService,
                            CustomerRepositoryPort repository,
                            CustomerEventPublisher publisher) {
        this.domainService = domainService;
        this.repository = repository;
        this.publisher = publisher;
    }

    public Customer execute(UUID id, List<AddressDTO> addresses, String actor) {
        var c = domainService.replaceAddresses(id, CustomerMapper.toAddresses(addresses), actor);
        repository.update(c);
        publisher.publishUpdated(c, "addresses");
        return c;
    }
}
