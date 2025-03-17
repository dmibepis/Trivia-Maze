package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;

public class ScoreManager implements Serializable {
    private int SCORE;
    private int STREAK;
    private int MAX_STREAK;
    private final PropertyChangeSupport pcs;

    public ScoreManager() {
        pcs = new PropertyChangeSupport(this);
        resetScore();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public int getScore() {
        return SCORE;
    }
    public int getMaxStreak() { return MAX_STREAK; }


    public void updateScore(boolean correct, long responseTime, long maxTime, boolean myCheats) {
        int oldScore = SCORE;
        if (correct || myCheats) {
            STREAK++;
            if (STREAK > MAX_STREAK) {
                MAX_STREAK = STREAK;
            }
            double timeBonus = 1 + ((maxTime - responseTime) / (double) maxTime);
            // Calculate points with bonus.
            int streakBonus = 10 * STREAK;
            int points = (int)(100 * timeBonus) + streakBonus;
            SCORE += points;
        } else {
            STREAK = 0;
        }
        pcs.firePropertyChange("SCORE_UPDATE", oldScore, SCORE);
    }

    public void finishMaze() {
        int oldScore = SCORE;
        SCORE += 500;
        pcs.firePropertyChange("SCORE_UPDATE", oldScore, SCORE);
    }

    // Resets the score.
    public void resetScore() {
        int oldScore = SCORE;
        SCORE = 0;
        STREAK = 0;
        MAX_STREAK = 0;
        pcs.firePropertyChange("SCORE_UPDATE", oldScore, SCORE);
    }
}
