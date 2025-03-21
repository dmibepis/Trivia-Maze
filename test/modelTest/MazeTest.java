package modelTest;

import model.IMaze;
import model.Maze;
import model.Node;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PropertyChangeListeners and exceptions are not shown in the following tests.
 */
public class MazeTest {

    private static final IMaze testStructure = Maze.getInstance();
    private static final Node[][] board = testStructure.getBoard();


    @Test
    public void mazeSave() throws IOException, ClassNotFoundException {
        testStructure.saveGame("test");
    }

    @Test
    public void mazeDimension() {
        assertEquals(3, testStructure.getDimension());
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
        testStructure.resetGame();
        assertNotNull(testStructure.getCurrentRoom());
    }

    @Test
    public void mazeTime() {
        testStructure.resetGame();
        long time = testStructure.getTime();
        boolean flag = time == 0L;
        assertTrue(flag);
    }

    @Test
    public void mazeTraved() {
        testStructure.resetGame();
        assertEquals(1, testStructure.getTrav().size());
        Node mine = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        int chooseAny = new Random().nextInt(mine.introLinks().size());
        testStructure.moveToNode(mine.introLinks().get(chooseAny));
        testStructure.toggle();
        testStructure.processTriviaAnswer("aliughaelrkjgb");
        assertEquals(2, testStructure.getTrav().size());
    }

    @Test
    public void mazeDicon() {
        testStructure.resetGame();
        for (int[] a : testStructure.getMyDisconnected()) {
            System.out.println("BOOM");
        }
        assertEquals(0, testStructure.getMyDisconnected().size());
        Node mine = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        int chooseAny = new Random().nextInt(mine.introLinks().size());
        testStructure.moveToNode(mine.introLinks().get(chooseAny));
        testStructure.skillcheck(false);
        assertEquals(1, testStructure.getMyDisconnected().size());
    }

    @Test
    public void mazeReset() {
        testStructure.resetGame();
        assertEquals(1, testStructure.getTrav().size());
        assertEquals(0, testStructure.getScoreManager().getScore());
        assertEquals(0, testStructure.getMyDisconnected().size());
    }

    @Test
    public void mazeLinkage() {
        testStructure.resetGame();
        Node mine = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        int chooseAny = new Random().nextInt(mine.introLinks().size());
        testStructure.moveToNode(mine.introLinks().get(chooseAny));
        Node mine2 = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        testStructure.toggle();
        testStructure.processTriviaAnswer("aliughaelrkjgb");
        assertTrue(testStructure.linkExists(mine.curPos(), mine2.curPos()));
    }

    @Test
    public void mazeMove() {
        testStructure.resetGame();
        Node[][] cound = testStructure.getBoard();
        Node mine = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        int chooseAny = new Random().nextInt(mine.introLinks().size());
        testStructure.moveToNode(mine.introLinks().get(chooseAny));
        boolean flag = Arrays.equals(testStructure.getCurrentRoom(), cound[mine.introLinks().get(chooseAny)[0]][mine.introLinks().get(chooseAny)[1]].curPos());
        assertTrue(flag);
    }

    @Test
    public void mazeAccessible() {
        testStructure.resetGame();
        Node mine = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        int chooseAny = new Random().nextInt(mine.introLinks().size());
        testStructure.moveToNode(mine.introLinks().get(chooseAny));
        testStructure.toggle();
        testStructure.processTriviaAnswer("aliughaelrkjgb");
        assertTrue(testStructure.accessableNode(mine.curPos()));
    }

    @Test
    public void mazeTimePush() {
        testStructure.resetGame();
        testStructure.advanceTime();
        assertEquals(14,testStructure.getTime());
    }

    @Test
    public void mazeLoad() throws IOException, ClassNotFoundException {
        testStructure.loadGame("test");
    }

    @Test
    public void mazeSkillOnePath() {
        testStructure.resetGame();
        Node mine = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        int chooseAny = new Random().nextInt(mine.introLinks().size());
        testStructure.moveToNode(mine.introLinks().get(chooseAny));
        testStructure.skillcheck(true);
        assertTrue(Arrays.equals(mine.curPos(), testStructure.getCurrentRoom()));
    }

    @Test
    public void mazeSkillMultiPath() {
        testStructure.resetGame();
        Node mine = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        testStructure.moveToNode(mine.introLinks().getFirst());
        testStructure.toggle();
        testStructure.processTriviaAnswer("aliughaelrkjgb");
        testStructure.toggle();
        int chooseAny = new Random().nextInt(1, mine.introLinks().size());
        testStructure.moveToNode(mine.introLinks().get(chooseAny));
        testStructure.skillcheck(true);
        assertTrue(Arrays.equals(mine.curPos(), testStructure.getCurrentRoom()));
    }

    @Test
    public void mazeQuery() {
        testStructure.resetGame();
        assertNotNull(testStructure.getCurrentTriviaQuestion());
        Node mine = testStructure.getBoard()[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]];
        testStructure.moveToNode(mine.introLinks().getFirst());
        testStructure.toggle();
        testStructure.processTriviaAnswer("aliughaelrkjgb");
        assertNotNull(testStructure.getCurrentTriviaQuestion());
    }

    @Test
    public void mazeWrongTriviaAnswer() {
        testStructure.resetGame();
        testStructure.processTriviaAnswer("");
    }

    @Test
    public void mazeLinkPass() {
        testStructure.resetGame();
        Node[][] temp = testStructure.getBoard();
        boolean flag = true;
        List<int[]> pause = testStructure.connectionsWith(new int[]{testStructure.getCurrentRoom()[0],
                testStructure.getCurrentRoom()[1]});
        List<int[]> rollingstone = temp[testStructure.getCurrentRoom()[0]][testStructure.getCurrentRoom()[1]].introLinks();

        if (pause.size() != rollingstone.size()) {
            flag = false;
        } else {
            for (int i = 0; i < pause.size(); i++) {
                for (int j = 0; j < pause.size(); j++) {
                    if (Arrays.equals(pause.get(i), rollingstone.get(j))) {
                        flag = true;
                        break;
                    } else {
                        flag = false;
                    }
                }
            }
        }


        assertTrue(flag);
    }

    @Test
    public void mazeMoveToItself() {
        testStructure.resetGame();
        testStructure.moveToNode(testStructure.getCurrentRoom());
    }
}
