package musicplayer.strategy;

import musicplayer.models.Track;
import java.util.List;

public interface SortStrategy {
    List<Track> sort(List<Track> tracks);
}