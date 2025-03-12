package view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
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

    private final JLabel myScoreLabel = new JLabel("0");
    private final JPanel myContainScore = new JPanel();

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
        myContainScore.setBackground(Color.BLACK);
    }

    private void layoutComponents() {
        myContainScore.add(myScoreLabel);
        JPanel myPaddingPanel = new JPanel();
        myPaddingPanel.setPreferredSize(new Dimension(WIDTH_OF_PADDED_PANEL, HEIGHT_OF_PADDED_PANEL));
        myPaddingPanel.setBackground(Color.BLACK);
        add(myPaddingPanel, BorderLayout.NORTH);
        add(myContainScore, BorderLayout.CENTER);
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
            int score = (int) evt.getNewValue();
            myScoreLabel.setText(String.valueOf(score));

        }
    }
}
