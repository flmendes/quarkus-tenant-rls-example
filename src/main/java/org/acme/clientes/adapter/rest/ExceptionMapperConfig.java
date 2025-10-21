package org.acme.clientes.adapter.rest;


import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.*;
import org.acme.clientes.domain.exception.DuplicateResourceException;
import org.acme.clientes.domain.exception.ValidationException;

@Provider
public class ExceptionMapperConfig implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable ex) {
        int code = switch (ex) {
            case DuplicateResourceException e -> 409;
            case ValidationException e -> 400;
            case IllegalArgumentException e -> 400;
            default -> 500;
        };
        var body = new ErrorBody(code, ex.getClass().getSimpleName(), ex.getMessage());
        return Response.status(code).type(MediaType.APPLICATION_JSON).entity(body).build();
    }

    public record ErrorBody(int status, String error, String message) {}
}

