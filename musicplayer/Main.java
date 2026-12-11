package musicplayer;

import javax.swing.SwingUtilities;
import java.sql.SQLException;

import musicplayer.db.Database;
import musicplayer.server.MusicPlayerApiServer;
import musicplayer.ui.MainWindow;

public class Main {

    public static void main(String[] args) {

        // Ініціалізація локальної бази SQLite
        try {
            Database.initialize();
            System.out.println("SQLite: база даних готова.");
        } catch (SQLException e) {
            System.err.println(
                    "Помилка ініціалізації SQLite: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // Запуск API-сервера
        try {
            MusicPlayerApiServer server =
                    new MusicPlayerApiServer(8080);

            server.start();

            System.out.println(
                    "API-сервер запущено: http://localhost:8080/api/tracks");

        } catch (Exception e) {
            System.err.println(
                    "Не вдалося запустити API-сервер: " + e.getMessage());
        }

        // Запуск графічного інтерфейсу
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}
