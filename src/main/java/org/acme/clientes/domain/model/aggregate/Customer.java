package org.acme.clientes.domain.model.aggregate;


import org.acme.clientes.domain.model.KycStatus;
import org.acme.clientes.domain.model.audit.AuditInfo;
import org.acme.clientes.domain.model.vo.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static java.util.Objects.requireNonNull;

/**
 * Aggregate Root: Customer
 * Observação: Domínio puro (sem anotações/frameworks). Tenant é parte do estado de negócio.
 */
public final class Customer {
    private final UUID customerId;
    private final UUID tenantId;

    private PersonType personType;

    // PF
    private String fullName;
    private DocumentCpf cpf;
    private LocalDate birthDate;

    // PJ
    private String legalName;
    private String tradeName;
    private DocumentCnpj cnpj;
    private LocalDate foundationDate;

    // Contato
    private EmailAddress email;
    private PhoneE164 phone;

    // Endereços
    private final List<Address> addresses;

    // KYC
    private KycStatus kycStatus;
    private Instant kycUpdatedAt;

    // Audit/Status
    private boolean active;
    private AuditInfo audit;

    private Customer(UUID customerId,
                     UUID tenantId,
                     PersonType personType,
                     String fullName,
                     DocumentCpf cpf,
                     LocalDate birthDate,
                     String legalName,
                     String tradeName,
                     DocumentCnpj cnpj,
                     LocalDate foundationDate,
                     EmailAddress email,
                     PhoneE164 phone,
                     List<Address> addresses,
                     KycStatus kycStatus,
                     Instant kycUpdatedAt,
                     boolean active,
                     AuditInfo audit) {

        this.customerId = requireNonNull(customerId, "customerId");
        this.tenantId = requireNonNull(tenantId, "tenantId");
        this.personType = requireNonNull(personType, "personType");
        this.fullName = fullName;
        this.cpf = cpf;
        this.birthDate = birthDate;
        this.legalName = legalName;
        this.tradeName = tradeName;
        this.cnpj = cnpj;
        this.foundationDate = foundationDate;
        this.email = requireNonNull(email, "email");
        this.phone = requireNonNull(phone, "phone");
        this.addresses = new ArrayList<>(Optional.ofNullable(addresses).orElseGet(List::of));
        this.kycStatus = Optional.ofNullable(kycStatus).orElse(KycStatus.PENDING);
        this.kycUpdatedAt = Optional.ofNullable(kycUpdatedAt).orElse(Instant.now());
        this.active = active;
        this.audit = Optional.ofNullable(audit).orElseGet(AuditInfo::systemCreated);

        validateInvariant();
    }

    public static Customer createPF(UUID tenantId,
                                    String fullName,
                                    DocumentCpf cpf,
                                    LocalDate birthDate,
                                    EmailAddress email,
                                    PhoneE164 phone,
                                    List<Address> addresses,
                                    String actor) {
        requireNonNull(tenantId, "tenantId");
        requireNonNull(fullName, "fullName");
        requireNonNull(cpf, "cpf");
        requireNonNull(birthDate, "birthDate");
        requireNonNull(email, "email");
        requireNonNull(phone, "phone");

        return new Customer(
                UUID.randomUUID(),
                tenantId,
                PersonType.PF,
                fullName,
                cpf,
                birthDate,
                null, null, null, null,
                email, phone, addresses,
                KycStatus.PENDING, Instant.now(),
                true,
                AuditInfo.createdBy(actor)
        );
    }

    public static Customer createPJ(UUID tenantId,
                                    String legalName,
                                    String tradeName,
                                    DocumentCnpj cnpj,
                                    LocalDate foundationDate,
                                    EmailAddress email,
                                    PhoneE164 phone,
                                    List<Address> addresses,
                                    String actor) {
        requireNonNull(tenantId, "tenantId");
        requireNonNull(legalName, "legalName");
        requireNonNull(cnpj, "cnpj");
        requireNonNull(foundationDate, "foundationDate");
        requireNonNull(email, "email");
        requireNonNull(phone, "phone");

        return new Customer(
                UUID.randomUUID(),
                tenantId,
                PersonType.PJ,
                null, null, null,
                legalName, tradeName, cnpj, foundationDate,
                email, phone, addresses,
                KycStatus.PENDING, Instant.now(),
                true,
                AuditInfo.createdBy(actor)
        );
    }

    private void validateInvariant() {
        // Person-type specific
        if (personType == PersonType.PF) {
            if (fullName == null || fullName.length() < 3 || fullName.length() > 150)
                throw new IllegalArgumentException("fullName inválido");
            if (cpf == null) throw new IllegalArgumentException("CPF obrigatório");
        } else {
            if (legalName == null || legalName.length() < 3 || legalName.length() > 150)
                throw new IllegalArgumentException("legalName inválido");
            if (cnpj == null) throw new IllegalArgumentException("CNPJ obrigatório");
        }
        // Contatos
        if (email == null) throw new IllegalArgumentException("email obrigatório");
        if (phone == null) throw new IllegalArgumentException("telefone obrigatório");
    }

    // Comportamentos do agregado
    public void updateContacts(EmailAddress newEmail, PhoneE164 newPhone, String actor) {
        this.email = requireNonNull(newEmail);
        this.phone = requireNonNull(newPhone);
        touchAudit(actor);
    }

    public void replaceAddresses(List<Address> newAddresses, String actor) {
        this.addresses.clear();
        if (newAddresses != null) this.addresses.addAll(newAddresses);
        touchAudit(actor);
    }

    public void setKycStatus(KycStatus status, String actor) {
        this.kycStatus = requireNonNull(status);
        this.kycUpdatedAt = Instant.now();
        touchAudit(actor);
    }

    public void deactivate(String actor) {
        this.active = false;
        touchAudit(actor);
    }

    private void touchAudit(String actor) {
        this.audit = audit.touch(actor);
    }

    // Getters apenas (imutabilidade externa)
    public UUID getCustomerId() { return customerId; }
    public UUID getTenantId() { return tenantId; }
    public PersonType getPersonType() { return personType; }
    public String getFullName() { return fullName; }
    public DocumentCpf getCpf() { return cpf; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getLegalName() { return legalName; }
    public String getTradeName() { return tradeName; }
    public DocumentCnpj getCnpj() { return cnpj; }
    public LocalDate getFoundationDate() { return foundationDate; }
    public EmailAddress getEmail() { return email; }
    public PhoneE164 getPhone() { return phone; }
    public List<Address> getAddresses() { return List.copyOf(addresses); }
    public KycStatus getKycStatus() { return kycStatus; }
    public Instant getKycUpdatedAt() { return kycUpdatedAt; }
    public boolean isActive() { return active; }
    public AuditInfo getAudit() { return audit; }
}
