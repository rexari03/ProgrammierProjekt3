package de.gatekeeper.ui;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.AssetLoader.SoundEffect;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import java.awt.Font;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssetLoaderTest {
    private final AssetLoader loader = new AssetLoader();

    @Test
    void loadsAndCachesAllStageBackgroundsAndImages() {
        for (GameStage stage : GameStage.values()) {
            BufferedImage first = loader.loadStageBackground(stage);
            assertEquals(420, first.getWidth());
            assertEquals(480, first.getHeight());
            assertSame(first, loader.loadStageBackground(stage));
        }

        for (ImageAsset asset : ImageAsset.values()) {
            BufferedImage image = loader.load(asset);
            assertTrue(image.getWidth() > 0 && image.getHeight() > 0);
        }
    }

    @Test
    void scalesPixelArtAndRejectsInvalidTargetSize() {
        BufferedImage icon = loader.load(ImageAsset.ICON_ALLOW);
        BufferedImage scaled = AssetLoader.scaleNearestNeighbor(icon, 32, 32);

        assertEquals(32, scaled.getWidth());
        assertEquals(32, scaled.getHeight());
        assertThrows(IllegalArgumentException.class,
                () -> AssetLoader.scaleNearestNeighbor(icon, 0, 32));
    }

    @Test
    void opensAllPcmWavStreamsAndHandlesMissingResources() throws Exception {
        for (SoundEffect effect : SoundEffect.values()) {
            try (AudioInputStream stream = loader.openAudioStream(effect)) {
                AudioFormat format = stream.getFormat();
                assertEquals(AudioFormat.Encoding.PCM_SIGNED, format.getEncoding());
                assertEquals(44100.0f, format.getSampleRate());
                assertEquals(16, format.getSampleSizeInBits());
                assertTrue(stream.getFrameLength() > 0);
            }
        }
        assertThrows(IllegalStateException.class, () -> loader.loadImage("/images/missing.png"));
    }

    @Test
    void loadsJersey15FontWithGermanUmlautsAndDerivedSizes() {
        Font heading = loader.loadFont("/fonts/Jersey15-Regular.ttf", 30f);
        Font body = loader.loadFont("/fonts/Jersey15-Regular.ttf", 19f);

        assertEquals(30f, heading.getSize2D(), 0.01f);
        assertEquals(19f, body.getSize2D(), 0.01f);
        assertEquals(heading.getFontName(), body.getFontName());
        assertEquals(-1, heading.canDisplayUpTo("äöüÄÖÜß"));
        assertEquals(-1, body.canDisplayUpTo("GateKeeper: Das Fake-Ticket-Foul – äöüÄÖÜß"));

        assertEquals(heading.getFontName(), PixelTheme.FONT_TITLE.getFontName());
        assertEquals(44f, PixelTheme.FONT_TITLE.getSize2D(), 0.01f);
        assertEquals(30f, PixelTheme.FONT_HEADING.getSize2D(), 0.01f);
        assertEquals(24f, PixelTheme.FONT_SUBTITLE.getSize2D(), 0.01f);
        assertEquals(22f, PixelTheme.FONT_BUTTON.getSize2D(), 0.01f);
        assertEquals(22f, PixelTheme.FONT_HUD.getSize2D(), 0.01f);
        assertEquals(19f, PixelTheme.FONT_BODY.getSize2D(), 0.01f);
        assertEquals(48f, PixelTheme.font(48f).getSize2D(), 0.01f);

        assertThrows(IllegalStateException.class, () -> loader.loadFont("/fonts/Missing.ttf", 16f));
        assertThrows(IllegalArgumentException.class, () -> loader.loadFont("/fonts/Jersey15-Regular.ttf", 0f));
    }

    @Test
    void soundPlayerDegradesSafelyWhenMuted() {
        try (SoundPlayer player = new SoundPlayer(loader, () -> false)) {
            player.playEffect(SoundEffect.SCAN_OK);
            player.startStadiumAmbience();
            player.syncSoundState();
            player.stopStadiumAmbience();
        }
    }
}
