package modelTest;

import model.QueryQA;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;


/**
 *  Unit Tests For QueryQA in model package.
 *
 * @author Dylon Bernal
 */
class QueryQATest {

    /** Holds the singleton instance of QueryQA for testing. */
    private static final QueryQA QUERY_QA_INSTANCE = QueryQA.getInstance();

    /** Tests if QueryQA is not instantiated through
     *  reflection. */
    @Test
    void testQueryQAIsSingletonThroughReflection() {
        try {
            Class<?> queryQAClass = Class.forName("model.QueryQA");
            Constructor<?> constructor = queryQAClass.getDeclaredConstructor();
            constructor.setAccessible(true);

            assertInstanceOf(QueryQA.class,
                    Objects.requireNonNull(
                            constructor.newInstance(), "instance was null"),
                    "new instance was created");

        } catch (final Exception theException) {
            assertInstanceOf(InvocationTargetException.class, theException);
        }
    }

    /** Tests if getInstance() is not instantiating a new
     *  QueryQA instance when called again. */
    @Test
    void testQueryQAIsSingletonThroughReferences() {
        final QueryQA queryQAInstance1 = QueryQA.getInstance();
        final QueryQA queryQAInstance2 = QueryQA.getInstance();

        assertEquals(queryQAInstance1,
                queryQAInstance2,
                "instances should be the same.");
    }

    /** Tests if queryRandomQuestion actually returns
     *  a trivia question by making sure non-nulls are
     *  returned from the getters. */
    @Test
    void testQueryRandomQuestion() {
        QUERY_QA_INSTANCE.queryRandomQuestion();
        assertNotNull(QUERY_QA_INSTANCE.getQuestionType());
        assertNotNull(QUERY_QA_INSTANCE.getQuestion());
        assertNotNull(QUERY_QA_INSTANCE.getQuestionChoices());
        assertNotNull(QUERY_QA_INSTANCE.getAnswer());
    }

    /** Tests if the questionType is not empty. */
    @Test
    void testGetQuestionTypeNotEmpty() {
        assertFalse(QUERY_QA_INSTANCE.getQuestionType().isEmpty());
    }

    /** Tests if the question is not empty. */
    @Test
    void testGetQuestionNotEmpty() {
        assertFalse(QUERY_QA_INSTANCE.getQuestion().isEmpty());
    }

    /** Tests if the question answer choices is not empty. */
    @Test
    void testGetQuestionChoicesNotEmpty() {
        assertFalse(QUERY_QA_INSTANCE.getQuestionChoices().isEmpty());
    }

    /** Tests if the answer is not empty. */
    @Test
    void testGetAnswerNotEmpty() {
        assertFalse(QUERY_QA_INSTANCE.getAnswer().isEmpty());
    }
}