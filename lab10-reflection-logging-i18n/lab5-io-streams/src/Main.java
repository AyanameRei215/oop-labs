import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import task1.MaxWordsLine;
import task2.ShapesApp;
import task3.CipherApp;
import task4.TagFrequency;
import util.I18n;
import util.LanguageMenu;
import util.LoggingDemo;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {

    private static final Logger LOG = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        LOG.info("Application started, locale {}", I18n.getLocale().toLanguageTag());
        while (true) {
            printMenu();
            if (!scanner.hasNextLine()) {
                LOG.warn("Input stream closed, exiting");
                return;
            }
            String choice = scanner.nextLine().trim();
            LOG.debug("Main menu choice: {}", choice);
            switch (choice) {
                case "1":
                    LOG.info("Starting task 1: line with the most words");
                    MaxWordsLine.run(scanner);
                    break;
                case "2":
                    LOG.info("Starting task 2: shapes application");
                    ShapesApp.run(scanner);
                    break;
                case "3":
                    LOG.info("Starting task 3: file cipher");
                    CipherApp.run(scanner);
                    break;
                case "4":
                    LOG.info("Starting task 4: tag frequency");
                    TagFrequency.run(scanner);
                    break;
                case "5":
                    LanguageMenu.run(scanner);
                    break;
                case "6":
                    LoggingDemo.run();
                    break;
                case "0":
                    LOG.info("Application finished");
                    return;
                default:
                    LOG.warn("Invalid main menu choice: \"{}\"", choice);
                    System.out.println(I18n.get("error.prefix") + ": " + I18n.get("main.error.choice"));
            }
        }
    }

    private static void printMenu() {
        LOG.trace("Printing the main menu");
        System.out.println();
        System.out.println("=== " + I18n.get("main.title") + " ===");
        System.out.println("1 — " + I18n.get("main.item1"));
        System.out.println("2 — " + I18n.get("main.item2"));
        System.out.println("3 — " + I18n.get("main.item3"));
        System.out.println("4 — " + I18n.get("main.item4"));
        System.out.println("5 — " + I18n.get("main.item5"));
        System.out.println("6 — " + I18n.get("main.item6"));
        System.out.println("0 — " + I18n.get("main.exit"));
        System.out.print(I18n.get("prompt.choice") + ": ");
    }
}
