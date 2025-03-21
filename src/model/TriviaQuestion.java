package model;

import java.util.Objects;

/**
 *  Represents a trivia question that has a type
 *  (e.g. True/False, Multiple Choice etc.), a question,
 *  choices if any (e.g. multiple choice have choices A-D),
 *  and an answer.
 *
 * @author Dylon Bernal
 * @version 0.1
 */
public class TriviaQuestion implements ITriviaQuestion {

    /** Error message when trivia question type was null. */
    private static final String QUESTION_TYPE_WAS_NULL = "question type was null.";

    /** Error message when trivia question type was null. */
    private static final String QUESTION_WAS_NULL = "question was null.";

    /** Error message when trivia question type was null. */
    private static final String QUESTION_ANSWER_CHOICES_WAS_NULL = "question answer choices was null.";

    /** Error message when trivia question type was null. */
    private static final String ANSWER_WAS_NULL = "answer was null.";

    /** Holds this trivia questions type. */
    private final String myQuestionType;

    /** Holds this trivia questions actual question. */
    private final String myQuestion;

    /** Holds this trivia questions answer choices.*/
    private final String myQuestionAnswerChoices;

    /** Holds this trivia questions answer. */
    private final String myAnswer;

    /**
     * Constructs a TriviaQuestion with the specified type, question text, answer choices, and answer.
     *
     * @param theQuestionType the type of the trivia question.
     * @param theQuestion the actual trivia question text.
     * @param theQuestionAnswerChoices the answer choices for the question.
     * @param theAnswer the correct answer to the question.
     * @throws NullPointerException if any parameter is null.
     * @throws IllegalArgumentException if any parameter is empty.
     */
    public TriviaQuestion(final String theQuestionType,
                          final String theQuestion,
                          final String theQuestionAnswerChoices,
                          final String theAnswer) {
        checkConstructorArguments(Objects.requireNonNull(theQuestionType, QUESTION_TYPE_WAS_NULL),
                Objects.requireNonNull(theQuestion, QUESTION_WAS_NULL),
                Objects.requireNonNull(theQuestionAnswerChoices, QUESTION_ANSWER_CHOICES_WAS_NULL),
                Objects.requireNonNull(theAnswer, ANSWER_WAS_NULL));
        myQuestionType = theQuestionType;
        myQuestion = theQuestion;
        myQuestionAnswerChoices = theQuestionAnswerChoices;
        myAnswer = theAnswer;
    }

    /**
     * Retrieves the type of this trivia question.
     *
     * @return the question type.
     */
    @Override
    public String getQuestionType() {
        return myQuestionType;
    }

    /**
     * Retrieves the text of this trivia question.
     *
     * @return the trivia question text.
     */
    @Override
    public String getQuestion() {
        return myQuestion;
    }

    /**
     * Retrieves the correct answer for this trivia question.
     *
     * @return the correct answer.
     */
    @Override
    public String getAnswer() {
        return myAnswer;
    }

    /**
     * Retrieves the answer choices for this trivia question.
     *
     * @return the answer choices as a String.
     */
    @Override
    public String getQuestionAnswerChoices() {
        return myQuestionAnswerChoices;
    }

    /**
     * Returns a String representation of this trivia question, including its type,
     * question, answer choices, and answer.
     *
     * @return a formatted String containing all details of the trivia question.
     */
    @Override
    public String toString() {
        return "Question Type:" + '\n' + myQuestionType +
                '\n' +
                "Question:" + '\n' + myQuestion +
                '\n' +
                "Question with Answer Choices:" + '\n' + myQuestionAnswerChoices +
                '\n' +
                "Answer:" + '\n' + myAnswer;
    }

    /**
     * Checks that all constructor arguments are non-empty strings.
     *
     * @param theQuestionType the question type to check.
     * @param theQuestion the question text to check.
     * @param theQuestionAnswerChoices the answer choices to check.
     * @param theAnswer the answer to check.
     * @throws IllegalArgumentException if any of the parameters are empty.
     */
    private void checkConstructorArguments(final String theQuestionType,
                                           final String theQuestion,
                                           final String theQuestionAnswerChoices,
                                           final String theAnswer) {
        final String exceptionMessage = "The trivia questions type, " +
                "question, answer choices, or the answer was empty.";
        if (theQuestionType.isEmpty()
                || theQuestion.isEmpty()
                || theQuestionAnswerChoices.isEmpty()
                || theAnswer.isEmpty()) {
            throw new IllegalArgumentException(exceptionMessage);
        }
    }
}
