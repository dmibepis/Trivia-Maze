package modelTest;

import model.TQTypes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TQTypesTest {
    private static final String TQ_MULTIPLE_CHOICE = "Multiple Choice";

    private static final String TQ_TRUE_FALSE = "True/False";

    private static final String TQ_SHORT_ANSWER = "Short Answer";

    private static final String TQ_MOCK = "Mock";

    private static final String GET_QUESTION_TYPE_FAILED = "Trivia Question Type should be '";

    private static final String SINGLE_QUOTE = "'";

    @Test
    void testGetQuestionTypeMultipleChoice() {
        assertEquals(TQ_MULTIPLE_CHOICE,
                TQTypes.MULTIPLE_CHOICE.getQuestionType(),
                GET_QUESTION_TYPE_FAILED + TQ_MULTIPLE_CHOICE + SINGLE_QUOTE);
    }

    @Test
    void testGetQuestionTypeTrueFalse() {
        assertEquals(TQ_TRUE_FALSE,
                TQTypes.TRUE_FALSE.getQuestionType(),
                GET_QUESTION_TYPE_FAILED + TQ_TRUE_FALSE + SINGLE_QUOTE);
    }

    @Test
    void testGetQuestionTypeShortAnswer() {
        assertEquals(TQ_SHORT_ANSWER,
                TQTypes.SHORT_ANSWER.getQuestionType(),
                GET_QUESTION_TYPE_FAILED + TQ_SHORT_ANSWER + SINGLE_QUOTE);
    }

    @Test
    void testGetQuestionTypeMock() {
        assertEquals(TQ_MOCK,
                TQTypes.MOCK.getQuestionType(),
                GET_QUESTION_TYPE_FAILED + TQ_MOCK + SINGLE_QUOTE);
    }
}