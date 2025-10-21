package org.acme.clientes.adapter.jpa.mapper;

import org.acme.clientes.adapter.jpa.entity.AddressEntity;
import org.acme.clientes.adapter.jpa.entity.CustomerEntity;
import org.acme.clientes.domain.model.aggregate.Customer;
import org.acme.clientes.domain.model.vo.*;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import jakarta.inject.Inject;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Mapper(componentModel = "cdi", uses = { AddressJpaMapper.class }, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class CustomerJpaMapper {

    @Inject
    protected AddressJpaMapper addressMapper;

    @Mapping(target = "id", source = "customerId")
    @Mapping(target = "tenantId", source = "tenantId")
    @Mapping(target = "personType", expression = "java(c.getPersonType().name())")
    @Mapping(target = "fullName", source = "fullName")
    @Mapping(target = "legalName", source = "legalName")
    @Mapping(target = "tradeName", source = "tradeName")
    @Mapping(target = "cpf", expression = "java(c.getCpf() == null ? null : c.getCpf().value())")
    @Mapping(target = "cnpj", expression = "java(c.getCnpj() == null ? null : c.getCnpj().value())")
    @Mapping(target = "birthDate", source = "birthDate")
    @Mapping(target = "foundationDate", source = "foundationDate")
    @Mapping(target = "email", expression = "java(c.getEmail().value())")
    @Mapping(target = "phoneE164", expression = "java(c.getPhone().value())")
    @Mapping(target = "kycStatus", expression = "java(c.getKycStatus().name())")
    @Mapping(target = "kycUpdatedAt", source = "kycUpdatedAt")
    @Mapping(target = "active", source = "active")
    // addresses and audit are handled in @AfterMapping
    public abstract CustomerEntity toEntity(Customer c);

    @AfterMapping
    protected void afterToEntity(Customer c, @MappingTarget CustomerEntity e) {
        // ensure addresses are mapped with tenant applied and back-reference set
        e.clearAddresses();
        if (c.getAddresses() != null) {
            for (var a : c.getAddresses()) {
                AddressEntity ae = addressMapper.toEntity(a, c.getTenantId());
                e.addAddress(ae); // addAddress sets ae.customer = this
            }
        }

        // audit / timestamps defaults (use domain audit if present, otherwise fallback)
        e.setCreatedAt(Optional.ofNullable(c.getAudit()).map(a -> a.createdAt()).orElse(Instant.now()));
        e.setUpdatedAt(Optional.ofNullable(c.getAudit()).map(a -> a.updatedAt()).orElse(Instant.now()));
        e.setCreatedBy(Optional.ofNullable(c.getAudit()).map(a -> a.createdBy()).orElse("system"));
        e.setUpdatedBy(Optional.ofNullable(c.getAudit()).map(a -> a.updatedBy()).orElse("system"));
    }

    public Customer toDomain(CustomerEntity e) {
        if (e == null) return null;

        var person = PersonType.valueOf(e.getPersonType());
        var email = new EmailAddress(e.getEmail());
        var phone = new PhoneE164(e.getPhoneE164());

        List<Address> addrs = e.getAddresses() == null ? List.of() :
                e.getAddresses().stream().map(addressMapper::toDomain).toList();

        if (person == PersonType.PF) {
            return Customer.createPF(
                    e.getTenantId(),
                    e.getFullName(),
                    e.getCpf() == null ? null : new DocumentCpf(e.getCpf()),
                    e.getBirthDate(),
                    email,
                    phone,
                    addrs,
                    "system"
            );
        } else {
            return Customer.createPJ(
                    e.getTenantId(),
                    e.getLegalName(),
                    e.getTradeName(),
                    e.getCnpj() == null ? null : new DocumentCnpj(e.getCnpj()),
                    e.getFoundationDate(),
                    email,
                    phone,
                    addrs,
                    "system"
            );
        }
    }
}
