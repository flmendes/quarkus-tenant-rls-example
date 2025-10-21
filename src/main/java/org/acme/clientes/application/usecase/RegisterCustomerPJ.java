package org.acme.clientes.application.usecase;

import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clientes.application.dto.CustomerPJRequest;
import org.acme.clientes.application.eventhandler.CustomerEventPublisher;
import org.acme.clientes.application.mapper.CustomerMapper;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.repository.CustomerRepositoryPort;
import org.acme.clientes.domain.service.CustomerDomainService;

import java.util.UUID;

@ApplicationScoped
public class RegisterCustomerPJ {

    private final CustomerDomainService domainService;
    private final CustomerEventPublisher publisher;

    public RegisterCustomerPJ(CustomerDomainService domainService,
                              CustomerEventPublisher publisher) {
        this.domainService = domainService;
        this.publisher = publisher;
    }

    public Customer execute(UUID tenantId, CustomerPJRequest req, String actor) {
        var customer = domainService.registerPJ(
                tenantId,
                req.legalName(),
                req.tradeName(),
                CustomerMapper.toCnpj(req.cnpj()),
                req.foundationDate(),
                CustomerMapper.toEmail(req.email()),
                CustomerMapper.toPhone(req.phoneE164()),
                CustomerMapper.toAddresses(req.addresses()),
                actor
        );
        publisher.publishCreated(customer);
        return customer;
    }
}

