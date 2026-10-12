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
| **Stufenauswahl** | Padel-Turnier (einfach), DEL-Eishockeyspiel (mittel) und NFL International Game (schwer); kurze Beschreibung der jeweiligen Herausforderung. |
| **Regeln** | Ziel des Spiels, Ticketprüfung, Einlassentscheidungen, Timer und Leben; jederzeit über das Menü erreichbar. |
| **Spielansicht** | Fan und vorgelegtes Ticket links, Kontrollterminal rechts; dazu Event, Zeit, Punkte und Leben. |
| **Pause** | Spiel pausieren und fortsetzen oder zum Hauptmenü zurückkehren. Beim Verlassen wird ein möglicher Verlust des laufenden Durchgangs angekündigt. |
| **Rundenergebnis** | Punkte, richtige und falsche Entscheidungen sowie eine kurze Erklärung; anschließend erneut spielen oder zum Menü zurückkehren. |
| **Bestenliste** | Rang, Name und Punktzahl; nach einem qualifizierten Ergebnis kann ein Name eingegeben werden. |

## Hauptansicht während einer Kontrolle

Die Hauptansicht ordnet die Informationen in drei Bereiche. Die Fan- und Ticketansicht bleibt links, das Kontrollterminal rechts. Eine schmale Statusleiste am oberen Rand zeigt den Fortschritt der Runde.

```text
┌──────────────────────────────────────────────────────────────────────┐
│ GATEKEEPER   Event: Padel-Turnier   Runde 4/10   Zeit: 00:18   ♥ ♥ ♥ │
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

Im dritten Level kann ein präparierter QR-Code eine **rein visuelle, simulierte** Terminalstörung auslösen. Das Terminal zeigt einen auffälligen Störungsbildschirm, zum Beispiel mit dunklem Hintergrund und grüner Schrift, ohne das eigentliche Spiel oder den Rechner zu beeinträchtigen.

Die Oberfläche erklärt die Aufgabe und bietet eine deutlich sichtbare Aktion „Terminal wiederherstellen“. Eine mögliche Tastenkombination wird als alternative Bedienmöglichkeit erklärt. Nach erfolgreicher Wiederherstellung kehrt das Spiel zur Kontrolle zurück und gibt eine kurze Rückmeldung. Der Störungsbildschirm darf nicht mit einer echten Systemfehlermeldung verwechselt werden.

## Navigation und Zustandswechsel

```text
Hauptmenü ── Neues Spiel ──> Stufenauswahl ──> Spielansicht
    │                              │                 │
    ├── Regeln ────────────────────┘                 ├── Pause ──> Fortsetzen
    ├── Bestenliste                                  ├── Runde beendet
    └── Beenden                                      └── Ergebnis ──> Menü
```

Die Regeln sind auch während des Spiels erreichbar, ohne den aktuellen Fortschritt zurückzusetzen. Beim Pausieren wird die Runde angehalten. Nach dem letzten Fan oder wenn keine Leben mehr übrig sind, folgt die Ergebnisansicht.

## Bedienbarkeit und technische Leitplanken

- Schaltflächen und Text sollen auch bei unterschiedlichen Fenstergrößen ausreichend groß und lesbar bleiben.
- Wichtige Aktionen sind mit Maus und Tastatur erreichbar; der Tastaturfokus ist sichtbar.
- Timer, Leben und Ergebnisrückmeldungen werden durch Text oder Symbole ergänzt und nicht ausschließlich durch Farbe vermittelt.
- Sound unterstützt die Rückmeldung, ist aber keine Voraussetzung zum Spielen und kann ausgeschaltet werden.
- Die Oberfläche ist als Desktop-Spiel mit Java Swing gedacht. Fenster, Panels, Ticketdarstellung und Bedienelemente gehören zur GUI; Punkte, Timer, Leben und Ticketprüfung bleiben Aufgaben der getrennten Spiellogik.

## Abgrenzung

Dieses Dokument beschreibt einen groben Entwurf, keinen fertigen visuellen Prototyp. Exakte Maße, finale Grafiken, Animationen und die endgültige Farbpalette werden bei der Ausarbeitung des GUI-Prototyps festgelegt.
