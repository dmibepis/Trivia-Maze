package view;

import model.IMaze;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class MazeMenu extends JMenuBar {

    private final JMenuItem mySaveSlot1, mySaveSlot2, mySaveSlot3,
                            myLoadSlot1, myLoadSlot2, myLoadSlot3;

    private final JMenuItem myNewGame;

    private final JMenuItem myExitGame;

    private final JCheckBoxMenuItem myCheat;

    private final IMaze mySingleton;

    public MazeMenu(final IMaze theMaze) {
        super();
        myNewGame = new JMenuItem("New Game");
        myExitGame = new JMenuItem("Exit Application");
        mySaveSlot1 = new JMenuItem("Save 1");
        mySaveSlot2 = new JMenuItem("Save 2");
        mySaveSlot3 = new JMenuItem("Save 3");
        myLoadSlot1 = new JMenuItem("Load 1");
        myLoadSlot2 = new JMenuItem("Load 2");
        myLoadSlot3 = new JMenuItem("Load 3");
        myCheat = new JCheckBoxMenuItem("<- Cheats are OFF");
        mySingleton = theMaze;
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
        myCheat.addActionListener(mAL);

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
        add(myCheat);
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
                try {
                    mySingleton.saveGame(nameFile);
                } catch (IOException e) {
                    System.out.println("IOException is caught");
                } catch (ClassNotFoundException e) {
                    System.out.println("ClassNotFoundException is caught");
                }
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
                try {
                    mySingleton.loadGame(nameFile);
                } catch (IOException e) {
                    System.out.println("IOException is caught");
                } catch (ClassNotFoundException e) {
                    System.out.println("ClassNotFoundException is caught");
                }
            }

            if (theEvent.getSource() == myNewGame) {
                mySingleton.resetGame();
            }

            if (theEvent.getSource() == myExitGame) {
                System.exit(0);
            }

            if (theEvent.getSource() == myCheat) {
                if (myCheat.getText().equals("<- Cheats are ON")) {
                    myCheat.setText("<- Cheats are OFF");
                    mySingleton.toggle();
                } else {
                    myCheat.setText("<- Cheats are ON");
                    mySingleton.toggle();
                }
            }
        }
    }
}
