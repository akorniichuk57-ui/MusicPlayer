package musicplayer.commands;

import musicplayer.core.Player;
import musicplayer.models.Track;

public class PlayCommand implements ICommand {
    private final Player player;
    private final Track track;

    public PlayCommand(Player player, Track track) {
        this.player = player;
        this.track = track;
    }

    @Override
    public void execute() {
        player.play(track);
    }
}