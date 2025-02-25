package controller;

import view.MazeDisplay;

public class TriviaMazeController {
    public static void main(final String[] theArgs) {
        javax.swing.SwingUtilities.invokeLater(MazeDisplay::new);
    }
}
