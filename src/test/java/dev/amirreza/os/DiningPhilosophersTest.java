package dev.amirreza.os;

import org.junit.jupiter.api.Test;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class DiningPhilosophersTest {
    @Test void everyPhilosopherCompletesEachRequestedRound() throws Exception {
        assertEquals(25, DiningPhilosophers.simulate(5));
    }

    @Test void zeroRoundsCompletesWithoutEating() throws Exception {
        assertEquals(0, DiningPhilosophers.simulate(0));
    }

    @Test void rejectsNegativeRoundCount() {
        assertThrows(IllegalArgumentException.class, () -> DiningPhilosophers.simulate(-1));
    }

    @Test void simulationTerminatesWithinBoundedTime() {
        assertTimeoutPreemptively(java.time.Duration.ofSeconds(3),
                () -> assertEquals(100, DiningPhilosophers.simulate(20)));
    }
}
