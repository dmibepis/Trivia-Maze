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

public class ScoreDisplay extends JPanel implements PropertyChangeListener {

    private static final int WIDTH = 215;
    private static final int HEIGHT = 150;
    private static final int WIDTH_OF_PADDED_PANEL = 40;
    private static final int HEIGHT_OF_PADDED_PANEL = 40;

    private static final String BORDER_TITLE = "Score";
    private static final int TITLE_JUSTIFICATION = TitledBorder.CENTER;
    private static final int TITLE_POSITION = TitledBorder.ABOVE_TOP;
    private static final String FONT_NAME = "Copperplate Gothic Bold";
    private static final int FONT_SIZE_TITLE = 16;
    private static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, FONT_SIZE_TITLE);

    private static final int FONT_SIZE_SCORE_LABEL = 16;

    // Main score label
    private final JLabel myScoreLabel = new JLabel("0", JLabel.CENTER);
    // Bonus label to show the +score
    private final JLabel bonusLabel = new JLabel("", JLabel.CENTER);
    // Overlay panel to stack the bonusLabel over the score label
    private final JPanel overlayPanel = new JPanel();

    public ScoreDisplay() {
        super(new BorderLayout());
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        makeBorder();
        setupComponents();
        layoutComponents();
    }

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
