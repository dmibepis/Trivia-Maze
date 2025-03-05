package model;

import java.util.ArrayList;
import java.util.List;

public class Node implements INode {
    private final int[] myCoordinates;

    private final boolean myExit;

    private final boolean myTraversed;

    private final List<int[]> myLinks;

    private final int myAttempts;

    private final TriviaQuestion myTriviaQuestion;

    public Node(final int[] theCoord, final boolean theExit, final List<int[]> theLink,
                final boolean theTraversed, final int theAttempts, final TriviaQuestion theQuestion) {
        myCoordinates = theCoord;
        myExit = theExit;
        myLinks = theLink;
        myTraversed = theTraversed;
        myAttempts = theAttempts;
        myTriviaQuestion = theQuestion;
    }

    @Override
    public TriviaQuestion getTriviaQuestion() {
        return myTriviaQuestion;
    }

    @Override
    public int[] curPos() {
        return myCoordinates;
    }

    @Override
    public boolean validExit() {
        return myExit;
    }

    @Override
    public Node moreLink(int[] theCoords) {
        List<int[]> copy = new ArrayList<>(myLinks);
        copy.add(theCoords);
        return new Node(myCoordinates, myExit, copy, myTraversed, myAttempts, myTriviaQuestion);
    }

    @Override
    public Node lessLink(int[] theCoords) {
        List<int[]> copy = new ArrayList<>(myLinks);
        for (int i = 0; i < myLinks.size(); i++) {
            if (myLinks.get(i)[0] == theCoords[0] && myLinks.get(i)[1] == theCoords[1]) {
                copy.remove(i);
            }
        }
        return new Node(myCoordinates, myExit, copy, myTraversed, myAttempts, myTriviaQuestion);
    }

    @Override
    public List<int[]> introLinks(){
        return myLinks;
    }

    @Override
    public Node designateExit() {
        return new Node(myCoordinates, true, myLinks, false, myAttempts, myTriviaQuestion);
    }

    @Override
    public Node traversed() {
        return new Node(myCoordinates, false, myLinks, true, myAttempts, myTriviaQuestion);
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
        return new Node(myCoordinates, false, new ArrayList<>(), false, 0, myTriviaQuestion);
    }

    @Override
    public Node inserting(Node theInsertion) { return theInsertion;}
}
