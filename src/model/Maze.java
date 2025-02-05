package model;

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

    final int myMazeDimension;

    int[] myExit;

    Map<Node, List<List<Integer>>> myConnectors = new HashMap<>();

    Node[][] myMazeBoard;

    public Maze() {
        this(DEFAULT_DIMENSION);
    }

    public Maze(int theDimensions) {
        myMazeDimension = theDimensions;
        myPCS = new PropertyChangeSupport(this);
        myMazeBoard = boardCreation();
        boardConnecting();
    }

    public static IMaze getInstance() {
        return USABLE_MAZE;
    }

    @Override
    public void resetGame() {
        myPCS.firePropertyChange(NEW_GAME, null, true);
    }

    @Override
    public int[] getExit() {
        return myExit;
    }

    @Override
    public int getDimension() {
        return myMazeDimension;
    }

    @Override
    public void moveToNode(Node theDestination) {
        boolean validity = validMoveRequest(theDestination);
        if (validity) {
            //do something
        }
        myPCS.firePropertyChange(SELECT_NODE, null, validity);
    }


    private Node[][] boardCreation() {
        Node[][] board = new Node[myMazeDimension][myMazeDimension];
        //puts the nodes on the board
        for (int i = 0; i < myMazeDimension ; i++) {
            for (int j = 0; j < myMazeDimension ; j++) {
                board[i][j] = new Node((new int[]{i, j}), false, false, 0);
            }
        }
        //puts the entrances on opposite sides of each other
        Random ran = new Random();
        int xOrY = ran.nextInt(2);
        int leftToRight = ran.nextInt(myMazeDimension);
        int otherWay = ran.nextInt(myMazeDimension);

        if (xOrY == 1) {
            board[myMazeDimension-1][leftToRight] = board[myMazeDimension-1][leftToRight].designateExit();
            board[0][otherWay] = board[0][otherWay].traversed();
            myExit = new int[]{myMazeDimension-1, leftToRight};
        } else {
            board[myMazeDimension-1][leftToRight] = board[leftToRight][myMazeDimension-1].designateExit();
            board[otherWay][0]= board[otherWay][0].traversed();
            myExit = new int[]{leftToRight, myMazeDimension-1};
        }

        return board;
    }

    private void boardConnecting() {
        int amountOfLinks = 2;
        int centerBreak = 8;

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                myConnectors.put(myMazeBoard[i][j], new ArrayList<>());
            }
        }

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                int readThrough = 0;
                int center = 0;
                final List<List<Integer>> nodeValidity = findBoundOut(myMazeBoard[i][j]);
                Random findLink = new Random();

                while (readThrough != amountOfLinks && centerBreak != center) {
                    int ran = findLink.nextInt(nodeValidity.size());
                    if (!myConnectors.get(myMazeBoard[i][j]).contains(nodeValidity.get(ran))) {
                        //update both nodes to show the relationship.
                        myConnectors.get(myMazeBoard[i][j]).add(nodeValidity.get(ran));
                        myConnectors.get(myMazeBoard[nodeValidity.get(ran).getFirst()]
                                [nodeValidity.get(ran).getLast()]).add(List.of(i, j));
                        readThrough++;
                    }
                    center++;
                }
            }
        }
    }

    private List<List<Integer>> findBoundOut(Node theSpacial) {
        //valid directions in terms of what around the node isn't out of bounds.
        List<List<Integer>> validDirections = new ArrayList<>();

        for (int[] malice : ALL_DIRECTIONS) {
            if (malice[0] + theSpacial.myCoordinates[0] >= 0 &&
                    malice[0] + theSpacial.myCoordinates[0] <= myMazeDimension - 1 &&
                    malice[1] + theSpacial.myCoordinates[1] >= 0 &&
                    malice[1] + theSpacial.myCoordinates[1] <= myMazeDimension - 1) {
                validDirections.add(new ArrayList<>(List.of(malice[0] + theSpacial.myCoordinates[0],
                        malice[1] + theSpacial.myCoordinates[1])));
            }
        }

        return validDirections;
    }

    private boolean validMoveRequest(Node theDestination){
        boolean traversable = false;
        List<List<Integer>> connectedNodes = myConnectors.get(theDestination);

        for (List<Integer> within : connectedNodes) {
            if (myMazeBoard[within.getFirst()][within.getLast()].hasTraversed()
                    || theDestination.hasTraversed()) {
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
