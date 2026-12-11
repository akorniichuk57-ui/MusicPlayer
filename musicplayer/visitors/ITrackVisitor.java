package musicplayer.visitors;

import musicplayer.models.Track;

public interface ITrackVisitor {
    void visit(Track track);
}