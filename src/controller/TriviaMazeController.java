package controller;

import Logging.LoggerManager;
import model.QueryQA;
import model.ITriviaQuestion;
import model.TriviaQuestionFactory;
import view.MazeDisplay;

public class TriviaMazeController {
    public static void main(final String[] theArgs) {
        javax.swing.SwingUtilities.invokeLater(MazeDisplay::new);
    }
}
