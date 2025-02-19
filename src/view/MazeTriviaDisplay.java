package view;

import model.QueryQA;
import model.PropertyChangeController;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class MazeTriviaDisplay extends JPanel implements PropertyChangeListener {
    private static final Dimension DIMENSION = new Dimension(600,600);

    private final QueryQA queryQA;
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


    public MazeTriviaDisplay(PropertyChangeController gameController) {
        queryQA = QueryQA.getInstance();

        setPreferredSize(new Dimension(300, 600));

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        gameController.addPropertyChangeListener(this);

        // UI Components
        questionLabel = new JLabel("Move to a room to get a trivia question!", SwingConstants.CENTER);
        submitButton = new JButton("Submit");
        feedbackLabel = new JLabel("", SwingConstants.CENTER);
        // Button Listeners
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

    // Listen for "QUESTION_DISPLAY" event
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("QUESTION_DISPLAY".equals(evt.getPropertyName())) {
            queryQA.queryRandom();
            String fullQuestion = queryQA.getQuestion();
            feedbackLabel.setText("");
            String questionType = QueryQA.getInstance().getQuestionType();
            System.out.print(questionType);
            if ("Multiple Choice".equals(questionType)) {
                fullQuestion = QueryQA.stripQuestionTypePrefix(fullQuestion, questionType);
            }
            questionLabel.setText(fullQuestion);

            // Clear All Answers
            shortAnswerField.setText("");
            trueFalseGroup.clearSelection();
            multipleChoiceGroup.clearSelection();

            updateUIForQuestionType(questionType);

        }
        else if ("TRIVIA_FEEDBACK".equals(evt.getPropertyName())) {
            boolean correct = (boolean) evt.getNewValue();
            if (correct) {
                feedbackLabel.setText("Correct! Moving to next room...");
            } else {
                feedbackLabel.setText("Wrong! Try again.");
            }
        }
    }

    private void updateUIForQuestionType(String questionType) {
        shortAnswerField.setVisible(false);
        trueFalsePanel.setVisible(false);
        multipleChoicePanel.setVisible(false);

        if ("Short Answer".equals(questionType)) {
            shortAnswerField.setVisible(true);
        } else if ("True/False".equals(questionType)) {
            trueFalsePanel.setVisible(true);
        } else if ("Multiple Choice".equals(questionType)) {
            multipleChoicePanel.setVisible(true);

            String rawQuestion = queryQA.getQuestion();
            String[] lines = rawQuestion.split("\\n");
            StringBuilder questionOnlyBuilder = new StringBuilder();
            String aOption = "";
            String bOption = "";
            String cOption = "";
            String dOption = "";

            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.startsWith("A)")) {
                    aOption = trimmed;
                } else if (trimmed.startsWith("B)")) {
                    bOption = trimmed;
                } else if (trimmed.startsWith("C)")) {
                    cOption = trimmed;
                } else if (trimmed.startsWith("D)")) {
                    dOption = trimmed;
                } else {
                    questionOnlyBuilder.append(trimmed).append(" ");
                }
            }
            questionLabel.setText(questionOnlyBuilder.toString().trim());
            optionA.setText(!aOption.isEmpty() ? aOption : "A)");
            optionB.setText(!bOption.isEmpty() ? bOption : "B)");
            optionC.setText(!cOption.isEmpty() ? cOption : "C)");
            optionD.setText(!dOption.isEmpty() ? dOption : "D)");
        } else {
            shortAnswerField.setVisible(true);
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
            } else if (falseRadio.isSelected()) {
                userAnswer = "False";
            }

        } else if (multipleChoicePanel.isVisible()) {
            if (optionA.isSelected()) {
                userAnswer = optionA.getText();
            } else if (optionB.isSelected()) {
                userAnswer = optionB.getText();
            } else if (optionC.isSelected()) {
                userAnswer = optionC.getText();
            } else if (optionD.isSelected()) {
                userAnswer = optionD.getText();
            }
        }

        // Fire the user's answer to the controller
        firePropertyChange("TRIVIA_ANSWER", null, userAnswer);
    }
}
