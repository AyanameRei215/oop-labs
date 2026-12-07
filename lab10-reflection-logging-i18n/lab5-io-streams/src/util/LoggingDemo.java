package util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Демонстрація системи логування (завдання 2): повідомлення різних рівнів проходять різний шлях,
 * залежно від рівня логера та порога appender-а (див. resources/log4j2.xml).
 */
public final class LoggingDemo {

    private static final Logger LOG = LogManager.getLogger(LoggingDemo.class);
    /** Логер demo.quiet налаштований на рівень WARN. */
    private static final Logger QUIET = LogManager.getLogger("demo.quiet");

    private LoggingDemo() {
    }

    public static void run() {
        System.out.println();
        System.out.println("=== " + I18n.get("demo.title") + " ===");

        // Кореневий логер має рівень DEBUG; консоль приймає INFO і вище; errors.log — лише ERROR
        LOG.trace("[demo] TRACE: below the logger level (DEBUG) -> written nowhere");
        LOG.debug("[demo] DEBUG: passes the logger, console needs INFO -> app.log only");
        LOG.info("[demo] INFO: console + app.log");
        LOG.warn("[demo] WARN: console + app.log");
        LOG.error("[demo] ERROR: console + app.log + errors.log");

        // Логер demo.quiet має рівень WARN
        QUIET.info("[demo.quiet] INFO: logger level is WARN -> written nowhere");
        QUIET.warn("[demo.quiet] WARN: passes the logger level -> console + app.log");

        System.out.println(I18n.get("demo.hint"));
    }
}
