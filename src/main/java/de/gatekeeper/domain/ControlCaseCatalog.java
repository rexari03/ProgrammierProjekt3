package de.gatekeeper.domain;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ControlCaseCatalog {
    private static final Map<GameStage, List<ControlCase>> CASES = Map.of(
            GameStage.OBERLIGA, oberligaCases(),
            GameStage.REGIONALLIGA, regionalligaCases(),
            GameStage.BUNDESLIGA, bundesligaCases());

    private ControlCaseCatalog() {
    }

    public static List<ControlCase> forStage(GameStage stage) {
        return CASES.get(Objects.requireNonNull(stage, "stage"));
    }

    private static List<ControlCase> oberligaCases() {
        return List.of(
                create(GameStage.OBERLIGA, 1, "Mila", "Ich freue mich auf das Pokalspiel!",
                        "Stimmen Event, Datum und QR-Code?", ControlCaseCategory.VALID_TICKET,
                        "Alle drei Angaben passen zum Pokalspiel.", null, null),
                create(GameStage.OBERLIGA, 2, "Ben", "Auf meinem Ticket steht der 23. Mai.",
                        "Vergleiche das Datum mit dem Spielplan.", ControlCaseCategory.DATE_MISMATCH,
                        "Das Spiel ist am 22. Mai, nicht am 23. Mai.", FeatureType.DATE,
                        "2027-05-23"),
                create(GameStage.OBERLIGA, 3, "Leni", "Hier ist mein Ticket für heute.",
                        "Prüfe auch den QR-Code.", ControlCaseCategory.VALID_TICKET,
                        "Event, Datum und QR-Code stimmen überein.", null, null),
                create(GameStage.OBERLIGA, 4, "Noah", "Der QR-Code sieht etwas zerkratzt aus.",
                        "Ein Code muss genau zum Ticket passen.", ControlCaseCategory.QR_CODE_TAMPERING,
                        "Der QR-Code wurde verändert und stimmt nicht mit dem gültigen Code überein.",
                        FeatureType.BARCODE_QR_CODE, "QR-VERÄNDERT-OL-04"),
                create(GameStage.OBERLIGA, 5, "Emil", "Das Ticket ist für das Finale.",
                        "Lies den Namen der Veranstaltung genau.", ControlCaseCategory.EVENT_MISMATCH,
                        "Auf dem Ticket steht ein anderes Spiel als im Spielplan.", FeatureType.EVENT,
                        "Freundschaftsspiel Waldstadt gegen Seeburg"));
    }

    private static List<ControlCase> regionalligaCases() {
        return List.of(
                create(GameStage.REGIONALLIGA, 1, "Aylin", "Ich habe das Ticket direkt vom Verein.",
                        "Prüfe Absender und Internetadresse.", ControlCaseCategory.VALID_TICKET,
                        "Absender, Internetadresse und Ticketangaben passen zusammen.", null, null),
                create(GameStage.REGIONALLIGA, 2, "Jonas", "Die Mail kam von tickets@regionalliga.example.",
                        "Achte auf den Anfang der Internetadresse.", ControlCaseCategory.PHISHING_URL,
                        "Die Internetadresse hat einen zusätzlichen fremden Teil.", FeatureType.URL,
                        "regionalliga.example.ticket-kopie.example"),
                create(GameStage.REGIONALLIGA, 3, "Sara", "Ich habe die Bestätigung noch dabei.",
                        "Vergleiche Event, Datum und Ticketmerkmale.", ControlCaseCategory.VALID_TICKET,
                        "Alle Prüfmerkmale stimmen.", null, null),
                create(GameStage.REGIONALLIGA, 4, "Finn", "Auf der Mail steht der 13. Juni.",
                        "Das Event ist am 12. Juni.", ControlCaseCategory.DATE_MISMATCH,
                        "Das Datum auf dem Ticket weicht vom Spieltag ab.", FeatureType.DATE,
                        "2027-06-13"),
                create(GameStage.REGIONALLIGA, 5, "Mara", "Hier ist mein Handy-Ticket.",
                        "Prüfe auch, wer die Mail geschickt hat.", ControlCaseCategory.VALID_TICKET,
                        "Absender und alle Ticketangaben sind richtig.", null, null),
                create(GameStage.REGIONALLIGA, 6, "Oskar", "Die Nachricht kam von regionalliga-tickets.example.",
                        "Prüfe die Absenderadresse genau.", ControlCaseCategory.PHISHING_SENDER,
                        "Der Absender ist nicht die offizielle Ticketadresse.", FeatureType.SENDER,
                        "karten@regionalliga-tickets.example"),
                create(GameStage.REGIONALLIGA, 7, "Elif", "Ich habe nichts am Ticket geändert.",
                        "Vergleiche alle Angaben mit den Vorgaben.", ControlCaseCategory.VALID_TICKET,
                        "Alle fünf Prüfmerkmale stimmen überein.", null, null),
                create(GameStage.REGIONALLIGA, 8, "Paul", "Der QR-Code wurde mir neu zugeschickt.",
                        "Prüfe, ob der Code zum Ticket gehört.", ControlCaseCategory.QR_CODE_TAMPERING,
                        "Der QR-Code gehört nicht zu diesem Ticket.", FeatureType.BARCODE_QR_CODE,
                        "QR-ERSATZ-RL-08"),
                create(GameStage.REGIONALLIGA, 9, "Nuri", "Ich habe das Ticket über die offizielle Seite geladen.",
                        "Auch eine echte Seite muss zum Event passen.", ControlCaseCategory.VALID_TICKET,
                        "Alle fünf Angaben passen zum Spiel.", null, null),
                create(GameStage.REGIONALLIGA, 10, "Tessa", "Das Ticket ist für ein Abendspiel.",
                        "Lies den Eventnamen auf dem Ticket.", ControlCaseCategory.EVENT_MISMATCH,
                        "Der Eventname stimmt nicht mit dem Spielplan überein.", FeatureType.EVENT,
                        "Regionalliga-Pokal: FC Morgenrot gegen TSV Abendwind"));
    }

    private static List<ControlCase> bundesligaCases() {
        return List.of(
                create(GameStage.BUNDESLIGA, 1, "Lea", "Ich habe mein Ticket heute Morgen geladen.",
                        "Prüfe QR-Code und Sicherheitsmerkmal.", ControlCaseCategory.VALID_TICKET,
                        "Alle sechs Merkmale stimmen.", null, null),
                create(GameStage.BUNDESLIGA, 2, "Tom", "Der Link kam per Nachricht aufs Handy.",
                        "Sieh dir die ganze Internetadresse an.", ControlCaseCategory.PHISHING_URL,
                        "Die Adresse führt zu einer fremden Ticket-Kopie.", FeatureType.URL,
                        "bundesliga.example.schnell-ticket.example"),
                create(GameStage.BUNDESLIGA, 3, "Amira", "Das Hologramm glänzt silbern.",
                        "Prüfe auch, ob das Sicherheitsmerkmal passt.", ControlCaseCategory.VALID_TICKET,
                        "Ticket und Sicherheitsmerkmal passen zusammen.", null, null),
                create(GameStage.BUNDESLIGA, 4, "Luca", "Das Hologramm ist auf meinem Ausdruck blau.",
                        "Auf echten Tickets ist es silbern.", ControlCaseCategory.SECURITY_FEATURE_MISMATCH,
                        "Das Hologramm hat nicht die richtige Farbe.", FeatureType.SECURITY_FEATURE,
                        "Hologramm blau; QR-Code original"),
                create(GameStage.BUNDESLIGA, 5, "Mina", "Ich habe das Ticket bei der offiziellen Stelle gekauft.",
                        "Prüfe alle Angaben, nicht nur den Kaufweg.", ControlCaseCategory.VALID_TICKET,
                        "Alle Angaben stimmen mit dem gültigen Ticket überein.", null, null),
                create(GameStage.BUNDESLIGA, 6, "Benno", "Hier steht der 4. Juli.",
                        "Das Spiel ist am 3. Juli.", ControlCaseCategory.DATE_MISMATCH,
                        "Das Datum auf dem Ticket ist falsch.", FeatureType.DATE, "2027-07-04"),
                create(GameStage.BUNDESLIGA, 7, "Zeynep", "Mein Ticket zeigt das silberne Hologramm.",
                        "Vergleiche auch QR-Code und Absender.", ControlCaseCategory.VALID_TICKET,
                        "Alle sechs Prüfmerkmale sind richtig.", null, null),
                create(GameStage.BUNDESLIGA, 8, "Jule", "Ein fremder Techniker wollte meinen USB-Stick am Terminal anschließen.",
                        "Lass fremde Personen nie an das Terminal oder an einen USB-Stick.",
                        ControlCaseCategory.UNAUTHORIZED_TECHNICIAN_USB,
                        "Der Techniker ist nicht autorisiert. Niemand darf fremde USB-Sticks am Terminal anschließen.",
                        FeatureType.SECURITY_FEATURE,
                        "Fremder Techniker verlangt USB-Stick am Einlass-Terminal"),
                create(GameStage.BUNDESLIGA, 9, "David", "Der QR-Code auf meinem Ticket wirkt überklebt.",
                        "Ein präparierter QR-Code ist nicht vertrauenswürdig.", ControlCaseCategory.QR_CODE_TAMPERING,
                        "Der QR-Code wurde präpariert und stimmt nicht mit dem gültigen Code überein.",
                        FeatureType.BARCODE_QR_CODE, "QR-PRÄPARIERT-BL-09"),
                create(GameStage.BUNDESLIGA, 10, "Lina", "Ich habe das Ticket aus der offiziellen Bestätigung geöffnet.",
                        "Vergleiche Adresse und Ticketdaten.", ControlCaseCategory.VALID_TICKET,
                        "Alle sechs Angaben sind plausibel und stimmen überein.", null, null),
                create(GameStage.BUNDESLIGA, 11, "Erik", "Der Absender heißt einlass-bundesliga.example.",
                        "Die offizielle Absenderadresse ist genauer.", ControlCaseCategory.PHISHING_SENDER,
                        "Der Absender ist nicht die offizielle Ticketadresse.", FeatureType.SENDER,
                        "karten@einlass-bundesliga.example"),
                create(GameStage.BUNDESLIGA, 12, "Nora", "Das silberne Hologramm ist gut zu sehen.",
                        "Prüfe auch Event, Datum und QR-Code.", ControlCaseCategory.VALID_TICKET,
                        "Alle Ticketangaben und Sicherheitsmerkmale stimmen.", null, null),
                create(GameStage.BUNDESLIGA, 13, "Mats", "Auf meinem Ticket steht das Pokalfinale.",
                        "Prüfe, ob das Event heute wirklich stattfindet.", ControlCaseCategory.EVENT_MISMATCH,
                        "Das Ticket nennt eine andere Veranstaltung.", FeatureType.EVENT,
                        "Pokalspiel: SC Wellenstadt gegen SV Bergblick"),
                create(GameStage.BUNDESLIGA, 14, "Rana", "Ich habe mein Ticket nicht weitergegeben.",
                        "Prüfe die Sicherheitsmerkmale sorgfältig.", ControlCaseCategory.VALID_TICKET,
                        "Die sechs Angaben sind vollständig und korrekt.", null, null),
                create(GameStage.BUNDESLIGA, 15, "Theo", "Auf meinem Ticket steht ein goldenes Hologramm.",
                        "Das gültige Hologramm ist silbern.", ControlCaseCategory.SECURITY_FEATURE_MISMATCH,
                        "Das Sicherheitsmerkmal stimmt nicht mit dem Original überein.",
                        FeatureType.SECURITY_FEATURE, "Hologramm golden; QR-Code original"));
    }

    private static ControlCase create(GameStage stage, int number, String fanName,
                                      String dialogue, String hint, ControlCaseCategory category,
                                      String explanation, FeatureType alteredFeature,
                                      String alteredValue) {
        String suffix = String.format("%02d", number);
        EnumMap<FeatureType, String> expected = new EnumMap<>(FeatureType.class);
        expected.put(FeatureType.EVENT, switch (stage) {
            case OBERLIGA -> "Pokalspiel Nordstadt gegen Hafenstadt";
            case REGIONALLIGA -> "Stadtpokal: FC Morgenrot gegen TSV Abendwind";
            case BUNDESLIGA -> "Meisterschaft: SC Wellenstadt gegen SV Bergblick";
        });
        expected.put(FeatureType.DATE, switch (stage) {
            case OBERLIGA -> "2027-05-22";
            case REGIONALLIGA -> "2027-06-12";
            case BUNDESLIGA -> "2027-07-03";
        });
        expected.put(FeatureType.BARCODE_QR_CODE,
                switch (stage) {
                    case OBERLIGA -> "OL-" + suffix + "-A7F2";
                    case REGIONALLIGA -> "RL-" + suffix + "-A7F2";
                    case BUNDESLIGA -> "BL-" + suffix + "-A7F2";
                });
        if (stage != GameStage.OBERLIGA) {
            expected.put(FeatureType.SENDER, stage == GameStage.REGIONALLIGA
                    ? "tickets@regionalliga.example" : "einlass@bundesliga.example");
            expected.put(FeatureType.URL, stage == GameStage.REGIONALLIGA
                    ? "tickets.regionalliga.example" : "tickets.bundesliga.example");
        }
        if (stage == GameStage.BUNDESLIGA) {
            expected.put(FeatureType.SECURITY_FEATURE,
                    "Silbernes Hologramm; Original-QR-Code; nur autorisiertes Personal");
        }

        EnumMap<FeatureType, String> actual = new EnumMap<>(expected);
        if (alteredFeature != null) {
            actual.put(alteredFeature, alteredValue);
        }

        List<TicketFeature> features = new ArrayList<>();
        List<ValidationRule> rules = new ArrayList<>();
        for (Map.Entry<FeatureType, String> entry : expected.entrySet()) {
            features.add(new TicketFeature(entry.getKey(), actual.get(entry.getKey())));
            rules.add(new ValidationRule(entry.getKey(), entry.getValue(),
                    "Prüfe " + entry.getKey().name() + " mit den Eventvorgaben."));
        }
        Fan fan = new Fan(fanName, dialogue, hint);
        Ticket ticket = new Ticket(features);
        return new ControlCase(fan, ticket, rules, category, explanation);
    }
}
