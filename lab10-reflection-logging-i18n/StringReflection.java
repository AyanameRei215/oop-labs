import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Лабораторна 10, завдання 1: зміна вмісту String через рефлексію (JDK 9+: byte[] value + coder). */
public class StringReflection {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        // 1) рядок як літерал (змінна не final, інакше компілятор підставить константу)
        String literal = "Hello, world";
        System.out.println("Літерал до зміни:   " + literal);
        changeString(literal, "Reflection!");
        System.out.println("Літерал після зміни: " + literal);
        // літерал лежить у пулі рядків, тому той самий літерал в іншому місці теж змінився
        String sameLiteral = "Hello, world";   // окремий літерал (не конкатенація констант!)
        System.out.println("Той самий літерал в іншому місці: " + sameLiteral);

        // 2) рядок, введений з клавіатури
        System.out.print("Введіть рядок: ");
        String typed = scanner.nextLine();
        System.out.println("Введений рядок до зміни:   " + typed);
        System.out.print("Введіть значення для заміни: ");
        String replacement = scanner.nextLine();
        changeString(typed, replacement);
        System.out.println("Введений рядок після зміни: " + typed);
    }

    /** Підмінює вміст target на вміст replacement через закриті поля value/coder. */
    static void changeString(String target, String replacement) throws ReflectiveOperationException {
        Field value = String.class.getDeclaredField("value");
        Field coder = String.class.getDeclaredField("coder");
        Field hash = String.class.getDeclaredField("hash");
        Field hashIsZero = String.class.getDeclaredField("hashIsZero");
        value.setAccessible(true);
        coder.setAccessible(true);
        hash.setAccessible(true);
        hashIsZero.setAccessible(true);

        byte[] newValue = ((byte[]) value.get(replacement)).clone();
        byte newCoder = coder.getByte(replacement);

        value.set(target, newValue);
        coder.setByte(target, newCoder);
        hash.setInt(target, 0);               // скидаємо закешований hashCode
        hashIsZero.setBoolean(target, false);
    }
}
