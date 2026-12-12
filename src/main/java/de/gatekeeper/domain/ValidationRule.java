package de.gatekeeper.domain;

import java.util.Locale;
import java.util.Objects;

public record ValidationRule(FeatureType type, String expectedValue, String explanation) {
    private static final String PREFIX_MARKER = "prefix:";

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
        if ("*".equals(expectedValue)) {
            return true;
        }
        if (expectedValue.startsWith(PREFIX_MARKER)) {
            String prefix = expectedValue.substring(PREFIX_MARKER.length()).toLowerCase(Locale.ROOT);
            String value = feature.value().trim().toLowerCase(Locale.ROOT);
            return value.startsWith(prefix) && value.length() > prefix.length();
        }
        return expectedValue.equalsIgnoreCase(feature.value().trim());
    }
}
