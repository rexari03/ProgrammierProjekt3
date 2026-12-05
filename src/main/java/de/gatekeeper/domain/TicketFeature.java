package de.gatekeeper.domain;

import java.util.Objects;

public record TicketFeature(FeatureType type, String value) {
    public TicketFeature {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("value darf nicht leer sein");
        }
    }

    public FeatureType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }
}
