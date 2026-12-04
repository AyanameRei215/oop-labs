import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class ForkJoin {

    private static final int SIZE = 1_000_000;
    private static final int THRESHOLD = 20;

    static class SumTask extends RecursiveTask<Long> {
        private final int[] array;
        private final int from;
        private final int to;

        SumTask(int[] array, int from, int to) {
            this.array = array;
            this.from = from;
            this.to = to;
        }

        @Override
        protected Long compute() {
            int length = to - from;
            if (length < THRESHOLD) {
                long sum = 0;
                for (int i = from; i < to; i++) {
                    sum += array[i];
                }
                return sum;
            }
            int mid = from + length / 2;
            SumTask left = new SumTask(array, from, mid);
            SumTask right = new SumTask(array, mid, to);
            left.fork();
            long rightSum = right.compute();
            long leftSum = left.join();
            return leftSum + rightSum;
        }
    }

    public static void main(String[] args) {
        int[] array = new int[SIZE];
        Random random = new Random();
        for (int i = 0; i < SIZE; i++) {
            array[i] = random.nextInt(101); // 0..100
        }

        ForkJoinPool pool = new ForkJoinPool();
        long start = System.nanoTime();
        long forkJoinSum = pool.invoke(new SumTask(array, 0, SIZE));
        double forkJoinMs = (System.nanoTime() - start) / 1_000_000.0;
        pool.shutdown();

        start = System.nanoTime();
        long seqSum = 0;
        for (int v : array) {
            seqSum += v;
        }
        double seqMs = (System.nanoTime() - start) / 1_000_000.0;

        System.out.println("Array size:      " + SIZE);
        System.out.println("Threshold:       " + THRESHOLD);
        System.out.println("ForkJoin sum:    " + forkJoinSum + String.format(" (%.2f ms)", forkJoinMs));
        System.out.println("Sequential sum:  " + seqSum + String.format(" (%.2f ms)", seqMs));
        System.out.println("Results match:   " + (forkJoinSum == seqSum));
    }
}
