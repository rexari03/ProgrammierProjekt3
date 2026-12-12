package de.gatekeeper.domain;

import java.util.Objects;

public record ControlCase(
        Fan fan,
        Ticket ticket,
        String dialog,
        String explanation,
        boolean socialEngineering) {
    public ControlCase {
        Objects.requireNonNull(fan, "fan");
        Objects.requireNonNull(ticket, "ticket");
        DomainChecks.requireText(dialog, "dialog");
        DomainChecks.requireText(explanation, "explanation");
    }

    public ControlCase(Fan fan, Ticket ticket) {
        this(fan, ticket, "Hier ist mein Ticket!", "Ticketmerkmale gemäß Stufenregeln prüfen.", false);
    }
}
