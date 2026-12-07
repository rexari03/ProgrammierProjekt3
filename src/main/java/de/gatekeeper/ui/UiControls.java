package de.gatekeeper.ui;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.util.Objects;

/**
 * Hilfsmethoden für wiederkehrende Swing-Buttons und Tastaturkürzel.
 */
final class UiControls {
    private UiControls() {
    }

    static JButton button(String label, char mnemonic, Runnable action) {
        return button(label, mnemonic, null, action);
    }

    static JButton button(String label, char mnemonic, String tooltip, Runnable action) {
        JButton button = new JButton(label);
        button.setMnemonic(mnemonic);
        if (tooltip != null) {
            button.setToolTipText(tooltip);
        }
        if (action != null) {
            button.addActionListener(event -> action.run());
        }
        return button;
    }

    static void bindEscape(JComponent component, String actionKey, Runnable action) {
        Objects.requireNonNull(action, "action");
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), actionKey);
        component.getActionMap().put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }
}
