package musicplayer.adapter;

import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.EqualizerBand;

import musicplayer.core.Player;
import musicplayer.models.Track;

import java.io.File;

public class Mp3Decoder {

    static {
        try {
            Platform.startup(() ->
                    Platform.setImplicitExit(false)
            );
        } catch (IllegalStateException e) {
            Platform.setImplicitExit(false);
        }
    }

    private MediaPlayer mediaPlayer;

    private Runnable onPlaybackFinished = () -> {};

    private double bassGain = 0;
    private double midGain = 0;
    private double trebleGain = 0;

    public void setOnPlaybackFinished(Runnable listener) {
        this.onPlaybackFinished = listener != null
                ? listener
                : () -> {};
    }

    public void pause() {
        if (mediaPlayer != null) {
            Platform.runLater(() -> mediaPlayer.pause());
        }
    }

    public void stop() {
        MediaPlayer playerToStop = mediaPlayer;

        Runnable stopTask = () -> {
            if (playerToStop != null) {
                playerToStop.stop();
                playerToStop.dispose();
            }

            if (mediaPlayer == playerToStop) {
                mediaPlayer = null;
            }
        };

        if (Platform.isFxApplicationThread()) {
            stopTask.run();
        } else {
            Platform.runLater(stopTask);
        }
    }

    public void resume() {
        if (mediaPlayer != null) {
            Platform.runLater(() -> mediaPlayer.play());
        }
    }

    public void setVolume(int volume) {
        if (mediaPlayer != null) {
            Platform.runLater(() ->
                    mediaPlayer.setVolume(volume / 100.0)
            );
        }
    }

    public void setEqualizer(double bass, double mid, double treble) {
        bassGain = bass;
        midGain = mid;
        trebleGain = treble;

        Platform.runLater(() -> {
            if (mediaPlayer != null) {
                applyEqualizer(mediaPlayer);
            }
        });
    }

    private void applyEqualizer(MediaPlayer target) {
        target.getAudioEqualizer().setEnabled(true);

        for (EqualizerBand band : target.getAudioEqualizer().getBands()) {
            double frequency = band.getCenterFrequency();

            if (frequency <= 125) {
                band.setGain(bassGain);
            } else if (frequency >= 4000) {
                band.setGain(trebleGain);
            } else {
                band.setGain(midGain);
            }
        }
    }

    public void playMp3(Player player, Track track) {

        System.out.println(
                "Відтворення MP3: " + track.getTitle()
        );

        try {
          File audioFile = AudioFileResolver.resolve(
                    track.getFilePath()
                    );

            if (!audioFile.exists() || !audioFile.isFile()) {
                throw new IllegalArgumentException(
                        "Аудіофайл не знайдено: "
                                + audioFile.getAbsolutePath()
                );
            }

            String fileUrl = audioFile.toURI().toString();

            Runnable playTask = () -> {

                if (mediaPlayer != null) {
                    mediaPlayer.stop();
                    mediaPlayer.dispose();
                    mediaPlayer = null;
                }

                Media media = new Media(fileUrl);
                MediaPlayer newPlayer = new MediaPlayer(media);

                mediaPlayer = newPlayer;

                newPlayer.setVolume(
                        player.getVolume() / 100.0
                );

                applyEqualizer(newPlayer);

                newPlayer.setOnReady(() -> {
                    newPlayer.play();

                    System.out.println(
                            "Почалося відтворення: "
                                    + track.getTitle()
                    );
                });

                newPlayer.setOnError(() ->
                        System.err.println(
                                "Помилка аудіо: "
                                        + newPlayer.getError()
                        )
                );

                newPlayer.setOnEndOfMedia(() -> {
                    System.out.println(
                            "Завершено: " + track.getTitle()
                    );

                    onPlaybackFinished.run();
                });
            };

            if (Platform.isFxApplicationThread()) {
                playTask.run();
            } else {
                Platform.runLater(playTask);
            }

        } catch (Exception e) {
            System.err.println(
                    "Помилка відтворення MP3: "
                            + e.getMessage()
            );
        }
    }
}
