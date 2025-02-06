package model;

import Logging.LoggerManager;

import java.sql.*;
import java.util.Objects;

// IN DEVELOPMENT

/**
 *  Intent for this class is to produce a sqlite database
 *  to hold the questions and answers, with respect to each
 *  one, and be used to generate random questions
 *  by querying the database returning them separately.
 *  Also, implements a singleton pattern using the static
 *  factory approach.
 *
 * @version 0.2
 * @author Dylon Bernal
 */
public class QueryQA {

    /** holds the one instance of QueryQA. */
    private static final QueryQA INSTANCE_OF_QUERYQA = new QueryQA();

    /** to count instances of QueryQA created. */
    private static int myInstanceCount;

    /** prevents instantiation. */
    private QueryQA() {
        super();
    }

    // TODO find a way to not return null.
    /**
     *  Creates one instance of QueryQA.
     *
     * @return the one instance of QueryQA, else null when more
     *         than one instance is created.
     */
    public static QueryQA getInstance() {
        return ++myInstanceCount < 2  ? INSTANCE_OF_QUERYQA : null;
    }

    /** path to the database file. */
    private static final String URL = "jdbc:sqlite:dataBase\\model_data.db";

    // TODO maybe keep this or turn into a use of StringBuilder() instead?
    // keep this as a fall-back in case the string block version doesn't work.
    /*private static final String TABLE
            = "CREATE TABLE IF NOT EXISTS QuestionsAnswers (" +
            " theQuestions TEXT NOT NULL," +
            " theAnswers TEXT NOT NULL" +
            ");";*/

    /** SQLite statement for creating the table. */
    private static final String TABLE
            =
            """
            CREATE TABLE IF NOT EXISTS HistoryQA (
             questionID INTEGER PRIMARY KEY,
             theQuestions TEXT NOT NULL,
             theAnswers TEXT NOT NULL
            );
            """;

    /** used to receive the question from database. */
    private String myMockQuestionReceived = "NO QUESTION WAS GENERATED";

    /** used to receive the answer from the database. */
    private String myMockAnswerReceived = "NO ANSWER WAS GENERATED";


    private final static String MOCK_QUESTION = "Question\n" +
            "Multiple Choice\nWho was the first President of the United States?\n" +
            "   A) Thomas Jefferson\n" +
            "   B) Abraham Lincoln\n" +
            "   C) George Washington\n" +
            "   D) John Adams\n";

    private final static String MOCK_ANSWER = "Answer\n" +
            "C) George Washington";

    private static final String MOCK_INSERT_STATEMENT
            = "INSERT INTO HistoryQA(questionID, theQuestions, theAnswers) VALUES(?, ?, ?)";

    /**
     *  Generates a random question answer pair, with respect
     *  to one another, from the database. This method should be
     *  used in tandem with getQuestion() and getAnswer(). Using this
     *  solely as a means to get the question and answer will not
     *  suffice.
     */
    public void queryRandom() {
        final String sql = "SELECT theQuestions, theAnswers FROM HistoryQA WHERE questionID = ?";
        try (final Connection questionAnswerDB
                     = Objects.requireNonNull(DriverManager.getConnection(URL),
                "database path was null.")) {
            final PreparedStatement statement = questionAnswerDB.prepareStatement(sql);
            statement.setInt(1, 1);
            final ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                int questionIndex = resultSet.getString("theQuestions").indexOf('n');
                myMockQuestionReceived = resultSet.getString("theQuestions").substring(questionIndex + 1);
                myMockAnswerReceived = resultSet.getString("theAnswers");
                //LoggerManager.showInfo(myMockQuestionReceived + '\n' + myMockAnswerReceived);
            }

        } catch (final SQLException theError) {
            LoggerManager.showInfo(theError.getMessage());
        }
    }

    /**
     *  Gets the question that was randomly
     *  generated from queryRandom(), if queryRandom()
     *  was not used then this returns
     *  "NO QUESTION WAS GENERATED".
     *
     * @return the generated question after queryRandom()
     *         was performed.
     */
    public String getQuestion() {
        return myMockQuestionReceived;
    }

    /**
     *  Gets the answer that was randomly
     *  generated from queryRandom(), if queryRandom()
     *  was not used then this returns
     *  "NO ANSWER WAS GENERATED".
     *
     * @return the generated answer after queryRandom()
     *         was performed.
     */
    public String getAnswer() {
        return myMockAnswerReceived;
    }

    // TODO find a better way to perform what this class does without
    // TODO being a apart of a QueryQA instance.
    /**
     *  This class is only ever used for creating the table and
     *  inserting data into table internally, it is never actually
     *  usable nor should it be usable by client classes.
     */
    private static final class CreateAndInsertToTable {

        /**
         *  prevents instantiation.
         */
        private CreateAndInsertToTable() {
            super();
        }

        // TODO possibly find a way to get rid of the main.
        /**
         *  Used to enact the actions of creating the table
         *  and inserting data to the table.
         *
         * @param theArgs does not actually take cmd args.
         */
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


        // TODO add description for why exception is being thrown.
        /**
         *  Creates a table for model_data.db.
         *
         * @param theConnection used to establish connection to database.
         * @throws SQLException throws an exception when the table
         *                      wasn't properly created.
         */
        private static void createTable(final Connection theConnection) throws SQLException {
            final PreparedStatement tableStatement
                    = theConnection.prepareStatement(TABLE);
            tableStatement.executeUpdate();
            tableStatement.close();
            LoggerManager.showInfo("table successfully created.");
        }

        // TODO add more reasons for exception being thrown.
        /**
         *  Insert data into the table.
         *
         * @param theConnection used to establish connection to database.
         * @throws SQLException throws and exception mainly when table
         *                      contains a PRIMARY KEY column, meaning when
         *                      a duplicate key is inserted an exception will
         *                      be thrown.
         */
        private static void insertData(final Connection theConnection) throws SQLException {
            final PreparedStatement dataStatement
                    = theConnection.prepareStatement(MOCK_INSERT_STATEMENT);
            dataStatement.setInt(1, 1);
            dataStatement.setString(2, MOCK_QUESTION);
            dataStatement.setString(3, MOCK_ANSWER);
            dataStatement.executeUpdate();
            dataStatement.close();
            LoggerManager.showInfo("insert data completed.");
        }
    }
}
