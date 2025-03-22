package view;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * MazeTriviaDisplay is responsible for displaying trivia questions for the Trivia Maze game.
 * It updates the UI based on the current trivia question, displays feedback,
 * and enables/disables input controls according to the game state.
 *
 * @author Eric Ryu, David Miller, Dylon Bernal
 * @version 0.1
 */
public class MazeTriviaDisplay extends JPanel implements PropertyChangeListener {
    /** The preferred dimensions for this display panel. */
    private static final Dimension DIMENSION = new Dimension(300,600);

    /** Group for multiple choice radio buttons. */
    private final ButtonGroup multipleChoiceGroup;
    /** Group for true/false radio buttons. */
    private final ButtonGroup trueFalseGroup;
    /** Button to submit the user's answer. */
    private final JButton submitButton;
    /** Label used to display feedback (correct/incorrect). */
    private final JLabel feedbackLabel;
    /** Label that displays the current trivia question. */
    private final JLabel questionLabel;
    /** Panel containing multiple choice options. */
    private final JPanel multipleChoicePanel;
    /** Panel containing true/false options. */
    private final JPanel trueFalsePanel;
    /** Radio button for the "True" option. */
    private final JRadioButton trueRadio;
    /** Radio button for the "False" option. */
    private final JRadioButton falseRadio;
    /** Radio button for option A in multiple choice questions. */
    private final JRadioButton optionA;
    /** Radio button for option B in multiple choice questions. */
    private final JRadioButton optionB;
    /** Radio button for option C in multiple choice questions. */
    private final JRadioButton optionC;
    /** Radio button for option D in multiple choice questions. */
    private final JRadioButton optionD;
    /** Text field for short answer questions. */
    private final JTextField shortAnswerField;

    /**
     * Constructs a MazeTriviaDisplay and initializes all UI components.
     *
     * @param theGameController the PropertyChangeController to register for updates.
     */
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

    /**
     * Disables all answer input controls to prevent further input.
     */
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

    /**
     * Enables all answer input controls.
     */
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

    /**
     * Handles property change events for updating the trivia display.
     *
     *@param theEvent the property change event.
     */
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

    /**
     * Updates the UI based on the current trivia question.
     * Displays the question and configures the appropriate answer controls
     * depending on the question type.
     *
     * @param theQuestion the current trivia question.
     */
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

    /**
     * Collects the user's input from the active answer controls and
     * sends it to the Maze model for processing.
     */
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
