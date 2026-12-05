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

Jede Runde beginnt mit drei Leben. Eine richtige Entscheidung bringt zehn
Punkte; eine falsche Entscheidung oder ein Timeout kostet ein Leben. Bei einem
Timeout wird der Fall nicht gewertet. Mit verbleibenden Leben folgt der nächste
Fall, bei null Leben endet die Runde.

## 3. Spielstufen

Die aktuelle Arbeitsbaseline aus Projektplanung und Implementierungsmodell
verwendet die folgenden Stufennamen. Sie bezeichnen
Schwierigkeitsgrade, nicht festgelegte Sportveranstaltungen. Die Anforderungen
an die Ticketkontrolle steigen von Stufe zu Stufe.

| Stufe | Fälle | Zeit pro Fall | Prüfmerkmale und Schwerpunkte |
| --- | ---: | ---: | --- |
| **Oberliga – einfach** | 5 | 30 Sekunden | Event, Datum und Barcode beziehungsweise QR-Code |
| **Regionalliga – mittel** | 10 | 20 Sekunden | Zusätzlich Absender und URL; Phishing-Merkmale |
| **Bundesliga – schwer** | 15 | 15 Sekunden | Zusätzliche Sicherheitsmerkmale und Social Engineering; einmal pro Runde eine simulierte Terminalstörung |

Die früher genannten Padel-, DEL- und NFL-Szenarien sind nicht Bestandteil der
aktuellen Arbeitsbaseline. Das Inhaltsinventar ist als `ControlCaseCatalog` umgesetzt: Es
enthält genau 5 Oberliga-, 10 Regionalliga- und 15 Bundesliga-Fälle. Jeder
Fall enthält Ticketmerkmale, Fan-Dialog, Hinweis, Prüfvorgaben und eine kurze
Begründung. Alle Veranstaltungen und Ticketadressen sind erfunden; die
Adressen unter `.example` werden nicht aufgerufen und es findet keine echte
Ticketprüfung statt. In der Bundesliga sind ein präparierter QR-Code und ein
Fall mit einem unautorisierten Techniker, der einen USB-Stick am Terminal
anschließen möchte, ausdrücklich als Sicherheitsfälle gekennzeichnet.

## 4. Überraschungsmoment: simulierter Systemabsturz

Einmal pro Runde in der Bundesliga tritt eine rein visuelle Terminalstörung
auf. Zur Wiederherstellung werden nacheinander drei angezeigte Tastensequenzen
mit zwei, drei und vier Tasten innerhalb von sechs, vier und drei Sekunden
eingegeben. Ein Fehler kostet ein Leben und wiederholt denselben Schritt. Die
Darstellung bleibt eine Spielsimulation und führt keinen tatsächlichen
Systemabsturz herbei.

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

- **Drei Schwierigkeitsgrade:** Oberliga, Regionalliga und Bundesliga mit den oben genannten Fallzahlen und Zeitlimits.
- **Überraschungseffekt:** Simulierter Systemabsturz mit einer Wiederherstellungsaktion.
- **Bestenliste:** Lokale Top 10 je Stufe; Namen werden nur bei einem qualifizierten Ergebnis abgefragt.
- **Integration:** In darkIT wird Gatekeeper als `JPanel` eingebettet. Nach dem Durchlauf führt ein bereitgestellter `Runnable` zurück zum Host-Menü. Ein erneuter Start beginnt mit frischem Spielzustand. Das eigenständige `JFrame` dient lokalen Tests.
- **Abgrenzung:** Keine Onlinefunktionen und keine Datenbank.
- **Sound:** Stadionatmosphäre sowie Scan- und Fehler-Sounds über Java `AudioSystem`.
- **Codeumfang:** Mindestens 1.000 Zeilen. Der Umfang soll durch eine sinnvolle Aufteilung in eigene Klassen entstehen, zum Beispiel für Ticketgenerierung, Timer, Highscores und GUI-Layout.
- **Schichtenarchitektur:** Grafische Oberfläche und Spiellogik sind voneinander getrennt.

## 8. Werkzeuge und Materialien

- **Figma:** Entwurf der Benutzeroberfläche und flacher Ticketdesigns.
- **Photomator:** Bildbearbeitung, etwa zum Freistellen von Fan-Avataren oder Anpassen von Hintergründen.
- **Obsidian:** Persönliche Projektplanung und Dokumentation der Anwendungsfälle in Markdown. Die Dokumentation kann für die Moodle-Abgabe als PDF exportiert werden.

## Offene Abstimmung

Die Projektplanung und der aktuelle Programmstand belegen die oben
dokumentierte Arbeitsbaseline; eine ausdrückliche Bestätigung durch Team und
Betreuung ist in den vorliegenden Unterlagen nicht dokumentiert. Das
implementierte Fallinventar ist daher ein vollständig lokales, fiktives
Spielbeispiel und keine Prüfung realer Tickets oder Veranstaltungen. Ebenfalls
noch festzulegen sind die Behandlung gleicher Bestenlistenpunktzahlen sowie
die Namensregeln. Dafür werden keine zusätzlichen Online- oder
Datenbankfunktionen angenommen.
