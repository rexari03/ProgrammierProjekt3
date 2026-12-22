package de.gatekeeper.ui;

import de.gatekeeper.logic.GameStage;
import de.gatekeeper.ui.SoundPlayer.Sound;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThemeAndSoundTest {
    private static final List<String> ALL_IMAGES = List.of(
            "/images/fans/fan_casual_01.png", "/images/fans/fan_casual_02.png",
            "/images/fans/fan_supporter_03.png", "/images/fans/fan_jersey_04.png",
            "/images/fans/fan_cap_05.png", "/images/fans/fan_senior_06.png",
            "/images/fans/fan_beanie_07.png", "/images/fans/fan_scarf_08.png",
            "/images/fans/fan_vip_09.png", "/images/fans/technician_suspicious.png",
            "/images/tickets/paper_ticket_template.png", "/images/tickets/smartphone_ticket_template.png",
            "/images/tickets/security_badge_template.png",
            "/images/ui/icon_play.png", "/images/ui/icon_rules.png", "/images/ui/icon_pause.png",
            "/images/ui/icon_exit.png", "/images/ui/icon_clock.png", "/images/ui/icon_allow.png",
            "/images/ui/icon_reject.png", "/images/ui/icon_heart_full.png", "/images/ui/icon_heart_empty.png",
            "/images/ui/icon_sound_on.png", "/images/ui/icon_sound_off.png",
            "/images/ui/icon_usb_warning.png", "/images/ui/hologram_seal.png");

    @Test
    void loadsAndCachesStageBackgroundsAndAllImages() {
        for (GameStage stage : GameStage.values()) {
            BufferedImage first = Theme.stageBackground(stage);
            assertEquals(420, first.getWidth());
            assertEquals(480, first.getHeight());
            assertSame(first, Theme.stageBackground(stage));
        }
        for (String path : ALL_IMAGES) {
            BufferedImage image = Theme.loadImage(path);
            assertTrue(image.getWidth() > 0 && image.getHeight() > 0, path);
        }
        BufferedImage scaled = Theme.scaleNearestNeighbor(Theme.loadImage("/images/ui/icon_allow.png"), 32, 32);
        assertEquals(32, scaled.getWidth());
        assertEquals(32, scaled.getHeight());
        assertThrows(IllegalArgumentException.class, () -> Theme.scaleNearestNeighbor(scaled, 0, 32));
        assertThrows(IllegalStateException.class, () -> Theme.loadImage("/images/missing.png"));
    }

    @Test
    void loadsJersey15FontWithUmlautsAndValidatesArguments() {
        Font heading = Theme.loadFont("/fonts/Jersey15-Regular.ttf", 30f);
        assertEquals(30f, heading.getSize2D(), 0.01f);
        assertEquals(-1, heading.canDisplayUpTo("GateKeeper: Das Fake-Ticket-Foul – äöüÄÖÜß"));
        assertEquals(heading.getFontName(), Theme.FONT_TITLE.getFontName());
        assertEquals(44f, Theme.FONT_TITLE.getSize2D(), 0.01f);
        assertEquals(48f, Theme.font(48f).getSize2D(), 0.01f);
        assertThrows(IllegalStateException.class, () -> Theme.loadFont("/fonts/Missing.ttf", 16f));
        assertThrows(IllegalArgumentException.class, () -> Theme.loadFont("/fonts/Jersey15-Regular.ttf", 0f));
    }

    @Test
    void opensAllWavStreamsAndDegradesSafelyWhenMuted() throws Exception {
        for (Sound sound : Sound.values()) {
            try (AudioInputStream stream = SoundPlayer.openStream(sound)) {
                AudioFormat format = stream.getFormat();
                assertEquals(AudioFormat.Encoding.PCM_SIGNED, format.getEncoding());
                assertEquals(44100.0f, format.getSampleRate());
                assertEquals(16, format.getSampleSizeInBits());
                assertTrue(stream.getFrameLength() > 0);
            }
        }
        try (SoundPlayer player = new SoundPlayer()) {
            player.setEnabled(false);
            player.playEffect(Sound.SCAN_OK);
            player.startAmbience();
            player.stopAmbience();
            assertTrue(player.toggle());
            player.setEnabled(false);
        }
    }
}
