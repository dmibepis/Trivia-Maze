package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;

public class ScoreManager implements Serializable {
    private int myScore;
    private int myStreak;
    private int myMaxStreak;
    private final PropertyChangeSupport myPCS;

    public ScoreManager() {
        myPCS = new PropertyChangeSupport(this);
        resetScore();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        myPCS.addPropertyChangeListener(listener);
    }

    public int getScore() {
        return myScore;
    }
    public int getMaxStreak() { return myMaxStreak; }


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

    public void finishMaze() {
        int oldScore = myScore;
        myScore += 500;
        myPCS.firePropertyChange("SCORE_UPDATE", oldScore, myScore);
    }

    // Resets the score.
    public void resetScore() {
        int oldScore = myScore;
        myScore = 0;
        myStreak = 0;
        myMaxStreak = 0;
        myPCS.firePropertyChange("SCORE_UPDATE", oldScore, myScore);
    }
}
