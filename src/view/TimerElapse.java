package view;

import model.IMaze;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.text.DecimalFormat;
import java.util.Objects;

import static model.PropertyChangeController.TIMER_ADVANCED;
import static model.PropertyChangeController.NEW_GAME;

/**
 *  Panel to show the amount of Time Elapsed.
 *
 * @author Dylon Bernal
 * @version 0.2
 */
public class TimerElapse extends JPanel implements PropertyChangeListener {

    /** Creates a line border with a color. */
    private static final Border BORDER = BorderFactory.createLineBorder(Color.CYAN);

    /** Title of the border. */
    private static final String BORDER_TITLE = "Elapsed Time";

    /** Indent of the border title. */
    private static final int TITLE_JUSTIFICATION = TitledBorder.CENTER;

    /** Position of the border title. */
    private static final int TITLE_POSITION = TitledBorder.ABOVE_TOP;

    /** Font size of the border title */
    private static final int FONT_SIZE_TITLE = 16;

    /** A type of font. */
    private static final String FONT_NAME = "Copperplate Gothic Bold";

    /** Font of the border title. */
    private static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, FONT_SIZE_TITLE);

    /** Size of font used for myTimerLabel. */
    private static final int FONT_SIZE_TIMER_LABEL = 16;

    /** Width of this panel. */
    private static final int WIDTH = 215;

    /** Height of the panel. */
    private static final int HEIGHT = 150;

    /** Width of myPaddingPanel in layoutComponents(). */
    private static final int WIDTH_OF_PADDED_PANEL = 40;

    /** Height of myPaddingPanel in layoutComponents(). */
    private static final int HEIGHT_OF_PADDED_PANEL = 40;

    /** The number of milliseconds in one second. */
    private static final int MILLIS_PER_SEC = 1000;

    /** The number of seconds in one minute. */
    private static final int SEC_PER_MIN = 60;

    /** Used to create separation between different time units
     *  when they are being displayed. */
    private static final char SEPARATOR = ':';

    /** Three digit format for milliseconds. */
    private static final DecimalFormat MILLISECOND
            = new DecimalFormat("000 ms");

    /** Two digit format for seconds. */
    private static final DecimalFormat SECOND
            = new DecimalFormat("00 sec");

    /** Two digit format for minutes. */
    private static final DecimalFormat MINUTE
            = new DecimalFormat("00 min");

    /** Delay of once every millisecond action listeners
     *  will be called.*/
    private static final int DELAY = 1;

    /** Used to contain myTimerLabel so it's location can be
     *  adjusted with a padding panel above it push the timer
     *  label down. */
    private final JPanel myContainTimer = new JPanel();

    /** The timer for this JPanel. */
    private final Timer myTimer = new Timer(DELAY, null);

    /** Holds the label to display the amount of time elapsed. */
    private JLabel myTimerLabel;

    /** Holds the singleton reference of Maze.java in model. */
    private final IMaze myMaze;

    public TimerElapse(final IMaze theMaze) {
        super(new BorderLayout());
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));

        myMaze = Objects.requireNonNull(theMaze,
                "reference to IMaze singleton should not be null.");
        makeBorder();
        setupComponents();
        layoutComponents();

    }

    /** Sets up the components like myTimerLabel
     *  before adding them to this JPanel. */
    private void setupComponents() {
        myTimerLabel = new JLabel("0");
        myTimerLabel.setForeground(Color.WHITE);
        myTimerLabel.setFont(new Font(FONT_NAME, Font.BOLD, FONT_SIZE_TIMER_LABEL));
        myContainTimer.setBackground(Color.BLACK);
        myTimer.addActionListener(theEvent -> myMaze.advanceTime());
    }

    /** Adds myTimerLabel and padding for it to this
     *  JPanel. */
    private void layoutComponents() {
        myContainTimer.add(myTimerLabel);
        JPanel myPaddingPanel = new JPanel();
        myPaddingPanel.setPreferredSize(
                new Dimension(WIDTH_OF_PADDED_PANEL, HEIGHT_OF_PADDED_PANEL));
        myPaddingPanel.setBackground(Color.BLACK);
        add(myPaddingPanel, BorderLayout.NORTH);
        add(myContainTimer, BorderLayout.CENTER);
    }

    /** Makes the border that myTimerLabel will be in. */
    private void makeBorder() {
        final TitledBorder title = BorderFactory.createTitledBorder(
                BORDER,
                BORDER_TITLE,
                TITLE_JUSTIFICATION,
                TITLE_POSITION,
                TITLE_FONT,
                Color.WHITE);
        setBorder(title);
    }

    /**
     * Handles the updates to myTimerLabel when the
     * timer has advanced.
     *
     * @param theTimeInMS the updated time in milliseconds.
     */
    private void handleTimerLabel(final long theTimeInMS) {
        final int msInOneMinute = 60000;

        myTimerLabel.setText(MINUTE.format(theTimeInMS / msInOneMinute)
                + SEPARATOR + SECOND.format((theTimeInMS / MILLIS_PER_SEC) % SEC_PER_MIN)
                + SEPARATOR + MILLISECOND.format(theTimeInMS % MILLIS_PER_SEC));
    }

    /**
     *  Listens for property changes relevant to updating myTimerLabel
     *  properly. For instance when a new game starts.
     *
     * @param theEvent A PropertyChangeEvent object describing the event source
     *          and the property that has changed.
     */
    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        switch (theEvent.getPropertyName()) {
            case NEW_GAME:
                myTimer.start();
                break;
            case TIMER_ADVANCED:
                handleTimerLabel((long) theEvent.getNewValue());
                break;
        }
    }
}
