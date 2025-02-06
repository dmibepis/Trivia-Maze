package model;

public class Node implements INode {
    private final int[] myCoordinates;

    private final boolean myExit;

    private final boolean myTraversed;

    private final int myAttempts;

    public Node(final int[] theCoord,
                final boolean theExit, final boolean theTraversed, final int theAttempts) {
        myCoordinates = theCoord;
        myExit = theExit;
        myTraversed = theTraversed;
        myAttempts = theAttempts;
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
    public Node designateExit() {
        return new Node(myCoordinates, true, false, myAttempts);
    }

    @Override
    public Node traversed() {
        return new Node(myCoordinates, false, true, myAttempts);
    }

    @Override
    public boolean hasTraversed() {
        return myTraversed;
    }

    @Override
    public int problemAttempts() {
        return myAttempts;
    }
}
