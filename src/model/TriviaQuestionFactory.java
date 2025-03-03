package model;

/**
 *  Factory Class to Primarily produce a random
 *  TriviaQuestion.
 *
 * @author Dylon Bernal
 * @version 0.1
 */
public final class TriviaQuestionFactory {

    private static final String QUESTION_TYPE_1 = "Multiple Choice";

    private static final String QUESTION_TYPE_2 = "True/False";

    private static final String QUESTION_TYPE_3 = "Short Answer";

    private static final String MOCK_STATEMENT = "THIS IS A MOCK";

    public static TriviaQuestion createRandomTriviaQuestion(final QueryQA theQueryQAInstance) {
        TriviaQuestion triviaQuestion = new MockTriviaQ(MOCK_STATEMENT,
                MOCK_STATEMENT,
                MOCK_STATEMENT,
                MOCK_STATEMENT);
        final String questionType = theQueryQAInstance.getMyQuestionType();

        theQueryQAInstance.printTable();

        triviaQuestion = switch (questionType) {
            case QUESTION_TYPE_1 -> new TriviaQMultipleChoice(questionType,
                    theQueryQAInstance.getMyQuestion(),
                    theQueryQAInstance.getQuestionChoices(),
                    theQueryQAInstance.getMyAnswer());
            case QUESTION_TYPE_2 -> new TriviaQTrueFalse(questionType,
                    theQueryQAInstance.getMyQuestion(),
                    theQueryQAInstance.getQuestionChoices(),
                    theQueryQAInstance.getMyAnswer());
            case QUESTION_TYPE_3 -> new TriviaQShortAnswer(questionType,
                    theQueryQAInstance.getMyQuestion(),
                    theQueryQAInstance.getQuestionChoices(),
                    theQueryQAInstance.getMyAnswer());
            default -> triviaQuestion;
        };

        return triviaQuestion;
    }
}
