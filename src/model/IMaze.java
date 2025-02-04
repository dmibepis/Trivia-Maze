package model;

public interface IMaze {

    void resetGame();

    int[] getExit();

    int getBoardDimension();

    void moveToNode(Node theDestination);

}
