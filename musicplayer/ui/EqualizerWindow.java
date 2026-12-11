package musicplayer.ui;

import java.awt.*;
import javax.swing.*;
import musicplayer.MusicPlayerFacade;

public class EqualizerWindow extends JFrame {

    private final MusicPlayerFacade player;

    private final JSlider bassSlider = new JSlider(-12, 12, 0);
    private final JSlider midSlider = new JSlider(-12, 12, 0);
    private final JSlider trebleSlider = new JSlider(-12, 12, 0);

    public EqualizerWindow(MusicPlayerFacade player) {
        this.player = player;

        setTitle("Еквалайзер");
        setSize(420, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel slidersPanel = new JPanel(new GridLayout(1, 3, 15, 10));
        slidersPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        slidersPanel.add(createBandPanel("Bass", bassSlider));
        slidersPanel.add(createBandPanel("Mid", midSlider));
        slidersPanel.add(createBandPanel("Treble", trebleSlider));

        add(slidersPanel, BorderLayout.CENTER);

        JButton resetButton = new JButton("Скинути");
        resetButton.addActionListener(e -> resetEqualizer());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(resetButton);

        add(bottomPanel, BorderLayout.SOUTH);

        bassSlider.addChangeListener(e -> updateEqualizer());
        midSlider.addChangeListener(e -> updateEqualizer());
        trebleSlider.addChangeListener(e -> updateEqualizer());
    }

    private JPanel createBandPanel(String name, JSlider slider) {
        JPanel panel = new JPanel(new BorderLayout(5, 10));

        JLabel nameLabel = new JLabel(name, SwingConstants.CENTER);
        JLabel valueLabel = new JLabel("0 dB", SwingConstants.CENTER);

        slider.setMajorTickSpacing(6);
        slider.setMinorTickSpacing(1);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setOrientation(JSlider.VERTICAL);

        slider.addChangeListener(e ->
                valueLabel.setText(slider.getValue() + " dB")
        );

        panel.add(nameLabel, BorderLayout.NORTH);
        panel.add(slider, BorderLayout.CENTER);
        panel.add(valueLabel, BorderLayout.SOUTH);

        return panel;
    }

    private void updateEqualizer() {
        player.setEqualizer(
                bassSlider.getValue(),
                midSlider.getValue(),
                trebleSlider.getValue()
        );
    }

    private void resetEqualizer() {
        bassSlider.setValue(0);
        midSlider.setValue(0);
        trebleSlider.setValue(0);
        updateEqualizer();
    }
}
