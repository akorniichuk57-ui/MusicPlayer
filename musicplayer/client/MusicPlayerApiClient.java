package musicplayer.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class MusicPlayerApiClient {
    private final HttpClient httpClient;
    private final String baseAddress;

    public MusicPlayerApiClient(String baseAddress) {
        this.baseAddress = baseAddress;
        this.httpClient = HttpClient.newHttpClient();
    }

    public CompletableFuture<String> getTracksJsonAsync() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseAddress + "api/tracks"))
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body);
    }
}