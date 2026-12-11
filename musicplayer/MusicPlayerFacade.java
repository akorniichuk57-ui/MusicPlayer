package musicplayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import musicplayer.adapter.AudioPlayer;
import musicplayer.adapter.AudioPlayerAdapter;
import musicplayer.commands.PauseCommand;
import musicplayer.commands.PlayCommand;
import musicplayer.core.Player;
import musicplayer.core.PlayerHistory;
import musicplayer.models.Track;

public class MusicPlayerFacade {

    private final Player player = new Player();
    private final AudioPlayer audioPlayer = new AudioPlayerAdapter(player);
    private final PlayerHistory history = new PlayerHistory();
    private final List<Track> playbackQueue = new ArrayList<>();
    private int currentQueueIndex = -1;

    public MusicPlayerFacade() {
        audioPlayer.setOnPlaybackFinished(this::playNextTrack);
    }

    public void playPlaylist(List<Track> tracks, boolean shuffle) {
        if (tracks == null || tracks.isEmpty()) {
            return;
        }

        playbackQueue.clear();
        playbackQueue.addAll(tracks);

        if (shuffle) {
            Collections.shuffle(playbackQueue);
        }

        currentQueueIndex = 0;
        playQueueTrack();
    }

    private void playQueueTrack() {
        if (currentQueueIndex >= 0
                && currentQueueIndex < playbackQueue.size()) {

            Track track = playbackQueue.get(currentQueueIndex);

            new PlayCommand(player, track).execute();
            audioPlayer.play(track);
        }
    }

    private void playNextTrack() {
        if (currentQueueIndex + 1 < playbackQueue.size()) {
            currentQueueIndex++;
            playQueueTrack();
        } else {
            currentQueueIndex = -1;
            player.finish();
        }
    }

    public void playTrack(Track track) {
        playbackQueue.clear();
        currentQueueIndex = -1;

        new PlayCommand(player, track).execute();
        audioPlayer.play(track);
    }

    public void pause() {
        new PauseCommand(player).execute();
        audioPlayer.pause();
    }

    public void resume() {
        if (player.isPaused()) {
            player.play(player.getCurrentTrack());
            audioPlayer.resume();
        }
    }

    public void setVolume(int volume) {
        player.setVolume(volume);
        audioPlayer.setVolume(volume);
    }

    public void setEqualizer(double bass, double mid, double treble) {
        audioPlayer.setEqualizer(bass, mid, treble);
    }

    public void saveState() {
        history.save(player);
    }

    public boolean restoreState() {
        return history.undo(player);
    }

    public Player getPlayer() {
        return player;
    }
}