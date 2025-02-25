package controller;

import model.IMaze;
import model.Maze;
import view.*;

import javax.swing.JFrame;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.FlowLayout;

public final class TriviaMazeController extends JFrame implements TriviaMazeControls {

    private static final TriviaMazeController myController;

    private static IMaze MAZE_BOARD;

    private JPanel myExternalMainPanel;

    private TimerElapse myTimerPanel;

    static {
        MAZE_BOARD = Maze.getInstance();
        myController = new TriviaMazeController();
    }

    public TriviaMazeController() {
        super();
        setUpAndLayoutComponents();
        addPropertyChangeListeners();
    }

    public static void main(final String[] theArgs) {
        EventQueue.invokeLater(myController::setupFrame);
    }

    private void setUpAndLayoutComponents() {
        // adds the various view components to this frame.
        myExternalMainPanel = new JPanel(new BorderLayout());

        JPanel mazePanel = new MazeBoardDisplay(MAZE_BOARD);
        myExternalMainPanel.add(mazePanel, BorderLayout.WEST);

        JPanel triviaPanel = new MazeTriviaDisplay(MAZE_BOARD);
        myExternalMainPanel.add(triviaPanel, BorderLayout.EAST);

        JPanel featuresPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        myTimerPanel = new TimerElapse(MAZE_BOARD);
        featuresPanel.add(myTimerPanel);
        myExternalMainPanel.add(featuresPanel, BorderLayout.SOUTH);

        JMenuBar myFileTab = new MazeMenu(MAZE_BOARD, myController);
        setJMenuBar(myFileTab);
    }

    private void addPropertyChangeListeners() {
        MAZE_BOARD.addPropertyChangeListener(myTimerPanel);
    }

    private void setupFrame() {
        //main frame used here.
        setTitle("Trivia Maze");
        add(myExternalMainPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private static void performSave() {

    }

    private static void performLoad() {

    }

    @Override
    public void save(final String theFileName) {

    }

    @Override
    public void load(final String theFileName) {

    }
}
