package com.nangorblast.engine.loop;

import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.GameState;
import com.nangorblast.engine.rules.GameInitializer;
import com.nangorblast.engine.rules.GameOverChecker;
import com.nangorblast.exception.GameLoopException;
import com.nangorblast.player.Player;
import com.nangorblast.ui.Renderer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameLoopTest {

    /** Tiap pemanggilan jam maju 0,25 detik, jadi tiap frame dt = 0,25. */
    private final AtomicLong fakeNanos = new AtomicLong();
    private final GameClock clock = new GameClock(() -> fakeNanos.addAndGet(250_000_000L));
    private final GameContext ctx = new GameContext();
    private final List<GameSnapshot> rendered = new ArrayList<>();
    private final Renderer renderer = new Renderer() {
        @Override
        public void render(GameSnapshot snapshot) {
            rendered.add(snapshot);
        }

        @Override
        public void setStatusMessage(String message) {
        }
    };
    private GameLoop loop;

    @BeforeEach
    void setUp() {
        new GameInitializer(Path.of("config/maps/red_mountain.txt"), 1).initialize(ctx);
    }

    @AfterEach
    void tearDown() {
        if (loop != null) {
            loop.close();
        }
    }

    private GameLoop loopWith(FrameTask... tasks) {
        loop = new GameLoop(ctx, renderer, new GameOverChecker(), clock, 1, List.of(tasks));
        return loop;
    }

    @Test
    void eachTaskRunsOnItsOwnNamedThread() {
        Set<String> threads = ConcurrentHashMap.newKeySet();
        loopWith(recording("enemy-loop", threads), recording("player-action", threads),
                recording("bomb-map-loop", threads)).runFrame();

        assertEquals(Set.of("enemy-loop", "player-action", "bomb-map-loop"), threads);
        assertEquals(1, rendered.size());
    }

    @Test
    void timerRunsOutThenLose() {
        GameState end = loopWith(new EnemyTask(), new BombMapTask()).run();

        assertEquals(GameState.LOSE, end);
        assertEquals(4, loop.getFrameCount()); // 1 detik / 0,25 detik per frame
        assertEquals(0, rendered.get(rendered.size() - 1).hud().remainingSeconds());
    }

    @Test
    void pauseStopsLoopAndFreezesClock() {
        FrameTask pauseAtSecondFrame = new FrameTask() {
            int frames;

            @Override
            public String threadName() {
                return "player-action";
            }

            @Override
            public void runFrame(double dt, GameContext c) {
                if (++frames == 2) {
                    c.getStateManager().transitionTo(GameState.PAUSED);
                }
            }
        };

        GameState end = loopWith(pauseAtSecondFrame, new BombMapTask()).run();

        assertEquals(GameState.PAUSED, end);
        assertEquals(2, loop.getFrameCount());
        assertTrue(clock.isFrozen());
        assertEquals(0.5, ctx.getRemainingTime(), 1e-9);
    }

    @Test
    void failingTaskStopsLoop() {
        FrameTask broken = new FrameTask() {
            @Override
            public String threadName() {
                return "enemy-loop";
            }

            @Override
            public void runFrame(double dt, GameContext c) {
                throw new IllegalStateException("rusak");
            }
        };

        GameLoopException e = assertThrows(GameLoopException.class, () -> loopWith(broken).runFrame());
        assertEquals("rusak", e.getCause().getMessage());
    }

    @Test
    void winAddsScoreBonusOnce() {
        // Timer 1 detik dari setUp, 3 nyawa: bonus 3 x 100 + 1 x 10.
        ctx.addScore(500);
        ctx.getEnemies().clear();
        ctx.setPlayer(new Player(ctx.getMap().getExit()));

        loopWith().runFrame();

        assertEquals(GameState.WIN, ctx.getGameState());
        assertEquals(500 + 310, ctx.getScore());
    }

    @Test
    void loseGetsNoBonus() {
        ctx.addScore(500);
        ctx.setRemainingTime(0);

        loopWith().runFrame();

        assertEquals(GameState.LOSE, ctx.getGameState());
        assertEquals(500, ctx.getScore());
    }

    private static FrameTask recording(String name, Set<String> threads) {
        return new FrameTask() {
            @Override
            public String threadName() {
                return name;
            }

            @Override
            public void runFrame(double dt, GameContext c) {
                threads.add(Thread.currentThread().getName());
            }
        };
    }
}
