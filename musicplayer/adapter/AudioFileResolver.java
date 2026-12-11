package musicplayer.adapter;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class AudioFileResolver {

    private AudioFileResolver() {
    }

    public static File resolve(String storedPath) {
        String normalized = storedPath.replace('\\', '/');

        if (normalized.startsWith("/") ||
                normalized.contains("../")) {
            throw new IllegalArgumentException(
                    "Некоректний шлях до аудіофайлу: " + storedPath
            );
        }

        String relativePath = normalized.startsWith("music/")
                ? normalized.substring("music/".length())
                : normalized;

        List<Path> locations = new ArrayList<>();

        try {
            Path codeLocation = Paths.get(
                    AudioFileResolver.class
                            .getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI()
            );

            if (!Files.isDirectory(codeLocation)) {
                codeLocation = codeLocation.getParent();
            }

            locations.add(codeLocation);

        } catch (URISyntaxException | NullPointerException e) {
            // Використаємо робочу директорію як запасний варіант.
        }

        locations.add(Paths.get(System.getProperty("user.dir")));

        for (Path location : locations) {
            Path current = location.toAbsolutePath().normalize();

            while (current != null) {

                Path[] candidates = {
                        current.resolve("music")
                                .resolve(relativePath),

                        current.resolve("musicplayer")
                                .resolve("music")
                                .resolve(relativePath),

                        current.resolve(normalized)
                };

                for (Path candidate : candidates) {
                    if (Files.isRegularFile(candidate)) {
                        return candidate.toFile();
                    }
                }

                current = current.getParent();
            }
        }

        throw new IllegalArgumentException(
                "Аудіофайл не знайдено: " + storedPath
        );
    }
}
