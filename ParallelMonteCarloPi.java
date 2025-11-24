import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

public class ParallelMonteCarloPi {

    private static final int THREADS = 8;
    private static final long ITERATIONS = 100_000_000_000L;

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        Locale.setDefault(Locale.US);

        long startTime = System.nanoTime();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<Future<Long>> results = new ArrayList<>();

        long baseIterationsPerThread = ITERATIONS / THREADS;
        long remainder = ITERATIONS % THREADS;

        // Створюємо задачі
        for (int i = 0; i < THREADS; i++) {

            long iterationsForThread = baseIterationsPerThread + (i < remainder ? 1 : 0);

            Callable<Long> task = () -> {
                long inside = 0;
                ThreadLocalRandom rnd = ThreadLocalRandom.current();

                for (long j = 0; j < iterationsForThread; j++) {
                    double x = rnd.nextDouble();
                    double y = rnd.nextDouble();
                    if (x * x + y * y <= 1.0) {
                        inside++;
                    }
                }

                return inside;
            };

            results.add(executor.submit(task));
        }

        long insideCircle = 0;
        for (Future<Long> f : results) {
            insideCircle += f.get();
        }

        executor.shutdown();

        double pi = 4.0 * insideCircle / ITERATIONS;

        long endTime = System.nanoTime();
        double timeMs = (endTime - startTime) / 1_000_000.0;

        System.out.printf("PI is %.5f%n", pi);
        System.out.printf("THREADS %d%n", THREADS);
        System.out.printf("ITERATIONS %,d%n", ITERATIONS);
        System.out.printf("TIME %.2fms%n", timeMs);
    }
}
