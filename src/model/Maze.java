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

/**
 * Maze represents the game model for the Trivia Maze game.
 * It maintains the maze board (a 2D array of Node objects), game state,
 * and provides methods for navigating the maze, processing trivia answers,
 * managing game time, and saving/loading the game state.
 *
 * @author David Miller, Dylon Bernal, Eric Ryu
 * @version 0.1
 */
public class Maze implements IMaze {

    /** Gives all possible directions traversable */
    private static final int[][] ALL_DIRECTIONS =
            {{1,1},{1,0},{0,1},
                    {-1,0},{0,-1},{-1,1},
                    {1,-1},{-1,-1}};

    /** Default dimension if no dimension is called */
    private static final int DEFAULT_DIMENSION = 5;

    /** The instance of maze to be used as a singleton */
    private static final IMaze USABLE_MAZE = new Maze(3);

    private final ScoreManager scoreManager;

    /** The over-arching property controller */
    private final PropertyChangeSupport myPCS;

    /** Keeps what is instantiated by default dimension or given value */
    private final int myMazeDimension;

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
    private long myCurrentRoomEntryTime;

    /**
     * Constructs a Maze with the default dimension.
     */
    public Maze() {
        this(DEFAULT_DIMENSION);
    }

    /**
     * Constructs a Maze with the specified dimension.
     *
     * @param theDimensions the dimension (size) of the maze board.
     */
    public Maze(int theDimensions) {
        myPCS = new PropertyChangeSupport(this);
        myTraversed = new ArrayList<>();
        myDisconnected = new ArrayList<>();
        myMazeDimension = theDimensions;
        scoreManager = new ScoreManager();
        myMazeBoard = boardCreation();

    }

    /**
     * Returns the singleton instance of the Maze.
     *
     * @return the Maze instance.
     */
    public static IMaze getInstance() {
        return USABLE_MAZE;
    }

    /**
     * Returns the ScoreManager associated with this maze.
     *
     * @return the ScoreManager.
     */
    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    /**
     * Resets the maze by clearing traversed nodes, resetting each node,
     * resetting the score, and re-establishing maze entrances/exits and connections.
     */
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
        boardEntranceNExit(myMazeBoard);
        boardConnecting(myMazeBoard);
        myTimerInMS = 0;
    }

    /**
     * Toggles the cheat mode on or off.
     */
    @Override
    public void toggle() {
        myCheats = !myCheats;
    }

    /**
     * Returns a list of coordinates for nodes that are connected to the specified node.
     *
     * @param theLocate the coordinates of the node to query.
     * @return a list of coordinate arrays representing connected nodes.
     */
    @Override
    public List<int[]> connectionsWith(int[] theLocate) {
        return myMazeBoard[theLocate[0]][theLocate[1]].introLinks();
    }

    /**
     * Returns the coordinates of the maze exit.
     *
     * @return an int array representing the exit coordinates.
     */
    @Override
    public int[] getExit() {
        return myExit;
    }

    /**
     * Returns the elapsed time in the maze.
     *
     * @return the elapsed time in milliseconds.
     */
    @Override
    public long getTime() {return myTimerInMS;}

    /**
     * Returns the 2D maze board.
     *
     * @return a 2D array of Nodes representing the maze.
     */
    @Override
    public Node[][] getBoard() {return myMazeBoard;}

    /**
     * Returns the list of traversed node coordinates.
     *
     * @return an ArrayList of int arrays representing traversed nodes.
     */
    @Override
    public ArrayList<int[]> getTrav() {
        return (ArrayList<int[]>) myTraversed;
    }

    /**
     * Returns the dimension of the maze.
     *
     * @return the maze dimension.
     */
    @Override
    public int getDimension() {
        return myMazeDimension;
    }

    /**
     * Returns the coordinates of the current room where a trivia question is displayed.
     *
     * @return an int array representing the current room's coordinates.
     */
    @Override
    public int[] getCurrentRoom() {return currentTriviaRoom;}

    /**
     * Returns the list of disconnected (locked) connections.
     *
     * @return a list of int arrays representing disconnected links.
     */
    @Override
    public List<int[]> getMyDisconnected() {return myDisconnected;}

    /**
     * Creates the initial maze board.
     * Constructs a 2D array of Nodes, initializing each with random trivia questions.
     * Establishes the maze entrances/exits and connections.
     *
     * @return the newly created maze board.
     */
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
        boardEntranceNExit(board);
        boardConnecting(board);
        return board;
    }

    /**
     * Configures the maze's entrance and exit.
     * Randomly assigns an exit on one side of the maze and sets the corresponding starting node as traversed.
     *
     * @param theBoard the maze board to configure.
     */
    private void boardEntranceNExit(final Node[][] theBoard) {
        final Random ran = new Random();
        final int xOrY = ran.nextInt(2);
        final int leftToRight = ran.nextInt(myMazeDimension);
        final int otherWay = ran.nextInt(myMazeDimension);
         /* creates a position in theBoard for the start and exit nodes, where
          * the if condition makes the exit node somewhere in
          * the last row and some random column, and the starting node is
          * somewhere in the first row and some random column. The else condition
          * makes the exit node somewhere in a random row and last column, and the
          * starting node is in some random row and first column.
          */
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

    /**
     * Establishes connections between nodes in the maze.
     * Iterates through the maze board, adding a fixed number of links per node,
     * ensuring that nodes are connected in valid directions.
     *
     * @param theBoard the maze board to connect.
     */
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

    /**
     * Checks if a link exists between two nodes.
     *
     * @param theNode1 the first node's coordinates.
     * @param theNode2 the second node's coordinates.
     * @return true if both nodes have been traversed (i.e., the link is valid), false otherwise.
     */
    @Override
    public boolean linkExists(int[] theNode1, int[] theNode2) { return linkageCheck(theNode1, theNode2); }

    /**
     * Checks if a link exists between two nodes.
     * Returns true if both nodes have been traversed.
     *
     * @param theNode1 the coordinates of the first node.
     * @param theNode2 the coordinates of the second node.
     * @return true if both nodes have been traversed, false otherwise.
     */
    private boolean linkageCheck(int[] theNode1, int[] theNode2) {
        return myMazeBoard[theNode1[0]][theNode1[1]].hasTraversed() &&
                myMazeBoard[theNode2[0]][theNode2[1]].hasTraversed();
    }

    /**
     * Attempts to move the player to the specified destination node.
     * If the destination requires answering a trivia question, it displays the question.
     * Otherwise, it moves the player directly.
     *
     * @param theDestination the coordinates of the destination node.
     */
    @Override
    public void moveToNode(int[] theDestination) {
        boolean validity = validMoveRequest(theDestination);
        if (!validity) {
            return;
        }
        if (isTriviaRequired(theDestination)) {
            currentTriviaRoom = theDestination;
            myCurrentRoomEntryTime = System.currentTimeMillis();
            myPCS.firePropertyChange("QUESTION_DISPLAY", null, theDestination);
        } else {
            movePlayer(theDestination);
        }
    }

    /**
     * Saves the current state of the maze to a file.
     *
     * @param theName the name of the save file.
     */
    @Override
    public void saveGame(String theName) {
        serializeInstance(theName);
    }

    /**
     * Loads a saved maze state from a file.
     *
     * @param theName the name of the file to load.
     */
    @Override
    public void loadGame(String theName) {
        deSerializeInstance(theName);
        myPCS.firePropertyChange(LOAD_GAME, myTraversed, myDisconnected);
    }

    /**
     * Performs a skill check on the current trivia room.
     * If the skill check is successful, updates the current trivia room
     * to a traversed node; otherwise, locks the current room.
     *
     * @param theResult true if the skill check is successful, false otherwise.
     */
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

    /**
     * Checks if the trivia question for a given node is required.
     * A trivia question is required if the node has not been traversed and has had zero attempts.
     *
     * @param position the coordinates of the node to check.
     * @return true if a trivia question is required; false otherwise.
     */
    private boolean isTriviaRequired(int[] position) {
        return !myMazeBoard[position[0]][position[1]].hasTraversed() &&
                myMazeBoard[position[0]][position[1]].problemAttempts() == 0;
    }

    /**
     * Moves the player to the specified node.
     * Marks the node as traversed, adds it to the traversed list, and fires a SELECT_NODE event.
     * If the exit node has been traversed, fires a LOSEWIN event indicating a win.
     *
     * @param position the coordinates of the destination node.
     */
    private void movePlayer(int[] position) {
        if (!validMoveRequest(position)) {
            return;
        }

        myMazeBoard[position[0]][position[1]] =
                myMazeBoard[position[0]][position[1]].traversed();
        myTraversed.add(position);
        myPCS.firePropertyChange(SELECT_NODE, null, position);

        if (myMazeBoard[myExit[0]][myExit[1]].hasTraversed()) {
            myPCS.firePropertyChange(LOSEWIN, "WIN", false);
        }
    }

    /**
     * Plays a sound from the specified file path.
     *
     * @param soundFilePath the file path to the sound file.
     */
    private void playSound(String soundFilePath) {
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(soundFilePath));
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(-10.0f);
            clip.start();
        } catch (Exception e) {
            System.out.println("Audio Issue");
        }
    }

    /**
     * Processes the player's trivia answer.
     * Calculates the response time, updates the score, fires a TRIVIA_FEEDBACK event,
     * and moves the player if the answer is correct (or if cheat mode is enabled).
     *
     * @param theUserAnswer the answer provided by the player.
     */
    @Override
    public void processTriviaAnswer(final String theUserAnswer) {
        Node currentNode = myMazeBoard[currentTriviaRoom[0]][currentTriviaRoom[1]];
        String expectedAnswer = currentNode.getTriviaQuestion().getAnswer().trim();
        boolean correct = theUserAnswer.equalsIgnoreCase(expectedAnswer);
        long responseTime = System.currentTimeMillis() - myCurrentRoomEntryTime;
        // 10 seconds max time
        final long maxTime = 10000;
        scoreManager.updateScore(correct, responseTime, maxTime, myCheats);

        myPCS.firePropertyChange("TRIVIA_FEEDBACK", null, correct || myCheats);

        if (correct || myCheats) {
            movePlayer(currentTriviaRoom);
            playSound("dataBase/sounds/correct_answer.wav");
        } else {
            //lockPath(currentTriviaRoom);
            playSound("dataBase/sounds/wrong_answer.wav");
        }
    }

    /**
     * Retrieves the current trivia question from the current room.
     *
     * @return the ITriviaQuestion for the current room.
     */
    @Override
    public ITriviaQuestion getCurrentTriviaQuestion() {
        return myMazeBoard[currentTriviaRoom[0]][currentTriviaRoom[1]].getTriviaQuestion();
    }

    /**
     * Locks the current room by breaking a connection and firing a LOCK_ROOM event.
     *
     * @param position the coordinates of the room to lock.
     */
    private void lockPath(int[] position) {
        connectionBreaker(myMazeBoard[position[0]][position[1]]);
        myPCS.firePropertyChange("LOCK_ROOM", null, position);
    }

    /**
     * Checks whether the specified destination is a valid move and fires a VALID_NODE event.
     *
     * @param theDestination the coordinates of the destination node.
     */
    @Override
    public boolean accessableNode(int[] theDestination) {
        boolean validity = validMoveRequest(theDestination);
        myPCS.firePropertyChange(VALID_NODE, null, validity);
        return validity;
    }

    /**
     * Advances the maze timer by a fixed increment and fires a TIMER_ADVANCED event.
     */
    public void advanceTime() {
        final short increment = 14;
        myTimerInMS += increment;
        myPCS.firePropertyChange(TIMER_ADVANCED, null , myTimerInMS);
    }

    /**
     * Ensures that during deserialization, the singleton instance is maintained.
     *
     * @return the current Maze instance.
     * @throws IOException if an I/O error occurs.
     * @throws ClassNotFoundException if the class of a serialized object cannot be found.
     */
    @Serial
    private Object readResolve() throws IOException, ClassNotFoundException {
        return this;
    }

    /**
     * Serializes and saves the current Maze instance to a file.
     *
     * @param theFileName the name of the file to which the Maze is saved.
     */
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

    /**
     * Deserializes and loads a Maze instance from a file.
     *
     * @param theFileName the name of the file from which to load the Maze.
     */
    private void deSerializeInstance(String theFileName) {
        IMaze placeHolder;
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

    /**
     * Loads the state of the Maze from the provided Maze instance.
     * Restores traversed nodes, disconnected links, exit, timer, current trivia room,
     * and the board state.
     *
     * @param theLoading the Maze instance containing the saved state.
     */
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

    /**
     * Determines valid adjacent directions for a given node.
     * Returns a list of coordinate arrays for valid directions that are within bounds.
     *
     * @param theSpacial the node for which to find valid directions.
     * @return a list of coordinate arrays representing valid directions.
     */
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

    /**
     * Checks whether a move to the destination node is valid.
     * A move is valid if at least one connected node has been traversed,
     * or if the destination node itself has been traversed.
     *
     * @param theDestination the coordinates of the destination node.
     * @return true if the move is valid, false otherwise.
     */
    private boolean validMoveRequest(int[] theDestination){
        List<int[]> connectedNodes = myMazeBoard[theDestination[0]][theDestination[1]].introLinks();

        boolean hold = connectedNodes.stream().anyMatch(a -> myMazeBoard[a[0]][a[1]].hasTraversed());

        if (myMazeBoard[theDestination[0]][theDestination[1]].hasTraversed()) hold = true;

        return hold;
    }

    /**
     * Breaks a connection (link) from the attempted node.
     * Determines which connection to remove based on traversed nodes,
     * updates both nodes accordingly, fires a CUT_CONNECTION event, and checks if the game is won or lost.
     *
     * @param theAttemptedNode the node from which to break a connection.
     */
    private void connectionBreaker(Node theAttemptedNode) {
        if (!validMoveRequest(theAttemptedNode.curPos())) {
            return;
        }
        int x = theAttemptedNode.curPos()[0];
        int y = theAttemptedNode.curPos()[1];
        List<int[]> nodeLinks = myMazeBoard[x][y].introLinks();
        List<int[]> connections = new ArrayList<>();
        int placesToBe = 0;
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

    /**
     * Checks whether the game has been won or lost.
     * Uses a flood fill algorithm to determine if the exit is unreachable.
     * Fires a LOSEWIN event if appropriate.
     */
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

    /**
     * Registers a PropertyChangeListener with this Maze instance.
     *
     * @param theListener the listener to add.
     */
    @Override
    public void addPropertyChangeListener(PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(theListener);
    }

    /**
     * Registers a PropertyChangeListener for a specific property.
     *
     * @param thePropertyName the name of the property.
     * @param theListener the listener to add.
     */
    @Override
    public void addPropertyChangeListener(String thePropertyName, PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(thePropertyName, theListener);
    }

    /**
     * Removes a PropertyChangeListener from this Maze instance.
     *
     * @param theListener the listener to remove.
     */
    @Override
    public void removePropertyChangeListener(PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(theListener);
    }

    /**
     * Removes a PropertyChangeListener for a specific property.
     *
     * @param thePropertyName the name of the property.
     * @param theListener the listener to remove.
     */
    @Override
    public void removePropertyChangeListener(String thePropertyName, PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(thePropertyName, theListener);
    }

}
