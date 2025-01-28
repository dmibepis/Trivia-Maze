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
    private static final Logger LOGGER = Logger.getLogger("Logging");

    static {
        LOGGER.setLevel(Level.CONFIG);
    }

    public static void showInfo(final Object theMessage) {
        LOGGER.info(theMessage.toString());
    }

    public static void showWarning(final Object theMessage) {
        LOGGER.warning(theMessage.toString());
    }


    public static void showSevere(final Object theMessage) {
        LOGGER.severe(theMessage.toString());
    }


    public static void showConfig(final Object theMessage) {
        LOGGER.config(theMessage.toString());
    }
}
