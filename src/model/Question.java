package model;

import java.io.Serializable;

public class Question implements Serializable {
    private final String questionType;
    private final String questionText;
    private final String answer;

    public Question(String questionType, String questionText, String answer) {
        this.questionType = questionType;
        this.questionText = questionText;
        this.answer = answer;
    }
    
    public String getQuestionType() {
        return questionType;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getAnswer() {
        return answer;
    }

    public String getQuestionWithoutChoices() {
        int indexA = questionText.indexOf("A)");
        int indexDash = questionText.indexOf("-");

        int markerIndex = -1;
        if (indexA != -1 && indexDash != -1) {
            markerIndex = Math.min(indexA, indexDash);
        } else if (indexA != -1) {
            markerIndex = indexA;
        } else if (indexDash != -1) {
            markerIndex = indexDash;
        }

        if (markerIndex != -1) {
            return questionText.substring(0, markerIndex).trim();
        }
        return questionText.trim();
    }

    public String getAnswerChoices() {
        int questionMarkIndex = questionText.indexOf("?");
        if (questionMarkIndex != -1) {
            // Look for markers indicating the start of choices.
            int indexA = questionText.indexOf("A)", questionMarkIndex);
            int indexDash = questionText.indexOf("-", questionMarkIndex);
            int markerIndex = -1;
            if (indexA != -1 && indexDash != -1) {
                markerIndex = Math.min(indexA, indexDash);
            } else if (indexA != -1) {
                markerIndex = indexA;
            } else if (indexDash != -1) {
                markerIndex = indexDash;
            }
            if (markerIndex != -1) {
                return questionText.substring(markerIndex).trim();
            }
        }
        return "";
    }

    @Override
    public String toString() {
        return "Question Type: " + questionType + "\n" +
                "Question: " + questionText + "\n" +
                "Answer: " + answer;
    }
}
