package view;

import model.IMaze;
import model.Node;

import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static model.PropertyChangeController.*;

public class MazeBoardDisplay extends JPanel implements PropertyChangeListener {

    private static final Dimension DIMENSION = new Dimension(600,600);

    private final IMaze mySingleton;

    private boolean mouseIn;

    private boolean movable;

    private int[] myLivePos = new int[2];

//    private Node[][] myMazeBoard;

    private final List<int[]> myTraNodes = new ArrayList<>();

    private final List<int[]> myDisCons = new ArrayList<>();

    final int mySlots;
    final int mySpacingX;
    final int mySpacingY;




    public MazeBoardDisplay(IMaze theSingleton) {
        super();
        mySingleton = theSingleton;
//        myMazeBoard = mySingleton.getMazeNodes();
        notifyListener();
        settingUpComponent();
        mouseDetector();
        myTraNodes.addAll(mySingleton.getTrav());

        mySlots = mySingleton.getDimension()*2 + 1;
        mySpacingX = DIMENSION.width / mySlots;
        mySpacingY = DIMENSION.height / mySlots;
    }

    private void settingUpComponent() {
        setBackground(Color.LIGHT_GRAY);
        setPreferredSize(DIMENSION);
    }

    private void notifyListener() {
        mySingleton.addPropertyChangeListener(this);
    }

    private void mouseDetector() {
        final MouseInputAdapter mouse = new localPanelMouse();
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private void drawNodes(Graphics2D the2D) {
        int[] exitNode = mySingleton.getExit();
        int[] curPos = mySingleton.getCurrentRoom();
        for (int i = 1; i < mySlots; i += 2) {
            for (int j = 1; j < mySlots; j += 2) {
                //use the calculations from these when adjusting nodes since it was calculated by Y offset.
                final Shape elipse = new Ellipse2D.Double(mySpacingX * j,
                        mySpacingY * i - (mySpacingY/2), mySpacingX, mySpacingY);
                the2D.setColor(Color.BLUE);

                //colors the exit node differently.
                if (exitNode[0] == j/2 && exitNode[1] == i/2) {
                    the2D.setColor(Color.RED);
                }

                //colors the traversed nodes differently.
                for (int[] within : myTraNodes) {
                    if (within[0] == j/2 && within[1] == i/2) {
                        the2D.setColor(Color.GREEN);
                    }
                }

                //colors the current node differently.
                if (curPos != null) {
                    if (curPos[0] == j/2 && curPos[1] == i/2) {
                        the2D.setColor(Color.ORANGE);
                    }
                }

                //colors the current node hovered over and if it can be traversed.
                if (mouseIn && j/2 == myLivePos[0] && i/2 == myLivePos[1]) {
                    if (movable) {
                        the2D.setColor(Color.YELLOW);
                    } else {
                        the2D.setColor(Color.RED);
                    }
                }

                the2D.fill(elipse);
                the2D.draw(elipse);
            }
        }
    }

    private void drawLinks(Graphics2D theLinkage) {
        for (int i = 1; i < mySlots; i += 2) {
            for (int j = 1; j < mySlots; j += 2) {
                //checks the maze for connections with current node to use.
                final ArrayList<int[]> nodesToConnect =
                        (ArrayList<int[]>) mySingleton.connectionsWith(new int[]{j/2, i/2});

                for (int[] within : nodesToConnect) {
                    final Shape line = new Line2D.Double(
                            mySpacingX * j + mySpacingX/2, mySpacingY * i,
                            mySpacingX * (within[0] * 2 + 1)+ mySpacingX/2, mySpacingY * (within[1] * 2 + 1));
                    theLinkage.setColor(Color.BLUE);
                    if (mySingleton.linkExists(new int[]{j/2, i/2}, new int[]{within[0], within[1]})) {
                        theLinkage.setColor(Color.GREEN);
                    }
                    theLinkage.fill(line);
                    theLinkage.draw(line);

                }
            }
        }

        for (int[] within : myDisCons) {
            final Shape line = new Line2D.Double(
                    mySpacingX * (within[0] * 2 + 1) + mySpacingX/2, mySpacingY * (within[1] * 2 + 1),
                    mySpacingX * (within[2] * 2 + 1)+ mySpacingX/2, mySpacingY * (within[3] * 2 + 1));
            theLinkage.setColor(Color.RED);
            theLinkage.fill(line);
            theLinkage.draw(line);
        }
    }

    @Override
    public void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D graphThis = (Graphics2D) theGraphics;
        graphThis.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        drawLinks(graphThis);

        drawNodes(graphThis);

    }

    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {
        switch (propertyChangeEvent.getPropertyName()) {
            case VALID_NODE:
                movable = (boolean) propertyChangeEvent.getNewValue();
                repaint();
//                repaintNode(myLivePos[0], myLivePos[1]);
                break;
            case SELECT_NODE:
                myTraNodes.add((int[]) propertyChangeEvent.getNewValue());
                repaint();
//                repaintNode(myTraNodes.getLast()[0],
//                        myTraNodes.getLast()[1]);
                break;
            case NEW_GAME:
                myTraNodes.clear();
                myDisCons.clear();
                repaint();
                break;
            case LOAD_GAME:
                myTraNodes.clear();
                ArrayList<?> check = (ArrayList<?>) propertyChangeEvent.getOldValue();
                for (int i = 0; i <= check.size() - 1; i++) {
                    final int[] we = (int[]) check.get(i);
                    myTraNodes.add(we);
                }
                myDisCons.clear();
                ArrayList<?> check1 = (ArrayList<?>) propertyChangeEvent.getNewValue();
                for (int i = 0; i <= check1.size() - 1; i++) {
                    final int[] we = (int[]) check1.get(i);
                    myDisCons.add(we);
                }
                repaint();
                break;
            case CUT_CONNECTION:
                myDisCons.add((int[]) propertyChangeEvent.getNewValue());
                repaint();
                break;
            case LOSEWIN:
                //replace this once we get a more robust way of telling the user they lost
                if ((boolean) propertyChangeEvent.getNewValue()) {
                    System.exit(0);
                }
        }
    }

//    private void repaintNode(int x, int y) {
//        int repaintX = x * mySpacingX;
//        int repaintY = mySpacingY * y - (mySpacingY/2);
//        repaint(repaintX, repaintY, mySpacingX, mySpacingY);
//    }

    class localPanelMouse extends MouseInputAdapter {

        @Override
        public void mouseClicked(final MouseEvent theEvent) {
            //note the logic for x is different from y
            //x uses the grid position and y uses the mouse coordinates.
            for (int i = 1; i < mySlots; i += 2) {
                for (int j = 1; j < mySlots; j += 2) {
                    if (j == theEvent.getX() / mySpacingX &&
                            mySpacingY * i - (mySpacingY/2) < theEvent.getY() &&
                            mySpacingY * i + (mySpacingY/2) > theEvent.getY()) {
                        mySingleton.moveToNode(new int[]{(theEvent.getX() / mySpacingX)/2,
                                    (((theEvent.getY() - (mySpacingY / 2 ) / mySpacingY)
                                            - (mySpacingY/2))/mySpacingY) / 2});
                        break;
                    }
                }
            }
            //testing purposes (right click)
            if (theEvent.getButton() ==3) {
                myTraNodes.clear();
                mySingleton.resetGame();
            }
        }

        @Override
        public void mouseMoved(final MouseEvent theEvent) {
            mouseIn = false;
            //note the logic for x is different from y
            //x uses the grid position and y uses the mouse coordinates.
            for (int i = 1; i < mySlots; i += 2) {
                for (int j = 1; j < mySlots; j += 2) {
                    if (j == theEvent.getX() / mySpacingX &&
                            mySpacingY * i - (mySpacingY/2) < theEvent.getY() &&
                            mySpacingY * i + (mySpacingY/2) > theEvent.getY()) {
                        mouseIn = true;
                        myLivePos = new int[]{(theEvent.getX() / mySpacingX)/2,
                                (((theEvent.getY() - (mySpacingY / 2 ) / mySpacingY)
                                - (mySpacingY/2))/mySpacingY) / 2};
                        mySingleton.accessableNode(myLivePos);
                        break;
                    }
                }
            }
        }
    }
}
