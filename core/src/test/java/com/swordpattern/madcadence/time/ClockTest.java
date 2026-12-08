package com.swordpattern.madcadence.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class ClockTest {

    @Test
    void newClockHasZeroElapsedTime() {
        Clock clock = new Clock();

        assertEquals(0.0, clock.elapsed(), 1e-9);
    }

    @Test
    void advanceAddsToElapsedTime() {
        Clock clock = new Clock();

        clock.advance(0.5);
        clock.advance(0.25);

        assertEquals(0.75, clock.elapsed(), 1e-9);
    }

    @Test 
    void negativeDtIsRejected() {
        Clock clock = new Clock();

        assertThrows(IllegalArgumentException.class, () -> clock.advance(-0.1));
    }

    @Test
    void nanDtIsRejected() {
        Clock clock = new Clock();

        assertThrows(IllegalArgumentException.class, () -> clock.advance(Double.NaN));
    }
}
