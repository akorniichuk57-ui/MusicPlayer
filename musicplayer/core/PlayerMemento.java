package musicplayer.core;

import musicplayer.models.Track;

public final class PlayerMemento {
    private final Track track;
    private final int volume;
    private final boolean isPlaying;
    private final boolean isPaused;

    public PlayerMemento(Track track, int volume, boolean isPlaying, boolean isPaused) {
        this.track = track;
        this.volume = volume;
        this.isPlaying = isPlaying;
        this.isPaused = isPaused;
    }

    public Track getTrack() { return track; }
    public int getVolume() { return volume; }
    public boolean isPlaying() { return isPlaying; }
    public boolean isPaused() { return isPaused; }
}