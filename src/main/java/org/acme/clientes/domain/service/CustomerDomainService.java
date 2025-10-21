package org.acme.clientes.domain.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.acme.clientes.domain.model.KycStatus;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.model.vo.*;
import org.acme.clientes.domain.repository.CustomerRepositoryPort;
import org.apache.kafka.common.errors.DuplicateResourceException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static java.util.Objects.requireNonNull;

/**
 * Orquestra regras de negócio do agregado (sem depender de frameworks).
 */
@ApplicationScoped
public final class CustomerDomainService {

    private final CustomerRepositoryPort repository;

    public CustomerDomainService(CustomerRepositoryPort repository) {
        this.repository = requireNonNull(repository);
    }

    // PF
    @Transactional
    public Customer registerPF(UUID tenantId,
                               String fullName,
                               DocumentCpf cpf,
                               LocalDate birthDate,
                               EmailAddress email,
                               PhoneE164 phone,
                               List<Address> addresses,
                               String actor) {

        if (repository.existsByEmail(email)) {
            throw new DuplicateResourceException("email já utilizado");
        }
        if (repository.existsByDocument(cpf.value())) {
            throw new DuplicateResourceException("CPF já cadastrado");
        }

        var customer = Customer.createPF(tenantId, fullName, cpf, birthDate, email, phone, addresses, actor);
        repository.save(customer);
        return customer;
    }

    // PJ
    public Customer registerPJ(UUID tenantId,
                               String legalName,
                               String tradeName,
                               DocumentCnpj cnpj,
                               LocalDate foundationDate,
                               EmailAddress email,
                               PhoneE164 phone,
                               List<Address> addresses,
                               String actor) {

        if (repository.existsByEmail(email)) {
            throw new DuplicateResourceException("email já utilizado");
        }
        if (repository.existsByDocument(cnpj.value())) {
            throw new DuplicateResourceException("CNPJ já cadastrado");
        }

        var customer = Customer.createPJ(tenantId, legalName, tradeName, cnpj, foundationDate, email, phone, addresses, actor);
        repository.save(customer);
        return customer;
    }

    public Customer updateContacts(UUID id, EmailAddress email, PhoneE164 phone, String actor) {
        var c = repository.getById(id);
        if (!c.getEmail().equals(email) && repository.existsByEmail(email)) {
            throw new DuplicateResourceException("email já utilizado");
        }
        c.updateContacts(email, phone, actor);
        repository.update(c);
        return c;
    }

    public Customer replaceAddresses(UUID id, List<Address> addresses, String actor) {
        var c = repository.getById(id);
        c.replaceAddresses(addresses, actor);
        repository.update(c);
        return c;
    }

    public Customer setKyc(UUID id, KycStatus status, String actor) {
        var c = repository.getById(id);
        c.setKycStatus(status, actor);
        repository.update(c);
        return c;
    }

    public Customer deactivate(UUID id, String actor) {
        var c = repository.getById(id);
        c.deactivate(actor);
        repository.update(c);
        return c;
    }
}

