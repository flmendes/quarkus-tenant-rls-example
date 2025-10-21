package org.acme.clientes.adapter.kafka;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public final class HashingUtils {
    private HashingUtils(){}

    public static String sha256Base64(String s) {
        try {
            var d = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(d.digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("hash error", e);
        }
    }
}
