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

    /** Holds this trivia questions type. */
    private final String myQuestionType;

    /** Holds this trivia questions actual question. */
    private final String myQuestion;

    /** Holds this trivia questions answer choices.*/
    private final String myQuestionAnswerChoices;

    /** Holds this trivia questions answer. */
    private final String myAnswer;


    public TriviaQuestion(final String theQuestionType,
                          final String theQuestion,
                          final String theQuestionAnswerChoices,
                          final String theAnswer) {
        myQuestionType = Objects.requireNonNull(theQuestionType);
        myQuestion = Objects.requireNonNull(theQuestion);
        myQuestionAnswerChoices = Objects.requireNonNull(theQuestionAnswerChoices);
        myAnswer = Objects.requireNonNull(theAnswer);
    }

    @Override
    public String getQuestionType() {
        return myQuestionType;
    }

    @Override
    public String getQuestion() {
        return myQuestion;
    }

    @Override
    public String getAnswer() {
        return myAnswer;
    }

    @Override
    public String getQuestionAnswerChoices() {
        return myQuestionAnswerChoices;
    }

    public String toString() {
        return new StringBuilder("Question Type:").append('\n').append(myQuestionType)
                .append('\n')
                .append("Question:").append('\n').append(myQuestion)
                .append('\n')
                .append("Question with Answer Choices:").append('\n').append(myQuestionAnswerChoices)
                .append('\n')
                .append("Answer:").append('\n').append(myAnswer).toString();
    }
}
