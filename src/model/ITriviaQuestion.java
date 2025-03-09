package model;

import java.io.Serializable;

/**
 *  Defines the behaviors of a Trivia Question. The behaviors
 *  of a Trivia Question only involve getting information about
 *  it's state.
 *
 * @author Dylon Bernal
 */
public interface ITriviaQuestion extends Serializable {

    /** Gets the type of trivia question. */
    String getQuestionType();

    /** Gets the question of the trivia question itself. */
    String getQuestion();

    /** Gets the answer to the trivia question. */
    String getAnswer();

    /** Gets the choices involved, if any, of the trivia question. */
    String getQuestionAnswerChoices();
}
