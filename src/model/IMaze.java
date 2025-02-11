package model;

import java.util.List;

public interface IMaze extends PropertyChangeController {

    void resetGame();

    List<int[]> connectionsWith(int[] theLocate);

    int[] getExit();

    int getDimension();

    void moveToNode(int[] theDestination);

    void accessableNode(int[] theDestination);
}
