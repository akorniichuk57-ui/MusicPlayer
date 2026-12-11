package musicplayer.playlists;

import musicplayer.models.Track;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Playlist {
    private final List<Track> tracks = new ArrayList<>();
    private String name;

    public Playlist(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Track> getTracks() {
        return Collections.unmodifiableList(tracks);
    }

    public void addTrack(Track track) {
        Objects.requireNonNull(track, "track cannot be null");
        tracks.add(track);
    }

    public boolean removeTrack(Track track) {
        return tracks.remove(track);
    }

    public Track getTrack(int index) {
        if (index < 0 || index >= tracks.size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + tracks.size());
        }
        return tracks.get(index);
    }

    public int getCount() {
        return tracks.size();
    }
}