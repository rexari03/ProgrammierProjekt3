package de.gatekeeper.domain;

public record Fan(String name) {
    public Fan {
        DomainChecks.requireText(name, "name");
    }

    public Fan() {
        this("Unbekannter Fan");
    }
}
