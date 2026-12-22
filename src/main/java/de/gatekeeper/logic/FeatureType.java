package de.gatekeeper.logic;

public enum FeatureType {
    EVENT("Event", "Event"),
    DATE("Datum", "Datum"),
    BARCODE_QR_CODE("Barcode", "Code-Start"),
    SENDER("Absender", "Absender"),
    URL("URL", "Link-Start"),
    SECURITY_FEATURE("Sicherheit", "Sicherheit");

    private final String displayName;
    private final String referenceLabel;

    FeatureType(String displayName, String referenceLabel) {
        this.displayName = displayName;
        this.referenceLabel = referenceLabel;
    }

    public String displayName() {
        return displayName;
    }

    public String referenceLabel() {
        return referenceLabel;
    }
}
