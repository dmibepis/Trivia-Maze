package model;

import java.util.HashMap;
import java.util.Map;

public class Maze implements IMaze {

    final int myMazeDimension;

    final Map<Node, int[]> myConnectors;

    Node[][] myMazeBoard;

    final String PLACEHOLDER = "PLACE HOLDER STRING";

    public Maze(int theDimensions) {
        myMazeDimension = theDimensions;
        myMazeBoard = boardCreation();
        myConnectors = boardConnecting();
    }

    @Override
    public void resetGame() {

    }

    @Override
    public int[] getExit() {
        return new int[0];
    }

    @Override
    public int getBoardDimension() {
        return 0;
    }

    private Node[][] boardCreation() {
        Node[][] board = new Node[myMazeDimension][myMazeDimension];

        for (int i = 0; i < myMazeDimension; i++) {
            for (int j = 0; j < myMazeDimension; j++) {
                board[i][j] = new Node((new int[]{i, j}), PLACEHOLDER, false, false, 0);
            }
        }

        return board;
    }

    private Map<Node, int[]> boardConnecting() {
        return new HashMap<>();
    }
}
