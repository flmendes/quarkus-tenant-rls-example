package org.acme.clientes.application.dto;

import java.time.LocalDate;
import java.util.List;

public record CustomerPFRequest(
        String fullName,
        String cpf,
        LocalDate birthDate,
        String email,
        String phoneE164,
        List<AddressDTO> addresses
) {}
