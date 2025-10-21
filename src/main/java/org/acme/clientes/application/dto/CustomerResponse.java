package org.acme.clientes.application.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.json.bind.annotation.JsonbTypeSerializer;

@JsonbTypeSerializer(CustomerResponseSerializer.class)
public record CustomerResponse(
        UUID customerId,
        UUID tenantId,
        String personType,     // PF|PJ
        String fullName,
        String legalName,
        String tradeName,
        String documentMasked, // ***1234 (evitar PII em claro)
        LocalDate birthOrFoundationDate,
        String email,
        String phoneE164,
        List<AddressDTO> addresses,
        String kycStatus,
        Instant kycUpdatedAt,
        boolean active
) {}