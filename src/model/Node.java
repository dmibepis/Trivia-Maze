package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Node used within the maze class, holds more information individually to be called on.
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

    public Node(final int[] theCoord,
                final boolean theExit,
                final List<int[]> theLink,
                final boolean theTraversed,
                final int theAttempts,
                final ITriviaQuestion theQuestion) {
        checkConstructorArgs(theCoord, theAttempts);
        myCoordinates = Objects.requireNonNull(theCoord);
        myExit = theExit;
        myLinks = Objects.requireNonNull(theLink);
        myTraversed = theTraversed;
        myAttempts = theAttempts;
        myITriviaQuestion = Objects.requireNonNull(theQuestion);
    }

    @Override
    public ITriviaQuestion getTriviaQuestion() {
        return myITriviaQuestion;
    }

    @Override
    public int[] curPos() {
        return myCoordinates;
    }

    @Override
    public Node moreLink(int[] theCoords) {
        List<int[]> copy = new ArrayList<>(myLinks);
        copy.add(theCoords);
        return new Node(myCoordinates, myExit, copy, myTraversed, myAttempts, myITriviaQuestion);
    }

    @Override
    public Node lessLink(int[] theCoords) {
        List<int[]> copy = new ArrayList<>(myLinks);
        copy.removeIf(link -> Arrays.equals(link, theCoords));

        return new Node(myCoordinates, myExit, copy, myTraversed, myAttempts, myITriviaQuestion);
    }

    @Override
    public List<int[]> introLinks(){
        return myLinks;
    }

    @Override
    public Node designateExit() {
        return new Node(myCoordinates, true, myLinks, false, myAttempts, myITriviaQuestion);
    }

    @Override
    public Node traversed() {
        return new Node(myCoordinates, false, myLinks, true, myAttempts, myITriviaQuestion);
    }

    @Override
    public boolean hasTraversed() {
        return myTraversed;
    }

    @Override
    public int problemAttempts() {
        return myAttempts;
    }

    @Override
    public Node restarting() {
        return new Node(myCoordinates, false, new ArrayList<>(), false, 0, TriviaQuestionFactory.createRandomTriviaQuestion());
    }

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
