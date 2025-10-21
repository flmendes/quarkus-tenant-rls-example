package org.acme.clientes.domain.model.vo;

import java.util.Objects;
import java.util.regex.Pattern;

public record EmailAddress(String value) {
    private static final Pattern RX = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public EmailAddress {
        Objects.requireNonNull(value, "email");
        if (!RX.matcher(value).matches()) {
            throw new IllegalArgumentException("email inválido");
        }
    }

    @Override public String toString() { return value; }
}