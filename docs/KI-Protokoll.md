# KI-Nutzungsprotokoll – GateKeeper

## Überblick der Einsatzbereiche

| Einsatzbereich | Unterstützung durch KI |
|---|---|
| Asset-Erstellung | Entwurf und Generierung von Pixel-Art-Grafiken (Hintergründe, Charakter-Sprites, Ticket-Vorlagen, UI-Icons) |
| Sound-Erstellung | Erzeugung kurzer Soundeffekte und einer Stadion-Hintergrundschleife als WAV-Dateien |
| Refactoring und einzelne Methoden | Vorschläge zur Paketaufteilung, Bündelung wiederkehrender Swing-Helfer sowie zu einzelnen Hilfsmethoden |
| Testen | Unterstützung beim Entwerfen von JUnit-5-Testfällen für Rand- und Fehlerfälle |

## Eintrag 1: Erstellung der Basis-Assets und Retro-WAV-Sounds

| Angabe | Eintrag |
|---|---|
| Projektphase | Aufbau- und Asset-Phase |
| Projektteil oder Datei | `src/main/resources/images/*`, `src/main/resources/audio/*.wav` |
| KI-Werkzeug und Modell | Antigravity (Google DeepMind), KI-Bildgenerator & KI-Coding-Assistent |
| Zweck der Nutzung | Eigene Pixel-Art-Grafiken und simple Retro-Sounds ohne lizenzpflichtige Fremdmedien |
| Prompt oder Kurzfassung | Erstelle Pixel-Art-Hintergründe für Oberliga, Regionalliga und Bundesliga, schlichte Ticket-Vorlagen und UI-Icons sowie vier passende kurze WAV-Sounds (OK, Fehler, Störung, Stadion-Loop). |
| Wesentliche KI-Ausgabe | Drei Liga-Hintergründe, erste Charakter-Sprites inkl. Techniker, Ticket-Vorlagen, UI-Icons, Banner sowie vier PCM-WAV-Dateien |
| Übernommene Bestandteile | Grafiken und WAV-Dateien weitgehend übernommen; zwei Icons und die Stadion-Atmosphäre angepasst (dezenterer Ton/Übergang), damit es beim Spielen nicht stört |
| Prüfungen und Tests | Alle Sounds im Spiel angehört (inkl. Ein-/Ausschalten über den Ton-Button), Darstellung mit *Nearest-Neighbor*-Skalierung geprüft und `ThemeAndSoundTest` ausgeführt |

## Eintrag 2: Unterstützung bei einzelnen Hilfsmethoden

| Angabe | Eintrag |
|---|---|
| Projektphase | Implementierungsphase – Hilfsmethoden |
| Projektteil oder Datei | `GameView.java` (`wrapLongToken`, `wrapReferenceHtml`), `Leaderboard.java` (`parseLine`, `normalize`), `GameStage.java` (`Rule.matches`) |
| KI-Werkzeug und Modell | Antigravity (Google DeepMind), KI-Coding-Assistent |
| Zweck der Nutzung | Schnelle Starthilfe bei kniffliger String-Formatierung, Regelvergleich und fehlertolerantem Einlesen von Textdateien |
| Prompt oder Kurzfassung | Wie breche ich sehr lange Phishing-URLs in einem Swing-`JLabel` sinnvoll an Trennzeichen um, wie vergleiche ich Exact-/Prefix-Regeln sauber und wie parse/sortiere ich TSV-Zeilen für die Bestenliste möglichst kompakt? |
| Wesentliche KI-Ausgabe | Regex-basierter Umbruch-Vorschlag für `wrapLongToken`, Vergleichslogik für `Rule.matches` (`*`, `prefix:`, Exact-Match) sowie Stream-Lösung für `parseLine` und `normalize` |
| Übernommene Bestandteile | Grundidee übernommen; Sonderfälle für HTML-Escaping (`&`, `<`, `>`), leere bzw. negative Zeilen, Groß-/Kleinschreibung beim Präfix-Check und das Top-10-Limit manuell nachgeprüft und angepasst |
| Prüfungen und Tests | `GameStageAndCatalogTest` und `LeaderboardTest` ausgeführt; lange URLs in der Bundesliga-Ansicht visuell geprüft |

## Eintrag 3: Generierung und Ergänzung von JUnit-5-Testfällen

| Angabe | Eintrag |
|---|---|
| Projektphase | Implementierungsphase – Testfälle |
| Projektteil oder Datei | `GatekeeperGameTest.java`, `LeaderboardTest.java`, `TerminalRecoveryTest.java`, `ThemeAndSoundTest.java` |
| KI-Werkzeug und Modell | Antigravity (Google DeepMind), KI-Coding-Assistent |
| Zweck der Nutzung | Gute Testabdeckung auch für Rand- und Fehlerfälle aufbauen, die beim manuellen Durchklicken leicht übersehen werden |
| Prompt oder Kurzfassung | Schlage sinnvolle JUnit-5-Testfälle für Spielzustände, Timeouts, Terminal-Wiederherstellung, kaputte Bestenlisten-Dateien sowie das Laden von Schriftart, Bildern und WAV-Streams vor. |
| Wesentliche KI-Ausgabe | Testgerüste und konkrete Testideen für u. a. Zeitablauf auf dem letzten Leben, Pause/Fortsetzen aus `RUNNING` und `FEEDBACK`, falsche bzw. verspätete Eingaben bei der Störung, korrupte TSV-Zeilen, Namensbereinigung (`\t`, `\n`), Umlaut-Abdeckung von *Jersey 15* und stummgeschalteten `SoundPlayer` |
| Übernommene Bestandteile | Sinnvolle Rand- und Fehlerfall-Tests übernommen; unnötige oder zu verschachtelte Test-Helfer entfernt und eigene Grenzfälle ergänzt |
| Prüfungen und Tests | `mvn test` headless laufen lassen (alle 20 Tests in 6 Testklassen grün) und geprüft, dass die Tests auch bei gezielten Fehlern tatsächlich anschlagen |

## Eintrag 4: Erweiterung der Fan-Charakter-Sprites (Pixel-Art)

| Angabe | Eintrag |
|---|---|
| Projektphase | Asset-Erweiterung |
| Projektteil oder Datei | `src/main/resources/images/fans/fan_jersey_04.png` bis `fan_vip_09.png` |
| KI-Werkzeug und Modell | Antigravity (Google DeepMind), KI-Bildgenerator |
| Zweck der Nutzung | Mehr Abwechslung bei den Stadionbesuchern |
| Prompt oder Kurzfassung | Generiere noch sechs weitere Fan-Figuren im selben Pixel-Art-Stil wie die bestehenden Sprites (z. B. mit Trikot, Cap, Mütze, Schal, älterer Fan, VIP). |
| Wesentliche KI-Ausgabe | Sechs Pixel-Art-PNGs für unterschiedliche Fan-Typen |
| Übernommene Bestandteile | Alle sechs Sprites übernommen; einzelne Bilder wegen abweichendem Hintergrund/Rand und Größe noch auf transparenten Hintergrund und passendes Seitenverhältnis angepasst |
| Prüfungen und Tests | Im Hauptmenü und im Kontrollterminal angeschaut, ob sie scharf und passend positioniert dargestellt werden; `ThemeAndSoundTest` ausgeführt |

## Eintrag 5: Refactoring von Paketstruktur und UI-Helfern

| Angabe | Eintrag |
|---|---|
| Projektphase | Abschluss- und Refactoring-Phase |
| Projektteil oder Datei | `Theme.java`, `GatekeeperPanel.java`, Paketstruktur (`app`, `logic`, `ui`) |
| KI-Werkzeug und Modell | Antigravity (Google DeepMind), KI-Coding-Assistent |
| Zweck der Nutzung | Gemeinsame Swing-Helfer bündeln und doppelten UI-Code abbauen |
| Prompt oder Kurzfassung | Wie lassen sich Farben, Schriftarten, Borders und Button-Erzeugung sauber zusammenfassen und die Klassen übersichtlicher in `app`, `logic` und `ui` trennen? |
| Wesentliche KI-Ausgabe | Vorschlag für eine gemeinsame `Theme`-Hilfsklasse (`cardPanel`, `gbc`, `loadResource`) und eine vereinfachte Verdrahtung in `GatekeeperPanel` |
| Übernommene Bestandteile | Großteil der `Theme`-Helfer und der Paketaufteilung übernommen; einen dabei entstandenen Namenskonflikt im `switch` von `GatekeeperPanel` (`TERMINAL_DISRUPTED` vs. `TERMINAL_DISRUPTION`) sowie einzelne fehlende Imports selbst behoben |
| Prüfungen und Tests | `mvn test` laufen lassen (alle 20 Tests grün), JAR neu gebaut und die drei Ligen inklusive Pause und Bestenliste einmal durchgespielt |

---

*Hinweis: Alle Vorschläge wurden vor der Übernahme geprüft und bei Bedarf angepasst. Die Verantwortung für Code, Medien, Tests und Dokumentation liegt vollständig bei Calvin Teuber.*
