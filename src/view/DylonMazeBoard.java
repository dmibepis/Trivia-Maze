package view;

import javax.swing.*;
import java.awt.*;

// proof of concept create a circular buttons in this panel.
public class DylonMazeBoard extends JPanel {
    private JButton myCircleButton;

    private JButton myCircleButton2;

    public DylonMazeBoard() {
        super(null);
        setPreferredSize(new Dimension(100, 100));
        setBackground(Color.WHITE);
        setUpComponents();
        layoutComponents();
    }

    private void setUpComponents() {
        myCircleButton = createCircularButton();
        myCircleButton2 = new JButton("hello");
    }

    private JButton createCircularButton() {
        return new JButton("Click me!") {
            @Override
            public void paintComponent(final Graphics theGraphics) {
                if (getModel().isArmed()) {
                    theGraphics.setColor(Color.YELLOW);
                } else {
                    theGraphics.setColor(getBackground());
                }
                theGraphics.fillOval(0, 0, getWidth(), getHeight());
                super.paintComponent(theGraphics);
            }

            @Override
            public void paintBorder(final Graphics theGraphics) {
                theGraphics.setColor(getForeground());
                theGraphics.drawOval(0, 0, getWidth(), getHeight());
            }

            @Override
            public boolean contains(final int x, final int y) {
                final int radius = getWidth() / 2;
                return Math.pow(x - radius, 2) + Math.pow(y - radius, 2) <= Math.pow(radius, 2);
            }
        };
    }

    private void layoutComponents() {
        myCircleButton.setBounds(0, 0, 90, 90);
        //myCircleButton.setPreferredSize(new Dimension(80, 80));
        myCircleButton.setBackground(Color.RED);
        myCircleButton.setForeground(Color.CYAN);
        myCircleButton.setContentAreaFilled(false);
        myCircleButton.setFocusPainted(false);
        myCircleButton.setBorderPainted(false);
        add(myCircleButton);

        /*myCircleButton2.setBounds(0, 0, 80, 80);
        myCircleButton2.setBorderPainted(true);
        add(myCircleButton2);*/
    }

    /*public void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D g2d = (Graphics2D) theGraphics;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        final Shape circle = new Ellipse2D.Double(150.0, 100.0, 7.0, 7.0);
        g2d.setPaint(Color.BLUE);
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(circle);
    }*/
}
