package musicplayer.playlists;

import musicplayer.models.Track;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class PlaylistIterator implements Iterator<Track> {
    private final List<Track> tracks;
    private int position = 0;

    public PlaylistIterator(Playlist playlist) {
        this.tracks = playlist.getTracks();
    }

    @Override
    public boolean hasNext() {
        return position < tracks.size();
    }

    @Override
    public Track next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return tracks.get(position++);
    }
}