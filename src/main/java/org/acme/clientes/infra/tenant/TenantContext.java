package org.acme.clientes.infra.tenant;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.spi.CDI;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.UUID;

@ApplicationScoped
public class TenantContext {
    public UUID getTenantId() {
        var principal = (JsonWebToken) CDI.current().select(JsonWebToken.class).get();
        var claim = principal.getClaim("tenant_id");
        return UUID.fromString(String.valueOf(claim));
    }
}

