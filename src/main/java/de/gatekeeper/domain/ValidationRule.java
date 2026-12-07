package de.gatekeeper.domain;

import java.util.Objects;

public record ValidationRule(FeatureType type, String expectedValue, String explanation) {
    public ValidationRule {
        Objects.requireNonNull(type, "type");
        DomainChecks.requireText(expectedValue, "expectedValue");
        DomainChecks.requireText(explanation, "explanation");
    }

    public boolean validate(TicketFeature feature) {
        Objects.requireNonNull(feature, "feature");
        if (feature.type() != type) {
            return false;
        }
        return "*".equals(expectedValue) || expectedValue.equalsIgnoreCase(feature.value());
    }
}
