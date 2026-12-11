package musicplayer.commands;

import musicplayer.core.Player;

public class PauseCommand implements ICommand {
    private final Player player;

    public PauseCommand(Player player) {
        this.player = player;
    }

    @Override
    public void execute() {
        player.pause();
    }
}