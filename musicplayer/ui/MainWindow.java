package musicplayer.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

import musicplayer.MusicPlayerFacade;
import musicplayer.db.TrackRepository;
import musicplayer.models.Track;
import musicplayer.strategy.*;
import musicplayer.visitors.TrackAnalyzer;
import musicplayer.visitors.TrackInfoVisitor;

public class MainWindow extends JFrame {

    private final DefaultListModel<Track> trackModel =
            new DefaultListModel<>();

    private final JList<Track> trackList =
            new JList<>(trackModel);

    private final JLabel status =
            new JLabel("Оберіть композицію");

    private final JSlider volume =
            new JSlider(0, 100, 50);

    private final JComboBox<String> sortSelector =
            new JComboBox<>(new String[]{
                    "За назвою",
                    "За виконавцем",
                    "За тривалістю"
            });

    private final TrackRepository repository =
            new TrackRepository();

    private final MusicPlayerFacade player =
            new MusicPlayerFacade();

    private final TrackSorter trackSorter =
            new TrackSorter();

    private List<Track> tracks = new ArrayList<>();

    public MainWindow() {
        setTitle("Музичний програвач");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        trackList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        trackList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Track selectedTrack = trackList.getSelectedValue();

                    if (selectedTrack != null) {
                        TrackAnalyzer analyzer = new TrackAnalyzer();
                        TrackInfoVisitor visitor = new TrackInfoVisitor();

                        analyzer.accept(selectedTrack, visitor);

                        JOptionPane.showMessageDialog(
                                MainWindow.this,
                                visitor.getResult(),
                                "Інформація про композицію",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            }
        });

        // Кнопки керування
        JButton refreshButton =
                new JButton("Оновити бібліотеку");

        JButton playButton =
                new JButton("Відтворити");

        JButton pauseButton =
                new JButton("Пауза");

        JButton resumeButton =
                new JButton("Продовжити");

        JButton shuffleButton =
                new JButton("Перемішати");

        JButton playlistsButton =
                new JButton("Плейлисти");

        JButton equalizerButton =
                new JButton("Еквалайзер");

        // Меню керування станом програвача
        JMenuBar menuBar = new JMenuBar();

        JMenu stateMenu = new JMenu("Стан програвача");

        JMenuItem saveStateItem =
                new JMenuItem("Зберегти стан");

        JMenuItem restoreStateItem =
                new JMenuItem("Відновити стан");

        stateMenu.add(saveStateItem);
        stateMenu.add(restoreStateItem);

        menuBar.add(stateMenu);

        setJMenuBar(menuBar);

        // Верхня панель
        JPanel topPanel = new JPanel(new FlowLayout());

        topPanel.add(refreshButton);
        topPanel.add(playlistsButton);
        topPanel.add(equalizerButton);
        topPanel.add(new JLabel("Сортувати:"));
        topPanel.add(sortSelector);

        // Панель кнопок
        JPanel controlsPanel = new JPanel(new FlowLayout());

        controlsPanel.add(playButton);
        controlsPanel.add(pauseButton);
        controlsPanel.add(resumeButton);
        controlsPanel.add(shuffleButton);

        // Панель гучності
        JPanel volumePanel = new JPanel(new FlowLayout());

        volumePanel.add(new JLabel("Гучність:"));
        volumePanel.add(volume);

        // Нижня панель
        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.add(volumePanel, BorderLayout.NORTH);
        bottomPanel.add(controlsPanel, BorderLayout.CENTER);
        bottomPanel.add(status, BorderLayout.SOUTH);

        // Розміщення компонентів
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(trackList), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Обробники кнопок
        refreshButton.addActionListener(
                e -> loadTracks()
        );

        sortSelector.addActionListener(
                e -> applySorting()
        );

        playButton.addActionListener(
                e -> playSelectedTrack()
        );

        shuffleButton.addActionListener(e -> {
            if (tracks.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Музична бібліотека порожня."
                );
                return;
            }

            player.playPlaylist(tracks, true);

            status.setText("Перемішане відтворення всієї музичної бібліотеки");
        });

        pauseButton.addActionListener(e -> {
            player.pause();
            status.setText("Відтворення призупинено");
        });

        resumeButton.addActionListener(e -> {
            if (player.getPlayer().isPaused()) {
                player.resume();

                status.setText(
                        "Продовжено: "
                                + player.getPlayer().getCurrentTrack().getTitle()
                );
            } else {
                status.setText("Спочатку призупиніть відтворення");
            }
        });

        // Збереження поточного стану програвача
        saveStateItem.addActionListener(e -> {
            player.saveState();
            status.setText("Стан програвача збережено");
        });

        // Відновлення попереднього стану програвача
        restoreStateItem.addActionListener(e -> {
            boolean restored = player.restoreState();

            if (restored) {
                volume.setValue(player.getPlayer().getVolume());

                if (player.getPlayer().getCurrentTrack() != null) {
                    status.setText(
                            "Відновлено: "
                                    + player.getPlayer().getCurrentTrack().getTitle()
                    );
                } else {
                    status.setText("Стан програвача відновлено");
                }
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Немає збережених станів програвача."
                );
            }
        });

        volume.addChangeListener(e ->
                player.setVolume(volume.getValue())
        );

        playlistsButton.addActionListener(e ->
                new PlaylistWindow(player).setVisible(true)
        );

        equalizerButton.addActionListener(e ->
                new EqualizerWindow(player).setVisible(true)
        );

        // Завантаження композицій під час запуску
        loadTracks();
    }

    // Завантаження композицій із бази даних
    @SuppressWarnings("UseSpecificCatch")
    private void loadTracks() {
        trackModel.clear();

        try {
            tracks = repository.findAll();

            applySorting();

            status.setText(
                    "Завантажено композицій: " + tracks.size()
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Не вдалося завантажити композиції: "
                            + e.getMessage(),
                    "Помилка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Застосування вибраної стратегії сортування
    private void applySorting() {

        String selected =
                (String) sortSelector.getSelectedItem();

        if (selected == null) {
            return;
        }

        switch (selected) {
            case "За назвою":
                trackSorter.setStrategy(new SortByTitle());
                break;

            case "За виконавцем":
                trackSorter.setStrategy(new SortByArtist());
                break;

            case "За тривалістю":
                trackSorter.setStrategy(new SortByDuration());
                break;

            default:
                return;
        }

        List<Track> sortedTracks =
                trackSorter.sortTracks(tracks);

        trackModel.clear();

        for (Track track : sortedTracks) {
            trackModel.addElement(track);
        }
        }

        // Відтворення вибраної композиції
        private void playSelectedTrack() {
        Track track = trackList.getSelectedValue();

        if (track == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Спочатку виберіть композицію."
                );
                return;
        }

        // Формуємо чергу з вибраної композиції
        // та всіх наступних композицій у списку
        java.util.List<Track> queue = new java.util.ArrayList<>();

        int selectedIndex = trackList.getSelectedIndex();

        for (int i = selectedIndex; i < trackModel.getSize(); i++) {
                queue.add(trackModel.getElementAt(i));
        }

        // Запускаємо чергу без перемішування
        player.playPlaylist(queue, false);

        status.setText(
                "Вибрано: " + track.getTitle()
                        + " — " + track.getArtist()
        );
        }

    
}
