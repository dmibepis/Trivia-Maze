package model;

/**
 *  Defines the behaviors of a Trivia Question. The behaviors
 *  of a Trivia Question only involve getting information about
 *  it's state.
 *
 * @author Dylon Bernal
 */
public interface TriviaQuestion {
    String getQuestionType();
    String getQuestion();
    String getAnswer();
    String getQuestionAnswerChoices();
}
