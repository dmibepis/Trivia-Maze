package view;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;

import model.IMaze;
import model.Maze;

/**
 *  The MazeDisplay class represents the main graphical user interface for the maze game.
 *  It uses JFrame incorporating various components to display and interact with the maze.
 *  It extends JFrame and implements PropertyChangeListener.
 *
 * @author Eric Ryu, David Miller, Dylon Bernal
 * @version 0.1
 */
public class MazeDisplay extends JFrame implements PropertyChangeListener {

    /** Singleton instance of the Maze model. */
    private static final IMaze MAZE_BOARD = Maze.getInstance();
    /** Width of the main display window. */
    private static final int WIDTH = 600;
    /** Height of the main display window. */
    private static final int HEIGHT = 600;

    /** CardLayout used for switching between different view panels. */
    private final CardLayout myShuffle = new CardLayout();
    /** Layered pane to stack multiple panels */
    private final JLayeredPane myLayeredPanel = new JLayeredPane();

    /** Main external panel that holds all major view components. */
    private JPanel myExternalMainPanel;
    /** Timer panel to display elapsed time. */
    private TimerElapse myTimerPanel;
    /** Button to start a new game. */
    private JButton myNewGameButton, myLoadGameButton;
    /** Buttons for selecting one of the three save/load slots. */
    private JButton myLoad1, myLoad2, myLoad3;
    /** Window for selecting game type. */
    private JFrame mySelectionWindow, myLoadWindow;
    /** Panel that holds card-layout panels for trivia and skill-check sections. */
    private JPanel myTriskiPanel;

    /**
     * Constructs a MazeDisplay instance.
     * Registers property change listeners and initiates the game type selection.
     */
    public MazeDisplay() {
        super();
        addPropertyChangeListeners();
        chooseGameType();
    }

    /**
     * Sets up and lays out all components of the main game display.
     * This includes the maze board, background, timer, score display, and menu bar.
     */
    private void setUpAndLayoutComponents() {
        myTriskiPanel = new JPanel(myShuffle);
        // adds the various view components to this frame.
        myExternalMainPanel = new JPanel(new BorderLayout());

        JPanel mazePanel = new MazeBoardDisplay(MAZE_BOARD);
        JPanel mazeBackgroundPanel = new MazeBoardDisplayBackground(MAZE_BOARD);
        mazePanel.setBounds(0 , 0, WIDTH, HEIGHT);
        mazePanel.setOpaque(false);
        mazeBackgroundPanel.setBounds(0 , 0, WIDTH, HEIGHT);
        myLayeredPanel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        myLayeredPanel.add(mazeBackgroundPanel, JLayeredPane.DEFAULT_LAYER);
        myLayeredPanel.add(mazePanel, JLayeredPane.PALETTE_LAYER);
        myExternalMainPanel.add(myLayeredPanel, BorderLayout.WEST);

        //card panel movement
        JPanel barPanel = new BarLineSkillCheck(MAZE_BOARD);
        JPanel triviaPanel = new MazeTriviaDisplay(MAZE_BOARD);
        myTriskiPanel.add(barPanel, "Bar");
        myTriskiPanel.add(triviaPanel, "Trivia");
        myShuffle.show(myTriskiPanel, "Trivia");
        myExternalMainPanel.add(myTriskiPanel, BorderLayout.EAST);
        JPanel featuresPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        myTimerPanel = new TimerElapse(MAZE_BOARD);
        featuresPanel.add(myTimerPanel);
        ScoreDisplay scoreDisplay = new ScoreDisplay();
        featuresPanel.add(scoreDisplay);
        myExternalMainPanel.add(featuresPanel, BorderLayout.SOUTH);
        JMenuBar myFileTab = new MazeMenu(MAZE_BOARD);
        setJMenuBar(myFileTab);
        MAZE_BOARD.getScoreManager().addPropertyChangeListener(scoreDisplay);
    }

    /**
     * Registers this MazeDisplay instance as a PropertyChangeListener.
     */
    private void addPropertyChangeListeners() {
        MAZE_BOARD.addPropertyChangeListener(myTimerPanel);
        MAZE_BOARD.addPropertyChangeListener(this);
    }

    /**
     * Handles property change events from the Maze model and updates the display accordingly.
     *
     * @param theEvent the property change event
     */
    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if ("TRIVIA_FEEDBACK".equals(theEvent.getPropertyName())) {
            boolean correct = (boolean) theEvent.getNewValue();
            if (!correct) {
                myShuffle.show(myTriskiPanel, "Bar");
            }
        }

        if ("SKILLFIN".equals(theEvent.getPropertyName())) {
            myShuffle.show(myTriskiPanel, "Trivia");
        }
    }

    /**
     * Configures and displays the main game frame.
     */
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

    /**
     * Presents a selection window for choosing the game type (New Game or Load Game).
     */
    private void chooseGameType() {
        mySelectionWindow = new JFrame();
        mySelectionWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        final LauncherActionListener lAL = new LauncherActionListener();
        final JPanel displayPanel = new JPanel();

        displayPanel.add(new JLabel("Select Type of Game to Start:"));
        myNewGameButton = new JButton("New Game");
        myNewGameButton.addActionListener(lAL);
        myLoadGameButton = new JButton("Load Game");
        myLoadGameButton.addActionListener(lAL);

        mySelectionWindow.add(displayPanel, BorderLayout.NORTH);
        mySelectionWindow.add(myNewGameButton, BorderLayout.CENTER);
        mySelectionWindow.add(myLoadGameButton, BorderLayout.EAST);

        mySelectionWindow.setResizable(false);
        mySelectionWindow.pack();

        mySelectionWindow.setVisible(true);
        mySelectionWindow.setLocationRelativeTo(null);
    }

    /**
     * Displays the load file selection window.
     */
    private void selectLoadWindow() {
        myLoadWindow = new JFrame();
        myLoadWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        final LauncherActionListener lAL = new LauncherActionListener();
        final JPanel displayPanel = new JPanel();

        displayPanel.add(new JLabel("Select Load File:"));
        myLoad1 = new JButton("Load 1");
        myLoad1.addActionListener(lAL);
        myLoad2 = new JButton("Load 2");
        myLoad2.addActionListener(lAL);
        myLoad3 = new JButton("Load 3");
        myLoad3.addActionListener(lAL);

        myLoadWindow.add(displayPanel, BorderLayout.NORTH);
        myLoadWindow.add(myLoad1, BorderLayout.WEST);
        myLoadWindow.add(myLoad2, BorderLayout.CENTER);
        myLoadWindow.add(myLoad3, BorderLayout.EAST);

        myLoadWindow.setResizable(false);
        myLoadWindow.pack();

        myLoadWindow.setVisible(true);
        myLoadWindow.setLocationRelativeTo(null);
    }

    /**
     * An ActionListener for the game selection and load buttons.
     */
    private final class LauncherActionListener implements ActionListener {

        /**
         * Responds to either loading or starting a new game.
         *
         * @param theEvent the action event triggered by the menu item selection.
         */
        @Override
        public void actionPerformed(final ActionEvent theEvent) {

            if (theEvent.getSource() == myNewGameButton) {
                mySelectionWindow.dispose();
                JOptionPane.showMessageDialog(null, """
                        You are a lost space bean!
                        Make your way through the trivia maze to
                        reach the Red Star! Home of all space beans.""",
                        "Lore",
                        JOptionPane.PLAIN_MESSAGE);
                setUpAndLayoutComponents();
                setupFrame();
            }
            if (theEvent.getSource() == myLoadGameButton) {
                mySelectionWindow.dispose();
                selectLoadWindow();
            }

            if (theEvent.getSource() == myLoad1 ||
                    theEvent.getSource() == myLoad2 ||
                    theEvent.getSource() == myLoad3) {
                String nameFile;
                if (theEvent.getSource() == myLoad1) {
                    nameFile = "Save_1";
                } else if (theEvent.getSource() == myLoad2) {
                    nameFile = "Save_2";
                } else {
                    nameFile = "Save_3";
                }
                myLoadWindow.dispose();
                setUpAndLayoutComponents();
                setupFrame();
                try {
                    MAZE_BOARD.loadGame(nameFile);
                } catch (IOException | ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
            addPropertyChangeListeners();
            MAZE_BOARD.resetGame();
        }
    }
}
