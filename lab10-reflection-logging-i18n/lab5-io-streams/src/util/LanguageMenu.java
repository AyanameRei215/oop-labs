package util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Locale;
import java.util.Scanner;

/** Пункт меню "Вибір мови": змінює мову інтерфейсу для всього застосунку. */
public final class LanguageMenu {

    private static final Logger LOG = LogManager.getLogger(LanguageMenu.class);

    private LanguageMenu() {
    }

    public static void run(Scanner scanner) {
        System.out.println();
        System.out.println("=== " + I18n.get("language.title") + " ===");
        // назви мов показуємо кожною своєю мовою, щоб їх можна було впізнати за будь-якого вибору
        System.out.println("1 — Українська");
        System.out.println("2 — English");
        System.out.println("3 — Deutsch");
        System.out.println("0 — " + I18n.get("language.back"));

        String choice = Input.ask(scanner, I18n.get("prompt.choice") + ": ");
        LOG.debug("Language menu choice: {}", choice);
        switch (choice) {
            case "1":
                change("uk", "Українська");
                break;
            case "2":
                change("en", "English");
                break;
            case "3":
                change("de", "Deutsch");
                break;
            case "0":
                break;
            default:
                LOG.warn("Unknown language choice: \"{}\"", choice);
                System.out.println(I18n.get("error.prefix") + ": " + I18n.format("language.invalid", choice));
        }
    }

    private static void change(String languageTag, String displayName) {
        I18n.setLocale(Locale.forLanguageTag(languageTag));
        System.out.println(I18n.format("language.changed", displayName));
    }
}
