package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;

public class ScoreManager implements Serializable {
    private int score;
    private final PropertyChangeSupport pcs;

    public ScoreManager() {
        pcs = new PropertyChangeSupport(this);
        resetScore();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public int getScore() {
        return score;
    }

    public void updateScore(boolean correct) {
        int oldScore = score;
        if (correct) {
            score += 100;
        }
        if (score < 0) {
            score = 0;
        }
        pcs.firePropertyChange("SCORE_UPDATE", oldScore, score);
    }

    public void updateScore(boolean correct, long responseTime, long maxTime) {
        int oldScore = score;
        if (correct) {
            // Calculate bonus factor: if responseTime == 0, bonus = 2; if responseTime == maxTime, bonus = 1.
            double timeBonus = 1 + ((maxTime - responseTime) / (double) maxTime);
            // Calculate points with bonus.
            int points = (int)(100 * timeBonus);
            score += points;
        }
        if (score < 0) {
            score = 0;
        }
        pcs.firePropertyChange("SCORE_UPDATE", oldScore, score);
    }

    public void finishMaze() {
        int oldScore = score;
        score += 500;
        pcs.firePropertyChange("SCORE_UPDATE", oldScore, score);
    }

    // Resets the score.
    public void resetScore() {
        int oldScore = score;
        score = 0;
        pcs.firePropertyChange("SCORE_UPDATE", oldScore, score);
    }
}
