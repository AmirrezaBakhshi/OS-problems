package dev.amirreza.os;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bounded Dining Philosophers simulation.
 * A room semaphore limits contenders to N-1; fork acquisition is interruptible
 * and every acquired permit is released in a finally block.
 */
public final class DiningPhilosophers {
    private static final int PHILOSOPHER_COUNT = 5;
    private DiningPhilosophers() {}

    /** Runs a finite simulation and returns the total number of meals completed. */
    public static int simulate(int roundsPerPhilosopher) throws InterruptedException, ExecutionException, TimeoutException {
        if (roundsPerPhilosopher < 0) throw new IllegalArgumentException("rounds must not be negative");
        Semaphore[] forks = new Semaphore[PHILOSOPHER_COUNT];
        for (int i = 0; i < forks.length; i++) forks[i] = new Semaphore(1, true);
        Semaphore room = new Semaphore(PHILOSOPHER_COUNT - 1, true);
        AtomicInteger meals = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(PHILOSOPHER_COUNT);
        try {
            Future<?>[] workers = new Future<?>[PHILOSOPHER_COUNT];
            for (int id = 0; id < PHILOSOPHER_COUNT; id++) {
                final int philosopher = id;
                workers[id] = pool.submit((Callable<Void>) () -> {
                    for (int round = 0; round < roundsPerPhilosopher; round++) {
                        dine(philosopher, forks, room);
                        meals.incrementAndGet();
                    }
                    return null;
                });
            }
            for (Future<?> worker : workers) worker.get(10, TimeUnit.SECONDS);
            return meals.get();
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    private static void dine(int id, Semaphore[] forks, Semaphore room) throws InterruptedException {
        int left = id;
        int right = (id + 1) % PHILOSOPHER_COUNT;
        boolean roomEntered = false;
        boolean leftHeld = false;
        boolean rightHeld = false;
        try {
            room.acquire();
            roomEntered = true;
            // Consistent ordering avoids circular wait even if the room limit changes.
            int first = Math.min(left, right);
            int second = Math.max(left, right);
            forks[first].acquire();
            if (first == left) leftHeld = true; else rightHeld = true;
            forks[second].acquire();
            if (second == left) leftHeld = true; else rightHeld = true;
            Thread.yield(); // represent a short eating interval
        } finally {
            if (rightHeld) forks[right].release();
            if (leftHeld) forks[left].release();
            if (roomEntered) room.release();
        }
    }

    public static void main(String[] args) throws Exception {
        int rounds = args.length == 0 ? 3 : Integer.parseInt(args[0]);
        int meals = simulate(rounds);
        System.out.printf("Simulation complete: %d philosophers x %d rounds = %d meals%n",
                PHILOSOPHER_COUNT, rounds, meals);
    }
}
