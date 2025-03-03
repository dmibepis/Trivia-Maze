package model;

import java.io.Serializable;

/**
 *  Defines the behaviors of a Trivia Question. The behaviors
 *  of a Trivia Question only involve getting information about
 *  it's state.
 *
 * @author Dylon Bernal
 */
public interface TriviaQuestion extends Serializable {
    String getQuestionType();
    String getQuestion();
    String getAnswer();
    String getQuestionAnswerChoices();
}
