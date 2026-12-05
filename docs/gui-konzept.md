# GUI-Konzept – Gatekeeper: Das Fake-Ticket-Foul

## Ziel und Leitidee

Die Oberfläche versetzt die Spielerin oder den Spieler in die Rolle einer Einlasskontrolleurin oder eines Einlasskontrolleurs. Sie soll auf den ersten Blick zeigen, was geprüft werden muss und welche Entscheidung möglich ist. Ein freundlicher, comicartiger Stadion-Look schafft Atmosphäre, während wichtige Ticketmerkmale gut lesbar bleiben.

Das Konzept richtet sich an Kinder und Jugendliche von sechs bis vierzehn Jahren. Klare Beschriftungen, große Schaltflächen und unmittelbare Rückmeldungen machen die Bedienung ohne lange Einarbeitung verständlich.

## Stil und visuelle Gestaltung

- **Atmosphäre:** stilisiertes Stadion mit Einlassschleuse, Fan-Avataren und dezenten Sportmotiven.
- **Farben:** dunkles Stadionblau für Flächen und Navigation, hellgraue oder weiße Karten für Inhalte sowie Grün für „Einlass gewähren“ und Rot für „Abweisen“.
- **Lesbarkeit:** gut lesbare serifenlose Schrift, deutliche Überschriften und ausreichend Kontrast.
- **Rückmeldung:** Entscheidungen werden zusätzlich zu Farben mit Text und Symbolen gekennzeichnet, zum Beispiel „Richtig – Ticket gültig“ mit Häkchen.
- **Konsistenz:** Position und Beschriftung wichtiger Elemente bleiben zwischen den Spielstufen gleich. Neue Prüfmerkmale werden schrittweise ergänzt.

## Bildschirmübersicht

| Bildschirm | Inhalt und wichtigste Aktionen |
| --- | --- |
| **Hauptmenü** | Spieltitel und Optionen „Neues Spiel“, „Regeln“, „Bestenliste“ und „Beenden“. |
| **Stufenauswahl** | Oberliga (einfach, 5 Fälle/30 Sekunden), Regionalliga (mittel, 10 Fälle/20 Sekunden) und Bundesliga (schwer, 15 Fälle/15 Sekunden); die Namen bezeichnen Schwierigkeitsstufen, keine festgelegten Sportevents. |
| **Regeln** | Ziel des Spiels, Ticketprüfung, Einlassentscheidungen, Timer und Leben; jederzeit über das Menü erreichbar. |
| **Spielansicht** | Fan und vorgelegtes Ticket links, Kontrollterminal rechts; dazu Event, Zeit, Punkte und Leben. |
| **Pause** | Spiel pausieren und fortsetzen oder zum Hauptmenü zurückkehren. Beim Verlassen wird ein möglicher Verlust des laufenden Durchgangs angekündigt. |
| **Rundenergebnis** | Punkte, richtige und falsche Entscheidungen sowie verbleibende Leben; anschließend Rückkehr zum darkIT-Menü. Ein neuer Host-Start beginnt mit frischem Spielzustand. |
| **Bestenliste** | Lokale Top 10 je Stufe mit Rang, Name und Punktzahl; ein Name wird nur bei einem qualifizierten Ergebnis eingegeben. |

## Hauptansicht während einer Kontrolle

Die Hauptansicht ordnet die Informationen in drei Bereiche. Die Fan- und Ticketansicht bleibt links, das Kontrollterminal rechts. Eine schmale Statusleiste am oberen Rand zeigt den Fortschritt der Runde.

```text
┌──────────────────────────────────────────────────────────────────────┐
│ GATEKEEPER   Stufe: Regionalliga   Fall 4/10   Zeit: 00:18   ♥ ♥ ♥    │
├──────────────────────────────┬───────────────────────────────────────┤
│ FAN / EINLASS                 │ KONTROLLTERMINAL                      │
│                               │                                       │
│       [Fan-Avatar]            │  [Ticket / Smartphone-Ticket]         │
│                               │  Event: ...     Datum: ...            │
│ „Hier ist mein Ticket!“       │  Barcode: ...   Sicherheitsmerkmal: … │
│                               │                                       │
│                               │  [Einlass gewähren] [Abweisen]       │
├──────────────────────────────┴───────────────────────────────────────┤
│ Punkte: 1200                         [Regeln] [Pause] [Ton: An]       │
└──────────────────────────────────────────────────────────────────────┘
```

### Inhalt und Bedienung

- **Statusleiste:** zeigt Spielstufe beziehungsweise Event, aktuelle Runde, verbleibende Zeit und Leben. Der Timer ist gut sichtbar, aber nicht größer als die Entscheidungselemente.
- **Fan-Ansicht:** zeigt den Fan-Avatar und bei Bedarf einen kurzen Dialog. Dialoge liefern Hinweise oder stellen in höheren Stufen verdächtige Anfragen dar.
- **Kontrollterminal:** stellt das Ticket groß dar. Relevante Felder wie Eventname, Datum, Barcode/QR-Code, Absenderadresse oder URL sind lesbar und bei Bedarf vergrößerbar.
- **Entscheidung:** zwei klar getrennte, gleich gut erreichbare Schaltflächen „Einlass gewähren“ und „Abweisen“. Die Beschriftung wird nie allein durch Farbe vermittelt.
- **Zusatzaktionen:** „Regeln“ öffnet eine kurze Hilfe; „Pause“ hält den Timer an; die Ton-Schaltfläche erlaubt das Stummschalten der vorgesehenen Spielsounds.
- **Reaktion:** nach einer Entscheidung erscheint eine kurze Rückmeldung mit Begründung, zum Beispiel welches Ticketmerkmal ausschlaggebend war. Danach wird der nächste Fan eingeblendet.

## Besonderer Ablauf: simulierte Störung

Einmal pro Runde kann in der Bundesliga eine **rein visuelle, simulierte**
Terminalstörung auftreten. Das Terminal zeigt einen auffälligen
Störungsbildschirm, zum Beispiel mit dunklem Hintergrund und grüner Schrift,
ohne das eigentliche Spiel oder den Rechner zu beeinträchtigen.

Die Oberfläche führt nacheinander drei angezeigte Tastensequenzen mit zwei,
drei und vier Tasten vor; dafür gelten sechs, vier und drei Sekunden. Ein
Fehler kostet ein Leben und wiederholt den Schritt. Nach erfolgreicher
Wiederherstellung kehrt das Spiel zur Kontrolle zurück und gibt eine kurze
Rückmeldung. Der Störungsbildschirm darf nicht mit einer echten
Systemfehlermeldung verwechselt werden.

## Navigation und Zustandswechsel

```text
darkIT-Host ── öffnet Panel ──> Gatekeeper-Hauptmenü ── Neues Spiel ──> Stufenauswahl ──> Spiel
                                      │                                             │
                                      ├── Regeln / Bestenliste                     ├── Pause ──> Fortsetzen
                                      ├── Beenden ──> darkIT-Menü                 └── Ergebnis ──> darkIT-Menü
```

Die Regeln sind auch während des Spiels erreichbar, ohne den aktuellen
Fortschritt zurückzusetzen. Beim Pausieren wird die Runde samt Timer
angehalten. Jede Runde beginnt mit drei Leben; richtige Entscheidungen bringen
zehn Punkte. Falsche Entscheidungen und Timeouts kosten ein Leben. Ein Timeout
wird nicht gewertet; bei verbleibenden Leben folgt der nächste Fall, bei null
Leben endet die Runde. Nach dem letzten Fall folgt ebenfalls die
Ergebnisansicht.

In darkIT wird das Spiel als `JPanel` eingebettet. Der Host startet das Panel
und übergibt den Rückruf zum Host-Menü. Der im Hauptmenü angebotene
Beenden-Ablauf und die Rückkehr nach einer Runde verwenden diesen
Rückweg; der Host entscheidet über die konkrete Anzeige seines Menüs. Für
lokale Entwicklung umschließt ein eigenes `JFrame` das Panel. Ein erneuter
Start erzeugt einen frischen Spielzustand. Die Namen Oberliga, Regionalliga
und Bundesliga sind Schwierigkeitsstufen. Das lokale Fallinventar mit
fiktiven Eventthemen, Ticketdaten, Dialogen und Hinweisen liegt im
`ControlCaseCatalog`; eine ausdrückliche Team-/Betreuungsbestätigung ist in
den vorliegenden Unterlagen nicht dokumentiert.

## Bedienbarkeit und technische Leitplanken

- Schaltflächen und Text sollen auch bei unterschiedlichen Fenstergrößen ausreichend groß und lesbar bleiben.
- Wichtige Aktionen sind mit Maus und Tastatur erreichbar; der Tastaturfokus ist sichtbar.
- Timer, Leben und Ergebnisrückmeldungen werden durch Text oder Symbole ergänzt und nicht ausschließlich durch Farbe vermittelt.
- Sound unterstützt die Rückmeldung, ist aber keine Voraussetzung zum Spielen und kann ausgeschaltet werden.
- Die Oberfläche ist als Desktop-Spiel mit Java Swing gedacht. Fenster, Panels, Ticketdarstellung und Bedienelemente gehören zur GUI; Punkte, Timer, Leben und Ticketprüfung bleiben Aufgaben der getrennten Spiellogik.
- Bestenlisten werden lokal gespeichert. Onlinefunktionen und eine Datenbank gehören nicht zum Umfang. Regeln für Namensvalidierung und Gleichstände sind noch offen.

## Abgrenzung

Dieses Dokument beschreibt einen groben Entwurf, keinen fertigen visuellen Prototyp. Exakte Maße, finale Grafiken, Animationen und die endgültige Farbpalette werden bei der Ausarbeitung des GUI-Prototyps festgelegt.
