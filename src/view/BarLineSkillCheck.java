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

public class BarLineSkillCheck extends JPanel implements PropertyChangeListener {
    private static final Dimension DIMENSION = new Dimension(300,600);

    private final IMaze mySingleton;

    private final double myBarSize;

    private final double myMaxY;

    private final double myMinY;

    private JFrame myStartWindow;

    private JButton myBeginButton;

    private double myVelocity;

    private double myPosY;

    private boolean myKey;

    private boolean myOnceFlag;

    private int lives;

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

    private void settingUpComponent() {
        setBackground(Color.WHITE);
        setPreferredSize(DIMENSION);
    }

    private void notifyListener() {
        mySingleton.addPropertyChangeListener(this);
    }

    private void keyboardDetector() {
        final KeyAdapter keyboard = new localPanelKeyboard();
        this.addKeyListener(keyboard);
        this.setFocusable(true);
        this.requestFocusInWindow();
    }

    private void beginAni() {
        myOnceFlag = true;
        lives = 3;
        myPosY = 75.0;
        myVelocity = 5;
        notifyListener();
        keyboardDetector();
    }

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

    private boolean valid(){
        double center = DIMENSION.height / 2.0;
        double tolerance = 10.0;
        double top = myPosY;
        double bottom = myPosY + myBarSize;
        return (top <= center + tolerance) && (bottom >= center - tolerance);
    }

    private void drawBar(Graphics2D theBar) {
        final Shape rectangle = new Rectangle2D.Double(131.25, 75.0, 37.5, 450.0);

        theBar.setColor(Color.BLACK);
        theBar.fill(rectangle);
        theBar.draw(rectangle);
    }

    private void drawMovingBar(Graphics2D theMBar) {
        final Shape rectangle = new Rectangle2D.Double(112.5, myPosY, 75.0, myBarSize);

        theMBar.setColor(Color.LIGHT_GRAY);
        theMBar.fill(rectangle);
        theMBar.draw(rectangle);
    }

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
