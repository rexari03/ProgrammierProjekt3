package de.gatekeeper.domain;

import java.util.List;
import java.util.Objects;

public record Ticket(List<TicketFeature> features, boolean causesTerminalDisruption) {
    public Ticket {
        features = List.copyOf(features);
        if (features.isEmpty()) {
            throw new IllegalArgumentException("features darf nicht leer sein");
        }
    }

    public Ticket(List<TicketFeature> features) {
        this(features, false);
    }

    public TicketFeature getFeature(FeatureType type) {
        Objects.requireNonNull(type, "type");
        return features.stream()
                .filter(feature -> feature.type() == type)
                .findFirst()
                .orElse(null);
    }
}
