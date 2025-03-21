package model;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public interface IMaze extends PropertyChangeController, Serializable {

    /**
     * Used for clearing the board and makes a new one.
     */
    void resetGame();

    /**
     * Used for cheats, refer to button status via view.
     */
    void toggle();

    /**
     * Used to bring connections up from node to be found.
     *
     * @param theLocate the node to find nodes for.
     * @return a list of possible nodes.
     */
    List<int[]> connectionsWith(int[] theLocate);

    /**
     * Saves current state of the board.
     *
     * @param theName this is what to name the file.
     * @throws IOException when invalid
     * @throws ClassNotFoundException when wrong class is serialized
     */
    void saveGame(String theName) throws IOException, ClassNotFoundException;

    /**
     * Loads state of the board that was saved.
     *
     * @param theName this is the file to call.
     * @throws IOException when invalid
     * @throws ClassNotFoundException when wrong class is deserialized
     */
    void loadGame(String theName) throws IOException, ClassNotFoundException;

    /**
     * Brings up exit from nodes.
     *
     * @return the exit coordinates
     */
    int[] getExit();

    /**
     * Calls upon the time.
     *
     * @return the time in raw form.
     */
    long getTime();

    /**
     * Grabs the whole board.
     *
     * @return the board of nodes and their connections.
     */
    Node[][] getBoard();

    /**
     * Lists the traversed nodes.
     *
     * @return a list of nodes that have been traversed.
     */
    ArrayList<int[]> getTrav();

    /**
     * Finds the dimension of the board.
     *
     * @return the board dimensions.
     */
    int getDimension();

    /**
     * Finds the room the user resides in, usually selected.
     *
     * @return gets user position in primitive array.
     */
    int[] getCurrentRoom();

    /**
     * Finds all the no longer possible routes, saved here instead of the nodes.
     *
     * @return list of failed connections.
     */
    List<int[]> getMyDisconnected();

    /**
     * Checks the validity between the two nodes. Nodes do not have connections to themselves.
     *
     * @param theNode1 first node
     * @param theNode2 second node
     * @return true is they have a connection, false otherwise
     */
    boolean linkExists(int[] theNode1, int[] theNode2);

    /**
     * Changes the users position.
     *
     * @param theDestination the position to move to.
     */
    void moveToNode(int[] theDestination);

    /**
     * Evaluate the node for traversable.
     *
     * @param theDestination the node to go to.
     * @return
     */
    boolean accessableNode(int[] theDestination);

    /**
     *  Advances the time in the Maze.
     */
    void advanceTime();

    /**
     * When the skillcheck is ran, determines if the result should move the player or lock the path.
     *
     * @param theResult the status of if they passed the skill check.
     */
    void skillcheck(boolean theResult);

    /** processes the answer given by player from the view. */
    void processTriviaAnswer(String userAnswer);

    /** Gets the current nodes trivia question. */
    ITriviaQuestion getCurrentTriviaQuestion();

    ScoreManager getScoreManager();
}
