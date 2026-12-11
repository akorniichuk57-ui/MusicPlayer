package musicplayer.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import musicplayer.models.Track;

public class TrackRepository {

    public List<Track> findAll() throws SQLException {
        List<Track> tracks = new ArrayList<>();

        String sql = "SELECT id, title, artist, album, file_path, format, duration "
                   + "FROM tracks ORDER BY id";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                Track track = new Track(
                        result.getInt("id"),
                        result.getString("title"),
                        result.getString("artist"),
                        result.getString("album"),
                        result.getString("file_path"),
                        result.getString("format"),
                        Duration.ofSeconds(result.getLong("duration"))
                );

                tracks.add(track);
            }
        }

        return tracks;
    }
}
