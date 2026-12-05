package de.gatekeeper.domain;

import java.util.Objects;

public record ValidationRule(FeatureType type, String expectedValue, String explanation) {
    public ValidationRule {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(expectedValue, "expectedValue");
        Objects.requireNonNull(explanation, "explanation");
        if (expectedValue.isBlank()) {
            throw new IllegalArgumentException("expectedValue darf nicht leer sein");
        }
        if (explanation.isBlank()) {
            throw new IllegalArgumentException("explanation darf nicht leer sein");
        }
    }

    public FeatureType getType() {
        return type;
    }

    public String getExpectedValue() {
        return expectedValue;
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean validate(TicketFeature feature) {
        Objects.requireNonNull(feature, "feature");
        if (feature.type() != type) {
            return false;
        }
        return "*".equals(expectedValue) || expectedValue.equalsIgnoreCase(feature.value());
    }
}
