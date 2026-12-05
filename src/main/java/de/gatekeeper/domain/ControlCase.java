package de.gatekeeper.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ControlCase {
    private final Fan fan;
    private final Ticket ticket;
    private final List<ValidationRule> validationRules;
    private final ControlCaseCategory category;
    private final String decisionExplanation;

    public ControlCase(Fan fan, Ticket ticket) {
        this(fan, ticket, List.of(), ControlCaseCategory.UNCLASSIFIED,
                "Prüfe alle Angaben auf dem Ticket.");
    }

    public ControlCase(Fan fan, Ticket ticket, List<ValidationRule> validationRules,
                       ControlCaseCategory category, String decisionExplanation) {
        this.fan = Objects.requireNonNull(fan, "fan");
        this.ticket = Objects.requireNonNull(ticket, "ticket");
        Objects.requireNonNull(validationRules, "validationRules");
        var copy = new ArrayList<ValidationRule>(validationRules.size());
        for (ValidationRule rule : validationRules) {
            copy.add(Objects.requireNonNull(rule, "validationRule"));
        }
        this.validationRules = List.copyOf(copy);
        this.category = Objects.requireNonNull(category, "category");
        this.decisionExplanation = requireText(decisionExplanation, "decisionExplanation");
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

    public List<ValidationRule> validationRules() {
        return validationRules;
    }

    public List<ValidationRule> getValidationRules() {
        return validationRules;
    }

    public ControlCaseCategory category() {
        return category;
    }

    public ControlCaseCategory getCategory() {
        return category;
    }

    public String decisionExplanation() {
        return decisionExplanation;
    }

    public String getDecisionExplanation() {
        return decisionExplanation;
    }

    private static String requireText(String value, String parameterName) {
        Objects.requireNonNull(value, parameterName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " darf nicht leer sein");
        }
        return value;
    }
}
