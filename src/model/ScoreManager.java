package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;

/**
 * ScoreManager is responsible for maintaining and updating the score and streak
 * for the Trivia Maze game. It fires property change events when the score is updated,
 * so that other components can update accordingly.
 *
 * @author Eric Ryu
 * @version 0.1
 */
public class ScoreManager implements Serializable {
    /** The current score for the game. */
    private int myScore;
    /** The current streak of consecutive correct answers. */
    private int myStreak;
    /** The maximum streak achieved during the game. */
    private int myMaxStreak;
    /** Support for property change events to notify listeners when the score changes. */
    private final PropertyChangeSupport myPCS;

    /**
     * Constructs a ScoreManager instance.
     */
    public ScoreManager() {
        myPCS = new PropertyChangeSupport(this);
        resetScore();
    }

    /**
     * Adds a PropertyChangeListener to this ScoreManager.
     *
     * @param listener the listener to add.
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        myPCS.addPropertyChangeListener(listener);
    }

    /**
     * Returns the current score.
     *
     * @return the current score.
     */
    public int getScore() {
        return myScore;
    }
    /**
     * Returns the maximum streak achieved.
     *
     * @return the maximum streak.
     */
    public int getMaxStreak() {
        return myMaxStreak;
    }

    /**
     * Updates the score based on the correctness of the answer, the response time,
     * the maximum time allowed for a full bonus, and whether cheat mode is enabled.
     *
     * @param correct true if the answer was correct.
     * @param responseTime the time (in milliseconds) taken to answer the question.
     * @param maxTime the maximum time (in milliseconds) allowed for a full bonus.
     * @param myCheats true if cheat mode is enabled.
     */
    public void updateScore(boolean correct, long responseTime, long maxTime, boolean myCheats) {
        int oldScore = myScore;
        if (correct || myCheats) {
            myStreak++;
            if (myStreak > myMaxStreak) {
                myMaxStreak = myStreak;
            }
            double timeBonus = 1 + ((maxTime - responseTime) / (double) maxTime);
            // Calculate points with bonus.
            int streakBonus = 10 * myStreak;
            int points = (int)(100 * timeBonus) + streakBonus;
            myScore += points;
        } else {
            myStreak = 0;
        }
        myPCS.firePropertyChange("SCORE_UPDATE", oldScore, myScore);
    }

    /**
     * Resets the score, current streak, and maximum streak to zero,
     * and fires a SCORE_UPDATE property change event.
     */
    public void resetScore() {
        int oldScore = myScore;
        myScore = 0;
        myStreak = 0;
        myMaxStreak = 0;
        myPCS.firePropertyChange("SCORE_UPDATE", oldScore, myScore);
    }
}
