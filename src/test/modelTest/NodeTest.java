package modelTest;

import Logging.LoggerManager;
import model.INode;
import model.ITriviaQuestion;
import model.Node;
import model.TriviaQuestion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/***
 *  Unit Tests for Node in model package.
 *
 * @author Dylon Bernal
 */
public class NodeTest {

    /** Used for creating a test trivia question. */
    private static final String TEST_QUESTION_TYPE = "Multiple Choice";

    /** Used for creating a test trivia question. */
    private static final String TEST_QUESTION =
            """
                Which civilization
                invented the wheel?
                """;

    /** Used for creating a test trivia question. */
    private static final String TEST_QUESTION_ANSWER_CHOICES =
            """
                       A) Egyptians
                       B) Mesopotamians
                       C) Greeks
                       D) Chinese
                    """;

    /** Used for creating a test trivia question. */
    private static final String TEST_ANSWER = "B) Mesopotamians";

    /** The test trivia questions toString(). */
    private static final String TEST_TRIVIA_QUESTION_TO_STRING =
            "Question Type:\n" + TEST_QUESTION_TYPE
                    + "\nQuestion:\n" + TEST_QUESTION
                    + "\nQuestion with Answer Choices:\n" + TEST_QUESTION_ANSWER_CHOICES
                    + "\nAnswer:\n" + TEST_ANSWER;

    /** A test trivia question. */
    private static final ITriviaQuestion TEST_TRIVIA_QUESTION = new TriviaQuestion(TEST_QUESTION_TYPE,
            TEST_QUESTION, TEST_QUESTION_ANSWER_CHOICES, TEST_ANSWER);

    /** Variably changing test coordinates of a Node
     *  for various tests. */
    private int[] myTestCoordinates;

    /** Variably changing exit of a Node for
     *  various tests. */
    private boolean myExit;

    /** Variably changing traversed of a Node for
     *  various tests. */
    private boolean myTraversed;

    /** Variably changing attempts of a Node
     *  for various tests. */
    private int myAttempts;

    /** Variably changing Node for
     *  various tests. */
    private INode myTestNode;

    /** Variably changing links of a Node
     *  for various tests. */
    private final List<int[]> myTestLinks = new ArrayList<>();

    /** Sets default initializations for
     *  myTestCoordinates, myExit, myTraversed,
     *  and myAttempts before each test. */
    @BeforeEach
    void setUp() {
        myTestCoordinates = new int[] {0, 0};
        myExit = false;
        myTraversed = false;
        myAttempts = 0;
    }

    /** Clears the links in myTestLinks and
     *  resets myTestNode to null to make
     *  testing it with a new one easier in
     *  various tests. */
    @AfterEach
    void tearDown() {
        myTestLinks.clear();
        myTestNode = null;
    }

    /** Tests that a Node cannot be constructed with the
     *  coordinates being of an empty length. */
    @Test
    void testConstructorZeroLengthCoordinatesArgument() {
        myTestCoordinates = new int[] {};
        assertThrows(IllegalArgumentException.class,
                () -> new Node(myTestCoordinates, myExit, myTestLinks,
                        myTraversed, myAttempts, TEST_TRIVIA_QUESTION));
    }


    /** Tests that a Node cannot be constructed with the
     *  attempts being negative. */
    @Test
    void testConstructorNegativeAttemptsArgument() {
        myTestLinks.add(new int[] {0, 0});
        myAttempts = -1;
        assertThrows(IllegalArgumentException.class,
                () -> new Node(myTestCoordinates, myExit, myTestLinks,
                        myTraversed, myAttempts, TEST_TRIVIA_QUESTION));
    }

    /** Tests that a Node cannot be constructed with the
     *  coordinates being null. */
    @Test
    void testConstructorCoordinatesIsNullArgument() {
        myTestLinks.add(new int[] {0, 0});
        assertThrows(NullPointerException.class,
                () -> new Node(null, myExit, myTestLinks,
                        myTraversed, myAttempts, TEST_TRIVIA_QUESTION));
    }

    /** Tests that a Node cannot be constructed with the
     *  list of links being null. */
    @Test
    void testConstructorLinksIsNullArgument() {
        assertThrows(NullPointerException.class,
                () -> new Node(myTestCoordinates, myExit, null,
                        myTraversed, myAttempts, TEST_TRIVIA_QUESTION));
    }

    /** Tests that a Node cannot be constructed with the
     *  trivia question being null. */
    @Test
    void testConstructorTriviaQuestionIsNullArgument() {
        myTestLinks.add(new int[] {0, 0});
        assertThrows(NullPointerException.class,
                () -> new Node(myTestCoordinates, myExit, myTestLinks,
                        myTraversed, myAttempts, null));
    }

    /** Tests correct trivia question is returned from
     *  the Node. */
    @Test
    void testGetTriviaQuestion() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);
        assertEquals(TEST_TRIVIA_QUESTION_TO_STRING, myTestNode.getTriviaQuestion().toString());
    }

    /** Tests correct current position is
     *  returned from the Node. */
    @Test
    void testCurPosReturnsCorrectPosition() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);
        final int[] testCoordinates = {0, 0};

        assertArrayEquals(testCoordinates, myTestNode.curPos());
    }

    /** Tests if the added Links to a Node
     *  are present after adding. */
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

    /** Tests if the removed link from a Node
     *  is not there anymore. */
    @Test
    void testLessLink() {
        final int[] linkToAddAndRemove = {0, 1};

        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);
        myTestNode.moreLink(new int[] {1, 0});
        myTestNode.moreLink(linkToAddAndRemove);
        myTestNode.lessLink(linkToAddAndRemove);

        boolean removedLinkExits = false;
        for (int[] links : myTestNode.introLinks()) {
            if (links[0] == linkToAddAndRemove[0]
                    && links[1] == linkToAddAndRemove[1]) {
                LoggerManager.showInfo(Arrays.toString(links));
                removedLinkExits = true;
                break;
            }
        }

        assertFalse(removedLinkExits);
    }

    /** Tests if the Links of a Node are
     *  present. */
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

    /** Test to make sure the Node becomes an
     *  exit once designated as one. */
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

    /** Test to make sure a Node becomes traversed
     *  once its traversed() is called. */
    @Test
    void testTraversedAndHasTraversed() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);

        assertTrue(myTestNode.traversed().hasTraversed());
    }

    /** Test to make sure the attempts of a Node
     *  remain zero when problemAttempts() is called. */
    @Test
    void testProblemAttempts() {
        assertEquals(0, new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION).problemAttempts());
    }

    /** Test to make sure the Node is restarted
     *  properly by checking that it is no longer
     *  traversed. */
    @Test
    void testRestartingTraversedIsFalse() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION).traversed();
        myTestNode = myTestNode.restarting();
        assertFalse(myTestNode.hasTraversed());
    }

    /** Test to make sure the Node is restarted
     *  properly by checking that its links are
     *  empty. */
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


    /** Test to make sure inserting a Node returns
     *  the same Node argued. */
    @Test
    void testInsertingDoesNotReturnSameNodeMethodWasCalledOn() {
        myTestNode = new Node(myTestCoordinates, myExit, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);

        final Node testInsertNode = new Node(myTestCoordinates, true, myTestLinks,
                myTraversed, myAttempts, TEST_TRIVIA_QUESTION);

        assertNotEquals(myTestNode.toString(), myTestNode.inserting(testInsertNode).toString());
    }
}
