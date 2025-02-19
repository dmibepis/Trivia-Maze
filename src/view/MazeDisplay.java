package view;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import model.IMaze;
import model.Maze;

import static model.PropertyChangeController.NEW_GAME;

public class MazeDisplay extends JFrame implements PropertyChangeListener {

    private static final int DELAY = 1;

    private final Timer myTimer;

    protected Dimension myDimension;

    private JMenuBar myFileTab;

    private JFrame myFrame;

    private JPanel myExternalMainPanel;

    private TimerElapse myTimerPanel;

    private static final IMaze MAZE_BOARD = Maze.getInstance();

    public MazeDisplay() {
        super();
        myDimension = new Dimension(900, 600);
        myTimer = new Timer(DELAY, null);
        setUpComponents();
        setupFrame();
    }

    private void setUpComponents() {
        myExternalMainPanel = new JPanel(new BorderLayout());

        JPanel placeholderPanel = new MazeBoardDisplay(MAZE_BOARD);
        myExternalMainPanel.add(placeholderPanel, BorderLayout.CENTER);

        JPanel placeholderPanel2 = new MazeTriviaDisplay(MAZE_BOARD);
        myExternalMainPanel.add(placeholderPanel2, BorderLayout.EAST);

        JPanel featuresPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        myTimerPanel = new TimerElapse(myTimer);
        featuresPanel.add(myTimerPanel);
        myExternalMainPanel.add(featuresPanel, BorderLayout.SOUTH);

        myFileTab = new MazeMenu(MAZE_BOARD);
    }

    private void setupFrame() {
        myFrame = new JFrame("Trivia Maze");

        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myFrame.setResizable(false);


        JPanel externalMainPanel = new JPanel(new BorderLayout());

        JPanel mazePanel = new MazeBoardDisplay(MAZE_BOARD);
        externalMainPanel.add(mazePanel, BorderLayout.WEST);

        JPanel triviaPanel = new MazeTriviaDisplay(MAZE_BOARD);
        externalMainPanel.add(triviaPanel, BorderLayout.EAST);

        myFrame.setJMenuBar(myFileTab);

        MAZE_BOARD.addPropertyChangeListener(myTimerPanel);
        MAZE_BOARD.addPropertyChangeListener(this);

        MAZE_BOARD.resetGame();
        myFrame.add(myExternalMainPanel);
        myFrame.pack();
        myFrame.setLocationRelativeTo(null);
        myFrame.setVisible(true);
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (NEW_GAME.equals(theEvent.getPropertyName())) {
            myTimer.start();
        }
    }
}
