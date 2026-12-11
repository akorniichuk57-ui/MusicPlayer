package musicplayer.core;

import java.util.ArrayList;
import java.util.List;

public class PlayerHistory {

    private final List<PlayerMemento> history = new ArrayList<>();

    // Збереження поточного стану
    public void save(Player player) {
        history.add(player.saveState());
        System.out.println("Стан програвача збережено.");
    }

    // Відновлення останнього збереженого стану
    public boolean undo(Player player) {
        if (history.isEmpty()) {
            System.out.println("Немає збережених станів.");
            return false;
        }

        PlayerMemento memento =
                history.remove(history.size() - 1);

        player.restoreState(memento);

        System.out.println("Попередній стан відновлено.");
        return true;
    }
}
