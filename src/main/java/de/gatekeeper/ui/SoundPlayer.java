package de.gatekeeper.ui;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class SoundPlayer implements AutoCloseable {
    public enum Sound {
        SCAN_OK, SCAN_ERROR, GLITCH_ALERT, STADIUM_LOOP;

        public String path() {
            return "/audio/" + name().toLowerCase(Locale.ROOT) + ".wav";
        }
    }

    private final Map<Sound, Clip> clips = new EnumMap<>(Sound.class);
    private boolean enabled = true;
    private boolean ambienceRequested;

    public static AudioInputStream openStream(Sound sound) {
        Objects.requireNonNull(sound, "sound");
        URL url = SoundPlayer.class.getResource(sound.path());
        if (url == null) {
            throw new IllegalStateException("Fehlende Audio-Ressource: " + sound.path());
        }
        try {
            return AudioSystem.getAudioInputStream(url);
        } catch (UnsupportedAudioFileException | IOException ex) {
            throw new IllegalStateException("Audio-Ressource nicht lesbar: " + sound.path(), ex);
        }
    }

    public boolean isEnabled() { return enabled; }

    public boolean toggle() {
        setEnabled(!enabled);
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            clips.values().forEach(Clip::stop);
        } else if (ambienceRequested) {
            startClip(Sound.STADIUM_LOOP, true);
        }
    }

    public void playEffect(Sound sound) { startClip(sound, false); }

    public void startAmbience() {
        ambienceRequested = true;
        startClip(Sound.STADIUM_LOOP, true);
    }

    public void stopAmbience() {
        ambienceRequested = false;
        Clip clip = clips.get(Sound.STADIUM_LOOP);
        if (clip != null) clip.stop();
    }

    private void startClip(Sound sound, boolean loop) {
        if (!enabled) return;
        Clip clip = clips.computeIfAbsent(Objects.requireNonNull(sound, "sound"), SoundPlayer::openClip);
        if (clip == null || (loop && clip.isRunning())) return;
        clip.stop();
        clip.setFramePosition(0);
        if (loop) clip.loop(Clip.LOOP_CONTINUOUSLY); else clip.start();
    }

    private static Clip openClip(Sound sound) {
        try (AudioInputStream stream = openStream(sound)) {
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
