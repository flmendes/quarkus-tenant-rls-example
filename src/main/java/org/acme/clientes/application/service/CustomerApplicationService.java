package org.acme.clientes.application.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.acme.clientes.application.dto.AddressDTO;
import org.acme.clientes.application.dto.CustomerPFRequest;
import org.acme.clientes.application.dto.CustomerPJRequest;
import org.acme.clientes.application.dto.CustomerResponse;
import org.acme.clientes.application.mapper.CustomerMapper;
import org.acme.clientes.application.usecase.*;
import org.acme.clientes.application.validator.CustomerValidator;
import org.acme.clientes.domain.model.KycStatus;
import org.acme.clientes.domain.model.aggregate.Customer;

import java.util.UUID;

@ApplicationScoped
public class CustomerApplicationService {

    private final RegisterCustomerPF registerPF;
    private final RegisterCustomerPJ registerPJ;
    private final UpdateContacts updateContacts;
    private final ReplaceAddresses replaceAddresses;
    private final SetKycStatus setKycStatus;
    private final DeactivateCustomer deactivateCustomer;

    public CustomerApplicationService(RegisterCustomerPF registerPF,
                                      RegisterCustomerPJ registerPJ,
                                      UpdateContacts updateContacts,
                                      ReplaceAddresses replaceAddresses,
                                      SetKycStatus setKycStatus,
                                      DeactivateCustomer deactivateCustomer) {
        this.registerPF = registerPF;
        this.registerPJ = registerPJ;
        this.updateContacts = updateContacts;
        this.replaceAddresses = replaceAddresses;
        this.setKycStatus = setKycStatus;
        this.deactivateCustomer = deactivateCustomer;
    }

    public CustomerResponse createPF(UUID tenantId, CustomerPFRequest req, String actor) {
        CustomerValidator.validatePF(req);
        Customer c = registerPF.execute(tenantId, req, actor);
        return CustomerMapper.toResponse(c);
    }

    public CustomerResponse createPJ(UUID tenantId, CustomerPJRequest req, String actor) {
        CustomerValidator.validatePJ(req);
        Customer c = registerPJ.execute(tenantId, req, actor);
        return CustomerMapper.toResponse(c);
    }

    public CustomerResponse updateContacts(UUID id, String newEmail, String newPhoneE164, String actor) {
        Customer c = updateContacts.execute(id, newEmail, newPhoneE164, actor);
        return CustomerMapper.toResponse(c);
    }

    public CustomerResponse replaceAddresses(UUID id, java.util.List<AddressDTO> addresses, String actor) {
        Customer c = replaceAddresses.execute(id, addresses, actor);
        return CustomerMapper.toResponse(c);
    }

    public CustomerResponse setKyc(UUID id, KycStatus status, String actor) {
        Customer c = setKycStatus.execute(id, status, actor);
        return CustomerMapper.toResponse(c);
    }

    public void deactivate(UUID id, String actor) {
        deactivateCustomer.execute(id, actor);
    }
}