package util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/** Інтернаціоналізація: надає тексти інтерфейсу з файлів resources/location/messages_*.properties. */
public final class I18n {

    private static final Logger LOG = LogManager.getLogger(I18n.class);

    /** Базове ім'я набору: папка "location" у resources + префікс файлів "messages". */
    private static final String BASE_NAME = "location.messages";

    private static Locale locale = Locale.forLanguageTag("uk");
    private static ResourceBundle bundle = load(locale);

    private I18n() {
    }

    /** Перемикає мову інтерфейсу. */
    public static void setLocale(Locale newLocale) {
        bundle = load(newLocale);
        locale = newLocale;
        LOG.info("Locale switched to {}", newLocale.toLanguageTag());
    }

    public static Locale getLocale() {
        return locale;
    }

    /** Текст за ключем у поточній мові. */
    public static String get(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            LOG.error("Missing resource key \"{}\" for locale {}", key, locale.toLanguageTag());
            return "!" + key + "!";
        }
    }

    /** Текст за ключем, у якому місця для значень задано через %s, %d (String.format). */
    public static String format(String key, Object... args) {
        return String.format(locale, get(key), args);
    }

    private static ResourceBundle load(Locale target) {
        LOG.debug("Loading resource bundle {} for locale {}", BASE_NAME, target.toLanguageTag());
        return ResourceBundle.getBundle(BASE_NAME, target);
    }
}
