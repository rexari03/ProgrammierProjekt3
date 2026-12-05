package de.gatekeeper.domain;

import java.util.Objects;

public final class Fan {
    private final String name;
    private final String dialogue;
    private final String hint;

    public Fan() {
        this("Unbekannter Fan");
    }

    public Fan(String name) {
        this(name, "Hallo! Hier ist mein Ticket.", "Prüfe die Angaben in Ruhe.");
    }

    public Fan(String name, String dialogue, String hint) {
        this.name = requireText(name, "name");
        this.dialogue = requireText(dialogue, "dialogue");
        this.hint = requireText(hint, "hint");
    }

    public String name() {
        return name;
    }

    public String dialogue() {
        return dialogue;
    }

    public String hint() {
        return hint;
    }

    public String getName() {
        return name;
    }

    public String getDialogue() {
        return dialogue;
    }

    public String getHint() {
        return hint;
    }

    private static String requireText(String value, String parameterName) {
        Objects.requireNonNull(value, parameterName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " darf nicht leer sein");
        }
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Fan fan && name.equals(fan.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return "Fan[" + name + "]";
    }
}
