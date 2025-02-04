package modelTest;

import static org.junit.jupiter.api.Assertions.*;

import model.Maze;
import org.junit.jupiter.api.Test;

public class DummyModelTestDeleteLater {

    @Test
    public void mazeDimension() {
        Maze testStructure = new Maze(5);

        testStructure.getExit();

        assertEquals(testStructure.getBoardDimension(), 5);
    }

}
