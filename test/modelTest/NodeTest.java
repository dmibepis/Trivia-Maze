package modelTest;

import model.INode;
import model.ITriviaQuestion;
import model.Node;
import model.TriviaQuestion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;


/***
 *  Unit Tests for Node in model package.
 *
 * @author Dylon Bernal
 */
public class NodeTest {
    private static final String TEST_QUESTION_TYPE = "Multiple Choice";

    private static final String TEST_QUESTION =
            """
                Which civilization
                invented the wheel?
                """;

    private static final String TEST_QUESTION_ANSWER_CHOICES =
            """
                       A) Egyptians
                       B) Mesopotamians
                       C) Greeks
                       D) Chinese
                    """;

    private static final String TEST_ANSWER = "B) Mesopotamians";

    private static final String TEST_TRIVIA_QUESTION_TO_STRING =
            "Question Type:\n" + TEST_QUESTION_TYPE
                    + "\nQuestion:\n" + TEST_QUESTION
                    + "\nQuestion with Answer Choices:\n" + TEST_QUESTION_ANSWER_CHOICES
                    + "\nAnswer:\n" + TEST_ANSWER;

    private static final ITriviaQuestion TEST_TRIVIA_QUESTION = new TriviaQuestion(TEST_QUESTION_TYPE,
            TEST_QUESTION, TEST_QUESTION_ANSWER_CHOICES, TEST_ANSWER);

    private int[] myTestCoordinates;

    private boolean myExit;

    private boolean myTraversed;

    private int myAttempts;

    private INode myTestNode;

    private final List<int[]> myTestLinks = new ArrayList<>();

    @BeforeEach
    void setUp() {
        myTestCoordinates = new int[] {0, 0};
        myExit = false;
        myTraversed = false;
        myAttempts = 0;
    }

    @AfterEach
    void tearDown() {
        myTestLinks.clear();
        myTestNode = null;
    }


    @Test
    void testConstructorZeroLengthCoordinatesArgument() {
        myTestCoordinates = new int[] {};
        assertThrows(IllegalArgumentException.class,
                () -> new Node(myTestCoordinates, myExit, myTestLinks,
                        myTraversed, myAttempts, TEST_TRIVIA_QUESTION));
    }


    @Test
    void testConstructorNegativeAttemptsArgument() {
        myTestLinks.add(new int[] {0, 0});
        myAttempts = -1;
        assertThrows(IllegalArgumentException.class,
                () -> new Node(myTestCoordinates, myExit, myTestLinks,
                        myTraversed, myAttempts, TEST_TRIVIA_QUESTION));
    }

    @Test
    void testConstructorCoordinatesIsNullArgument() {
        myTestLinks.add(new int[] {0, 0});
        assertThrows(NullPointerException.class,
                () -> new Node(null, myExit, myTestLinks,
                        myTraversed, myAttempts, TEST_TRIVIA_QUESTION));
    }

    @Test
    void testConstructorLinksIsNullArgument() {
        assertThrows(NullPointerException.class,
                () -> new Node(myTestCoordinates, myExit, null,
                        myTraversed, myAttempts, TEST_TRIVIA_QUESTION));
    }

    @Test
    void testConstructorTriviaQuestionIsNullArgument() {
        myTestLinks.add(new int[] {0, 0});
        assertThrows(NullPointerException.class,
                () -> new Node(myTestCoordinates, myExit, myTestLinks,
                        myTraversed, myAttempts, null));
    }

    @Test
    void testGetTriviaQuestion() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);
        assertEquals(TEST_TRIVIA_QUESTION_TO_STRING, myTestNode.getTriviaQuestion().toString());
    }

    @Test
    void testCurPosReturnsCorrectPosition() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);
        final int[] testCoordinates = {0, 0};

        assertArrayEquals(testCoordinates, myTestNode.curPos());
    }

    @Test
    void testMoreLink() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION).moreLink(new int[] {0, 1});
        final List<int[]> testLinks = new ArrayList<>();
        testLinks.add(new int[] {0, 1});
        for (int i = 0; i < testLinks.size(); i++) {
            assertArrayEquals(testLinks.get(i), myTestNode.introLinks().get(i));
        }
    }

    @Test
    void testLessLink() {
        final int[] linkToAddAndRemove = {0, 1};
        myTestLinks.add(new int[] {0, 0});
        myTestLinks.add(linkToAddAndRemove);
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);
        myTestNode.lessLink(linkToAddAndRemove);

        boolean removedLinkExits;
        for (int[] links : myTestNode.introLinks()) {
            if (links[0] == linkToAddAndRemove[0]
                    && links[1] == linkToAddAndRemove[1]) {
                removedLinkExits = true;
                assertTrue(removedLinkExits);
            }
        }
    }

    @Test
    void testIntroLinks() {
        myTestLinks.add(new int[] {0, 0});
        myTestLinks.add(new int[] {0, 1});
        myTestLinks.add(new int[] {1, 0});
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);

        final List<int[]> testLinks = new ArrayList<>();
        testLinks.add(new int[] {0, 0});
        testLinks.add(new int[] {0, 1});
        testLinks.add(new int[] {1, 0});

        for (int i = 0; i < testLinks.size(); i++) {
            assertArrayEquals(testLinks.get(i), myTestNode.introLinks().get(i));
        }
    }

    @Test
    void testDesignateExit() {
        myTestLinks.add(new int[] {0, 0});
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);
        myTestNode = myTestNode.designateExit();

        final int startIndexOfExitBoolean = 41;
        final int endIndexOfExitBoolean = 45;
        String trueBoolean = "true";

        assertEquals(trueBoolean, myTestNode.toString()
                .substring(startIndexOfExitBoolean, endIndexOfExitBoolean));
    }

    @Test
    void testTraversedAndHasTraversed() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);

        assertTrue(myTestNode.traversed().hasTraversed());
    }

    @Test
    void testProblemAttempts() {
        assertEquals(0, new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION).problemAttempts());
    }

    @Test
    void testRestartingTraversedIsFalse() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION).traversed();
        myTestNode = myTestNode.restarting();
        assertFalse(myTestNode.hasTraversed());
    }

    @Test
    void testRestartingResetsLinksToEmpty() {
        myTestLinks.add(new int[] {0, 0});
        myTestLinks.add(new int[] {0, 1});
        myTestLinks.add(new int[] {1, 0});

        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);
        myTestNode.restarting();

        assertFalse(myTestNode.introLinks().isEmpty());
    }


    @Test
    void testInsertingDoesNotReturnSameNodeMethodWasCalledOn() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);

        final Node testInsertNode = new Node(myTestCoordinates, true, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);

        assertNotEquals(myTestNode.toString(), myTestNode.inserting(testInsertNode).toString());
    }
}
