package view;

import model.IMaze;

import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D.Float;
import java.awt.geom.GeneralPath;
import java.awt.geom.Rectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Random;

import static java.awt.event.KeyEvent.VK_SPACE;
import static model.PropertyChangeController.TIMER_ADVANCED;

/**
 * BarLineSkillCheck is a JPanel that implements a skill check mini-game for the Trivia Maze.
 * In this mini-game, a moving bar bounces vertically between boundaries.
 * The player must press SPACE when the moving bar aligns with an arrow,
 * representing a successful skill check.
 *
 * @author David Miller, Dylon Bernal, Eric Ryu
 * @version 0.1
 */
public class BarLineSkillCheck extends JPanel implements PropertyChangeListener {
    /** The preferred dimension of the skill check panel. */
    private static final Dimension DIMENSION = new Dimension(300,600);
    /** Reference to the Maze model used by the game. */
    private final IMaze mySingleton;
    /** Size of the moving bar in the skill check. */
    private final double myBarSize;
    /** Maximum y-coordinate boundary for the moving bar. */
    private final double myMaxY;
    /** Minimum y-coordinate boundary for the moving bar. */
    private final double myMinY;
    /** Window displayed when the skill check fails. */
    private JFrame myStartWindow;
    /** Button used to begin the skill check animation. */
    private JButton myBeginButton;
    /** Current velocity of the moving bar. */
    private double myVelocity;
    /** Current vertical position (y-coordinate) of the moving bar. */
    private double myPosY;
    /** Boolean indicating whether the skill check key press is valid. */
    private boolean myKey;
    /** Boolean to ensure the skill check occurs only once per round. */
    private boolean myOnceFlag;
    /** Number of lives remaining for the skill check. */
    private int lives;

    /**
     * Constructs a BarLineSkillCheck panel, initializes the game parameters,
     * registers for property changes from the Maze model, and sets up the UI.
     *
     * @param theSingleton the Maze model instance.
     */
    public BarLineSkillCheck(IMaze theSingleton) {
        super();
        lives = 3;
        myPosY = 75.0;
        myBarSize = 20.0;
        myMaxY = 525;
        myMinY = 75;
        myVelocity = 5;
        mySingleton = theSingleton;
        settingUpComponent();
        notifyListener();
    }

    /**
     * Configures the panel's background color and preferred size.
     */
    private void settingUpComponent() {
        setBackground(Color.WHITE);
        setPreferredSize(DIMENSION);
    }

    /**
     * Registers this panel as a PropertyChangeListener for the Maze model.
     */
    private void notifyListener() {
        mySingleton.addPropertyChangeListener(this);
    }

    /**
     * Handles property change events.
     *
     * @param evt the property change event.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals(TIMER_ADVANCED) && myKey) {
            move();
            repaint();
        }
        if ("TRIVIA_FEEDBACK".equals(evt.getPropertyName())) {
            boolean correct = (boolean) evt.getNewValue();
            if (!correct) {
                startWorking();
            }
        }
    }

    /**
     * Attaches a KeyListener to detect keyboard input.
     */
    private void keyboardDetector() {
        final KeyAdapter keyboard = new localPanelKeyboard();
        this.addKeyListener(keyboard);
        this.setFocusable(true);
        this.requestFocusInWindow();
    }

    /**
     * Begins the skill check animation.
     * Resets lives, position, and velocity, then registers keyboard input.
     */
    private void beginAni() {
        myOnceFlag = true;
        lives = 3;
        myPosY = 75.0;
        myVelocity = 5;
        notifyListener();
        keyboardDetector();
    }

    /**
     * Reverses the moving bar's direction (bounce effect) and decrements lives.
     * Also randomizes the new velocity within a given range.
     */
    private void bounce() {
        myVelocity *= -1;
        lives--;
        Random spall = new Random();
        if (myVelocity > 0) {
            myVelocity = spall.nextDouble(5, 7.0);
        } else {
            myVelocity = spall.nextDouble(-7.0, -5);
        }
    }

    /**
     * Moves the bar vertically based on its current velocity.
     * Bounces the bar off the boundaries and triggers a skill check failure if lives reach zero.
     */
    private void move() {
        if (myVelocity + myPosY + myBarSize > myMaxY || myVelocity + myPosY < myMinY) {
            if (myVelocity + myPosY + myBarSize > myMaxY) {
                myPosY = myMaxY - myBarSize;
            } else {
                myPosY = myMinY;
            }
            bounce();
        }
        if (lives == 0) {
            if (myOnceFlag) {
                mySingleton.skillcheck(false);
            }
            myKey = false;
        }

        myPosY += myVelocity;
    }

    /**
     * Determines if the moving bar is aligned with the arrow within a certain tolerance.
     *
     * @return true if the bar is within the acceptable range of the arrow's center.
     */
    private boolean valid(){
        double center = DIMENSION.height / 2.0;
        double tolerance = 10.0;
        double top = myPosY;
        double bottom = myPosY + myBarSize;
        return (top <= center + tolerance) && (bottom >= center - tolerance);
    }

    /**
     * Draws the stationary bar (the guide) on the panel.
     *
     * @param theBar the Graphics2D object used for drawing.
     */
    private void drawBar(Graphics2D theBar) {
        final Shape rectangle = new Rectangle2D.Double(131.25, 75.0, 37.5, 450.0);

        theBar.setColor(Color.BLACK);
        theBar.fill(rectangle);
        theBar.draw(rectangle);
    }

    /**
     * Draws the moving bar that the player must align with the arrow.
     *
     * @param theMBar the Graphics2D object used for drawing.
     */
    private void drawMovingBar(Graphics2D theMBar) {
        final Shape rectangle = new Rectangle2D.Double(112.5, myPosY, 75.0, myBarSize);
        theMBar.setColor(Color.LIGHT_GRAY);
        theMBar.fill(rectangle);
        theMBar.draw(rectangle);
    }

    /**
     * Draws the arrow on the panel that the moving bar must align with.
     * The arrow is drawn in green if the bar is aligned; otherwise, it is red.
     *
     * @param theArr the Graphics2D object used for drawing.
     */
    private void drawArrow(Graphics2D theArr) {
        final GeneralPath arrow = new GeneralPath(GeneralPath.WIND_EVEN_ODD, 6);
        double[] x2 = new double[]{162.5, 175, 200, 187.5, 200, 175, 162.5};
        double[] y2 = new double[]{300, 312.5, 312.5, 300, 287.5, 287.5, 300};

        arrow.moveTo(x2[0], y2[0]);
        for (int i = 1; i < x2.length; i++) {
            arrow.lineTo(x2[i], y2[i]);
        }
        if (myPosY <= y2[0] && myPosY + myBarSize >= y2[0]) {
            theArr.setColor(Color.GREEN);
        } else {
            theArr.setColor(Color.RED);
        }
        theArr.fill(arrow);
        theArr.draw(arrow);
    }

    /**
     * Displays the start window when the skill check is failed.
     * Provides instructions and a button to begin the skill check animation again.
     */
    private void startWorking() {
        if (myStartWindow != null) {
            myStartWindow.setVisible(true);
            return;
        }
        myStartWindow = new JFrame();
        myStartWindow.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        final LauncherActionListener lAL = new LauncherActionListener();
        final JPanel displayPanel = new JPanel();

        displayPanel.add(new JLabel("The answer was wrong! Save it!"));

        myBeginButton = new JButton("Begin");
        myBeginButton.addActionListener(lAL);

        final JPanel insidePanel = new JPanel(new BorderLayout());

        insidePanel.add(myBeginButton, BorderLayout.CENTER);

        final JPanel instructionPanel = new JPanel();

        instructionPanel.add(new JLabel("Press SPACE when the moving bar lines up with the arrow."));

        myStartWindow.add(displayPanel, BorderLayout.NORTH);
        myStartWindow.add(instructionPanel, BorderLayout.CENTER);
        myStartWindow.add(insidePanel, BorderLayout.SOUTH);

        myStartWindow.setResizable(false);
        myStartWindow.pack();

        myStartWindow.setVisible(true);
        myStartWindow.setLocationRelativeTo(null);
    }

    /**
     * Overrides the paintComponent method to draw the entire skill check UI,
     * including the stationary bar, moving bar, and arrow.
     *
     * @param theGraphics the Graphics object used for rendering.
     */
    @Override
    public void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D graphThis = (Graphics2D) theGraphics;
        graphThis.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        drawBar(graphThis);

        drawMovingBar(graphThis);

        drawArrow(graphThis);
    }

    /**
     * A KeyAdapter that listens for key presses.
     * When the SPACE key is pressed, if the moving bar is aligned with the arrow and
     * the skill check has not yet been executed, a skill check is triggered.
     */
    private class localPanelKeyboard extends KeyAdapter {
        @Override
        public void keyPressed(final KeyEvent theEvent) {
            final int key = theEvent.getKeyCode();
            //32 is space on the java table
            // refer to https://stackoverflow.com/questions/15313469/java-keyboard-keycodes-list
            if (key == KeyEvent.VK_SPACE) {
                if (valid() && myOnceFlag) {
                    mySingleton.skillcheck(true);
                    myOnceFlag = false;
                    repaint();
                }
            }
        }

    }

    /**
     * LauncherActionListener handles actions from the start window.
     * When the Begin button is pressed, it hides the start window,
     * begins the skill check animation, and enables key detection.
     */
    private final class LauncherActionListener implements ActionListener {
        /**
         * Responds to either loading or starting a new game.
         *
         * @param theEvent the action event triggered by the menu item selection.
         */
        @Override
        public void actionPerformed(final ActionEvent theEvent) {
            if (theEvent.getSource() == myBeginButton) {
                myStartWindow.setVisible(false);
                beginAni();
                myKey = true;
            }
        }
    }
}
