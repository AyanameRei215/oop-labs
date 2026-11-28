package translator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Перекладач з англійської мови на українську: словник зберігається в колекції HashMap. */
public class Translator {

    /** Слово: літери (усередині може бути апостроф). Усе інше — роздільники (пробіли, розділові знаки). */
    private static final Pattern TOKEN = Pattern.compile("\\p{L}+(?:['’]\\p{L}+)*|[^\\p{L}]+");

    /** Допустиме англійське слово: латинські літери (усередині може бути апостроф). */
    private static final Pattern ENGLISH_WORD = Pattern.compile("[A-Za-z]+(?:['’][A-Za-z]+)*");

    /** Артиклі не мають відповідника в українській мові, тому при перекладі пропускаються. */
    private static final Set<String> ARTICLES = Set.of("a", "an", "the");

    /** Словник: англійське слово (маленькими літерами) -> український переклад. */
    private final Map<String, String> dictionary = new HashMap<>();

    /** Додає пару слів у словник. Якщо англійське слово вже є, його переклад замінюється. */
    public void addWord(String english, String ukrainian) {
        if (english == null || english.isBlank()) {
            throw new IllegalArgumentException("англійське слово не може бути порожнім");
        }
        if (ukrainian == null || ukrainian.isBlank()) {
            throw new IllegalArgumentException("український переклад не може бути порожнім");
        }
        if (!ENGLISH_WORD.matcher(english.trim()).matches()) {
            throw new IllegalArgumentException("англійське слово має складатися з латинських літер: \"" + english.trim() + "\"");
        }
        dictionary.put(normalize(english), ukrainian.trim());
    }

    /** Кількість пар слів у словнику. */
    public int size() {
        return dictionary.size();
    }

    /** Словник, впорядкований за англійськими словами (змінити його ззовні не можна). */
    public Map<String, String> getDictionary() {
        return Collections.unmodifiableMap(new TreeMap<>(dictionary));
    }

    /**
     * Перекладає фразу слово за словом. Слова, яких немає в словнику, залишаються
     * без змін у квадратних дужках. Розділові знаки зберігаються, велика літера
     * на початку слова переноситься на переклад.
     */
    public String translate(String phrase) {
        StringBuilder result = new StringBuilder();
        boolean skipSpace = false;      // пропустити пробіли одразу після артикля
        boolean capitalizeNext = false; // артикль був з великої літери — наступне слово теж
        Matcher matcher = TOKEN.matcher(phrase);
        while (matcher.find()) {
            String token = matcher.group();
            if (!isWord(token)) {
                if (!(skipSpace && token.isBlank())) {
                    result.append(token);
                }
                skipSpace = false;
                continue;
            }
            skipSpace = false;
            String key = normalize(token);
            if (ARTICLES.contains(key)) {
                skipSpace = true;
                capitalizeNext = capitalizeNext || startsWithUpperCase(token);
                continue;
            }
            String translation = dictionary.get(key);
            if (translation == null) {
                result.append('[').append(token).append(']');
            } else if (capitalizeNext || startsWithUpperCase(token)) {
                result.append(capitalize(translation));
            } else {
                result.append(translation);
            }
            capitalizeNext = false;
        }
        return result.toString();
    }

    /** Слова фрази, яких немає в словнику (без повторів, у порядку появи). */
    public List<String> findUnknownWords(String phrase) {
        List<String> unknown = new ArrayList<>();
        Matcher matcher = TOKEN.matcher(phrase);
        while (matcher.find()) {
            String token = matcher.group();
            if (isWord(token)) {
                String key = normalize(token);
                if (!ARTICLES.contains(key) && !dictionary.containsKey(key) && !unknown.contains(token)) {
                    unknown.add(token);
                }
            }
        }
        return unknown;
    }

    private static boolean isWord(String token) {
        return Character.isLetter(token.charAt(0));
    }

    private static String normalize(String word) {
        return word.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean startsWithUpperCase(String word) {
        return Character.isUpperCase(word.charAt(0));
    }

    private static String capitalize(String word) {
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }
}
