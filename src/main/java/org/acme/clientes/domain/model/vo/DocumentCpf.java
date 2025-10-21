package org.acme.clientes.domain.model.vo;

import java.util.Objects;

public record DocumentCpf(String value) {
    public DocumentCpf {
        Objects.requireNonNull(value, "cpf");
        var digits = value.replaceAll("\\D", "");
        if (digits.length() != 11 || isSeq(digits) || !checkDigits(digits)) {
            throw new IllegalArgumentException("CPF inválido");
        }
        value = digits;
    }

    private static boolean isSeq(String d) { return d.chars().distinct().count() == 1; }

    private static boolean checkDigits(String d) {
        int v1 = 0, v2 = 0;
        for (int i = 0; i < 9; i++) {
            int n = d.charAt(i) - '0';
            v1 += n * (10 - i);
            v2 += n * (11 - i);
        }
        int dv1 = (v1 * 10) % 11; if (dv1 == 10) dv1 = 0;
        v2 += dv1 * 2;
        int dv2 = (v2 * 10) % 11; if (dv2 == 10) dv2 = 0;
        return dv1 == (d.charAt(9) - '0') && dv2 == (d.charAt(10) - '0');
    }

    @Override public String toString() { return value; }
}
