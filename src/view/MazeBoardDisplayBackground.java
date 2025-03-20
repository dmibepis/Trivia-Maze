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

    /** The background image displayed for this JPanel. */
    private static final ImageIcon BACKGROUND_IMAGE
            = new ImageIcon("resources\\background_images\\space_background_2.jpg");

    /** A Jedi (star wars character) to be paired with another Jedi
     * image used in up/down movement. */
    private static final ImageIcon ANAKIN_SKYWALKER
            = new ImageIcon("resources\\star_wars_images\\anakin_skywalker.jpg");

    /** A Jedi (star wars character) to be paired with another Jedi
     * image used in up/down movement. */
    private static final ImageIcon OBI_WAN_KENOBI
            = new ImageIcon("resources\\star_wars_images\\obi_wan.jpg");

    /** A Sith (star wars character) to be paired with another Sith
     * image used in up/down movement. */
    private static final ImageIcon PALPATINE
            = new ImageIcon("resources\\star_wars_images\\palpatine.jpg");

    /** A Sith (star wars character) to be paired with another Sith
     * image used in up/down movement. */
    private static final ImageIcon KYLO_REN
            = new ImageIcon("resources\\star_wars_images\\kylo_ren.jpg");

    /** Holds the list of characters where Jedi and Sith
     *  images are paired together. */
    private static final ImageIcon[] LIST_OF_CHARACTERS
            = {ANAKIN_SKYWALKER, OBI_WAN_KENOBI, PALPATINE, KYLO_REN};

    /** Used for generating random integers for shifting the character
     *  images, and making random decision on which chases to draw. */
    private static final Random RANDOM = new Random();

    /** The maximum randomly generated number for character image shifts.
     *  when being drawn again. */
    private static final int MAX_BOUND_FOR_RANDOM_SHIFT = 471;

    /** Offsets the drawn character images to be a certain amount
     *  away from the edge of this JPanel. */
    private static final int OFFSET_IMAGES_FROM_BOARD_EDGE_BY = 20;

    /** The lowest point a Jedi character image can reach. */
    private static final int LOW_Y_BOUND_FOR_JEDI_CHASE_SITH = -40;

    /** Standard width of a character image. */
    private static final int DEFAULT_IMAGE_WIDTH = 40;

    /** Standard height of a character image. */
    private static final int DEFAULT_IMAGE_HEIGHT = 40;

    /** The x point the first images in each pair will be drawn
     *  at. */
    private static final int DEFAULT_X_FOR_CHASE_ON_Y_1 = 20;

    /** The x point the second images in each pair will be drawn
     *  at. */
    private static final int DEFAULT_X_FOR_CHASE_ON_Y_2 = 70;

    /** The standard y point the paired jedi images will be
     *  drawn at when being chased by sith. */
    private static final int DEFAULT_CHASED_JEDI_Y = -40;

    /** The standard y point the paired sith images will be
     *  drawn at when chasing the jedi. */
    private static final int DEFAULT_SITH_CHASING_Y = -200;

    /** The standard y point the paired jedi images will be
     *  drawn at when chasing the sith. */
    private static final int DEFAULT_JEDI_CHASING_Y = 760;

    /** The standard y point the paired sith images will be
     *  drawn at when chased by jedi. */
    private static final int DEFAULT_CHASED_SITH_Y =  600;

    /** A random shift that will draw the paired sith/jedi
     *  images at some x point that's added on to the standard
     *  position they started at. */
    private int myRandomShift = RANDOM.nextInt(MAX_BOUND_FOR_RANDOM_SHIFT)
            + OFFSET_IMAGES_FROM_BOARD_EDGE_BY;

    /** Initially holds the starting y position of
     *  chased jedi */
    private int myChasedJediY = DEFAULT_CHASED_JEDI_Y;

    /** Initially holds the starting y position of
     *  sith chasing. */
    private int mySithChasingY = DEFAULT_SITH_CHASING_Y;

    /** Initially holds the starting y position of
     *  jedi chasing. */
    private int myJediChasingY = DEFAULT_JEDI_CHASING_Y;

    /** Initially holds the starting y position of
     *  chased sith. */
    private int myChasedSithY = DEFAULT_CHASED_SITH_Y;

    /** Indicates whether a chase has finished. */
    private boolean myChaseFinished;

    /** Used to pick what chase to choose based on
     *  a randomly generated number. */
    private int myChase = -1;

    public MazeBoardDisplayBackground(final IMaze theMaze) {
        theMaze.addPropertyChangeListener(this);
        setPreferredSize(new Dimension(600, 600));
        setBackground(Color.BLACK);
    }

    /**
     *  draws the background and the repeatedly updating
     *  chase for the moving character images.
     *
     * @param theGraphics the <code>Graphics</code> object to protect
     *                    and draw with.
     */
    @Override
    public void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D graphics2D = (Graphics2D) theGraphics;
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackgroundImage(graphics2D);

        drawChase(graphics2D);
    }


    /**
     *  This JPanel listens for appropriate events such as
     *  the advanced time so that the moving character images
     *  can keep updating.
     *
     * @param theEvent A PropertyChangeEvent object describing the event source
     *          and the property that has changed.
     */
    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (NEW_GAME.equals(theEvent.getPropertyName())) {
            repaint();
        } else if (TIMER_ADVANCED.equals(theEvent.getPropertyName())) {
            repaint();
        }
    }

    /**
     *  Draws the background image of this JPanel.
     *
     * @param theGraphics to draw the background image.
     */
    private void drawBackgroundImage(final Graphics2D theGraphics) {
        theGraphics.drawImage(BACKGROUND_IMAGE.getImage(), 0, 0, getWidth(), getHeight(), this);
    }

    /**
     *  Draws the chases. Different chases are picked randomly,
     *  and once one is picked that chase will be drawn until it
     *  finishes then, a chase will be randomly be picked again.
     *
     * @param theGraphics to draw a chase.
     */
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

    /**
     *  Draws the pair of jedi being chased by a pair of sith.
     *
     * @param theGraphics to draw the jedi chasing the sith.
     */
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

    /**
     *  Draws the pair of sith being chased by a pair of jedi.
     *
     * @param theGraphics to draw the sith chasing jedi.
     */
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

    /**
     *  This performs the actual drawing of
     *  the character images for the chase.
     *
     * @param theGraphics to draw the image.
     * @param theImage the image to draw.
     * @param theSwitch to make sure each pair of sith and jedi
     *                  drawn are in pairs alternate properly,
     *                  so that each pair is respectively
     *                  spaced on the x-axis and both pairs
     *                  have the appropriate starting y points
     *                  based on the chase being drawn.
     * @param theYChase1 the y point for the pairs of images
     *                   in the first chase. Where the first
     *                   pair start on this y point.
     * @param theYChase2 the y point for the pairs of images
     *                   in the second chase. Where the second
     *                   pair start on this y point.
     */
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
