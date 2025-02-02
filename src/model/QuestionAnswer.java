package model;

import Logging.LoggerManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Objects;

// IN DEVELOPMENT

/**
 *  Intent for this class is to produce a sqlite database
 *  to hold the questions and answers, with respect to each
 *  one, and be used as a factory to generate random questions
 *  by querying the database.
 *
 * @version 0.1
 * @author Dylon Bernal
 */
public class QuestionAnswer {

    private static final String URL = "jdbc:sqlite:dataBase\\model_data.db";

    // keep this as a fall-back in case the string block version doesn't work.
    /*private static final String TABLE
            = "CREATE TABLE IF NOT EXISTS QuestionsAnswers (" +
            " theQuestions TEXT NOT NULL," +
            " theAnswers TEXT NOT NULL" +
            ");";*/

    private static final String TABLE
            =
            """
            CREATE TABLE IF NOT EXISTS QuestionsAnswers (
             theQuestions TEXT NOT NULL,
             theAnswers TEXT NOT NULL
            );
            """;

    private static final String INSERT_STATEMENT
            = "INSERT INTO QuestionsAnswers(theQuestions, theAnswers) VALUES(?, ?)";

    // final version of this class will not have a main
    // this is just for testing purposes.
    public static void main(final String[] theArgs) {
        try (final Connection questionAnswerDB
                     = Objects.requireNonNull(DriverManager.getConnection(URL),
                "database path was null.")) {
            LoggerManager.showInfo("Connection to SQULite database successful.");
            createTable(questionAnswerDB);
            insertData(questionAnswerDB);
        } catch (SQLException theError) {
            LoggerManager.showInfo(theError.getMessage());
        }
    }

    private static void createTable(final Connection theConnection) throws SQLException {
        final PreparedStatement tableStatement
                = theConnection.prepareStatement(TABLE);
        tableStatement.executeUpdate();
        tableStatement.close();
        LoggerManager.showInfo("table successfully created.");
    }

    private static void insertData(final Connection theConnection) throws SQLException {
        final PreparedStatement dataStatement
                = theConnection.prepareStatement(INSERT_STATEMENT);
        dataStatement.setString(1, "who are you?");
        dataStatement.setString(2, "I am me.");
        dataStatement.executeUpdate();
        dataStatement.close();
        LoggerManager.showInfo("insert data completed.");
    }
}
