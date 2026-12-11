package musicplayer.strategy;

import musicplayer.models.Track;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SortByDuration implements SortStrategy {

    @Override
    public List<Track> sort(List<Track> tracks) {
        List<Track> result = new ArrayList<>(tracks);

        result.sort(
            Comparator.comparing(
                Track::getDuration,
                Comparator.nullsLast(Comparator.naturalOrder())
            )
        );

        return result;
    }
}