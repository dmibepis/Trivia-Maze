package model;

import java.beans.PropertyChangeListener;
import java.io.Serializable;

/**
 * Credit: Taken from the tetris project from TCSS 305.
 */
public interface PropertyChangeController extends Serializable {
    /**
     * A node was quried of a user action on it to move to that node.
     */
    String SELECT_NODE = "SELECT_NODE";

    /**
     * The reset of the game to start anew.
     */
    String NEW_GAME = "NEW_GAME";

    /**
     * Making sure a question is displayed.
     */
    String QUESTION_DISPLAY = "QUESTION_DISPLAY";

    /**
     * A node was notified of possible usage.
     */
    String VALID_NODE = "VALID_NODE";

    /**
     * The introduction of a previous saved game.
     */
    String LOAD_GAME = "LOAD_GAME";

    /** For when the timer advances in model. */
    String TIMER_ADVANCED = "TIMER_ADVANCED";

    /** Whenever a node is solved incorrectly */
    String CUT_CONNECTION = "CUT_CONNECTION";

    /** Checks if the game was lost */
    String LOSEWIN = "LOSEWIN";

    /**
     * Add a PropertyChangeListener to the listener list. The listener is registered for
     * all properties. The same listener object may be added more than once, and will be
     * called as many times as it is added. If listener is null, no exception is thrown and
     * no action is taken.
     *
     * @param theListener The PropertyChangeListener to be added
     */
    void addPropertyChangeListener(PropertyChangeListener theListener);

    /**
     * Add a PropertyChangeListener for a specific property. The listener will be invoked only
     * when a call on firePropertyChange names that specific property. The same listener object
     * may be added more than once. For each property, the listener will be invoked the number
     * of times it was added for that property. If propertyName or listener is null, no
     * exception is thrown and no action is taken.
     *
     * @param thePropertyName The name of the property to listen on.
     * @param theListener The PropertyChangeListener to be added
     */
    void addPropertyChangeListener(String thePropertyName, PropertyChangeListener theListener);

    /**
     * Remove a PropertyChangeListener from the listener list. This removes a
     * PropertyChangeListener that was registered for all properties. If listener was added
     * more than once to the same event source, it will be notified one less time after being
     * removed. If listener is null, or was never added, no exception is thrown and no action
     * is taken.
     *
     * @param theListener The PropertyChangeListener to be removed
     */
    void removePropertyChangeListener(PropertyChangeListener theListener);

    /**
     * Remove a PropertyChangeListener for a specific property. If listener was added more than
     * once to the same event source for the specified property, it will be notified one less
     * time after being removed. If propertyName is null, no exception is thrown and no action
     * is taken. If listener is null, or was never added for the specified property, no
     * exception is thrown and no action is taken.
     *
     * @param thePropertyName The name of the property that was listened on.
     * @param theListener The PropertyChangeListener to be removed
     */
    void removePropertyChangeListener(String thePropertyName,
                                      PropertyChangeListener theListener);
}
