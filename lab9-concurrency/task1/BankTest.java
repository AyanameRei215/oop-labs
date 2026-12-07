import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class BankTest {

    private static final int ACCOUNTS = 100;
    private static final int THREADS = 5000;
    private static final int MAX_BALANCE = 10_000;
    private static final int MAX_AMOUNT = 3_000;

    public static void main(String[] args) throws InterruptedException {
        Bank bank = new Bank();
        Random random = new Random();

        Account[] accounts = new Account[ACCOUNTS];
        for (int i = 0; i < ACCOUNTS; i++) {
            accounts[i] = new Account(i, random.nextInt(MAX_BALANCE + 1));
        }

        long before = bank.totalMoney(accounts);
        System.out.println("Рахунків:            " + ACCOUNTS);
        System.out.println("Потоків:             " + THREADS);
        System.out.println("Сума ДО переказів:   " + before);

        AtomicInteger done = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        List<Thread> threads = new ArrayList<>();
        long start = System.nanoTime();
        for (int i = 0; i < THREADS; i++) {
            Thread t = new Thread(() -> {
                Random r = new Random();
                Account from = accounts[r.nextInt(ACCOUNTS)];
                Account to = accounts[r.nextInt(ACCOUNTS)];
                int amount = 1 + r.nextInt(MAX_AMOUNT);
                if (bank.transfer(from, to, amount)) {
                    done.incrementAndGet();
                } else {
                    rejected.incrementAndGet();
                }
            });
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        double ms = (System.nanoTime() - start) / 1_000_000.0;

        long after = bank.totalMoney(accounts);
        boolean negative = false;
        for (Account a : accounts) {
            if (a.getBalance() < 0) {
                negative = true;
            }
        }

        System.out.println("Виконано переказів:  " + done.get());
        System.out.println("Відхилено:           " + rejected.get() + " (недостатньо коштів або той самий рахунок)");
        System.out.println("Сума ПІСЛЯ:          " + after);
        System.out.println("Від'ємні баланси:    " + (negative ? "є" : "немає"));
        System.out.println("Суми збігаються:     " + (before == after));
        System.out.printf("Час:                 %.2f мс%n", ms);
    }
}
