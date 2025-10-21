package org.acme.clientes.application.dto;

import java.time.LocalDate;
import java.util.List;

public record CustomerPJRequest(
        String legalName,
        String tradeName,
        String cnpj,
        LocalDate foundationDate,
        String email,
        String phoneE164,
        List<AddressDTO> addresses
) {}