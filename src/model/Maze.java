package model;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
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

    private final ScoreManager scoreManager;

    /** The over-arching property controller */
    private final PropertyChangeSupport myPCS;

    /** Keeps what is instantiated by default dimension or given value */
    private final int myMazeDimension;

    /** Calls on the query model */
    private final QueryQA myQueryQA;

    /** Gives the exit to the maze via array */
    private int[] myExit;

    /** Gives the current node that the question is being displayed for */
    private int[] currentTriviaRoom;

    /** The board with all the nodes attached */
    private final Node[][] myMazeBoard;

    /** The current nodes correctly solved, saves computation time */
    private final List<int[]> myTraversed;

    /** Makes node solving the easy way **/
    private boolean myCheats;

    /**
     * The connections that were cut off, kept in case a later implementation.
     * Note that slots 0 and 1 are node failed and 2 and 3 are node from.
     */
    private final List<int[]> myDisconnected;

    /** Holds the elapsed time for this maze. */
    private long myTimerInMS;
    /** Time to track when a room is entered */

    private long currentRoomEntryTime;
    public Maze() {
        this(DEFAULT_DIMENSION);
    }

    public Maze(int theDimensions) {
        myQueryQA = QueryQA.getInstance();
        myTraversed = new ArrayList<>();
        myDisconnected = new ArrayList<>();
        myMazeDimension = theDimensions;
        myPCS = new PropertyChangeSupport(this);
        myMazeBoard = boardCreation();
        scoreManager = new ScoreManager();

    }

    public static IMaze getInstance() {
        return USABLE_MAZE;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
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
        scoreManager.resetScore();
        boardEntraceNExit(myMazeBoard);

        boardConnecting(myMazeBoard);

        myTimerInMS = 0;
    }
    @Override
    public void toggle() {
        myCheats = !myCheats;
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
    public ArrayList<int[]> getTrav() {
        return (ArrayList<int[]>) myTraversed;
    }

    @Override
    public int getDimension() {
        return myMazeDimension;
    }

    @Override
    public int[] getCurrentRoom() {return currentTriviaRoom;}

    @Override
    public List<int[]> getMyDisconnected() {return myDisconnected;}

    @Override
    public boolean linkExists(int[] theNode1, int[] theNode2) { return linkageCheck(theNode1, theNode2); }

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
            currentRoomEntryTime = System.currentTimeMillis();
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

    @Override
    public void skillcheck(final boolean theResult) {
        if (theResult) {
            List<int[]> checkMe = myMazeBoard[currentTriviaRoom[0]][currentTriviaRoom[1]].introLinks();

            List<int[]> placeholder = new ArrayList<>(checkMe.stream().filter(a -> myMazeBoard[a[0]][a[1]].hasTraversed()).toList());

            if (placeholder.size() == 1) {
                currentTriviaRoom = placeholder.getFirst();
            } else if (placeholder.size() > 1) {
                int low = new Random().nextInt(placeholder.size());
                currentTriviaRoom = placeholder.get(low);
            }
        } else {
            lockPath(currentTriviaRoom);
        }
        myPCS.firePropertyChange("SKILLFIN", null, true);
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
        if (!validMoveRequest(position)) {
            return;
        }
        myMazeBoard[position[0]][position[1]] =
                myMazeBoard[position[0]][position[1]].traversed();
        myTraversed.add(position);
        myPCS.firePropertyChange(SELECT_NODE, null, position);
    }
    private void playSound(String soundFilePath) {
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(soundFilePath));
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(-10.0f);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void processTriviaAnswer(final String theUserAnswer) {
        Node currentNode = myMazeBoard[currentTriviaRoom[0]][currentTriviaRoom[1]];
        String expectedAnswer = currentNode.getTriviaQuestion().getAnswer().trim();
        boolean correct = theUserAnswer.equalsIgnoreCase(expectedAnswer);
        long responseTime = System.currentTimeMillis() - currentRoomEntryTime;
        // 10 seconds max time
        final long maxTime = 10000;
        if (correct) {
            scoreManager.updateScore(correct, responseTime, maxTime);
        } else {
            scoreManager.updateScore(correct);
        }
        myPCS.firePropertyChange("TRIVIA_FEEDBACK", null, correct || myCheats);
            if (correct || myCheats) {
                movePlayer(currentTriviaRoom);
                playSound("dataBase/sounds/correct_answer.wav");
            } else {
                //lockPath(currentTriviaRoom);
                playSound("dataBase/sounds/wrong_answer.wav");
            }
    }

    @Override
    public ITriviaQuestion getCurrentTriviaQuestion() {
        return myMazeBoard[currentTriviaRoom[0]][currentTriviaRoom[1]].getTriviaQuestion();
    }

    private void lockPath(int[] position) {
        connectionBreaker(myMazeBoard[position[0]][position[1]]);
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
                        0,
                        TriviaQuestionFactory.createRandomTriviaQuestion());
            }
        }

        boardEntraceNExit(board);

        boardConnecting(board);

        return board;
    }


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
            currentTriviaRoom = new int[]{0, otherWay};
            myTraversed.add(theBoard[0][otherWay].curPos());
            myPCS.firePropertyChange(SELECT_NODE, null, theBoard[0][otherWay].curPos());
            myExit = new int[]{myMazeDimension-1, leftToRight};
        } else {
            theBoard[leftToRight][myMazeDimension-1] = theBoard[leftToRight][myMazeDimension-1].designateExit();
            theBoard[otherWay][0] = theBoard[otherWay][0].traversed();
            currentTriviaRoom = new int[]{otherWay, 0};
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
        myTraversed.clear();
        myTraversed.addAll(theLoading.getTrav());

        myDisconnected.clear();
        myDisconnected.addAll(theLoading.getMyDisconnected());

        myExit = theLoading.getExit();

        myTimerInMS = theLoading.getTime();

        currentTriviaRoom = theLoading.getCurrentRoom();

        for (int i = 0; i < myMazeDimension ; i++) {
            for (int j = 0; j < myMazeDimension ; j++) {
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
        List<int[]> connectedNodes = myMazeBoard[theDestination[0]][theDestination[1]].introLinks();

        boolean hold = connectedNodes.stream().anyMatch(a -> myMazeBoard[a[0]][a[1]].hasTraversed());

        if (myMazeBoard[theDestination[0]][theDestination[1]].hasTraversed()) hold = true;

        return hold;
    }

    private boolean linkageCheck(int[] theNode1, int[] theNode2) {
        boolean hold = false;
        if (myMazeBoard[theNode1[0]][theNode1[1]].hasTraversed() &&
                myMazeBoard[theNode2[0]][theNode2[1]].hasTraversed()) {
            hold = true;
        }

        return hold;
    }

    private void connectionBreaker(Node theAttemptedNode) {
        if (!validMoveRequest(theAttemptedNode.curPos())) {
            return;
        }

        int x = theAttemptedNode.curPos()[0];
        int y = theAttemptedNode.curPos()[1];

        List<int[]> nodeLinks = myMazeBoard[x][y].introLinks();
        List<int[]> connections = new ArrayList<>();

        int placesToBe = 0;

        //I don't reuse validMoveRequest because this checks for nodes connected to; not nodes possible.
        for (int[] within : nodeLinks) {
            if (myMazeBoard[within[0]][within[1]].hasTraversed()) {
                placesToBe++;
                connections.add(within);
            }
        }
        int tempX;
        int tempY;
        int[] hold;
        if (placesToBe > 1) {
            if (connections.stream().anyMatch(a -> Arrays.equals(a, currentTriviaRoom))) {
                tempX = currentTriviaRoom[0];
                tempY = currentTriviaRoom[1];
            } else {
                int findOut = new Random().nextInt(connections.size());
                tempX = connections.get(findOut)[0];
                tempY = connections.get(findOut)[1];
            }
        } else if (placesToBe == 1) {
            tempX = connections.getFirst()[0];
            tempY = connections.getFirst()[1];
        } else {
            //When equals zero
            //TODO: SOMETHING ELSE
            myPCS.firePropertyChange(CUT_CONNECTION, true, new int[]{0,0,0,0});
            return;
        }

        myMazeBoard[x][y] = myMazeBoard[x][y].lessLink(new int[]{tempX, tempY});
        myMazeBoard[tempX][tempY] = myMazeBoard[tempX][tempY].lessLink(theAttemptedNode.curPos());

        hold = new int[]{x, y, tempX, tempY};
        myDisconnected.add(hold);
        myPCS.firePropertyChange(CUT_CONNECTION, placesToBe > 1, hold);

        didYouLoseOrWin();
    }

    private void didYouLoseOrWin() {
        if (myMazeBoard[myExit[0]][myExit[1]].hasTraversed()) {
            myPCS.firePropertyChange(LOSEWIN, "WIN", false);
            return;
        }

        HashSet<String> floodFill = new HashSet<>();
        List<int[]> checkMe = myMazeBoard[myExit[0]][myExit[1]].introLinks();
        int totalNodes = myMazeDimension*myMazeDimension;
        boolean flag = true;

        while (totalNodes != 0 && flag) {
            List<int[]> placeholder = new ArrayList<>();
            totalNodes--;

            List<String> conversion = checkMe.stream().map(Arrays::toString).toList();

            floodFill.addAll(conversion);

            for (int[] within : checkMe) {
                placeholder.addAll(myMazeBoard[within[0]][within[1]].introLinks()
                        .stream()
                        .filter(a -> !floodFill.contains(Arrays.toString(a))
                        && placeholder.stream().noneMatch(b -> Arrays.equals(a,b))).toList());
            }

            for (int[] op : placeholder) {
                if (myMazeBoard[op[0]][op[1]].hasTraversed()) {
                    flag = false;
                }
            }

            checkMe = placeholder;
        }

        myPCS.firePropertyChange(LOSEWIN, null, totalNodes == 0);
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
