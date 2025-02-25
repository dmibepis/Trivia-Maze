package view;

import controller.TriviaMazeController;
import controller.TriviaMazeControls;
import model.IMaze;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

public class MazeMenu extends JMenuBar {

    private final JMenuItem mySaveSlot1;

    private final JMenuItem mySaveSlot2;

    private final JMenuItem mySaveSlot3;

    private final JMenuItem myLoadSlot1;

    private final JMenuItem myLoadSlot2;

    private final JMenuItem myLoadSlot3;

    private final JMenuItem myNewGame;

    private final JMenuItem myExitGame;

    private final IMaze mySingleton;

    private final TriviaMazeControls myTriviaController;

    public MazeMenu(final IMaze theMaze,
                    final TriviaMazeControls theController) {
        super();
        myNewGame = new JMenuItem("New Game");
        myExitGame = new JMenuItem("Exit Application");
        mySaveSlot1 = new JMenuItem("Save 1");
        mySaveSlot2 = new JMenuItem("Save 2");
        mySaveSlot3 = new JMenuItem("Save 3");
        myLoadSlot1 = new JMenuItem("Load 1");
        myLoadSlot2 = new JMenuItem("Load 2");
        myLoadSlot3 = new JMenuItem("Load 3");
        mySingleton = theMaze;
        myTriviaController = theController;
        menuFraming();
    }

    private void menuFraming() {
        final MenuActionListener mAL = new MenuActionListener();
        final JMenu files = new JMenu("Files");
        final JMenu saveGame = new JMenu("Save Game");
        final JMenu loadGame = new JMenu("Load Game");

        mySaveSlot1.addActionListener(mAL);
        mySaveSlot2.addActionListener(mAL);
        mySaveSlot3.addActionListener(mAL);
        myLoadSlot1.addActionListener(mAL);
        myLoadSlot2.addActionListener(mAL);
        myLoadSlot3.addActionListener(mAL);
        myNewGame.addActionListener(mAL);
        myExitGame.addActionListener(mAL);

        saveGame.add(mySaveSlot1);
        saveGame.add(mySaveSlot2);
        saveGame.add(mySaveSlot3);

        loadGame.add(myLoadSlot1);
        loadGame.add(myLoadSlot2);
        loadGame.add(myLoadSlot3);

        files.add(saveGame);
        files.add(loadGame);
        files.add(myNewGame);
        files.add(myExitGame);
        add(files);
    }


    private final class MenuActionListener implements ActionListener {

        @Override
        public void actionPerformed(final ActionEvent theEvent) {
            String nameFile = "";
            if (theEvent.getSource() == mySaveSlot1 ||
                    theEvent.getSource() == mySaveSlot2 ||
                    theEvent.getSource() == mySaveSlot3) {
                if (theEvent.getSource() == mySaveSlot1) {
                    nameFile = "Save_1";
                } else if (theEvent.getSource() == mySaveSlot2) {
                    nameFile = "Save_2";
                } else {
                    nameFile = "Save_3";
                }
                /*try {
                    mySingleton.saveGame(nameFile);
                } catch (IOException e) {
                    System.out.println("IOException is caught");
                } catch (ClassNotFoundException e) {
                    System.out.println("ClassNotFoundException is caught");
                }*/
                myTriviaController.save(nameFile);
            }

            if (theEvent.getSource() == myLoadSlot1 ||
                    theEvent.getSource() == myLoadSlot2 ||
                    theEvent.getSource() == myLoadSlot3 ) {
                if (theEvent.getSource() == myLoadSlot1) {
                    nameFile = "Save_1";
                } else if (theEvent.getSource() == myLoadSlot2) {
                    nameFile = "Save_2";
                } else {
                    nameFile = "Save_3";
                }
                /*try {
                    mySingleton.loadGame(nameFile);
                } catch (IOException e) {
                    System.out.println("IOException is caught");
                } catch (ClassNotFoundException e) {
                    System.out.println("ClassNotFoundException is caught");
                }*/
                myTriviaController.load(nameFile);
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
