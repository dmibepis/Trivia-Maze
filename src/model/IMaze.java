package model;

public interface IMaze extends PropertyChangeController {

    void resetGame();

    int[] getExit();

    int getDimension();

    void moveToNode(Node theDestination);

}
