package musicplayer.models;

import java.time.Duration;

public class Track {
    private int id;
    private String title;
    private String artist;
    private String album;
    private String filePath;
    private String format;
    private Duration duration;

    public Track(int id, String title, String artist, String album, String filePath, String format, Duration duration) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.filePath = filePath;
        this.format = format;
        this.duration = duration;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public Duration getDuration() { return duration; }
    public void setDuration(Duration duration) { this.duration = duration; }

    @Override
    public String toString() {
        return title + " — " + artist;
    }
}