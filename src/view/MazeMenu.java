package view;

import model.IMaze;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

public class MazeMenu extends JMenuBar {

    private final JMenuItem mySaveGame;

    private final JMenuItem myLoadGame;

    private final JMenuItem myNewGame;

    private final JMenuItem myExitGame;

    private final IMaze mySingleton;

    public MazeMenu(final IMaze theMaze) {
        super();
        mySaveGame = new JMenuItem("Save Game");
        myLoadGame = new JMenuItem("Load Game");
        myNewGame = new JMenuItem("New Game");
        myExitGame = new JMenuItem("Exit Application");
        mySingleton = theMaze;
        menuFraming();
    }

    private void menuFraming() {
        final MenuActionListener mAL = new MenuActionListener();
        final JMenu files = new JMenu("Files");

        mySaveGame.addActionListener(mAL);
        myLoadGame.addActionListener(mAL);
        myNewGame.addActionListener(mAL);
        myExitGame.addActionListener(mAL);

        files.add(mySaveGame);
        files.add(myLoadGame);
        files.add(myNewGame);
        files.add(myExitGame);
        add(files);
    }


    private final class MenuActionListener implements ActionListener {

        @Override
        public void actionPerformed(final ActionEvent theEvent) {
            if (theEvent.getSource() == mySaveGame) {
                try {
                    mySingleton.saveGame("Placeholder");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }

            if (theEvent.getSource() == myLoadGame) {
                try {
                    mySingleton.loadGame("Placeholder");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }

            if (theEvent.getSource() == myNewGame) {
                mySingleton.resetGame();
            }

            if (theEvent.getSource() == myExitGame) {
                System.exit(0);
            }
        }
    }
}
