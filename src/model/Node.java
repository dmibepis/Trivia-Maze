package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Node used within the maze class, holds more information individually to be called on.
 *
 * @author David Miller, Dylon Bernal, Eric Ryu
 */
public class Node implements INode {
    /**
     * Contains the position within the board so other methods can call it more easily.
     */
    private final int[] myCoordinates;

    /**
     * Marks the node as the exit or not, used to evaluate if the player has made it out of the maze.
     */
    private final boolean myExit;

    /**
     * Marks the node true if it is an accessible node.
     */
    private final boolean myTraversed;

    /**
     * Contains the other nodes that this current node has connections to.
     */
    private final List<int[]> myLinks;

    /**
     * Holds how many tries the node has gone through if the skill check is passed.
     */
    private final int myAttempts;

    /**
     * Holds the question for what the node uses.
     */
    private final ITriviaQuestion myITriviaQuestion;

    /**
     * Constructs a Node.
     *
     * @param theCoord the coordinates of the node.
     * @param theExit true if this node is the exit, false otherwise.
     * @param theLink the list of connections (links) from this node.
     * @param theTraversed true if the node has been traversed, false otherwise.
     * @param theAttempts the number of attempts made on this node's trivia question.
     * @param theQuestion the trivia question associated with this node.
     */
    public Node(final int[] theCoord, final boolean theExit, final List<int[]> theLink,
                final boolean theTraversed, final int theAttempts, final ITriviaQuestion theQuestion) {
        checkConstructorArgs(theCoord, theAttempts);
        myCoordinates = theCoord;
        myExit = theExit;
        myLinks = Objects.requireNonNull(theLink);
        myTraversed = theTraversed;
        myAttempts = theAttempts;
        myITriviaQuestion = Objects.requireNonNull(theQuestion);
    }

    /**
     * Retrieves the trivia question for this node.
     *
     * @return the trivia question associated with this node.
     */
    @Override
    public ITriviaQuestion getTriviaQuestion() {
        return myITriviaQuestion;
    }

    /**
     * Returns the current coordinates of this node.
     *
     * @return an int array representing the x and y coordinates of this node.
     */
    @Override
    public int[] curPos() {
        return myCoordinates;
    }

    /**
     * Adds a new link to this node.
     * Returns a new Node instance with the additional connection.
     *
     * @param theCoords the coordinates of the node to add as a connection.
     * @return a new Node instance with the updated connections.
     */
    @Override
    public Node moreLink(int[] theCoords) {
        List<int[]> copy = new ArrayList<>(myLinks);
        copy.add(theCoords);
        return new Node(myCoordinates, myExit, copy, myTraversed, myAttempts, myITriviaQuestion);
    }

    /**
     * Removes a link from this node.
     * Returns a new Node instance with the specified connection removed.
     *
     * @param theCoords the coordinates of the node to remove from the connections.
     * @return a new Node instance with the updated connections.
     */
    @Override
    public Node lessLink(int[] theCoords) {
        List<int[]> copy = new ArrayList<>(myLinks);
        copy.removeIf(link -> Arrays.equals(link, theCoords));

        return new Node(myCoordinates, myExit, copy, myTraversed, myAttempts, myITriviaQuestion);
    }

    /**
     * Returns the list of connections from this node.
     *
     * @return a list of int arrays, each representing the coordinates of a connected node.
     */
    @Override
    public List<int[]> introLinks(){
        return myLinks;
    }

    /**
     * Designates this node as the exit.
     * Returns a new Node instance with the exit flag set to true.
     *
     * @return a new Node instance marked as the exit.
     */
    @Override
    public Node designateExit() {
        return new Node(myCoordinates, true, myLinks, false, myAttempts, myITriviaQuestion);
    }

    /**
     * Marks this node as traversed.
     * Returns a new Node instance with the traversed flag set to true.
     *
     * @return a new Node instance marked as traversed.
     */
    @Override
    public Node traversed() {
        return new Node(myCoordinates, false, myLinks, true, myAttempts, myITriviaQuestion);
    }

    /**
     * Checks whether this node has been traversed.
     *
     * @return true if this node has been traversed, false otherwise.
     */
    @Override
    public boolean hasTraversed() {
        return myTraversed;
    }

    /**
     * Returns the number of attempts made on this node's trivia question.
     *
     * @return the number of attempts.
     */
    @Override
    public int problemAttempts() {
        return myAttempts;
    }


    /**
     * Resets this node to its initial state.
     * This includes clearing connections, resetting traversal status and attempts,
     * and generating a new trivia question.
     *
     * @return a new Node instance representing the reset state.
     */
    @Override
    public Node restarting() {
        return new Node(myCoordinates, false, new ArrayList<>(), false, 0, TriviaQuestionFactory.createRandomTriviaQuestion());
    }

    /**
     * Used to restore a node from saved data.
     * Returns the node provided from the loaded state.
     *
     * @param theInsertion the Node instance loaded from a saved game.
     * @return the inserted Node from the saved state.
     */
    @Override
    public Node inserting(Node theInsertion) { return theInsertion;}


    /**
     *  Prints this Node as a string.
     *
     * @return contents of this Node as a string.
     */
    public String toString() {
        final StringBuilder nodeToString = new StringBuilder();
        nodeToString.append("This Nodes Coordinates:\n")
                .append(Arrays.toString(myCoordinates)).append('\n').append('\n')
                .append("Is Exit:\n")
                .append(myExit).append('\n').append('\n')
                .append("This Nodes Links:\n");

        for (int[] nodesLinks : myLinks) {
            nodeToString.append(Arrays.toString(nodesLinks));
        }

        nodeToString.append('\n').append('\n')
                .append("Has traversed:\n").append(myTraversed).append('\n').append('\n')
                .append("Attempts:\n").append(myAttempts).append('\n').append('\n')
                .append("The Trivia Question:\n").append(myITriviaQuestion.toString());

        return nodeToString.toString();
    }

    /**
     *  Checks specific constructor args such as the coordinates
     *  of this Node is not an empty int[].
     *
     * @param theCoord the coordinates to check.
     * @param theAttempts the attempts to check.
     */
    private void checkConstructorArgs(final int[] theCoord,
                                      final int theAttempts)  {
        final String message = """
                The int[] of theCoord should not have length of
                zero, and theAttempts should not be negative.""";
        if (theCoord.length == 0
                || theAttempts < 0) {
            throw new IllegalArgumentException(message);
        }
    }


}
