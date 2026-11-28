import translator.Translator;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    /** Заздалегідь підготовлені пари слів: англійське, українське. */
    private static final String[][] DEFAULT_WORDS = {
            {"i", "я"}, {"you", "ти"}, {"we", "ми"}, {"they", "вони"}, {"my", "мій"},
            {"love", "люблю"}, {"read", "читаю"}, {"reads", "читає"}, {"write", "пишу"},
            {"writes", "пише"}, {"drink", "п'ю"}, {"drinks", "п'є"},
            {"hello", "привіт"}, {"world", "світ"}, {"good", "добрий"}, {"morning", "ранок"},
            {"cat", "кіт"}, {"dog", "собака"}, {"milk", "молоко"}, {"friend", "друг"},
            {"student", "студент"}, {"book", "книга"}, {"books", "книги"}, {"code", "код"},
            {"programming", "програмування"}, {"and", "і"}, {"in", "в"}, {"at", "у"}
    };

    public static void main(String[] args) {
        Translator translator = new Translator();
        for (String[] pair : DEFAULT_WORDS) {
            translator.addWord(pair[0], pair[1]);
        }

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("Перекладач з англійської на українську");
        System.out.println("У словнику " + translator.size() + " слів.");

        while (true) {
            System.out.println();
            System.out.println("=== Меню ===");
            System.out.println("1 — Додати пару слів у словник");
            System.out.println("2 — Показати словник");
            System.out.println("3 — Перекласти фразу");
            System.out.println("0 — Вихід");
            System.out.print("Ваш вибір: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            switch (scanner.nextLine().trim()) {
                case "1":
                    addWord(translator, scanner);
                    break;
                case "2":
                    showDictionary(translator);
                    break;
                case "3":
                    translatePhrase(translator, scanner);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Помилка: введіть число від 0 до 3");
            }
        }
    }

    private static String ask(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    private static void addWord(Translator translator, Scanner scanner) {
        String english = ask(scanner, "Англійське слово: ");
        String ukrainian = ask(scanner, "Український переклад: ");
        try {
            translator.addWord(english, ukrainian);
            System.out.println("Додано: " + english.toLowerCase() + " — " + ukrainian);
            System.out.println("У словнику " + translator.size() + " слів.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    private static void showDictionary(Translator translator) {
        System.out.println("Словник (" + translator.size() + " слів):");
        for (Map.Entry<String, String> entry : translator.getDictionary().entrySet()) {
            System.out.printf("%-14s — %s%n", entry.getKey(), entry.getValue());
        }
    }

    private static void translatePhrase(Translator translator, Scanner scanner) {
        String phrase = ask(scanner, "Введіть фразу англійською мовою: ");
        if (phrase.isEmpty()) {
            System.out.println("Помилка: фраза не може бути порожньою");
            return;
        }
        System.out.println("Переклад: " + translator.translate(phrase));
        List<String> unknown = translator.findUnknownWords(phrase);
        if (!unknown.isEmpty()) {
            System.out.println("Слів немає в словнику (у перекладі в дужках): " + String.join(", ", unknown));
            System.out.println("Додайте їх командою 1 і перекладіть фразу ще раз.");
        }
    }
}
