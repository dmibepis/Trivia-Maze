package model;

/**
 *  Factory Class to Primarily produce a random
 *  TriviaQuestion.
 *
 * @author Dylon Bernal
 * @version 0.1
 */
public final class TriviaQuestionFactory  {

    /**
     *  Creates a random trivia question.
     *
     * @param theQueryQAInstance the reference to a QueryQA instance.
     * @return a random trivia question type.
     */
    public static ITriviaQuestion createRandomTriviaQuestion(final QueryQA theQueryQAInstance) {
        return new TriviaQuestion(theQueryQAInstance.getQuestionType(),
                theQueryQAInstance.getQuestion(),
                theQueryQAInstance.getQuestionChoices(),
                theQueryQAInstance.getAnswer());
    }
}
