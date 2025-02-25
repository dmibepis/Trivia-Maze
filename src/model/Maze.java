package model;

import Logging.LoggerManager;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.*;
import java.util.*;

public class Maze implements IMaze {

    @Serial
    private static final long serialVersionUID = 124343978L;

    /** Gives all possible directions traversable */
    private static final int[][] ALL_DIRECTIONS =
            {{1,1},{1,0},{0,1},
            {-1,0},{0,-1},{-1,1},
            {1,-1},{-1,-1}};

    /** Default dimension if no dimension is called */
    private static final int DEFAULT_DIMENSION = 5;

    /** The instance of maze to be used as a singleton */
    private static final IMaze USABLE_MAZE = new Maze();

    /** The over-arching property controller */
    private final PropertyChangeSupport myPCS;

    /** Keeps what is instantiated by default dimension or given value */
    private transient final int myMazeDimension;

    /** Calls on the query model */
    private transient final QueryQA myQueryQA;

    /** Gives the exit to the maze via array */
    private transient int[] myExit;

    /** Gives the current node that the question is being displayed for */
    private transient int[] myCurrentTriviaRoom;

    /** The board with all the nodes attached */
    private transient final Node[][] myMazeBoard;

    private transient final List<int[]> myTraversed;

    private long myTimerInMS;

    public Maze() {
        this(DEFAULT_DIMENSION);
    }

    public Maze(final int theDimensions) {
        myTraversed = new ArrayList<>();
        myMazeDimension = theDimensions;
        myPCS = new PropertyChangeSupport(this);
        myMazeBoard = boardCreation();
        myQueryQA = QueryQA.getInstance();
    }

    public static synchronized IMaze getInstance() {
        return USABLE_MAZE;
    }

    private static void serializeInstance(final String theFileName) {
        /*try {
            FileOutputStream file = new FileOutputStream(theFileName + ".txt", false);
            ObjectOutputStream toSave = new ObjectOutputStream(file);

            toSave.writeObject(getInstance());

            for (int[] within : getInstance().getTrav()) {
                System.out.println("SAVED TRAVERSALS: " + Arrays.toString(within));
            }

            toSave.close();
            file.close();
        } catch (IOException iOE) {
            iOE.printStackTrace();
        }*/
    }

    private static IMaze deSerializeInstance(final String theFileName) throws IOException, ClassNotFoundException {
        IMaze placeHolder = null;
        /*try {
            FileInputStream file = new FileInputStream(theFileName + ".txt");
            ObjectInputStream toLoad = new ObjectInputStream(file);

            placeHolder = (IMaze) toLoad.readObject();

            for (int[] within : placeHolder.getTrav()) {
                System.out.println("LOADED TRAVERSALS: " + Arrays.toString(within));
            }

            toLoad.close();
            file.close();

        } catch (IOException iOE) {
            System.out.println("IOException is caught serial");
            iOE.printStackTrace();
        } catch (ClassNotFoundException e) {
            System.out.println("ClassNotFoundException is caught serial");
        }*/

        return placeHolder;
    }

    @Override
    public void resetGame() {
        myPCS.firePropertyChange(NEW_GAME, null, true);

        myTraversed.clear();

        for (Node[] receive : myMazeBoard) {
            for (Node input : receive) {
                int[] hold = input.curPos();
                myMazeBoard[hold[0]][hold[1]] = input.restarting();
            }
        }

        boardEntraceNExit(myMazeBoard);

        boardConnecting(myMazeBoard);

        myTimerInMS = 0;
    }

    @Override
    public List<int[]> connectionsWith(final int[] theLocate) {
        return myMazeBoard[theLocate[0]][theLocate[1]].introLinks();
    }

    @Override
    public int[] getExit() {
        return myExit;
    }

    @Override
    public ArrayList<int[]> getTrav() {
        return (ArrayList<int[]>) myTraversed;
    }

    @Override
    public int getDimension() {
        return myMazeDimension;
    }

    // Logic to only move player if the question is already answered or if the user
    // answers the question correctly.
    @Override
    public void moveToNode(final int[] theDestination) {
        boolean validity = validMoveRequest(theDestination);
        if (!validity) {
            return;
        }
        if (isTriviaRequired(theDestination)) {
            myCurrentTriviaRoom = theDestination;
            myPCS.firePropertyChange("QUESTION_DISPLAY", null, theDestination);
        } else {
            movePlayer(theDestination);
        }
    }

    @Override
    public void saveGame(final String theName) throws IOException, ClassNotFoundException {
        serializeInstance(theName);
        System.out.println("SAVE GAME " + this);
    }

    @Override
    public void loadGame(final String theName) throws IOException, ClassNotFoundException {
        deSerializeInstance(theName);
        System.out.println("LOAD GAME " + this);
        myPCS.firePropertyChange(LOAD_GAME, myTraversed, USABLE_MAZE);
    }

    @Serial
    protected Object readResolve() throws IOException, ClassNotFoundException {
        return getInstance();
    }

    // Check for if the room has been accessed.
    private boolean isTriviaRequired(final int[] thePosition) {
        return !myMazeBoard[thePosition[0]][thePosition[1]].hasTraversed() &&
                myMazeBoard[thePosition[0]][thePosition[1]].problemAttempts() == 0;
    }

    private void movePlayer(final int[] thePosition) {
        myMazeBoard[thePosition[0]][thePosition[1]] =
                myMazeBoard[thePosition[0]][thePosition[1]].traversed();
         myPCS.firePropertyChange(SELECT_NODE, null, thePosition);
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if ("TRIVIA_ANSWER".equals(theEvent.getPropertyName())) {
            String playerAnswer = (String) theEvent.getNewValue();
            boolean correct = playerAnswer.equalsIgnoreCase(myQueryQA.getAnswer());
            myPCS.firePropertyChange("TRIVIA_FEEDBACK", null, correct);
            if (correct) {
                movePlayer(myCurrentTriviaRoom);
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
    public void accessableNode(final int[] theDestination) {
        boolean validity = validMoveRequest(theDestination);
        myPCS.firePropertyChange(VALID_NODE, null, validity);
    }

    public void advanceTime() {
        final short increment = 14;
        myTimerInMS += increment;
        myPCS.firePropertyChange(TIMER_ADVANCED, null , myTimerInMS);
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

        // delete later.
        /*for (int i = 0; i < myMazeDimension ; i++) {
            for (int j = 0; j < myMazeDimension ; j++) {
                LoggerManager.showInfo("entry in matrix: " + Arrays.toString(board[i][j].curPos()));
                for (final int[] nodeLinks : board[i][j].introLinks()) {
                    LoggerManager.showInfo(Arrays.toString(nodeLinks));
                }
                LoggerManager.showInfo("\n");
            }
        }*/
        // delete later.

        return board;
    }

    // TODO possibly reduce code here.
    private void boardEntraceNExit(final Node[][] theBoard) {
        //puts the entrances on opposite sides of each other
        Random ran = new Random();
        int xOrY = ran.nextInt(2);
        int leftToRight = ran.nextInt(myMazeDimension);
        int otherWay = ran.nextInt(myMazeDimension);

        // creates a position in theBoard for the start and exit nodes, where
        // the if condition makes the exit node somewhere in
        // the last row and some random column, and the starting node is
        // somewhere in the first row and some random column. The else condition
        // makes the exit node somewhere in a random row and last column, and the
        // starting node is in some random row and first column.
        if (xOrY == 1) {
            theBoard[myMazeDimension-1][leftToRight] = theBoard[myMazeDimension-1][leftToRight].designateExit();
            theBoard[0][otherWay] = theBoard[0][otherWay].traversed();
            myTraversed.add(theBoard[0][otherWay].curPos());
            myPCS.firePropertyChange(SELECT_NODE, null, theBoard[0][otherWay].curPos());
            myExit = new int[]{myMazeDimension-1, leftToRight};
        } else {
            theBoard[leftToRight][myMazeDimension-1] = theBoard[leftToRight][myMazeDimension-1].designateExit();
            theBoard[otherWay][0] = theBoard[otherWay][0].traversed();
            myTraversed.add(theBoard[otherWay][0].curPos());
            myPCS.firePropertyChange(SELECT_NODE, null, theBoard[otherWay][0].curPos());
            myExit = new int[]{leftToRight, myMazeDimension-1};
        }
    }

    private void boardConnecting(final Node[][] theBoard) {
        final int amountOfLinks = 2;
        final int centerBreak = 8;

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                int readThrough = 0;
                int center = 0;
                final List<int[]> nodeValidity = findBoundOut(theBoard[i][j]);

                // delete later.
                /*for (int[] validCoordinates : nodeValidity) {
                    LoggerManager.showInfo(Arrays.toString(validCoordinates));
                }
                LoggerManager.showInfo("\n");*/
                // delete later.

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

    private List<int[]> findBoundOut(final Node theSpacial) {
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

    private boolean validMoveRequest(final int[] theDestination){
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
    public void addPropertyChangeListener(final PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(theListener);
    }

    @Override
    public void addPropertyChangeListener(final String thePropertyName,
                                          final PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(thePropertyName, theListener);
    }

    @Override
    public void removePropertyChangeListener(final PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(theListener);
    }

    @Override
    public void removePropertyChangeListener(final String thePropertyName,
                                             final PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(thePropertyName, theListener);
    }

}
