package view;

import model.IMaze;

import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static model.PropertyChangeController.*;

public class MazeBoardDisplay extends JPanel implements PropertyChangeListener {

    private static final Dimension DIMENSION = new Dimension(600,600);

    private static final ImageIcon DEATH_STAR
            = new ImageIcon("resources\\star_wars_images\\death_star.png");

    private static final ImageIcon NIAN_BEAN
            = new ImageIcon("resources\\star_wars_images\\nian_bean.gif");

    private static final double DEATH_STAR_INNER_CIRCLE_X = 85.0;

    private static final double DEATH_STAR_INNER_CIRCLE_Y = 45.0;

    private final IMaze mySingleton;

    private JFrame myGameOverWindow;

    private JButton myNewGameButton, myExitGameButton;

    private boolean mouseIn;

    private boolean movable;

    private int[] myLivePos = new int[2];

    private final List<int[]> myTraNodes = new ArrayList<>();

    private final List<int[]> myDisCons = new ArrayList<>();

    final int mySlots;
    final int mySpacingX;
    final int mySpacingY;
    final double myImageOffsetX;
    final double myImageOffsetY;
    final double myRadiusRatio;
    final double myIconRatio;




    public MazeBoardDisplay(IMaze theSingleton) {
        super();
        mySingleton = theSingleton;
        mySingleton.getScoreManager().addPropertyChangeListener(this);
        notifyListener();
        settingUpComponent();
        mouseDetector();
        myTraNodes.addAll(mySingleton.getTrav());


        mySlots = mySingleton.getDimension()*2 + 1;
        mySpacingX = DIMENSION.width / mySlots;
        mySpacingY = DIMENSION.height / mySlots;
        myImageOffsetX = DEATH_STAR_INNER_CIRCLE_X/DEATH_STAR.getIconWidth();
        myImageOffsetY = DEATH_STAR_INNER_CIRCLE_Y/DEATH_STAR.getIconHeight();
        myRadiusRatio = 27.5/102.5;
        myIconRatio = .75;
    }

    private void settingUpComponent() {
        setBackground(Color.LIGHT_GRAY);
        setPreferredSize(DIMENSION);
    }

    private void notifyListener() {
        mySingleton.addPropertyChangeListener(this);
    }

    private void mouseDetector() {
        final MouseInputAdapter mouse = new localPanelMouse();
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private void drawNodes(Graphics2D the2D) {
        int[] exitNode = mySingleton.getExit();
        int[] curPos = mySingleton.getCurrentRoom();
        for (int i = 1; i < mySlots; i += 2) {
            for (int j = 1; j < mySlots; j += 2) {
                //use the calculations from these when adjusting nodes since it was calculated by Y offset.
                the2D.drawImage(DEATH_STAR.getImage(),
                        mySpacingX * j,
                        mySpacingY * i - (mySpacingY/2),
                        mySpacingX, mySpacingY, this);
                final Shape elipse = new Ellipse2D.Double(((mySpacingX * j) + (myImageOffsetX * (double) mySpacingX)),
                        ((mySpacingY * i) - ((double) mySpacingY /2) + (myImageOffsetY * (double) mySpacingY)),
                        mySpacingX * myRadiusRatio - 2,
                        mySpacingY * myRadiusRatio - 2);
                the2D.setColor(Color.BLUE);

                //colors the exit node differently.
                if (exitNode[0] == j/2 && exitNode[1] == i/2) {
                    the2D.setColor(Color.RED);
                }

                //colors the traversed nodes differently.
                for (int[] within : myTraNodes) {
                    if (within[0] == j/2 && within[1] == i/2) {
                        the2D.setColor(Color.GREEN);
                    }
                }


                //colors the current node hovered over and if it can be traversed.
                if (mouseIn && j/2 == myLivePos[0] && i/2 == myLivePos[1]) {
                    if (movable) {
                        the2D.setColor(Color.YELLOW);
                    } else {
                        the2D.setColor(Color.RED);
                    }
                }

                //colors the current node differently.
                if (curPos != null) {
                    if (curPos[0] == j/2 && curPos[1] == i/2) {
                        the2D.drawImage(NIAN_BEAN.getImage(),
                                mySpacingX * j + (int) ((mySpacingX * myIconRatio)/5),
                                mySpacingY * i - (mySpacingY/2) + (int) ((mySpacingX * myIconRatio)/5),
                                (int) (mySpacingX * myIconRatio),
                                (int) (mySpacingY * myIconRatio), this);
                    }
                }

                the2D.fill(elipse);
                the2D.draw(elipse);
            }
        }
    }

    private void drawLinks(Graphics2D theLinkage) {
        for (int i = 1; i < mySlots; i += 2) {
            for (int j = 1; j < mySlots; j += 2) {
                //checks the maze for connections with current node to use.
                final ArrayList<int[]> nodesToConnect =
                        (ArrayList<int[]>) mySingleton.connectionsWith(new int[]{j/2, i/2});

                for (int[] within : nodesToConnect) {
                    final Shape line = new Line2D.Double(
                            mySpacingX * j + (double) mySpacingX /2, mySpacingY * i,
                            mySpacingX * (within[0] * 2 + 1)+ (double) mySpacingX /2, mySpacingY * (within[1] * 2 + 1));
                    theLinkage.setColor(Color.BLUE);
                    if (mySingleton.linkExists(new int[]{j/2, i/2}, new int[]{within[0], within[1]})) {
                        theLinkage.setColor(Color.GREEN);
                    }
                    theLinkage.fill(line);
                    theLinkage.draw(line);

                }
            }
        }

        for (int[] within : myDisCons) {
            final Shape line = new Line2D.Double(
                    mySpacingX * (within[0] * 2 + 1) + (double) mySpacingX/2, mySpacingY * (within[1] * 2 + 1),
                    mySpacingX * (within[2] * 2 + 1)+ (double) mySpacingX/2, mySpacingY * (within[3] * 2 + 1));
            theLinkage.setColor(Color.RED);
            theLinkage.fill(line);
            theLinkage.draw(line);
        }
    }

    @Override
    public void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D graphThis = (Graphics2D) theGraphics;
        graphThis.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        drawLinks(graphThis);

        drawNodes(graphThis);
    }

    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {
        switch (propertyChangeEvent.getPropertyName()) {
            case VALID_NODE:
                movable = (boolean) propertyChangeEvent.getNewValue();
                repaint();
                break;
            case SELECT_NODE:
                myTraNodes.add((int[]) propertyChangeEvent.getNewValue());
                repaint();
                break;
            case NEW_GAME:
                myTraNodes.clear();
                myDisCons.clear();
                repaint();
                break;
            case LOAD_GAME:
                myTraNodes.clear();
                ArrayList<?> check = (ArrayList<?>) propertyChangeEvent.getOldValue();
                for (int i = 0; i <= check.size() - 1; i++) {
                    final int[] we = (int[]) check.get(i);
                    myTraNodes.add(we);
                }
                myDisCons.clear();
                ArrayList<?> check1 = (ArrayList<?>) propertyChangeEvent.getNewValue();
                for (int i = 0; i <= check1.size() - 1; i++) {
                    final int[] we = (int[]) check1.get(i);
                    myDisCons.add(we);
                }
                repaint();
                break;
            case CUT_CONNECTION:
                myDisCons.add((int[]) propertyChangeEvent.getNewValue());
                repaint();
                break;
            case LOSEWIN:
                //replace this once we get a more robust way of telling the user they lost
                if ((boolean) propertyChangeEvent.getNewValue()) {
                    chooseActionType(true);
                } else if (propertyChangeEvent.getOldValue() != null) {
                    if (((String) propertyChangeEvent.getOldValue()).equals("WIN")) {
                        chooseActionType(false);
                    }
                }
        }
    }
    private void chooseActionType(final boolean theResult) {
        myGameOverWindow = new JFrame();
        myGameOverWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        final LauncherActionListener lAL = new LauncherActionListener();
        final JPanel displayPanel = new JPanel();

        if (theResult) {
            displayPanel.add(new JLabel("You've Lost! Choose an option:"));
        } else {
            displayPanel.add(new JLabel("You've Won! Choose an option:"));
        }
        myNewGameButton = new JButton("New Game");
        myNewGameButton.addActionListener(lAL);
        myExitGameButton = new JButton("Exit Game");
        myExitGameButton.addActionListener(lAL);

        final JPanel insidePanel = new JPanel(new BorderLayout());

        insidePanel.add(myNewGameButton, BorderLayout.WEST);
        insidePanel.add(myExitGameButton, BorderLayout.EAST);

        final JPanel scorePanel = new JPanel(new GridLayout(3, 1));

        scorePanel.add(new JLabel("Your final score was: " + mySingleton.getScoreManager().getScore(), SwingConstants.CENTER));
        scorePanel.add(new JLabel("Max Streak: " + mySingleton.getScoreManager().getMaxStreak(), SwingConstants.CENTER));
        long totalTimeMs = mySingleton.getTime();
        scorePanel.add(new JLabel(String.format("Total Time: %d.%03d s", totalTimeMs / 1000, totalTimeMs % 1000), SwingConstants.CENTER));

        myGameOverWindow.add(displayPanel, BorderLayout.NORTH);
        myGameOverWindow.add(scorePanel, BorderLayout.CENTER);
        myGameOverWindow.add(insidePanel, BorderLayout.SOUTH);

        myGameOverWindow.setResizable(false);
        myGameOverWindow.pack();

        myGameOverWindow.setVisible(true);
        myGameOverWindow.setLocationRelativeTo(null);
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
                myGameOverWindow.dispose();
                mySingleton.resetGame();
            }
            if (theEvent.getSource() == myExitGameButton) {
                myGameOverWindow.dispose();
                System.exit(0);
            }
        }
    }
    private class localPanelMouse extends MouseInputAdapter {

        @Override
        public void mouseClicked(final MouseEvent theEvent) {
            //note the logic for x is different from y
            //x uses the grid position and y uses the mouse coordinates.
            for (int i = 1; i < mySlots; i += 2) {
                for (int j = 1; j < mySlots; j += 2) {
                    if (j == theEvent.getX() / mySpacingX &&
                            mySpacingY * i - (mySpacingY/2) < theEvent.getY() &&
                            mySpacingY * i + (mySpacingY/2) > theEvent.getY()) {
                        mySingleton.moveToNode(new int[]{(theEvent.getX() / mySpacingX)/2,
                                (((theEvent.getY() - (mySpacingY / 2 ) / mySpacingY)
                                        - (mySpacingY/2))/mySpacingY) / 2});
                        break;
                    }
                }
            }
            repaint();
        }

        @Override
        public void mouseMoved(final MouseEvent theEvent) {
            mouseIn = false;
            //note the logic for x is different from y
            //x uses the grid position and y uses the mouse coordinates.
            for (int i = 1; i < mySlots; i += 2) {
                for (int j = 1; j < mySlots; j += 2) {
                    if (j == theEvent.getX() / mySpacingX &&
                            mySpacingY * i - (mySpacingY/2) < theEvent.getY() &&
                            mySpacingY * i + (mySpacingY/2) > theEvent.getY()) {
                        mouseIn = true;
                        myLivePos = new int[]{(theEvent.getX() / mySpacingX)/2,
                                (((theEvent.getY() - (mySpacingY / 2 ) / mySpacingY)
                                        - (mySpacingY/2))/mySpacingY) / 2};
                        mySingleton.accessableNode(myLivePos);
                        break;
                    }
                }
            }
            //note: this might be computationally heavy considering how much the mouse moves.
            if (!mouseIn) {
                repaint();
            }
        }
    }
}