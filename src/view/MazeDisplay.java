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

public class MazeDisplay extends JFrame implements PropertyChangeListener {

    private static final int WIDTH = 600;

    private static final int HEIGHT = 600;

    private JPanel myExternalMainPanel;

    private TimerElapse myTimerPanel;

    private JButton myNewGameButton, myLoadGameButton;

    private JButton myLoad1, myLoad2, myLoad3;

    private JFrame mySelectionWindow, myLoadWindow;

    private JPanel myTriskiPanel;

    private CardLayout myShuffle = new CardLayout();

    private JLayeredPane myLayeredPanel = new JLayeredPane();

    private static final IMaze MAZE_BOARD = Maze.getInstance();

    public MazeDisplay() {
        super();
        addPropertyChangeListeners();
        chooseGameType();
    }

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

    private void addPropertyChangeListeners() {
        MAZE_BOARD.addPropertyChangeListener(myTimerPanel);
        MAZE_BOARD.addPropertyChangeListener(this);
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
}
