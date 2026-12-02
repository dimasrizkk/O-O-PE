package com.nangorblast.engine.loop;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameClockTest {

    private static final long MS = 1_000_000L;

    private final AtomicLong now = new AtomicLong();
    private final GameClock clock = new GameClock(now::get);

    @Test
    void deltaIsTimeSinceLastCall() {
        now.addAndGet(50 * MS);
        assertEquals(0.05, clock.delta(), 1e-9);
        now.addAndGet(20 * MS);
        assertEquals(0.02, clock.delta(), 1e-9);
    }

    @Test
    void frozenClockReturnsZeroAndSkipsPausedTime() {
        clock.freeze();
        now.addAndGet(5_000 * MS);
        assertEquals(0, clock.delta());

        clock.unfreeze();
        now.addAndGet(30 * MS);
        assertEquals(0.03, clock.delta(), 1e-9);
    }

    @Test
    void longStallIsCapped() {
        now.addAndGet(3_000 * MS);
        assertEquals(GameClock.MAX_DELTA_SECONDS, clock.delta());
    }
}
