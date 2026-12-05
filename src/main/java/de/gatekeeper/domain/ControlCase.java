package de.gatekeeper.domain;

import java.util.Objects;

public final class ControlCase {
    private final Fan fan;
    private final Ticket ticket;

    public ControlCase(Fan fan, Ticket ticket) {
        this.fan = Objects.requireNonNull(fan, "fan");
        this.ticket = Objects.requireNonNull(ticket, "ticket");
    }

    public Fan fan() {
        return fan;
    }

    public Ticket ticket() {
        return ticket;
    }

    public Fan getFan() {
        return fan;
    }

    public Ticket getTicket() {
        return ticket;
    }
}
