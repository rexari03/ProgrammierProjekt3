package de.gatekeeper.ui;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.AssetLoader.SoundEffect;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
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
    void soundPlayerDegradesSafelyWhenMuted() {
        try (SoundPlayer player = new SoundPlayer(loader, () -> false)) {
            player.playEffect(SoundEffect.SCAN_OK);
            player.startStadiumAmbience();
            player.syncSoundState();
            player.stopStadiumAmbience();
        }
    }
}
