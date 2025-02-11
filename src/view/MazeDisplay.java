package view;

import javax.swing.*;
import java.awt.*;
import model.IMaze;
import model.Maze;

public class MazeDisplay extends JFrame {
    protected Timer timer;
    protected Dimension myDimension;
    private JFrame myFrame;

    private static final IMaze MAZE_BOARD = Maze.getInstance();

    public MazeDisplay() {
        super();
        myDimension = new Dimension(900, 600);
        //this.timer = new
        setupFrame();
    }

    private void setupFrame() {

        myFrame = new JFrame("Trivia Maze");

        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myFrame.setPreferredSize(myDimension);
        myFrame.setLayout(new BorderLayout());
        myFrame.setResizable(false);

        JPanel externalMainPanel = new JPanel(new BorderLayout());

        JPanel placeholderPanel = new MazeBoardDisplay(MAZE_BOARD);
        externalMainPanel.add(placeholderPanel, BorderLayout.WEST);

        JPanel placeholderPanel2 = new JPanel();
        placeholderPanel2.setPreferredSize(new Dimension(300, 600));
        placeholderPanel2.setBackground(Color.BLACK);
        externalMainPanel.add(placeholderPanel2, BorderLayout.EAST);

        MAZE_BOARD.resetGame();

        myFrame.add(externalMainPanel);

        myFrame.pack();
        myFrame.setLocationRelativeTo(null);
        myFrame.setVisible(true);
    }

}
