package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.SoundEffect;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Spielt WAV-Effekte und Stadion-Hintergrundatmosphäre über {@link AudioSystem} ab.
 */
public final class SoundPlayer implements AutoCloseable {
    private final AssetLoader assetLoader;
    private final BooleanSupplier soundEnabled;
    private final Map<SoundEffect, Clip> clips = new EnumMap<>(SoundEffect.class);
    private boolean ambienceRequested;

    public SoundPlayer(AssetLoader assetLoader, BooleanSupplier soundEnabled) {
        this.assetLoader = Objects.requireNonNull(assetLoader, "assetLoader");
        this.soundEnabled = Objects.requireNonNull(soundEnabled, "soundEnabled");
    }

    public void playEffect(SoundEffect effect) {
        startClip(effect, false);
    }

    public void startStadiumAmbience() {
        ambienceRequested = true;
        startClip(SoundEffect.STADIUM_LOOP, true);
    }

    public void stopStadiumAmbience() {
        ambienceRequested = false;
        Clip clip = clips.get(SoundEffect.STADIUM_LOOP);
        if (clip != null) {
            clip.stop();
        }
    }

    public void syncSoundState() {
        if (!soundEnabled.getAsBoolean()) {
            clips.values().forEach(Clip::stop);
        } else if (ambienceRequested) {
            startClip(SoundEffect.STADIUM_LOOP, true);
        }
    }

    private void startClip(SoundEffect effect, boolean loop) {
        Objects.requireNonNull(effect, "effect");
        if (!soundEnabled.getAsBoolean()) {
            return;
        }
        Clip clip = clips.computeIfAbsent(effect, this::openClip);
        if (clip == null || (loop && clip.isRunning())) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        if (loop) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            clip.start();
        }
    }

    private Clip openClip(SoundEffect effect) {
        try (AudioInputStream stream = assetLoader.openAudioStream(effect)) {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (LineUnavailableException | IOException | IllegalArgumentException ex) {
            return null;
        }
    }

    @Override
    public void close() {
        clips.values().forEach(clip -> {
            clip.stop();
            clip.close();
        });
        clips.clear();
    }
}
