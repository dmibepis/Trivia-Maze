package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Maze implements IMaze {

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
    private final int myMazeDimension;

    /** Calls on the query model */
    private final QueryQA myQueryQA;

    private final List<TriviaQuestion> myTriviaQuestionList = new ArrayList<>();

    /** Gives the exit to the maze via array */
    private int[] myExit;

    /** Gives the current node that the question is being displayed for */
    private int[] currentTriviaRoom;

    /** The board with all the nodes attached */
    private final Node[][] myMazeBoard;

    /** The current nodes correctly solved, saves computation time */
    private final List<int[]> myTraversed;

    /**
     * The connections that were cut off, kept in case a later implementation.
     * Note that slots 0 and 1 are node failed and 2 and 3 are node from.
     */
    private final List<int[]> myDisconnected;

    /** Holds the elapsed time for this maze. */
    private long myTimerInMS;

    public Maze() {
        this(DEFAULT_DIMENSION);
    }

    public Maze(int theDimensions) {
        myQueryQA = QueryQA.getInstance();
        myTraversed = new ArrayList<>();
        myDisconnected = new ArrayList<>();
        myMazeDimension = theDimensions;
        myPCS = new PropertyChangeSupport(this);
        fillTriviaQuestionListRandomly();
        myMazeBoard = boardCreation();
    }

    public static IMaze getInstance() {
        return USABLE_MAZE;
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

        currentTriviaRoom = null;

        boardEntraceNExit(myMazeBoard);

        boardConnecting(myMazeBoard);

        myTimerInMS = 0;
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
    public long getTime() {return myTimerInMS;}

    @Override
    public Node[][] getBoard() {return myMazeBoard;}

    @Override
    public List<TriviaQuestion> getQuestions() {return myTriviaQuestionList;}

    @Override
    public ArrayList<int[]> getTrav() {
        return (ArrayList<int[]>) myTraversed;
    }

    @Override
    public int getDimension() {
        return myMazeDimension;
    }

    @Override
    public int[] getCurrentRoom() {return currentTriviaRoom;}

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

    @Override
    public void saveGame(String theName) {
        serializeInstance(theName);
    }

    @Override
    public void loadGame(String theName) {
        deSerializeInstance(theName);
        myPCS.firePropertyChange(LOAD_GAME, myTraversed, myDisconnected);
    }


    @Serial
    private Object readResolve() throws IOException, ClassNotFoundException {
        return this;
    }

    // Check for if the room has been accessed.
    private boolean isTriviaRequired(int[] position) {
        return !myMazeBoard[position[0]][position[1]].hasTraversed() &&
                myMazeBoard[position[0]][position[1]].problemAttempts() == 0;
    }

    private void movePlayer(int[] position) {
        myMazeBoard[position[0]][position[1]] =
                myMazeBoard[position[0]][position[1]].traversed();
        myTraversed.add(position);
        myPCS.firePropertyChange(SELECT_NODE, null, position);
    }

    public void processTriviaAnswer(String userAnswer) {
        Node currentNode = myMazeBoard[currentTriviaRoom[0]][currentTriviaRoom[1]];
        String expectedAnswer = currentNode.getTriviaQuestion().getAnswer().trim();
        if (expectedAnswer.toLowerCase().startsWith("answer:")) {
            expectedAnswer = expectedAnswer.substring("answer:".length()).trim();
        }
        boolean correct = userAnswer.equalsIgnoreCase(expectedAnswer);
        Random ran = new Random();
        int findOut = ran.nextInt(2);
        boolean popStack = false;
        if (findOut == 0) {
            popStack = true;
        }
        myPCS.firePropertyChange("TRIVIA_FEEDBACK", null, popStack);
        if (popStack) {
            movePlayer(currentTriviaRoom);
        } else {
            lockRoom(currentTriviaRoom);
        }
    }

    public TriviaQuestion getQuestionForNode(int[] position){
        return myMazeBoard[position[0]][position[1]].getTriviaQuestion();
    }


    private void lockRoom(int[] position) {
        connectionBreaker(myMazeBoard[position[0]][position[1]]);
        //myMazeBoard[position[0]][position[1]].setLocked(true);
        myPCS.firePropertyChange("LOCK_ROOM", null, position);
    }


    @Override
    public void accessableNode(int[] theDestination) {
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
                board[i][j] = new Node((new int[]{i, j}),
                        false, new ArrayList<>(),
                        false,
                        0, new TriviaQTrueFalse(
                                "", "", "", ""));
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

    private void serializeInstance(String theFileName) {
        try {
            FileOutputStream file = new FileOutputStream(theFileName + ".txt", false);
            ObjectOutputStream toSave = new ObjectOutputStream(file);

            toSave.writeObject(getInstance());

            for (int[] within : getInstance().getTrav()) {
                System.out.println("SAVED TRAVERSALS: " + Arrays.toString(within));
            }

            toSave.close();
            file.close();
        } catch (IOException iOE) {
            System.out.println("IOException is caught serial");
        }
    }

    private void deSerializeInstance(String theFileName) {
        IMaze placeHolder = null;
        try {
            FileInputStream file = new FileInputStream(theFileName + ".txt");
            ObjectInputStream toLoad = new ObjectInputStream(file);

            placeHolder = (IMaze) toLoad.readObject();

            for (int[] within : placeHolder.getTrav()) {
                System.out.println("LOADED TRAVERSALS: " + Arrays.toString(within));
            }

            manualLoading(placeHolder);

            toLoad.close();
            file.close();

        } catch (IOException iOE) {
            System.out.println("IOException is caught deserial");
        } catch (ClassNotFoundException e) {
            System.out.println("ClassNotFoundException is caught deserial");
        }

    }

    private void manualLoading(IMaze theLoading) {
        myTriviaQuestionList.clear();
        myTriviaQuestionList.addAll(theLoading.getQuestions());

        myTraversed.clear();
        myTraversed.addAll(theLoading.getTrav());

        myExit = theLoading.getExit();

        myTimerInMS = theLoading.getTime();

        for (int i = 0; i < myMazeDimension ; i++) {
            for (int j = 0; j < myMazeDimension ; j++) {
                System.out.println(i + " " + j);
                myMazeBoard[i][j] = myMazeBoard[i][j].inserting(theLoading.getBoard()[i][j]);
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

    private void connectionBreaker(Node theAttemptedNode) {
        List<int[]> nodeLinks = myMazeBoard
                [theAttemptedNode.curPos()[0]][theAttemptedNode.curPos()[1]].introLinks();
        List<int[]> connections = new ArrayList<>();
        int placesToBe = 0;
        int x = theAttemptedNode.curPos()[0];
        int y = theAttemptedNode.curPos()[1];

        //I don't reuse validMoveRequest because this checks for nodes connected to; not nodes possible.
        for (int[] within : nodeLinks) {
            if (myMazeBoard[within[0]][within[1]].hasTraversed()) {
                placesToBe++;
                connections.add(within);
            }
        }
        if (placesToBe > 1) {
            int[] hold;
            if (connections.stream().anyMatch(a -> Arrays.equals(a, currentTriviaRoom))) {
                myMazeBoard[x][y] = myMazeBoard[x][y].lessLink(currentTriviaRoom);
                myMazeBoard[currentTriviaRoom[0]][currentTriviaRoom[1]] =
                        myMazeBoard[currentTriviaRoom[0]][currentTriviaRoom[1]].lessLink(theAttemptedNode.curPos());
                hold = new int[]{x, y, currentTriviaRoom[0], currentTriviaRoom[1]};
                myDisconnected.add(hold);
            } else {
                Random ran = new Random();
                int findOut = ran.nextInt(connections.size());
                int tempX = connections.get(findOut)[0];
                int tempY = connections.get(findOut)[1];
                myMazeBoard[x][y] = myMazeBoard[x][y].lessLink(connections.getFirst());
                myMazeBoard[tempX][tempY] = myMazeBoard[tempX][tempY].lessLink(theAttemptedNode.curPos());
                hold = new int[]{x, y, tempX, tempY};
                myDisconnected.add(hold);
            }
            myPCS.firePropertyChange(CUT_CONNECTION, true, hold);
        } else if (placesToBe == 1) {
            int tempX = connections.getFirst()[0];
            int tempY = connections.getFirst()[1];
            myMazeBoard[x][y] = myMazeBoard[x][y].lessLink(connections.getFirst());
            myMazeBoard[tempX][tempY] = myMazeBoard[tempX][tempY].lessLink(theAttemptedNode.curPos());
            int[] hold = new int[]{x, y, tempX, tempY};
            myDisconnected.add(hold);
            myPCS.firePropertyChange(CUT_CONNECTION, false, hold);
        } else {
            //HOW HOW HOW
            myPCS.firePropertyChange(CUT_CONNECTION, true, connections);
        }
    }

    private void fillTriviaQuestionListRandomly() {
        for (int i = 0; i < myMazeDimension * myMazeDimension; i++) {
            myTriviaQuestionList.add(TriviaQuestionFactory
                    .createRandomTriviaQuestion(myQueryQA));
            myQueryQA.queryRandomQuestion();
        }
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
