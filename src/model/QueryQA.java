package model;

import Logging.LoggerManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Random;
import java.util.Scanner;

// IN DEVELOPMENT

/**
 *  For querying the database file (that contains tables with themed
 *  questions and answers) by randomly picking a table and then,
 *  randomly picking a question and answer pair in that table and
 *  returning them separately.
 *
 * @version 0.3
 * @author Dylon Bernal
 */
public class QueryQA implements Serializable {

    /** Holds the one instance of QueryQA. */
    private static final QueryQA INSTANCE_OF_QUERYQA;

    /** For producing random integers to randomly pick from database tables
     *  to query, and randomly pick which row in that table to query.  */
    private static final Random RANDOM_INTEGER;

    /** Path to the database file. */
    private static final String URL = "jdbc:sqlite:dataBase\\model_data.db";

    /** Table in model_data.db. */
    private static final String TABLE_1 = "HistoryQA";

    /** Table in model_data.db. */
    private static final String TABLE_2 = "WW2QA";

    /** Table in model_data.db. */
    private static final String TABLE_3 = "AstronomyQA";

    /** Holds the tables in model_data.db */
    private static final String[] DATABASE_TABLES = {TABLE_1, TABLE_2, TABLE_3};

    /** To count instances of QueryQA created. */
    private static int myInstanceCount;

    /** Used to store Question Type (MC, SA, T/F) */
    private String myQuestionType = "Unknown";

    /** Used to receive the question from database. */
    private String myQuestionQueried = "NO QUESTION WAS GENERATED";

    /** Used to receive the answer from the database. */
    private String myAnswerQueried = "NO ANSWER WAS GENERATED";

    static {
        RANDOM_INTEGER = new Random();
        INSTANCE_OF_QUERYQA = new QueryQA();
    }

    /** Prevents instantiation. */
    private QueryQA() {
        super();
        if (++myInstanceCount >= 2)
            throw new RuntimeException("second instance of QueryQA created");
    }

    /**
     *  Creates one instance of QueryQA.
     *
     * @return the one instance of QueryQA, else null when more
     *         than one instance is created.
     */
    public static QueryQA getInstance() {
        return INSTANCE_OF_QUERYQA;
    }

//    /**
//     *  Generates a random question answer pair, with respect
//     *  to one another, from the database. This method should be
//     *  used in tandem with getQuestion() and getAnswer(). Using this
//     *  solely as a means to get the question and answer will not
//     *  suffice.
//     */
    public void queryRandom() {
        final String columnsToQuery = "SELECT theQuestions, theAnswers FROM "
                + DATABASE_TABLES[RANDOM_INTEGER.nextInt(DATABASE_TABLES.length)]
                + " WHERE questionID = ?";
        try (final Connection questionAnswerDB
                     = Objects.requireNonNull(DriverManager.getConnection(URL),
                "database path was null.");
             final PreparedStatement statement = questionAnswerDB.prepareStatement(columnsToQuery)) {
            statement.setInt(1, RANDOM_INTEGER.nextInt(20) + 1);
            final ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String rawQuestion = resultSet.getString("theQuestions");
                myQuestionType = parseQuestionType(rawQuestion);
                myQuestionQueried = stripQuestionTypePrefix(rawQuestion, myQuestionType);
                myAnswerQueried = resultSet.getString("theAnswers");
            }
            resultSet.close();
        } catch (final SQLException theError) {
            LoggerManager.showWarning(theError.getMessage());
        }
    }

    public static String parseQuestionType(final String fullQuestionText) {
        String[] lines = fullQuestionText.split("\\n");
        if (lines.length >= 2) {
            String firstLine = lines[0].trim();
            String secondLine = lines[1].trim();
            if (firstLine.equalsIgnoreCase("Question")) {
                if (secondLine.equalsIgnoreCase("True/False")) {
                    return "True/False";
                } else if (secondLine.equalsIgnoreCase("Multiple Choice")) {
                    return "Multiple Choice";
                } else if (secondLine.equalsIgnoreCase("Short Answer")) {
                    return "Short Answer";
                }
            }
        }
        return "Unknown";
    }

    public static String stripQuestionTypePrefix(final String fullQuestionText, final String questionType) {
        String[] lines = fullQuestionText.split("\\n");
        if (lines.length > 2) {
            StringBuilder sb = new StringBuilder();
            for (int i = 2; i < lines.length; i++) {
                sb.append(lines[i]).append("\n");
            }
            return sb.toString().trim();
        }
        return fullQuestionText;
    }

    public String getQuestionType() { return myQuestionType; }

    /**
     *  Gets the question that was randomly
     *  generated from queryRandom(), if queryRandom()
     *  was not used then this returns
     *  "NO QUESTION WAS GENERATED".
     *
     * @return the generated question after queryRandom()
     *         was performed.
     */
    public String getQuestion() { return myQuestionQueried; }

    public String getQuestionNoAnswer() {
            // Start with the stored question text (already trimmed if needed)
            String question = myQuestionQueried.trim();

            // Split the text into lines
            String[] lines = question.split("\\n");
            StringBuilder questionOnly = new StringBuilder();

            // Iterate over each line and stop once a line starts with "A" or "-"
            for (String line : lines) {
                String trimmed = line.trim();
                // If a line begins with "A" or "-" then assume it's the start of the answer choices.
                if (trimmed.startsWith("A") || trimmed.startsWith("-")) {
                    break;
                }
                // Otherwise, append the line to the question text.
                questionOnly.append(trimmed).append(" ");
            }

            // Return the accumulated question text (trimmed)
            return questionOnly.toString().trim();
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
        return myAnswerQueried;
    }

    // TODO find a better way to perform what this class does without
    //  being a apart of a QueryQA instance.
    /**
     *  This class is only ever used for creating the table and
     *  inserting data into table internally, it is never actually
     *  usable nor should it be usable by client classes.
     */
    private static final class CreateAndInsertToTable {

        /** The first parameter in INSERT_STATEMENT. */
        private static final int FIRST_PARAM = 1;

        /** The second parameter in INSERT_STATEMENT. */
        private static final int SECOND_PARAM = 2;

        /** The third parameter in INSERT_STATEMENT. */
        private static final int THIRD_PARAM = 3;

        /** SQLite statement for creating a table. */
        private static final String TABLE
                =
                """
                CREATE TABLE IF NOT EXISTS HistoryQA (
                 questionID INTEGER PRIMARY KEY,
                 theQuestions TEXT NOT NULL,
                 theAnswers TEXT NOT NULL
                );
                """;

        /** To insert data into a table in database. */
        private static final String INSERT_STATEMENT
                = "INSERT INTO HistoryQA(questionID, theQuestions, theAnswers) VALUES(?, ?, ?)";

        /** To produce unique row numbers for questionID in increments
         *  when inserting data in readFileInputData. */
        private static int myRowCount = 1;

        /** Prevents instantiation. */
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
        public static void main(final String[] theArgs) throws FileNotFoundException {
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

        /**
         *  Creates a table for model_data.db.
         *
         * @param theConnection used to establish connection to database.
         * @throws SQLException throws an exception when the table
         *                      creation statement contains syntax error(s).
         */
        private static void createTable(final Connection theConnection) throws SQLException {
            final PreparedStatement tableStatement
                    = theConnection.prepareStatement(TABLE);
            tableStatement.executeUpdate();
            tableStatement.close();
            LoggerManager.showInfo("table successfully created.");
        }

        /**
         *  Inserts data into the table.
         *
         * @param theConnection used to establish connection to database.
         * @throws SQLException throws and exception that may be caused
         *                      by syntax error(s) in the insert statement,
         *                      and a violation due to a primary key integer
         *                      already being in the database table.
         */
        private static void insertData(final Connection theConnection)
                throws SQLException, FileNotFoundException {
            final PreparedStatement dataStatement
                    = theConnection.prepareStatement(INSERT_STATEMENT);
            readFileInputData(dataStatement);
            dataStatement.close();
            LoggerManager.showInfo("insert data completed.");
        }

        /**
         *  Reads the contents of a text file (example shown in history_Q_and_A.txt
         *  under dataBase dir) containing the questions and answers based
         *  on a particular theme. Then, inserts the contents of that file
         *  into a table that is in a database file.
         *
         * @param theStatement the sql statement for inserting.
         * @throws FileNotFoundException when file is not found.
         * @throws SQLException for syntax error(s) in theStatement
         *                      or violation of constraints for
         *                      a specific column.
         */
        private static void readFileInputData(final PreparedStatement theStatement)
                throws FileNotFoundException, SQLException {
            final Scanner readFile = new Scanner(
                    new File("dataBase\\history_Q_and_A.txt"));
            StringBuilder question = new StringBuilder();
            StringBuilder answer = new StringBuilder();
            StringBuilder accumulator = new StringBuilder();

            while (readFile.hasNextLine()) {
                final String line = readFile.nextLine();
                if (line.contains("Question")) {
                    accumulator = question;
                    if (!answer.isEmpty()) {
                        theStatement.setInt(FIRST_PARAM, myRowCount++);
                        theStatement.setString(THIRD_PARAM, answer.toString());
                        theStatement.executeUpdate();
                    }
                    answer = new StringBuilder();
                } else if (line.contains("Answer:")) {
                    accumulator = answer;
                    theStatement.setString(SECOND_PARAM, question.toString());
                    question = new StringBuilder();
                }
                accumulator.append(line).append('\n');
            }

            theStatement.setInt(FIRST_PARAM, myRowCount++);
            theStatement.setString(THIRD_PARAM, answer.toString());
            theStatement.executeUpdate();
            readFile.close();
        }
    }
}
