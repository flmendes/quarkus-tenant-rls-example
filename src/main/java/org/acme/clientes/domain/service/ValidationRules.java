package org.acme.clientes.domain.service;


import org.acme.clientes.domain.model.vo.EmailAddress;
import org.acme.clientes.domain.model.vo.PhoneE164;

import java.util.Objects;

public final class ValidationRules {
    private ValidationRules() {}

    public static void validateEmail(EmailAddress email) {
        Objects.requireNonNull(email, "email");
        // EmailAddress já valida formato — regra extra futura (MX, domínio bloqueado etc.)
    }

    public static void validatePhone(PhoneE164 phone) {
        Objects.requireNonNull(phone, "phone");
        // PhoneE164 já valida E.164 — regras extras por país podem ser adicionadas aqui.
    }
}

