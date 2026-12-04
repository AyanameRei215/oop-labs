import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelMonteCarloPi {

    private static final long ITERATIONS = 100_000L;
    private static final long SEED = 42L;

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: java ParallelMonteCarloPi <threads>");
            System.exit(1);
        }
        int threads = Integer.parseInt(args[0]);
        if (threads < 1) {
            System.err.println("Кількість потоків має бути >= 1");
            System.exit(1);
        }

        long start = System.nanoTime();

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<Long>> futures = new ArrayList<>();

        long base = ITERATIONS / threads;
        long remainder = ITERATIONS % threads;

        for (int i = 0; i < threads; i++) {
            long count = base + (i < remainder ? 1 : 0);
            futures.add(pool.submit(new Worker(count, SEED + i)));
        }

        long inside = 0;
        for (Future<Long> f : futures) {
            inside += f.get();
        }
        pool.shutdown();

        double pi = 4.0 * inside / ITERATIONS;
        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;

        System.out.println(String.format(Locale.US, "PI is %.5f", pi));
        System.out.println("THREADS " + threads);
        System.out.println(String.format(Locale.US, "ITERATIONS %,d", ITERATIONS));
        System.out.println(String.format(Locale.US, "TIME %.2fms", elapsedMs));
    }

    private static class Worker implements Callable<Long> {
        private final long iterations;
        private final long seed;

        Worker(long iterations, long seed) {
            this.iterations = iterations;
            this.seed = seed;
        }

        @Override
        public Long call() {
            SplittableRandom rnd = new SplittableRandom(seed);
            long inside = 0;
            for (long i = 0; i < iterations; i++) {
                double x = rnd.nextDouble();
                double y = rnd.nextDouble();
                if (x * x + y * y <= 1.0) {
                    inside++;
                }
            }
            return inside;
        }
    }
}
