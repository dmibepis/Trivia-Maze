package model;

/**
 *  Factory Class to Primarily produce a random
 *  TriviaQuestion.
 *
 * @author Dylon Bernal
 * @version 0.1
 */
public final class TriviaQuestionFactory  {

    /** Holds the singleton instance of QueryQa. */
    private static final QueryQA QUERYQA = QueryQA.getInstance();

    private TriviaQuestionFactory() {
        super();
    }

    /**
     *  Creates a random trivia question.
     *
     * @return a random trivia question.
     */
    public static ITriviaQuestion createRandomTriviaQuestion() {
        QUERYQA.queryRandomQuestion();
        return new TriviaQuestion(QUERYQA.getQuestionType(),
                QUERYQA.getQuestion(),
                QUERYQA.getQuestionChoices(),
                QUERYQA.getAnswer());
    }
}
