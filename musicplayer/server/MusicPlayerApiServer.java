package musicplayer.server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import musicplayer.db.TrackRepository;
import musicplayer.models.Track;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class MusicPlayerApiServer {

    private final int port;
    private HttpServer server;
    private final TrackRepository repository = new TrackRepository();

    public MusicPlayerApiServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(
                new InetSocketAddress(port), 0
        );

        server.createContext("/api/tracks", this::handleTracks);

        server.setExecutor(null);
        server.start();

        System.out.println(
                "API сервер запущено: http://localhost:" + port + "/api/tracks"
        );
    }

    private void handleTracks(HttpExchange exchange)
            throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            List<Track> tracks = repository.findAll();

            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < tracks.size(); i++) {
                Track track = tracks.get(i);

                if (i > 0) {
                    json.append(",");
                }

                json.append("{")
                    .append("\"id\":").append(track.getId()).append(",")
                    .append("\"title\":\"").append(escape(track.getTitle())).append("\",")
                    .append("\"artist\":\"").append(escape(track.getArtist())).append("\",")
                    .append("\"album\":\"").append(escape(track.getAlbum())).append("\",")
                    .append("\"format\":\"").append(escape(track.getFormat())).append("\"")
                    .append("}");
            }
            json.append("]");

            byte[] response = json.toString()
                    .getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }

        } catch (Exception e) {
            byte[] response = "{\"error\":\"Database error\"}"
                    .getBytes(StandardCharsets.UTF_8);

            exchange.sendResponseHeaders(500, response.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        }
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
}
