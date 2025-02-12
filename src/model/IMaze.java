package model;

import java.beans.PropertyChangeEvent;
import java.util.List;

public interface IMaze extends PropertyChangeController {

    void resetGame();

    List<int[]> connectionsWith(int[] theLocate);

    void propertyChange(PropertyChangeEvent theEvent);
    int[] getExit();
    int getDimension();
    void moveToNode(int[] theDestination);

    void accessableNode(int[] theDestination);
}
