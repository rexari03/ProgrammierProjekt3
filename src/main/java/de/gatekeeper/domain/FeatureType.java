package de.gatekeeper.domain;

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

    public String getDisplayName() {
        return displayName;
    }

    public String getReferenceLabel() {
        return referenceLabel;
    }
}
