package de.gatekeeper.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Ticket {
    private final boolean causesTerminalDisruption;
    private final List<TicketFeature> features;

    public Ticket(List<TicketFeature> features) {
        this(features, false);
    }

    public Ticket(List<TicketFeature> features, boolean causesTerminalDisruption) {
        Objects.requireNonNull(features, "features");
        if (features.isEmpty()) {
            throw new IllegalArgumentException("features darf nicht leer sein");
        }
        var copy = new ArrayList<TicketFeature>(features.size());
        for (TicketFeature feature : features) {
            copy.add(Objects.requireNonNull(feature, "feature"));
        }
        this.features = List.copyOf(copy);
        this.causesTerminalDisruption = causesTerminalDisruption;
    }

    public Ticket(boolean causesTerminalDisruption, List<TicketFeature> features) {
        this(features, causesTerminalDisruption);
    }

    public boolean causesTerminalDisruption() {
        return causesTerminalDisruption;
    }

    public boolean isCausesTerminalDisruption() {
        return causesTerminalDisruption;
    }

    public boolean getCausesTerminalDisruption() {
        return causesTerminalDisruption;
    }

    public List<TicketFeature> getFeatures() {
        return features;
    }

    public List<TicketFeature> features() {
        return features;
    }

    public TicketFeature getFeature(FeatureType type) {
        Objects.requireNonNull(type, "type");
        for (TicketFeature feature : features) {
            if (feature.type() == type) {
                return feature;
            }
        }
        return null;
    }
}
