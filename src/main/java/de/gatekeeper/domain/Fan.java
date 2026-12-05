package de.gatekeeper.domain;

import java.util.Objects;

public final class Fan {
    private final String name;

    public Fan() {
        this("Unbekannter Fan");
    }

    public Fan(String name) {
        this.name = requireText(name, "name");
    }

    public String name() {
        return name;
    }

    public String getName() {
        return name;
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
