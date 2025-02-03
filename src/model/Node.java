package model;

public class Node implements INode {
    final int[] myCoordinates;

    final String myQuestion;

    final boolean myExit;

    final boolean myTraversed;

    final int myAttempts;

    public Node(final int[] theCoord, final String theQuestion,
                final boolean theExit, final boolean theTraversed, final int theAttempts) {
        myCoordinates = theCoord;
        myQuestion = theQuestion;
        myExit = theExit;
        myTraversed = theTraversed;
        myAttempts = theAttempts;
    }


    @Override
    public int[] curPos() {
        return myCoordinates;
    }

    @Override
    public String getQuestion() {
        return myQuestion;
    }

    @Override
    public boolean validExit() {
        return myExit;
    }

    @Override
    public Node redoQuestion(String theQuestion) {
        return new Node(myCoordinates, theQuestion, myExit, true, myAttempts+1);
    }

    @Override
    public Node designateExit() {
        return new Node(myCoordinates, myQuestion, true, false, myAttempts);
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
