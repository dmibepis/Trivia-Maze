package model;

/**
 *  Represents the default behaviors for a
 *  TriviaQuestion.
 *
 * @author Dylon Bernal
 * @version 0.1
 */
public abstract class AbstractTriviaQuestion implements ITriviaQuestion {
    private final String myQuestionType;
    private final String myQuestion;
    private final String myQuestionAnswerChoices;
    private final String myAnswer;


    protected AbstractTriviaQuestion(final String theQuestionType,
                                     final String theQuestion,
                                     final String theQuestionAnswerChoices,
                                     final String theAnswer) {
        myQuestionType = theQuestionType;
        myQuestion = theQuestion;
        myQuestionAnswerChoices = theQuestionAnswerChoices;
        myAnswer = theAnswer;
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
    public String getQuestionAnswerChoices() {
        return myQuestionAnswerChoices;
    }

    @Override
    public String getAnswer() {
        return myAnswer;
    }

    @Override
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
