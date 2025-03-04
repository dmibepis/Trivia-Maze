package modelTest;

import static org.junit.jupiter.api.Assertions.*;

import model.Maze;
import model.QueryQA;
import org.junit.jupiter.api.Test;

import javax.management.Query;

public class DummyModelTestDeleteLater {

    @Test
    public void mazeDimension() {
        Maze testStructure = new Maze(5);

        testStructure.getExit();

    }

    @Test
    public void dbTest() {
//        QueryQA testStructure = QueryQA.getInstance();
////        System.out.print
//        System.out.println(testStructure.getCurrentQuestion().getQuestionType());
//        System.out.println(testStructure.getCurrentQuestion().getQuestionText());
//        System.out.println(testStructure.getCurrentQuestion().getAnswer());
        //testStructure.queryRandom();

        //System.out.println(testStructure.getQuestion());

        //System.out.println(testStructure.getAnswer());
    }

}
