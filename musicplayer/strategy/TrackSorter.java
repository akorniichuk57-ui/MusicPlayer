package musicplayer.strategy;

import musicplayer.models.Track;
import java.util.List;

public class TrackSorter {

    private SortStrategy strategy;

    public void setStrategy(SortStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException(
                "Стратегія сортування не може бути null"
            );
        }

        this.strategy = strategy;
    }

    public List<Track> sortTracks(List<Track> tracks) {
        if (strategy == null) {
            throw new IllegalStateException(
                "Спочатку потрібно вибрати спосіб сортування"
            );
        }

        return strategy.sort(tracks);
    }
}