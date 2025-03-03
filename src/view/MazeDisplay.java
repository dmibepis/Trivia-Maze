package view;

import javax.swing.JFrame;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import model.IMaze;
import model.Maze;

public class MazeDisplay extends JFrame implements PropertyChangeListener {

    private JPanel myExternalMainPanel;

    private TimerElapse myTimerPanel;

    private static final IMaze MAZE_BOARD = Maze.getInstance();

    public MazeDisplay() {
        super();
        setUpAndLayoutComponents();
        addPropertyChangeListeners();
        setupFrame();
    }

    private void setUpAndLayoutComponents() {
        // adds the various view components to this frame.
        myExternalMainPanel = new JPanel(new BorderLayout());

        JPanel mazePanel = new MazeBoardDisplay(MAZE_BOARD);
        myExternalMainPanel.add(mazePanel, BorderLayout.WEST);

        /*JPanel triviaPanel = new MazeTriviaDisplay(MAZE_BOARD);
        myExternalMainPanel.add(triviaPanel, BorderLayout.EAST);*/

        JPanel featuresPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        myTimerPanel = new TimerElapse(MAZE_BOARD);
        featuresPanel.add(myTimerPanel);
        myExternalMainPanel.add(featuresPanel, BorderLayout.SOUTH);

        JMenuBar myFileTab = new MazeMenu(MAZE_BOARD);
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

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {

    }
}
