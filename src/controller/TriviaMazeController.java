package controller;

import view.MazeDisplay;
/**
 * TriviaMazeController serves as the entry point for the Trivia Maze game.
 * It initializes the GUI in the Swing event dispatch thread.
 *
 * @author Dylon Bernal
 */
public class TriviaMazeController {
    /**
     * The main method that launches the Trivia Maze game.
     *
     * @param theArgs command line arguments
     */
    public static void main(final String[] theArgs) {
        javax.swing.SwingUtilities.invokeLater(MazeDisplay::new);
    }
}
