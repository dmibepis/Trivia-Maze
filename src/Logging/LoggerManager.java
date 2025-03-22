package Logging;

import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *  Utility class for during internal tests
 *  using logging.
 *
 * @author Dylon Bernal
 */
public class LoggerManager {
    /** The underlying logger instance used for logging. */
    private static final Logger LOGGER = Logger.getLogger("Logging");
    static {
        LOGGER.setLevel(Level.CONFIG);
    }

    /**
     * Logs the given message at the INFO level.
     *
     * @param theMessage the message to log; its toString() method will be used.
     */
    public static void showInfo(final Object theMessage) {
        LOGGER.info(theMessage.toString());
    }

    /**
     * Logs the given message at the WARNING level.
     *
     * @param theMessage the message to log; its toString() method will be used.
     */
    public static void showWarning(final Object theMessage) {
        LOGGER.warning(theMessage.toString());
    }

    /**
     * Logs the given message at the SEVERE level.
     *
     * @param theMessage the message to log; its toString() method will be used.
     */
    public static void showSevere(final Object theMessage) {
        LOGGER.severe(theMessage.toString());
    }

    /**
     * Logs the given message at the CONFIG level.
     *
     * @param theMessage the message to log; its toString() method will be used.
     */
    public static void showConfig(final Object theMessage) {
        LOGGER.config(theMessage.toString());
    }
}
