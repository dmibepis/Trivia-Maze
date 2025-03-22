package modelTest;

import model.ScoreManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 *  Unit Tests for ScoreManager in model.
 *
 * @author Dylon Bernal
 */
public class ScoreManagerTest {

    /** Used for testing updateScore() */
    private static final boolean TEST_CORRECT_ANSWER = true;

    /** Used for testing updateScore() */
    private static final boolean TEST_INCORRECT_ANSWER = false;

    /** Used for testing updateScore() */
    private static final boolean TEST_CHEATS_OFF = false;

    /** Used for testing updateScore() */
    private static final boolean TEST_CHEATS_ON = true;

    /** Used for testing updateScore() */
    private static final long TEST_RESPONSE_TIME = 200;

    /** Used for testing updateScore() */
    private static final long TEST_MAX_TIME = 10000;

    /** Used for testing various scenarios of ScoreManager
     *  like when updating the score. */
    private ScoreManager myTestScoreManager;

    /** Allows for each new test to work with a new
     *  instance of ScoreManager */
    @BeforeEach
    void setUp() {
        myTestScoreManager = new ScoreManager();
    }

    /** Tests if adding a class as a property change listener
     *  is performed correctly, by checking if the class can
     *  receive a fired event from a method of ScoreManager.*/
    @Test
    void testAddPropertyChangeListener() {
        TestListener testPropertyListener = new TestListener();

        testAddListenerToFireEvent(myTestScoreManager, testPropertyListener);

        assertTrue(testPropertyListener.getMyEventReceived());
    }

    /** Tests updating the score when the answer is
     *  correct, but the cheats are off. */
    @Test
    void testUpdateScoreWhenOnWinStreakButCorrectAnswerWithCheatsOff() {
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);

        assertTrue(myTestScoreManager.getMaxStreak() > 0);
        assertTrue(myTestScoreManager.getScore() > 0);
    }

    /** Tests updating the score when the answer is
     *  incorrect, but the cheats are on. */
    @Test
    void testUpdateScoreWhenOnWinStreakButIncorrectAnswerWithCheatsOn() {
        myTestScoreManager.updateScore(TEST_INCORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_ON);
        myTestScoreManager.updateScore(TEST_INCORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_ON);
        myTestScoreManager.updateScore(TEST_INCORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_ON);

        assertTrue(myTestScoreManager.getMaxStreak() > 0);
        assertTrue(myTestScoreManager.getScore() > 0);
    }

    /** Tests updating the score when the answer is
     *  correct and the cheats are on. */
    @Test
    void testUpdateScoreWhenOnWinStreakButCorrectAnswerWithCheatsOn() {
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_ON);
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_ON);
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_ON);

        assertTrue(myTestScoreManager.getMaxStreak() > 0);
        assertTrue(myTestScoreManager.getScore() > 0);
    }

    /** Tests updating the score when the answer is
     *  incorrect and the cheats are off. */
    @Test
    void testUpdateScoreWhenOnWinStreakButIncorrectAnswerWithCheatsOff() {
        myTestScoreManager.updateScore(TEST_INCORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);
        myTestScoreManager.updateScore(TEST_INCORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);
        myTestScoreManager.updateScore(TEST_INCORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);

        assertEquals(0, myTestScoreManager.getMaxStreak());
        assertEquals(0, myTestScoreManager.getScore());
    }

    /** Tests resetting the score when on a win streak. */
    @Test
    void testResetScoreWhenOnWinStreak() {
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);
        myTestScoreManager.updateScore(TEST_CORRECT_ANSWER, TEST_RESPONSE_TIME, TEST_MAX_TIME, TEST_CHEATS_OFF);
        myTestScoreManager.resetScore();

        assertEquals(0, myTestScoreManager.getScore());
    }

    /** Tests resetting the score on no win streak. */
    @Test
    void testResetScoreWhenNoWinStreak() {
        myTestScoreManager.resetScore();
        assertEquals(0, myTestScoreManager.getScore());
    }


    /** Used for the testAddPropertyChangeListener().
     *  to add the TestListener class as a property
     *  change listener and calling the updateScore()
     *  on theScoreManager to fire an event. */
    private void testAddListenerToFireEvent(final ScoreManager theScoreManager,
                                            final TestListener theTestListener) {
        theScoreManager.addPropertyChangeListener(theTestListener);
        theScoreManager.updateScore(true, 0,
                0, false);

    }


    /** Used to test if this class is added properly as
     *  a property change listener by listening for an event,
     *  and in turn making myEventReceived true. */
    private static final class TestListener implements PropertyChangeListener {
        public boolean myEventReceived = false;

        public TestListener() {
            super();
        }

        public boolean getMyEventReceived() {
            return myEventReceived;
        }

        @Override
        public void propertyChange(final PropertyChangeEvent theEvent) {
            if ("SCORE_UPDATE".equals(theEvent.getPropertyName())) {
                myEventReceived = true;
            }
        }
    }
}
