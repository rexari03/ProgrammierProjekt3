package de.gatekeeper.ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.util.Objects;

public final class RulesView extends JPanel {
    private static final String RULES_TEXT = """
            Prüfe Fan und Ticket sorgfältig.

            Vergleiche Event, Datum und Barcode. In höheren Stufen kommen \
            Absender, URL und Sicherheitsmerkmale hinzu.

            Mit „Einlass gewähren“ oder „Abweisen“ triffst du eine Entscheidung. \
            Richtige Entscheidungen bringen Punkte. Falsche Entscheidungen und \
            abgelaufene Zeit kosten ein Leben.

            Der Timer läuft nur während einer Runde. Pause hält die Runde an. \
            Bei „Zurück“ wird die Runde beendet.""";

    public RulesView(Runnable onBack) {
        Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Spielregeln", SwingConstants.CENTER), BorderLayout.NORTH);

        JTextArea rules = new JTextArea(RULES_TEXT);
        rules.setEditable(false);
        rules.setLineWrap(true);
        rules.setWrapStyleWord(true);
        rules.setOpaque(false);
        add(new JScrollPane(rules), BorderLayout.CENTER);
        add(UiControls.button("Zurück", 'Z', "Zurück zur vorherigen Ansicht", onBack), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
    }
}
