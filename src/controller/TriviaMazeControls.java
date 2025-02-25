package controller;


/**
 *  Defines the controller for the Trivia Maze
 *  Game.
 *
 * @author Dylon Bernal
 */
public interface TriviaMazeControls {

    /** saves the game with given name of file. */
    void save(final String theFileName);

    /** loads the given file name. */
    void load(final String theFileName);
}
