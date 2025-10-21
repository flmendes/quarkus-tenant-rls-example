package org.acme.clientes.adapter.jpa.mapper;

import org.acme.clientes.adapter.jpa.entity.AddressEntity;
import org.acme.clientes.domain.model.vo.Address;
import org.acme.clientes.domain.model.vo.AddressType;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "cdi", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class AddressJpaMapper {

    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())")
    @Mapping(target = "tenantId", source = "tenantId")
    @Mapping(target = "type", expression = "java(address.type().name().toLowerCase())")
    @Mapping(target = "street", source = "address.street")
    @Mapping(target = "number", source = "address.number")
    @Mapping(target = "city", source = "address.city")
    @Mapping(target = "state", source = "address.state")
    @Mapping(target = "zip", source = "address.zip")
    @Mapping(target = "country", source = "address.country")
    public abstract AddressEntity toEntity(Address address, java.util.UUID tenantId);

    @AfterMapping
    protected void afterToEntity(Address address, @MappingTarget AddressEntity ae, java.util.UUID tenantId) {
        if (ae.getId() == null) ae.setId(java.util.UUID.randomUUID());
        ae.setTenantId(tenantId);
    }

    public Address toDomain(AddressEntity ae) {
        if (ae == null) return null;
        return new Address(
                AddressType.valueOf(ae.getType().toUpperCase()),
                ae.getStreet(), ae.getNumber(), ae.getCity(), ae.getState(), ae.getZip(), ae.getCountry()
        );
    }
}
