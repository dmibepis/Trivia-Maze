package model;

import java.beans.PropertyChangeEvent;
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

    long getTime();

    Node[][] getBoard();

    List<TriviaQuestion> getQuestions();

    ArrayList<int[]> getTrav();

    int getDimension();

    int[] getCurrentRoom();

    void moveToNode(int[] theDestination);

    void accessableNode(int[] theDestination);

    /**
     *  Advances the time in the Maze.
     */
    void advanceTime();

    void processTriviaAnswer(String userAnswer);
}
