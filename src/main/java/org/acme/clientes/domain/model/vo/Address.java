package org.acme.clientes.domain.model.vo;

import java.util.Objects;

public record Address(
        AddressType type,
        String street,
        String number,
        String city,
        String state,
        String zip,
        String country // ISO-2 (ex.: "BR")
) {
    public Address {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(street, "street");
        Objects.requireNonNull(city, "city");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(zip, "zip");
        if (country == null || country.length() != 2) {
            throw new IllegalArgumentException("country deve ser ISO-2");
        }
    }
}
