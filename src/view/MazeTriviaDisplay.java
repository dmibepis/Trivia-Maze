package view;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Random;

public class MazeTriviaDisplay extends JPanel implements PropertyChangeListener {
    private static final Dimension DIMENSION = new Dimension(300,600);


    private final JLabel questionLabel;
    private final JTextField shortAnswerField;
    private final JButton submitButton;
    private final JLabel feedbackLabel;
    private final JPanel trueFalsePanel;
    private final JRadioButton trueRadio;
    private final JRadioButton falseRadio;
    private final ButtonGroup trueFalseGroup;
    private final JPanel multipleChoicePanel;
    private final JRadioButton optionA;
    private final JRadioButton optionB;
    private final JRadioButton optionC;
    private final JRadioButton optionD;
    private final ButtonGroup multipleChoiceGroup;


    public MazeTriviaDisplay(final PropertyChangeController theGameController) {
        setPreferredSize(DIMENSION);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        theGameController.addPropertyChangeListener(this);

        questionLabel = new JLabel("Move to a room to get a trivia question!", SwingConstants.CENTER);
        submitButton = new JButton("Submit");
        feedbackLabel = new JLabel("", SwingConstants.CENTER);
        submitButton.addActionListener(e -> submitAnswer());

        shortAnswerField = new JTextField();
        shortAnswerField.setMaximumSize(new Dimension(250, 30));
        shortAnswerField.setAlignmentX(Component.CENTER_ALIGNMENT);

        trueFalsePanel = new JPanel();
        trueFalsePanel.setLayout(new BoxLayout(trueFalsePanel, BoxLayout.Y_AXIS));
        trueFalsePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        trueRadio = new JRadioButton("True");
        falseRadio = new JRadioButton("False");
        trueFalseGroup = new ButtonGroup();
        trueFalseGroup.add(trueRadio);
        trueFalseGroup.add(falseRadio);
        trueFalsePanel.add(trueRadio);
        trueFalsePanel.add(falseRadio);

        multipleChoicePanel = new JPanel();
        multipleChoicePanel.setLayout(new BoxLayout(multipleChoicePanel, BoxLayout.Y_AXIS));
        multipleChoicePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        optionA = new JRadioButton("A)");
        optionB = new JRadioButton("B)");
        optionC = new JRadioButton("C)");
        optionD = new JRadioButton("D)");
        multipleChoiceGroup = new ButtonGroup();
        multipleChoiceGroup.add(optionA);
        multipleChoiceGroup.add(optionB);
        multipleChoiceGroup.add(optionC);
        multipleChoiceGroup.add(optionD);

        multipleChoicePanel.add(optionA);
        multipleChoicePanel.add(optionB);
        multipleChoicePanel.add(optionC);
        multipleChoicePanel.add(optionD);

        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        shortAnswerField.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(20));
        add(questionLabel);
        add(Box.createVerticalStrut(10));
        add(shortAnswerField);
        add(trueFalsePanel);
        add(multipleChoicePanel);
        add(Box.createVerticalStrut(10));
        add(submitButton);
        add(Box.createVerticalStrut(10));
        add(feedbackLabel);

        // Initially hide T/F and MC panels
        trueFalsePanel.setVisible(false);
        multipleChoicePanel.setVisible(false);
        shortAnswerField.setVisible(false);
    }
    private void disableAnswerControls() {
        submitButton.setEnabled(false);
        shortAnswerField.setEnabled(false);
        trueRadio.setEnabled(false);
        falseRadio.setEnabled(false);
        optionA.setEnabled(false);
        optionB.setEnabled(false);
        optionC.setEnabled(false);
        optionD.setEnabled(false);
    }
    private void enableAnswerControls() {
        submitButton.setEnabled(true);
        shortAnswerField.setEnabled(true);
        trueRadio.setEnabled(true);
        falseRadio.setEnabled(true);
        optionA.setEnabled(true);
        optionB.setEnabled(true);
        optionC.setEnabled(true);
        optionD.setEnabled(true);
    }

    // Listen for "QUESTION_DISPLAY" event
    @Override
    public void propertyChange(PropertyChangeEvent theEvent) {
        if ("QUESTION_DISPLAY".equals(theEvent.getPropertyName())) {
            final ITriviaQuestion currentITriviaQuestion = Maze.getInstance().getCurrentTriviaQuestion();
            feedbackLabel.setText("");
            updateUIForQuestion(currentITriviaQuestion);
            // Clear any previous answers.
            shortAnswerField.setText("");
            trueFalseGroup.clearSelection();
            multipleChoiceGroup.clearSelection();
        }
        else if ("TRIVIA_FEEDBACK".equals(theEvent.getPropertyName())) {
            boolean correct = (boolean) theEvent.getNewValue();
            if (correct) {
                feedbackLabel.setText("Correct! Moving to next room...");
            } else {
                feedbackLabel.setText("Wrong! Choose a different path.");
                disableAnswerControls();
            }
        }
    }

    private void updateUIForQuestion(final ITriviaQuestion theQuestion) {
        shortAnswerField.setVisible(false);
        trueFalsePanel.setVisible(false);
        multipleChoicePanel.setVisible(false);

        enableAnswerControls();

        String questionType = theQuestion.getQuestionType();
        String pureQuestion = theQuestion.getQuestion();

        String htmlWrappedQuestion = "<html>"
                + "<div style='width:200px; text-align:center;'>"
                + pureQuestion
                + "</div>"
                + "</html>";


        switch (questionType) {
            case "Short Answer" -> {
                shortAnswerField.setVisible(true);
                questionLabel.setText(htmlWrappedQuestion);
            }
            case "True/False" -> {
                trueFalsePanel.setVisible(true);
                questionLabel.setText(htmlWrappedQuestion);
            }
            case "Multiple Choice" -> {
                multipleChoicePanel.setVisible(true);
                questionLabel.setText(htmlWrappedQuestion);
                String[] choices = theQuestion.getQuestionAnswerChoices().split("\\n");
                if (choices.length > 0) {
                    optionA.setText(choices[0].trim());
                }
                if (choices.length > 1) {
                    optionB.setText(choices[1].trim());
                }
                if (choices.length > 2) {
                    optionC.setText(choices[2].trim());
                }
                if (choices.length > 3) {
                    optionD.setText(choices[3].trim());
                }
            }
        }
        revalidate();
        repaint();
    }

    // Collects input and sends it to Maze for processing
    private void submitAnswer() {
        String userAnswer = "";

        if (shortAnswerField.isVisible()) {
            userAnswer = shortAnswerField.getText().trim();

        } else if (trueFalsePanel.isVisible()) {
            if (trueRadio.isSelected()) {
                userAnswer = "True";
            } else {
                userAnswer = "False";
            }

        } else if (multipleChoicePanel.isVisible()) {
            if (optionA.isSelected()) {
                userAnswer = optionA.getText();
            } else if (optionB.isSelected()) {
                userAnswer = optionB.getText();
            } else if (optionC.isSelected()) {
                userAnswer = optionC.getText();
            } else {
                userAnswer = optionD.getText();
            }
        }

        // Fire the user's answer to the controller
        Maze.getInstance().processTriviaAnswer(userAnswer);
    }
}
