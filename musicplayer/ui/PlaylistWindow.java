package musicplayer.ui;

import java.awt.*;
import java.util.List;

import javax.swing.*;

import musicplayer.MusicPlayerFacade;
import musicplayer.db.PlaylistRepository;
import musicplayer.db.TrackRepository;
import musicplayer.models.Track;
import musicplayer.playlists.Playlist;
import musicplayer.playlists.PlaylistIterator;

public class PlaylistWindow extends JFrame {

    private final MusicPlayerFacade player;
    private final JTextField nameField = new JTextField(18);

    // Список усіх композицій бібліотеки
    private final DefaultListModel<Track> trackModel =
            new DefaultListModel<>();

    private final JList<Track> trackList =
            new JList<>(trackModel);

    // Список композицій вибраного плейлиста
    private final DefaultListModel<Track> playlistTrackModel =
            new DefaultListModel<>();

    private final JList<Track> playlistTrackList =
            new JList<>(playlistTrackModel);

    // Список збережених плейлистів
    private final DefaultListModel<String> playlistModel =
            new DefaultListModel<>();

    private final JList<String> playlistList =
            new JList<>(playlistModel);

    private final TrackRepository trackRepository =
            new TrackRepository();

    private final PlaylistRepository playlistRepository =
            new PlaylistRepository();

    public PlaylistWindow(MusicPlayerFacade player) {
        this.player = player;

        setTitle("Керування плейлистами");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        trackList.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );

        playlistTrackList.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );

        JPanel createPanel = new JPanel(new FlowLayout());
        createPanel.add(new JLabel("Назва плейлиста:"));
        createPanel.add(nameField);

        JButton saveButton =
                new JButton("Створити та зберегти");

        JButton refreshButton =
                new JButton("Оновити списки");

        JButton shuffleButton =
                new JButton("Перемішати та відтворити");

        JButton addTrackButton =
                new JButton("Додати трек");

        JButton removeTrackButton =
                new JButton("Видалити трек");

        JButton renameButton =
                new JButton("Перейменувати");

        JButton deletePlaylistButton =
                new JButton("Видалити плейлист");

        JPanel leftPanel = new JPanel(new BorderLayout());

        leftPanel.add(
                new JLabel("Музична бібліотека"),
                BorderLayout.NORTH
        );

        leftPanel.add(
                new JScrollPane(trackList),
                BorderLayout.CENTER
        );

        JPanel playlistPanel = new JPanel(new BorderLayout());

        playlistPanel.add(
                new JLabel("Збережені плейлисти"),
                BorderLayout.NORTH
        );

        playlistPanel.add(
                new JScrollPane(playlistList),
                BorderLayout.CENTER
        );

        JPanel playlistTracksPanel = new JPanel(new BorderLayout());

        playlistTracksPanel.add(
                new JLabel("Композиції вибраного плейлиста"),
                BorderLayout.NORTH
        );

        playlistTracksPanel.add(
                new JScrollPane(playlistTrackList),
                BorderLayout.CENTER
        );

        JSplitPane rightSplitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                playlistPanel,
                playlistTracksPanel
        );

        rightSplitPane.setResizeWeight(0.5);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(rightSplitPane, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftPanel,
                rightPanel
        );

        splitPane.setResizeWeight(0.6);

        JPanel buttonsPanel = new JPanel(new GridLayout(2, 4, 5, 5));

        buttonsPanel.add(saveButton);
        buttonsPanel.add(refreshButton);
        buttonsPanel.add(shuffleButton);
        buttonsPanel.add(addTrackButton);
        buttonsPanel.add(removeTrackButton);
        buttonsPanel.add(renameButton);
        buttonsPanel.add(deletePlaylistButton);

        add(createPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> savePlaylist());

        refreshButton.addActionListener(e -> {
            loadTracks();
            loadPlaylists();
        });

        playlistList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedName = playlistList.getSelectedValue();

                if (selectedName != null) {
                    showPlaylistTracks(selectedName);
                }
            }
        });

        shuffleButton.addActionListener(e -> shufflePlaylist());
        addTrackButton.addActionListener(e -> addTrackToPlaylist());
        removeTrackButton.addActionListener(e -> removeTrackFromPlaylist());
        renameButton.addActionListener(e -> renamePlaylist());
        deletePlaylistButton.addActionListener(e -> deletePlaylist());

        loadTracks();
        loadPlaylists();
    }

    private void loadTracks() {
        trackModel.clear();

        try {
            List<Track> tracks = trackRepository.findAll();

            for (Track track : tracks) {
                trackModel.addElement(track);
            }

        } catch (Exception e) {
            showError(
                    "Не вдалося завантажити композиції: "
                            + e.getMessage()
            );
        }
    }

    private void loadPlaylists() {
        playlistModel.clear();

        List<String> names = playlistRepository.findAllNames();

        for (String name : names) {
            playlistModel.addElement(name);
        }
    }

    private void savePlaylist() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showError("Введіть назву плейлиста.");
            return;
        }

        List<Track> selectedTracks =
                trackList.getSelectedValuesList();

        Playlist playlist = new Playlist(name);

        for (Track track : selectedTracks) {
            playlist.addTrack(track);
        }

        boolean saved = playlistRepository.save(playlist);

        if (saved) {
            JOptionPane.showMessageDialog(
                    this,
                    "Плейлист успішно збережено!"
            );

            nameField.setText("");
            trackList.clearSelection();
            loadPlaylists();

        } else {
            showError("Не вдалося зберегти плейлист.");
        }
    }

    private void shufflePlaylist() {
        String selectedName = playlistList.getSelectedValue();

        if (selectedName == null) {
            showError("Спочатку виберіть плейлист.");
            return;
        }

        Playlist playlist =
                playlistRepository.findByName(selectedName);

        if (playlist == null || playlist.getTracks().isEmpty()) {
            showError("Плейлист порожній.");
            return;
        }

        player.playPlaylist(playlist.getTracks(), true);

        JOptionPane.showMessageDialog(
                this,
                "Перемішане відтворення плейлиста розпочато."
        );
    }

    private void addTrackToPlaylist() {
        String selectedName = playlistList.getSelectedValue();

        if (selectedName == null) {
            showError("Спочатку виберіть плейлист.");
            return;
        }

        List<Track> selectedTracks =
                trackList.getSelectedValuesList();

        if (selectedTracks.isEmpty()) {
            showError("Виберіть одну або декілька композицій з бібліотеки.");
            return;
        }

        boolean success = true;

        for (Track track : selectedTracks) {
            if (!playlistRepository.addTrack(selectedName, track)) {
                success = false;
            }
        }

        if (success) {
            showPlaylistTracks(selectedName);

            JOptionPane.showMessageDialog(
                    this,
                    "Композиції додано до плейлиста!"
            );

        } else {
            showError("Не вдалося додати деякі композиції.");
        }
    }

    private void removeTrackFromPlaylist() {
        String selectedName = playlistList.getSelectedValue();

        if (selectedName == null) {
            showError("Спочатку виберіть плейлист.");
            return;
        }

        List<Track> selectedTracks =
                playlistTrackList.getSelectedValuesList();

        if (selectedTracks.isEmpty()) {
            showError("Виберіть композиції, які потрібно видалити.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Видалити вибрані композиції з плейлиста?",
                "Підтвердження",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = true;

        for (Track track : selectedTracks) {
            if (!playlistRepository.removeTrack(
                    selectedName,
                    track.getId()
            )) {
                success = false;
            }
        }

        showPlaylistTracks(selectedName);

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Композиції видалено з плейлиста!"
            );

        } else {
            showError("Не вдалося видалити деякі композиції.");
        }
    }

    private void renamePlaylist() {
        String oldName = playlistList.getSelectedValue();

        if (oldName == null) {
            showError("Спочатку виберіть плейлист.");
            return;
        }

        String newName = JOptionPane.showInputDialog(
                this,
                "Введіть нову назву плейлиста:",
                oldName
        );

        if (newName == null) {
            return;
        }

        newName = newName.trim();

        if (newName.isEmpty()) {
            showError("Назва плейлиста не може бути порожньою.");
            return;
        }

        if (newName.equals(oldName)) {
            return;
        }

        boolean renamed =
                playlistRepository.renamePlaylist(oldName, newName);

        if (renamed) {
            loadPlaylists();
            playlistList.setSelectedValue(newName, true);

            JOptionPane.showMessageDialog(
                    this,
                    "Плейлист успішно перейменовано!"
            );

        } else {
            showError("Не вдалося перейменувати плейлист. Можливо, така назва вже існує.");
        }
    }

    private void deletePlaylist() {
        String selectedName = playlistList.getSelectedValue();

        if (selectedName == null) {
            showError("Спочатку виберіть плейлист.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Ви дійсно хочете видалити плейлист «"
                        + selectedName + "»?",
                "Підтвердження видалення",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        boolean deleted =
                playlistRepository.deletePlaylist(selectedName);

        if (deleted) {
            loadPlaylists();
            playlistTrackModel.clear();

            JOptionPane.showMessageDialog(
                    this,
                    "Плейлист успішно видалено!"
            );

        } else {
            showError("Не вдалося видалити плейлист.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Помилка",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void showPlaylistTracks(String name) {
        Playlist playlist = playlistRepository.findByName(name);

        if (playlist == null) {
            showError("Не вдалося завантажити плейлист.");
            return;
        }

        playlistTrackModel.clear();

        PlaylistIterator iterator =
                new PlaylistIterator(playlist);

        while (iterator.hasNext()) {
            Track track = iterator.next();
            playlistTrackModel.addElement(track);
        }
    }
}
