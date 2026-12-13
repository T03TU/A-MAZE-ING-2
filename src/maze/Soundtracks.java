package maze;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Plays background music tracks (menu / in-game / pause / end-game) and
 * short movement sound effects.
 * <p>
 * Background tracks are <b>exclusive</b>: starting one automatically stops
 * whichever background track is currently playing, so two music tracks can
 * never play at the same time (the old bug where pause music played on top
 * of in-game music). {@link #startOST(String)} / {@link #stopOST(String)}
 * are kept for compatibility and delegate to the exclusive logic.
 */
public class Soundtracks {
    Clip upClip, downClip, rightClip, leftClip, menuClip, endgameClip, winnerClip, pauseClip, ingameClip;

    /** Name of the background track currently playing, or {@code null}. */
    private String currentBackground;

    public Soundtracks() throws UnsupportedAudioFileException, IOException {
        menuClip    = load(new File(ResourcePaths.resourcePath("Dream a little - Toetu.wav")));
        endgameClip = load(new File(ResourcePaths.resourcePath("endgameOST.wav")));
        winnerClip  = load(new File(ResourcePaths.resourcePath("WIN.wav")));
        upClip      = load(new File(ResourcePaths.resourcePath("UP.wav")));
        downClip    = load(new File(ResourcePaths.resourcePath("DOWN.wav")));
        rightClip   = load(new File(ResourcePaths.resourcePath("RIGHT.wav")));
        leftClip    = load(new File(ResourcePaths.resourcePath("LEFT.wav")));
        pauseClip   = load(new File(ResourcePaths.resourcePath("Japanese type beat - Toetu.wav")));
        ingameClip  = load(new File(ResourcePaths.resourcePath("ingameOST.wav")));
    }

    private Clip load(File file) {
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(file));
            return clip;
        } catch (IOException | LineUnavailableException | UnsupportedAudioFileException ex) {
            Logger.getLogger(Soundtracks.class.getName()).log(Level.WARNING,
                    "Could not load sound: " + file.getName(), ex);
            return null;
        }
    }

    //------------------------------------------------------------------
    // Exclusive background music
    //------------------------------------------------------------------
    private Clip backgroundClip(String track) {
        if (track == null) {
            return null;
        }
        switch (track) {
            case "menu":    return menuClip;
            case "ingame":  return ingameClip;
            case "endGame": return endgameClip;
            case "PAUSE":   return pauseClip;
            default:        return null;
        }
    }

    private static boolean isBackgroundTrack(String track) {
        return "menu".equals(track) || "ingame".equals(track)
                || "endGame".equals(track) || "PAUSE".equals(track);
    }

    /**
     * Plays exactly one background track at a time ("menu", "ingame",
     * "PAUSE" or "endGame"). Any other background track is stopped first.
     * Re-selecting the track that is already playing is a no-op (the music
     * is not restarted from the beginning, e.g. when moving to the next
     * level). Passing {@code null} stops all background music.
     */
    public void playBackground(String track) {
        if (track != null && track.equals(currentBackground)) {
            Clip clip = backgroundClip(track);
            if (clip != null && !clip.isRunning()) {
                clip.setFramePosition(0);
                clip.start();
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
            return;
        }
        stopBackground();
        if (track == null) {
            return;
        }
        Clip clip = backgroundClip(track);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.start();
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            currentBackground = track;
        }
    }

    /** Stops whichever background track is playing. */
    public void stopBackground() {
        Clip clip = backgroundClip(currentBackground);
        if (clip != null) {
            clip.stop();
        }
        currentBackground = null;
    }

    public String getCurrentBackground() {
        return currentBackground;
    }

    private static void playEffect(Clip clip) {
        if (clip != null) {
            clip.setFramePosition(0);
            clip.start();
        }
    }

    private static void stopEffect(Clip clip) {
        if (clip != null) {
            clip.stop();
        }
    }

    //------------------------------------------------------------------
    // Compatibility API (delegates to the exclusive background logic)
    //------------------------------------------------------------------
    public void startOST(String screen) throws UnsupportedAudioFileException {
        if (isBackgroundTrack(screen)) {
            playBackground(screen);
            return;
        }
        switch (screen) {
            case "UP":    playEffect(upClip);     break;
            case "DOWN":  playEffect(downClip);   break;
            case "LEFT":  playEffect(leftClip);   break;
            case "RIGHT": playEffect(rightClip);  break;
            case "WON":   playEffect(winnerClip); break;
            default:
                break;
        }
    }

    public void stopOST(String screen) {
        if (isBackgroundTrack(screen)) {
            // Only clear the track if it matches what is actually playing,
            // so stopping an already-replaced track is harmless.
            if (screen.equals(currentBackground)) {
                stopBackground();
            }
            return;
        }
        switch (screen) {
            case "UP":    stopEffect(upClip);     break;
            case "DOWN":  stopEffect(downClip);   break;
            case "LEFT":  stopEffect(leftClip);   break;
            case "RIGHT": stopEffect(rightClip);  break;
            case "WON":   stopEffect(winnerClip); break;
            default:
                break;
        }
    }
}
