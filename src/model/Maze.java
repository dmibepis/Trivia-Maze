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

    private final int myMazeDimension;

    private int[] myExit;

    private Map<Node, List<int[]>> myConnectors = new HashMap<>();

    private Node[][] myMazeBoard;

    public Maze() {
        this(DEFAULT_DIMENSION);
    }

    public Maze(int theDimensions) {
        myMazeDimension = theDimensions;
        myPCS = new PropertyChangeSupport(this);
        myMazeBoard = boardCreation();
        myConnectors = boardConnecting();
    }

    public static IMaze getInstance() {
        return USABLE_MAZE;
    }

    @Override
    public void resetGame() {
        myPCS.firePropertyChange(NEW_GAME, null, true);
    }

    @Override
    public List<int[]> connectionsWith(int[] theLocate) {
        return myConnectors.get(myMazeBoard[theLocate[0]][theLocate[1]]);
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
    public void moveToNode(int[] theDestination) {
        boolean validity = validMoveRequest(myMazeBoard[theDestination[0]][theDestination[1]]);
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
            board[leftToRight][myMazeDimension-1] = board[leftToRight][myMazeDimension-1].designateExit();
            board[otherWay][0]= board[otherWay][0].traversed();
            myExit = new int[]{leftToRight, myMazeDimension-1};
        }

        return board;
    }

    private Map<Node, List<int[]>> boardConnecting() {
        final int amountOfLinks = 2;
        final int centerBreak = 8;
        Map<Node, List<int[]>> connections = new HashMap<>();

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                connections.put(myMazeBoard[i][j], new ArrayList<>());
            }
        }

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                int readThrough = 0;
                int center = 0;
                final List<int[]> nodeValidity = findBoundOut(myMazeBoard[i][j]);
                Random findLink = new Random();

                while (readThrough != amountOfLinks && centerBreak != center) {
                    int ran = findLink.nextInt(nodeValidity.size());
                    if (!connections.get(myMazeBoard[i][j]).contains(nodeValidity.get(ran))) {
                        //update both nodes to show the relationship.
                        connections.get(myMazeBoard[i][j]).add(nodeValidity.get(ran));
                        connections.get(myMazeBoard[nodeValidity.get(ran)[0]]
                                [nodeValidity.get(ran)[1]]).add(new int[]{i,j});
                        nodeValidity.remove(nodeValidity.get(ran));
                        readThrough++;
                    }
                    center++;
                }
            }
        }
        return connections;
    }

    private List<int[]> findBoundOut(Node theSpacial) {
        //valid directions in terms of what around the node isn't out of bounds.
        List<int[]> validDirections = new ArrayList<>();

        if (theSpacial.curPos()[0] == 4 || theSpacial.validExit()) {
            System.out.println(theSpacial.curPos()[0] + " " + theSpacial.curPos()[1]);
        }

        for (int[] malice : ALL_DIRECTIONS) {
            if (malice[0] + theSpacial.curPos()[0] >= 0 &&
                    malice[0] + theSpacial.curPos()[0] <= myMazeDimension - 1 &&
                    malice[1] + theSpacial.curPos()[1] >= 0 &&
                    malice[1] + theSpacial.curPos()[1] <= myMazeDimension - 1) {
                validDirections.add(new int[]{malice[0] + theSpacial.curPos()[0],
                        malice[1] + theSpacial.curPos()[1]});
            }
        }
        if ((!validDirections.isEmpty() && theSpacial.curPos()[0] == 4) || theSpacial.validExit()) {
            for (int[] wasd : validDirections) {
                System.out.println(Arrays.toString(wasd));
            }
        }

        return validDirections;
    }

    private boolean validMoveRequest(Node theDestination){
        boolean traversable = false;
        List<int[]> connectedNodes = myConnectors.get(theDestination);

        for (int[] within : connectedNodes) {
            if (myMazeBoard[within[0]][within[1]].hasTraversed()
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
