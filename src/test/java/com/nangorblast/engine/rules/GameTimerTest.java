package com.nangorblast.engine.rules;

import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameTimerTest {

    private final GameContext ctx = new GameContext();
    private final GameTimer timer = new GameTimer();
    private final GameOverChecker checker = new GameOverChecker();

    @Test
    void timerCountsDownByDelta() {
        ctx.reset(300);
        timer.update(0.05, ctx);
        timer.update(0.05, ctx);
        assertEquals(299.9, ctx.getRemainingTime(), 1e-9);
    }

    @Test
    void timerStopsAtZero() {
        ctx.reset(1);
        timer.update(5, ctx);
        assertEquals(0, ctx.getRemainingTime());
    }

    @Test
    void timeLeftMeansGameContinues() {
        ctx.reset(10);
        assertEquals(Optional.empty(), checker.check(ctx));
    }

    @Test
    void timeUpMeansLose() {
        ctx.reset(0.01);
        timer.update(0.05, ctx);
        assertEquals(Optional.of(GameState.LOSE), checker.check(ctx));
    }
}
