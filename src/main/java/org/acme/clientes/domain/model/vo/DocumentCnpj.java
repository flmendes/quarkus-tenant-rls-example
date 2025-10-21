package org.acme.clientes.domain.model.vo;


import java.util.Objects;

public record DocumentCnpj(String value) {
    public DocumentCnpj {
        Objects.requireNonNull(value, "cnpj");
        var d = value.replaceAll("\\D", "");
        if (d.length() != 14 || isSeq(d) || !checkDigits(d)) {
            throw new IllegalArgumentException("CNPJ inválido");
        }
        value = d;
    }

    private static boolean isSeq(String d) { return d.chars().distinct().count() == 1; }

    private static boolean checkDigits(String d) {
        int[] w1 = {5,4,3,2,9,8,7,6,5,4,3,2};
        int[] w2 = {6,5,4,3,2,9,8,7,6,5,4,3,2};
        int s1 = 0, s2 = 0;
        for (int i = 0; i < 12; i++) s1 += (d.charAt(i)-'0') * w1[i];
        int dv1 = s1 % 11; dv1 = dv1 < 2 ? 0 : 11 - dv1;
        for (int i = 0; i < 12; i++) s2 += (d.charAt(i)-'0') * w2[i];
        s2 += dv1 * w2[12];
        int dv2 = s2 % 11; dv2 = dv2 < 2 ? 0 : 11 - dv2;
        return dv1 == (d.charAt(12)-'0') && dv2 == (d.charAt(13)-'0');
    }

    @Override public String toString() { return value; }
}
