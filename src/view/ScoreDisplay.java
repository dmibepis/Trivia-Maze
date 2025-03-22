package view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.OverlayLayout;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * ScoreDisplay is a JPanel that displays the current score for the Trivia Maze game.
 * It listens for SCORE_UPDATE property changes to update the displayed score.
 * When the score increases, it temporarily hides the score and shows a bonus amount.
 *
 * @author Eric Ryu
 * @version 0.1
 */
public class ScoreDisplay extends JPanel implements PropertyChangeListener {
    /** The width of the score display panel. */
    private static final int WIDTH = 215;
    /** The height of the score display panel. */
    private static final int HEIGHT = 150;
    /** The width of the padding panel at the top. */
    private static final int WIDTH_OF_PADDED_PANEL = 40;
    /** The height of the padding panel at the top. */
    private static final int HEIGHT_OF_PADDED_PANEL = 40;

    /** Horizontal justification for the titled border. */
    private static final int TITLE_JUSTIFICATION = TitledBorder.CENTER;
    /** Position of the title relative to the border. */
    private static final int TITLE_POSITION = TitledBorder.ABOVE_TOP;
    /** Font size for the border title. */
    private static final int FONT_SIZE_TITLE = 16;
    /** Font size for the score labels. */
    private static final int FONT_SIZE_SCORE_LABEL = 16;
    /** Title text for the border of the score display. */
    private static final String BORDER_TITLE = "Score";
    /** Font name used for the title and score labels. */
    private static final String FONT_NAME = "Copperplate Gothic Bold";
    /** The font for the border title. */
    private static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, FONT_SIZE_TITLE);

    /** Main score label displaying the current score. */
    private final JLabel myScoreLabel = new JLabel("0", JLabel.CENTER);
    /** Bonus label that displays the score increment when the score increases. */
    private final JLabel bonusLabel = new JLabel("", JLabel.CENTER);
    /** Overlay panel that stacks the bonus label over the main score label. */
    private final JPanel overlayPanel = new JPanel();

    /**
     * Constructs a ScoreDisplay panel with a black background, sets its preferred size,
     * configures its border, and initializes all UI components.
     */
    public ScoreDisplay() {
        super(new BorderLayout());
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        makeBorder();
        setupComponents();
        layoutComponents();
    }

    /**
     * Configures the main score label and bonus label with their font, color, and alignment.
     */
    private void setupComponents() {
        myScoreLabel.setForeground(Color.WHITE);
        myScoreLabel.setFont(new Font(FONT_NAME, Font.BOLD, FONT_SIZE_SCORE_LABEL));
        myScoreLabel.setAlignmentX(0.5f);
        myScoreLabel.setAlignmentY(0.2f);

        bonusLabel.setForeground(Color.GREEN);
        bonusLabel.setFont(new Font(FONT_NAME, Font.BOLD, FONT_SIZE_SCORE_LABEL));
        bonusLabel.setVisible(false);
        bonusLabel.setAlignmentX(0.5f);
        bonusLabel.setAlignmentY(0.2f);

        overlayPanel.setLayout(new OverlayLayout(overlayPanel));
        overlayPanel.setOpaque(false);
    }

    /**
     * Lays out the components in the ScoreDisplay panel.
     * A padding panel is added at the top, and the overlay panel is added to the center.
     */
    private void layoutComponents() {
        overlayPanel.add(bonusLabel);
        overlayPanel.add(myScoreLabel);
        overlayPanel.setPreferredSize(new Dimension(WIDTH, HEIGHT));

        JPanel paddingPanel = new JPanel();
        paddingPanel.setPreferredSize(new Dimension(WIDTH_OF_PADDED_PANEL, HEIGHT_OF_PADDED_PANEL));
        paddingPanel.setBackground(Color.BLACK);

        add(paddingPanel, BorderLayout.NORTH);
        add(overlayPanel, BorderLayout.CENTER);
    }

    /**
     * Creates and sets a titled border for this panel using a cyan line border,
     * with centered text placed above the border.
     */
    private void makeBorder() {
        TitledBorder title = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.CYAN),
                BORDER_TITLE,
                TITLE_JUSTIFICATION,
                TITLE_POSITION,
                TITLE_FONT,
                Color.WHITE);
        setBorder(title);
    }

    /**
     * Responds to SCORE_UPDATE property changes by updating the score display.
     * When the score increases, the score label is hidden and a bonus label is shown
     * for 1 second before reverting.
     *
     * @param evt the property change event containing the new and old score values.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("SCORE_UPDATE".equals(evt.getPropertyName())) {
            int newScore = (int) evt.getNewValue();
            int oldScore = (int) evt.getOldValue();
            myScoreLabel.setText(String.valueOf(newScore));
            int diff = newScore - oldScore;
            if (diff > 0) {
                // Hide the score label and show the bonus label
                myScoreLabel.setVisible(false);
                bonusLabel.setText("+" + diff);
                bonusLabel.setVisible(true);
                // Timer to revert the visibility after 1 second
                Timer timer = new Timer(1000, e -> {
                    bonusLabel.setVisible(false);
                    myScoreLabel.setVisible(true);
                });
                timer.setRepeats(false);
                timer.start();
            }
        }
    }

}
