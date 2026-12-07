import java.util.concurrent.ThreadLocalRandom;

public class ProducerConsumer {

    private static final int BUFFER_CAPACITY = 10;
    private static final int GENERATORS = 5;
    private static final int TRANSLATORS = 2;
    private static final int MESSAGES_TO_PRINT = 100;

    public static void main(String[] args) throws InterruptedException {
        RingBuffer<String> generated = new RingBuffer<>(BUFFER_CAPACITY);
        RingBuffer<String> translated = new RingBuffer<>(BUFFER_CAPACITY);

        // 5 потоків-генераторів (демони)
        for (int i = 1; i <= GENERATORS; i++) {
            final int id = i;
            Thread t = new Thread(() -> {
                int n = 0;
                try {
                    while (true) {
                        n++;
                        generated.put("Потік № " + id + " згенерував повідомлення " + n);
                        Thread.sleep(ThreadLocalRandom.current().nextInt(5));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "generator-" + id);
            t.setDaemon(true);
            t.start();
        }

        // 2 потоки-перекладачі (демони)
        for (int i = 1; i <= TRANSLATORS; i++) {
            final int id = GENERATORS + i;
            Thread t = new Thread(() -> {
                try {
                    while (true) {
                        String message = generated.take();
                        translated.put("Потік № " + id + " переклав повідомлення «" + message + "»");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "translator-" + id);
            t.setDaemon(true);
            t.start();
        }

        // основний потік читає та друкує 100 повідомлень із другого буфера
        for (int i = 1; i <= MESSAGES_TO_PRINT; i++) {
            System.out.println(i + ". " + translated.take());
        }
        System.out.println("Основний потік завершив роботу, демони зупиняться разом із програмою.");
    }
}
