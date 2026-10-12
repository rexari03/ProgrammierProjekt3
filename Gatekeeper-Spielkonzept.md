# Gatekeeper – Das Fake-Ticket-Foul

## Projektkonzept

**Gatekeeper** ist ein 2D-Lernspiel in Java Swing. Die Spielerinnen und Spieler arbeiten als Einlasskontrolleur bei verschiedenen Sportveranstaltungen und entscheiden unter Zeitdruck, ob Fans das Stadion betreten dürfen. Dabei lernen sie, gefälschte Tickets, Phishing-Versuche und Social Engineering zu erkennen.

## 1. Spielidee und Lernziele

Das Spiel richtet sich an Kinder und Jugendliche zwischen sechs und vierzehn Jahren. Es vermittelt grundlegendes Wissen über die sichere Nutzung von Informationstechnologie und Zugangskontrollen.

Die Spielerinnen und Spieler lernen:

- verdächtige oder gefälschte Tickets zu erkennen,
- Absenderadressen und Internetadressen kritisch zu prüfen,
- ungewöhnliche Anfragen und Social-Engineering-Versuche zu hinterfragen,
- Zugriffsrechte und Sicherheitsregeln konsequent einzuhalten.

## 2. Spielablauf

Das Spielfeld ist in zwei Ansichten aufgeteilt:

| Bereich | Inhalt |
| --- | --- |
| **Fan-Ansicht (links)** | Ein Fan tritt an den Einlass und zeigt ein Papierticket, ein Smartphone-Ticket oder einen Ausweis vor. |
| **Terminal-Ansicht (rechts)** | Das vorgelegte Dokument wird vergrößert angezeigt. Die Spielerin oder der Spieler prüft die Angaben anhand der Vorgaben für das aktuelle Event. |

Zu prüfen sind je nach Ticket zum Beispiel:

- Eventname und Datum,
- Barcode oder QR-Code,
- Absenderadresse einer E-Mail,
- Internetadresse des Tickets,
- Hologramm oder weitere Sicherheitsmerkmale.

Anschließend wird eine von zwei Aktionen gewählt:

- **Einlass gewähren**
- **Abweisen**

Ein Timer sorgt für Zeitdruck. Richtige Entscheidungen bringen Punkte, falsche Entscheidungen kosten ein virtuelles Leben.

## 3. Spielstufen

Die drei Schwierigkeitsstufen führen schrittweise neue Ticketarten und Sicherheitsrisiken ein.

### Level 1: Lokales Padel-Turnier – Einfach

- **Tickets:** Standard-Papiertickets für ein Padel-Match, zum Beispiel für das fiktive Team „Calvin & Harry“.
- **Prüfung:** Eventname, Datum und Barcode.
- **Gefahren:** Leicht erkennbare Fehler, etwa ein abgelaufenes Datum, Rechtschreibfehler im Eventnamen oder ein fehlender Barcode.

### Level 2: DEL-Eishockeyspiel – Mittel

- **Tickets:** Digitale Tickets auf Smartphones und Einladungen per E-Mail.
- **Prüfung:** Zusätzlich zu den Ticketdaten werden Absenderadressen und Internetadressen kontrolliert.
- **Gefahren:** Gefälschte Absenderadressen und leicht veränderte URLs, die Phishing-Versuche simulieren.
- **Schwierigkeit:** Das Zeitlimit wird gegenüber Level 1 verkürzt.

### Level 3: NFL International Game – Schwer

- **Event:** Ein internationales NFL-Spiel, beispielsweise Colts gegen Falcons in Berlin.
- **Tickets:** Komplexere digitale Tickets mit mehreren zu prüfenden Merkmalen.
- **Gefahren:** Raffinierte Ticketfälschungen und Social Engineering. Ein vermeintlicher Techniker versucht beispielsweise, einen USB-Stick für ein angebliches „Notfall-Update“ an den Scanner anzuschließen.
- **Sicherheitsziel:** Die Spielerin oder der Spieler muss die unautorisierte Handlung erkennen und den Zugriff verweigern.
- **Schwierigkeit:** Das Zeitlimit ist besonders knapp.

## 4. Überraschungsmoment: simulierter Systemabsturz

Im dritten Level präsentiert ein Hacker einen präparierten QR-Code. Nach dem Scan scheint das Terminal einzufrieren und zeigt einen simulierten Systemabsturz, beispielsweise mit grüner Schrift auf schwarzem Hintergrund.

Um das System wiederherzustellen, muss die Spielerin oder der Spieler eine versteckte Tastenkombination eingeben oder einen Not-Neustart-Button betätigen. Die Darstellung bleibt eine Spielsimulation und führt keinen tatsächlichen Systemabsturz herbei.

## 5. Sound und Rückmeldung

Für Atmosphäre und unmittelbare Rückmeldung sind folgende Sounds vorgesehen:

- Stadionatmosphäre als Hintergrundgeräusch,
- ein Bestätigungston beim erfolgreichen Scan,
- ein Fehlerton bei einer falschen Entscheidung.

Die Wiedergabe der Sounds wird mit der Java-`AudioSystem`-API umgesetzt.

## 6. Technische Umsetzung

### Grafik und Benutzeroberfläche

Die 2D-Oberfläche wird mit Java Swing umgesetzt, insbesondere mit `JFrame` und `JPanel`. Hintergrundbilder und Ticketvorlagen können als PNG-Dateien eingebunden werden. Dynamische Ticketinformationen wie Namen, URLs und Eventdaten werden zur Laufzeit mit `Graphics2D` oder Swing-Komponenten wie `JLabel` dargestellt.

### Architektur

Die grafische Oberfläche wird von der Spiellogik getrennt:

- **Oberflächenschicht:** Fenster, Panels, Ticketdarstellung und Bedienelemente.
- **Spiellogik:** Ticketvalidierung, Entscheidungen, Punktevergabe, Timer und Leben.
- **Verwaltung:** Ticketgenerierung und Highscore-Verwaltung.

Eigene Klassen für diese Aufgabenbereiche schaffen eine übersichtliche Struktur und erleichtern die Erweiterung des Spiels.

## 7. Formale Projektanforderungen

- **Drei Schwierigkeitsgrade:** Padel-Turnier, DEL-Eishockeyspiel und NFL International Game.
- **Überraschungseffekt:** Simulierter Systemabsturz mit einer Wiederherstellungsaktion.
- **Sound:** Stadionatmosphäre sowie Scan- und Fehler-Sounds über Java `AudioSystem`.
- **Codeumfang:** Mindestens 1.000 Zeilen. Der Umfang soll durch eine sinnvolle Aufteilung in eigene Klassen entstehen, zum Beispiel für Ticketgenerierung, Timer, Highscores und GUI-Layout.
- **Schichtenarchitektur:** Grafische Oberfläche und Spiellogik sind voneinander getrennt.

## 8. Werkzeuge und Materialien

- **Figma:** Entwurf der Benutzeroberfläche und flacher Ticketdesigns.
- **Photomator:** Bildbearbeitung, etwa zum Freistellen von Fan-Avataren oder Anpassen von Hintergründen.
- **Obsidian:** Persönliche Projektplanung und Dokumentation der Anwendungsfälle in Markdown. Die Dokumentation kann für die Moodle-Abgabe als PDF exportiert werden.
