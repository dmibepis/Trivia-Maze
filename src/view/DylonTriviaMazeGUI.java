package view;

import javax.swing.*;
import java.awt.*;

// proof of concept to make circle buttons appear in maze section.
public final class DylonTriviaMazeGUI extends JPanel {
    private DylonMazeBoard myMazeBoard;

    public DylonTriviaMazeGUI() {
        super(new BorderLayout());
        setUpComponents();
        layoutComponents();
    }

    private void setUpComponents() {
        myMazeBoard = new DylonMazeBoard();
    }

    private void layoutComponents() {
        add(myMazeBoard, BorderLayout.CENTER);
    }


    public static void setUpFrame() {
        final DylonTriviaMazeGUI mainPanel = new DylonTriviaMazeGUI();
        final JFrame window = new JFrame();

        mainPanel.setOpaque(true);
        window.setContentPane(mainPanel);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setPreferredSize(new Dimension(700, 700));
        window.setLocation((1920 / 2) - 200, (1080 / 2) - 300);
        window.pack();
        window.setVisible(true);
        window.setResizable(false);
    }
}
