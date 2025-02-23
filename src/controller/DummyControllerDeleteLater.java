package controller;

import view.MazeDisplay;

import java.awt.EventQueue;

public class DummyControllerDeleteLater {

    private DummyControllerDeleteLater() { super(); }

    public static void main(final String[] theArgs) {
        EventQueue.invokeLater(MazeDisplay::new);
    }
}
