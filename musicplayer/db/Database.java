package musicplayer.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Database {

    private static final Path DB_DIR = getDatabaseDirectory();

    private static final Path DB_PATH =
            DB_DIR.resolve("musicplayer.db");

    private static final String URL =
            "jdbc:sqlite:" + DB_PATH.toAbsolutePath();

    private static Path getDatabaseDirectory() {

        //  портативній версії шлях передає jpackage через $APPDIR.
        String appDir = System.getProperty("musicplayer.appDir");

        if (appDir != null && !appDir.isBlank()) {
            return Paths.get(appDir);
        }

        // ля запуску з IDE або папки out.
        try {
            Path location = Paths.get(
                    Database.class.getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI()
            );

            if (Files.isRegularFile(location)) {
                return location.getParent();
            }

        } catch (Exception e) {
            System.err.println(
                    "е вдалося визначити папку застосунку: "
                            + e.getMessage()
            );
        }

        return Paths.get(
                System.getProperty("user.home"),
                "MusicPlayer"
        );
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");

            Files.createDirectories(DB_DIR);

            Connection connection =
                    DriverManager.getConnection(URL);

            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }

            return connection;

        } catch (Exception e) {
            throw new SQLException(
                    "е вдалося підключитися до SQLite: "
                            + e.getMessage(), e
            );
        }
    }

    public static void initialize() throws SQLException {
        String tracks = """
                CREATE TABLE IF NOT EXISTS tracks (
                    id INTEGER PRIMARY KEY,
                    title TEXT NOT NULL,
                    artist TEXT,
                    album TEXT,
                    file_path TEXT,
                    format TEXT,
                    duration INTEGER
                )
                """;

        String playlists = """
                CREATE TABLE IF NOT EXISTS playlists (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String playlistItems = """
                CREATE TABLE IF NOT EXISTS playlist_items (
                    playlist_id INTEGER NOT NULL,
                    track_id INTEGER NOT NULL,
                    position INTEGER NOT NULL,
                    PRIMARY KEY (playlist_id, track_id),
                    FOREIGN KEY (playlist_id) REFERENCES playlists(id),
                    FOREIGN KEY (track_id) REFERENCES tracks(id)
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(tracks);
            statement.execute(playlists);
            statement.execute(playlistItems);
        }
    }
}
