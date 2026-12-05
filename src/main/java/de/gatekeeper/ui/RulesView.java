package de.gatekeeper.ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.util.Objects;

public final class RulesView extends JPanel {
    public RulesView(Runnable onBack) {
        Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Spielregeln", SwingConstants.CENTER), BorderLayout.NORTH);

        JTextArea rules = new JTextArea(
                "Prüfe Fan und Ticket sorgfältig.\n\n"
                        + "Vergleiche Event, Datum und Barcode. In höheren Stufen kommen "
                        + "Absender, URL und Sicherheitsmerkmale hinzu.\n\n"
                        + "Mit „Einlass gewähren“ oder „Abweisen“ triffst du eine Entscheidung. "
                        + "Richtige Entscheidungen bringen Punkte. Falsche Entscheidungen und "
                        + "abgelaufene Zeit kosten ein Leben.\n\n"
                        + "Der Timer läuft nur während einer Runde. Pause hält die Runde an. "
                        + "Bei „Zurück“ wird die Runde beendet.");
        rules.setEditable(false);
        rules.setLineWrap(true);
        rules.setWrapStyleWord(true);
        rules.setOpaque(false);
        add(new JScrollPane(rules), BorderLayout.CENTER);

        JButton back = new JButton("Zurück");
        back.setMnemonic('Z');
        back.addActionListener(event -> onBack.run());
        back.setToolTipText("Zurück zur vorherigen Ansicht");
        add(back, BorderLayout.SOUTH);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "back");
        getActionMap().put("back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onBack.run();
            }
        });
    }
}
