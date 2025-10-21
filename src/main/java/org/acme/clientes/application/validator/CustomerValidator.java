package org.acme.clientes.application.validator;


import org.acme.clientes.application.dto.CustomerPFRequest;
import org.acme.clientes.application.dto.CustomerPJRequest;

public final class CustomerValidator {
    private CustomerValidator(){}

    public static void validatePF(CustomerPFRequest r) {
        if (r == null) throw new IllegalArgumentException("request obrigatório");
        if (r.fullName() == null || r.fullName().length() < 3 || r.fullName().length() > 150)
            throw new IllegalArgumentException("fullName inválido");
        if (r.cpf() == null || r.cpf().isBlank())
            throw new IllegalArgumentException("cpf obrigatório");
        if (r.birthDate() == null)
            throw new IllegalArgumentException("birthDate obrigatório");
        if (r.email() == null || r.email().isBlank())
            throw new IllegalArgumentException("email obrigatório");
        if (r.phoneE164() == null || r.phoneE164().isBlank())
            throw new IllegalArgumentException("phone obrigatório");
    }

    public static void validatePJ(CustomerPJRequest r) {
        if (r == null) throw new IllegalArgumentException("request obrigatório");
        if (r.legalName() == null || r.legalName().length() < 3 || r.legalName().length() > 150)
            throw new IllegalArgumentException("legalName inválido");
        if (r.cnpj() == null || r.cnpj().isBlank())
            throw new IllegalArgumentException("cnpj obrigatório");
        if (r.foundationDate() == null)
            throw new IllegalArgumentException("foundationDate obrigatório");
        if (r.email() == null || r.email().isBlank())
            throw new IllegalArgumentException("email obrigatório");
        if (r.phoneE164() == null || r.phoneE164().isBlank())
            throw new IllegalArgumentException("phone obrigatório");
    }
}

