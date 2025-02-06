package view;

import javax.swing.*;
import java.awt.*;

public class MazeDisplay extends JFrame {
    protected Timer timer;
    protected Dimension dimension;

    public MazeDisplay() {
        super("Trivia Maze");
        this.dimension = new Dimension(600, 600);
        //this.timer = new
        setupFrame();
    }

    private void setupFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(dimension);
        setLayout(new BorderLayout());
        JPanel placeholderPanel = new JPanel();
        placeholderPanel.setBackground(Color.LIGHT_GRAY);
        add(placeholderPanel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

}
