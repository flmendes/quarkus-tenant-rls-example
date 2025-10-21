package org.acme.clientes.application.dto;

import jakarta.json.stream.JsonGenerator;
import jakarta.json.bind.serializer.JsonbSerializer;
import jakarta.json.bind.serializer.SerializationContext;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class CustomerResponseSerializer implements JsonbSerializer<CustomerResponse> {

    @Override
    public void serialize(CustomerResponse cr, JsonGenerator gen, SerializationContext ctx) {
        if (cr == null) {
            gen.writeNull();
            return;
        }

        gen.writeStartObject();

        // Simple scalar fields
        if (cr.customerId() != null) gen.write("customerId", cr.customerId().toString());
        if (cr.tenantId() != null) gen.write("tenantId", cr.tenantId().toString());
        if (cr.personType() != null) gen.write("personType", cr.personType());
        if (cr.fullName() != null) gen.write("fullName", cr.fullName());
        if (cr.legalName() != null) gen.write("legalName", cr.legalName());
        if (cr.tradeName() != null) gen.write("tradeName", cr.tradeName());
        if (cr.documentMasked() != null) gen.write("documentMasked", cr.documentMasked());

        // Conditional field name for birthOrFoundationDate
        String personType = cr.personType();
        LocalDate date = cr.birthOrFoundationDate();
        if ("PF".equalsIgnoreCase(personType)) {
            if (date != null) gen.write("birthDate", date.toString());
            else gen.writeNull("birthDate");
        } else {
            if (date != null) gen.write("foundationDate", date.toString());
            else gen.writeNull("foundationDate");
        }

        if (cr.email() != null) gen.write("email", cr.email());
        if (cr.phoneE164() != null) gen.write("phoneE164", cr.phoneE164());

        // addresses array
        gen.writeStartArray("addresses");
        List<AddressDTO> addrs = cr.addresses();
        if (addrs != null) {
            for (AddressDTO a : addrs) {
                // Delegate serialization of AddressDTO to the context
                ctx.serialize(a, gen);
            }
        }
        gen.writeEnd();

        if (cr.kycStatus() != null) gen.write("kycStatus", cr.kycStatus());
        Instant kycUpdated = cr.kycUpdatedAt();
        if (kycUpdated != null) gen.write("kycUpdatedAt", kycUpdated.toString());
        gen.write("active", cr.active());

        gen.writeEnd();
    }
}

