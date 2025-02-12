package model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.*;

public class Maze implements IMaze {

    private static final int[][] ALL_DIRECTIONS =
            {{1,1},{1,0},{0,1},
            {-1,0},{0,-1},{-1,1},
            {1,-1},{-1,-1}};

    private static final int DEFAULT_DIMENSION = 5;

    private static final IMaze USABLE_MAZE = new Maze();

    private final PropertyChangeSupport myPCS;

    private final int myMazeDimension;

    private final QueryQA queryQA;

    private int[] myExit;

    private int[] currentTriviaRoom;

    private final Node[][] myMazeBoard;

    public Maze() {
        this(DEFAULT_DIMENSION);
    }

    public Maze(int theDimensions) {
        myMazeDimension = theDimensions;
        myPCS = new PropertyChangeSupport(this);
        myMazeBoard = boardCreation();
        queryQA = QueryQA.getInstance();
    }

    public static IMaze getInstance() {
        return USABLE_MAZE;
    }

    @Override
    public void resetGame() {
        for (Node[] receive : myMazeBoard) {
            for (Node input : receive) {
                int[] hold = input.curPos();
                myMazeBoard[hold[0]][hold[1]] = input.restarting();
            }
        }

        boardEntraceNExit(myMazeBoard);

        boardConnecting(myMazeBoard);

        myPCS.firePropertyChange(NEW_GAME, null, true);
    }

    @Override
    public List<int[]> connectionsWith(int[] theLocate) {
        return myMazeBoard[theLocate[0]][theLocate[1]].introLinks();
    }

    @Override
    public int[] getExit() {
        return myExit;
    }

    @Override
    public int getDimension() {
        return myMazeDimension;
    }

    // Logic to only move player if the question is already answered or if the user
    // answers the question correctly.
    @Override
    public void moveToNode(int[] theDestination) {
        boolean validity = validMoveRequest(theDestination);
        if (!validity) {
            return;
        }
        if (isTriviaRequired(theDestination)) {
            currentTriviaRoom = theDestination;
            myPCS.firePropertyChange("QUESTION_DISPLAY", null, theDestination);
        } else {
            movePlayer(theDestination);
        }
    }

    // Check for if the room has been accessed.
    private boolean isTriviaRequired(int[] position) {
        return !myMazeBoard[position[0]][position[1]].hasTraversed() &&
                myMazeBoard[position[0]][position[1]].problemAttempts() == 0;
    }

    private void movePlayer(int[] position) {
        myMazeBoard[position[0]][position[1]] =
                myMazeBoard[position[0]][position[1]].traversed();
         myPCS.firePropertyChange(SELECT_NODE, null, position);
    }

    @Override
    public void propertyChange(PropertyChangeEvent theEvent) {
        if ("TRIVIA_ANSWER".equals(theEvent.getPropertyName())) {
            String playerAnswer = (String) theEvent.getNewValue();
            boolean correct = playerAnswer.equalsIgnoreCase(queryQA.getAnswer());
            myPCS.firePropertyChange("TRIVIA_FEEDBACK", null, correct);
            if (correct) {
                movePlayer(currentTriviaRoom);
            } else {
//                lockRoom(currentTriviaRoom);
            }
        }
    }


//    private void lockRoom(int[] position) {
//        myMazeBoard[position[0]][position[1]].setLocked(true);
//        myPCS.firePropertyChange("LOCK_ROOM", null, position);
//    }


    @Override
    public void accessableNode(int[] theDestination) {
        boolean validity = validMoveRequest(theDestination);
        if (validity) {
            //do something
        }
        myPCS.firePropertyChange(VALID_NODE, null, validity);
    }


    private Node[][] boardCreation() {
        Node[][] board = new Node[myMazeDimension][myMazeDimension];
        //puts the nodes on the board
        for (int i = 0; i < myMazeDimension ; i++) {
            for (int j = 0; j < myMazeDimension ; j++) {
                board[i][j] = new Node((new int[]{i, j}), false, new ArrayList<>(), false, 0);
            }
        }

        boardEntraceNExit(board);

        boardConnecting(board);

        return board;
    }

    private void boardEntraceNExit(Node[][] theBoard) {
        //puts the entrances on opposite sides of each other
        Random ran = new Random();
        int xOrY = ran.nextInt(2);
        int leftToRight = ran.nextInt(myMazeDimension);
        int otherWay = ran.nextInt(myMazeDimension);

        if (xOrY == 1) {
            theBoard[myMazeDimension-1][leftToRight] = theBoard[myMazeDimension-1][leftToRight].designateExit();
            theBoard[0][otherWay] = theBoard[0][otherWay].traversed();
            myPCS.firePropertyChange(SELECT_NODE, null, theBoard[0][otherWay].curPos());
            myExit = new int[]{myMazeDimension-1, leftToRight};
        } else {
            theBoard[leftToRight][myMazeDimension-1] = theBoard[leftToRight][myMazeDimension-1].designateExit();
            theBoard[otherWay][0] = theBoard[otherWay][0].traversed();
            myPCS.firePropertyChange(SELECT_NODE, null, theBoard[otherWay][0].curPos());
            myExit = new int[]{leftToRight, myMazeDimension-1};
        }
    }

    private void boardConnecting(Node[][] theBoard) {
        final int amountOfLinks = 2;
        final int centerBreak = 8;

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                int readThrough = 0;
                int center = 0;
                final List<int[]> nodeValidity = findBoundOut(theBoard[i][j]);
                Random findLink = new Random();

                while (readThrough != amountOfLinks && centerBreak != center) {
                    int ran = findLink.nextInt(nodeValidity.size());
                    if (!theBoard[i][j].introLinks().contains(nodeValidity.get(ran))) {
                        //update both nodes to show the relationship.
                        theBoard[i][j] = theBoard[i][j].moreLink(nodeValidity.get(ran));
                        theBoard[nodeValidity.get(ran)[0]][nodeValidity.get(ran)[1]] =
                                theBoard[nodeValidity.get(ran)[0]][nodeValidity.get(ran)[1]].moreLink(new int[]{i,j});

                        nodeValidity.remove(nodeValidity.get(ran));
                        readThrough++;
                    }
                    center++;
                }
            }
        }
    }

    private List<int[]> findBoundOut(Node theSpacial) {
        //valid directions in terms of what around the node isn't out of bounds.
        List<int[]> validDirections = new ArrayList<>();

        for (int[] malice : ALL_DIRECTIONS) {
            if (malice[0] + theSpacial.curPos()[0] >= 0 &&
                    malice[0] + theSpacial.curPos()[0] <= myMazeDimension - 1 &&
                    malice[1] + theSpacial.curPos()[1] >= 0 &&
                    malice[1] + theSpacial.curPos()[1] <= myMazeDimension - 1) {
                validDirections.add(new int[]{malice[0] + theSpacial.curPos()[0],
                        malice[1] + theSpacial.curPos()[1]});
            }
        }

        return validDirections;
    }

    private boolean validMoveRequest(int[] theDestination){
        boolean traversable = false;
        List<int[]> connectedNodes = myMazeBoard[theDestination[0]][theDestination[1]].introLinks();

        for (int[] within : connectedNodes) {
            if (myMazeBoard[within[0]][within[1]].hasTraversed()
                    || myMazeBoard[theDestination[0]][theDestination[1]].hasTraversed()) {
                traversable = true;
            }
        }

        return traversable;
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(theListener);
    }

    @Override
    public void addPropertyChangeListener(String thePropertyName, PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(thePropertyName, theListener);
    }

    @Override
    public void removePropertyChangeListener(PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(theListener);
    }

    @Override
    public void removePropertyChangeListener(String thePropertyName, PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(thePropertyName, theListener);
    }

}
