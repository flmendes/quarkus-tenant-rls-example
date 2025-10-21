package org.acme.clientes.application.dto;

public record AddressDTO(
        String type,     // home|billing|business
        String street,
        String number,
        String city,
        String state,
        String zip,
        String country   // ISO-2
) {}
