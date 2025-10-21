package org.acme.clientes.domain.repository;


import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.model.vo.EmailAddress;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepositoryPort {

    Customer save(Customer customer);
    Customer update(Customer customer);
    Optional<Customer> findOneById(UUID id);
    Customer getById(UUID id); // lança exceção de domínio se não existir
    Optional<Customer> findByEmail(EmailAddress email);

    boolean existsByEmail(EmailAddress email);
    boolean existsByDocument(String documentDigits); // CPF/CNPJ somente dígitos
}

