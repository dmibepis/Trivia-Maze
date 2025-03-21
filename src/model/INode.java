package model;

import java.io.Serializable;
import java.util.List;

/**
 * INode represents a node (or room) in the Trivia Maze.
 * It defines the behaviors for managing connections between nodes,
 * tracking traversal state, and storing the trivia question associated with a node.
 *
 * @author David Miller, Dylon Bernal, Eric Ryu
 * @version 0.1
 */
public interface INode extends Serializable {
    /**
     * Gets the current position on the board of called on node.
     *
     * @return the x and y coordinates in that order.
     */
    int[] curPos();

    /**
     * Adds a linkage, used to start building connections between nodes.
     *
     * @param theCoords adds a connection to the list.
     * @return the same node with a new list item added.
     */
    Node moreLink(int[] theCoords);

    /**
     * Use this to break/remove a link from a node.
     *
     * @param theCoords the direction to remove from the list.
     * @return the same node with coordinate removed from the list.
     */
    Node lessLink(int[] theCoords);

    /**
     * Used to access possible directions.
     *
     * @return the possible ways the node inputted can go.
     */
    List<int[]> introLinks();

    /**
     * Remakes the node with the exit given.
     *
     * @return new node with a given exit.
     */
    Node designateExit();

    /**
     * Marks the node traversed.
     *
     * @return changed value of traversal to true
     */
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

    /**
     * Clears the nodes and remakes connections.
     *
     * @return new node with new information.
     */
    Node restarting();

    /**
     *  Gets this nodes trivia question.
     *
     * @return the trivia question for this node.
     */
    ITriviaQuestion getTriviaQuestion();

    /**
     * Used for loading nodes from saves.
     *
     * @param theInsertion the node from other maze to load.
     * @return new node that contains information from a loaded maze node.
     */
    Node inserting(Node theInsertion);
}
