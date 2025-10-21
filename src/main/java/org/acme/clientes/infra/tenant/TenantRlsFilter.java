package org.acme.clientes.infra.tenant;


import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import org.hibernate.Session;

@Provider
@Priority(Priorities.AUTHENTICATION + 1)
public class TenantRlsFilter implements ContainerRequestFilter {

    @Inject
    EntityManager em;

    @Inject
    TenantContext tenant;

    @Override
    @Transactional
    public void filter(ContainerRequestContext ctx) {
        var id = tenant.getTenantId().toString();
        em.unwrap(Session.class).doWork(con -> {
            try (var st = con.createStatement()) {
                st.execute("set local app.tenant_id = '" + id + "'"); // escopo da tx
            }
        });
    }
}
