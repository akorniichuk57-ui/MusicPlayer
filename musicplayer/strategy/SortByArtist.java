package musicplayer.strategy;

import musicplayer.models.Track;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SortByArtist implements SortStrategy {

    @Override
    public List<Track> sort(List<Track> tracks) {
        List<Track> result = new ArrayList<>(tracks);

        result.sort(
            Comparator.comparing(
                Track::getArtist,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
            )
        );

        return result;
    }
}