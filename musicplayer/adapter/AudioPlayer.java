package musicplayer.adapter;

import musicplayer.models.Track;

public interface AudioPlayer {
    void play(Track track);
    void pause();
    void resume();
    void setVolume(int volume);
    void setEqualizer(double bass, double mid, double treble);
    void setOnPlaybackFinished(Runnable listener);
}
