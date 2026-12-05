package de.gatekeeper.ui;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMenuViewTest {
    @Test
    void menuExposesRulesSettingsAndExitActions() {
        AtomicBoolean rulesOpened = new AtomicBoolean();
        AtomicBoolean settingsOpened = new AtomicBoolean();
        AtomicBoolean exited = new AtomicBoolean();

        MainMenuView view = new MainMenuView(
                () -> { },
                () -> rulesOpened.set(true),
                () -> settingsOpened.set(true),
                () -> exited.set(true));

        for (Component component : view.getComponents()) {
            findAndClickButtons(component, rulesOpened, settingsOpened, exited);
        }

        assertTrue(rulesOpened.get());
        assertTrue(settingsOpened.get());
        assertTrue(exited.get());
    }

    private void findAndClickButtons(Component component,
                                     AtomicBoolean rulesOpened,
                                     AtomicBoolean settingsOpened,
                                     AtomicBoolean exited) {
        if (component instanceof JButton button) {
            if ("Regeln".equals(button.getText())) {
                button.doClick();
            } else if ("Einstellungen".equals(button.getText())) {
                button.doClick();
            } else if ("Beenden".equals(button.getText())) {
                button.doClick();
            }
        }
        if (component instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                findAndClickButtons(child, rulesOpened, settingsOpened, exited);
            }
        }
    }
}
