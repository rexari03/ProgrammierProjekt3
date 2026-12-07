package de.gatekeeper.domain;

import java.util.Objects;

public record ControlCase(Fan fan, Ticket ticket) {
    public ControlCase {
        Objects.requireNonNull(fan, "fan");
        Objects.requireNonNull(ticket, "ticket");
    }
}
