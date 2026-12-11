package musicplayer.visitors;

import musicplayer.models.Track;

public class TrackInfoVisitor implements ITrackVisitor {
    private String result = "";

    public String getResult() {
        return result;
    }


    @Override
    public void visit(Track track) {
        long totalSeconds = track.getDuration().getSeconds();
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        result = String.format(
            "Назва: %s; Виконавець: %s; Альбом: %s; Формат: %s; Тривалість: %d:%02d",
            track.getTitle(),
            track.getArtist(),
            track.getAlbum(),
            track.getFormat(),
            minutes,
            seconds
        );
    }

}
