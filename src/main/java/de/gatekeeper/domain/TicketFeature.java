package de.gatekeeper.domain;

import java.util.Objects;

public record TicketFeature(FeatureType type, String value) {
    public TicketFeature {
        Objects.requireNonNull(type, "type");
        DomainChecks.requireText(value, "value");
    }
}
