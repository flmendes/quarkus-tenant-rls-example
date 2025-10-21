package org.acme.clientes.domain.model.vo;

import java.util.Objects;
import java.util.regex.Pattern;

/** E.164: +<country><number> (ex.: +5511999998888) */
public record PhoneE164(String value) {
    private static final Pattern RX = Pattern.compile("^\\+[1-9]\\d{7,14}$");

    public PhoneE164 {
        Objects.requireNonNull(value, "phone");
        if (!RX.matcher(value).matches()) {
            throw new IllegalArgumentException("telefone inválido (esperado E.164)");
        }
    }

    @Override public String toString() { return value; }
}