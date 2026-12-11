package musicplayer.adapter;

import musicplayer.core.Player;
import musicplayer.models.Track;

public class AudioPlayerAdapter implements AudioPlayer {

    private final Player player;
    private final Mp3Decoder mp3Decoder;
    private final WavDecoder wavDecoder;

    private String activeFormat;

    public AudioPlayerAdapter(Player player) {
        if (player == null) {
            throw new IllegalArgumentException(
                    "Player не може бути null"
            );
        }

        this.player = player;
        this.mp3Decoder = new Mp3Decoder();
        this.wavDecoder = new WavDecoder();
    }

    @Override
    public void play(Track track) {
        if (track == null) {
            throw new IllegalArgumentException(
                    "Композиція не може бути null"
            );
        }

        String format = track.getFormat();

        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException(
                    "Формат композиції не вказаний"
            );
        }

        activeFormat = format.toLowerCase().trim();
        mp3Decoder.stop();
        wavDecoder.stop();

        switch (activeFormat) {
            case "mp3":
                mp3Decoder.playMp3(player, track);
                break;

            case "wav":
                wavDecoder.playWav(player, track);
                break;

            default:
                activeFormat = null;
                throw new IllegalArgumentException(
                        "Непідтримуваний формат: " + format
                );
        }
    }

    @Override
    public void pause() {
        if ("wav".equals(activeFormat)) {
            wavDecoder.pause();
        } else {
            mp3Decoder.pause();
        }
    }

    @Override
    public void resume() {
        if ("wav".equals(activeFormat)) {
            wavDecoder.resume();
        } else {
            mp3Decoder.resume();
        }
    }

    @Override
    public void setVolume(int volume) {
        if ("wav".equals(activeFormat)) {
            wavDecoder.setVolume(volume);
        } else {
            mp3Decoder.setVolume(volume);
        }
    }

    @Override
    public void setEqualizer(double bass, double mid, double treble) {
        mp3Decoder.setEqualizer(bass, mid, treble);
        wavDecoder.setEqualizer(bass, mid, treble);
    }

    @Override
    public void setOnPlaybackFinished(Runnable listener) {
        mp3Decoder.setOnPlaybackFinished(listener);
        wavDecoder.setOnPlaybackFinished(listener);
    }
}
