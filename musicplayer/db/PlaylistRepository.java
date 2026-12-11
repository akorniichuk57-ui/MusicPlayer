package musicplayer.db;

import musicplayer.models.Track;
import musicplayer.playlists.Playlist;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepository {

    public boolean save(Playlist playlist) {
        String insertPlaylist =
                "INSERT INTO playlists (name) VALUES (?)";

        String insertItem =
                "INSERT INTO playlist_items " +
                "(playlist_id, track_id, position) VALUES (?, ?, ?)";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int playlistId;

                try (PreparedStatement stmt =
                             conn.prepareStatement(insertPlaylist)) {

                    stmt.setString(1, playlist.getName());
                    stmt.executeUpdate();
                }

                try (Statement stmt = conn.createStatement();
                     ResultSet rs =
                             stmt.executeQuery("SELECT last_insert_rowid()")) {

                    if (!rs.next()) {
                        throw new SQLException(
                                "Не вдалося отримати ID плейлиста");
                    }

                    playlistId = rs.getInt(1);
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(insertItem)) {

                    int position = 0;

                    for (Track track : playlist.getTracks()) {
                        stmt.setInt(1, playlistId);
                        stmt.setInt(2, track.getId());
                        stmt.setInt(3, position++);
                        stmt.addBatch();
                    }

                    stmt.executeBatch();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Помилка збереження плейлиста: " + e.getMessage());
            return false;
        }
    }

    public List<String> findAllNames() {
        List<String> names = new ArrayList<>();

        String sql = "SELECT name FROM playlists ORDER BY id DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

        } catch (SQLException e) {
            System.err.println(
                    "Помилка читання плейлистів: " + e.getMessage());
        }

        return names;
    }

    public Playlist findByName(String name) {
        String sql =
                "SELECT t.id, t.title, t.artist, t.album, " +
                "t.file_path, t.format, t.duration " +
                "FROM playlists p " +
                "JOIN playlist_items pi ON p.id = pi.playlist_id " +
                "JOIN tracks t ON pi.track_id = t.id " +
                "WHERE p.name = ? " +
                "ORDER BY pi.position";

        Playlist playlist = new Playlist(name);

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Track track = new Track(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("artist"),
                            rs.getString("album"),
                            rs.getString("file_path"),
                            rs.getString("format"),
                            java.time.Duration.ofSeconds(
                                    rs.getLong("duration"))
                    );

                    playlist.addTrack(track);
                }
            }

        } catch (SQLException e) {
            System.err.println(
                    "Помилка завантаження плейлиста: " + e.getMessage());
            return null;
        }

        return playlist;
    }

    public boolean addTrack(String playlistName, Track track) {
        String sql =
                "INSERT INTO playlist_items (playlist_id, track_id, position) " +
                "SELECT p.id, ?, " +
                "COALESCE((SELECT MAX(pi.position) + 1 " +
                "FROM playlist_items pi WHERE pi.playlist_id = p.id), 0) " +
                "FROM playlists p WHERE p.name = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, track.getId());
            stmt.setString(2, playlistName);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(
                    "Помилка додавання композиції: " + e.getMessage());
            return false;
        }
    }

    public boolean removeTrack(String playlistName, int trackId) {
        String sql =
                "DELETE FROM playlist_items " +
                "WHERE track_id = ? " +
                "AND playlist_id = " +
                "(SELECT id FROM playlists WHERE name = ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, trackId);
            stmt.setString(2, playlistName);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(
                    "Помилка видалення композиції: " + e.getMessage());
            return false;
        }
    }

    public boolean renamePlaylist(String oldName, String newName) {
        String sql =
                "UPDATE playlists SET name = ? WHERE name = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newName);
            stmt.setString(2, oldName);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(
                    "Помилка перейменування плейлиста: " + e.getMessage());
            return false;
        }
    }

    public boolean deletePlaylist(String name) {
        String deleteItems =
                "DELETE FROM playlist_items " +
                "WHERE playlist_id = " +
                "(SELECT id FROM playlists WHERE name = ?)";

        String deletePlaylist =
                "DELETE FROM playlists WHERE name = ?";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement stmt =
                             conn.prepareStatement(deleteItems)) {

                    stmt.setString(1, name);
                    stmt.executeUpdate();
                }

                int deleted;

                try (PreparedStatement stmt =
                             conn.prepareStatement(deletePlaylist)) {

                    stmt.setString(1, name);
                    deleted = stmt.executeUpdate();
                }

                conn.commit();
                return deleted > 0;

            } catch (SQLException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Помилка видалення плейлиста: " + e.getMessage());
            return false;
        }
    }
}
