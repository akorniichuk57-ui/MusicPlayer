package musicplayer.visitors;

import musicplayer.models.Track;

public class TrackAnalyzer {
    public void accept(Track track, ITrackVisitor visitor) {
        visitor.visit(track);
    }
}