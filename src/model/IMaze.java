package model;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public interface IMaze extends PropertyChangeController, Serializable {

    void resetGame();

    List<int[]> connectionsWith(int[] theLocate);

    void saveGame(String theName) throws IOException, ClassNotFoundException;

    void loadGame(String theName) throws IOException, ClassNotFoundException;

    int[] getExit();

    long getTime();

    Node[][] getBoard();

    Queue<ITriviaQuestion> getQuestions();

    ArrayList<int[]> getTrav();

    int getDimension();

    int[] getCurrentRoom();

    List<int[]> getMyDisconnected();

    boolean linkExists(int[] theNode1, int[] theNode2);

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
