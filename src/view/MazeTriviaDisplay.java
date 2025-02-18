package view;

import model.QueryQA;
import model.PropertyChangeController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class MazeTriviaDisplay extends JPanel implements PropertyChangeListener {
    private static final Dimension DIMENSION = new Dimension(600,600);

    private final QueryQA queryQA;
    private final JLabel questionLabel;
    private final JTextField answerField;
    private final JButton submitButton;
    private final JLabel feedbackLabel;

    public MazeTriviaDisplay(PropertyChangeController gameController) {
        queryQA = QueryQA.getInstance();

        setPreferredSize(new Dimension(300, 600));

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        gameController.addPropertyChangeListener(this);

        // UI Components
        questionLabel = new JLabel("Move to a room to get a trivia question!", SwingConstants.CENTER);
        answerField = new JTextField();
        submitButton = new JButton("Submit");
        feedbackLabel = new JLabel("", SwingConstants.CENTER);

        // Button Listeners
        submitButton.addActionListener(e -> submitAnswer());

        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        answerField.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(20));
        add(questionLabel);
        add(Box.createVerticalStrut(10));
        add(answerField);
        add(Box.createVerticalStrut(10));
        add(submitButton);
        add(Box.createVerticalStrut(10));
        add(feedbackLabel);
    }

    // Listen for "QUESTION_DISPLAY" event
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("QUESTION_DISPLAY".equals(evt.getPropertyName())) {
            queryQA.queryRandom();
            questionLabel.setText(queryQA.getQuestion());
            answerField.setText("");
            feedbackLabel.setText("");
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

    // Collects input and sends it to Maze for processing
    private void submitAnswer() {
        String userAnswer = answerField.getText().trim();
        firePropertyChange("TRIVIA_ANSWER", null, userAnswer);
    }
}
