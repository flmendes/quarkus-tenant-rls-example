package org.acme.clientes.application.usecase;

import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clientes.application.dto.CustomerPFRequest;
import org.acme.clientes.application.eventhandler.CustomerEventPublisher;
import org.acme.clientes.application.mapper.CustomerMapper;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.repository.CustomerRepositoryPort;
import org.acme.clientes.domain.service.CustomerDomainService;

import java.util.UUID;

@ApplicationScoped
public class RegisterCustomerPF {

    private final CustomerDomainService domainService;
    private final CustomerEventPublisher publisher;

    public RegisterCustomerPF(CustomerDomainService domainService,
                              CustomerEventPublisher publisher) {
        this.domainService = domainService;
        this.publisher = publisher;
    }

    public Customer execute(UUID tenantId, CustomerPFRequest req, String actor) {
        var customer = domainService.registerPF(
                tenantId,
                req.fullName(),
                CustomerMapper.toCpf(req.cpf()),
                req.birthDate(),
                CustomerMapper.toEmail(req.email()),
                CustomerMapper.toPhone(req.phoneE164()),
                CustomerMapper.toAddresses(req.addresses()),
                actor
        );
        publisher.publishCreated(customer);
        return customer;
    }
}
