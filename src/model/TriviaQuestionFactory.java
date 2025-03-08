package model;

/**
 *  Factory Class to Primarily produce a random
 *  TriviaQuestion.
 *
 * @author Dylon Bernal
 * @version 0.1
 */
public final class TriviaQuestionFactory {

    /**
     *  Creates a random trivia question.
     *
     * @param theQueryQAInstance the reference to a QueryQA instance.
     * @return a random trivia question type.
     */
    public static ITriviaQuestion createRandomTriviaQuestion(final QueryQA theQueryQAInstance) {
        ITriviaQuestion triviaQuestion = new MockTriviaQ(TQTypes.MOCK.getQuestionType(),
                TQTypes.MOCK.getQuestionType(),
                TQTypes.MOCK.getQuestionType(),
                TQTypes.MOCK.getQuestionType());
        final String questionType = theQueryQAInstance.getQuestionType();

        if (questionType.equals(TQTypes.MULTIPLE_CHOICE.getQuestionType())) {
            triviaQuestion = new TriviaQMultipleChoice(questionType,
                    theQueryQAInstance.getQuestion(),
                    theQueryQAInstance.getQuestionChoices(),
                    theQueryQAInstance.getAnswer());
        } else if (questionType.equals(TQTypes.TRUE_FALSE.getQuestionType())) {
            triviaQuestion = new TriviaQTrueFalse(questionType,
                    theQueryQAInstance.getQuestion(),
                    theQueryQAInstance.getQuestionChoices(),
                    theQueryQAInstance.getAnswer());
        } else if (questionType.equals(TQTypes.SHORT_ANSWER.getQuestionType())) {
            triviaQuestion = new TriviaQShortAnswer(questionType,
                    theQueryQAInstance.getQuestion(),
                    theQueryQAInstance.getQuestionChoices(),
                    theQueryQAInstance.getAnswer());
        }

        return triviaQuestion;
    }
}
