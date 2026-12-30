
package lms;

public class RaceDemo {

    private static volatile int unsafeCount;
    private static int safeCount;

    private static final int TIMES = 1_000_000;

    private static synchronized void safeIncrement() {
        safeCount++;
    }

    private static void runPair(Runnable task)
            throws InterruptedException {

        Thread first = new Thread(task);
        Thread second = new Thread(task);

        first.start();
        second.start();

        first.join();
        second.join();
    }

    public static void main(String[] args)
            throws InterruptedException {

        unsafeCount = 0;
        safeCount = 0;

        runPair(() -> {
            for (int i = 0; i < TIMES; i++) {
                unsafeCount++;
            }
        });

        runPair(() -> {
            for (int i = 0; i < TIMES; i++) {
                safeIncrement();
            }
        });

        System.out.println("Expected      : 2000000");
        System.out.println("Unsynchronized: " + unsafeCount);
        System.out.println("Synchronized  : " + safeCount);
    }
}
