package org.acme.clientes.adapter.jpa;


import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.acme.clientes.adapter.jpa.entity.CustomerEntity;
import org.acme.clientes.adapter.jpa.mapper.CustomerJpaMapper;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.model.vo.EmailAddress;
import org.acme.clientes.domain.repository.CustomerRepositoryPort;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PanacheCustomerRepository implements PanacheRepositoryBase<CustomerEntity, UUID>, CustomerRepositoryPort {

    @Inject
    CustomerJpaMapper mapper;

    @Override @Transactional
    public Customer save(Customer customer) {
        var e = mapper.toEntity(customer);
        persist(e);
        return customer;
    }

    @Override @Transactional
    public Customer update(Customer customer) {
        var e = mapper.toEntity(customer);
        getEntityManager().merge(e);
        return customer;
    }

    @Override
    public Optional<Customer> findOneById(UUID id) {
        return find("id", id).firstResultOptional().map(mapper::toDomain);
    }

    @Override
    public Customer getById(UUID id) {
        return findOneById(id).orElseThrow(() -> new IllegalArgumentException("customer not found: " + id));
    }

    @Override
    public Optional<Customer> findByEmail(EmailAddress email) {
        return find("email = ?1", email.value()).firstResultOptional().map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(EmailAddress email) {
        return count("email = ?1", email.value()) > 0;
    }

    @Override
    public boolean existsByDocument(String documentDigits) {
        return count("cpf = ?1 OR cnpj = ?1", documentDigits) > 0;
    }
}
