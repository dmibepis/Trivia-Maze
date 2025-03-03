package model;

public class MockTriviaQ extends AbstractTriviaQuestion {
    protected MockTriviaQ(final String theQuestionType,
                          final String theQuestion,
                          final String theQuestionAnswerChoices,
                          final String theAnswer) {
        super(theQuestionType, theQuestion, theQuestionAnswerChoices, theAnswer);
    }
}
