package view;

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

/**
 *  Panel to show the amount of Time Elapsed.
 *
 * @author Dylon Bernal
 * @version 0.1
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

    private static final int MINUTE_MAX = 1440;

    private static final char SEPARATOR = ':';

    private final JPanel myContainTimer = new JPanel();

    private static final DecimalFormat MILLISECOND
            = new DecimalFormat("000 ms");

    private static final DecimalFormat SECOND
            = new DecimalFormat("00 sec");

    private static final DecimalFormat MINUTE
            = new DecimalFormat("00 min");

    private final Timer myTimer;

    private JLabel myTimerLabel;

    private long myMillisecond = 0;

    private long mySecond = 0;

    private int myMinute = 0;


    public TimerElapse(final Timer theTimer) {
        super(new BorderLayout());
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));

        myTimer = theTimer;
        makeBorder();
        setupComponents();
        layoutComponents();

    }

    private void setupComponents() {
        myTimerLabel = new JLabel("0");
        myTimerLabel.setForeground(Color.WHITE);
        myTimerLabel.setFont(new Font(FONT_NAME, Font.BOLD, FONT_SIZE_TIMER_LABEL));
        myContainTimer.setBackground(Color.BLACK);
        myTimer.addActionListener(theEvent -> handleTimerLabel());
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

    private void handleTimerLabel() {
        myMillisecond =  myMillisecond == MILLIS_PER_SEC ? 1 : ++myMillisecond;

        if (myMillisecond % MILLIS_PER_SEC == 0) {
            mySecond++;
            if (mySecond % SEC_PER_MIN == 0) {
                myMinute++;
            }
        }

        myTimerLabel.setText(MINUTE.format(myMinute % MINUTE_MAX) +
                SEPARATOR + SECOND.format(mySecond % SEC_PER_MIN) +
                SEPARATOR + MILLISECOND.format(myMillisecond % MILLIS_PER_SEC));
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {

    }
}
