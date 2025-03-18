package view;

import model.IMaze;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Random;

import static model.PropertyChangeController.NEW_GAME;
import static model.PropertyChangeController.TIMER_ADVANCED;


/**
 *  Is used for the default layer for the background
 *  of the MazeBoardDisplay. This displays a background
 *  image that also has other images on top moving up/down
 *  randomly.
 *
 * @author Dylon Bernal
 * @version 0.1
 */
public class MazeBoardDisplayBackground extends JPanel implements PropertyChangeListener {

    private static final ImageIcon BACKGROUND_IMAGE
            = new ImageIcon("resources\\background_images\\space_background_2.jpg");


    private static final ImageIcon ANAKIN_SKYWALKER
            = new ImageIcon("resources\\star_wars_images\\anakin_skywalker.jpg");

    private static final ImageIcon OBI_WAN_KENOBI
            = new ImageIcon("resources\\star_wars_images\\obi_wan.jpg");

    private static final ImageIcon PALPATINE
            = new ImageIcon("resources\\star_wars_images\\palpatine.jpg");

    private static final ImageIcon KYLO_REN
            = new ImageIcon("resources\\star_wars_images\\kylo_ren.jpg");

    private static final ImageIcon[] LIST_OF_CHARACTERS
            = {ANAKIN_SKYWALKER, OBI_WAN_KENOBI, PALPATINE, KYLO_REN};

    private static final Random RANDOM = new Random();

    private static final int MAX_BOUND_FOR_RANDOM_SHIFT = 471;

    private static final int OFFSET_IMAGES_FROM_BOARD_EDGE_BY = 20;

    private static final int LOW_Y_BOUND_FOR_JEDI_CHASE_SITH = -40;

    private static final int DEFAULT_IMAGE_WIDTH = 40;

    private static final int DEFAULT_IMAGE_HEIGHT = 40;

    private static final int DEFAULT_X_FOR_CHASE_ON_Y_1 = 20;

    private static final int DEFAULT_X_FOR_CHASE_ON_Y_2 = 70;

    private static final int DEFAULT_CHASED_JEDI_Y = -40;

    private static final int DEFAULT_SITH_CHASING_Y = -200;

    private static final int DEFAULT_JEDI_CHASING_Y = 760;

    private static final int DEFAULT_CHASED_SITH_Y =  600;

    private int myRandomShift = RANDOM.nextInt(MAX_BOUND_FOR_RANDOM_SHIFT)
            + OFFSET_IMAGES_FROM_BOARD_EDGE_BY;

    private int myChasedJediY = DEFAULT_CHASED_JEDI_Y;

    private int mySithChasingY = DEFAULT_SITH_CHASING_Y;

    private int myJediChasingY = DEFAULT_JEDI_CHASING_Y;

    private int myChasedSithY = DEFAULT_CHASED_SITH_Y;

    private boolean myChaseFinished;

    private int myChase = -1;

    public MazeBoardDisplayBackground(final IMaze theMaze) {
        theMaze.addPropertyChangeListener(this);
        setPreferredSize(new Dimension(600, 600));
        setBackground(Color.BLACK);
    }

    @Override
    public void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D graphics2D = (Graphics2D) theGraphics;
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackgroundImage(graphics2D);

        drawChase(graphics2D);
    }


    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (NEW_GAME.equals(theEvent.getPropertyName())) {
            repaint();
        } else if (TIMER_ADVANCED.equals(theEvent.getPropertyName())) {
            repaint();
        }
    }

    private void drawBackgroundImage(final Graphics2D theGraphics) {
        theGraphics.drawImage(BACKGROUND_IMAGE.getImage(), 0, 0, getWidth(), getHeight(), this);
    }

    private void drawChase(final Graphics2D theGraphics) {
        if (!myChaseFinished) {
            final int numberOfChases = 2;
            myChase = RANDOM.nextInt(numberOfChases);
            myRandomShift = RANDOM.nextInt(MAX_BOUND_FOR_RANDOM_SHIFT)
                    + OFFSET_IMAGES_FROM_BOARD_EDGE_BY;
            myChaseFinished = true;
        }

        switch (myChase) {
            case 0:
                drawSithChasingJedi(theGraphics);
                break;
            case 1:
                drawJediChasingSith(theGraphics);
                break;
        }
    }

    private void drawJediChasingSith(final Graphics2D theGraphics) {
        int count = 0;
        if (myJediChasingY == LOW_Y_BOUND_FOR_JEDI_CHASE_SITH) {
            myJediChasingY = DEFAULT_JEDI_CHASING_Y;
            myChasedSithY = DEFAULT_CHASED_SITH_Y;
            myChaseFinished = false;
        }

        for (final ImageIcon theImageIcon : LIST_OF_CHARACTERS) {
            drawCharacterImages(theGraphics, theImageIcon.getImage(), count, myJediChasingY, myChasedSithY);
            count++;
        }

        myJediChasingY--;
        myChasedSithY--;
    }

    private void drawSithChasingJedi(final Graphics2D theGraphics) {
        int count = 0;
        if (mySithChasingY == getHeight()) {
            myChasedJediY = DEFAULT_CHASED_JEDI_Y;
            mySithChasingY = DEFAULT_SITH_CHASING_Y;
            myChaseFinished = false;
        }

        for (final ImageIcon theImageIcon : LIST_OF_CHARACTERS) {
            drawCharacterImages(theGraphics, theImageIcon.getImage(), count, myChasedJediY, mySithChasingY);
            count++;
        }

        myChasedJediY++;
        mySithChasingY++;
    }

    private void drawCharacterImages(final Graphics2D theGraphics,
                                     final Image theImage,
                                     final int theSwitch,
                                     final int theYChase1,
                                     final int theYChase2) {
        final int modulateBy4 = 4;
        final int modulateBy2 = 2;
        theGraphics.drawImage(theImage,
                theSwitch % modulateBy2 == 0 ? DEFAULT_X_FOR_CHASE_ON_Y_1 + myRandomShift :
                        DEFAULT_X_FOR_CHASE_ON_Y_2 + myRandomShift,
                theSwitch % modulateBy4 < 2 ? theYChase1 : theYChase2,
                DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT, this);
    }
}
