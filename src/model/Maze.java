package model;

import java.util.*;

public class Maze implements IMaze {

    private static final int[][] ALL_DIRECTIONS =
            {{1,1},{1,0},{0,1},
            {-1,0},{0,-1},{-1,1},
            {1,-1},{-1,-1}};

    final int myMazeDimension;

    int[] myExit;

    Map<Node, List<List<Integer>>> myConnectors = new HashMap<>();

    Node[][] myMazeBoard;

    public Maze(int theDimensions) {
        myMazeDimension = theDimensions;
        myMazeBoard = boardCreation();
        boardConnecting();
    }

    @Override
    public void resetGame() {

    }

    @Override
    public int[] getExit() {
        return myExit;
    }

    @Override
    public int getBoardDimension() {
        return myMazeDimension;
    }

    @Override
    public void moveToNode(Node theDestination) {
        if (validMoveRequest(theDestination)) {
            //do something
        }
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
            board[myMazeDimension-1][leftToRight].designateExit();
            board[0][otherWay] = board[0][otherWay].traversed();
            myExit = new int[]{myMazeDimension-1, leftToRight};
        } else {
            board[leftToRight][myMazeDimension-1].designateExit();
            board[otherWay][0]= board[otherWay][0].traversed();
            myExit = new int[]{leftToRight, myMazeDimension-1};
        }

        return board;
    }

    private void boardConnecting() {
        int amountOfLinks = 2;

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                myConnectors.put(myMazeBoard[i][j], new ArrayList<>());
            }
        }

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                int readThrough = 0;
                final List<List<Integer>> nodeValidity = findBoundOut(myMazeBoard[i][j]);
                Random findLink = new Random();

                while (readThrough != amountOfLinks) {
                    int ran = findLink.nextInt(nodeValidity.size());
                    if (!myConnectors.get(myMazeBoard[i][j]).contains(nodeValidity.get(ran))) {
                        //update both nodes to show the relationship.
                        myConnectors.get(myMazeBoard[i][j]).add(nodeValidity.get(ran));
                        myConnectors.get(myMazeBoard[nodeValidity.get(ran).getFirst()]
                                [nodeValidity.get(ran).getLast()]).add(List.of(i, j));
                        readThrough++;
                    }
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

}
