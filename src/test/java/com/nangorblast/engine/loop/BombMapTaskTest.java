package com.nangorblast.engine.loop;

import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.rules.GameInitializer;
import com.nangorblast.map.LavaState;
import com.nangorblast.map.LavaTile;
import com.nangorblast.map.lava.DormantPhase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BombMapTaskTest {

    private final GameContext ctx = new GameContext();
    private final BombMapTask task = new BombMapTask();

    @BeforeEach
    void setUp() {
        new GameInitializer(Path.of("config/maps/red_mountain.txt"), 300).initialize(ctx);
    }

    @Test
    void timerCountsDown() {
        task.runFrame(1.5, ctx);
        assertEquals(298.5, ctx.getRemainingTime(), 1e-9);
    }

    @Test
    void lavaLeavesDormantAfterItsDuration() {
        task.runFrame(DormantPhase.DURATION + 0.01, ctx);

        var lava = ctx.getCurrentMap().getTilesOfType(LavaTile.class);
        assertFalse(lava.isEmpty());
        lava.forEach(tile -> assertEquals(LavaState.WARNING, tile.getState()));
    }

    @Test
    void runsOnBombMapThread() {
        assertEquals("bomb-map-loop", task.threadName());
    }
}
