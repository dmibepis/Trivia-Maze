package modelTest;

import model.ITriviaQuestion;
import model.TriviaQuestionFactory;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 *  Unit Tests for TriviaQuestionFactory in model package.
 *
 * @author Dylon Bernal
 */
public class TriviaQuestionFactoryTest {

    /** Used for storing unique trivia question. */
    private static final Set<ITriviaQuestion> TRIVIA_QUESTION_SET = new HashSet<>();

    /** Tests that createRandomTriviaQuestion will
     *  produce truly random trivia questions. */
    @Test
    void testCreateRandomTriviaQuestionIsRandom() {
        final int GENERATE = 50;
        final int uniqueTriviaQuestionsInSetTolerance = 45;
        for (int i = 0; i < GENERATE; i++) {
            TRIVIA_QUESTION_SET.add(TriviaQuestionFactory.createRandomTriviaQuestion());
        }

        assertTrue(TRIVIA_QUESTION_SET.size() >= uniqueTriviaQuestionsInSetTolerance);
    }
}
