package model;

import Logging.LoggerManager;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Objects;
import java.util.Random;

/**
 *  For querying the database file (that contains tables with themed
 *  trivia questions) by randomly picking a table and then,
 *  randomly picking a trivia question in that table and
 *  returning its respective information separately.
 *
 * @version 0.4
 * @author Dylon Bernal, Eric Ryu
 */
public class QueryQA implements Serializable {

    /** Holds the row amounts for each table in the database. */
    private static final HashMap<String, Integer> TABLES_TO_ROW_COUNTS;

    /** Holds the one instance of QueryQA. */
    private static final QueryQA INSTANCE_OF_QUERYQA;

    /** For producing random integers to randomly pick from database tables
     *  to query, and randomly pick which row in that table to query.  */
    private static final Random RANDOM_INTEGER;

    /** Path to the database file. */
    private static final String URL = "jdbc:sqlite:dataBase\\trivia_questions.db";

    /** Table in trivia_questions.db. */
    private static final String TABLE_1 = "GeneralHistoryQA";

    /** Table in trivia_questions.db. */
    private static final String TABLE_2 = "AncientHistoryQA";

    /** Table in trivia_questions.db. */
    private static final String TABLE_3 = "AstronomyQA";

    /** Table in trivia_questions.db. */
    private static final String TABLE_4 = "WW2QA";

    /** Table in trivia_questions.db. */
    private static final String TABLE_5 = "AnimeQA";

    /** Amount of rows for TABLE_1 in database */
    private static final int TABLE_1_ROWS = 20;

    /** Amount of rows for TABLE_2 in database */
    private static final int TABLE_2_ROWS = 20;

    /** Amount of rows for TABLE_3 in database */
    private static final int TABLE_3_ROWS = 60;

    /** Amount of rows for TABLE_4 in database */
    private static final int TABLE_4_ROWS = 20;

    /** Amount of rows for TABLE_5 in database */
    private static final int TABLE_5_ROWS = 20;

    /** Holds the tables in model_data.db */
    private static final String[] DATABASE_TABLES
            = {TABLE_1, TABLE_2, TABLE_3, TABLE_4, TABLE_5};

    /** To count instances of QueryQA created. */
    private static int myInstanceCount;

    /** Holds the trivia questions type. */
    private String myQuestionType;

    /** Holds the trivia question. */
    private String myQuestion;

    /** Holds the trivia questions choices. */
    private String myQuestionChoices;

    /** Holds the trivia questions answer. */
    private String myAnswer;

    static {
        RANDOM_INTEGER = new Random();
        TABLES_TO_ROW_COUNTS = new HashMap<>();
        initializeTablesToRowCounts();
        INSTANCE_OF_QUERYQA = new QueryQA();
    }

    /** Prevents instantiation. */
    private QueryQA() {
        super();
        if (++myInstanceCount >= 2)
            throw new RuntimeException("second instance of QueryQA created");
        queryRandomQuestion();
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

    /**
     *  Queries random trivia question from database. This does not have to
     *  be called initially for the getters to have any tangible information
     *  about a trivia question from the database. However, after garnering
     *  the first trivia question from the getters, this method should be
     *  called once before using the getters again to get a new trivia
     *  question.
     */
    public void queryRandomQuestion() {
        final String dbTable = DATABASE_TABLES[RANDOM_INTEGER.nextInt(DATABASE_TABLES.length)];
        final String columnsToQuery = "SELECT QuestionType, Question, QuestionChoice, Answer FROM "
                + dbTable + " WHERE QuestionID = ?";
        try (final Connection questionAnswerDB
                     = Objects.requireNonNull(DriverManager.getConnection(URL),
                "database path was null.");
             final PreparedStatement statement
                     = questionAnswerDB.prepareStatement(columnsToQuery)) {

            statement.setInt(1,
                    RANDOM_INTEGER.nextInt(TABLES_TO_ROW_COUNTS.get(dbTable)) + 1);
            final ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                myQuestionType = resultSet.getString("QuestionType");
                myQuestion = resultSet.getString("Question");
                myQuestionChoices = resultSet.getString("QuestionChoice");
                myAnswer = getActualAnswer(resultSet.getString("Answer"));
            }
            resultSet.close();
        } catch (final SQLException theError) {
            LoggerManager.showInfo(theError);
        }
    }

    /**
     *  Parses the Answer from the database to get
     *  the actual answer without the "Answer: "
     *  included with the String.
     *
     * @param theDataBaseAnswer the answer from the database
     * @return the actual answer.
     */
    private String getActualAnswer(final String theDataBaseAnswer) {
        return theDataBaseAnswer.substring(theDataBaseAnswer.indexOf(':') + 1).trim();
    }

    /**
     *  Gets the trivia questions type.
     *
     * @return the trivia questions type.
     */
    public String getQuestionType() {
        return myQuestionType;
    }

    /**
     *  Gets the actual trivia question.
     *
     * @return the trivia question.
     */
    public String getQuestion() {
        return myQuestion;
    }

    /**
     *  Gets the trivia questions choices.
     *
     * @return the trivia questions choices.
     */
    public String getQuestionChoices() {
        return myQuestionChoices;
    }

    /**
     *  Gets the trivia questions answer.
     *
     * @return the trivia questions answer.
     */
    public String getAnswer() {
        return myAnswer;
    }

    /** Maps the amount of rows for each table respectively.  */
    private static void initializeTablesToRowCounts() {
        TABLES_TO_ROW_COUNTS.put(TABLE_1, TABLE_1_ROWS);
        TABLES_TO_ROW_COUNTS.put(TABLE_2, TABLE_2_ROWS);
        TABLES_TO_ROW_COUNTS.put(TABLE_3, TABLE_3_ROWS);
        TABLES_TO_ROW_COUNTS.put(TABLE_4, TABLE_4_ROWS);
        TABLES_TO_ROW_COUNTS.put(TABLE_5, TABLE_5_ROWS);
    }
 }
