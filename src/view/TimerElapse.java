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

import static model.PropertyChangeController.TIMER_ADVANCED;
import static model.PropertyChangeController.NEW_GAME;

/**
 *  Panel to show the amount of Time Elapsed.
 *
 * @author Dylon Bernal
 * @version 0.2
 */
public class TimerElapse extends JPanel implements PropertyChangeListener {

    private static final Border BORDER = BorderFactory.createLineBorder(Color.CYAN);

    private static final String BORDER_TITLE = "Elapsed Time";

    private static final int TITLE_JUSTIFICATION = TitledBorder.CENTER;

    private static final int TITLE_POSITION = TitledBorder.ABOVE_TOP;

    private static final int FONT_SIZE_TITLE = 16;

    private static final String FONT_NAME = "Copperplate Gothic Bold";

    private static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, FONT_SIZE_TITLE);

    private static final int FONT_SIZE_TIMER_LABEL = 16;

    private static final int WIDTH = 215;

    private static final int HEIGHT = 150;

    private static final int WIDTH_OF_PADDED_PANEL = 40;

    private static final int HEIGHT_OF_PADDED_PANEL = 40;

    private static final int MILLIS_PER_SEC = 1000;

    private static final int SEC_PER_MIN = 60;

    private static final char SEPARATOR = ':';

    private static final DecimalFormat MILLISECOND
            = new DecimalFormat("000 ms");

    private static final DecimalFormat SECOND
            = new DecimalFormat("00 sec");

    private static final DecimalFormat MINUTE
            = new DecimalFormat("00 min");

    private static final int DELAY = 1;

    private final JPanel myContainTimer = new JPanel();

    private final Timer myTimer = new Timer(DELAY, null);

    private JLabel myTimerLabel;

    private final IMaze myMaze;

    public TimerElapse(final IMaze theMaze) {
        super(new BorderLayout());
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));

        myMaze = theMaze;
        makeBorder();
        setupComponents();
        layoutComponents();

    }

    private void setupComponents() {
        myTimerLabel = new JLabel("0");
        myTimerLabel.setForeground(Color.WHITE);
        myTimerLabel.setFont(new Font(FONT_NAME, Font.BOLD, FONT_SIZE_TIMER_LABEL));
        myContainTimer.setBackground(Color.BLACK);
        myTimer.addActionListener(theEvent -> myMaze.advanceTime());
    }

    private void layoutComponents() {
        myContainTimer.add(myTimerLabel);
        JPanel myPaddingPanel = new JPanel();
        myPaddingPanel.setPreferredSize(
                new Dimension(WIDTH_OF_PADDED_PANEL, HEIGHT_OF_PADDED_PANEL));
        myPaddingPanel.setBackground(Color.BLACK);
        add(myPaddingPanel, BorderLayout.NORTH);
        add(myContainTimer, BorderLayout.CENTER);
    }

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

    private void handleTimerLabel(final long theTimeInMS) {
        final int msInOneMinute = 60000;

        myTimerLabel.setText(MINUTE.format(theTimeInMS / msInOneMinute)
                + SEPARATOR + SECOND.format((theTimeInMS / MILLIS_PER_SEC) % SEC_PER_MIN)
                + SEPARATOR + MILLISECOND.format(theTimeInMS % MILLIS_PER_SEC));
    }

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
