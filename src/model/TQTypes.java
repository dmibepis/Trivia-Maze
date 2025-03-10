package model;

/**
 *  Constants represent the types of trivia
 *  questions.
 *
 * @author Dylon Bernal
 * @version 0.1
 */
public enum TQTypes {

    /** A type of trivia question where there
     *  four choices A-D. */
    MULTIPLE_CHOICE("Multiple Choice"),

    /** A type of trivia question where there are two
     *  choices true or false. */
    TRUE_FALSE("True/False"),

    /** A type of trivia question where there is a
     *  blank field the user types into for providing
     *  the answer. */
    SHORT_ANSWER("Short Answer"),

    /** Used to fill arguments to make a MockTriviaQ. */
    MOCK("Mock");

    /** holds the constants trivia question type. */
    private final String myQuestionType;

    /** Constructs constant with a given question
     * type */
    TQTypes(final String theQuestionType) {
        myQuestionType = theQuestionType;
    }

    /** Gets the trivia question type. */
    public String getQuestionType() {
        return myQuestionType;
    }
}
