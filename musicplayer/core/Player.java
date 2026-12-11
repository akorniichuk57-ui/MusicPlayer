package musicplayer.core;

import musicplayer.models.Track;
import java.util.Objects;

public class Player {
    private Track currentTrack;
    private int volume = 50;
    private boolean isPlaying;
    private boolean isPaused;

    public Track getCurrentTrack() { return currentTrack; }
    public int getVolume() { return volume; }
    public boolean isPlaying() { return isPlaying; }
    public boolean isPaused() { return isPaused; }

    public void play(Track track) {
        Objects.requireNonNull(track, "track cannot be null");
        this.currentTrack = track;
        this.isPlaying = true;
        this.isPaused = false;
    }

    public void pause() {
        if (isPlaying) {
            isPlaying = false;
            isPaused = true;
        }
    }


    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Гучність має бути від 0 до 100.");
        }
        this.volume = volume;
    }

    public void finish() {
    isPlaying = false;
    isPaused = false;
    }
    
    public PlayerMemento saveState() {
        return new PlayerMemento(currentTrack, volume, isPlaying, isPaused);
    }

    public void restoreState(PlayerMemento memento) {
        Objects.requireNonNull(memento, "memento cannot be null");
        this.currentTrack = memento.getTrack();
        this.volume = memento.getVolume();
        this.isPlaying = memento.isPlaying();
        this.isPaused = memento.isPaused();
    }
}