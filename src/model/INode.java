package model;

import java.io.Serializable;
import java.util.List;

public interface INode extends Serializable {
    /**
     * Gets the current position on the board of called on node.
     *
     * @return the x and y coordinates in that order.
     */
    int[] curPos();

//    /**
//     * Gets the question for the selected node.
//     *
//     * @return the question of the selected node in String form.
//     */
//    String getQuestion();
//
//    /**
//     * Remakes the node with a new question.
//     *
//     * @param theQuestion give a question.
//     * @return new node with a different question.
//     */
//    Node redoQuestion(String theQuestion);

    /**
     * Signifies the exit to the maze if true, otherwise false.
     *
     * @return the exit of the maze.
     */
    boolean validExit();

    Node moreLink(int[] theCoords);

    Node lessLink(int[] theCoords);

    List<int[]> introLinks();

    /**
     * Remakes the node with the exit given.
     *
     * @return new node with a given exit.
     */
    Node designateExit();

    Node traversed();

    /**
     * Signifies if the node has been used by the player.
     *
     * @return true if the user has answered the question or has attempted, false otherwise.
     */
    boolean hasTraversed();

    /**
     * The amount of tries a node has gone through.
     *
     * @return the number of tries a node has gone through.
     */
    int problemAttempts();

    Node restarting();

    /**
     *  Gets this nodes trivia question.
     *
     * @return the trivia question for this node.
     */
    ITriviaQuestion getTriviaQuestion();

    Node inserting(Node theInsertion);
}
