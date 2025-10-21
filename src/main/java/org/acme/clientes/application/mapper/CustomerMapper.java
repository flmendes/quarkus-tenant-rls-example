package org.acme.clientes.application.mapper;


import org.acme.clientes.application.dto.AddressDTO;
import org.acme.clientes.application.dto.CustomerResponse;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.model.vo.*;

import java.util.List;

public final class CustomerMapper {

    private CustomerMapper(){}

    public static EmailAddress toEmail(String v) { return new EmailAddress(v); }
    public static PhoneE164 toPhone(String v) { return new PhoneE164(v); }
    public static DocumentCpf toCpf(String v) { return new DocumentCpf(v); }
    public static DocumentCnpj toCnpj(String v) { return new DocumentCnpj(v); }

    public static List<Address> toAddresses(List<AddressDTO> dtos) {
        return dtos == null ? List.of() :
                dtos.stream().map(d -> new Address(
                        AddressType.valueOf(d.type().toUpperCase()),
                        d.street(), d.number(), d.city(), d.state(), d.zip(), d.country()
                )).toList();
    }

    public static CustomerResponse toResponse(Customer c) {
        String docMasked = c.getPersonType() == PersonType.PF
                ? maskRight(c.getCpf() != null ? c.getCpf().value() : "", 4)
                : maskRight(c.getCnpj() != null ? c.getCnpj().value() : "", 4);

        var addrs = c.getAddresses().stream().map(a ->
                new AddressDTO(a.type().name().toLowerCase(), a.street(), a.number(), a.city(), a.state(), a.zip(), a.country())
        ).toList();

        return new CustomerResponse(
                c.getCustomerId(),
                c.getTenantId(),
                c.getPersonType().name(),
                c.getFullName(),
                c.getLegalName(),
                c.getTradeName(),
                docMasked,
                c.getPersonType() == PersonType.PF ? c.getBirthDate() : c.getFoundationDate(),
                c.getEmail().value(),
                c.getPhone().value(),
                addrs,
                c.getKycStatus().name(),
                c.getKycUpdatedAt(),
                c.isActive()
        );
    }

    private static String maskRight(String s, int n) {
        if (s == null || s.isBlank()) return "";
        int keep = Math.min(n, s.length());
        return "*".repeat(s.length() - keep) + s.substring(s.length() - keep);
    }
}

