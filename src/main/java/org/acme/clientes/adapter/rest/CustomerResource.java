package org.acme.clientes.adapter.rest;




import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

import org.acme.clientes.application.dto.AddressDTO;
import org.acme.clientes.application.dto.CustomerPFRequest;
import org.acme.clientes.application.dto.CustomerPJRequest;
import org.acme.clientes.application.dto.CustomerResponse;
import org.acme.clientes.application.service.CustomerApplicationService;
import org.acme.clientes.domain.model.KycStatus;
import org.acme.clientes.infra.tenant.TenantContext;

import java.net.URI;
import java.util.UUID;

@Path("/v1/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

    private final CustomerApplicationService app;
    private final TenantContext tenant;

    @Context SecurityContext security; // actor do JWT (preferred_username, sub, etc.)

    public CustomerResource(CustomerApplicationService app, TenantContext tenant) {
        this.app = app;
        this.tenant = tenant;
    }

    private String actor() { return security.getUserPrincipal() != null ? security.getUserPrincipal().getName() : "system"; }

    @POST @Path("/pf")
    @Transactional
    public Response createPF(CustomerPFRequest req, @Context UriInfo uri) {
        // tenant_id vem do JWT via filtro/infra que seta RLS (não do header do cliente)
        UUID tenantId = tenant.getTenantId(); // utilitário simples que lê claim e retorna um ThreadLocal<UUID>
        var resp = app.createPF(tenantId, req, actor());
        URI location = uri.getAbsolutePathBuilder().path(resp.customerId().toString()).build();
        return Response.created(location).entity(resp).build();
    }

    @POST @Path("/pj")
    @Transactional
    public Response createPJ(CustomerPJRequest req, @Context UriInfo uri) {
        UUID tenantId = tenant.getTenantId();
        var resp = app.createPJ(tenantId, req, actor());
        URI location = uri.getAbsolutePathBuilder().path(resp.customerId().toString()).build();
        return Response.created(location).entity(resp).build();
    }

    @PATCH @Path("/{id}/contacts")
    @Transactional
    public CustomerResponse updateContacts(@PathParam("id") UUID id, UpdateContactsHttpRequest body) {
        return app.updateContacts(id, body.email(), body.phoneE164(), actor());
    }

    @PUT @Path("/{id}/addresses")
    @Transactional
    public CustomerResponse replaceAddresses(@PathParam("id") UUID id, java.util.List<AddressDTO> addresses) {
        return app.replaceAddresses(id, addresses, actor());
    }

    @POST @Path("/{id}/kyc/{status}")
    @Transactional
    public CustomerResponse setKyc(@PathParam("id") UUID id, @PathParam("status") String status) {
        return app.setKyc(id, KycStatus.valueOf(status.toUpperCase()), actor());
    }

    @POST @Path("/{id}/deactivate")
    @Transactional
    public Response deactivate(@PathParam("id") UUID id) {
        app.deactivate(id, actor());
        return Response.noContent().build();
    }

    // --- DTO HTTP local para PATCH contacts ---
    public record UpdateContactsHttpRequest(String email, String phoneE164) {}

}

