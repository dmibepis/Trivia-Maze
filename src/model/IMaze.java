package model;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public interface IMaze extends PropertyChangeController, Serializable {

    void resetGame();

    List<int[]> connectionsWith(int[] theLocate);

    void saveGame(String theName) throws IOException, ClassNotFoundException;

    void loadGame(String theName) throws IOException, ClassNotFoundException;

    int[] getExit();

    ArrayList<int[]> getTrav();

    int getDimension();
    void moveToNode(int[] theDestination);

    void accessableNode(int[] theDestination);

    /**
     *  Advances the time in the Maze.
     */
    void advanceTime();

    /** processes the answer given by player from the view. */
    void processTriviaAnswer(String userAnswer);

    /** Gets the current nodes trivia question. */
    ITriviaQuestion getCurrentTriviaQuestion();
}
