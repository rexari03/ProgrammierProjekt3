package de.gatekeeper.domain;

import java.util.Objects;

/**
 * Gemeinsame Validierungshilfen für unveränderliche Domain-Wertobjekte.
 */
final class DomainChecks {
    private DomainChecks() {
    }

    static String requireText(String value, String parameterName) {
        Objects.requireNonNull(value, parameterName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " darf nicht leer sein");
        }
        return value;
    }

    static int requireNonNegative(int value, String parameterName) {
        if (value < 0) {
            throw new IllegalArgumentException(parameterName + " darf nicht negativ sein");
        }
        return value;
    }
}
