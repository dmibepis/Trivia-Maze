package modelTest;

import model.IMaze;
import model.Maze;
import model.Node;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class MazeTest {

    private static final IMaze testStructure = Maze.getInstance();
    private static final Node[][] board = testStructure.getBoard();

    @Test
    public void mazeDimension() {
        assertEquals(testStructure.getDimension(), 3);
    }

    @Test
    public void mazeExit() {
        assertNotNull(testStructure.getExit());
        boolean flag = false;
        for (Node[] a : board) {
            for (Node b : a) {
                if (Arrays.equals(testStructure.getExit(), b.curPos())) {
                    flag = true;
                    break;
                }
            }
            if (flag) {
                break;
            }
        }
        assertTrue(flag);
    }

    @Test
    public void mazeCurRoom() {
        assertNotNull(testStructure.getCurrentRoom());
    }

    @Test
    public void mazeTime() throws InterruptedException {
        long time = testStructure.getTime();
        wait(100L);
        time -= testStructure.getTime();
        boolean flag = time > 0L;
        assertTrue(flag);
    }

    @Test
    public void mazeTraved() {
        assertEquals(testStructure.getTrav().size(), 1);
    }

    @Test
    public void mazeDicon() {
        assertEquals(testStructure.getMyDisconnected().size(), 0);
    }

}
