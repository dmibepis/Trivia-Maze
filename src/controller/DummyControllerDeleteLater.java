package controller;

import Logging.LoggerManager;
import model.QueryQA;
import view.MazeDisplay;

import java.awt.EventQueue;

public class DummyControllerDeleteLater {

    private DummyControllerDeleteLater() { super(); }

    public static void main(final String[] theArgs) {
        EventQueue.invokeLater(MazeDisplay::new);
    }
}
