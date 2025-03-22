package modelTest;

import model.ITriviaQuestion;
import model.TriviaQuestion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 *  Unit Tests for TriviaQuestion in model package.
 *
 * @author Dylon Bernal
 */
class TriviaQuestionTest {

    /** Question Type used for testing. */
    private static final String TEST_QUESTION_TYPE = "Multiple Choice";

    /** A question used for testing. */
    private static final String TEST_QUESTION =
            """
                Which civilization
                invented the wheel?
                """;

    /** The choices involved for the question used in testing. */
    private static final String TEST_QUESTION_ANSWER_CHOICES =
            """
                       A) Egyptians
                       B) Mesopotamians
                       C) Greeks
                       D) Chinese
                    """;

    /** The answer to the test question. */
    private static final String TEST_ANSWER = "B) Mesopotamians";

    /** A test trivia question's toString(). */
    private static final String TEST_TRIVIA_QUESTION_TO_STRING =
            "Question Type:\n" + TEST_QUESTION_TYPE
                    + "\nQuestion:\n" + TEST_QUESTION
                    + "\nQuestion with Answer Choices:\n" + TEST_QUESTION_ANSWER_CHOICES
                    + "\nAnswer:\n" + TEST_ANSWER;

    /** A test trivia question. */
    private static final ITriviaQuestion TEST_TRIVIA_QUESTION = new TriviaQuestion(TEST_QUESTION_TYPE,
            TEST_QUESTION, TEST_QUESTION_ANSWER_CHOICES, TEST_ANSWER);

    /** Used for constructor testing. */
    private static final String EMPTY_STRING = "";

    /** Repeated phrase for failed test messages
     *  involved in constructor tests. */
    private static final String FAILED_TEST_MESSAGE_ADDON_1 = " should be equal";

    /** Repeated phrase for failed test messages
     *  involved in constructor tests. */
    private static final String FAILED_TEST_MESSAGE_ADDON_2 = "NullPointerException should be thrown ";

    /** Repeated phrase for failed test messages
     *  involved in constructor tests. */
    private static final String FAILED_TEST_MESSAGE_ADDON_3 = "IllegalArgumentException should be thrown ";

    /** Tests first argument being null to constructor
     *  should not be allowed. */
    @Test
    void testConstructorFirstArgIsNull() {
        assertThrows(NullPointerException.class,
                () -> new TriviaQuestion(null, TEST_QUESTION,
                        TEST_QUESTION_ANSWER_CHOICES, TEST_ANSWER),
                FAILED_TEST_MESSAGE_ADDON_2 + "when first arg is null");
    }

    /** Tests second argument being null to constructor
     *  should not be allowed. */
    @Test
    void testConstructorSecondArgIsNull() {
        assertThrows(NullPointerException.class,
                () -> new TriviaQuestion(TEST_QUESTION_TYPE, null,
                        TEST_QUESTION_ANSWER_CHOICES, TEST_ANSWER),
                FAILED_TEST_MESSAGE_ADDON_2 + "when second arg is null");
    }

    /** Tests third argument being null to constructor
     *  should not be allowed. */
    @Test
    void testConstructorThirdArgIsNull() {
        assertThrows(NullPointerException.class,
                () -> new TriviaQuestion(TEST_QUESTION_TYPE, TEST_QUESTION,
                        null, TEST_ANSWER),
                FAILED_TEST_MESSAGE_ADDON_2 + "when third arg is null");
    }

    /** Tests fourth argument being null to constructor
     *  should not be allowed. */
    @Test
    void testConstructorFourthArgIsNull() {
        assertThrows(NullPointerException.class,
                () -> new TriviaQuestion(TEST_QUESTION_TYPE, TEST_QUESTION,
                        TEST_QUESTION_ANSWER_CHOICES, null),
                FAILED_TEST_MESSAGE_ADDON_2 + "when fourth arg is null");
    }

    /** Tests first argument being empty to constructor
     *  should not be allowed. */
    @Test
    void testConstructorFirstArgIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> new TriviaQuestion(EMPTY_STRING, TEST_QUESTION,
                        TEST_QUESTION_ANSWER_CHOICES, TEST_ANSWER),
                FAILED_TEST_MESSAGE_ADDON_3 + "when first arg is empty");
    }

    /** Tests second argument being empty to constructor
     *  should not be allowed. */
    @Test
    void testConstructorSecondArgIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> new TriviaQuestion(TEST_QUESTION_TYPE, EMPTY_STRING,
                        TEST_QUESTION_ANSWER_CHOICES, TEST_ANSWER),
                FAILED_TEST_MESSAGE_ADDON_3 + "when second arg is empty");
    }

    /** Tests third argument being empty to constructor
     *  should not be allowed. */
    @Test
    void testConstructorThirdArgIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> new TriviaQuestion(TEST_QUESTION_TYPE, TEST_QUESTION,
                        EMPTY_STRING, TEST_ANSWER),
                FAILED_TEST_MESSAGE_ADDON_3 + "when third arg is empty");
    }

    /** Tests fourth argument being empty to constructor
     *  should not be allowed. */
    @Test
    void testConstructorFourthArgIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> new TriviaQuestion(TEST_QUESTION_TYPE, TEST_QUESTION,
                        TEST_QUESTION_ANSWER_CHOICES, EMPTY_STRING),
                FAILED_TEST_MESSAGE_ADDON_3 + "when fourth arg is empty");
    }

    /** Tests if getQuestionType()
     *  returns the same type. */
    @Test
    void testGetQuestionType() {
        assertEquals(TEST_QUESTION_TYPE,
                TEST_TRIVIA_QUESTION.getQuestionType(),
                "question types" + FAILED_TEST_MESSAGE_ADDON_1);
    }

    /** Tests if getQuestionType()
     *  returns the same question. */
    @Test
    void testGetQuestion() {
        assertEquals(TEST_QUESTION,
                TEST_TRIVIA_QUESTION.getQuestion(),
                "questions" + FAILED_TEST_MESSAGE_ADDON_1);
    }

    /** Tests if getQuestionType()
     *  returns the same question
     *  answer choices. */
    @Test
    void testGetQuestionAnswerChoices() {
        assertEquals(TEST_QUESTION_ANSWER_CHOICES,
                TEST_TRIVIA_QUESTION.getQuestionAnswerChoices(),
                "question answer choices" + FAILED_TEST_MESSAGE_ADDON_1);
    }

    /** Tests if getQuestionType()
     *  returns the same answer. */
    @Test
    void testGetAnswer() {
        assertEquals(TEST_ANSWER,
                TEST_TRIVIA_QUESTION.getAnswer(),
                "answers" + FAILED_TEST_MESSAGE_ADDON_1);
    }


    /** Tests if the toString() output is
     * formatted correctly. */
    @Test
    void testToString() {
        assertEquals(TEST_TRIVIA_QUESTION_TO_STRING,
                TEST_TRIVIA_QUESTION.toString(),
                "TriviaQuestion toString() format should be (excluding spaces):\n"
                        + "Question Type: newline 'QuestionType' newline"
                        + "Question: newline 'Question' newline"
                        + "Question with Answer Choices: newline 'QuestionAnswerChoices' newline'"
                        + "Answer: newline 'Answer'");
    }
}